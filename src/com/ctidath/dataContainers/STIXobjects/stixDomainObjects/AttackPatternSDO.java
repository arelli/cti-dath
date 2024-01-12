package com.ctidath.dataContainers.STIXobjects.stixDomainObjects;

/**
 * Attack Patterns are a type of TTP that describe ways that adversaries attempt to compromise targets.
 * Attack Patterns are used to help categorize attacks, generalize specific attacks to the patterns that they
 * follow, and provide detailed information about how attacks are performed. An example of an attack
 * pattern is "spear phishing": a common type of attack where an attacker sends a carefully crafted e-mail
 * message to a party with the intent of getting them to click a link or open an attachment to deliver malware.
 * Attack Patterns can also be more specific; spear phishing as practiced by a particular threat actor (e.g.,
 * they might generally say that the target won a contest) can also be an Attack Pattern.
 */
public class AttackPatternSDO extends STIXDomainObject {
    /** A name used to identify the Attack Pattern. */
    String name;  // required


    public AttackPatternSDO(String name) {
        super(SDOtype.attack_pattern);
        this.name = name;
    }

    public String toJSONString(){
        String returnString = super.toString();
        return returnString+ "\t\t\"name\": \"" + this.name + "\"\n\t\t}";
    }
}
