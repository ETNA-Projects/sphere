package com.quest.etna.mapper;

import com.quest.etna.dto.CourseDto;
import com.quest.etna.model.Course;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface CourseMapper {

  CourseMapper INSTANCE = Mappers.getMapper(CourseMapper.class);

  // Course -> CourseDto
  @Mapping(target = "classroomId", source = "classroom.id")
  @Mapping(target = "teacherId", source = "teacher.id")
  CourseDto toCourseDto(Course course);

  // CourseDto -> Course
  @Mapping(target = "classroom", ignore = true)
  @Mapping(target = "teacher", ignore = true)
  @Mapping(target = "chapters", ignore = true)
  Course toCourse(CourseDto courseDto);
}