package com.quest.etna.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import com.quest.etna.dto.CourseRequestDto;
import com.quest.etna.dto.CourseResponseDto;
import com.quest.etna.model.Course;

@Mapper(componentModel = "spring")
public interface CourseMapper {

  // Request DTO -> Entity (pour create/update)
  @Mapping(target = "classroom", ignore = true)
  @Mapping(target = "teacher", ignore = true)
  @Mapping(target = "chapters", ignore = true)
  @Mapping(target = "id", ignore = true)
  Course toCourse(CourseRequestDto dto);

  // Entity -> Response DTO (pour GET)
  @Mapping(target = "classroomName", source = "classroom.className")
  @Mapping(target = "teacherUsername", source = "teacher.username")
  CourseResponseDto toCourseResponseDto(Course course);
}
