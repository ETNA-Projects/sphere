package com.quest.etna.service;

import com.quest.etna.dto.QuizQuestionDto;
import com.quest.etna.interfaces.IQuizQuestionService;
import com.quest.etna.model.QuizQuestion;
import com.quest.etna.model.User;
import com.quest.etna.repositories.QuizQuestionRepository;
import com.quest.etna.mapper.QuizQuestionMapper;
import com.quest.etna.exception.ResourceNotFoundException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class QuizQuestionService implements IQuizQuestionService {

  @Autowired
  private QuizQuestionRepository quizQuestionRepository;

  @Autowired
  private QuizQuestionMapper quizQuestionMapper;

  @Override
  public List<QuizQuestionDto> getAll(User user) {
    return quizQuestionRepository.findAll().stream()
        .map(quizQuestionMapper::toQuizQuestionDto)
        .collect(Collectors.toList());
  }

  @Override
  public QuizQuestionDto getById(int id, User user) {
    QuizQuestion question = quizQuestionRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("QuizQuestion not found with id: " + id));
    return quizQuestionMapper.toQuizQuestionDto(question);
  }

  @Override
  public QuizQuestionDto create(QuizQuestionDto questionDto, User user) {
    QuizQuestion question = quizQuestionMapper.toQuizQuestion(questionDto);
    QuizQuestion savedQuestion = quizQuestionRepository.save(question);
    return quizQuestionMapper.toQuizQuestionDto(savedQuestion);
  }

  @Override
  public QuizQuestionDto update(int id, QuizQuestionDto questionDto, User user) {
    QuizQuestion existingQuestion = quizQuestionRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("QuizQuestion not found with id: " + id));

    QuizQuestion question = quizQuestionMapper.toQuizQuestion(questionDto);
    question.setId(id);
    QuizQuestion updatedQuestion = quizQuestionRepository.save(question);
    return quizQuestionMapper.toQuizQuestionDto(updatedQuestion);
  }

  @Override
  public void delete(int id, User user) {
    QuizQuestion question = quizQuestionRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("QuizQuestion not found with id: " + id));

    quizQuestionRepository.deleteById(id);
  }

  @Override
  public List<QuizQuestionDto> getByQuiz(int quizId, User user) {
    return quizQuestionRepository.findByQuizId(quizId).stream()
        .map(quizQuestionMapper::toQuizQuestionDto)
        .collect(Collectors.toList());
  }

  @Override
  public List<QuizQuestionDto> searchByStatement(String statement, User user) {
    return quizQuestionRepository.findByStatementContainingIgnoreCase(statement).stream()
        .map(quizQuestionMapper::toQuizQuestionDto)
        .collect(Collectors.toList());
  }
}