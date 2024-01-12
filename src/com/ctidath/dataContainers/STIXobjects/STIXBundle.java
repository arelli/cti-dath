package com.ctidath.dataContainers.STIXobjects;


import java.util.ArrayList;
import java.util.UUID;

public class STIXBundle extends STIXObject{
    public String type;
    public ArrayList<STIXObject> objects;

    public STIXBundle() {
        this.type = "bundle";
        this.id = type+"--"+ UUID.randomUUID();
        this.objects = new ArrayList<>();
        this.spec_version = "2.1";  // the STIX specification version
    }

    /**
     * Translates the bundle of STIX data to a JSON-compatible String!
     * @return  A String that can be written into a file, as a valid STIX Object Bundle!
     */
    @Override
    public String toString() {  // TODO: replace with JSON.simple calls, to be fully compliant with RFC4627.
        String jsonReturnStringStart = "{\n\t\"id\": \""+this.id+"\",\n\t\"objects\": [\n";

        String jsonReturnMiddle = "";
        for(STIXObject stixObject : this.objects){
            jsonReturnMiddle+=stixObject.toJSONString();
            if(stixObject.equals(this.objects.getLast()))
                jsonReturnMiddle+="\n";  // if it is the last in the list, print only a newline.
            else
                jsonReturnMiddle+=",\n";  // if it is not the last, print a comma

        }
        String jsonReturnStringEnd = "\t],\n\t\"spec_version\": \""+ this.spec_version+"\",\n\t\"type\": \""
                +this.type+"\"\n}";
        return jsonReturnStringStart+jsonReturnMiddle+jsonReturnStringEnd;
    }

    /**
     * Returns the STIX Bundle in the TAXII envelope format(Specified in TAXII v2.1), suitable for sharing via TAXII
     * servers like OpenTAXII.
     * @return a json string, representing a STIX/TAXII envelope.
     */
    public String toTAXIIEnvelope(){
        String jsonReturnMiddle = "{\n\"objects\": [\n";
        for(STIXObject stixObject : this.objects){
            jsonReturnMiddle+=stixObject.toJSONString();
            if(stixObject.equals(this.objects.getLast()))
                jsonReturnMiddle+="\n";  // if it is the last in the list, print only a newline.
            else
                jsonReturnMiddle+=",\n";  // if it is not the last, print a comma

        }
        return jsonReturnMiddle+"\n]\n}";
    }
}
