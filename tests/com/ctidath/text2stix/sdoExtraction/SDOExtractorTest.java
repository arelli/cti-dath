package com.ctidath.text2stix.sdoExtraction;

import com.ctidath.dataContainers.ForumPost;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SDOExtractorTest {

    @Test
    void getKeywordReferences() {
    }

    @Test
    void getMalwareReferences() {
        String postText = """
                Revil was thought to be the worst thing that ever happened to us, but then came Ryuk and notPetya...
                """;
        ForumPost testPost = new ForumPost(postText);
        String[] results = SDOExtractor.getMalwareReferences(testPost);
        System.out.println(postText);
        for(String result : results)
            System.out.println(result + " ");
    }
}