package com.quest.etna.service;

import com.quest.etna.dto.CourseDto;
import com.quest.etna.interfaces.ICourseService;
import com.quest.etna.model.Course;
import com.quest.etna.model.Teacher;
import com.quest.etna.model.User;
import com.quest.etna.repositories.CourseRepository;
import com.quest.etna.mapper.CourseMapper;
import com.quest.etna.exception.ResourceNotFoundException;
import com.quest.etna.exception.UnauthorizedException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CourseService implements ICourseService {

  @Autowired
  private CourseRepository courseRepository;

  @Autowired
  private CourseMapper courseMapper;

  @Override
  public List<CourseDto> getAll(User user) {
    return courseRepository.findAll().stream()
        .map(courseMapper::toCourseDto)
        .collect(Collectors.toList());
  }

  @Override
  public CourseDto getById(int id, User user) {
    Course course = courseRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + id));
    return courseMapper.toCourseDto(course);
  }

  @Override
  public CourseDto create(CourseDto courseDto, User user) {
    if (!(user instanceof Teacher)) {
      throw new UnauthorizedException("Only teachers can create courses.");
    }
    Teacher teacher = (Teacher) user;

    Course course = courseMapper.toCourse(courseDto);
    course.setTeacher(teacher); // maintenant OK
    Course savedCourse = courseRepository.save(course);
    return courseMapper.toCourseDto(savedCourse);
  }

  @Override
  public CourseDto update(int id, CourseDto courseDto, User user) {
    Course existingCourse = courseRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + id));

    Course course = courseMapper.toCourse(courseDto);
    course.setId(id);
    Course updatedCourse = courseRepository.save(course);
    return courseMapper.toCourseDto(updatedCourse);
  }

  @Override
  public void delete(int id, User user) {
    Course course = courseRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + id));

    courseRepository.deleteById(id);
  }

  @Override
  public List<CourseDto> getByClassroom(int classroomId, User user) {
    return courseRepository.findByClassroomId(classroomId).stream()
        .map(courseMapper::toCourseDto)
        .collect(Collectors.toList());
  }

  @Override
  public List<CourseDto> getByCreator(int creatorId, User user) {
    return courseRepository.findByTeacherId(creatorId).stream()
        .map(courseMapper::toCourseDto)
        .collect(Collectors.toList());
  }

  @Override
  public List<CourseDto> searchByName(String name, User user) {
    return courseRepository.findByCourseNameContainingIgnoreCase(name).stream()
        .map(courseMapper::toCourseDto)
        .collect(Collectors.toList());
  }
}