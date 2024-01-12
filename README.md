# CTI Discovery, Analytics & Threat Hunting (CTI-DATH) - PoC Development
This program crawls web forums and spots CTI-relevant posts that it later converts to STIX2.1 data and disseminates them to a TAXII2.1 server.

## Publications
- R. A. Ellinitakis, K. Fysarakis, P. Bountakas, G. Spanoudakis, "[Uncovering Hidden Threats: Automated, Machine Learning-based Discovery & Extraction of Cyber Threat Intelligence from Online Sources](https://ieeexplore.ieee.org/abstract/document/10679473/)," *2024 IEEE International Conference on Cyber Security and Resilience (CSR)*, pp. 1-6, 2024.
- K. Psarrou, P. Bountakas, D. Eleutheriou, R. A. Ellinitakis, K. Fysarakis, A. Lekidis, G. Spanoudakis, "[Enhanced-LLM extraction of CTI from unstructured threat reports. A tough nut to crack or a walk in the park?](https://www.sciencedirect.com/science/article/pii/S0167739X26001482)," *Future Generation Computer Systems*, 108514, 2026.

![img.png](img.png)
## How to build and run
To build the project, go to the project root and run:
```bash
mvn install
```
This assumes you have [Apache Maven](https://maven.apache.org/) and Java installed on your system.  
Now you can run the project as a server by going to the release folder(usually /target for Maven) and running:
```bash
java -jar cti-dath.jar data/config.properties
```
This will run the server with the default configuration, shipped with the release.
> The above assumes that the cti-dath services(Elasticsearch, ACHE Crawler and OpenTAXII) are up and running(and correctly configured in the configuration file).
### Custom Configuration
The configuration file must contain all the options below:
```
# HTML sourcecode preproccessor configuration
# (Example preprocessor configuration for https://breachforums.is)
mainTextIdentifier = .post_body
authorUsernameIdentifier = .post__user
userRankingIdentifier = a[href*=/reputation.php]
creationDateIdentifier = .post_date
postBoxIdentifier = .post
#CTI-relevant post selector configuration
minimumCTIRelevanceThreshold = 14
minimumSentenceLengthInWords = 50
minimumLetterPercentage = 97
numberOfThreads = 5
# Logical controller properties
domainNameOfServer = http://localhost
elasticSearchPort = 9200
ACHECrawlerPort = 8081
bufferSize = 100
ControllerCycleDurationInMinutes = 30
nameOfCrawler = test-crawler2
crawlerSeed = https://breachforums.is/
```
Explanation of some of the options:
- `mainTextIdentifier` is the html tag that identifies a Forum Post text. It is used by the Jsoup HTML parser to extract it. The same goes
for `authorUsernameIdentifier`,`creationDateIdentifier`,`creationDateIdentifier` and `postBoxIdentifier`.
- `minimumCTIRelevanceThreshold` CTI-dath uses a tf-idf statistical process to evaluate wether a forum post has CTI value or is irrelevant. 
A good starting point is a value of 10-15%, as below that you will get irrelevant content, and above that, almost nothing.
- `minimumLetterPercentage` A good way to estimate if something is human text, or some bot-generated ad, is the letter/symbol ratio: the more
alphabet letters(abcABC) there are in a sentence compared to symbols(like !@$> etc.), the more possible it is that it is human generated.
The value you give it, is the minimum percentage of this ratio, and a good starting point is 95%.
- `numberOfThreads` the forum post selection process can be quite CPU-intensive, and in some cases multithreading makes sense. This 
option, specifies the number of threads you want to use in this process(a good starting point is a little less than your actual cpu cores).
- `domainNameOfServer` the domain name of the server that runs the cti-dath services: OpenTAXII,Elasticsearch and ACHE Crawler. Can also be localhost.
## Java processing engine for CTI-DATH 
In this project, there is the java packet **com.ctidath** which handles all operations **after** the dark
web crawl. These operations include text extraction from HTML data, preprocessing, NLP preprocessing(tokenization,
lemmatization,stemming,POS-tagging, and Named Entity Recognition), forum post filtering (using its relevance to CTI),
and more.
### Java Implementation
There are 6 java packets, that each do a different job:
- **Preprocessor**: It contains the methods that parse the text from the crawler(either by reading files or an elasticsearch database), apply all the cleaning methods and forward the cleaned data to the next stage: the selector.  
- **Selector**: it contains the methods and logic to sieve through the massive amount of posts,and select only the few(usually 1 in 1000) that are of some actuall CTI significance.  
- **HelperMethods**: a set of methods that are there only for ease-of-use and cosmetic purposes.  
- **DataContainers**: the ontology of structured data inside the java program.  
- **Text2stix**:the main part of the program, aiming to extract context and information from the human-generated text produced by the selector and structure it into STIX 2.1 objects.
- **nlp**: the packet that  handles all the Natural Language Processing functionality.
- **Controller**: tha orchestrator of all the above, that runs them all anc passes configuration around.
- **Tests** A packet that contains all the tests for the methods of the code.  

Some of the logic is currently handled in Main(), while less significant functionality is implemented in tests as a guide.

## Internal functionality
The crawled Forum Posts can be either in file format, or in some database such as Elasticsearch.
- Either way, we can use 
the utilities in the `preprocessor` packet to get the HTML data, and apply preprocessing to it: extract the post text from 
the HTML, remove stop words etc. The every `preprocessor` instance, needs a `PreprocessorConfig`, that is different in every
website structure: it holds the rules needed to extract the text, which differ per forum. After that we will have an ArrayList of 
ForumPost objects, containing all the information we need to go forward.
    ```java
  class PreprocessorTest{
    PreprocessorConfig testConfig = new PreprocessorConfig(".post_body"
    ,".post__user","a[href*=/reputation.php]"
    ,".post_date", ".post",
    "./././scraped_html_data/");

    Preprocessor testPreproc = new Preprocessor(testConfig);
    ArrayList<ForumPost> allPosts = testPreproc.extractPostFields();
  }
    ```
- The unfiltered now posts are prpobably thousands, with the vast majority of them being unrelated to the CTI we want. We can now 
run the `nlp.selector` package methods, to sieve through the thousands of posts and get only the relevant ones.
  - The multithreaded, `nlp.selector.postThresholdMT()` judges how relevant to CTI each post text is, and returns only the 
posts that are above that. An example use looks like this:
  ```Java
  class ConfigSelector {
      SelectorConfig selectorConfig = new SelectorConfig();
      ArrayList<ForumPost> selectedPosts = postsThresholdMT(allPosts, 12, 50, 90, 7, selectorConfig);
  }
  ```
- Now that we have the few posts that are worth examining, we can apply to them all the NLP analysis tools we have with 
`nlp.NLPMethods.getAllNLPInfo()`, and print the results for each forum post. We can also extract all the SCOs(Stix Cyber-Observables),
by using the `SCOExtractor.findSCOs()` method. For example:
  ```Java
  class testPrintAllNLPData {
    for(ForumPost tempPost:selectedPosts){
          ArrayList<ArrayList<CyberObservable>> scos = SCOExtractor.findSCOs(tempPost);
          SCOExtractor.printSCOs(scos);
          NLPMethods.printNLPData(NLPMethods.getAllNLPInfo(tempPost.dataText));
        }
  } 
  ```
In the future, STIX output will be added.

### OpenNLP Named Entity Recognition
OpenNLP Named Entity Recognition is the means with which this project identifies entities of interest in text. The Named 
Entity Recognition is working with Max Entropy algorithms, developed by the Apache SF. These max entropy algorithms are based on pre-trained models.
Training of such models involves running a method that calls the respective training OpenNLP API on an existing dataset.
The dataset must be a text file, containing one sentence(or piece of text) per line, where the keyword referring to the 
Named Entity we want to train for, is annotated with `<START:type> keyword <END>` everywhere it occurs. These datasets 
can sometimes be found online, and be used with minimal changes. In some cases though, there is no dataset online that 
is compatible with the Named Entity we want to recognize. This is why I created a set of methods that aid in the creation
of a custom dataset.
#### Generate a custom dataset
When no compatible file can be found in a dataset online, the only option is for us to create our own dataset. This task 
cannot be done entirely by hand: OpenNLP suggests to have 15,000-50,000 annotated pieces of text for a minimally accurate
NER model. This lead me to develop a method to generate a custom training dataset, inspired by the web crawling already 
performed for the needs of this project: I can crawl the web and find the data I need. The procedure goes as follows:
- First, we provide a text file containing well-known instances of the named entity we want to spot, e.g. malware names
if we want to detect references to malware inside text. For example:
```
keywords.txt:

NativeZone
NavRAT
NotPetya
ObliqueRAT
...
```
Note that it is imperative to avoid any ambiguous words that might mean something else and poison the training dataset.
Words can also be commented out with a `#` in the beginning of the line, instead of being deleted.
- After that, we can call `nlp.NLPModelTrainer.generateTrainingDataFromKeywords()` providing this filepath as an input. 
What this method does, is it accesses the Google Search API to get 10-100 relevant links for each keyword. These links, 
are to websites relevant to each keyword we provided above. 
  - This is done internally by calling `nlp.NLPModelTrainer.getCrawlingSeeds()`: it returns a list of relevant URLs, while 
applying some filters, such as language restriction and exact terms to be matched. It uses the Google Search API, and requires
personal Google Cloud API keys. It is also subject to daily and hourly limits by Google, so it tends to be slow (think 10,000
results in 12 hours of running, with 20 different API keys).
  - Also internally, the links are accessed and the raw HTML data of each website is downloaded using 
`nlp.NLPModelTrainer.saveWebpageToFile()`, and saved in a directory.
  - These saved files, are internally accessed by `nlp.NLPModelTrainer.getTrainingDataFromHTMLFiles()`, and relevant pieces of text
get filtered(split to sentences, validate human-authored text, validate language, check if they contain the keyword etc.)
and annotated, to be finally proper training sentences. This uses Max-Entropy models from OpenNLP library, so it tends to 
be a little slow(see multithreading below).


The results of the method are two: a folder, containing all the downloaded HTML data(can be GBs big), and two text files:
one containing the URLs returned by google search queries, and one containing the training dataset that we are gonna use to 
train the NameFinder model. An example call can be seen here:
```Java
class testModelTraining{
  NLPModelTrainer myTrainer = new NLPModelTrainer("malware");
  myTrainer.googleAPIkeys= new String[]{"key1","key2","key3","key4"}; // initialize my (free account) google API keys, to bruteforce each one of them.
  myTrainer.googleCxKeys = new String[]{"CXkey1","CXkey2","CXkey3","CXkey4"};
  myTrainer.generateTrainingDataFromKeywords([path_to_find_keywords],[path_to_save_training_data],50,false,false);
}

```

>Note: A multithreaded version of `generateTrainingDataFromKeywords()` was added, `generateTrainingDataFromKeywordsMT()`. It runs 
with almost the exact same parameters, but WAY faster. Its limitation is though that the fast nature of the multiple threads, is exhausting
the Google search API limits almost instantly(e.g. 22 API keys in 20-30 mins). It is suggested to run the single-threaded 
method to gather HTML data, and then use the `alreadyHasFiles` option of `generateTrainingDataFromKeywordsMT()` to perform fast
operations on these files. For example, here we just extract training data from existing HTML files:
```Java
NLPModelTrainer.generateTrainingDataFromKeywordsMT(7,null,null, keywordsPath,htmlDataFilePath,"malware",true);
```

#### Train the model on the dataset
We can use the wrapper method embedded in the class `nlp.NLPModelTrainer`, `trainOpenNLPModel()` to train a model from inside the 
program(it can also be done with OpenNLP directly, from the command line). It needs the training dataset (annotated pieces of text)
and the output directory of the .bin file that is going to be used by NameFinderME functions to identify Named Entities in text.
An example can be seen here:
```Java
NLPModelTrainer myTrainer = new NLPModelTrainer("malware");
myTrainer.trainOpenNLPModel("[TRAININGDATA_for_malware]","[MODEL_for_malware].bin");
```
This can later be used in `nlp.NLPMethods.namedEntityRecognition()` to identify NEs in text, such as in 
SDO(Stix Domain Object) detection.


## Creating STIX Object inside the package
![img_2.png](readme_images/img_2.png)
The above basic STIX objects, with the basic functionality can be generated using this package. Below is an example of a 
creation of a STIX object Bundle:
```Java
class STIXDomainObjectTest {
  @Test
  void testSTIXObjectsToJSONString() {
      // create all the STIX objects
    STIXBundle myBundle = new STIXBundle();
    STIXObject mySDO2 = new IdentitySDO("John Doe");
    STIXObject mySDO = new MalwareSDO("Ryuk");
    STIXObject mySDO3 = new InfrastructureSDO("Example datacenter");
    LocationSDO mySDO4 = new LocationSDO("Springfield, 12345");
    ThreatActorSDO mySDO6 = new ThreatActorSDO("Elderwood of Europe");
    EmailAddressSCO mySCO = new EmailAddressSCO("jdoe@example.com");
    DomainNameSCO mySCO2 = new DomainNameSCO("www.example.com");
    IPv4AddressSCO mySCO3 = new IPv4AddressSCO("192.168.1.118");
    UrlSCO mySCO4 = new UrlSCO("https://docs.oasis-open.org/cti/stix/v2.1/os/stix-v2.1-os.pdf");
    DirectorySCO mySCO5 = new DirectorySCO("C:\\Users\\user\\IdeaProjects\\cti-dath\\src\\com\\ctidath\\dataContainers\\STIXobjects\\stixCyberObservables\\DirectorySCO.java");
    WinRegistryKeySCO mySCO6 = new WinRegistryKeySCO("HKEY_CURRENT_USER");
    RelationshipSRO mySRO = new RelationshipSRO("related-to",mySCO,mySCO2);
    RelationshipSRO mySRO2 = new RelationshipSRO("related-to[trial]", mySDO,mySDO2);
    NoteSDO mySDO5 = new NoteSDO("This was gathered by an online post!", mySCO);
    // add all STIX objects to the bundle STIX object
    myBundle.objects.add(mySDO);
    myBundle.objects.add(mySDO2);
    myBundle.objects.add(mySDO3);
    myBundle.objects.add(mySDO4);
    myBundle.objects.add(mySCO);
    myBundle.objects.add(mySCO2);
    myBundle.objects.add(mySCO3);
    myBundle.objects.add(mySCO4);
    myBundle.objects.add(mySCO5);
    myBundle.objects.add(mySCO6);
    myBundle.objects.add(mySRO);
    myBundle.objects.add(mySRO2);
    myBundle.objects.add(mySDO5);
    myBundle.objects.add(mySDO6);
    // add a note to ALL the above STIX objects!
    NoteSDO myNote2 = new NoteSDO("This was gathered by an online post!", myBundle.objects);
    myBundle.objects.add(myNote2);
    System.out.println(myBundle);
  }
}
```


Which results in the graph below(as provided from the OASIS tool at https://oasis-open.github.io/cti-stix-visualization/):  
![img_1.png](readme_images/img_1.png)
In the example above, some STIX objects and relationships are created and printed in JSON format, inside a STIX bundle.
These can be directly written to a JSON file as text. 


## How CTI-dath works as a server
In the same project, there is the KEA_stack folder, with the corresponding docker-compose.yml file from /KEA_stack.  
> This usually works out of the box. If it doesn't, disable elasticsearch external volumes in the `docker-compose.yml`.
>  Configuration of ACHE crawler can be done by tweaking `ache.yml`, and more settings can be found in the official documentation.
> To configure OpenCTI(if used), you can modify the `.env` file. The folders `data-ache` and `data-elastic` are used as
> shared volumes with the containers of ACHE and Elastic, and they must pre-exist.

This must be running somewhere,
either on the same machine(localhost) or on another server(in my case, a company test server @ http://localhost).
An example of running it can be seen here:
```Java
class ControllerTest {
  void runAsServerWithIntervals() {
    // Configure the HTML preprocessor...
    String postBodyID = ".post_body";
    String authorUsernameID = ".post__user";
    String userRankingID = "a[href*=/reputation.php]";
    String creationDateID = ".post_date";
    String postBoxID = ".post";
    
    PreprocessorConfig breachedConfig = new PreprocessorConfig(postBodyID,authorUsernameID,userRankingID
            ,creationDateID, postBoxID);

    //Configure the Post Selector...
    int minimumCTIRelevance = 5;  // 0-100 of how many words from the post text are related to CTI.
    int minimumSentenceLengthInLetters = 50;  // the minimum length of a text, measured in letters.
    int minimumLetterVsSymbolPercentage = 95;  // 0-100, the ratio of characters of the post text are letters (a-zA-Z).
    int numberOfThreads = 5;  // how many threads you want the selector to spawn and concurrently assess CTI-relevance.
    SelectorConfig selectorConfig = new SelectorConfig(minimumCTIRelevance,minimumSentenceLengthInLetters,
            minimumLetterVsSymbolPercentage,numberOfThreads);

    // Create the controller...
    String serverAddress = "http://localhost";  // the location where Elastic,Ache,OpenTAXII etc. are running.
    String elasticPort = "9200";
    String crawlerPort = "8080";
    int dataBufferSize = 100;  
    int cycleDurationInMiniutes = 10;
    String nameOfCrawler = "test-crawler";
    String crawlingSeedURL = "https://breachforums.is";
    Controller myController = new Controller(serverAddress,elasticPort,crawlerPort,dataBufferSize,cycleDurationInMiniutes,
            nameOfCrawler,crawlingSeedURL,breachedConfig,selectorConfig);

    // ... and run it.
    myController.runAsServerWithIntervals();
  }
}
```
The above, will run a 5-minute long crawl on the website "https://breachforums.is", while connecting to the ACHE crawler
which runs at http://localhost:8080, and the Elasticsearch instance running at http://localhost:9200.
The whole gathered data will be preprocessed by a preprocessor, `breachedPreprocessor`, to extract the different fields 
of data from the HTML and return it in the form of `ForumPost` objects. Then, the multithreaded `selector` extracts the
CTI-relevant forum posts(inside the controller) according to the configuration we gave it, `selectorConfig`. This will then
be tagged with NLP techniques. This "enriched" text will be then uploaded to the Elasticsearch under the index `tagged-posts`.
It will then be converted to STIX data and uploaded to the same elasticsearch instance, under the index `stix-bundles`. 
Finally, Elasticsearch data can be visualised from the Kibana instance running on the KEA stack, at port 5601.

## Dependencies
All dependencies are handled by Maven. More info, on the file ```pom.xml```.


