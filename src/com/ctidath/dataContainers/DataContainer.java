package com.ctidath.dataContainers;

/**
 * This abstract Class describes the structure of a single datum(containing CTI of some form).
 * It can be implemented for example, for forum posts, as seen in com.ctidath.dataContainers.ForumPost .
 */
public abstract class DataContainer {
    public String author;
    public String source;
    public String dataText;
    public String date;
    public String getText(){
        return dataText;
    }

    public String getAuthor(){
        return author;
    }

    public String getSource(){
        return source;
    }


}
