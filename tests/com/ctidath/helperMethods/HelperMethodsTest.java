package com.ctidath.helperMethods;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class HelperMethodsTest {
    @Test
    void updateScreenText() {
    }

    @Test
    void readListOfWords() {
    }

    @Test
    void printRefresh() {
    }

    @Test
    void writeToFile() {
    }

    @Test
    void readFromFile() {
    }

    @Test
    void countOccurrences() {
    }

    @Test
    void findMinWord() {
        String word1 = "averybigword";
        String word2 = "asmolword";
        Assertions.assertEquals(word2,HelperMethods.findMinWord(word1,word2));
    }

    @Test
    void findWordSimilarity() {
        String word1 = "thisisatext";
        String word2 = "thisisnotatext";
        String word3 = "aranomword";
        String word4 = "anotherrandomword";
        System.out.println(HelperMethods.findWordSimilarity(word1,word2));
        System.out.println(HelperMethods.findWordSimilarity(word3,word4));
    }

    @Test
    void splitSentence(){
        System.out.println(HelperMethods.splitSentence("This is a totally normal sentence."));
    }

    @Test
    void findSentenceSimilarity() {
        String sent1 = "This is a sentence describing the aftermath of a DDoS attack on Facebook servers.";
        String sent2 = " A DDoS attack occurred in Facebook servers last night, as described by Wired.";
//        String sent1 = "the brown frog likes water";
//        String sent2 = "brown frogs like water";
        System.out.println(HelperMethods.findSentenceSimilarity(HelperMethods.splitSentence(sent1)
                ,HelperMethods.splitSentence(sent2)));
        String sent3 = " A normal day on his office work includes 20 miniutes of joking early in the morning with his dog.";
        String sent4 = " Normally, dogs can smell the odour artifacts left on their owner by their activities, such as office work.";
        System.out.println(HelperMethods.findSentenceSimilarity(HelperMethods.splitSentence(sent3)
                ,HelperMethods.splitSentence(sent4)));
    }

    @Test
    void testRootFilepath(){
        HelperMethods.getProjectFilepath();
    }

    @Test
    void testPercentageOfLetters(){
        String testString = "[post 1287/5423] [sentence 9/294]: 0x28 1&1 1,000,000 1.0 1.2.6 1.6 1.7tbps 1.8 10 100 100% 100gb 100gbps 100k 100m 101 106 1099 10gbps 10k 10m 11 120 1230 127.0.0.1 1324 1337 1379 148 150k 1573 1588 1684 1691 1745 1800 1919 1998 1and1 1gb 1gbps 1m 1st 1tb 1tbps 2.0 20 20-50 200 2007 200k 2012 2014 2016 2017 2018 2019 2020 204 20k 21 217 250k 2d 2k 2k19 2m 2nd 3.6.3\n";
        System.out.println(HelperMethods.countPercentageOfLettersVersusSymbols(testString));
        String testString2 = "SE Hacienda St\",\"\",\"Hillsboro\",\"OR\",\"97123\",\"David\",\"Shook\",\"\",\"US\","
        +"\"7448 SE Hacienda St\",\"\",\"Hillsboro\",\"OR\",\"97123\",,,,, \"Credit Card\",\"APPROVED\",\"USD\",\"Steve"
        +"\",\"Kimes\",\"kidtechsteve@gmail.com\",\"9014850013\",\"Steve\",\"Kimes\",\"\",\"US\",\"356 Wolf Run Rd\","
        +"\"\",\"Collierville\",\"TN\",\"38017\",\"Steve\",\"Kimes\",\"\",\"US\",\"356 Wolf Run Rd\",\"\",\"Collierville"
        +"\",\"TN\",\"38017\",\"Visa\",440066,\"4377\",2,2024 ,\"APPROVED\",\"USD\",\"Linda\",\"Cohen-Brookhart\","
        +"\"lcohen563@gmail.com\",\"5636508213\",\"Linda\",\"Cohen-Brookhart\",\"Unitypoint\",\"US\",\"934";
        System.out.println(HelperMethods.countPercentageOfLettersVersusSymbols(testString2));  //SHOULD BE lower than testString.
    }


}