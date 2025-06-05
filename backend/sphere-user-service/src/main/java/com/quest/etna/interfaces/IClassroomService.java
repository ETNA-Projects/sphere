package com.quest.etna.interfaces;

import com.quest.etna.dto.ClassroomDto;
import com.quest.etna.model.User;

import java.util.List;

public interface IClassroomService {

  List<ClassroomDto> getAll(User user);

  ClassroomDto getById(int id, User user);

  ClassroomDto create(ClassroomDto classroomDto, User user);

  ClassroomDto update(int id, ClassroomDto classroomDto, User user);

  void delete(int id, User user);

  List<ClassroomDto> getByEstablishment(int establishmentId, User user);

  List<ClassroomDto> getByMainTeacher(int teacherId, User user);

  List<ClassroomDto> searchByName(String name, User user);
}