package com.quest.etna.client;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class StorageClientTest {
    private StorageClient storageClient;
    private RestTemplate restTemplate;
    private final String storageServiceUrl = "http://localhost:8081";

    @BeforeEach
    void setUp() throws Exception {
        restTemplate = mock(RestTemplate.class);
        storageClient = new StorageClient(storageServiceUrl);
        // Injecter le mock RestTemplate via la réflexion
        Field field = StorageClient.class.getDeclaredField("restTemplate");
        field.setAccessible(true);
        field.set(storageClient, restTemplate);
    }

    @Test
    void testUploadFile_success() {
        MultipartFile file = mock(MultipartFile.class);
        when(file.getResource()).thenReturn(new ByteArrayResource(new byte[]{1,2,3}));
        when(restTemplate.postForObject(anyString(), any(), eq(String.class))).thenReturn("ok");
        String result = storageClient.uploadFile(file);
        assertEquals("ok", result);
    }

    @Test
    void testUploadGeneratedPdf_success() {
        when(restTemplate.postForObject(anyString(), any(), eq(String.class))).thenReturn("ok");
        String result = storageClient.uploadGeneratedPdf(new byte[]{1,2,3}, "file.pdf");
        assertEquals("ok", result);
    }

    @Test
    void testUploadFile_exception() {
        MultipartFile file = mock(MultipartFile.class);
        when(file.getResource()).thenReturn(new ByteArrayResource(new byte[]{1,2,3}));
        when(restTemplate.postForObject(anyString(), any(), eq(String.class))).thenThrow(new RuntimeException("fail"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> storageClient.uploadFile(file));
        assertTrue(ex.getMessage().contains("fail"));
    }

    @Test
    void testUploadGeneratedPdf_exception() {
        when(restTemplate.postForObject(anyString(), any(), eq(String.class))).thenThrow(new RuntimeException("fail"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> storageClient.uploadGeneratedPdf(new byte[]{1,2,3}, "file.pdf"));
        assertTrue(ex.getMessage().contains("fail"));
    }
} 