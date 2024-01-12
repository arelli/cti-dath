package com.ctidath.text2stix;

import com.ctidath.dataContainers.ForumPost;
import com.ctidath.nlp.NLPMethods;
import com.ctidath.text2stix.scoExtraction.SCOExtractor;
import com.ctidath.text2stix.sdoExtraction.SDOExtractor;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

class textToSTIXTest {

    // This test aims to show the full pipeline of data: posts coming in, STIX going out!
    @Test
    void ListOfPostsToSTIXBundles() {

        // create two random posts, and put them in a list
        ForumPost testPost = new ForumPost(" APT33 tried to gain access to the Eurobank HQ by creating a server that " +
                "was masquerading as an official copy of the 7zip software website. APT33 tried to use NotPetya and Ryuk in their campaign against the " +
                "government. A server at 173.144.78.5 was used to host bank0famerica.com and gather details, masquerading as " +
                " a legitimate 7zip copy. Additionally, the MAC address 00-B0-D0-63-C2-26 was discovered in the packet captures," +
                " by the researcher John");
        testPost.source = "https://www.breachedForums.com/myPost";
        testPost.author = "John Scott Railton";
        testPost.date = "15-07-2022";

        ForumPost testPost2 = new ForumPost("APT29 used 7zip to decode its Raindrop malware.");
        ArrayList<ForumPost> postList = new ArrayList<>();
        postList.add(testPost); postList.add(testPost2);

        // tag the posts with all our tools(NLP, SDOs and SCOs)
        postList = NLPMethods.tagForumPostList(postList);
        postList = SCOExtractor.getSCOsFromPosts(postList);
        postList = SDOExtractor.getSDOsFromPosts((postList));

        // output the results
        for(ForumPost post: postList) {
            post.taggedText.print();
            textToSTIX.toSTIXBundle(post);
        }

    }
}