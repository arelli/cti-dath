package com.ctidath.dataContainers;

import com.google.gson.Gson;
import com.ctidath.helperMethods.HelperMethods;

import java.io.Serializable;

/**
 * This is an implementation of the dataContainer, and is used to store and process human-generated CTI found
 * on **forums** only, hence the name. It is used to pass information between parts of the program.
 */

public class ForumPost extends DataContainer implements Serializable {
    public ForumPost(String userReputation, String postUsername, String postText, String postDate, String postSource) {
        super();
        this.reputationScore = userReputation;
        this.author = postUsername;
        this.dataText = postText;
        this.date = postDate;
        this.source = postSource;
        this.taggedText = new TaggedText();
    }

    /** of the user, in the forum*/
    public String reputationScore;
    /** the processed text from NLP operations will be stored here, e.g. stop-word filtering*/
    public String processedText;  // TODO: phase out
    public TaggedText taggedText;  // This holds all the tags of the text, and the text itself.

    public ForumPost(String postText) {
        super();
        this.dataText = postText;
        this.taggedText = new TaggedText();
    }

    @Override
    public String toString(){
        String returnString = "Online Forum Post\ndate: " + this.date +"\nusername:" + this.author +"\ntext:" + this.dataText;
        returnString += "\nURL of post: " + this.source;
        return returnString;
    }

    /**
     * Returns an accurate representation of this object, but as a JSON! It can be parsed back, with
     * <pre>
     * Gson gson = new Gson();
     * gson.fromJson(JSONString, ForumPost.class)
     * </pre>
     * LIMITATIONS: it CANNOT represent the Parse field of the Tagged text for some reason, se we omit it.
     * @return a string that is a Valid JSON representation of the current object instance.
     */
    public String toJSONString(){
        Gson gson = new Gson();
        this.taggedText.parse = null;  // TODO: understand why GSON javaObject->JSONString throws stackOverflowError if this is not null!!!
        return gson.toJson(this);
    }



}
