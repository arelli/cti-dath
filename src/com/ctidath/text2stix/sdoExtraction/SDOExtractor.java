package com.ctidath.text2stix.sdoExtraction;

import com.ctidath.dataContainers.ForumPost;
import com.ctidath.helperMethods.HelperMethods;
import com.ctidath.nlp.NLPMethods;

import java.util.ArrayList;

/**
 * The SDOs in STIX play a very important role, because they represent the basic entities of information. They are
 * called STIX Domain Objects, because they classify information on 19 different domains that give context to analysts
 * and organize the CTI data in dedicated fields and graphs of objects.
 * Go to <a href="https://github.com/arelli/simpleSTIX">simpleSTIX</a> for simple data field and format on STIX SCOs.
 */
public class SDOExtractor {

    // TODO: create the methods to extract the most basic SDOs: Location, Threat Actor, Identity, Tool, Vulnerability,

    // According to STIXnet, 5 SDOs can be found with the MITRE ATT&CK knowledge bases!
    /*  MITRE ATT&CK dataset   ---->    STIX OBJECT
        Tactics                         x-mitre-tactic(?)
        Techniques                      Attack Pattern    <<<<
        Mitigations                     Course of Action
        Group                           Intrusion Set
        Software                        Malware or Tool

        Finally, they use NLP and dependency graphs to extract meaning from those sentences that have been found
        to contain keywords of a certain category.
     */

//    public DomainObject getAttackPattern(ForumPost post){
//        String postText = post.processedText;
//        ArrayList<String> keywords = HelperMethods.readListOfWords(filePath);
//
//
//        DomainObject attackPattern = new DomainObject(SDOtype.attack_pattern);
//        return attackPattern;
//    }

    // I can use sentence similarity to find sentences that are relevant to a certain subject(STIX SDO type).
    // This similarity algorithm can be "trained" on existing STIX CTI(I must find a knowledge base!!!)

    // Also, some SDOs(e.g. Location) can be located using a knowledge base such as the locations_and_nationalities.csv

    // STIXnet uses a knowledge base of STIX objects that were manually created from human CTI reports, paired with these reports.
    // This is how they trained their models. Do we have access to any such knowledge base???\

    // MITRE TRAM can be used to detect Attack Patterns!!! It worked, and it runs on a docker container locally!

    // TODO: everything below
    // I can manually train the OpenNLP nameFinder to recognize NEW entities.I can use the scraped data as a base, find
    // known named entities in them(e.g. from the MITRE ATTACK), and then tag them and use them to train the models.
    // I NEED >15,000 sentences for "accurate" training!!!

    // after I find something like that("novel" entity),


    /**
     * Returns an array of strings, with the same length as the text of the given text number of words.
     * This array has either an empty value, or the type of the SDO that corresponds
     * @param text
     * @param keywordFilePath
     * @param referenceType
     * @return
     */
    static String[] getKeywordReferences(String text,String keywordFilePath, String referenceType){
        ArrayList<String> keywords = HelperMethods.readListOfWords(keywordFilePath);
        String[] tokens = NLPMethods.splitToTokens(text);
        String[] references = new String[tokens.length];
        for(int i=0;i<tokens.length;i++){
            for (String keyword : keywords)
                if (tokens[i].equalsIgnoreCase(keyword))
                    references[i] = referenceType;

            if(references[i]==null)
                references[i] = "";  // TODO: check if redundant
        }

        return references;
    }

    static String[] getMalwareReferences(ForumPost post){
        return getKeywordReferences(post.dataText,"data/knowledge base/known_malware_names.txt","KNOWN_MALWARE");
    }

    static String[] getInfrastructureReferences(ForumPost post){
        return getKeywordReferences(post.dataText,"data/knowledge base/known_infrastructure.txt","KNOWN_INFRASTRUCTURE");
    }

    static String[] getGroupReferences(ForumPost post){
        return getKeywordReferences(post.dataText,"data/knowledge base/known_group_names.txt","KNOWN_GROUP");
    }

    // TODO: make it able to match more-than-one-words! Most attack patterns are two or more words long,
    // and this implementation looks only at the tokenized sentence, word by word!
    static String[] getAttackPatternReferences(ForumPost post){
        return getKeywordReferences(post.dataText,"data/knowledge base/known_attack_patterns.txt","KNOWN_ATTACK_PATTERN");
    }

    static String[] getToolReferences(ForumPost post){
        return getKeywordReferences(post.dataText,"data/knowledge base/known_tools.txt","KNOWN_TOOL");
    }

    static ForumPost annotateForumPost(ForumPost post){
        String[] tokenizedPostText = NLPMethods.splitToTokens(post.dataText);
        String[] malwares = getMalwareReferences(post);
        String[] infrastructures = getInfrastructureReferences(post);
        String[] groups = getGroupReferences(post);
        String[] attackPatterns = getAttackPatternReferences(post);
        String[] dates = NLPMethods.getNERDate(tokenizedPostText);
        String[] persons = NLPMethods.getNERPerson(tokenizedPostText);
        String[] organizations = NLPMethods.getNEROrganization(tokenizedPostText);
        String[] locations = NLPMethods.getNERLocation(tokenizedPostText);
        String[] nerMalware = NLPMethods.getNERMalware(tokenizedPostText);
        String[] tools = getToolReferences(post);
        for(int i=0;i<tokenizedPostText.length;i++) {
            post.taggedText.tags.get(i).namedEntities.add(malwares[i]);
            post.taggedText.tags.get(i).namedEntities.add(infrastructures[i]);
            post.taggedText.tags.get(i).namedEntities.add(groups[i]);
            post.taggedText.tags.get(i).namedEntities.add(attackPatterns[i]);
            post.taggedText.tags.get(i).namedEntities.add(dates[i]);
            //post.taggedText.tags.get(i).namedEntities.add(persons[i]);
            //post.taggedText.tags.get(i).namedEntities.add(organizations[i]);
            post.taggedText.tags.get(i).namedEntities.add(locations[i]);
            post.taggedText.tags.get(i).namedEntities.add(nerMalware[i]);
            post.taggedText.tags.get(i).namedEntities.add(tools[i]);
        }
        return post;
    }

    public static ArrayList<ForumPost> getSDOsFromPosts(ArrayList<ForumPost> posts){
        ArrayList<ForumPost> finalPosts = new ArrayList<>();
        for(ForumPost post: posts){
            finalPosts.add(annotateForumPost(post));
        }
        return finalPosts;
    }
}
