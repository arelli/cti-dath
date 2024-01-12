package com.ctidath.selector;

import com.ctidath.dataContainers.ForumPost;
import com.ctidath.helperMethods.HelperMethods;

import java.util.ArrayList;

/**
 * Contains the methods needed to select the CTI-related text from a bunch of data that has been scraped and
 * preprocessed, as a DataContainer type object. It must use simple methods of ranking the posts from 0-100% of value.
 */
public class Selector implements Runnable {
    SelectorConfig config;  /** Holds the configuration of this selector*/
    public ArrayList<ForumPost> forumPosts;  // used only to pass arguments when executing multithreading methods
    public float minCTIRelevance;  // used to pass arguments when executing multithreaded method.
    public int minLength;  // used to pass arguments when executing multithreaded method.
    public float minLetterPercentage;  // used to pass arguments when executing multithreaded method.
    public ArrayList<ForumPost> returnedPosts;  // to pass the return value of each thread, in multithreaded execution.
    public boolean hasFinished;  // used to indicate that a thread has finished its job in multithreaded operation.
    public boolean endThread;  // used to terminate a thread waiting to die;
    public Selector(SelectorConfig config) {
        this.config = config;
    }

    //TODO: use Document Categorizer from OpenNLP!! And make data to train it, too!
    /**
     * This method assesses the CTI-relevance of a piece of text, by counting occurrences of CTI-related keywords.
     * The score is calculated with (totalCharactersMatched/forumPostCharacters)*100%.
     * @param post the forum post object, containing the dataContainers.ForumPost.processedText field which we evaluate
     *             of its CTI relevance. The processedText has passed through stop-word filtering!
     * @return The ForumPost object, but enhanced with the "ctiRelevance" attribute. It is a float 0-100%.
     */
    public ForumPost assignCTIRelevance(ForumPost post){
        String forumPostText = post.dataText;  // I use dataText instead of processed Text, to eliminate posts with a lot of stopwords.
        if (forumPostText.isEmpty()){
            //System.out.println("This forum post was empty.");
            return null;  // indicating an error
        }
        float ctiRelevance =  getCTIRelevanceOfText(forumPostText);
        //post.ctiRelevance = ctiRelevance;  // TODO: phase this field out!(from ForumPost Object), and keep the one below.
        post.taggedText.ctiRelevance = ctiRelevance;

        return post;  // indicating success
    }

    // TODO: create a MaxEnt OpenNLP classifier, or a tf-idf one!(I need a CTI text example dataset to do that)
    /**
     * Returns a number describing how relevant is the provided text to Cyber Threat Intelligence in general.
     * @param text  a String containing text.
     * @return  a float from 0 to 1, with 1 being "all words in the text are CTI relevant", and 0 meaning "none[...]".
     */
    public float getCTIRelevanceOfText(String text){
        ArrayList<String> keywords = this.config.keywords;
        float positiveScore;
        int totalCharactersMatched = 0;
        int occurrences;
        for ( String keyword: keywords){
            occurrences = HelperMethods.countOccurrences(text.toLowerCase(),keyword.toLowerCase());
            totalCharactersMatched += occurrences*keyword.length();

        }
        positiveScore = ((float) totalCharactersMatched /text.length())*100;

        ArrayList<String> antiKeywords = this.config.antiKeywords;
        float negativeScore;
        int totalCharactersMatched2 = 0;
        int occurrences2;
        for ( String keyword: antiKeywords){
            occurrences2 = HelperMethods.countOccurrences(text.toLowerCase(),keyword.toLowerCase());
            totalCharactersMatched2 += occurrences2*keyword.length();

        }
        negativeScore = ((float) totalCharactersMatched2 /text.length())*100;
        return positiveScore - negativeScore;
    }

    /**
     * This method is selecting only the desired posts that are deemed(by the cti-relevance threshold) to be relevant
     * to what we are looking for.
     * @param initialPosts The ArrayList of all the posts we have, and want to sieve through.
     * @param minRelevanceThreshold The % threshold of cti-relevance each post must have to evaluate for selection.
     *                           Caution: 100% means that ALL the words in a post are CTI-related, which is not possible
     *                           under normal use of human language. A good starting point for threshold is 10-15%.
     * @param minimumLength This is the minimum number of words that a post should contain to qualify.
     * @param minimumLetterPercentage  This indicates the minimum percentage of the characters of the post that must be
     *                                 alphabetical, and NOT symbols(eg. 1,[,;,! etc.). Spaces do not count.
     * @return It returns an ArrayList of ForumPosts that contains ONLY the posts that we are interested in. Those posts
     * will be later used to extract CTI information from.
     */
    public ArrayList<ForumPost> postsThreshold(ArrayList<ForumPost> initialPosts, float minRelevanceThreshold
            , int minimumLength, float minimumLetterPercentage) {

        ArrayList<ForumPost> finalPosts = new ArrayList<>();
        ForumPost tempPost;
        for (ForumPost post: initialPosts){
            tempPost = assignCTIRelevance(post);
            if (tempPost==null){
                continue;  // skip this forum post, it was empty.
            }
            if (tempPost.taggedText.ctiRelevance>minRelevanceThreshold &&
                    tempPost.dataText.split("\\s").length>minimumLength
                    && HelperMethods.countPercentageOfLettersVersusSymbols(tempPost.dataText)>minimumLetterPercentage){
                finalPosts.add(tempPost);
            }
        }
        this.returnedPosts = finalPosts;  // this is only to support multithreaded operation later, in postsThresholdMT().
        return finalPosts;
    }

    @Override
    public void run() {
        this.postsThreshold(this.forumPosts, this.minCTIRelevance, this.minLength, this.minLetterPercentage);
        this.hasFinished = true;  // indicate that it has finished its job and it is waiting
        this.endThread = false;  // make it true to let the thread die;
        while(this.endThread){
            try {
                Thread.sleep(1000);  // check every 1 second if a terminate command is received via endThread
            } catch (InterruptedException ignored) {}
        }
    }

    /**
     * A multiThreaded version of the selector, to run faster than the old one.
     * @param initialPosts  The ArrayList of ForumPosts to threshold.
     * @param config  The SelectorConfig to pass to new threads(this method is static, so it doesn't have a this.config).
     */
    public static ArrayList<ForumPost> postsThresholdMT(ArrayList<ForumPost> initialPosts, SelectorConfig config){
        float minRelevanceThreshold = config.minRelevanceThreshold;
        int minimumLength = config.minimumLength;
        int minimumLetterPercentage = config.minimumLetterPercentage;
        int numberOfThreads = config.numberOfThreads;

        ArrayList<ForumPost> allSelectedThreads = new ArrayList<>();
        int chunk = initialPosts.size()/numberOfThreads;
        // create many instances of Selector
        ArrayList<Thread> runningThreads = new ArrayList<>();
        ArrayList<Selector> runningSelectors = new ArrayList<>();
        for(int i=0;i<numberOfThreads;i++){
            Selector tempSelector = new Selector(config);
            // pass the universal arguments(same in all threads)
            tempSelector.minCTIRelevance = minRelevanceThreshold;
            tempSelector.minLetterPercentage = minimumLetterPercentage;
            tempSelector.minLength = minimumLength;
            // distribute the forumPosts evenly(a different part to each thread)
            tempSelector.forumPosts = new ArrayList<ForumPost>(initialPosts.subList((i)*chunk,(i+1)*chunk));
            Thread tempThread = new Thread(tempSelector);
            tempThread.start();
            // hold all the threads and objects in lists for later reference.
            runningSelectors.add(tempSelector);  // hold all the created instances of a selector in this list
            runningThreads.add(tempThread);  // hold all the created (references to) threads in this list
        }
        System.out.println("           Started " + numberOfThreads + " threads. Waiting for them to finish...");

        // check which threads are active, if any. If active but finished, get their returned results. If all exited, finish.
        boolean stayInLoop = true;
        while(stayInLoop){
            stayInLoop=false;  // if it is false until after the for loop, all threads have exited, and we can exit, too.
            // check all the threads if they are still alive...
            for(int i=0;i<numberOfThreads;i++){
                if(runningThreads.get(i).isAlive()){
                    stayInLoop=true;  // ...stay in loop, there is at least one thread still alive...
                    // ...if still alive, check if it has finished its job(and it is waiting)...
                    if(runningSelectors.get(i).hasFinished){
                        // ...if it has finished its job, get the returned forumPosts...
                        allSelectedThreads.addAll(runningSelectors.get(i).returnedPosts);
                        // ...and kill it. Unconventionally.  // todo: check if needs to be done with some Thread functionality.
                        runningSelectors.get(i).endThread=true;
                        System.out.println("           Thread " + i + " has finished, returning "
                                + runningSelectors.get(i).returnedPosts.size() + "/" + chunk + " posts.");
                    }
                }
            }
        }

        return allSelectedThreads;
    }
}
