package com.quest.etna.client;

import com.quest.etna.dto.ExerciseGenerationDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.*;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class IAServiceClientTest {
    @Mock
    private RestTemplate restTemplate;

    @Mock
    private MultipartFile multipartFile;

    @InjectMocks
    private IAServiceClient iaServiceClient;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        iaServiceClient = new IAServiceClient("http://localhost:8082");
        // Remplace le RestTemplate interne par le mock
        java.lang.reflect.Field f;
        try {
            f = IAServiceClient.class.getDeclaredField("restTemplate");
            f.setAccessible(true);
            f.set(iaServiceClient, restTemplate);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void testExtractTitle() {
        when(restTemplate.postForObject(anyString(), any(), eq(String.class))).thenReturn("Titre extrait");
        String result = iaServiceClient.extractTitle("fileUrl", "fr");
        assertEquals("Titre extrait", result);
    }

    @Test
    void testExtractSummary() {
        when(restTemplate.postForObject(anyString(), any(), eq(String.class))).thenReturn("Résumé extrait");
        String result = iaServiceClient.extractSummary("fileUrl", "fr");
        assertEquals("Résumé extrait", result);
    }

    @Test
    void testGenerateExercise() {
        when(restTemplate.postForObject(anyString(), any(), eq(String.class))).thenReturn("Exercice généré");
        String result = iaServiceClient.generateExercise("fileUrl", "fr");
        assertEquals("Exercice généré", result);
    }

    @Test
    void testGenerateExercisePdf() {
        byte[] fakePdf = {1, 2, 3};
        ResponseEntity<byte[]> response = new ResponseEntity<>(fakePdf, HttpStatus.OK);
        when(restTemplate.exchange(anyString(), eq(HttpMethod.POST), any(), eq(byte[].class))).thenReturn(response);
        when(multipartFile.getResource()).thenReturn(new org.springframework.core.io.ByteArrayResource(new byte[]{1,2,3}));
        byte[] result = iaServiceClient.generateExercisePdf(multipartFile, "fr");
        assertArrayEquals(fakePdf, result);
    }

    @Test
    void testGenerateExerciseJson() throws Exception {
        String json = "{\"title\":\"Titre\",\"exercises\":[{\"title\":\"Exo1\",\"instruction\":\"Fais ceci\",\"answer\":\"42\"}]}";
        ResponseEntity<String> response = new ResponseEntity<>(json, HttpStatus.OK);
        when(restTemplate.exchange(anyString(), eq(HttpMethod.POST), any(), eq(String.class))).thenReturn(response);
        when(multipartFile.getResource()).thenReturn(new org.springframework.core.io.ByteArrayResource(new byte[]{1,2,3}));
        ExerciseGenerationDto dto = iaServiceClient.generateExerciseJson(multipartFile, "fr");
        assertNotNull(dto);
        assertEquals("Titre", dto.getTitle());
        assertNotNull(dto.getExercises());
        assertEquals(1, dto.getExercises().size());
        assertEquals("Exo1", dto.getExercises().get(0).getTitle());
    }
} 