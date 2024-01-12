package com.ctidath.controller;

import com.ctidath.dataContainers.ForumPost;
import com.ctidath.nlp.NLPMethods;
import com.ctidath.preprocessor.Preprocessor;
import com.ctidath.preprocessor.PreprocessorConfig;
import com.ctidath.preprocessor.dataSource.RESTHandler;
import com.ctidath.selector.SelectorConfig;
import com.ctidath.text2stix.scoExtraction.SCOExtractor;
import com.ctidath.text2stix.sdoExtraction.SDOExtractor;
import com.ctidath.text2stix.textToSTIX;

import java.sql.SQLOutput;
import java.util.ArrayList;
import java.util.concurrent.TimeUnit;

import static com.ctidath.selector.Selector.postsThresholdMT;

/**
 * This is where the main logic of the CTI-DATH project is implemented.
 */
public class Controller {
    String domainNameOfServer;
    String elasticsearchPort;  // tODO: pass it as argument in called functinos, and use it
    String crawlerPort;  // TODO: pass it as argument in called functions, and use it
    int bufferSize;  // the buffer that contains the data to/from the elastic database, // TODO: pass it as argument in called functions, and use it
    String nameOfCrawler;
    String crawlingSeed;
    int cycleDuration;
    SelectorConfig selectorConfig;
    PreprocessorConfig preprocessor;

    public Controller(String domainNameOfServer, String elasticsearchPort, String crawlerPort, int bufferSize,
                      int cycleDurationMinutes, String nameOfCrawler, String crawlingSeed,
                      PreprocessorConfig preprocessor, SelectorConfig selectorConfig){
        this.domainNameOfServer = domainNameOfServer;
        this.elasticsearchPort = elasticsearchPort;
        this.crawlerPort = crawlerPort;
        this.bufferSize = bufferSize;
        this.cycleDuration = cycleDurationMinutes;
        this.nameOfCrawler = nameOfCrawler;
        this.crawlingSeed = crawlingSeed;
        this.preprocessor = preprocessor;
        this.selectorConfig = selectorConfig;
    }

    public void runAsServerWithIntervals(){

        // start ACHE
        System.out.println("[CONTR] Starting Crawl \""+this.nameOfCrawler+"\" with seed "+this.crawlingSeed);
        RESTHandler.startCrawl(this.domainNameOfServer,this.nameOfCrawler,this.crawlingSeed);

        // wait for cycleDuration miniutes...
        System.out.println("[CONTR] Waiting for "+this.cycleDuration+" minutes for the crawl to complete...");
        try {
            TimeUnit.MINUTES.sleep(this.cycleDuration);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        // stop ACHE
        System.out.println("[CONTR] Done. Stopping crawler \""+this.nameOfCrawler+"\"");
        RESTHandler.stopCrawl(this.domainNameOfServer,this.nameOfCrawler);

        // get data from last crawl (from last hour, if the interval is an hour)
        System.out.println("[CONTR] Pulling crawler JSON Data from elasticsearch @"+this.domainNameOfServer);
        String postsInJSON = RESTHandler.getLatestCrawledWebsites(this.domainNameOfServer,"ache-data",this.cycleDuration,1000);
        ArrayList<String> postsHTMLList = RESTHandler.getCrawledHTMLfromJSON(postsInJSON);
        System.out.println("[CONTR] Pulled " + postsHTMLList.size()+" crawled websites.");

        // delete data from latest crawl, it is not needed
        System.out.println("[CONTR] Deleting all data from elasticsearch index ");
        RESTHandler.deleteAllDocumentsOfIndex(this.domainNameOfServer,"ache-data");

        // preprocess them
        System.out.println("[CONTR] Running the preprocessor for the HTML data...");
        Preprocessor breachedPreprocessor = new Preprocessor(this.preprocessor);
        ArrayList<ForumPost> allPosts = breachedPreprocessor.extractPostFields(postsHTMLList);

        // define which are CTI-related
        System.out.println("[CONTR] Running the CTI-Relevant post selector...");
        ArrayList<ForumPost> selectedPosts = postsThresholdMT(allPosts,selectorConfig);

        // tag them(NLP,SDOs,SROs etc)
        System.out.println("[CONTR] Tagging all the text data..");
        ArrayList<ForumPost> taggedPosts = NLPMethods.tagForumPostList(selectedPosts);
        taggedPosts = SCOExtractor.getSCOsFromPosts(taggedPosts);
        taggedPosts = SDOExtractor.getSDOsFromPosts(taggedPosts);

        //     > write those to the elasticsearch(possibly, convert to STIX, and upload STIX.
        System.out.println("[CONTR] Posting all the tagged objects to Elasticsearch @"+this.domainNameOfServer);
        for(ForumPost post: taggedPosts){
            RESTHandler.pushDocumentToAnIndex(this.domainNameOfServer,"tagged-posts",post.toJSONString());
            String STIXbundle = textToSTIX.toSTIXBundle(post).toString();
            RESTHandler.pushDocumentToAnIndex(this.domainNameOfServer,"stix-bundles",STIXbundle);
        }

                //             > get CTI-related data from elastic(possibly)
                //         convert them to STIX bundles
        //     > write those to the elasticsearch(possibly)


        // DISSEMINATE STIX using OpenTAXII
        String taxiiCollectionId = RESTHandler.getTAXIIServerCollectionURL(domainNameOfServer,"9000");
        System.out.println("[CONTR] Posting all the tagged objects to the OpenTAXIIserver @"+this.domainNameOfServer);

        for(ForumPost post: taggedPosts){
            String postEnvelope = textToSTIX.toSTIXBundle(post).toTAXIIEnvelope();  // TAXII accepts "envelopes", not Bundles.
            RESTHandler.postSTIXobjectsToTAXII(domainNameOfServer,"9000",taxiiCollectionId,postEnvelope);
        }
        System.out.println("[CONTR] Posted STIX data from " + taggedPosts.size() + " posts.");
    }
}
