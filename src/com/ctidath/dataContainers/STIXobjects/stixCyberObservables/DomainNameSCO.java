package com.ctidath.dataContainers.STIXobjects.stixCyberObservables;

public class DomainNameSCO extends STIXCyberObservable{
    String value;  // required!
    public DomainNameSCO(String value) {
        super(SCOtype.domain_name);
        this.value = value;
    }

    @Override
    public String toJSONString(){
        String returnString = super.toString();
        returnString += "\t\t\"value\": \"" + this.value +"\"\n\t\t}";
        return returnString;
    }
}
