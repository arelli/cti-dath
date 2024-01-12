package com.ctidath.dataContainers.STIXobjects.stixDomainObjects;

import com.ctidath.dataContainers.STIXobjects.STIXObject;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.UUID;

public class STIXDomainObject extends STIXObject {
    // these are the Required(!!) fields for all objects.
    /**
     * The type property identifies the type of STIX Object.
     * The value of the type property MUST be the name
     * of one of the types of STIX Objects defined in
     * sections 4, 5, 6, and 7 (e.g., indicator) or the
     * name of a Custom Object as defined by section
     * 11.2.
     */
    public SDOtype type;  // required

    /**
     * The version of the STIX specification used to
     * represent this object.
     * The value of this property MUST be 2.1 for STIX
     * Objects defined according to this specification.
     * If objects are found where this property is not
     * present, the implicit value for all STIX Objects other
     * than SCOs is 2.0. Since SCOs are now top-level
     * objects in STIX 2.1, the default value for SCOs is
     * 2.1.
     */
    public String spec_version;  // required

    /**
     * The created property represents the time at which
     * the object was originally created.
     * The object creator can use the time it deems most
     * appropriate as the time the object was created. The
     * minimum precision MUST be milliseconds (three
     * digits after the decimal place in seconds), but MAY
     * be more precise.
     * The created property MUST NOT be changed
     * when creating a new version of the object.
     * See section 3.6 for further definition of versioning.
     */
    public String created;  // required(YYYY-MM-DDTHH:mm:ss) plus a Z in the end to indicate UTC...
    /**
     * The modified property is only used by STIX
     * Objects that support versioning and represents the
     * time that this particular version of the object was last
     * modified.
     * The object creator can use the time it deems most
     * appropriate as the time this version of the object
     * was modified. The minimum precision MUST be
     * milliseconds (three digits after the decimal place in
     * seconds), but MAY be more precise.
     * If the created property is defined, then the value of
     * the modified property for a given object version
     * MUST be later than or equal to the value of the
     * created property.
     * Object creators MUST set the modified property
     * when creating a new version of an object if the
     * created property was set.
     * See section 3.6 for further definition of versioning.
     */
    public String modified;  // ... example:"modified": "2016-01-20T12:31:12.123Z"

    // the common OPTIONAL fields
    /**
     * The created_by_ref property specifies the id
     * property of the identity object that describes the
     * entity that created this object.
     * If this attribute is omitted, the source of this
     * information is undefined. This may be used by
     * object creators who wish to remain anonymous.
     */
    public String created_by_ref;  // created by? author? maybe.

    /**
     * The revoked property is only used by STIX Objects
     * that support versioning and indicates whether the
     * object has been revoked.
     * Revoked objects are no longer considered valid by
     * the object creator. Revoking an object is permanent;
     * future versions of the object with this id MUST NOT
     * be created.
     * The default value of this property is false.
     * See section 3.6 for further definition of versioning.
     */
    public boolean revoked = false;  // if this particular piece of information is revoked

    /**
     * The labels property specifies a set of terms used
     * to describe this object. The terms are user-defined
     * or trust-group defined and their meaning is outside
     * the scope of this specification and MAY be ignored.
     * Where an object has a specific property defined in
     * the specification for characterizing subtypes of that
     * object, the labels property MUST NOT be used for
     * that purpose.
     * For example, the Malware SDO has a property
     * malware_types that contains a list of Malware
     * subtypes (dropper, RAT, etc.). In this example, the
     * labels property cannot be used to describe these
     * Malware subtypes.
     */
    public ArrayList<String> labels;

    /**
     * The confidence property identifies the confidence
     * that the creator has in the correctness of their data.
     * The confidence value MUST be a number in the
     * range of 0-100.
     * Appendix A contains a table of normative mappings
     * to other confidence scales that MUST be used when
     * presenting the confidence value in one of those
     * scales.
     * If the confidence property is not present, then the
     * confidence of the content is unspecified.
     */
    public int confidence;

    /**
     * The lang property identifies the language of the text
     * content in this object. When present, it MUST be a
     * language code conformant to [RFC5646]. If the
     * property is not present, then the language of the
     * content is en (English).
     * This property SHOULD be present if the object type
     * contains translatable text properties (e.g. name,
     * description).
     * The language of individual fields in this object MAY
     * be overridden by the lang property in granular
     * markings (see section 7.2.3).
     */
    public String lang;
    public String external_references;
    public String object_marking_refs;
    public String granular_markings;
    public String extensions;

    public STIXDomainObject(SDOtype type) {
        // create the default values.
        this.type = type;
        this.spec_version = "2.1";
        this.id = type.name().replace("_","-")+ "--" + UUID.randomUUID();
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SS");  // to print timestamps
        this.created = dtf.format(LocalDateTime.now()).replace(" ","T")+"Z";
        this.modified = dtf.format(LocalDateTime.now()).replace(" ","T")+"Z";
    }

    public enum SDOtype {
        attack_pattern,campaign,identity,indicator,infrastructure,location,malware,malware_analysis,opinion,report,
        note,observed_data,threat_actor,tool,vulnerability,course_of_action,grouping,incident,intrusion_set
    }

    @Override
    public String toString(){
        String returnString = "\t\t{\n\t\t\"type\": \"" + this.type.name().replace("_","-") + "\",\n";
        returnString += "\t\t\"spec_version\": \"" + this.spec_version +"\",\n";
        returnString += "\t\t\"id\": \"" + this.id +"\",\n";
        returnString += "\t\t\"created\": \"" + this.created +"\",\n";
        returnString += "\t\t\"modified\": \"" + this.modified +"\",\n";
        return returnString;
    }
}
