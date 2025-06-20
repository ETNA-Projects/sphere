package com.quest.etna.service;

import com.quest.etna.dto.CourseRequestDto;
import com.quest.etna.dto.CourseResponseDto;
import com.quest.etna.interfaces.ICourseService;
import com.quest.etna.model.Course;
import com.quest.etna.model.Teacher;
import com.quest.etna.model.User;
import com.quest.etna.model.Classroom;
import com.quest.etna.repositories.CourseRepository;
import com.quest.etna.repositories.ClassroomRepository;
import com.quest.etna.mapper.CourseMapper;
import com.quest.etna.exception.ResourceNotFoundException;
import com.quest.etna.exception.UnauthorizedException;
import com.quest.etna.utils.RolesUtils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class CourseService implements ICourseService {

  @Autowired
  private CourseRepository courseRepository;

  @Autowired
  private ClassroomRepository classroomRepository;

  @Autowired
  private CourseMapper courseMapper;

  @Override
  public List<CourseResponseDto> getAll(User user) {
    return courseRepository.findAllWithRelations().stream()
        .map(courseMapper::toCourseResponseDto)
        .collect(Collectors.toList());
  }

  @Override
  public CourseResponseDto getById(int id, User user) {
    Course course = courseRepository.findByIdWithRelations(id)
        .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + id));
    return courseMapper.toCourseResponseDto(course);
  }

  @Override
  public CourseResponseDto create(CourseRequestDto courseDto, User user) {
    if (!RolesUtils.isTeacher(user)) {
      throw new UnauthorizedException("Only teachers can create courses.");
    }
    Teacher teacher = (Teacher) user;

    // Créer l'entité Course
    Course course = new Course();
    course.setCourseName(courseDto.getCourseName());
    course.setTeacher(teacher);

    // Récupérer et assigner la salle de classe
    Classroom classroom = classroomRepository.findById(courseDto.getClassroomId())
        .orElseThrow(() -> new ResourceNotFoundException("Classroom not found with id: " + courseDto.getClassroomId()));
    course.setClassroom(classroom);

    // Sauvegarder le cours
    Course savedCourse = courseRepository.save(course);

    // Recharger avec les relations pour le mapping
    Course courseWithRelations = courseRepository.findByIdWithRelations(savedCourse.getId())
        .orElseThrow(() -> new ResourceNotFoundException("Course not found after creation"));

    return courseMapper.toCourseResponseDto(courseWithRelations);
  }

  @Override
  public CourseResponseDto update(int id, CourseRequestDto courseDto, User user) {
    Course existingCourse = courseRepository.findByIdWithRelations(id)
        .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + id));

    // Mettre à jour les propriétés de base
    existingCourse.setCourseName(courseDto.getCourseName());

    // Récupérer et assigner la salle de classe si elle a changé
    if (courseDto.getClassroomId() != existingCourse.getClassroom().getId()) {
      Classroom classroom = classroomRepository.findById(courseDto.getClassroomId())
          .orElseThrow(
              () -> new ResourceNotFoundException("Classroom not found with id: " + courseDto.getClassroomId()));
      existingCourse.setClassroom(classroom);
    }

    // Sauvegarder les modifications
    Course updatedCourse = courseRepository.save(existingCourse);

    // Recharger avec les relations pour le mapping
    Course courseWithRelations = courseRepository.findByIdWithRelations(updatedCourse.getId())
        .orElseThrow(() -> new ResourceNotFoundException("Course not found after update"));

    return courseMapper.toCourseResponseDto(courseWithRelations);
  }

  @Override
  public void delete(int id, User user) {
    Course course = courseRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + id));

    courseRepository.deleteById(id);
  }

  @Override
  public List<CourseResponseDto> getByClassroom(int classroomId, User user) {
    return courseRepository.findByClassroomId(classroomId).stream()
        .map(courseMapper::toCourseResponseDto)
        .collect(Collectors.toList());
  }

  @Override
  public List<CourseResponseDto> getByCreator(int creatorId, User user) {
    return courseRepository.findByTeacherId(creatorId).stream()
        .map(courseMapper::toCourseResponseDto)
        .collect(Collectors.toList());
  }

  @Override
  public List<CourseResponseDto> searchByName(String name, User user) {
    return courseRepository.findByCourseNameContainingIgnoreCase(name).stream()
        .map(courseMapper::toCourseResponseDto)
        .collect(Collectors.toList());
  }
}