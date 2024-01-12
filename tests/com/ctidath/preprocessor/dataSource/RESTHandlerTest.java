package com.ctidath.preprocessor.dataSource;

import com.ctidath.dataContainers.ForumPost;
import com.ctidath.nlp.NLPMethods;
import com.ctidath.text2stix.sdoExtraction.SDOExtractor;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.testng.internal.IResultListener2;

import java.util.ArrayList;

import static com.ctidath.preprocessor.dataSource.RESTHandler.getCrawledHTMLfromJSON;
import static com.ctidath.preprocessor.dataSource.RESTHandler.getLatestCrawledWebsites;

class RESTHandlerTest {
    String testServerDomainName = "http://localhost";
    String crawlerName = "test_crawler";

    // Tests remotely starting a crawl on the ACHE server.
    @Test
    void testStartingACHEFromRESTAPI(){
        RESTHandler.startCrawl(testServerDomainName, crawlerName,"https://0x00sec.org/");
    }

    // Test remotely stopping a Crawl from the ACHE server.
    @Test
    void testStoppingACHEFromRESTAPI(){
        RESTHandler.stopCrawl(testServerDomainName,crawlerName);
    }

    // Tests if we can get the ACHE Crawler data from the last hour, from the Elasticsearch instance, through REST.
    @Test
    void testGettingCrawledWebsitesFromLastHour() {
        System.out.println(getLatestCrawledWebsites(testServerDomainName,"ache-data",60,10));
    }

    // Test the ability of getCrawledHTMLfromJSON() to extract the HTML field from the list of documents that ACHE
    // produces and stores in the Elasticsearch instance.
    @Test
    void testParsingOfJsonStringsToHTML(){
        ArrayList<String> test;
        test = getCrawledHTMLfromJSON(getLatestCrawledWebsites(testServerDomainName,"ache-data",1,100));

        for(String html : test){
            System.out.println("\nRAW_HTML: " + html);
        }
        System.out.println("total websites: " + test.size());
    }

    // this test is here just to test hoe json.simple parsing works.
    @Test
    void testParsingOfJsonStringToJsonObject() throws ParseException {
        String testJSONString = """
                {"menu": \s
                  { \s
                  "id": "file", \s
                  "value": "File", \s
                  "popup": { \s
                    "menuitem": [ \s
                      {"value": "New", "onclick": "CreateDoc()"}, \s
                      {"value": "Open", "onclick": "OpenDoc()"}, \s
                      {"value": "Save", "onclick": "SaveDoc()"} \s
                    ] \s
                  } \s
                }} \s
                """;
        JSONParser parser = new JSONParser();
        JSONObject json = (JSONObject) parser.parse(testJSONString);
        JSONObject menuObject = (JSONObject) json.get("menu");
        System.out.println(menuObject);
        JSONObject popupItem = (JSONObject) menuObject.get("popup");
        JSONArray menuArray = (JSONArray) popupItem.get("menuitem");
        JSONObject menuItem = (JSONObject) menuArray.get(2);
        System.out.println(menuItem);
        System.out.println(menuItem.get("onclick"));
    }

    // Test the ability to upload a document(e.g. a ForumPost in JSON format) to the Elasticsearch instance through REST.
    @Test
    void testUploadingAForumPostToElasticsearch(){
        //create dummy post
        ForumPost testPost = new ForumPost("This is a test forum post, created only to serve the mighty Tests");
        testPost.source = "https://www.imnotawebpage.com/thisisnotadirectory";
        testPost.author = "Probably not a Person Amigos";
        testPost.date = "15-07-2022";
        // tag the post...
        ArrayList<ForumPost> listOfPosts = new ArrayList<>();
        listOfPosts.add(testPost);
        ArrayList<ForumPost> taggedPosts = NLPMethods.tagForumPostList(listOfPosts);
        taggedPosts = SDOExtractor.getSDOsFromPosts(taggedPosts);
        ForumPost taggedPost = taggedPosts.getFirst();
        // convert it to JSON string...
        String jsonOutput = taggedPost.toJSONString();
        System.out.println(jsonOutput);

        String response = RESTHandler.pushDocumentToAnIndex(testServerDomainName, "test_index", jsonOutput);
        System.out.println(response);
        Assertions.assertNotEquals(response,null);
        Assertions.assertEquals(response.toString(),"201");  // indicating HTTP success
    }

    @Test
    void testDeletingAnIndex(){
        String result = RESTHandler.deleteAllDocumentsOfIndex(testServerDomainName,"tagged-posts");
        //Assertions.assertEquals("201", result);
    }

    @Test
    void testGettingMetricsOfCrawler(){
        System.out.println(RESTHandler.getMetricsOfCrawler(testServerDomainName,"test_crawler_2"));
    }

    @Test
    void testGettingStatusOfCrawler(){
        System.out.println(RESTHandler.getStatusOfCrawler(testServerDomainName,"test_crawler_2"));
    }

    @Test
    void testGettingCollectionOfTAXIIServer(){
        System.out.println(RESTHandler.getTAXIIServerCollectionURL("http://localhost","9000"));
    }

    @Test
    void testPushingTAXIIEnvelopeToServer(){
        String collectionUrl = RESTHandler.getTAXIIServerCollectionURL("http://localhost","9000");
        String stixEnvelope = """
                {
                  "objects": [
                     {
                                 "type": "identity",
                                 "spec_version": "2.1",
                                 "id": "identity--1621d4d4-b67d-41e3-9670-f01faf20d111",
                                 "created": "2015-05-10T16:27:17.760Z",
                                 "modified": "2015-05-10T16:27:17.760Z",
                                 "name": "Adversary Bravo",
                                 "description": "Adversary Bravo is a threat actor that utilizes phishing attacks.",
                                 "identity_class": "unknown"
                             },
                             {
                                 "type": "relationship",
                                 "spec_version": "2.1",
                                 "id": "relationship--d44019b6-b8f7-4cb3-837e-7fd3c5724b87",
                                 "created": "2020-02-29T18:18:08.661Z",
                                 "modified": "2020-02-29T18:18:08.661Z",
                                 "relationship_type": "uses",
                                 "source_ref": "threat-actor--9a8a0d25-7636-429b-a99e-b2a73cd0f11f",
                                 "target_ref": "malware--d1c612bc-146f-4b65-b7b0-9a54a14150a4"
                             }
                  ]
                }
                """;
        String response = RESTHandler.postSTIXobjectsToTAXII("http://localhost","9000", collectionUrl,stixEnvelope);
        System.out.println(response);
    }
}