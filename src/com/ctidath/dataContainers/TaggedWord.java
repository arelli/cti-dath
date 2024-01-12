package com.ctidath.dataContainers;

import java.util.ArrayList;

import static com.ctidath.helperMethods.HelperMethods.getNLetters;

public class TaggedWord {

    public String word = "";  // the actual word
    public String lemma = "";  // the most simplified version of the word
    public String chunk = "";  // the part of the sentence
    public String partOfSpeech = "";  // the general part of speech of the  word, e.g. noun or verb
    public ArrayList<String> namedEntities ;  // the list of all named entities that this word matches
    public ArrayList<String> cyberObservables;  // the STIX CyberObservables are saved here


    public TaggedWord() {
        this.namedEntities = new ArrayList<String>();
        this.cyberObservables = new ArrayList<String>();
    }

    public void print(){  // prints te words vertically: one word per line, with its tags on the right
        System.out.print(getNLetters(this.word,30));
        System.out.print(getNLetters(this.lemma,30));
        System.out.print(getNLetters(this.chunk,8));
        System.out.print(getNLetters(this.partOfSpeech,6));
        for(String co : this.cyberObservables){
            if(!co.isEmpty())
                System.out.print(getNLetters(co,22));
        }
        for(String ne : this.namedEntities){
            if(!ne.isEmpty())
                System.out.print(getNLetters(ne,22));
        }
        System.out.println();
    }
}
