package com.ctidath.dataContainers.STIXobjects.stixCyberObservables;

public class WinRegistryKeySCO extends STIXCyberObservable{
    public String key;
    public WinRegistryKeySCO(String key) {
        super(SCOtype.windows_registry_key);
        this.key = key;
    }

    @Override
    public String toJSONString(){
        String returnString = super.toString();
        returnString += "\t\t\"key\": \"" + this.key +"\"\n\t\t}";
        return returnString;
    }
}
