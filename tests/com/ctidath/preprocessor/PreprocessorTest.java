package com.ctidath.preprocessor;

import com.ctidath.dataContainers.ForumPost;
import org.junit.jupiter.api.Test;

import java.io.IOException;

class PreprocessorTest {
    @Test
    void manualTestOfTextCleaning() throws IOException {

        String postText = " This is a test of how the Text Cleaning function is working against.";
        ForumPost initialPost = new ForumPost(postText);

        PreprocessorConfig breachedConfig = new PreprocessorConfig(".post_body"
                ,".post__user","a[href*=/reputation.php]"
                ,".post_date", ".post");  // TODO: add a data source(file support was removed)
        Preprocessor breachedPreproc = new Preprocessor(breachedConfig);
        System.out.println(initialPost.toString());
        System.out.println(breachedPreproc.cleanText(initialPost).processedText);
    }

    @Test
    void testTest(){
        String test = "This is a test string, use it wisely";
        System.out.println(test.split("\\s").length);
    }

}