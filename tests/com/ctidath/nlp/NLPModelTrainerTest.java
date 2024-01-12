package com.ctidath.nlp;
import java.nio.file.Files;
import java.nio.file.Paths;

import com.ctidath.helperMethods.HelperMethods;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;

import static com.ctidath.nlp.NLPModelTrainer.*;
import static org.junit.jupiter.api.Assertions.*;

class NLPModelTrainerTest {

    /**
     *  It should generate a URL that when pasted into a browser, returns a JSON representation of the search results.
     */
    @Test
    void testGetGoogleAPISearchURL() {
        NLPModelTrainer myTrainer = new NLPModelTrainer("");
        System.out.println(myTrainer.getGoogleAPISearchURL("anubis","d06b63e5623b14ba3",
            "AIzaSyAUNaMEcx0C6k8lHlqL","anubis","malware"));
    }

    /**
     * it should return up to 10 links relevant to the query, containing the exactTerm.
     */
    @Test
    void testGetCrawlingSeeds() {
        NLPModelTrainer myTrainer = new NLPModelTrainer("");
        ArrayList<String> seeds = myTrainer.getCrawlingSeeds("test query","d06b63e5623b14ba3","AIzaSyAU5Hc8uMqCbGjtiBedOIMGPlYDS2gCb3M"
                ,"","",0);
        assert seeds != null;
        for(String seed:seeds){
            System.out.println(seed);
        }

    }

    @Test
    void testSaveWebpageToFile() {
    }

    /**
     * Tests the operation of the single-threaded, training data gathering method. It goes to Google Search API, searches
     * for a bunch of terms(provided in a .txt file in keywordsPath), downloads the first linksPerKeyword results, and
     * saves them as HTML files. It then searches through these HTML files for human-authored text sentences containing
     * the keyword, and tags them in accordance with OpenNLP model training rules, and outputs the training data in
     * a file at htmlDataFilePath.
     * @throws IOException  if some of the files/directories cannot be found
     * @throws InterruptedException  if the Thread.sleep() inside the method fails for some reason.
     */
    @Test
    void testGenerateTrainingDataFromKeywords() throws IOException, InterruptedException {
        NLPModelTrainer myTrainer = new NLPModelTrainer("malware");
        // initialize my (free account) google API keys, to bruteforce each one of them.
        myTrainer.googleAPIkeys= new String[]{"AIzaSyAUNaMEcx0C6k8lHlqL-24LAWJDrnR09HI", "AIzaSyCJU9zKm7V-yuH-oorn3fOl_2r5xT6fI6g",
                "AIzaSyC8FbI3Ain7vo34xsL0Y_8IebMokLpIWlo", "AIzaSyAjRnK6atbP5BBvJz3xNHv9K6ezIBWZHGo", "AIzaSyAsJN-yyzoHLh-RWE3XSuXNZDWzlNfWBgQ"
                , "AIzaSyC3Y5zs_u-HMLaTNiPwMLBh9mfCaUY9WMY", "AIzaSyAU5Hc8uMqCbGjtiBedOIMGPlYDS2gCb3M", "AIzaSyAQo7ioB5YORrtjgoMPQ7ryRkXu92gzPeA"
                , "AIzaSyBObSqomwTUttVwfD47ChhHCSi58LQ9I8Q", "AIzaSyCzzkJBzdYG56COoS49d5M-ldirldoePcc", "AIzaSyA0EK2FSFKiQYzZNj6NS5o3-59nePzLcVg"
                , "AIzaSyAebTXUFEYdmctjGODTNC2PIBvdPw0crLA", "AIzaSyBHjobBbjDfth_tcR526lxKERq0CnxCH9k", "AIzaSyBBMmF3wzou27j7v5RaleJRmM_eKdEl-1g"
                , "AIzaSyAjQKROFXOjQAR2_xoh64WPvf-CmVTGnu8", "AIzaSyDtgw_fu0b0Q8RNsN1Q4N5IvHEN40aeVtg", "AIzaSyDMumJcWfXYpN4m_2YA8QXyWFUCO8Walas"
                , "AIzaSyCtND9t77cvQAC6Ptu5G4u9dC_nl4-Pz_U", "AIzaSyCEtbh4YmSFGY4T6bqVfTsz3sYilUf6h6o", "AIzaSyDU5HHh9TaCQ7h0XNEC_1MNL61Ti-OZqao"
                , "AIzaSyB5LpzjJc_KzAuChLwcqCKEmuaMx_D5_zM", "AIzaSyDZlb8edxqtTZxgmN9aqjqTNFHZ7qItoHM"};
        String cx1 = "d06b63e5623b14ba3";
        String cx2 = "9370991055f254579";
        myTrainer.googleCxKeys = new String[]{cx1,cx1,cx1,cx1,cx1,cx1,cx1,cx1,cx1,cx1,cx1,cx1,cx2,cx2,cx2,cx2,cx2,cx2,cx2,cx2,cx2,cx2};

        String keywordsPath = HelperMethods.getProjectFilepath()+"/text2stix/sdoExtraction/known_malware_names.txt";
        String htmlDataFilePath = HelperMethods.getProjectFilepath() + "/nlp/NLPmodels/malware_training_data/";
        myTrainer.generateTrainingDataFromKeywords(keywordsPath,htmlDataFilePath,50,false,false);
    }

    @Test
    void testTrainOpenNLPModel() throws IOException {
        NLPModelTrainer myTrainer = new NLPModelTrainer("malware");
        myTrainer.trainOpenNLPModel("src/com/ctidath/text2stix/sdoExtraction/knowledge base" +
                "/[TRAININGDATA_for_malware]_lowercase_malware.txt","src/com/ctidath/nlp/NLPmodels" +
                "/[MODEL_for_malware].bin");
    }

    /**
     * Tests the multithreading operation of data gathering. It is very fast compared to single thread. Unfortunately, it
     * consumes my daily quotas in an instant. But it works!. It is just generating way fewer results, because of hitting
     * the quotas(limits) of Google MUCH faster. Serial operation might last 24-48hrs and gather 20-40K training sentences,
     * while this multithreaded one can run for 20 mins and gather 3-6K training sentences. It can be re-run in 24hrs.
     * Also, unfortunately the results are written in a different folder, by each thread, and must be stitched together
     * by hand. There is no implemented waiting and message mechanism to get back all the data in one piece.
     * ->NOTE: in file-only operation(alreadyHasFiles=true) it works perfectly! and very fast too 25K HTML files(7GB),
     * can be analyzed in just 2.5 hours!
     */
    @Test
    void testMultiThreadingOperationOnDownloadedFiles() {
        String keywordsPath = HelperMethods.getProjectFilepath()+"/text2stix/sdoExtraction/knowledge base/known_malware_names.txt";
        String htmlDataFilePath = HelperMethods.getProjectFilepath() + "/nlp/NLPmodels/malware_training_data/";
        NLPModelTrainer.generateTrainingDataFromKeywordsMT(7,null,null
                , keywordsPath,htmlDataFilePath,"malware",true);
    }
}