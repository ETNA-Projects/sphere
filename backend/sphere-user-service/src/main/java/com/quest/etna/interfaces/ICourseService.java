package com.quest.etna.interfaces;

import com.quest.etna.dto.CourseRequestDto;
import com.quest.etna.dto.CourseResponseDto;
import com.quest.etna.model.User;

import java.util.List;

public interface ICourseService {

  List<CourseResponseDto> getAll(User user);

  CourseResponseDto getById(int id, User user);

  CourseResponseDto create(CourseRequestDto courseDto, User user);

  CourseResponseDto update(int id, CourseRequestDto courseDto, User user);

  void delete(int id, User user);

  List<CourseResponseDto> getByClassroom(int classroomId, User user);

  List<CourseResponseDto> getByCreator(int creatorId, User user);

  List<CourseResponseDto> searchByName(String name, User user);
}