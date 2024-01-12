package com.ctidath.preprocessor;

/**
 * The preprocessorConfig object is used to store the different variables that the preprocessor is required to run.
 * A common example would be HTML field identifiers, that change between each forum/online source. A preprocessorConfig
 * object must be created for every different website that we crawl, to mach its structure.
 */

public class PreprocessorConfig {
    /**
     * The configuration variables of the Preprocessor module will be stored here. Some of the variables include
     * the rules of the text extractor(which classes of HTML should I consider as forum post text?).
     * For more information on identifiers, visit Jsoup documentation
     * @param mainTextIdentifier It is the html class or tag that identifies the **field** of the main text of interest.
     * @param authorUsernameIdentifier The same as above, but for the username of the person that created the main text.
     * @param userRankingIdentifier Many online sources (like forums) use user ranking, and we need that. Same as above.
     * @param creationDateIdentifier The identifier of the date the above content was posted in the online source.
     * @param wholePostIdentifier The identifier of the whole post(that contains all the above in it, in HTML)
     */
    public PreprocessorConfig(String mainTextIdentifier, String authorUsernameIdentifier, String userRankingIdentifier
            , String creationDateIdentifier, String wholePostIdentifier) {
        this.mainTextIdentifier = mainTextIdentifier;
        this.authorUsernameIdentifier = authorUsernameIdentifier;
        this.userRankingIdentifier = userRankingIdentifier;
        this.creationDateIdentifier = creationDateIdentifier;
        this.wholePostIdentifier = wholePostIdentifier;
    }

    // TODO: create a constructor that can be instantiated from a JSON text file, that will act as a config.(e.g. with gson)
    public String mainTextIdentifier;
    public String authorUsernameIdentifier;
    public String userRankingIdentifier;  //TODO: make it an integer
    public String creationDateIdentifier;
    public String wholePostIdentifier;


}
