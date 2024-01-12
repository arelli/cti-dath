package com.ctidath.nlp;

import com.ctidath.dataContainers.ForumPost;
import com.ctidath.dataContainers.TaggedWord;
import com.ctidath.helperMethods.HelperMethods;
import opennlp.tools.chunker.ChunkerME;
import opennlp.tools.chunker.ChunkerModel;
import opennlp.tools.langdetect.Language;
import opennlp.tools.langdetect.LanguageDetector;
import opennlp.tools.langdetect.LanguageDetectorME;
import opennlp.tools.langdetect.LanguageDetectorModel;
import opennlp.tools.namefind.*;
import opennlp.tools.sentdetect.SentenceModel;
import opennlp.tools.sentdetect.SentenceDetectorME;
import opennlp.tools.tokenize.TokenizerME;
import opennlp.tools.tokenize.TokenizerModel;
import opennlp.tools.postag.POSModel;
import opennlp.tools.postag.POSTaggerME;
import opennlp.tools.util.*;
import opennlp.tools.cmdline.parser.ParserTool;
import opennlp.tools.parser.Parse;
import opennlp.tools.parser.Parser;
import opennlp.tools.parser.ParserFactory;
import opennlp.tools.parser.ParserModel;
import opennlp.tools.lemmatizer.DictionaryLemmatizer;

import java.io.*;
import java.util.ArrayList;
import java.util.Arrays;

/**
 * A set of methods that simplify the application of NLP techniques to text inside this app. It uses the OpenNLP toolkit
 * from the Apache Foundation, and it needs to be installed before use! This can be done by downloading the zip folder
 * from their website, unzipping it in a chosen location(C: in my case), and adding its bin folder to the PATH. For the
 * methods below to work, we need their pre-trained models in a folder(./NLPmodels). We can also train our own models.
 */

public class NLPMethods {
    /**
     * Uses Maximum Entropy pre-trained OpenNLP models to split text into sentences. Can (usually) understand when a
     * dot is the end of a sentence or not.
     * @param inputString  The input text, comprising many sentences.
     * @return  An array of Strings, each one containing one Sentence.
     */
    public static String[] splitToSentences(String inputString){
        InputStream inputStream = null;
        try {
            inputStream = new FileInputStream("data/NLPmodels/en-sent.bin");
        } catch (FileNotFoundException e) {
            System.out.println("Could not load the model of sentence splitter. ");
            throw new RuntimeException(e);
        }
        SentenceModel model = null;
        try {
            model = new SentenceModel(inputStream);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        //Instantiating the SentenceDetectorME class
        SentenceDetectorME detector = new SentenceDetectorME(model);
        //Detecting the sentence
        return detector.sentDetect(inputString);
    }

    /**
     * Takes a sentence (as a string) and splits it into tokens(words).
     * @param inputString  a sentence in raw text, as a String.
     * @return  an Array of Strings, each one containing one token(word).
     */
    public static String[] splitToTokens(String inputString) {
        String projectFilepath = HelperMethods.getProjectFilepath();
        //Loading the Tokenizer model
        InputStream inputStream = null;
        try {
            inputStream = new FileInputStream("data/NLPmodels/en-token.bin");
        } catch (FileNotFoundException e) {
            System.out.println("Failed to load the tokenizer model.");
            throw new RuntimeException(e);
        }
        TokenizerModel tokenModel = null;  // TODO: check if whitespace tokenizer is better!(this one splits some links, does weird stuff)
        try {
            tokenModel = new TokenizerModel(inputStream);
        } catch (IOException e) {
            System.out.println("Failed to create the input stream for the tokenizer model.");
            throw new RuntimeException(e);
        }
        //Instantiating the TokenizerME class
        TokenizerME tokenizer = new TokenizerME(tokenModel);
        //Tokenizing the given raw text
        return tokenizer.tokenize(inputString);
    }


    /**
     * It returns the basic lemma for each word(helping->help, carriage->carry etc.), based on a dictionary. Many words
     * are not supported or do not have a basic lemma, so it returns the same word(token) in its place.
     * @param tokens  A tokenized sentence(as a String Array), from {@link #splitToTokens(String)}.
     * @param tags  A String array of POS tags, from {@link #partsOfSpeechTagger}.
     * @return  The lemma of the word(if it exists, or the word itself otherwise).
     */
    public static String[] wordLemmatizer(String[] tokens, String[] tags){
        InputStream dictLemmatizer = null;
        try {
            dictLemmatizer = new FileInputStream("data/NLPmodels/en-lemmatizer.dict");
        } catch (FileNotFoundException e) {
            System.out.println("Could not load the lemmatizer model.");
            throw new RuntimeException(e);
        }
        // loading the lemmatizer with dictionary
        DictionaryLemmatizer lemmatizer = null;
        try {
            lemmatizer = new DictionaryLemmatizer(dictLemmatizer);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        // finding the lemmas
        String[] lemmas = lemmatizer.lemmatize(tokens, tags);
        //replace "0" with the initial words:
        for(int i = 0; i<lemmas.length;i++){
            if(lemmas[i].equals("0") || lemmas[i].equals("O")){
                lemmas[i]=tokens[i];
            }
        }

        return lemmas;
    }

    /**
     * It recognizes named entities, such as Persons(Names) or locations, depending on the model that it is using. It is
     * mainly used with the wrapper functions below.
     * @param inputSentence  a sentence containing the NE (Named Entities).
     * @param modelLocation  the location of the pre-trained model file in the filesystem. Provided by the wrappers.
     * @return  an array of Strings, with the type of Named Entity found, in the corresponding positions of the tokens.
     */
    private static String[] namedEntityRecognition(String[] inputSentence, String modelLocation) {
        //Loading the NER-person model
        InputStream inputStreamNameFinder = null;
        try {
            inputStreamNameFinder = new FileInputStream(modelLocation);
        } catch (FileNotFoundException e) {
            System.out.println("Could not find the NER model at " + modelLocation + " .");
            throw new RuntimeException(e);
        }
        TokenNameFinderModel model = null;
        try {
            model = new TokenNameFinderModel(inputStreamNameFinder);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        //Instantiating the NameFinderME class
        NameFinderME nameFinder = new NameFinderME(model);
        //Finding the names in the sentence
        Span[] names = nameFinder.find(inputSentence);
        String[] fullList = new String[inputSentence.length];
        //initialize with empty strings
        Arrays.fill(fullList, "");
        for(Span name: names) {
            for (int i = name.getStart(); i<name.getEnd();i++){
                if(name.getType()!=null)
                    fullList[i] = "NER_" + name.getType().toUpperCase();
                else
                    fullList[i]="";
                //fullList[i] = Objects.requireNonNullElse("NER_" + name.getType().toUpperCase(), "");
            }
        }
        return fullList;
    }

    /**
     * wrapper function for {@link #namedEntityRecognition}. Returns the Locations found in the text.
     * @param inputSentence the input sentence that is going to be searched by the method for Named Entities.
     * @return the ArrayList of strings describing if each word is this particular Named Entity.
     */
    public static String[] getNERLocation(String[] inputSentence)  {
        return namedEntityRecognition(inputSentence,"data/NLPmodels/en-ner-location.bin");
    }

    /**
     * wrapper function for {@link #namedEntityRecognition}. Returns the Persons(names) found in the text.
     * @param inputSentence the input sentence that is going to be searched by the method for Named Entities.
     * @return the ArrayList of strings describing if each word is this particular Named Entity.
     */
    public static String[] getNERPerson(String[] inputSentence) {
        return namedEntityRecognition(inputSentence,"data/NLPmodels/en-ner-person.bin");
    }

    /**
     * wrapper function for {@link #namedEntityRecognition}. Returns the Organizations(their names) found in the text.
     * @param inputSentence the input sentence that is going to be searched by the method for Named Entities.
     * @return the ArrayList of strings describing if each word is this particular Named Entity.
     */
    public static String[] getNEROrganization(String[] inputSentence) {
        String projectFilepath = HelperMethods.getProjectFilepath();
        return namedEntityRecognition(inputSentence,"data/NLPmodels/en-ner-organization.bin");
    }

    /**
     * wrapper function for {@link #namedEntityRecognition}. Returns the Dates(months, years, times etc.) found in the text.
     * @param inputSentence the input sentence that is going to be searched by the method for Named Entities.
     * @return the ArrayList of strings describing if each word is this particular Named Entity.
     */
    public static String[] getNERDate(String[] inputSentence) {
        String projectFilepath = HelperMethods.getProjectFilepath();
        return namedEntityRecognition(inputSentence,"data/NLPmodels/en-ner-date.bin");
    }

    public static String[] getNERMalware(String[] inputSentence) {
        return namedEntityRecognition(inputSentence,"data/NLPmodels/[MODEL_for_malware].bin");
    }

    /**
     * Returns the language of the text provided, in three lowercase letters, e.g. "eng" or "fra".
     * @param text  The provided string to evaluate.
     * @return  The first three letters of the language, as a string(eng->english, fra-> French etc.)
     */
    public static String getLanguage(String text) {
        InputStream inputStream = null;
        try {
            inputStream = new FileInputStream("data/NLPmodels/langdetect-183.bin");
        } catch (FileNotFoundException e) {
            System.out.println("Could not find the language detection model.");
            throw new RuntimeException(e);
        }
        LanguageDetectorModel m = null;
        try {
            m = new LanguageDetectorModel(inputStream);
        } catch (IOException e) {
            System.out.println("Could not create input stream for language detection model.");
            throw new RuntimeException(e);
        }
        LanguageDetector myCategorizer = new LanguageDetectorME(m);
        Language bestLanguage = myCategorizer.predictLanguage(text);
        return bestLanguage.toString().substring(0,3);
    }

    /**
     * Tags the part of speech each word is defining. It uses abbreviations such as VBD or VBZ that are not easy to
     * understand, so here is a table explaining those:
     * <table><tbody><tr><td>NN</td><td>Noun, singular or mass</td></tr><tr><td>DT</td><td>Determiner</td></tr><tr><td>VB</td><td>Verb, base form</td></tr><tr><td>VBD</td><td>Verb, past tense</td></tr><tr><td>VBZ</td><td>Verb, third person singular present</td></tr><tr><td>IN</td><td>Preposition or subordinating conjunction</td></tr><tr><td>NNP</td><td>Proper noun, singular</td></tr><tr><td>TO</td><td>to</td></tr><tr><td>JJ</td><td>Adjective</td></tr></tbody></table>     * @param tokens
     * (more can be found <a href=https://www.ling.upenn.edu/courses/Fall_2003/ling001/penn_treebank_pos.html>here</href></a>)
     * @param tokens  An Array String with the tokens(words) generated from {@link #splitToTokens}.
     * @return  a String Array with the parts of speech, with one on one correspondence to the tokens it took as an
     * argument.
     */
    public static String[] partsOfSpeechTagger(String[] tokens) {
        //Loading Parts of speech-maxent model
        InputStream inputStream = null;
        try {
            inputStream = new FileInputStream("data/NLPmodels/en-pos-maxent.bin");
        } catch (FileNotFoundException e) {
            System.out.println("Could not load the Part Of Speech tagger model.");
            throw new RuntimeException(e);
        }
        POSModel model = null;
        try {
            model = new POSModel(inputStream);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        //Instantiating POSTaggerME class
        POSTaggerME tagger = new POSTaggerME(model);
        //Generating tags
        return tagger.tag(tokens);
    }

    /**
     * Parses the sentence in the arguments in a Tree of phrases. It is a constituency parser and NOT dependency parser.
     * @param sentence  A sentence(preferrably not many sentences, because it generates a complex 3 root parse tree)
     * @return A Parse object(from OpenNLP). You can use parseObject.show(StringBuffer toAppend) to see the parse, which
     * i in an s-expression format(you can visualise it <a href="https://bagnalla.github.io/sexp-trees/">here</a>).
     */
    public static Parse sentenceConstituencyParser(String sentence){
        String projectFilepath = HelperMethods.getProjectFilepath();
        //Loading parser model
        InputStream inputStream = null;
        try {
            inputStream = new FileInputStream("data/NLPmodels/en-parser-chunking.bin");
        } catch (FileNotFoundException e) {
            System.out.println("Could not load the Sentence Parser model!");
            throw new RuntimeException(e);
        }
        ParserModel model = null;
        try {
            model = new ParserModel(inputStream);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        //Creating a parser
        Parser parser = ParserFactory.create(model);
        return ParserTool.parseLine(sentence, parser, 1)[0];  // return only the first parse(many parses will be required if there is grammatical structural ambiguity!)
        // todo: syntactic disambiguation to select best parse instead of hardcode the first one, e.g. with CKY algorithm in Chomsky Normal Form
    }

    /**
     * Splits the sentences into chunks. Each chunk has a different 2,3 or more letter characteristic symbo. The first
     * letter signifies where in the chunk this word exists: B=beginning, I=inside and O=end of chunk. The rest of the
     * letter codes can be seen in the table below:
     *<table><tbody><tr><td>S</td><td>Simple declarative clause, i.e. one that is not introduced by a (possible empty) subordinating conjunction or a wh-word and that does not exhibit subject-verb inversion.</td></tr><tr><td>SBAR</td><td>Clause introduced by a (possibly empty) subordinating conjunction.</td></tr><tr><td>SBARQ</td><td>Direct question introduced by a wh-word or a wh-phrase. Indirect questions and relative clauses should be bracketed as SBAR, not SBARQ.</td></tr><tr><td>SINV</td><td>Inverted declarative sentence, i.e. one in which the subject follows the tensed verb or modal.</td></tr><tr><td>SINQ</td><td>Inverted yes/no question, or main clause of a wh-question, following the wh-phrase in SBARQ.</td></tr><tr><td>ADJP</td><td>Adjective Phrase.</td></tr><tr><td>ADVP</td><td>Adverb Phrase.</td></tr><tr><td>CONJP</td><td>Conjunction Phrase.</td></tr><tr><td>FRAG</td><td>Fragment</td></tr><tr><td>INTJ</td><td>Interjection. Corresponds approximately to the part-of-speech tag UH.</td></tr><tr><td>LST</td><td>List marker. Includes surrounding punctuation.</td></tr><tr><td>NAC</td><td>Not a Constituent; used to show the scope of certain prenominal modifiers within an NP.</td></tr><tr><td>NP</td><td>Noun Phrase.</td></tr><tr><td>NX</td><td>Used within certain complex NPs to mark the head of the NP. Corresponds very roughly to N-bar</td></tr><tr><td>PP</td><td>Prepositional Phrase.</td></tr><tr><td>PRN</td><td>Parenthetical Phrase.</td></tr><tr><td>PRT</td><td>Particle. Category for words that should be tagged RP.</td></tr><tr><td>QP</td><td>Quantifier Phrase (i.e. complex measure/amount phrase); used within NP.</td></tr><tr><td>RRC</td><td>Reduced Relative Clause.</td></tr><tr><td>UCP</td><td>Unlike Coordinated Phrase.</td></tr><tr><td>VP</td><td>Verb Phrase.</td></tr><tr><td>WHADJP</td><td>Wh-adjective Phrase. Adjectival phrase containing a wh-adverb, as in how hot.</td></tr><tr><td>WHAHVP</td><td>Wh-adverb Phrase. Introduces a clause with an NP gap. May be null (containing the 0 complementizer) or lexical, containing a wh-adverb such as how or why.</td></tr><tr><td>WHNP</td><td>Wh-noun Phrase. Introduces a clause with an NP gap. May be null (containing the 0 complementizer) or lexical, containing some wh-word, e.g. who, which book, whose daughter, none of which, or how many leopards.</td></tr><tr><td>WHPP</td><td>Wh-prepositional Phrase. Prepositional phrase containing a wh-noun phrase (such as of which or by whose authority) that either introduces a PP gap or is contained by a WHNP.</td></tr><tr><td>X</td><td>Unknown, uncertain, or unbracketable. X is often used for bracketing typos and in bracketing the...the-constructions.</td></tr></tbody></table>
     * The original post for the syntactical parts of speech can be found
     * <a href="https://lists.apache.org/thread/bstlz80ok194cjd6q59lmcv5vnzop3qf">here</a>.
     * @param tags  the tags of the tokens of the sentence, produced by {@link #partsOfSpeechTagger}.
     * @param tokens  the tokens (words) of a sentence.
     * @return  An array of strings, with the description of each word(token) of the given sentece.
     */
    public static String[] sentenceChunker(String[] tags, String[] tokens){
        String projectFilepath = HelperMethods.getProjectFilepath();
        //Loading the chunker model
        InputStream inputStream = null;
        try {
            inputStream = new FileInputStream("data/NLPmodels/en-chunker.bin");
        } catch (FileNotFoundException e) {
            System.out.println("Could not load the sentence chunker model.");
            throw new RuntimeException(e);
        }
        ChunkerModel chunkerModel = null;
        try {
            chunkerModel = new ChunkerModel(inputStream);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        //Instantiate the ChunkerME class
        ChunkerME chunkerME = new ChunkerME(chunkerModel);
        //Generating the chunks
        return chunkerME.chunk(tokens, tags);
    }



    /**
     * Populate the taggedText of a forumPost with the respective NLP fields(POS,lemmas,chunks,language,length).
     * NOTE: Named Entities are specifically and intentionally left out! they re gonna be included in SDO extraction.
     * @param post  a forum post, containing at least text.
     * @return the same post, but enhanced with the taggedText field, containing now the NLP data.
     *              NOTE: the Named Entities are left specifically because they're gonna be executed elsewhere(in SDO extraction)
     */
    public static ForumPost tagForumPost(ForumPost post){
        post.taggedText.originalText = post.dataText;
        String[] tokens = splitToTokens(post.dataText);
        String[] posTags = partsOfSpeechTagger(tokens);
        String[] lemmas = wordLemmatizer(tokens, posTags);
        String[] chunks = sentenceChunker(tokens, posTags);
        post.taggedText.length = tokens.length;
        post.taggedText.language = getLanguage(post.dataText);
        post.taggedText.symbolPercentage = HelperMethods.countPercentageOfLettersVersusSymbols(post.dataText);
        post.taggedText.parse = sentenceConstituencyParser(post.dataText);
        post.taggedText.isComplete = post.taggedText.parse.complete();
        for(int i=0;i<tokens.length;i++) {
            TaggedWord tag = new TaggedWord();
            tag.word= tokens[i];
            tag.lemma = lemmas[i];
            tag.chunk = chunks[i];
            tag.partOfSpeech = posTags[i];
            post.taggedText.tags.add(tag);
        }
        return post;
    }

    //TODO: make it multithreaded!!
    /**
     * Tags a list of forumPosts with the basic NLP data.
     * A wrapper for {@link #tagForumPost(ForumPost)} function, but for a list of posts instead of one.
     * @param posts  an ArrayList of Forum Post objects
     * @return  An arrayList of ForumPost Objects, but NLP annotated(ForumPost.taggedText is populated)
     */
    public static ArrayList<ForumPost> tagForumPostList(ArrayList<ForumPost> posts){
        ArrayList<ForumPost> enhancedPosts = new ArrayList<>();
        for(ForumPost post : posts){
            enhancedPosts.add(tagForumPost(post));
        }
        return enhancedPosts;
    }



}
