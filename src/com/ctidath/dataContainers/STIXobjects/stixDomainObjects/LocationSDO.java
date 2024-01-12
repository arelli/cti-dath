package com.ctidath.dataContainers.STIXobjects.stixDomainObjects;

/**
 * A Location represents a geographic location. The location may be described as any, some or all of the
 * following: region (e.g., North America), civic address (e.g. New York, US), latitude and longitude.
 */
public class LocationSDO extends STIXDomainObject {

    /** A name used to identify the Location. */
    String name;  // optional


    public LocationSDO(String name) {
        super(SDOtype.location);
        this.name = name;
    }

    public String toJSONString(){
        String returnString = super.toString();
        return returnString + "\t\t\"name\": \"" + this.name + "\"\n\t\t}";
    }
}
