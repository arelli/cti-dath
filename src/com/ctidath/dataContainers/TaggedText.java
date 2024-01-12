package com.ctidath.dataContainers;

import opennlp.tools.parser.Parse;

import java.util.ArrayList;

public class TaggedText {
    // general characteristics of the sentence
    public String originalText = "";

    public Parse parse;

    public boolean isComplete;  // tells us if it is a grammatically complete sentence!  TODO: check how it works! cause it doesnt seem to.

    public String language = "";
    public int length = 0;  // in number of words
    public float ctiRelevance = 0;  // how relevant to cyber threat intelligence the sentence is

    // specific characteristics of each word.
    public ArrayList<TaggedWord> tags;  // the respective words of the text

    public double symbolPercentage;  // the percentage of readable characters vs symbols

    // TODO: SPLIT THE TEXT TO SENTENCES!(and let every nlp operation operate on sentences!
    public TaggedText() {
        this.tags = new ArrayList<TaggedWord>();
    }


    public void print(){
        System.out.println("\nOriginal Text:" + this.originalText);
        StringBuffer parsedSentence = new StringBuffer();
        this.parse.show(parsedSentence);
        System.out.println("Parsed sentence:" + parsedSentence);
        System.out.println("Grammatically complete:" + this.isComplete);
        System.out.println("Language: " + this.language);
        System.out.println("Length of sentence: " + this.length);
        System.out.println("CTI relevance: " + this.ctiRelevance);
        System.out.println("Symbol Percentage: " + this.symbolPercentage);
        for(TaggedWord tt : this.tags){
            tt.print();
        }
    }

}
