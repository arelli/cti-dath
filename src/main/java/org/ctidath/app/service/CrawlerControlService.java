package org.ctidath.app.service;

import org.springframework.web.client.RestClient;

public class CrawlerControlService {

    private final RestClient restClient;

    public CrawlerControlService(RestClient restClient) {
        this.restClient = restClient;
    }
//
//    public static String initiateCrawl(Long id) {
//        return restClient.get()
//                .uri("/users/{id}", id)
//                .retrieve()
//                .body(String.class);
//    }
//
//    public String pauseCrawl(String request) {
//        return restClient.post()
//                .uri("/orders")
//                .body(request)
//                .retrieve()
//                .body(String.class);
//    }
}
