package com.ctidath.dataContainers.STIXobjects.stixDomainObjects;

import com.ctidath.dataContainers.STIXobjects.STIXObject;

public class ThreatActorSDO extends STIXDomainObject {
    String name;  // required
    public ThreatActorSDO(String name) {
        super(SDOtype.threat_actor);
        this.name = name;
    }

    public String toJSONString(){
        String returnString = super.toString();
        return returnString + "\t\t\"name\": \"" + this.name + "\"\n\t\t}";
    }
}
