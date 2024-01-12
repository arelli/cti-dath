package com.ctidath.dataContainers.STIXobjects.stixDomainObjects;

public class ToolSDO extends STIXDomainObject{
    String name;  // required!
    public ToolSDO(String name) {
        super(SDOtype.tool);
        this.name = name;
    }

    public String toJSONString(){
        String returnString = super.toString();
        return returnString + "\t\t\"name\": \"" + this.name + "\"\n\t\t}";
    }
}
