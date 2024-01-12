package com.ctidath.text2stix.sroExtraction;

import com.ctidath.dataContainers.ForumPost;

/**
 *  The SROs in STIX are the Relations that connect SDOs and SCOs together(or SDOs with SDOs). They are only two,
 *  but play an essential role in any STIX bundle of information.
 *  Go to <a href="https://github.com/arelli/simpleSTIX">simpleStix</a> for simple data field and format on STIX SCOs.
 */
public class SROExtractor {

    // NLP and dependency graphs are used by STIXNet researchers(NLP to connect SDOs together with relationships)

    static ForumPost annotateForumPost(ForumPost post){  // TODO: write this!
        // use NLP POS tagging and chunking to find relationships! Must probably be done AFTER SDO and SCO annotation,
        // to know between which entities you have to find relationships.
        return null;
    }


}
