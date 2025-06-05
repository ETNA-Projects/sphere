package com.quest.etna.service;

import com.quest.etna.dto.ClassroomDto;
import com.quest.etna.interfaces.IClassroomService;
import com.quest.etna.model.Classroom;
import com.quest.etna.model.User;
import com.quest.etna.repositories.ClassroomRepository;
import com.quest.etna.mapper.ClassroomMapper;
import com.quest.etna.exception.ResourceNotFoundException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ClassroomService implements IClassroomService {

  @Autowired
  private ClassroomRepository classroomRepository;

  @Autowired
  private ClassroomMapper classroomMapper;

  @Override
  public List<ClassroomDto> getAll(User user) {
    return classroomRepository.findAll().stream()
        .map(classroomMapper::toClassroomDto)
        .collect(Collectors.toList());
  }

  @Override
  public ClassroomDto getById(int id, User user) {
    Classroom classroom = classroomRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Classroom not found with id: " + id));
    return classroomMapper.toClassroomDto(classroom);
  }

  @Override
  public ClassroomDto create(ClassroomDto classroomDto, User user) {
    Classroom classroom = classroomMapper.toClassroom(classroomDto);
    Classroom savedClassroom = classroomRepository.save(classroom);
    return classroomMapper.toClassroomDto(savedClassroom);
  }

  @Override
  public ClassroomDto update(int id, ClassroomDto classroomDto, User user) {
    Classroom existingClassroom = classroomRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Classroom not found with id: " + id));

    Classroom classroom = classroomMapper.toClassroom(classroomDto);
    classroom.setId(id);
    Classroom updatedClassroom = classroomRepository.save(classroom);
    return classroomMapper.toClassroomDto(updatedClassroom);
  }

  @Override
  public void delete(int id, User user) {
    Classroom classroom = classroomRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Classroom not found with id: " + id));

    classroomRepository.deleteById(id);
  }

  @Override
  public List<ClassroomDto> getByEstablishment(int establishmentId, User user) {
    return classroomRepository.findByEstablishmentId(establishmentId).stream()
        .map(classroomMapper::toClassroomDto)
        .collect(Collectors.toList());
  }

  @Override
  public List<ClassroomDto> getByMainTeacher(int teacherId, User user) {
    return classroomRepository.findByMainTeacherId(teacherId).stream()
        .map(classroomMapper::toClassroomDto)
        .collect(Collectors.toList());
  }

  @Override
  public List<ClassroomDto> searchByName(String name, User user) {
    return classroomRepository.findByClassNameContainingIgnoreCase(name).stream()
        .map(classroomMapper::toClassroomDto)
        .collect(Collectors.toList());
  }
}