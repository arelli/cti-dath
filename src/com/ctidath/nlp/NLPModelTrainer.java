package com.ctidath.nlp;

import com.ctidath.helperMethods.HelperMethods;
import com.ctidath.selector.Selector;
import com.ctidath.selector.SelectorConfig;
import opennlp.tools.namefind.*;
import opennlp.tools.util.*;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.SQLOutput;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.ctidath.nlp.NLPMethods.getLanguage;

/**
 *  A set of methods used to train a NEW NameFinderME() model for OpenNLP.
 * It is used by calling {@link #generateTrainingDataFromKeywords} to create a (Tagged) dataset, and then calling
 * {@link #trainOpenNLPModel} method to train a model on those data. Both these need a NLPModelTrainer object to be
 * instantiated by calling the constructor, with the Named Entity type as an argument(e.g. "malware" or "threat_actor").
 * The source of the dataset it gathered from online websites about the topic, using the Google Search API. FInally,
 * there is a multithreaded version of {@link #generateTrainingDataFromKeywords},
 * {@link #generateTrainingDataFromKeywordsMT}.
 */

public class NLPModelTrainer implements Runnable{

    /*
     * @param typeOfNamedEntity  the type of Named Entity we gather this data for. Could be "malware" for example. This
     *                           is the type that is going to be written on the tags inside training text. It must be
     *                           consistent with the same argument used in {@link #trainOpenNLPModel}.
     * @param googleAPIkeys ---> An array of strings that contain all the google API keys we want to use.
     * googleCxKeys -----------> an array of strings that contain all the google programmable search engine CX IDs. It MUST
     *                           be the same length with googleAPIkeys, and have cx keys corresponding to the google account
     *                           the googleAPI keys are from.
     */
    String typeOfNamedEntity;  // used EVERY time this object is initialized

    public String[] googleAPIkeys;  // used only if data gathering is going to be performed
    public String[] googleCxKeys;  // used only if data gathering is going to be performed

    // used only if multithreading data gathering is going to be performed
    int linksPerKeyword;
    boolean alreadyHasFiles;  // used in multithreading, to tell to only process the existing HTML files and not query google for new ones.
    String returnedSentences;  // used to pass the return value!
    boolean hasFinished;  // used to indicate that the thread has finished its task.
    private String keywordsFilepath;
    private String dataFilePath;

    public NLPModelTrainer(String typeOfNamedEntity) {
        this.typeOfNamedEntity = typeOfNamedEntity;
    }

    /**
     * Generate a link for the custom Google Search API, with the provided query as query.
     * Used in {@link #getCrawlingSeeds}. It contains my personal, public  API keys.More about the syntax
     * of the URL <a href="https://developers.google.com/custom-search/v1/using_rest#query-params">here</a>. Generate
     * a new API key from <a href="https://developers.google.com/custom-search/v1/introduction">here</a>. Create a
     * programmable search engine <a href="https://programmablesearchengine.google.com/controlpanel/create">here</a> to
     * get the cx key.
     * An example of the HTTP GET string is:
     * <p>
     * {@literal https://customsearch.googleapis.com/customsearch/v1?cx=[My_cx_ID]&exactTerms=[terms_to_match]&fileType=
     * .html&filter=1&lr=lang_en&orTerms=[other_terms_to_match]&q=[encoded_query]&key=[YOUR_API_KEY] }
     * </p>
     * <p>
     * With parameters  cx(personal  Programmable Search Engine ID),exactTerms(match exact terms inside document),
     * fileType(get only html files!), filter(filter out duplicate entries!), q(the actual query), lr(only accept
     * english), orTerms(secondary mandatory terms to find inside document), and key(my API key, issued by Google).
     * </p>
     * <p> By default it returns ONLY HTML documents, only in english and there are no parameters to alter that
     * behaviour.</p>
     * @param query  The search query. Can be a single word or a whole sentence.
     * @param cx The programmable Search Engine ID.
     * @param key The Google search API key.(must be from the same google account as the cx parameter!)
     * @param exactTerms  These are words that are required to be present in a document in order to qualify as a
     *                    result of the search. Usually precisely the term you are looking for.
     * @param orTerms  These are words that also must be found inside the documents in the results, but are secondary.
     *                 Usually use more generic terms here.
     * @return a string, containing the URL request to google(can also be manually accessed with a normal browser!)
     */
     String getGoogleAPISearchURL(String query, String cx, String key, String exactTerms, String orTerms) {
        String gsearchAPI = "https://www.googleapis.com/customsearch/v1?";  // the main URL to google programmable search
        cx = "cx=" + cx;  // my programmable search engine ID
        exactTerms = "&exactTerms="+exactTerms.replace(" ", "+");  // primary mandatory terms found in document
        String fileType = "&fileType=.html";  // only accept html wwbsites
        String filter = "&filter=1";  // filter out duplicate results
        String lr = "&lr=lang_en";  // only accept english webpages
        orTerms = "&orTerms=" + orTerms.replace(" ", "+");  // secondary mandatory terms found in document
        query = "&q=" + query.replace(" ", "%20");  // the basic query for google
        String apiKey = "&key=" + key;  // The google Search API personal API key
        return  gsearchAPI+cx+exactTerms+fileType+filter+lr+orTerms+query+apiKey;
    }


    /**
     * Returns 10 links of a Google search for a custom query term. Which 10 links, is determined by the offset provided
     * in the parameter searchOffset(0=first page of results, 10=2nd page of results etc.)
     * @param query  the query(s) used to define the custom google search.
     * @param cx The programmable Search Engine ID.
     * @param key The Google search API key.(must be from the same google account as the cx parameter!)
     * @param exactTerms  the exact terms that must be matched inside a document in order for it to be returned as a
     *                    search result.
     * @param additionalParameters More info can be found
     *                             <a href="https://developers.google.com/custom-search/v1/reference/rest/v1/cse/list">here</a>
     * @param searchOffset  Each query returns 10 links by default. With offset 10, you read the "second" page of the
     *                      results. The maximum offset is 90!(Google does not accept higher ones)
     * is not valid. Another reason is exceeding their short(15 min) or even the long term(daily) quota.
     * @return An arraylist with 10 Links related to the query.
     */
    ArrayList<String> getCrawlingSeeds(String query, String cx, String key, String exactTerms,
                                              String additionalParameters, int searchOffset){
        String finalQueryURL = getGoogleAPISearchURL(query, cx, key, exactTerms, "");  // TODO: understand orTerms functionality, and implement it.
        String jsonResponse;
        // get the URL response from Google with Jsoup! iterate 10 times, to get 10 results each time.
        try {
            Document document = Jsoup.connect(finalQueryURL + additionalParameters + "&start="
                    + searchOffset).ignoreContentType(true).get();  // get the whole page
            jsonResponse = document.toString();  // the JSON response of Google programmatistic search !
        }catch(Exception e) {
            //System.out.println("Could not access " + finalQueryURL + " .");
            return null; // indicating a failled attempt to query Google Search API
        }

        // create regular expressions to match the links inside the Json
        final String URL_PATTERN = "(https://|http://)?(www\\.)?[a-zA-Z0-9-.]+(\\.[a-zA-Z]{2,}[/])+[/^\\S]+";
        final String WHOLE_LINK_PATTERN = "\"link\": \"" + URL_PATTERN +"\"";
        Pattern wholeLinkPattern = Pattern.compile(WHOLE_LINK_PATTERN);
        ArrayList<String> listOfLinks = new ArrayList<>();

        // Search inside the Json with regular expressions instead of using garbage Json parsers.
        while(true) {
            Matcher wholeMatcher = wholeLinkPattern.matcher(jsonResponse);
            if (wholeMatcher.find()) {
                String foundLink = wholeMatcher.group();
                jsonResponse = jsonResponse.replace(foundLink, "");  // remove found instance so that it will not be re-discovered by matcher.find().
                listOfLinks.add(foundLink.substring(9,foundLink.length()-1));
            } else
                break;
        }
        return listOfLinks;
    }

    /**
     * Downloads the webpage at the specified link, as a raw HTML file in the specified directory
     *  with filename the keyword and the hash value of the link([keyword]_[hash value].html).
     * Usually, the links will be provided by {@link #getCrawlingSeeds}.
     * @param link  a string representing a URL.
     * @param keyword The keyword which describes the website. This will be later used to search and tag sentences
     *                inside the downloaded website for OpenNLP models training. It is usually passed from the method
     *                who made the search query.
     * @return the filename/path of the downloaded webpage in a String format.
     */
    private String saveWebpageToFile(String link, String keyword, String outputDir){
        try {
            Document document = Jsoup.connect(link).timeout(10000).ignoreContentType(true).get();
            String documentAsString = document.toString();
            String finalFileName = outputDir + keyword + "_" +link.hashCode() + ".html";
            HelperMethods.writeToFile(finalFileName, documentAsString,false);
            return finalFileName;
        }catch (Exception e){
            //System.out.println("\t\t\tFailed to download " + link + "due to: " + e);
            return null;
        }
    }

    /**
     * Used in {@link #generateTrainingDataFromKeywords}, and cannot be standalone(returned strings must be written to a file at least).
     * Generates an ArrayList of tagged (per the OpenNLP Standards) sentences for NameFinderME model training. The only
     * HTML files that are accepted, are those whose name STARTS with the keyword provided as an argument(this is done
     * to support the functionality of {@link #generateTrainingDataFromKeywords} method). It handles the extraction of
     * human text from each HTML, and then the NLP processing of each of those texts: splitting to sentences, tokenization,
     * and statistical human-author certification(with HelperMethods.countPercentageOfLettersVersusSymbols()). Some values
     * like the letter/symbol percentage, are hardcoded inside the method as they are not likely to change.
     * @param filepath the path of the FOLDER(.../) that contains all the HTML websites. The method will scan the whole
     *                 directory for files that start with the keyword argument, and load them.
     * @param keyword  the keyword we want to tag inside the sentences. Used to find what to tag with
     *                 {@literal (<START:type>keyword<END>} and what HTML files to process.
     * @param type the Type of NamedEntity we want to train a model for. Used in the tags
     *             {@literal (<START:type>keyword<END>}. Indicates the typed of NamedEntity OpenNLP will be trained to recognize.
     * @param minimumSentenceLength The minimum length(in characters) of a sentence. Longer sentences (usually) provide more
     *                              context to the model we're training and minimize false positives.
     * @throws IOException  when the Folder containing the training HTML cannot be found.
     * @return an arraylist of tagged sentences(Strings) for training OpenNLP models.
     */
    private ArrayList<String> getTrainingDataFromHTMLFiles(String filepath, String keyword, String type,
                                                                  int minimumSentenceLength) throws IOException {
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("HH:mm:ss");  // to print timestamps
        File folder = new File(filepath);
        File[] listOfFiles = folder.listFiles();
        ArrayList<String> untaggedTextParagraphs = new ArrayList<>();  // the raw, <p></p> content from HTML files.
        ArrayList<String> untaggedTextSentences = new ArrayList<>();  // the raw paragraph content, split to sentences.
        ArrayList<String> untaggedHumanSentences = new ArrayList<>();  //the  sentences estimated to be human-authored.
        ArrayList<String> taggedHumanTextSentences = new ArrayList<>();  // final, tagged human sentences.
        long myThreadID = Thread.currentThread().threadId();

        if (listOfFiles == null) {
            System.out.print("["+myThreadID+"][" +dtf.format(LocalDateTime.now()) + "] ");
            System.out.println("[!]Could not find any saved files. Loading aborted...");
            return null;
        }

        // parse the html files to RAM
        int loadedFileCounter = 0;
        for (File file : listOfFiles) {
            // get rid of files that do not start with keyword.
            if (file.getName().length() <= keyword.length() ||
                    !file.getName().substring(0, keyword.length()).equalsIgnoreCase(keyword))
                continue;
            loadedFileCounter +=1;  // increments only if the file passed the check above

            // parse the saved HTML files with Jsoup to traverse them.
            Document doc = Jsoup.parse(file, "UTF-8", "");
            for (Element paragraph : doc.select("p")) {  // gets only paragraphs (<p></p>), where usually human text is. //todo: improve accuracy of main article body detection.
                String textData = paragraph.text();
                if(textData.length()>200)
                    untaggedTextParagraphs.add(textData);  // save all the paragraphs to a list of strings.
            }
        }
        System.out.print("["+myThreadID+"][" +dtf.format(LocalDateTime.now()) + "] ");
        System.out.println("Loaded " + loadedFileCounter + " files for keyword " +keyword +". Parsed with Jsoup into "
                + untaggedTextParagraphs.size() + " HTML paragraphs ...");

//        // split each paragraph to sentences
//        for(String paragraph : untaggedTextParagraphs)
//            untaggedTextSentences.addAll(Arrays.asList(NLPMethods.splitToSentences(paragraph)));
//        System.out.print("["+myThreadID+"][" +dtf.format(LocalDateTime.now()) + "] ");
//        System.out.println("Parsed the paragraphs into " + untaggedTextSentences.size() + " sentences...");

        // filter out non-human-authored and small sentences
        //for(String sentence : untaggedTextSentences){
        for(String sentence : untaggedTextParagraphs){
            if (HelperMethods.countPercentageOfLettersVersusSymbols(sentence)>90
                    && sentence.length()>minimumSentenceLength)
                untaggedHumanSentences.add(sentence);
        }
        System.out.print("["+myThreadID+"][" +dtf.format(LocalDateTime.now()) + "] ");
        System.out.println("Selected " + untaggedHumanSentences.size() + " human-authored sentences...");

        // Select only the sentences that contain the keyword.
        boolean hasKeyword;
        for(String sentence : untaggedHumanSentences){
            hasKeyword = false;
            String[] tokens = NLPMethods.splitToTokens(sentence);
            for(String word : tokens){
                if (word.equalsIgnoreCase(keyword)){
                    hasKeyword = true;
                    break;
                }
            }
            if(hasKeyword){
                // case insensitive replaceAll, with (?i) regex, to TAG the keyword in the sentence.
                taggedHumanTextSentences.add(sentence.replaceAll("(?i)"+keyword.toLowerCase()
                        ," <START:" + type + "> " +keyword.toLowerCase() + " <END> "));  // whitespaces are b/a tags neccessary!
                // TODO: fix output format!!! Should be documents(<p>) separated with "\n\n" and sentences of those documents seperated with "\n"!!!
            }
        }

        System.out.print("["+myThreadID+"][" +dtf.format(LocalDateTime.now()) + "] ");
        System.out.println("Tagged " + taggedHumanTextSentences.size() + " sentences from the above texts.");

        ArrayList<String>  taggedOnlyEnglish = new ArrayList<>();
        for(String sentence: taggedHumanTextSentences){
            if(getLanguage(sentence).equals("eng"))
                taggedOnlyEnglish.add(sentence);
        }

        System.out.print("["+myThreadID+"][" +dtf.format(LocalDateTime.now()) + "] ");
        System.out.println("Removed " + (taggedHumanTextSentences.size()-taggedOnlyEnglish.size())
                + " non-english tagged sentences.");

        // only add the CTI-relevant sentences.
        ArrayList<String> taggedEnglishCTIRelevant = new ArrayList<>();
        SelectorConfig selectorConfig = new SelectorConfig();
        Selector sel = new Selector(selectorConfig);
        for(String text: taggedOnlyEnglish){
            if(sel.getCTIRelevanceOfText(text)>5)
                taggedEnglishCTIRelevant.add(text);
        }
        System.out.print("["+myThreadID+"][" +dtf.format(LocalDateTime.now()) + "] ");
        System.out.println("Removed " + (taggedOnlyEnglish.size()-taggedEnglishCTIRelevant.size())
                + " non-CTI-related sentences.");

        return taggedEnglishCTIRelevant;
    }

    /**
     * This function combines the methods {@link #getCrawlingSeeds}, {@link #saveWebpageToFile},
     * {@link #getTrainingDataFromHTMLFiles}, {@link #getGoogleAPISearchURL} to automatically gather training data for
     * an OpenNLP NameFinderME model(named entity recognition), online.  We give it the keywords related to
     * the Named Entity we need to recognize(in the form of a list of words in a .txt file), and it automatically scrapes the
     * web for relative content. Then it extracts human-generated text containing these keywords from relevant websites,
     * and it saves the tagged  data set as file in the folder provided in taggedDataFilePath. It uses the Google Search
     * API to search the web for content, and it is limited by Google daily quotas. This is why I've embedded 20 of my
     * personal google API keys in a rolling manner, to enable continuous data gathering of up to 20 hrs(or ~20000 sites).
     * This can be significantly simplified if I can ue an unrestricted Google API key.
     * -> Note that the method combines the keyword and the typeOfNamedEntity to produce a Google Search query that
     * has a bit more context as to what we are looking for. This is default, hardcoded behaviour.
     * It has also a multithreaded clone, {@link #generateTrainingDataFromKeywordsMT}, which does the same thing but
     * parallelized and faster. It is NOT suggested to use when querying for online data, because it hits the Google
     * Search API quotas REALLY fast(~20 mins). It IS suggested though for file-only operation(hasFilesAlready=true).
     * @param keywordsFilePath  the filepath of the .txt file that contains all the keywords related to the named
     *                          entity we want to train for. Keywords are one per line.
     * @param linksPerKeyword  specifies how many links should be gathered for each keyword. Increments of 10, max 100.
     * @param dataFilePath  the directory where the downloaded raw HTML files will be stored, along with the scraped
     *                      links and the FINAL training data.
     * @param hasFilesAlready  Indicates that the HTML files are already downloaded (possibly from a failed execution of
     *                         the same method earlier. Will now extract data specifically from these files, without
     *                         waiting , or even querying for GoogleAPI responses.
     * @param isMultiThread  indicates that the method is run by its multithreaded wrapper. Stops direct creation of files,
     *                       as they will be written by the wrapper(through the return value).
     * @throws IOException  if the keyword file does not exist.
     * @return a string that contains all the training sentences(formatted like in the output file).
     */
    public String generateTrainingDataFromKeywords(String keywordsFilePath, String dataFilePath, int linksPerKeyword
            , boolean hasFilesAlready, boolean isMultiThread) throws IOException, InterruptedException {
        // each time a daily quota is reached by one of the keys, keyCounter will be incremented to go to the next pair.
        int keyCounter = 0;
        int keywordCounter = 0;

        String currentAPIKey = "";
        String currentCxKey = "";
        if(!hasFilesAlready) {
            assert (googleCxKeys.length == googleAPIkeys.length);  // they must be the same length!
            currentAPIKey = googleAPIkeys[keyCounter];
            currentCxKey = googleCxKeys[keyCounter];
        }

        long threadID = Thread.currentThread().threadId();  // used to indicate thread number in multithreaded operation

        long start = System.currentTimeMillis();  // measure total time of execution
        ArrayList<String> keywords = HelperMethods.readListOfWords(keywordsFilePath);
        boolean doNotContinue = false;  // signifies when the Google Search API has stopped responding.
        DateTimeFormatter onlyTime = DateTimeFormatter.ofPattern("HH:mm:ss");  // to print timestamps
        DateTimeFormatter dateAndTime = DateTimeFormatter.ofPattern("HH_mm_dd_MM_yy");

        System.out.print("["+threadID+"][" +onlyTime.format(LocalDateTime.now()) + "] ");
        System.out.println("Started gathering data...");
        ArrayList<String> allLinks = new ArrayList<>();
        ArrayList<String> trainingSentences = new ArrayList<>();
        Files.createDirectories(Paths.get(dataFilePath));

        // metrics for the final print
        int allDownloadedWebsiteCounter = 0;
        int allQueriedKeywords = 0;

        // for each of the keywords provided, find some links of relevant websites, and download them as html files.
        for(String keyword: keywords) {
            keywordCounter ++;
            if(!hasFilesAlready) {  // this is executed only if we do NOT already have the HTML files.
                System.out.print("["+threadID+"][" + onlyTime.format(LocalDateTime.now()) + "] ");
                System.out.println("\tSearching Google API for keyword: " + keyword);
                // get the links from google api
                ArrayList<String> links = new ArrayList<>();
                // iterate to get however many URLs we want between 10 and 100
                for (int offset = 0; offset < linksPerKeyword; offset += 10) {
                    ArrayList<String> crawlingSeeds = getCrawlingSeeds(keyword + " " + typeOfNamedEntity, currentCxKey
                            , currentAPIKey, keyword, "", offset);
                    if (crawlingSeeds != null) {
                        links.addAll(crawlingSeeds);
                        allLinks.addAll(crawlingSeeds);  // to use later
                    } else {
                        doNotContinue = true;  // break the outer loop
                        System.out.print("["+threadID+"][" + onlyTime.format(LocalDateTime.now()) + "] ");
                        System.out.println("\t\tCould not add to queue, Google API has stopped responding(watch ur quotas)");
                        break;
                    }
                    System.out.println("\t\tWaiting 2s before re-querying the API...");  // we do not want to piss google!
                    Thread.sleep(5000);  // to avoid daily and short-term quotas of google stop us.
                }
                System.out.print("["+threadID+"][" + onlyTime.format(LocalDateTime.now()) + "] ");
                System.out.println("\t\tAdded " + links.size() + " links to the queue.");
                allQueriedKeywords += 1;  // if successfully queried another keyword.

                System.out.print("[" + onlyTime.format(LocalDateTime.now()) + "] ");
                System.out.print("\t\tDownloading the websites...");  // no newline to show progress with dots later!
                // iterate on those links and save each one with saveWebpageToFile
                int downloadedWebsitesCoutner = 0;
                for (String link : links) {
                    String savedFileName = saveWebpageToFile(link, keyword, dataFilePath);
                    if (savedFileName != null) {
                        downloadedWebsitesCoutner += 1;
                        allDownloadedWebsiteCounter += 1;
                    }
                }
                System.out.println();  // go to newline after progress bar.
                System.out.print("["+threadID+"][" + onlyTime.format(LocalDateTime.now()) + "] ");
                System.out.println("\t\tDownloaded " + downloadedWebsitesCoutner + " successfully, while "
                        + (links.size() - downloadedWebsitesCoutner) + " failed.");
            }

            // and tag them, by searching for human-generated sentences inside them, that contain the keyword indicated
            // in the beginning of each file.
            trainingSentences.addAll(getTrainingDataFromHTMLFiles(dataFilePath,keyword,typeOfNamedEntity,100));
            System.out.print("["+threadID+"][" + onlyTime.format(LocalDateTime.now()) + "] ");
            System.out.println(">>Done with keyword " + keywordCounter + "/"+keywords.size() + ".<<");
            System.out.println();  // print newline to distinguish between loops in stdout.

            if (!hasFilesAlready && doNotContinue) {  // google api has stopped responding. probably we hit the daily quota.
                keyCounter += 1;  // TODO: make it stop after cycling once through ALL the keys, AFTER the first one that is working.
                if (keyCounter < googleAPIkeys.length) {  // if we have more keys to try, try them
                    currentCxKey = googleCxKeys[keyCounter];
                    currentAPIKey = googleAPIkeys[keyCounter];
                    doNotContinue = false;
                    System.out.print("\n["+threadID+"][" +onlyTime.format(LocalDateTime.now()) + "] ");
                    System.out.println(" Changed to API key pair " + keyCounter + "/" +googleAPIkeys.length +".\n");
                } else {  // if all keys have reached their daily quota, exit.
                    break;
                }
            }
        }

        String trainingSentencesText = String.join(".\n", trainingSentences);
        if(!isMultiThread) {  // if in multithreading mode, do not write to files.
            // save all the links crawled from Google, as a html file!!!(with time and date of production following name)
            if (!hasFilesAlready)
                HelperMethods.writeToFile(dataFilePath + "[LINKS_for_" + typeOfNamedEntity + "]_"
                        + dateAndTime.format(LocalDateTime.now()) + ".txt", String.join("\n", allLinks), true);

            // save the tagged data!(with time and date of production following name)
            HelperMethods.writeToFile(dataFilePath + "[TRAININGDATA_for_" + typeOfNamedEntity + "]_"
                    + dateAndTime.format(LocalDateTime.now()) + ".txt", trainingSentencesText, true);
        }

        int totalTimeInMs = (int)(System.currentTimeMillis() - start)/1000;
        int hours = totalTimeInMs / 3600; int minutes = (totalTimeInMs % 3600) / 60; int seconds = totalTimeInMs % 60;
        String timePassed = String.format("%02d:%02d:%02d", hours, minutes, seconds) ;
        System.out.print("["+threadID+"][" +onlyTime.format(LocalDateTime.now()) + "] ");
        if(!hasFilesAlready)
            System.out.println("Done. Extraxted " + trainingSentences.size() + " training sentences, from "
                    + allDownloadedWebsiteCounter + " websites, from " + allQueriedKeywords + " keywords in " + timePassed +" .");
        else
            System.out.println("Done. Extracted " + trainingSentences.size() + " training sentences, from "
                    + keywordCounter + " keywords in existing HTML files, in " +  timePassed +" ." );

        return trainingSentencesText;
    }

    /**
     * The thread starter for multithreading operation, implemented by {@link #generateTrainingDataFromKeywordsMT}.
     */
    @Override
    public void run(){
        try {
            this.hasFinished = false;  // set it false, it has not finished
            String trainingSentences = generateTrainingDataFromKeywords(this.keywordsFilepath,this.dataFilePath
                    ,this.linksPerKeyword,this.alreadyHasFiles, true);
            this.hasFinished = true;  // it has finished, and is waiting to get its results retrieved by main thread.
            this.returnedSentences = trainingSentences;  // make returned results available to the main thread.
        } catch (IOException e) {
            System.out.println("ERROR:" + e);
            throw new RuntimeException(e);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    // TODO: split the methods to one gathering (all)the links from the GoogleAPI, one downloading (all)the websites, and one extracting (all) the training sentences.

    // TODO: clean keywords for training from duplicates

    /**
     * This function trains an openNLP NameFinderME (maximum entropy) model to a specific kind of named entities. It
     * does that by using a .txt file which contains tagged sentences, one sentence per line. The tagging format is
     * ({@literal <start:namedEntityType> named entity </start:namedEntityType>}), and it is performed by
     * {@link #generateTrainingDataFromKeywords} by scraping the web for websites that are relevant with the Named Entities.
     * More <a href="https://opennlp.apache.org/docs/1.8.0/manual/opennlp.html#tools.namefind.training">here</a> and
     * <a href="https://www.tutorialkart.com/opennlp/ner-training-in-opennlp-with-name-finder-training-java-example/#gsc.tab=0">here</a>.
     * @param inputFilePath  The file path of the input .txt with the tagged sentences, seperated by newline. It is
     *                       created by {@link #generateTrainingDataFromKeywords}.
     * @param outputFilePath  The output file path of the .bin model, that openNLP will use to identify these NEs. The
     *                        output .bin file will be used by the NLP functions that perform Named Entity Recognition.
     */
    public void trainOpenNLPModel(String inputFilePath, String outputFilePath) throws IOException {
        // read the training data
        InputStreamFactory inputData;
        try {
            inputData = new MarkableFileInputStreamFactory(new File(inputFilePath));
        } catch (FileNotFoundException e2) {
            System.out.println("Could not find the file at " + inputFilePath + ":" + e2);
            return;
        }
        ObjectStream<NameSample> sampleStream = new NameSampleDataStream(new PlainTextByLineStream(inputData, java.nio.charset.StandardCharsets.UTF_8));

        // train the model!!
        TrainingParameters params = new TrainingParameters();
        params.put(TrainingParameters.ITERATIONS_PARAM, 70);
        params.put(TrainingParameters.CUTOFF_PARAM, 5);  // see here example for parameters: https://itsallbinary.com/natural-language-processing-in-java-using-apache-opennlp-document-categorizer-simple-example-for-beginners/
        TokenNameFinderModel nameFinderModel;
        try {
            nameFinderModel = NameFinderME.train("en", typeOfNamedEntity, sampleStream,
                    params, TokenNameFinderFactory.create(null, null,
                            Collections.emptyMap(), new BioCodec()));
        } catch (IOException e) {
            System.out.println("Could not train the model due to: " + e);
            return;
        }

        // output the model to a .bin file
        File output = new File(outputFilePath);
        FileOutputStream outputStream = new FileOutputStream(output);
        nameFinderModel.serialize(outputStream);
    }

    /**
     * Same as {@link #generateTrainingDataFromKeywords}, but multithreaded. Read the following parameters, and the
     * description of non-multithreaded method for more. It is NOT suggested to use when querying for online data,
     * because it hits the Google Search API quotas REALLY fast(~20 mins). It IS suggested though for file-only
     * operation(hasFilesAlready=true). It writes the [TRAININGDATA] output file on the root of the project.
     * @param THREAD_NUM is the number of threads to split the workload to. Usually between 1/2 and 2/3 of the actual
     *                   CPU cores.
     * @param googleAPIkeys  an array of Strings, each one a single Google Search API key, from a google cloud project.
     * @param googleCxKeys  an array of Strings, each one a single Google Programmable Search Engine ID, from a single
     *                      google account. Google CX IDs must correspond to the google API keys provided! It can be
     *                      empty if the alreadyHasFiles parameter is true. More info on description of
     *                      {@link #generateTrainingDataFromKeywords}.
     * @param keywordsPath  The path of the file containing the keywords (in plaintext, separated by \n). The keywords
     *                      must be the SAME used in the downloading of the HTML data, if the alreadyHasFiles
     *                      argument is true. Otherwise, HTML files from different keywords will be skipped. NOTE: in this
     *                      filepath, THREAD_NUM more temporary files are going to be created. They will be automatically
     *                      DELETED after completion of the method!.
     * @param dataPath  The path (directory) of the output for the HTML and training files(if alreadyHasFiles=false), otherwise the
     *                  path where the existing HTML files are, and where the training file will be written.
     * @param typeOfNamedEntity  the type of Named Entity we gather the data for. It is the one that is going to be written
     *                           in the tags, like {@literal <START:[typeOfNamedEntity]> [keyword] <END>}. For example,
     *                           if we want to gather a dataset for recognizing references to malware, it is going to be "malware".
     * @param alreadyHasFiles  Indicates that the HTML files (knowledge-base for the dataset) are already downloaded, in the folder
     *                         specified by dataPath. This being true stops all requests to Google Search API, and only
     *                         deals with the already downloaded files.
     */
    public static void generateTrainingDataFromKeywordsMT(int THREAD_NUM, String[] googleAPIkeys, String[] googleCxKeys,
                                                          String keywordsPath, String dataPath, String typeOfNamedEntity, boolean alreadyHasFiles){
        // split the keyword file, and the keys!
        ArrayList<String> allKeywords = HelperMethods.readListOfWords(keywordsPath);
        ArrayList<String[]> splitAPIkeys = new ArrayList<>();
        ArrayList<String[]> splitCXKeys = new ArrayList<>();
        int keywordIndex = 0;
        for(int i=0; i<THREAD_NUM; i++){
            int keywordsChunk =allKeywords.size()/THREAD_NUM;

            // split the keys
            if(!alreadyHasFiles) {
                int keysChunk = googleCxKeys.length/THREAD_NUM;
                splitAPIkeys.add(Arrays.copyOfRange(googleAPIkeys, (i) * keysChunk, (i + 1) * keysChunk));
                splitCXKeys.add(Arrays.copyOfRange(googleCxKeys, (i) * keysChunk, (i + 1) * keysChunk));
            }
            // split the keywords file.
            for(int j=0; j<keywordsChunk; j++){
                HelperMethods.writeToFile(keywordsPath.concat("_temp_"+i),allKeywords.get(keywordIndex)+"\n",true);
                keywordIndex ++;
            }
        }

        // start the actual threads
        ArrayList<NLPModelTrainer> myTrainers = new ArrayList<>();
        ArrayList<Thread> myThreads = new ArrayList<>();
        for(int i=0; i<THREAD_NUM; i++){
            NLPModelTrainer myTrainer = new NLPModelTrainer("malware");
            myTrainers.add(myTrainer);
            // set the object parameters, and pass them to the method through run() (without arguments).
            if(!alreadyHasFiles) {
                myTrainer.googleAPIkeys = splitAPIkeys.get(i);
                myTrainer.googleCxKeys = splitCXKeys.get(i);
            }
            myTrainer.linksPerKeyword = 50;
            myTrainer.dataFilePath = dataPath;
            myTrainer.keywordsFilepath = keywordsPath.concat("_temp_"+i);  // get the split keywords.
            myTrainer.alreadyHasFiles = alreadyHasFiles;
            Thread myThread = new Thread(myTrainer);
            myThread.start();
            myThreads.add(myThread);
        }
        System.out.println("Started " + THREAD_NUM + " threads.");

        // check all the Threads if they are alive, and if they are finished. If they are finished, kill them.
        String allTrainingSentences = "";

        // check which threads are active, if any. If active but finished, get their returned results. If all exited, finish.
        boolean stayInLoop = true;
        while(stayInLoop){
            stayInLoop=false;  // if it is false until after the for loop, all threads have exited, and we can exit, too.
            // check all the threads if they are still alive...
            for(int i=0;i<THREAD_NUM;i++){
                if(myThreads.get(i).isAlive()){
                    stayInLoop=true;  // ...stay in loop, there is at least one thread still alive...
                    // ...if still alive, check if it has finished its job(and it is waiting)...
                    if(myTrainers.get(i).hasFinished){
                        // ...if it has finished its job, get the returned training sentences...
                        System.out.println("               Thread " + i + " has finished. Exiting...");
                        allTrainingSentences = allTrainingSentences.concat(myTrainers.get(i).returnedSentences);
                        // TODO: check if thread needs to be killed.
                    }
                }
            }
        }

        // Write the training sentences
        System.out.println("All " + THREAD_NUM + " threads finished.Writing results...");
        HelperMethods.writeToFile("[TRAININGDATA_for_" + typeOfNamedEntity + "].txt", allTrainingSentences, true);

        // delete keyword files!!
        for(int i=0; i<THREAD_NUM; i++){
            try {
                Files.delete(Paths.get(keywordsPath +"_temp_"+i));
            } catch (IOException e) {
                System.out.println("Error in deleting the files: " + e);
            }
        }
    }

}
