package com.ctidath.dataContainers.STIXobjects.stixDomainObjects;

import java.util.ArrayList;

/**
 * The Identity SDO can capture basic identifying information, contact information, and the sectors that the
 * Identity belongs to. Identity is used in STIX to represent, among other things, targets of attacks,
 * information sources, object creators, and threat actor identities.
 */
public class IdentitySDO extends STIXDomainObject {

    /** The name of this Identity(required). When referring
     to a specific entity (e.g., an individual or
     organization), this property SHOULD
     contain the canonical name of the
     specific entity
     */
    String name;  // required

    /**
     * A description(optional) that provides more details and context about the Identity,
     * potentially including its purpose and its key characteristics
     */
    String description; // optional

    /**
     * The list of roles(optional) that this Identity performs
     * (e.g., CEO, Domain Administrators,
     * Doctors, Hospital, or Retailer). No open
     * vocabulary is yet defined for this
     * property.
     */
    ArrayList<String> roles;  // optional


    // TODO: add the rest of the class variables

    public IdentitySDO(String name) {
        super(SDOtype.identity);
        this.name = name;
    }


    public String toJSONString(){
        String returnString = super.toString();
        return returnString + "\t\t\"name\": \"" + this.name + "\"\n\t\t}";
    }
}
