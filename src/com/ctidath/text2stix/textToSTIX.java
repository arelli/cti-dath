package com.ctidath.text2stix;

import com.ctidath.dataContainers.ForumPost;
import com.ctidath.dataContainers.STIXobjects.STIXBundle;
import com.ctidath.dataContainers.STIXobjects.stixCyberObservables.*;
import com.ctidath.dataContainers.STIXobjects.stixDomainObjects.*;
import com.ctidath.dataContainers.TaggedWord;
import com.ctidath.helperMethods.HelperMethods;

// This is the main logic of STIX extraction from text.
public class textToSTIX {
    /**
     * Translates the tagged Text to STIX! now works only for entities that are one word long!!! only!! E.g. Ministry of
     * Health would be perceived as 3 different organizations in the STIX format.
     */
    public static STIXBundle toSTIXBundle(ForumPost post){
        // run through all the named entities and cyber observables
        STIXBundle postBundle = new STIXBundle();

        for(TaggedWord word : post.taggedText.tags){
            if(!word.namedEntities.isEmpty()){  // .. if the word has been tagged as a named entity...
                for(String namedEntity : word.namedEntities) {  // ...check all the named entities it has been tagged as...
                    switch (namedEntity) {  // Named Entity type Strings are from SDOExtractor.java
                        case "NER_PERSON", "NER_ORGANIZATION":
                            postBundle.objects.add(new IdentitySDO(word.word));  // ...and create the respective STIX objects!
                            break;
                        case "NER_LOCATION":
                            postBundle.objects.add(new LocationSDO(word.word));
                            break;
                        case "KNOWN_MALWARE":  //  ,"NER_MALWARE":  TODO: fix the model, reinstate NER_malware!
                            postBundle.objects.add(new MalwareSDO(word.word));
                            break;
                        case "KNOWN_INFRASTRUCTURE":
                            postBundle.objects.add(new InfrastructureSDO(word.word));
                            break;
                        case "KNOWN_GROUP":
                            postBundle.objects.add(new ThreatActorSDO(word.word));
                            break;
                        case "KNOWN_ATTACK_PATTERN":
                            postBundle.objects.add(new AttackPatternSDO(word.word));
                            break;
                        case "KNOWN_TOOL":
                            postBundle.objects.add(new ToolSDO(word.word));
                            break;
                    }
                }
            }
            if (!word.cyberObservables.isEmpty()){
                for(String cyberObservable:word.cyberObservables){
                    switch(cyberObservable){  // strings are from SCOExtractor.java
                        case "FILEPATH":
                            postBundle.objects.add(new DirectorySCO(word.word));
                            break;
                        case "URL":
                            postBundle.objects.add(new UrlSCO(word.word));
                            break;
                        case "REGISTRY_KEY":
                            postBundle.objects.add(new WinRegistryKeySCO(word.word));
                            break;
                        case "MAC_ADDRESS":
                            postBundle.objects.add(new MACAddressSCO(word.word));
                            break;
                        case "DOMAIN_NAME":
                            postBundle.objects.add(new DomainNameSCO(word.word));
                            break;
                        case "EMAIL_ADDRESS":
                            postBundle.objects.add(new EmailAddressSCO(word.word));
                            break;
                        case "IP_ADDRESS":
                            postBundle.objects.add(new IPv4AddressSCO(word.word));
                            break;
                    }
                }
            }
        }


        NoteSDO forumPostNotes = new NoteSDO(HelperMethods.escapeMetaCharacters(post.toString().replace("\n"
                ,"| ")),postBundle.objects);
        postBundle.objects.add(forumPostNotes);
        //System.out.println(postBundle);
        return postBundle;
    }
}
