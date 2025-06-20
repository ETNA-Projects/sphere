package com.quest.etna.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.quest.etna.model.Quiz;
import com.quest.etna.model.User;
import com.quest.etna.repositories.QuizRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class QuizGenerationService {

    @Value("${ia.service.url}")
    private String iaServiceUrl;

    @Value("${storage.service.url}")
    private String storageServiceUrl;

    @Autowired
    private QuizRepository quizRepository;

    private final RestTemplate restTemplate = new RestTemplate();

    public Map<String, Object> generateQuiz(MultipartFile file, String language, User creator) throws IOException {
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

        if (!storageResponse.getStatusCode().is2xxSuccessful()) {
            throw new RuntimeException("Erreur lors de l'upload du fichier: " + storageResponse.getBody());
        }

        // 2. Forward to IA service for quiz generation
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
                iaServiceUrl + "/api/v1/quiz/?lang=" + language,
                requestEntity,
                Map.class);

        if (!aiResponse.getStatusCode().is2xxSuccessful()) {
            throw new RuntimeException("Erreur lors de la génération du quiz: " + aiResponse.getBody());
        }

        // 3. Sauvegarder le quiz en base
        ObjectMapper mapper = new ObjectMapper();
        String quizJson = mapper.writeValueAsString(aiResponse.getBody());

        Quiz quiz = new Quiz();
        quiz.setContentData(quizJson);
        quiz.setCreator(creator);
        quiz.setTitle(file.getOriginalFilename());
        quiz.setCreatedAt(LocalDateTime.now());
        quiz = quizRepository.save(quiz);

        // 4. Retourner l'id et le JSON du quiz
        Map<String, Object> result = new HashMap<>();
        result.put("quizId", quiz.getId());
        result.put("quiz", aiResponse.getBody());
        return result;
    }
} 