package com.ctidath;

import com.ctidath.controller.Controller;
import com.ctidath.helperMethods.HelperMethods;
import com.ctidath.preprocessor.PreprocessorConfig;
import com.ctidath.selector.SelectorConfig;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.*;
import java.util.Properties;

/**
 * Cyber Threat Intelligence Discovery, Analytics and Threat Hunting
 * The CTI-DATH program (will try to implement) an application that
 * accepts raw html text and outputs STIX2 data!
 *
 * @author  R. Ellinitakis
 * @version 0.1
 * @since   2023-11-20
 */

public class Main {
    public static void main(String[] args) throws IOException, InterruptedException {
        HelperMethods.displayWelcomeMessage();
        //check if arguments have been given
        if (args.length==0){
            System.out.println("[MISSING PARAMETERS!]");
            HelperMethods.displayHelpMenu();
            return;
        }
        // parse the properties
        Properties prop = new Properties();
        String configFilePath = args[0];
        try {
            FileInputStream propsInput = new FileInputStream(configFilePath);

            prop.load(propsInput);
        } catch (FileNotFoundException e) {
            System.out.println("Configuration file at " + configFilePath + " not found, exiting.");
            return;
        } catch (IOException e) {
            System.out.println("Configuration file at " + configFilePath +" cannot be read, exiting.");
            return;
        }

        // Configure the HTML preprocessor...
        PreprocessorConfig breachedConfig = new PreprocessorConfig(prop.getProperty("mainTextIdentifier")
                ,prop.getProperty("authorUsernameIdentifier"),prop.getProperty("userRankingIdentifier")
                ,prop.getProperty("creationDateIdentifier"), prop.getProperty("postBoxIdentifier"));

        //Configure the Post Selector...
        SelectorConfig selectorConfig =
                new SelectorConfig(Integer.parseInt(prop.getProperty("minimumCTIRelevanceThreshold"))
                        ,Integer.parseInt(prop.getProperty("minimumSentenceLengthInWords"))
                        ,Integer.parseInt(prop.getProperty("minimumLetterPercentage"))
                        ,Integer.parseInt(prop.getProperty("numberOfThreads")));

        // Run the controller...
        Controller myController = new Controller(prop.getProperty("domainNameOfServer"),prop.getProperty("elasticSearchPort")
                ,prop.getProperty("ACHECrawlerPort"),Integer.parseInt(prop.getProperty("bufferSize"))
                ,Integer.parseInt(prop.getProperty("ControllerCycleDurationInMinutes"))
                ,prop.getProperty("nameOfCrawler"),prop.getProperty("crawlerSeed"),breachedConfig,selectorConfig);

        while(true) {
            myController.runAsServerWithIntervals();
        }
   }
}