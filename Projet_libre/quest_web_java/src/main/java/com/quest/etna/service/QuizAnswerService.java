package com.quest.etna.service;

import com.quest.etna.dto.QuizAnswerDto;
import com.quest.etna.interfaces.IQuizAnswerService;
import com.quest.etna.model.QuizAnswer;
import com.quest.etna.model.User;
import com.quest.etna.repositories.QuizAnswerRepository;
import com.quest.etna.mapper.QuizAnswerMapper;
import com.quest.etna.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class QuizAnswerService implements IQuizAnswerService {

  @Autowired
  private QuizAnswerRepository quizAnswerRepository;

  @Autowired
  private QuizAnswerMapper quizAnswerMapper;

  @Override
  public List<QuizAnswerDto> getAll(User user) {
    return quizAnswerRepository.findAll().stream()
        .map(quizAnswerMapper::toQuizAnswerDto)
        .collect(Collectors.toList());
  }

  @Override
  public QuizAnswerDto getById(int id, User user) {
    QuizAnswer answer = quizAnswerRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("QuizAnswer not found with id: " + id));
    return quizAnswerMapper.toQuizAnswerDto(answer);
  }

  @Override
  public QuizAnswerDto create(QuizAnswerDto answerDto, User user) {
    QuizAnswer answer = quizAnswerMapper.toQuizAnswer(answerDto);
    QuizAnswer savedAnswer = quizAnswerRepository.save(answer);
    return quizAnswerMapper.toQuizAnswerDto(savedAnswer);
  }

  @Override
  public QuizAnswerDto update(int id, QuizAnswerDto answerDto, User user) {
    QuizAnswer existingAnswer = quizAnswerRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("QuizAnswer not found with id: " + id));

    QuizAnswer answer = quizAnswerMapper.toQuizAnswer(answerDto);
    answer.setId(id);
    QuizAnswer updatedAnswer = quizAnswerRepository.save(answer);
    return quizAnswerMapper.toQuizAnswerDto(updatedAnswer);
  }

  @Override
  public void delete(int id, User user) {
    QuizAnswer answer = quizAnswerRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("QuizAnswer not found with id: " + id));

    quizAnswerRepository.deleteById(id);
  }

  @Override
  public List<QuizAnswerDto> getByQuestion(int questionId, User user) {
    return quizAnswerRepository.findByQuestionId(questionId).stream()
        .map(quizAnswerMapper::toQuizAnswerDto)
        .collect(Collectors.toList());
  }

  @Override
  public List<QuizAnswerDto> getByCorrect(boolean correct, User user) {
    return quizAnswerRepository.findByCorrect(correct).stream()
        .map(quizAnswerMapper::toQuizAnswerDto)
        .collect(Collectors.toList());
  }

  @Override
  public List<QuizAnswerDto> getByQuestionAndCorrect(int questionId, boolean correct, User user) {
    return quizAnswerRepository.findByQuestionIdAndCorrect(questionId, correct).stream()
        .map(quizAnswerMapper::toQuizAnswerDto)
        .collect(Collectors.toList());
  }
}