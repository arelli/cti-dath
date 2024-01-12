package com.ctidath.dataContainers.STIXobjects.stixCyberObservables;

import com.ctidath.dataContainers.STIXobjects.STIXObject;

import java.util.UUID;

/**
 * This object represents a STIX Cyber Observable object (SCO). It currently supports only one textual field for each
 * type of SCO, but i have for todo: include all SCO data fields per type!
 */
public class STIXCyberObservable extends STIXObject {
    public SCOtype type;

    public String data;

    public STIXCyberObservable(SCOtype dataType) {
        this.type = dataType;
        this.spec_version = "2.1";
        this.id = type.name().replace("_","-")+ "--" + UUID.randomUUID();
    }

    public enum SCOtype {  // this type is defining what type each SCO is
        artifact,  // TODO: not sure if it can be used to store CVEs, check it
        directory, domain_name, email_addr, ipv4_addr, mac_addr, url, windows_registry_key,
    }

    @Override
    public String toString(){
        String returnString = "\t\t{\n\t\t\"type\": \""+this.type.toString().replace("_","-")+"\",\n";
        returnString+= "\t\t\"spec_version\": \"" + this.spec_version +"\",\n";
        returnString += "\t\t\"id\": \""+this.id+"\",\n";
        return returnString;
    }

}
