package com.ctidath.dataContainers.STIXobjects.stixCyberObservables;

public class EmailAddressSCO extends STIXCyberObservable{

    String value;  // the actual email adderss, required!

    public EmailAddressSCO(String value) {
        super(SCOtype.email_addr);
        this.value = value;
    }

    @Override
    public String toJSONString(){
        String returnString = super.toString();
        returnString += "\t\t\"value\": \"" + this.value +"\"\n\t\t}";
        return returnString;
    }
}
