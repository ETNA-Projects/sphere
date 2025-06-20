package com.quest.etna.service;

import com.quest.etna.dto.ClassroomRequestDto;
import com.quest.etna.dto.ClassroomResponseDto;
import com.quest.etna.interfaces.IClassroomService;
import com.quest.etna.model.Classroom;
import com.quest.etna.model.User;
import com.quest.etna.model.Establishment;
import com.quest.etna.model.Course;
import com.quest.etna.repositories.EstablishmentRepository;
import com.quest.etna.repositories.UserRepository;
import com.quest.etna.repositories.CourseRepository;
import com.quest.etna.model.ClassLevel;

import com.quest.etna.repositories.ClassroomRepository;
import com.quest.etna.mapper.ClassroomMapper;
import com.quest.etna.exception.ResourceNotFoundException;
import com.quest.etna.exception.ConflictException;
import com.quest.etna.model.Teacher;
import com.quest.etna.model.Student;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.DataIntegrityViolationException;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class ClassroomService implements IClassroomService {

  @Autowired
  private ClassroomRepository classroomRepository;

  @Autowired
  private ClassroomMapper classroomMapper;

  @Autowired
  private EstablishmentRepository establishmentRepository;

  @Autowired
  private UserRepository userRepository;

  @Autowired
  private CourseRepository courseRepository;

  @Override
  public List<ClassroomResponseDto> getAll(User user) {
    return classroomRepository.findAllWithRelations().stream()
        .map(classroomMapper::toClassroomResponseDto)
        .collect(Collectors.toList());
  }

  @Override
  public ClassroomResponseDto getById(int id, User user) {
    Classroom classroom = classroomRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Classroom not found with id: " + id));

    // S'assurer que les relations sont initialisées
    if (classroom.getStudents() != null) {
      classroom.getStudents().size(); // Force lazy loading
    }
    if (classroom.getCourses() != null) {
      classroom.getCourses().size(); // Force lazy loading
    }

    return classroomMapper.toClassroomResponseDto(classroom);
  }

  @Override
  public List<ClassroomResponseDto> getMyClassrooms(User user) {
    return classroomRepository.findByMainTeacherId(user.getId()).stream()
        .map(classroomMapper::toClassroomResponseDto)
        .collect(Collectors.toList());
  }

  @Override
  public ClassroomResponseDto create(ClassroomRequestDto dto, User user) {
    Classroom classroom = new Classroom();

    // Validation et assignation des propriétés de base
    if (dto.getClassName() == null || dto.getClassName().trim().isEmpty()) {
      throw new IllegalArgumentException("Le nom de la classe est obligatoire");
    }
    classroom.setClassName(dto.getClassName());

    if (dto.getClassLevel() == null || dto.getClassLevel().trim().isEmpty()) {
      throw new IllegalArgumentException("Le niveau de classe est obligatoire");
    }
    try {
      classroom.setClassLevel(ClassLevel.valueOf(dto.getClassLevel()));
    } catch (IllegalArgumentException e) {
      throw new IllegalArgumentException("Niveau de classe invalide: " + dto.getClassLevel());
    }

    // Établissement
    if (dto.getEstablishmentId() == null || dto.getEstablishmentId() == 0) {
      throw new IllegalArgumentException("L'établissement est obligatoire");
    }
    Establishment est = establishmentRepository.findById(dto.getEstablishmentId())
        .orElseThrow(
            () -> new IllegalArgumentException("Établissement introuvable avec l'ID: " + dto.getEstablishmentId()));
    classroom.setEstablishment(est);

    // Prof principal
    if (dto.getMainTeacherId() != null && dto.getMainTeacherId() != 0) {
      User teacherUser = userRepository.findById(dto.getMainTeacherId())
          .orElseThrow(
              () -> new IllegalArgumentException("Prof principal introuvable avec l'ID: " + dto.getMainTeacherId()));
      if (!(teacherUser instanceof Teacher)) {
        throw new IllegalArgumentException(
            "L'utilisateur avec l'ID " + dto.getMainTeacherId() + " n'est pas un enseignant");
      }
      classroom.setMainTeacher((Teacher) teacherUser);
    }

    // Sauvegarder d'abord la classe sans les relations complexes
    Classroom saved = classroomRepository.save(classroom);

    // Puis gérer les étudiants (mise à jour de leur classroom_id)
    if (dto.getStudentIds() != null && !dto.getStudentIds().isEmpty()) {
      List<User> users = userRepository.findAllById(dto.getStudentIds());
      for (User user1 : users) {
        if (user1 instanceof Student) {
          Student student = (Student) user1;
          student.setClassroom(saved);
          userRepository.save(student);
        }
      }
    }

    // Gérer les cours
    if (dto.getCourseIds() != null && !dto.getCourseIds().isEmpty()) {
      List<Course> courses = courseRepository.findAllById(dto.getCourseIds());
      for (Course course : courses) {
        course.setClassroom(saved);
        courseRepository.save(course);
      }
    }

    // Retourner la classe mise à jour avec toutes les relations
    Classroom refreshed = classroomRepository.findById(saved.getId())
        .orElseThrow(() -> new ResourceNotFoundException("Classroom not found after creation"));
    return classroomMapper.toClassroomResponseDto(refreshed);
  }

  @Override
  public ClassroomResponseDto update(int id, ClassroomRequestDto classroomDto, User user) {
    Classroom existingClassroom = classroomRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Classroom not found with id: " + id));

    // Mettre à jour les propriétés de base
    if (classroomDto.getClassName() != null && !classroomDto.getClassName().trim().isEmpty()) {
      existingClassroom.setClassName(classroomDto.getClassName());
    }

    if (classroomDto.getClassLevel() != null && !classroomDto.getClassLevel().trim().isEmpty()) {
      try {
        existingClassroom.setClassLevel(ClassLevel.valueOf(classroomDto.getClassLevel()));
      } catch (IllegalArgumentException e) {
        throw new IllegalArgumentException("Niveau de classe invalide: " + classroomDto.getClassLevel());
      }
    }

    // Mettre à jour l'établissement
    if (classroomDto.getEstablishmentId() != null && classroomDto.getEstablishmentId() != 0) {
      Establishment establishment = establishmentRepository.findById(classroomDto.getEstablishmentId())
          .orElseThrow(() -> new IllegalArgumentException(
              "Établissement introuvable avec l'ID: " + classroomDto.getEstablishmentId()));
      existingClassroom.setEstablishment(establishment);
    }

    // Mettre à jour le professeur principal
    if (classroomDto.getMainTeacherId() != null && classroomDto.getMainTeacherId() != 0) {
      User teacherUser = userRepository.findById(classroomDto.getMainTeacherId())
          .orElseThrow(() -> new IllegalArgumentException(
              "Prof principal introuvable avec l'ID: " + classroomDto.getMainTeacherId()));
      if (!(teacherUser instanceof Teacher)) {
        throw new IllegalArgumentException(
            "L'utilisateur avec l'ID " + classroomDto.getMainTeacherId() + " n'est pas un enseignant");
      }
      existingClassroom.setMainTeacher((Teacher) teacherUser);
    } else if (classroomDto.getMainTeacherId() != null && classroomDto.getMainTeacherId() == 0) {
      // Si mainTeacherId est explicitement défini à 0, retirer le professeur
      // principal
      existingClassroom.setMainTeacher(null);
    }

    // Sauvegarder les modifications de base
    Classroom updatedClassroom = classroomRepository.save(existingClassroom);

    // Gérer les étudiants - d'abord retirer tous les étudiants actuels
    if (existingClassroom.getStudents() != null) {
      for (Student student : existingClassroom.getStudents()) {
        student.setClassroom(null);
        userRepository.save(student);
      }
    }

    // Puis assigner les nouveaux étudiants
    if (classroomDto.getStudentIds() != null && !classroomDto.getStudentIds().isEmpty()) {
      List<User> users = userRepository.findAllById(classroomDto.getStudentIds());
      for (User user1 : users) {
        if (user1 instanceof Student) {
          Student student = (Student) user1;
          student.setClassroom(updatedClassroom);
          userRepository.save(student);
        }
      }
    }

    // Gérer les cours - d'abord retirer la classe de tous les cours actuels
    if (existingClassroom.getCourses() != null) {
      for (Course course : existingClassroom.getCourses()) {
        course.setClassroom(null);
        courseRepository.save(course);
      }
    }

    // Puis assigner les nouveaux cours
    if (classroomDto.getCourseIds() != null && !classroomDto.getCourseIds().isEmpty()) {
      List<Course> courses = courseRepository.findAllById(classroomDto.getCourseIds());
      for (Course course : courses) {
        course.setClassroom(updatedClassroom);
        courseRepository.save(course);
      }
    }

    // Retourner la classe mise à jour avec toutes les relations
    Classroom refreshed = classroomRepository.findById(updatedClassroom.getId())
        .orElseThrow(() -> new ResourceNotFoundException("Classroom not found after update"));
    return classroomMapper.toClassroomResponseDto(refreshed);
  }

  @Override
  public void delete(int id, User user) {
    Classroom classroom = classroomRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Classroom not found with id: " + id));

    try {
      // D'abord, retirer tous les étudiants de cette classe
      if (classroom.getStudents() != null && !classroom.getStudents().isEmpty()) {
        for (Student student : classroom.getStudents()) {
          student.setClassroom(null);
          userRepository.save(student);
        }
      }

      // Ensuite, retirer la classe de tous les cours
      if (classroom.getCourses() != null && !classroom.getCourses().isEmpty()) {
        for (Course course : classroom.getCourses()) {
          course.setClassroom(null);
          courseRepository.save(course);
        }
      }

      // Maintenant on peut supprimer la classe en toute sécurité
      classroomRepository.deleteById(id);

    } catch (DataIntegrityViolationException e) {
      throw new ConflictException(
          "Impossible de supprimer cette classe car elle est encore référencée par d'autres entités. " +
              "Veuillez d'abord retirer tous les étudiants et cours associés.");
    } catch (Exception e) {
      throw new RuntimeException("Erreur lors de la suppression de la classe : " + e.getMessage(), e);
    }
  }

  @Override
  public List<ClassroomResponseDto> getByEstablishment(int establishmentId, User user) {
    return classroomRepository.findByEstablishmentId(establishmentId).stream()
        .map(classroomMapper::toClassroomResponseDto)
        .collect(Collectors.toList());
  }

  @Override
  public List<ClassroomResponseDto> getByMainTeacher(int teacherId, User user) {
    return classroomRepository.findByMainTeacherId(teacherId).stream()
        .map(classroomMapper::toClassroomResponseDto)
        .collect(Collectors.toList());
  }

  @Override
  public List<ClassroomResponseDto> searchByName(String name, User user) {
    return classroomRepository.findByClassNameContainingIgnoreCase(name).stream()
        .map(classroomMapper::toClassroomResponseDto)
        .collect(Collectors.toList());
  }
}