package com.quest.etna.service;

import com.quest.etna.client.StorageClient;
import com.quest.etna.client.IAServiceClient;
import com.quest.etna.model.Resume;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.client.RestTemplate;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.util.MultiValueMap;
import org.springframework.util.LinkedMultiValueMap;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;

@Service
public class ResumeService {

    private final RestTemplate restTemplate;

    @Value("${ia.service.url}")
    private String iaServiceUrl;

    @Value("${storage.service.url}")
    private String storageServiceUrl;

    @Autowired
    private StorageClient storageClient;

    @Autowired
    private IAServiceClient iaServiceClient;

    public ResumeService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public Resume uploadResume(MultipartFile file, String language) throws IOException {
        // 1. Upload file to storage service
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", new ByteArrayResource(file.getBytes()) {
            @Override
            public String getFilename() {
                return file.getOriginalFilename();
            }
        });

        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);
        ResponseEntity<String> storageResponse = restTemplate.postForEntity(
                storageServiceUrl + "/upload",
                requestEntity,
                String.class);

        if (storageResponse.getStatusCode() != HttpStatus.OK) {
            throw new RuntimeException("Erreur lors de l'upload du fichier: " + storageResponse.getBody());
        }

        // 2. Process with AI service
        headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        body = new LinkedMultiValueMap<>();
        body.add("file", new ByteArrayResource(file.getBytes()) {
            @Override
            public String getFilename() {
                return file.getOriginalFilename();
            }
        });

        requestEntity = new HttpEntity<>(body, headers);
        ResponseEntity<Map> aiResponse = restTemplate.postForEntity(
                iaServiceUrl + "/api/v1/resume/?lang=" + language,
                requestEntity,
                Map.class);

        if (aiResponse.getStatusCode() != HttpStatus.OK) {
            throw new RuntimeException("Erreur lors du traitement du CV: " + aiResponse.getBody());
        }

        // 3. Create and return Resume object
        Resume resume = new Resume();
        resume.setOriginalFileName(file.getOriginalFilename());
        resume.setFileUrl(storageResponse.getBody());
        resume.setLanguage(language);
        resume.setSummary((String) aiResponse.getBody().get("summary"));
        resume.setCreatedAt(LocalDateTime.now());

        return resume;
    }
}