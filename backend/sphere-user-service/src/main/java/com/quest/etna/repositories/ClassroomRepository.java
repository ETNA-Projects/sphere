package com.quest.etna.repositories;

import com.quest.etna.model.Classroom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ClassroomRepository extends JpaRepository<Classroom, Integer> {

  List<Classroom> findByEstablishmentId(int establishmentId);

  List<Classroom> findByMainTeacherId(int mainTeacherId);

  List<Classroom> findByClassNameContainingIgnoreCase(String className);
}