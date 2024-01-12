package com.ctidath.helperMethods;

import com.ctidath.dataContainers.ForumPost;

import java.io.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Scanner;

/**
 * This is a package/class that contains helper methods, that play a generic role in all parts of the app.
 */
public class HelperMethods {
    /**
     * Presents a line of text on the screen the first time. If called b2b, it will update this last printed line.
     * @param screenText the string we want to present on the screen
     */
    public static void updateScreenText(String screenText){

    }
    /*
    * TODO: write a function that displays a line of text on the terminal, and deletes the previous one. IT will be used
    * for displaying the current process of each task, as they can run for several minutes each.
    */

    /**
     * Reads a list of words from a text file, with \n as the denominator.
     * @param filepath  The <b> absolute</b> filepath of the file we want to read.
     * @return  An ArrayList of Strings, containing each line of the file.
     */
    public static ArrayList<String> readListOfWords(String filepath){
        ArrayList<String> words = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filepath))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.isEmpty() && line.charAt(0)!='#') {
                    words.add(line);
                }
            }
            return words;
        } catch (IOException e) {
            System.out.println("Couldn't read file at " + filepath + " .");
            throw new RuntimeException(e);
        }
    }

    /**
     * A function that hopefully prints some text while deleting the old content of the screen!
     * @param inputString The string you want to print. Leave empty (" ") if you want to just delete old content
     * @param prevStringLength  the length of the previous string, you want to clear of the screen. If there is no
     *                          previous content on the screen, leave 0.
     */
    public static void printRefresh(String inputString,int prevStringLength){
        System.out.println(inputString);
        System.out.println("\r");
        for(int a=0; a<prevStringLength; a++) {
            //System.out.println(" ");  // TODO: remove if run in a real terminal. Causes problems in intellij terminal.
        }
        System.out.println("\r");
    }

    /**
     * (over)Writes or appends the specified string to a file.
     * @param fileName The filename and path of the file to be created.
     * @param stringToWrite  The string to be written
     * @param append  True = append mode, False = overwrite mode.
     */
    public static void writeToFile(String fileName, String stringToWrite, boolean append) {
        try {
            FileWriter myWriter = new FileWriter(fileName,append);
            myWriter.write(stringToWrite);
            myWriter.close();
        } catch (IOException e) {
            System.out.println("An error occurred when trying to write to " + fileName + " .");
            e.printStackTrace();
        }
    }

    public static String readFromFile(String fileName) {
        try {
            File myObj = new File(fileName);
            Scanner myReader = new Scanner(myObj);
            String allText = "";
            while (myReader.hasNextLine()) {
                allText = allText + myReader.nextLine() + "\n";
            }
            myReader.close();
            return allText;
        } catch (FileNotFoundException e) {
            System.out.println("An error occurred when reading from " + fileName);
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Counts the occurrences of a string inside a given text. Also works for substrings.
     * @param postText  the whole text of interest
     * @param keyword  the keyword we look for inside the text.
     * @return  the (integer) amount of occurences of this particular keyword.
     */
    public static int countOccurrences(String postText, String keyword){
        int count = 0, index = 0;
        while ((index = postText.indexOf(keyword, index)) != -1) {
            count++;
            index += keyword.length();
        }
        return count;
    }

    /**
     * Returns the smaller word(by length()).
     * @param word1  the first word argument
     * @param word2  the second word argument
     * @return  the smaller word, as a String.
     */

    public static String findMinWord(String word1, String word2){
        if(word1.length()<word2.length()){
            return word1;
        }
        else {
            return word2;
        }
    }

    /**
     * Find the similarity between two words, by trying to match their letters.
     * @param word1  the first word argument
     * @param word2  the second word argument
     * @return  a number from 0 to 1, expressing similarity.
     */

    public static double findWordSimilarity(String word1, String word2){
        double similarity;
        String smallerWord = findMinWord(word1, word2);
        int sameCharacterCounter = 0;
        for(int i=0; i < (smallerWord.length()-1); i++){
            if (word1.charAt(i)==word2.charAt(i)){
                sameCharacterCounter +=1;
            }
        }
        double medianLength = ((double)word1.length()+(double)word2.length())/2;
        similarity = sameCharacterCounter/medianLength;
        return similarity;
    }

    /**
     * Tokenizes the sentence with whitespace as a delimiter.
     * @return an ArrayList of Strings, each one representing a token.
     */
    public static ArrayList<String> splitSentence(String sentence){
        sentence = sentence.replace(".","");
        sentence = sentence.replace(",","");
        sentence = sentence.replace("-","");
        sentence = sentence.replace(":","");
        sentence = sentence.replace("/","");
        String[] words = sentence.split("\\s+");
        return new ArrayList<>(Arrays.asList(words));
    }

    /**
     * Statistical way to find similarity between sentences. Compares the word similarities.
     * @param sentence1  the first sentence argument
     * @param sentence2  the second sentence argument
     * @return  a number from 0 to 1, expressing confidence in similarity.
     */
    public static double findSentenceSimilarity(ArrayList<String> sentence1, ArrayList<String> sentence2){
        double similarity;
        double similarityCounter=0;
        for(String word1: sentence1){
            for(String word2: sentence2){
                similarityCounter += findWordSimilarity(word1, word2);
            }
        }
        double wordsCounter = (double) (sentence1.size() + sentence2.size()) /2;
        if(wordsCounter>0) {
            similarity = similarityCounter / wordsCounter;
            return similarity;
        }
        else{
            return -1;
        }
    }

    /**
     * Finds the <b>absolute</b> project filepath, so that it can be concatenated with relative paths.
     * @return  The path of the base package, com.ctidath. For example, the <b>selector</b>
     * packet can be accessed with <i>getProjectFilepath() + "\\selector\\file.txt"</i>.
     */
    public static String getProjectFilepath(){
        // get the root of the project, and add the package structure!
        return new File("").getAbsolutePath() + "\\src\\com\\ctidath";
    }

    /**
     * Used to pretty-print NLP data in {@link #NLPMethods.printAllNLPInfo}. It prints
     * N characters, whatever the length og the toPrint string is(given it is smaller than N). It does that by adding
     * the proper amount of whitespaces in the end.
     * @param toPrint  A string that needs to be printed in an aligned manner
     * @param letters  The number of letters you need the string to be.
     * @return   The formatted string.
     */
    public static String getNLetters(String toPrint, int letters){
        int remainingLetters = letters-toPrint.length();
        if (remainingLetters<0)
            return "error";

        StringBuilder toPrintBuilder = new StringBuilder(toPrint);
        toPrintBuilder.append(" ".repeat(Math.max(0, remainingLetters)));
        toPrint = toPrintBuilder.toString();
        return toPrint;
    }

    /**
     * A method that finds the percentage of alphabetical plain-text symbols in a string. A high percentage, may indicate
     * real human-made content, while a small percentage might indicate a bot post or an automatic ad.
     * @param inputString  The input sentence.
     * @return  the percentage of plaintext characters from 0 to 100, in a double format.
     */
    public static double countPercentageOfLettersVersusSymbols(String inputString){
        inputString = inputString.replace(" ", "");
        char[] charArray = inputString.toCharArray();
        int loopCycles = inputString.length();
        double characterCounter = 0;
        for(int i = 0; i<loopCycles; i++){
            if(Character.isLetter(charArray[i])) {
                characterCounter += 1;
            }
        }
        return (characterCounter/loopCycles)*100;
    }

    /**
     * Escapes all special characters in a text. Used to write un-escaped text to JSON files.
     * @param inputString
     * @return  a string, but with all the special characters escaped.
     */
    public static String escapeMetaCharacters(String inputString){
        final String[] metaCharacters = {"\\","$"};
        for (String metaCharacter : metaCharacters) {
            if (inputString.contains(metaCharacter)) {
                inputString = inputString.replace(metaCharacter, "\\" + metaCharacter);
            }
        }
        return inputString;
    }

    // TODO: complete the methods below!
    public static void writeArrayListToFile(ArrayList<ForumPost> posts, String path) {
        FileOutputStream fos = null;
        try {
            fos = new FileOutputStream(path);
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }
        ObjectOutputStream out = null;
        try {
            out = new ObjectOutputStream(fos);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        try {
            out.writeObject(posts);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static void displayHelpMenu(){
        System.out.println("To start cti-dath, you need to provide the configuration file location as an argument, for example:" +
                "\njava -jar cti-dath.jar data/config.properties \nIn this file, you can describe how you want cti-dath to run.");
    }

    public static void displayWelcomeMessage(){
        System.out.println("""
                          
                          
                          .    ||         '||            .   '||     \s
                  ....  .||.  ...       .. ||   ....   .||.   || ..  \s
                .|   ''  ||    ||     .'  '||  '' .||   ||    ||' || \s
                ||       ||    ||     |.   ||  .|' ||   ||    ||  || \s
                 '|...'  '|.' .||.    '|..'||. '|..'|'  '|.' .||. ||. CTI Discovery, Analytics & Threat Hunting Platform v0.1\s
                                                                                                         by R. Ellinitakis.
                """);
    }
}
