package com.ctidath.dataContainers.STIXobjects.stixCyberObservables;

public class DirectorySCO extends STIXCyberObservable{
    public String path;
    public DirectorySCO(String path) {
        super(SCOtype.directory);
        this.path = path.replace("\\","\\\\");  // to comply with JSON parsing, backslashes must be escaped!
    }

    @Override
    public String toJSONString(){
        String returnString = super.toString();
        returnString += "\t\t\"path\": \"" + this.path +"\"\n\t\t}";
        return returnString;
    }
}
