package com.ctidath.text2stix.scoExtraction;

import com.ctidath.dataContainers.STIXobjects.stixCyberObservables.STIXCyberObservable;
import com.ctidath.dataContainers.ForumPost;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.*;


class SCOExtractorTest {
    // TODO: generate random text around actual SCOs, and iterate hundreds of times to check *real* regex rigidity.
    @Test
    void testRegexMACAddress() throws NoSuchMethodException {
        String testString = "Hey, its 192.174.47.43, 00:00:5e:00:53:21 and 00-B0-D0-63-C2-26!!! ";
        ArrayList<String> correctResults = new ArrayList<>();
        correctResults.add("00:00:5e:00:53:21");
        correctResults.add("00-B0-D0-63-C2-26");
        ForumPost tempPost = new ForumPost(testString);
        ArrayList<STIXCyberObservable> result = new ArrayList<>();
        // use java reflection to test a *private* class
        Class<SCOExtractor> myClass = SCOExtractor.class;  // get the class (its public)
        Method method = myClass.getDeclaredMethod("getRegexSCOs", ForumPost.class, String.class, STIXCyberObservable.SCOtype.class);  // get the method(its private! only accessible with reflection!)
        method.setAccessible(true);  // change the access we have on the method, temporarily
        result = SCOExtractor.getRegexSCOs(tempPost,SCOExtractor.MAC_ADDRESS_PATTERN, STIXCyberObservable.SCOtype.mac_addr);  // actually call the method!(even though its not on our scope)

        Assertions.assertEquals(2,correctResults.size());
        Assertions.assertEquals(2,result.size());

        int counter = 0;
        assert result != null;
        for(STIXCyberObservable temp : result){
            Assertions.assertEquals(temp.data,correctResults.get(counter));
            counter +=1;
        }

        System.out.println("MAC Address regex test: OK");
    }

    @Test
    void testRegexIPAddress() throws NoSuchMethodException {
        String testString = "Hey, its 192.174.47.43, 00:00:5e:00:53:21 and 127.0.0.1!!! ";
        ArrayList<String> correctResults = new ArrayList<>();
        correctResults.add("192.174.47.43");
        correctResults.add("127.0.0.1");
        ForumPost tempPost = new ForumPost(testString);
        ArrayList<STIXCyberObservable> result ;
        Class<SCOExtractor> myClass = SCOExtractor.class;
        Method method = myClass.getDeclaredMethod("getRegexSCOs", ForumPost.class, String.class, STIXCyberObservable.SCOtype.class);
        method.setAccessible(true);
        result = SCOExtractor.getRegexSCOs(tempPost,SCOExtractor.IPADDRESS_PATTERN, STIXCyberObservable.SCOtype.ipv4_addr);

        Assertions.assertEquals(2,correctResults.size());
        Assertions.assertEquals(2,result.size());

        int counter = 0;
        assert result != null;
        for(STIXCyberObservable temp : result){
            Assertions.assertEquals(temp.data,correctResults.get(counter));
            counter +=1;
        }

        System.out.println("IP Address regex test: OK");
    }

    @Test
    void testRegexEmailAddress() throws NoSuchMethodException {
        String testString = "Hey, george278w@hr.nso.is its 192.174.47.43, from arelli@github.com!!! ";
        ArrayList<String> correctResults = new ArrayList<>();
        correctResults.add("george278w@hr.nso.is");
        correctResults.add("arelli@github.com");
        ForumPost tempPost = new ForumPost(testString);
        ArrayList<STIXCyberObservable> result ;
        Class<SCOExtractor> myClass = SCOExtractor.class;
        Method method = myClass.getDeclaredMethod("getRegexSCOs", ForumPost.class, String.class, STIXCyberObservable.SCOtype.class);
        method.setAccessible(true);
        result = SCOExtractor.getRegexSCOs(tempPost,SCOExtractor.EMAIL_ADDRESS_PATTERN, STIXCyberObservable.SCOtype.email_addr);

        Assertions.assertEquals(2,correctResults.size());
        Assertions.assertEquals(2,result.size());

        int counter = 0;
        assert result != null;
        for(STIXCyberObservable temp : result){
            Assertions.assertEquals(temp.data,correctResults.get(counter));
            counter +=1;
        }

        System.out.println("Email Address regex test: OK");
    }

    @Test
    void testRegexDomainName() throws NoSuchMethodException {
        String testString = "Hey, bbc.com its 192.174.47.43, from itsathing.notAtld www.cnn.gr  !!! ";
        ArrayList<String> correctResults = new ArrayList<>();
        correctResults.add("bbc.com");
        correctResults.add("www.cnn.gr");
        ForumPost tempPost = new ForumPost(testString);
        ArrayList<STIXCyberObservable> result ;
        result = SCOExtractor.getDomainNames(tempPost);

        int counter = 0;
        Assertions.assertEquals(2,correctResults.size());
        Assertions.assertEquals(2,result.size());

        for(STIXCyberObservable temp : result){
            Assertions.assertEquals(temp.data,correctResults.get(counter));
            counter +=1;
        }

        System.out.println("Domain Name regex test: OK");
    }

    @Test
    void testRegexURL() throws NoSuchMethodException {
        String testString = "I didnt stole the code from https://stackoverflow.com/questions/43305739/"
                + "error-with-import-of-org-junit-assert its mine. ( https://github.com/example/cti ) ";
        ArrayList<String> correctResults = new ArrayList<>();
        correctResults.add("https://stackoverflow.com/questions/43305739/error-with-import-of-org-junit-assert");
        correctResults.add("https://github.com/example/cti");
        ForumPost tempPost = new ForumPost(testString);
        ArrayList<STIXCyberObservable> result ;
        Class<SCOExtractor> myClass = SCOExtractor.class;
        Method method = myClass.getDeclaredMethod("getRegexSCOs", ForumPost.class, String.class, STIXCyberObservable.SCOtype.class);
        method.setAccessible(true);
        result = SCOExtractor.getRegexSCOs(tempPost,SCOExtractor.URL_PATTERN, STIXCyberObservable.SCOtype.url);

        Assertions.assertEquals(2,correctResults.size());
        Assertions.assertEquals(2,result.size());

        int counter = 0;
        assert result != null;
        for(STIXCyberObservable temp : result){
            Assertions.assertEquals(temp.data,correctResults.get(counter));
            counter +=1;
        }

        System.out.println("URL regex test: OK");
    }

    @Test  // TODO: check if filepath is compatible with directory SCO as meanings.
    void testRegexWindowsFilepath() throws NoSuchMethodException {
        String testString = "I didnt stole the code from C:\\Users\\myUser\\OneDrive\\Documents\\Default.rdp"
                + " but from C:\\devlist.txt ";
        ArrayList<String> correctResults = new ArrayList<>();
        correctResults.add("C:\\Users\\myUser\\OneDrive\\Documents\\Default.rdp");
        correctResults.add("C:\\devlist.txt");
        ForumPost tempPost = new ForumPost(testString);
        ArrayList<STIXCyberObservable> result ;
        Class<SCOExtractor> myClass = SCOExtractor.class;
        Method method = myClass.getDeclaredMethod("getRegexSCOs", ForumPost.class, String.class, STIXCyberObservable.SCOtype.class);
        method.setAccessible(true);
        result = SCOExtractor.getRegexSCOs(tempPost,SCOExtractor.FILEPATH_PATTERN, STIXCyberObservable.SCOtype.directory);

        Assertions.assertEquals(2,correctResults.size());
        Assertions.assertEquals(2,result.size());

        int counter = 0;
        assert result != null;
        for(STIXCyberObservable temp : result){
            Assertions.assertEquals(temp.data,correctResults.get(counter));
            counter +=1;
        }

        System.out.println("Filepath (windows only!) regex test: OK");
    }


    @Test
    void testRegexCVE() throws NoSuchMethodException {
        String testString = "I didn't stole the code from CVE-2014-54321"
                + "error-with-import-of-org-junit-assert its mine. (CVE-2014-9999) ";
        ArrayList<String> correctResults = new ArrayList<>();
        correctResults.add("CVE-2014-54321");
        correctResults.add("CVE-2014-9999");
        ForumPost tempPost = new ForumPost(testString);
        ArrayList<STIXCyberObservable> result ;
        Class<SCOExtractor> myClass = SCOExtractor.class;
        Method method = myClass.getDeclaredMethod("getRegexSCOs", ForumPost.class, String.class, STIXCyberObservable.SCOtype.class);
        method.setAccessible(true);
        result = SCOExtractor.getRegexSCOs(tempPost,SCOExtractor.CVE_PATTERN, STIXCyberObservable.SCOtype.artifact);

        Assertions.assertEquals(2,correctResults.size());
        Assertions.assertEquals(2,result.size());

        int counter = 0;
        assert result != null;
        for(STIXCyberObservable temp : result){
            Assertions.assertEquals(temp.data,correctResults.get(counter));
            counter +=1;
        }

        System.out.println("CVE regex test: OK");
    }
//
//    @Test
//    void defangSCO() {
//    }
}