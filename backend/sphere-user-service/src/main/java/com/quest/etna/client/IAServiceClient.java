package com.quest.etna.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import java.util.HashMap;
import java.util.Map;

@Component
public class IAServiceClient {

    private final RestTemplate restTemplate;
    private final String iaServiceUrl;

    public IAServiceClient(@Value("${ia.service.url}") String iaServiceUrl) {
        this.restTemplate = new RestTemplate();
        this.iaServiceUrl = iaServiceUrl;
    }

    public String extractTitle(String fileUrl, String lang) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, String> body = new HashMap<>();
        body.put("fileUrl", fileUrl);
        body.put("lang", lang);

        HttpEntity<Map<String, String>> requestEntity = new HttpEntity<>(body, headers);

        try {
            return restTemplate.postForObject(iaServiceUrl + "/extract/title", requestEntity, String.class);
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de l'extraction du titre: " + e.getMessage());
        }
    }

    public String extractSummary(String fileUrl, String lang) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, String> body = new HashMap<>();
        body.put("fileUrl", fileUrl);
        body.put("lang", lang);

        HttpEntity<Map<String, String>> requestEntity = new HttpEntity<>(body, headers);

        try {
            return restTemplate.postForObject(iaServiceUrl + "/extract/summary", requestEntity, String.class);
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de l'extraction du résumé: " + e.getMessage());
        }
    }
} 