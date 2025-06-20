package com.quest.etna.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.quest.etna.dto.QuizRequestDto;
import com.quest.etna.dto.QuizResponseDto;
import com.quest.etna.exception.ResourceNotFoundException;
import com.quest.etna.interfaces.IQuizService;
import com.quest.etna.mapper.QuizMapper;
import com.quest.etna.model.Quiz;
import com.quest.etna.model.User;
import com.quest.etna.repositories.QuizRepository;

@Service
public class QuizService implements IQuizService {

  @Autowired
  private QuizRepository quizRepository;

  @Autowired
  private QuizMapper quizMapper;

  @Override
  public List<QuizResponseDto> getAll(User user) {
    return quizRepository.findAll().stream()
        .map(quizMapper::toQuizResponseDto)
        .collect(Collectors.toList());
  }

  @Override
  public QuizResponseDto getById(int id, User user) {
    Quiz quiz = quizRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Quiz not found with id: " + id));
    return quizMapper.toQuizResponseDto(quiz);
  }

  @Override
  public QuizResponseDto create(QuizRequestDto quizDto, User user) {
    Quiz quiz = quizMapper.toQuiz(quizDto);
    quiz.setCreator(user);
    Quiz savedQuiz = quizRepository.save(quiz);
    return quizMapper.toQuizResponseDto(savedQuiz);
  }

  @Override
  public QuizResponseDto update(int id, QuizRequestDto quizDto, User user) {
    Quiz quiz = quizMapper.toQuiz(quizDto);
    quiz.setId(id);
    Quiz updatedQuiz = quizRepository.save(quiz);
    return quizMapper.toQuizResponseDto(updatedQuiz);
  }

  @Override
  public void delete(int id, User user) {
    quizRepository.deleteById(id);
  }

  @Override
  public List<QuizResponseDto> getByChapter(int chapterId, User user) {
    return quizRepository.findByChapterId(chapterId).stream()
        .map(quizMapper::toQuizResponseDto)
        .collect(Collectors.toList());
  }

  @Override
  public List<QuizResponseDto> getByCreator(int creatorId, User user) {
    return quizRepository.findByCreatorId(creatorId).stream()
        .map(quizMapper::toQuizResponseDto)
        .collect(Collectors.toList());
  }

  @Override
  public List<QuizResponseDto> searchByTitle(String title, User user) {
    return quizRepository.findByTitleContainingIgnoreCase(title).stream()
        .map(quizMapper::toQuizResponseDto)
        .collect(Collectors.toList());
  }

  public Quiz getQuizEntityById(int id, User user) {
    Quiz quiz = quizRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Quiz not found with id: " + id));
    // Optionnel : vérifier que l'utilisateur a le droit d'accéder à ce quiz
    return quiz;
  }
}