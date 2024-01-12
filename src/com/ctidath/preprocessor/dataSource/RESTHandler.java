package com.ctidath.preprocessor.dataSource;

import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpClient;
import java.io.IOException;
import java.util.ArrayList;

import org.json.simple.JSONObject;
import org.json.simple.JSONArray;
import org.json.simple.parser.ParseException;
import org.json.simple.parser.JSONParser;

/**
 * RESTHandler handles REST requests to both ACHE Crawler(to start/stop/query its state) and Elasticsearch (e.g. to
 * retrieve crawled webpages), using the internal java.net.HttpClient.
 */

public class RESTHandler {

    /**
     * Uses the ACHE REST API to initiate a crawl on a running server.
     * @param name  The name(unique) of the crawl session. If already exists, the same crawl continues.
     * @param seed  The seed website(where the crawl begins)
     * @return the response of the server, also in JSON format.
     */
    public static String startCrawl(String domain_name, String name, String seed){
        String postBody = "{ \"crawlType\": \"DeepCrawl\", " +  // TODO: Use Gson or similar to structure it!
                  "\"seeds\": [\"" + seed + "\"],"+
                  "\"model\": null}";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(domain_name + ":8081/crawls/"+ name + "/startCrawl"))
                .POST(HttpRequest.BodyPublishers.ofString(postBody))
                .build();
        HttpResponse<String> response = null;
        try {
            response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
        assert response != null;
        String responseString = response.body();
        System.out.println(responseString);
        return responseString;
    }


    /**
     * Stops a running crawl, using the REST HTTP client of ACHE crawler.
     * @param name  The (exact) name of the running crawler.
     * @return  the response of the server(in JSON).
     */
    public static String stopCrawl(String domain_name, String name){
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(domain_name + ":8081/crawls/"+ name + "/stopCrawl"))
                .GET()
                .build();
        HttpResponse<String> response = null;
        try {
            response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
        assert response != null;
        String responseString = response.body();
        System.out.println(responseString);
        return responseString;
    }

    /**
     * Gets the STATUS of a certain crawler instance running(or stopped!) on the ACHE server, in JSON format.
     * @param domainName  the domain name of the ACHE server instance.
     * @param crawlerName the (exact) name of the crawler
     * @return A JSON string containing all the info of that particular crawl.
     */
    public static String getStatusOfCrawler(String domainName, String crawlerName){
        HttpResponse<String> response = null;
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(domainName + ":8081/crawls/"+ crawlerName + "/status"))
                .GET()
                .build();
        try {
            response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
        assert response != null;
        return response.body();
    }

    /**
     * Gets the metrics of a certain crawler instance running(or stopped!) on the ACHE server, in JSON format.
     * @param domainName  the domain name of the ACHE server instance.
     * @param crawlerName the (exact) name of the crawler
     * @return A JSON string containing all the info of that particular crawl.
     */
    public static String getMetricsOfCrawler(String domainName, String crawlerName){
        HttpResponse<String> response = null;
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(domainName + ":8081/crawls/"+ crawlerName + "/metrics"))
                .GET()
                .build();
        try {
            response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
        assert response != null;
        return response.body();
    }

    /**
     * Returns ALL the documents crawled by ACHE the last hour, using a REST API call to the running Elasticsearch instance.
     * @param domain_name the domain name(or the IP) of the Elasticsearch server. Port is hardcoded to 9200.
     * @param indexName The name of the index where the elasticsearch should look for the data, e.g. "ache-data" for
     *                  documents coming from ACHE crawler.
     * @param sinceMinute  since how many minutes back you want the search query to return results about.
     * @param maxAmount the maximum number of results to return. CAPPED by elasticsearch to 10,000.
     * @return ALL the crawled websites, in JSON format, containing the FULL information from ACHE crawler.
     */
    public static String getLatestCrawledWebsites(String domain_name, String indexName,int sinceMinute, int maxAmount){
        if(maxAmount>10000)
            return "ERROR: max amount 10000 set by elasticsearch)";

        String postBody = """
                {
                  "size": %s,
                  "query": {
                    "range": {
                      "retrieved": {
                      "gte" : "now-%sm"
                      }
                    }
                  }
                }
                """;
        // TODO: paginate the results!
        //TODO: make the search also look for a specific "crawlerId", (alongside the "retrieved" key!)
        postBody = String.format(postBody, maxAmount, sinceMinute);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(domain_name + ":9200/"+indexName+"/_search?pretty"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(postBody))
                .build();
        HttpResponse<String> response = null;
        try {
            response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
        assert response != null;
        return response.body();
    }

    // Pushes a JSON-formatted document to the elasticsearch server,given all the arguments.
    public static String pushDocumentToAnIndex(String domainName, String indexName, String JSONString){
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(domainName + ":9200/"+indexName+"/_doc/"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(JSONString))
                .build();
        HttpResponse<String> response = null;
        try {
            response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException | InterruptedException e) {
            System.out.println("ERROR: Quoting @rzwitserloot, \"The server sent absolutely nothing back and hung up\"");
        }
        if(response!=null)
            return response.toString();
        else
            return null;

    }

    // deletes all the documents within an index of Elasticsearch(usually an index represents a crawl session)
    public static String deleteAllDocumentsOfIndex(String domainName, String indexName){
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(domainName + ":9200/"+indexName+"?pretty"))
                .DELETE()
                .build();
        HttpResponse<String> response = null;
        try {
            response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
        return response.toString();

    }


    /**
     * Extracts and returns the HTML fields from a (json) array of ACHE crawls, returned by an elasticsearch query
     * @param jsonString  A json stirng that was returned from an elasticsearch instance as a query, e.g. from
     *                    {@link #getLatestCrawledWebsites(String,String,int,int)}.
     * @return  an ArrayList of strings, each one containing a
     */
    public static ArrayList<String> getCrawledHTMLfromJSON(String jsonString) {
        ArrayList<String> htmlList = new ArrayList<>();

        JSONParser jsonParser = new JSONParser();

        try {
            // Parse the JSON object string
            JSONObject jsonObject = (JSONObject) jsonParser.parse(jsonString);  // get the initial, whole JSON object.
            if(jsonObject==null)
                return null;
            jsonObject = (JSONObject) jsonObject.get("hits");  // it is a field inside the initial json object
            JSONArray jsonArray = (JSONArray) jsonObject.get("hits"); // and THIS is the field, that contains the array.

            // Iterate through each object in the array and extract the "html" field, which is inside the "_source" key.
            for (Object obj : jsonArray) {
                if (obj instanceof JSONObject) {
                    JSONObject innerObject = (JSONObject) obj;
                    innerObject = (JSONObject) innerObject.get("_source");
                    String htmlValue = (String) innerObject.get("html");
                    htmlList.add(htmlValue);
                }
            }

        } catch (ParseException e) {
            e.printStackTrace(); // Handle parsing exception appropriately
        }

        return htmlList;
    }

    //TODO: create TAXII client methods  to post/get data to/from OpenTAXII server

    /**
     * Returns the default collection(and default API-root) subURL, for example "/taxii2/6daedd31-8e69-4503-810c-fa1d1cb12890/collections/f1bc144f-a079-4e54-b1b6-5b58d56d7393/".
     * This can be used to perform all sorts of requests.
     * @param domainName  The domain name or IP address of the TAXII sercver.
     * @param port The port the TAXII server listens at(default is 9000 by OASIS specification)
     * @return  a subURL pointing to the default TAXII collection, of the default API-root.
     */
    public static String getTAXIIServerCollectionURL(String domainName, String port){
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(domainName + ":"+port+"/taxii2/"))
                .header("Accept","*/*")
                .GET()
                .build();
        HttpResponse<String> response = null;
        try {
            response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
        String serverResponse = response.body();
        JSONParser jsonParser = new JSONParser();
        JSONObject jsonObject = null;
        try {
            jsonObject = (JSONObject) jsonParser.parse(serverResponse);
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }

        String apiRootURL = jsonObject.get("default").toString();

        HttpRequest request2 = HttpRequest.newBuilder()
                .uri(URI.create(domainName + ":"+port+apiRootURL+"collections/"))
                .header("Accept","*/*")
                .GET()
                .build();
        HttpResponse<String> response2 = null;
        try {
            response2 = HttpClient.newHttpClient().send(request2, HttpResponse.BodyHandlers.ofString());
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
         serverResponse = response2.body();
        try {
            jsonObject = (JSONObject) jsonParser.parse(serverResponse);
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
        //System.out.println(jsonObject.toString());
        JSONArray jsonArray = (JSONArray) jsonObject.get("collections");
        JSONObject innerJsonObject = (JSONObject) jsonArray.get(0);
        String collectionID = (String) innerJsonObject.get("id");

        return apiRootURL + "collections/"+collectionID+"/" ;
    }

    public static String postSTIXobjectsToTAXII(String domainName, String port,String taxiiCollectionUrl, String stixEnvelope){
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(domainName + ":" + port + taxiiCollectionUrl+"objects/"))
                .header("Content-Type", "application/taxii+json;version=2.1")
                .header("Accept", "application/taxii+json;version=2.1")
                .POST(HttpRequest.BodyPublishers.ofString(stixEnvelope))
                .build();
        HttpResponse<String> response = null;
        try {
            response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException | InterruptedException e) {
            System.out.println("error posting the data");
        }
        return response.body();
    }
}
