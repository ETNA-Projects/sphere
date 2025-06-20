package com.quest.etna.repositories;

import com.quest.etna.model.Classroom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ClassroomRepository extends JpaRepository<Classroom, Integer> {

  @Query("SELECT DISTINCT c FROM Classroom c " +
      "LEFT JOIN FETCH c.students " +
      "LEFT JOIN FETCH c.courses " +
      "LEFT JOIN FETCH c.establishment " +
      "LEFT JOIN FETCH c.mainTeacher")
  List<Classroom> findAllWithRelations();

  @Query("SELECT DISTINCT c FROM Classroom c " +
      "LEFT JOIN FETCH c.students " +
      "LEFT JOIN FETCH c.courses " +
      "LEFT JOIN FETCH c.establishment " +
      "LEFT JOIN FETCH c.mainTeacher " +
      "WHERE c.id = :id")
  java.util.Optional<Classroom> findByIdWithRelations(@org.springframework.data.repository.query.Param("id") int id);

  List<Classroom> findByEstablishmentId(int establishmentId);

  List<Classroom> findByMainTeacherId(int mainTeacherId);

  List<Classroom> findByClassNameContainingIgnoreCase(String className);
}