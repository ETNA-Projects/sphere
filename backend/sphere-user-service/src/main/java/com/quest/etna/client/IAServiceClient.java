package com.quest.etna.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import java.util.HashMap;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpMethod;
import org.springframework.util.MultiValueMap;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.multipart.MultipartFile;
import com.quest.etna.dto.ExerciseGenerationDto;
import com.fasterxml.jackson.databind.ObjectMapper;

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

    public String generateExercise(String fileUrl, String lang) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        Map<String, String> body = new HashMap<>();
        body.put("fileUrl", fileUrl);
        body.put("lang", lang);
        HttpEntity<Map<String, String>> requestEntity = new HttpEntity<>(body, headers);
        try {
            return restTemplate.postForObject(iaServiceUrl + "/exercise/generate", requestEntity, String.class);
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la génération de l'exercice: " + e.getMessage());
        }
    }

    public byte[] generateExercisePdf(MultipartFile file, String lang) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", file.getResource());
        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);
        String url = iaServiceUrl + "/api/v1/exercise/create-pdf?lang=" + lang;
        try {
            ResponseEntity<byte[]> response = restTemplate.exchange(
                url, HttpMethod.POST, requestEntity, byte[].class
            );
            return response.getBody();
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la génération du PDF d'exercice: " + e.getMessage());
        }
    }

    public ExerciseGenerationDto generateExerciseJson(MultipartFile file, String lang) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", file.getResource());
        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);
        String url = iaServiceUrl + "/api/v1/exercise/create-json?lang=" + lang;
        try {
            ResponseEntity<String> response = restTemplate.exchange(
                url, HttpMethod.POST, requestEntity, String.class
            );
            ObjectMapper mapper = new ObjectMapper();
            return mapper.readValue(response.getBody(), ExerciseGenerationDto.class);
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la génération JSON d'exercice: " + e.getMessage());
        }
    }
} 