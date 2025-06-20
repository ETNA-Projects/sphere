package com.quest.etna.repositories;

import com.quest.etna.model.User;
import com.quest.etna.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Integer> {
    Optional<User> findByUsername(String username);

    @Query("""
                SELECT s
                FROM Student s
                WHERE s.establishment.id = :establishmentId
            """)
    List<Student> findStudentsByEstablishmentId(@Param("establishmentId") Integer establishmentId);

    @Query("""
                SELECT DISTINCT u
                FROM User u
                WHERE u.id IN (
                    SELECT s.id FROM Student s WHERE s.classroom.id = :classroomId
                    UNION
                    SELECT c.mainTeacher.id FROM Classroom c WHERE c.id = :classroomId AND c.mainTeacher IS NOT NULL
                    UNION
                    SELECT course.teacher.id FROM Course course WHERE course.classroom.id = :classroomId AND course.teacher IS NOT NULL
                )
            """)
    List<User> findUsersByClassroomId(@Param("classroomId") Integer classroomId);

}
