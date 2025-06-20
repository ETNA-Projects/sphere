package com.quest.etna.mapper;

import com.quest.etna.dto.QuizDto;
import com.quest.etna.model.Quiz;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class QuizMapperTest {

    private final QuizMapper mapper = QuizMapper.INSTANCE;

    @Test
    void testToQuizDto() {
        Quiz quiz = new Quiz();
        quiz.setId(42);
        quiz.setTitle("Test Quiz");
        quiz.setDescription("desc");
        // chapter and creator are null, so chapterId/creatorId should be 0/null
        QuizDto dto = mapper.toQuizDto(quiz);
        assertEquals(42, dto.getId());
        assertEquals("Test Quiz", dto.getTitle());
        assertEquals("desc", dto.getDescription());
    }

    @Test
    void testToQuiz() {
        QuizDto dto = new QuizDto();
        dto.setId(7);
        dto.setTitle("DTO Quiz");
        dto.setDescription("dto desc");
        dto.setChapterId(3);
        dto.setCreatorId(5);
        Quiz quiz = mapper.toQuiz(dto);
        assertEquals(7, quiz.getId());
        assertEquals("DTO Quiz", quiz.getTitle());
        assertEquals("dto desc", quiz.getDescription());
        // chapter and creator are ignored, so should be null
        assertNull(quiz.getChapter());
        assertNull(quiz.getCreator());
    }
} 