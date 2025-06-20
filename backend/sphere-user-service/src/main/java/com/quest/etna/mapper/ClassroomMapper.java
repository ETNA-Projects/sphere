package com.quest.etna.mapper;

import com.quest.etna.dto.ClassroomRequestDto;
import com.quest.etna.dto.ClassroomResponseDto;
import com.quest.etna.model.Classroom;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ClassroomMapper {

  @Mapping(target = "establishmentName", expression = "java(classroom.getEstablishment() != null ? classroom.getEstablishment().getName() : null)")
  @Mapping(target = "mainTeacherUsername", expression = "java(classroom.getMainTeacher() != null ? classroom.getMainTeacher().getUsername() : null)")
  @Mapping(target = "studentUsernames", expression = "java(mapStudentUsernames(classroom))")
  @Mapping(target = "courseNames", expression = "java(mapCourseNames(classroom))")
  ClassroomResponseDto toClassroomResponseDto(Classroom classroom);

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "students", ignore = true)
  @Mapping(target = "courses", ignore = true)
  @Mapping(target = "establishment", ignore = true)
  @Mapping(target = "mainTeacher", ignore = true)
  Classroom toClassroom(ClassroomRequestDto classroomRequestDto);

  default java.util.List<String> mapStudentUsernames(Classroom classroom) {
    if (classroom == null || classroom.getStudents() == null || classroom.getStudents().isEmpty()) {
      return new java.util.ArrayList<>();
    }
    return classroom.getStudents().stream()
        .filter(s -> s != null && s.getUsername() != null)
        .map(s -> s.getUsername())
        .collect(java.util.stream.Collectors.toList());
  }

  default java.util.List<String> mapCourseNames(Classroom classroom) {
    if (classroom == null || classroom.getCourses() == null || classroom.getCourses().isEmpty()) {
      return new java.util.ArrayList<>();
    }
    return classroom.getCourses().stream()
        .filter(c -> c != null && c.getCourseName() != null)
        .map(c -> c.getCourseName())
        .collect(java.util.stream.Collectors.toList());
  }
}
