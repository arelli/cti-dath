package com.ctidath.preprocessor;
import com.ctidath.dataContainers.ForumPost;
import com.ctidath.helperMethods.HelperMethods;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

import static com.ctidath.preprocessor.dataSource.RESTHandler.getCrawledHTMLfromJSON;
import static com.ctidath.preprocessor.dataSource.RESTHandler.getLatestCrawledWebsites;

// TODO: group and order forum post threads together.

/**
 * This is a preprocessor for raw HTML data. It will extract (only) the useful text from different human-generated
 *  content that is in HTML format. It contains all the methods about this process internally.
 */
public class Preprocessor {
    public PreprocessorConfig config;

    public Preprocessor(PreprocessorConfig config) {
        this.config = config;
    }

    /**
     In getTextDummy() we simulate a read from the database, but instead read an HTML from a file.
     @param fileName is used for passing the filename of the .html file used in the testing phase of the project.
     @return returns the whole html file in String format, now loaded in memory.
     */
    private static String getRawData(String fileName){  //TODO: make it source data from the ELK, using the ElkDAO() class!
        int bufferSize = 1024;  // around 15x faster than the initial, forgotten 10 :P
        try {  // TODO: make it to be able to parse \n and special characters! now the forumPost is completely unformatted!
            FileInputStream fis = new FileInputStream(fileName);
            byte[] buffer = new byte[bufferSize];
            StringBuilder sb = new StringBuilder();
            while (fis.read(buffer) != -1) {
                sb.append(new String(buffer));
                buffer = new byte[bufferSize];
            }
            fis.close();
            return sb.toString();
        }catch(IOException e){
            System.out.println("An error occurred when trying to write to " + fileName + " .");
            e.printStackTrace();
        }
        return null;
    }

    /**
     * This function extracts each field from a forum post, such as username, date, main text and user ranking.
     * It uses Jsoup to parse the HTML files and make sense of them.
     * @return An ArrayList of forumPost data objects, each containing all the above information per post.
     * or cannot be accessed.
     */
    public ArrayList<ForumPost> extractPostFields(ArrayList<String> allHTML){
//        String htmlDir = this.config.dataFolder;

//        File folder = new File(htmlDir);  // load all the files from a directory
//        File[] listOfFiles = folder.listFiles();
//
//        assert listOfFiles != null;
        ArrayList<ForumPost> userPosts = new ArrayList<>();
        int postCounter = 0;
        int threadCounter = 0;
//        for (File file: listOfFiles){
//            String htmlString = Preprocessor.getRawData(htmlDir + file.getName());
        for(String htmlString:allHTML){

            if(htmlString!=null) {  // check if the file was read successfully
                Document doc = Jsoup.parse(htmlString);
                //  Extract the post text into a list of Elements. The Class below works only for Breach Forums!
                Elements posts = doc.select(this.config.wholePostIdentifier);  // the "." selects an HTML Class under that name!

                // get the source link in plaintext(decoded from hex url!)
                String postSource = "elasticsearch";  // TODO: change elasticsearch to the real source

                for (Element post : posts) {
                    // extract the text of the body of the post, using the "post_body" class identifier.
                    String postText = post.select(this.config.mainTextIdentifier).text();
                    // extract the username of the post from the class identifier "post__user"
                    String postUsername = post.select(this.config.authorUsernameIdentifier).text();
                    // extract the reputation of the user, by searching for a link referring to breached/reputation.php
                    String userReputation = post.select(this.config.userRankingIdentifier).text();
                    String postDate = post.select(this.config.creationDateIdentifier).text();
                    // save all the posts as objects, and also print them to sout.
                    userPosts.add(cleanText(new ForumPost(userReputation,postUsername,postText,postDate, postSource)));
                    //userPosts.get(userPosts.size() - 1).printPost(0);
                    postCounter +=1;
                }
                threadCounter+=1;
            }
            else
                System.out.println("HTML content is null.");
        }
        System.out.println("Analyzed " + postCounter + " posts, from " + threadCounter + " sources.");
        return userPosts;
    }

    /**
     * Clean the original text of a post (remove unwanted words/symbols that offer no context) and put it in the
     * ForumPost.processedText field. The original text is retained in the ForumPost.dataText field!
     * @param post the forum post that contains the text to be cleaned.
     * @return it returns a ForumPost object, with the processedText field populated with the clean text!
     * (note that the ForumPost object still contains tha original text in the field dataText)
     */
    public ForumPost cleanText(ForumPost post){  // TODO:make it load the file ONCE, in the config!
        String textToProcess = post.dataText;
        String projectFilepath = HelperMethods.getProjectFilepath();
        String fileName = "data/stopwords.txt";
        ArrayList<String> stopWords  = HelperMethods.readListOfWords(fileName);
        for(String word : stopWords){
            textToProcess = textToProcess.replace(" " + word + " ", " ");
        }
        post.processedText = textToProcess;
        return post;
    }

}
