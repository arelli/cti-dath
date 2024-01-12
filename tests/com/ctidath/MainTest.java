package com.ctidath;

import com.ctidath.dataContainers.ForumPost;
import com.ctidath.nlp.NLPMethods;
import com.ctidath.selector.SelectorConfig;
import com.ctidath.text2stix.scoExtraction.SCOExtractor;
import com.ctidath.text2stix.sdoExtraction.SDOExtractor;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class MainTest {

    @Test
    void main() {
        String[] posts = {"This was caused by APT33, when they used notPetya to lock all the company's assets back in 2013"
                ,"the bank of america is being targeted with industroyer2 from www.bearducks.zero, supposedly since March."
                ,"its kinda new, i haven't been able to analyze it yet but it seems a weird strand of power loader, " +
                "despite the SANS Institute protection course. After the hack, HorseTrojan infections were found in all the servers."
                ,"On Thursday, when the backdoor instance of the malicious BoBek2 firewall was activated, everyone said it was " +
                "from 192.168.24.42, the server! From there it performed account discovery to get into the domain server, " +
                "masquerading like an existing network pc."};
        ArrayList<ForumPost> allPosts = new ArrayList<>();
        for(String postText : posts)
            allPosts.add(new ForumPost(postText));


        // Create a selector configuration and assign CTI-relevance score to all the posts.
        //SelectorConfig selectorConfig = new SelectorConfig();
        // call the multithreaded post selector.
        //allPosts = postsThresholdMT(allPosts,0, 10,90,2,selectorConfig);


        allPosts = NLPMethods.tagForumPostList(allPosts); // tokenization, lemmatization, POS tagging, sentence chunking

        allPosts = SCOExtractor.getSCOsFromPosts(allPosts);  // Cyber Observable Tagging(IPs, URLs, MACs, Domain Names etc)

        allPosts = SDOExtractor.getSDOsFromPosts(allPosts);  // Named entity recognition(references to known malware, known infrastructure, known threat groups,known attack patterns, dates, persons, organizations and locations)

        for(ForumPost post:allPosts){
            post.taggedText.print();
        }
    }
}