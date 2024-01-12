package com.ctidath.dataContainers.STIXobjects.stixDomainObjects;

import com.ctidath.dataContainers.STIXobjects.STIXObject;

import java.util.ArrayList;

public class NoteSDO extends STIXDomainObject {

    String content; // required (the content of the note)
    // TODO: make it able to hold a LIST of references to other bojects!
    ArrayList<String> object_refs; // required (the object it is referring to!

    public NoteSDO(String content, String object_refs) {
        super(SDOtype.note);
        this.object_refs = new ArrayList<>();
        this.object_refs.add(object_refs);
        this.content = content;
    }

    public NoteSDO(String content, STIXObject stixObject) {
        super(SDOtype.note);
        this.object_refs = new ArrayList<>();
        this.object_refs.add(stixObject.id);
        this.content = content;
    }

    public NoteSDO(String content, ArrayList<STIXObject> stixObjects) {
        super(SDOtype.note);
        this.object_refs = new ArrayList<>();
        for(STIXObject stixObject: stixObjects)
            this.object_refs.add(stixObject.id);
        this.content = content;
    }

    public String toJSONString(){
        String returnString = super.toString();
        returnString += "\t\t\"content\": \"" + this.content + "\",\n";
        returnString += "\t\t\"object_refs\": [\n";
        for(String id : this.object_refs) {
            if (id.equals(this.object_refs.getLast()))
                returnString += "\t\t\t\"" + id + "\"\n";
            else
                returnString += "\t\t\t\"" + id + "\",\n";
        }

        returnString +="\t\t]\n\t\t}";
        return returnString;
    }
}
