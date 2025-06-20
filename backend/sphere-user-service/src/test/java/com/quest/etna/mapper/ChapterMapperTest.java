package com.quest.etna.mapper;

import com.quest.etna.dto.ChapterDto;
import com.quest.etna.model.Chapter;
import com.quest.etna.model.Course;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ChapterMapperTest {
    private final ChapterMapper mapper = ChapterMapper.INSTANCE;

    @Test
    void testToChapterDto() {
        Course course = new Course();
        course.setId(99);
        Chapter chapter = new Chapter();
        chapter.setId(1);
        chapter.setChapterName("Chapitre 1");
        chapter.setCourse(course);

        ChapterDto dto = mapper.toChapterDto(chapter);
        assertNotNull(dto);
        assertEquals(chapter.getId(), dto.getId());
        assertEquals(chapter.getChapterName(), dto.getChapterName());
        assertEquals(course.getId(), dto.getCourseId());
    }

    @Test
    void testToChapter() {
        ChapterDto dto = new ChapterDto();
        dto.setId(1);
        dto.setChapterName("Chapitre 1");
        dto.setCourseId(99);

        Chapter chapter = mapper.toChapter(dto);
        assertNotNull(chapter);
        assertEquals(dto.getId(), chapter.getId());
        assertEquals(dto.getChapterName(), chapter.getChapterName());
        // course et contents sont ignorés par le mapping
        assertNull(chapter.getCourse());
        assertNull(chapter.getContents());
    }
} 