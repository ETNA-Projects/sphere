package com.quest.etna.mapper;

import com.quest.etna.dto.ClassroomDto;
import com.quest.etna.model.Classroom;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface ClassroomMapper {

  ClassroomMapper INSTANCE = Mappers.getMapper(ClassroomMapper.class);

  // Classroom -> ClassroomDto
  @Mapping(target = "establishmentId", source = "establishment.id")
  @Mapping(target = "mainTeacherId", source = "mainTeacher.id")
  ClassroomDto toClassroomDto(Classroom classroom);

  // ClassroomDto -> Classroom
  @Mapping(target = "establishment", ignore = true)
  @Mapping(target = "mainTeacher", ignore = true)
  @Mapping(target = "courses", ignore = true)
  Classroom toClassroom(ClassroomDto classroomDto);
}