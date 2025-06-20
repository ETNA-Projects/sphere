package com.quest.etna.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public class ExerciseGenerationDto {
    @JsonProperty("title")
    private String title;

    @JsonProperty("exercises")
    private List<ExerciseItem> exercises;

    public static class ExerciseItem {
        @JsonProperty("title")
        private String title;
        @JsonProperty("instruction")
        private String instruction;
        @JsonProperty("answer")
        private String answer;

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getInstruction() { return instruction; }
        public void setInstruction(String instruction) { this.instruction = instruction; }
        public String getAnswer() { return answer; }
        public void setAnswer(String answer) { this.answer = answer; }
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public List<ExerciseItem> getExercises() { return exercises; }
    public void setExercises(List<ExerciseItem> exercises) { this.exercises = exercises; }
} 