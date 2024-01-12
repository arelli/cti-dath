package com.ctidath.dataContainers.STIXobjects.stixCyberObservables;

public class IPv4AddressSCO extends STIXCyberObservable{
    String value;  // required
    public IPv4AddressSCO(String value) {
        super(SCOtype.ipv4_addr);
        this.value = value;
    }

    @Override
    public String toJSONString(){
        String returnString = super.toString();
        returnString += "\t\t\"value\": \"" + this.value +"\"\n\t\t}";
        return returnString;
    }
}
