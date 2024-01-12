package com.ctidath.text2stix.scoExtraction;

import com.ctidath.dataContainers.STIXobjects.stixCyberObservables.STIXCyberObservable;
import com.ctidath.dataContainers.ForumPost;
import com.ctidath.helperMethods.HelperMethods;
import com.ctidath.nlp.NLPMethods;

import java.util.ArrayList;
import java.util.Collections;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * This class must have methods to extract Indicators of Compromise from any text given (represented as SCOs in STIX).
 * The most significant IOCs are the following:
 * email addresses,file paths,IP addresses, MAC Addresses, URLs, file hashes(sha256,sha512,md5 etc.), CVEs, domain names.</br>
 * The less significant IOCs are the following:
 * Bitcoin Addresses(P2PKH,P2SH, Batch32 etc.), Registry Key Paths and more.
 * It should also contain a Defanger module, that sanitizes the output so that it can be readable but safe! Example:</br>
 * roguelink.com/malware -> roguelink[.]com[/]malware
 * Go to <a href="https://github.com/arelli/simpleSTIX">simpleSTIX</a> for simple data field and format on STIX SCOs.
 */

public class SCOExtractor {
    static final String IPADDRESS_PATTERN =
            "(?:(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)";
    static final String EMAIL_ADDRESS_PATTERN = "[a-zA-Z0-9_.+-]+@[a-zA-Z0-9-.]+\\.[a-zA-Z]{2,}";
    static final String DOMAIN_PATTERN = "[^@|^\\W](www)?[a-zA-Z0-9-.]+\\.[a-zA-Z]{2,}";  // TODO: exclude email domain names!
    static final String MAC_ADDRESS_PATTERN = "([a-fA-F0-9]{2}[:-]){5}[a-fA-F0-9]{2}";
    static final String REGISTRY_KEY_PATTERN = "([A-Z0-9]+_)+[A-Z0-9]+[/^\\S]*";
    static final String URL_PATTERN = "(https://|http://)?(www\\.)?[a-zA-Z0-9-.]+(\\.[a-zA-Z]{2,}[/])+[/^\\S]+";
    static final String FILEPATH_PATTERN = "([a-zA-Z]:)?(\\\\[a-zA-Z0-9_.-]+)+\\\\?";  // TODO: make it work for unix-style file paths.
    // TODO: add different hashing algorithms detection
    static final String CVE_PATTERN = "CVE-[0-9]{4,4}-[0-9]{4,7}";

    // TODO: replace text of found SCOs with word, like [IP_ADDRESS] or [FILEPATH].
    /**
     * A method tha extracts STIX CyberObservable objects from text, using simple regex expressions. it is private
     * because it is only called from the function findSCOs() of the same class, that acts as a kind of wrapper. Other,
     * more complex SCOs must be extracted using other methods.
     * @param post  The forum post object that contains the text to be analyzed.
     * @param PATTERN  The regex pattern to match, described as a static final String in the same class.
     * @param typeOfSCO  The type of SCO that this particular pattern(^) is going to return.
     * @return  An arraylist of matched CyberObservables, as Strings.
     */
    public static ArrayList<STIXCyberObservable> getRegexSCOs(ForumPost post, String PATTERN, STIXCyberObservable.SCOtype typeOfSCO){
        Pattern pattern = Pattern.compile(PATTERN);
        String textString = post.dataText;  // we want to look for SCOs in the original, NOT the NLP-treated data!
        ArrayList<STIXCyberObservable> foundSCOs = new ArrayList<>();
        // TODO: check if the loop below can be written more cleanly, with properties of java.util.regex.Matcher!
        while(true) {  // each iteration finds a different match of PATTERN...
            Matcher matcher = pattern.matcher(textString);
            STIXCyberObservable tempSCO = new STIXCyberObservable(typeOfSCO);
            if (matcher.find()) {
                tempSCO.data = matcher.group();
                textString = textString.replace(tempSCO.data, "");  // ...by removing past matches!
                foundSCOs.add(tempSCO);
            } else {
                break;  // ... when there are no more SCOs to be discovered.
            }
        }

        if (!foundSCOs.isEmpty()) {
            return foundSCOs;
        }else{  // if there is no SCO found
            return null;
        }
    }

    /**
     * Returns an annotated Forum Post!
     * @param post
     * @return
     */
    public static ForumPost getRegexSCOsFromPost(ForumPost post){
        String textData = post.dataText;
        String[] tokens = NLPMethods.splitToTokens(textData);
        String[] patterns = {CVE_PATTERN,FILEPATH_PATTERN,URL_PATTERN,REGISTRY_KEY_PATTERN,MAC_ADDRESS_PATTERN
                ,DOMAIN_PATTERN,EMAIL_ADDRESS_PATTERN,IPADDRESS_PATTERN};
        String[] patternNames = {"CVE","FILEPATH","URL","REGISTRY_KEY","MAC_ADDRESS","DOMAIN_NAME","EMAIL_ADDRESS","IP_ADDRESS"};

        for(int j=0;j<patterns.length;j++){
            Pattern pattern = Pattern.compile(patterns[j]);
            for(int i=0; i<tokens.length;i++) {  // each iteration finds a different match of PATTERN...
                Matcher matcher = pattern.matcher(tokens[i]);
                if (matcher.find())
                    post.taggedText.tags.get(i).cyberObservables.add(patternNames[j]);
            }
        }
        return post;
    }

    public static ArrayList<ForumPost> getSCOsFromPosts(ArrayList<ForumPost> posts){
        ArrayList<ForumPost> resultedPosts = new ArrayList<>();
        for(ForumPost post : posts){
            resultedPosts.add(getRegexSCOsFromPost(post));
        }
        return resultedPosts;
    }

    /**
     * Filters the extracted domain name SCOs from a forum post, according to a list of top-level-domains that are
     * contained in the file TLDs.txt. This is done to avoid parsing other pieces of text with a dot in the middle
     * as a domain name, something that the regular expressions of
     * {@link #getRegexSCOs(ForumPost, String, STIXCyberObservable.SCOtype)} function cant really tell apart.
     * @param post a normal ForumPost object.
     * @return  An ArrayList of CyberObservables, each one being (verified by its suffix) a domain name.
     */
    public static ArrayList<STIXCyberObservable> getDomainNames(ForumPost post){  // TODO: fix this mess of a method :)
        ArrayList<STIXCyberObservable> domainNamesFound = new ArrayList<>();
        domainNamesFound = getRegexSCOs(post, DOMAIN_PATTERN, STIXCyberObservable.SCOtype.domain_name);
        ArrayList<STIXCyberObservable> domainNamesApproved = new ArrayList<>();
        String projectFilepath = HelperMethods.getProjectFilepath();
        String fileName = "data/TLDs.txt";
        ArrayList<String> approvedTLDs = HelperMethods.readListOfWords(fileName);

        boolean isApprovedTLD;
        for (STIXCyberObservable domainName : domainNamesFound ) {
            String[] partsOfDomainName = domainName.data.split("[.]", 0);
            String tld = partsOfDomainName[partsOfDomainName.length-1];
            // check if the domain name found has a suffix that is in the Approved TLDs list!
            isApprovedTLD = false;
            for(String approvedTLD : approvedTLDs ){
                if(approvedTLD.toLowerCase().equals(tld)){  // usually domain names are written in lowercase!
                    isApprovedTLD = true;
                    break;
                }
            }
            if (isApprovedTLD){
                domainNamesApproved.add(domainName);
            }
        }
        return domainNamesApproved;
    }

    /**
     * The expects a Forum Post object, and returns all the STIX CyberObservable(SCO) objects found inside it.
     * @param post  The forum post object that we want to examine.
     * @return  An ArrayList of ArrayLists, that contain all the instances of each (non-empty) type of SCOs.
     */
    public static ArrayList<ArrayList<STIXCyberObservable>> findSCOs(ForumPost post){
        ArrayList<ArrayList<STIXCyberObservable>> listOfSCOs = new ArrayList<>();
        listOfSCOs.add(getRegexSCOs(post, EMAIL_ADDRESS_PATTERN, STIXCyberObservable.SCOtype.email_addr));
        listOfSCOs.add(getRegexSCOs(post, REGISTRY_KEY_PATTERN, STIXCyberObservable.SCOtype.windows_registry_key));  // TODO: need to also get the value! also,needs NLP to distinguish some keys that are plain words!
        listOfSCOs.add(getRegexSCOs(post, MAC_ADDRESS_PATTERN, STIXCyberObservable.SCOtype.mac_addr));
        listOfSCOs.add(getRegexSCOs(post, IPADDRESS_PATTERN, STIXCyberObservable.SCOtype.ipv4_addr));
        listOfSCOs.add(getRegexSCOs(post, DOMAIN_PATTERN, STIXCyberObservable.SCOtype.domain_name));
        listOfSCOs.add(getRegexSCOs(post, URL_PATTERN, STIXCyberObservable.SCOtype.url));
        listOfSCOs.add(getRegexSCOs(post, FILEPATH_PATTERN, STIXCyberObservable.SCOtype.directory));
        listOfSCOs.add(getRegexSCOs(post,SCOExtractor.CVE_PATTERN, STIXCyberObservable.SCOtype.artifact));

        // remove all objects that are null
        listOfSCOs.removeAll(Collections.singleton(null));
        return listOfSCOs;
    }

    /**
     * prints all the SCOs in the ArrayList, including their SCO type property. Also prints "none found" for empty lists.
     * @param inputList  The output of a {@link #findSCOs(ForumPost) FindSCOs} method call.
     */
    public static void printSCOs(ArrayList<ArrayList<STIXCyberObservable>> inputList){
        System.out.println(">>>SCOs: ");
        if (!inputList.isEmpty()) {
            for (ArrayList<STIXCyberObservable> tempInnerList : inputList) {
                if (tempInnerList != null) {
                    System.out.print(tempInnerList.get(0).type + ":");
                    for (STIXCyberObservable temp : tempInnerList) {
                        System.out.print(temp.data);
                        if(!temp.equals(tempInnerList.get(tempInnerList.size()-1))){  // if not the last element, print comma
                            System.out.print(", ");
                        }
                        else{
                            System.out.println("\n");
                        }
                    }
                }
            }
        }
        else{
            System.out.println(" none found .");
        }

    }

    //TODO: implement fileName detection, based on a list of known file extensions.

    //TODO: implement other, less significant SCOs, such as X.509 certificate, autonomous system etc.

//    /**
//     * It needs to remove any direct threats to the user, such as:
//     * malware.com -> malware[.]com, threat324@gmail.com -> threat324[at]gmail[.]com
//     * @param fangedSCO  clickable/accessible, or otherwise immediately exploitable resource
//     * @return  not-immediately-clickable/accessible resource
//     */
//    public static CyberObservable defangSCO(CyberObservable fangedSCO){
//        return null;
//    }

}
