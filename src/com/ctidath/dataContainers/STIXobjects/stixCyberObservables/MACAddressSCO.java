package com.ctidath.dataContainers.STIXobjects.stixCyberObservables;

public class MACAddressSCO extends STIXCyberObservable{
    String value;  // required
    public MACAddressSCO(String value) {
        super(SCOtype.mac_addr);
        this.value = value;
    }

    @Override
    public String toJSONString(){
        String returnString = super.toString();
        returnString += "\t\t\"value\": \"" + this.value +"\"\n\t\t}";
        return returnString;
    }
}
