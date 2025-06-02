package com.quest.etna.interfaces;

import com.quest.etna.dto.CourseDto;
import com.quest.etna.model.User;

import java.util.List;

public interface ICourseService {

  List<CourseDto> getAll(User user);

  CourseDto getById(int id, User user);

  CourseDto create(CourseDto courseDto, User user);

  CourseDto update(int id, CourseDto courseDto, User user);

  void delete(int id, User user);

  List<CourseDto> getByClassroom(int classroomId, User user);

  List<CourseDto> getByCreator(int creatorId, User user);

  List<CourseDto> searchByName(String name, User user);
}