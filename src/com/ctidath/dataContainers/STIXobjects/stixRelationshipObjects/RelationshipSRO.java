package com.ctidath.dataContainers.STIXobjects.stixRelationshipObjects;

import com.ctidath.dataContainers.STIXobjects.STIXObject;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public class RelationshipSRO extends STIXObject {
    String type;  // required
    String relationship_type;  // required

    String source_ref;  // required! ID of other object
    String target_ref;  // required! ID of other object
    String description;  // optional, descriptive of the relationship type.


    public RelationshipSRO(String relationship_type,String source_ref, String target_ref) {
        this.type = "relationship";
        this.relationship_type = relationship_type;
        this.id = this.type+ "--" + UUID.randomUUID();
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SS");  // to print timestamps
        this.source_ref = source_ref;
        this.target_ref = target_ref;
    }

    public RelationshipSRO(String relationship_type,STIXObject source_ref, STIXObject target_ref) {
        this.type = "relationship";
        this.relationship_type = relationship_type;
        this.id = this.type+ "--" + UUID.randomUUID();
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SS");  // to print timestamps
        this.source_ref = source_ref.id;
        this.target_ref = target_ref.id;
    }

    @Override
    public String toJSONString(){
        String returnString = "\t\t{\n\t\t\"type\": \"" + this.type + "\",\n";
        returnString += "\t\t\"relationship_type\": \"" + this.relationship_type + "\",\n";
        returnString += "\t\t\"id\": \"" + this.id +"\",\n";
        returnString += "\t\t\"source_ref\": \""+this.source_ref+"\",\n";
        returnString += "\t\t\"target_ref\": \""+this.target_ref+"\"\n\t\t}";
        return returnString;
    }
}
