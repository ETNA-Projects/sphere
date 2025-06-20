package com.quest.etna.repositories;

import com.quest.etna.model.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CourseRepository extends JpaRepository<Course, Integer> {

  @Query("SELECT c FROM Course c LEFT JOIN FETCH c.classroom LEFT JOIN FETCH c.teacher")
  List<Course> findAllWithRelations();

  @Query("SELECT c FROM Course c LEFT JOIN FETCH c.classroom LEFT JOIN FETCH c.teacher WHERE c.id = :id")
  Optional<Course> findByIdWithRelations(int id);

  List<Course> findByClassroomId(int classroomId);

  List<Course> findByTeacherId(int teacherId);

  List<Course> findByCourseNameContainingIgnoreCase(String courseName);
}