package com.quest.etna.interfaces;

import com.quest.etna.dto.ClassroomRequestDto;
import com.quest.etna.dto.ClassroomResponseDto;
import com.quest.etna.model.User;

import java.util.List;

public interface IClassroomService {

  List<ClassroomResponseDto> getAll(User user);

  ClassroomResponseDto getById(int id, User user);

  List<ClassroomResponseDto> getMyClassrooms(User user);

  ClassroomResponseDto create(ClassroomRequestDto classroomDto, User user);

  ClassroomResponseDto update(int id, ClassroomRequestDto classroomDto, User user);

  void delete(int id, User user);

  List<ClassroomResponseDto> getByEstablishment(int establishmentId, User user);

  List<ClassroomResponseDto> getByMainTeacher(int teacherId, User user);

  List<ClassroomResponseDto> searchByName(String name, User user);
}