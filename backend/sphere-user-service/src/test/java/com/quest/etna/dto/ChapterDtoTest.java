package com.quest.etna.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ChapterDtoTest {
    @Test
    void testGettersSettersToString() {
        ChapterDto dto1 = new ChapterDto();
        dto1.setId(1);
        dto1.setChapterName("Chapitre 1");
        dto1.setCourseId(99);

        ChapterDto dto2 = new ChapterDto(1, "Chapitre 1", 99);

        // On ne teste plus equals/hashCode car non redéfinis
        assertEquals("Chapitre 1", dto1.getChapterName());
        assertEquals(1, dto1.getId());
        assertEquals(99, dto1.getCourseId());
        assertNotNull(dto1.toString());
        assertNotNull(dto2.toString());
    }
} 