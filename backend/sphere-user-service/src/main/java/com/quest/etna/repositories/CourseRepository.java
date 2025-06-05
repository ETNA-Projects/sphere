package com.quest.etna.repositories;

import com.quest.etna.model.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CourseRepository extends JpaRepository<Course, Integer> {

  List<Course> findByClassroomId(int classroomId);

  List<Course> findByCreatorId(int creatorId);

  List<Course> findByCourseNameContainingIgnoreCase(String courseName);
}