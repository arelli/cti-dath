package com.ctidath.selector;

import com.ctidath.helperMethods.HelperMethods;

import java.io.IOException;
import java.util.ArrayList;


/**
 * Holds the configuration variables for the Selector class. It also holds the CTI-related keywords list, that we will
 * use to rank the posts from CTI-related to unrelated.
 */

public class SelectorConfig {
    public ArrayList<String> keywords;
    public int minRelevanceThreshold;
    public int minimumLength;  // in words! not letters
    public int minimumLetterPercentage;
    public int numberOfThreads;
    public ArrayList<String> antiKeywords;
    public SelectorConfig(int minRelevanceThreshold,int minimumLength,int minimumLetterPercentage,int numberOfThreads){
        updateKeywords();
        this.minimumLength = minimumLength;
        this.minimumLetterPercentage = minimumLetterPercentage;
        this.minRelevanceThreshold = minRelevanceThreshold;
        this.numberOfThreads = numberOfThreads;
    }
    public SelectorConfig(){
        updateKeywords();
    }

    /**
     * This function updates the internal CTI keyword list from the file keywords.csv that is in the same folder(packet)
     * It IS dependent on the location of this exact file. For the time being, it is also dependent on the absolute path
     * of the file. This NEEDS to change in the future to ensure compatibility between systems.
     */
    private void updateKeywords(){
        String projectFilepath = HelperMethods.getProjectFilepath();
        String fileName = "data/keywords.csv";
        this.keywords = HelperMethods.readListOfWords(fileName);
        String fileName2 = "data/anti-keywords.csv";
        this.antiKeywords = HelperMethods.readListOfWords(fileName2);

    }

}
