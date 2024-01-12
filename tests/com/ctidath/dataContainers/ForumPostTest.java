package com.ctidath.dataContainers;

import com.google.gson.Gson;
import com.ctidath.nlp.NLPMethods;
import com.ctidath.text2stix.sdoExtraction.SDOExtractor;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class ForumPostTest {
    @Test
    void testIfForumPostToJSONStringAndBackWorks(){
        // create dummy post...
        ForumPost testPost = new ForumPost("This is a test forum post, created only to serve the mighty Tests");
        testPost.source = "https://www.imnotawebpage.com/thisisnotadirectory";
        testPost.author = "Probably not a Person Gonzalez";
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

        // now that we have the JSON-formatted object, parse it back.
        Gson gson = new Gson();
        ForumPost parsedPost =  gson.fromJson(jsonOutput, ForumPost.class);

        // test if the basic elements of the two are identical(we do not care about object id)
        Assertions.assertEquals(parsedPost.toString(),taggedPost.toString());
    }

}