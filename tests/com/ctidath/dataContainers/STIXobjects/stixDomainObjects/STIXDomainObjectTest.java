package com.ctidath.dataContainers.STIXobjects.stixDomainObjects;

import com.ctidath.dataContainers.STIXobjects.STIXBundle;
import com.ctidath.dataContainers.STIXobjects.STIXObject;
import com.ctidath.dataContainers.STIXobjects.stixCyberObservables.*;
import com.ctidath.dataContainers.STIXobjects.stixRelationshipObjects.RelationshipSRO;
import org.junit.jupiter.api.Test;

import java.net.URL;

import static org.junit.jupiter.api.Assertions.*;

class STIXDomainObjectTest {

    /**
     * This test showcases the full working of the BASIC STIX objects and their JSON representation!
     */
    @Test
    void testSTIXObjectsToJSONString() {
        STIXBundle myBundle = new STIXBundle();
        STIXObject mySDO2 = new IdentitySDO("John Doe");
        STIXObject mySDO = new MalwareSDO("Ryuk");
        STIXObject mySDO3 = new InfrastructureSDO("Example datacenter");
        LocationSDO mySDO4 = new LocationSDO("Springfield, 12345");
        ToolSDO mySDO7 = new ToolSDO("Wireshark");
        ThreatActorSDO mySDO6 = new ThreatActorSDO("Elderwood of Europe");
        EmailAddressSCO mySCO = new EmailAddressSCO("jdoe@example.com");
        DomainNameSCO mySCO2 = new DomainNameSCO("www.example.com");
        IPv4AddressSCO mySCO3 = new IPv4AddressSCO("192.168.1.118");
        UrlSCO mySCO4 = new UrlSCO("https://docs.oasis-open.org/cti/stix/v2.1/os/stix-v2.1-os.pdf");
        DirectorySCO mySCO5 = new DirectorySCO("C:\\Users\\user\\IdeaProjects\\cti-dath\\src\\com\\ctidath\\dataContainers\\STIXobjects\\stixCyberObservables\\DirectorySCO.java");
        WinRegistryKeySCO mySCO6 = new WinRegistryKeySCO("HKEY_CURRENT_USER");
        RelationshipSRO mySRO = new RelationshipSRO("related-to",mySCO,mySCO2);
        RelationshipSRO mySRO2 = new RelationshipSRO("related-to[trial]", mySDO,mySDO2);
        NoteSDO mySDO5 = new NoteSDO("This was gathered by an online post!", mySCO);
        myBundle.objects.add(mySDO);
        myBundle.objects.add(mySDO2);
        myBundle.objects.add(mySDO3);
        myBundle.objects.add(mySDO4);
        myBundle.objects.add(mySCO);
        myBundle.objects.add(mySCO2);
        myBundle.objects.add(mySCO3);
        myBundle.objects.add(mySCO4);
        myBundle.objects.add(mySCO5);
        myBundle.objects.add(mySCO6);
        myBundle.objects.add(mySRO);
        myBundle.objects.add(mySRO2);
        myBundle.objects.add(mySDO5);
        myBundle.objects.add(mySDO6);
        myBundle.objects.add(mySDO7);
        // add a note to ALL the above STIX objects!
        NoteSDO myNote2 = new NoteSDO("This was gathered by an online post!", myBundle.objects);
        myBundle.objects.add(myNote2);
        System.out.println(myBundle);
    }
}