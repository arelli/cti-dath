package org.ctidath.app.controller;

import lombok.extern.slf4j.Slf4j;
import org.ctidath.app.dto.WebsiteInfo;
import org.ctidath.app.service.CrawlerDirectService;
import org.ctidath.app.service.TaxiiService;
import org.ctidath.app.service.WebsiteRmqPublisher;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;


@Slf4j
@RestController
@Validated
@RequestMapping(value = "/ctidath")
public class Controller {

    private final CrawlerDirectService crawlerDirect;
    private final WebsiteRmqPublisher publisher;
    private final TaxiiService taxiiService;


    public Controller(CrawlerDirectService crawlerDirect, WebsiteRmqPublisher publisher, TaxiiService taxiiService) {
        this.crawlerDirect = crawlerDirect;
        this.publisher = publisher;
        this.taxiiService = taxiiService;
    }



    @GetMapping("/getNext")
    public ResponseEntity<WebsiteInfo> index() {
        log.info("user requested / resource.");
        try{
            WebsiteInfo response = crawlerDirect.crawl("https://thehackernews.com/2025/12/react2shell-vulnerability-actively.html");

//            publisher.publish(response);  // publish to RabbitMQ configured in application.yml

            return ResponseEntity.ok(response);

        }
        catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping(
            value = "/stixReport",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> predefinedCriteriaInitializeProject(String stixBundleAsString){
        // send the report to OpenCTI
        taxiiService.sendStixBundle(stixBundleAsString);
        return ResponseEntity.ok("done.");
    }
}
