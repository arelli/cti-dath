package com.ctidath.dataContainers.STIXobjects.stixCyberObservables;

public class UrlSCO extends STIXCyberObservable{
    String value;  // required (must conform to  RFC3986)
    public UrlSCO(String value) {
        super(SCOtype.url);
        this.value = value;
    }

    @Override
    public String toJSONString(){
        String returnString = super.toString();
        returnString += "\t\t\"value\": \"" + this.value +"\"\n\t\t}";
        return returnString;
    }
}
