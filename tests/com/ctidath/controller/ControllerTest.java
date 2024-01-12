package com.ctidath.controller;

import com.ctidath.preprocessor.PreprocessorConfig;
import com.ctidath.selector.SelectorConfig;
import org.junit.jupiter.api.Test;

class ControllerTest {

    @Test
    void runAsServerWithIntervals() {
        // Configure the HTML preprocessor...
        PreprocessorConfig breachedConfig = new PreprocessorConfig(".post_body"
                ,".post__user","a[href*=/reputation.php]"
                ,".post_date", ".post");

        //Configure the Post Selector...
        SelectorConfig selectorConfig =
                new SelectorConfig(5,50,95,5);

        // Run the controller...
        com.ctidath.controller.Controller myController = new com.ctidath.controller.Controller("http://localhost","9200",
                "8081",100,1,"test-crawler",
                "https://breachforums.is/",breachedConfig,selectorConfig);

        while(true)
            myController.runAsServerWithIntervals();
    }
}