package org.ctidath.app.service;

import lombok.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class TaxiiService {

    private final RestTemplate restTemplate;
    private final String baseUrl;
    private final String collectionId;
    private final String token;

    public TaxiiService(
            RestTemplate restTemplate,
            @Value("${opencti.taxii.base-url}") String baseUrl,
            @Value("${opencti.taxii.collection-id}") String collectionId,
            @Value("${opencti.taxii.token}") String token) {

        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
        this.collectionId = collectionId;
        this.token = token;
    }

    public void sendStixBundle(String stixBundleJson) {

        String url = String.format(
                "%s/taxii2/collections/%s/objects/",
                baseUrl,
                collectionId
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.valueOf("application/taxii+json"));
        headers.setBearerAuth(token);

        HttpEntity<String> entity = new HttpEntity<>(stixBundleJson, headers);

        ResponseEntity<Void> response = restTemplate.exchange(
                url,
                HttpMethod.POST,
                entity,
                Void.class
        );

        if (!response.getStatusCode().is2xxSuccessful()) {
            throw new IllegalStateException(
                    "Failed to send STIX bundle, status: " + response.getStatusCode()
            );
        }
    }
}