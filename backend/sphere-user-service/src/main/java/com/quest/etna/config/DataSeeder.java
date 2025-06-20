package com.quest.etna.config;

import com.quest.etna.model.*;
import com.quest.etna.repositories.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.time.LocalDateTime;
import java.util.List;

@Configuration
public class DataSeeder {

  @Bean
  public CommandLineRunner seedDatabase(
      EstablishmentRepository establishmentRepo,
      ClassroomRepository classroomRepo,
      UserRepository userRepo,
      CourseRepository courseRepo,
      ChapterRepository chapterRepo,
      ContentRepository contentRepo,
      DocumentRepository documentRepo,
      ExerciseRepository exerciseRepo,
      AddressRepository addressRepo,
      EstablishmentUserRepository establishmentUserRepo,
      PasswordEncoder passwordEncoder) {
    return args -> {

      if (userRepo.findByUsername("teacher1").isPresent()) {
        System.out.println(">>> DATABASE ALREADY SEEDED - SKIPPING <<<");
        return;
      }

      System.out.println(">>> SEEDING DATABASE <<<");

      // --- Establishments ---
      Address etnaAddr = new Address();
      etnaAddr.setStreet("15 rue Fictif");
      etnaAddr.setPostalCode("75001");
      etnaAddr.setCity("Paris");
      etnaAddr.setCountry("France");

      Establishment etna = new Establishment();
      etna.setName("ETNA Paris");
      etna.setType(EstablishmentType.IUT);
      etna.setAddress(etnaAddr);
      establishmentRepo.save(etna);

      Address polytechAddr = new Address();
      polytechAddr.setStreet("10 avenue Imaginaire");
      polytechAddr.setPostalCode("69000");
      polytechAddr.setCity("Lyon");
      polytechAddr.setCountry("France");

      Establishment polytech = new Establishment();
      polytech.setName("Polytech Lyon");
      polytech.setType(EstablishmentType.LYCEE_GENERAL);
      polytech.setAddress(polytechAddr);
      establishmentRepo.save(polytech);

      // --- Classrooms ---
      Classroom classA = new Classroom();
      classA.setClassName("A1");
      classA.setClassLevel(ClassLevel.SIXIEME);
      classA.setEstablishment(etna);
      classroomRepo.save(classA);

      Classroom classB = new Classroom();
      classB.setClassName("B2");
      classB.setClassLevel(ClassLevel.PREMIERE);
      classB.setEstablishment(etna);
      classroomRepo.save(classB);

      Classroom classC = new Classroom();
      classC.setClassName("C3");
      classC.setClassLevel(ClassLevel.BTS1);
      classC.setEstablishment(polytech);
      classroomRepo.save(classC);

      // --- Teachers ---
      Teacher teacher1 = new Teacher();
      teacher1.setUsername("teacher1");
      teacher1.setPassword(passwordEncoder.encode("password1"));
      teacher1.setRole(UserRole.ROLE_TEACHER);
      teacher1.setEstablishment(etna);
      teacher1.setEmployeeNumber("EMP001");
      teacher1.setSpecialization("Java");
      teacher1.setHireDate(LocalDateTime.now().minusYears(3));
      teacher1.setCreationDate(LocalDateTime.now());
      userRepo.save(teacher1);

      Teacher teacher2 = new Teacher();
      teacher2.setUsername("teacher2");
      teacher2.setPassword(passwordEncoder.encode("password2"));
      teacher2.setRole(UserRole.ROLE_TEACHER);
      teacher2.setEstablishment(polytech);
      teacher2.setEmployeeNumber("EMP002");
      teacher2.setSpecialization("Web");
      teacher2.setHireDate(LocalDateTime.now().minusYears(2));
      teacher2.setCreationDate(LocalDateTime.now());
      userRepo.save(teacher2);

      // --- Students ---
      Student student1 = new Student();
      student1.setUsername("student1");
      student1.setPassword(passwordEncoder.encode("password3"));
      student1.setRole(UserRole.ROLE_STUDENT);
      student1.setEstablishment(etna);
      student1.setClassroom(classA);
      student1.setStudentNumber("STU001");
      student1.setBirthDate(java.time.LocalDate.of(2005, 5, 10));
      student1.setParentContact("parent1@email.com");
      student1.setCreationDate(LocalDateTime.now());
      userRepo.save(student1);

      Student student2 = new Student();
      student2.setUsername("student2");
      student2.setPassword(passwordEncoder.encode("password4"));
      student2.setRole(UserRole.ROLE_STUDENT);
      student2.setEstablishment(etna);
      student2.setClassroom(classB);
      student2.setStudentNumber("STU002");
      student2.setBirthDate(java.time.LocalDate.of(2006, 3, 15));
      student2.setParentContact("parent2@email.com");
      student2.setCreationDate(LocalDateTime.now());
      userRepo.save(student2);

      Student student3 = new Student();
      student3.setUsername("student3");
      student3.setPassword(passwordEncoder.encode("password5"));
      student3.setRole(UserRole.ROLE_STUDENT);
      student3.setEstablishment(polytech);
      student3.setClassroom(classC);
      student3.setStudentNumber("STU003");
      student3.setBirthDate(java.time.LocalDate.of(2004, 11, 20));
      student3.setParentContact("parent3@email.com");
      student3.setCreationDate(LocalDateTime.now());
      userRepo.save(student3);

      // Assign main teacher to classes
      classA.setMainTeacher(teacher1);
      classB.setMainTeacher(teacher1);
      classC.setMainTeacher(teacher2);
      classroomRepo.saveAll(List.of(classA, classB, classC));

      // --- Courses ---
      Course course1 = new Course();
      course1.setCourseName("Java Basics");
      course1.setClassroom(classA);
      course1.setTeacher(teacher1);
      courseRepo.save(course1);

      Course course2 = new Course();
      course2.setCourseName("Spring Boot");
      course2.setClassroom(classB);
      course2.setTeacher(teacher1);
      courseRepo.save(course2);

      Course course3 = new Course();
      course3.setCourseName("Web Development");
      course3.setClassroom(classC);
      course3.setTeacher(teacher2);
      courseRepo.save(course3);

      // --- Chapters ---
      Chapter chapter1 = new Chapter();
      chapter1.setChapterName("Introduction to Java");
      chapter1.setCourse(course1);
      chapterRepo.save(chapter1);

      Chapter chapter2 = new Chapter();
      chapter2.setChapterName("OOP Concepts");
      chapter2.setCourse(course1);
      chapterRepo.save(chapter2);

      Chapter chapter3 = new Chapter();
      chapter3.setChapterName("Getting Started with Spring Boot");
      chapter3.setCourse(course2);
      chapterRepo.save(chapter3);

      Chapter chapter4 = new Chapter();
      chapter4.setChapterName("REST APIs");
      chapter4.setCourse(course2);
      chapterRepo.save(chapter4);

      Chapter chapter5 = new Chapter();
      chapter5.setChapterName("HTML Basics");
      chapter5.setCourse(course3);
      chapterRepo.save(chapter5);

      Chapter chapter6 = new Chapter();
      chapter6.setChapterName("CSS & Styling");
      chapter6.setCourse(course3);
      chapterRepo.save(chapter6);

      // --- Documents ---
      Document doc1 = new Document();
      doc1.setTitle("Java Syntax Summary");
      doc1.setDescription("A summary of Java syntax for beginners");
      doc1.setCreator(teacher1);
      doc1.setChapter(chapter1);
      doc1.setFileName("java-syntax.pdf");
      doc1.setStorageUrl("https://example.com/java-syntax.pdf");
      documentRepo.save(doc1);

      Document doc2 = new Document();
      doc2.setTitle("Spring Boot Cheat Sheet");
      doc2.setDescription("Essential commands and annotations");
      doc2.setCreator(teacher1);
      doc2.setChapter(chapter3);
      doc2.setFileName("spring-boot-cheatsheet.pdf");
      doc2.setStorageUrl("https://example.com/spring-boot-cheatsheet.pdf");
      documentRepo.save(doc2);

      Document doc3 = new Document();
      doc3.setTitle("HTML Reference");
      doc3.setDescription("All HTML tags and attributes");
      doc3.setCreator(teacher2);
      doc3.setChapter(chapter5);
      doc3.setFileName("html-reference.pdf");
      doc3.setStorageUrl("https://example.com/html-reference.pdf");
      documentRepo.save(doc3);

      // --- Quiz, Resume, Exercise (Content IA) ---
      Quiz quiz1 = new Quiz();
      quiz1.setTitle("Java Basics Quiz");
      quiz1.setDescription("Test your Java basics");
      quiz1.setCreator(teacher1);
      quiz1.setChapter(chapter1);
      quiz1.setContentData("{\"questions\":[],\"metadata\":{}}");
      contentRepo.save(quiz1);

      Resume resume1 = new Resume();
      resume1.setTitle("Java OOP Resume");
      resume1.setDescription("Résumé sur la POO en Java");
      resume1.setCreator(teacher1);
      resume1.setChapter(chapter2);
      resume1.setContentData("{\"summary\":\"La programmation orientée objet...\"}");
      contentRepo.save(resume1);

      Exercise ex1 = new Exercise();
      ex1.setTitle("Hello World Exercise");
      ex1.setDescription("Write a Java program that prints Hello World.");
      ex1.setCreator(teacher1);
      ex1.setChapter(chapter1);
      ex1.setGeneralStatement("Please write, compile, and run a Java program that outputs 'Hello World'.");
      ex1.setContentData("{\"starterCode\":\"public class Main { public static void main(String[] args) { } }\"}");
      exerciseRepo.save(ex1);

      Exercise ex2 = new Exercise();
      ex2.setTitle("Create a REST Controller");
      ex2.setDescription("Implement a simple REST controller in Spring Boot.");
      ex2.setCreator(teacher1);
      ex2.setChapter(chapter3);
      ex2.setGeneralStatement("Create a REST controller with at least one GET endpoint.");
      ex2.setContentData("{\"starterCode\":\"@RestController public class MyController { }\"}");
      exerciseRepo.save(ex2);

      Exercise ex3 = new Exercise();
      ex3.setTitle("Build a Webpage");
      ex3.setDescription("Design a simple HTML page with a header and a paragraph.");
      ex3.setCreator(teacher2);
      ex3.setChapter(chapter5);
      ex3.setGeneralStatement("Provide HTML code for a webpage with a main header and a paragraph.");
      ex3.setContentData("{\"starterCode\":\"<html><body></body></html>\"}");
      exerciseRepo.save(ex3);

      // --- More students for diversity ---
      for (int i = 1; i <= 5; i++) {
        Student s = new Student();
        s.setUsername("studentA" + i);
        s.setPassword(passwordEncoder.encode("passwordA" + i));
        s.setRole(UserRole.ROLE_STUDENT);
        s.setEstablishment(etna);
        s.setClassroom(classA);
        s.setCreationDate(LocalDateTime.now());
        userRepo.save(s);

        Student s2 = new Student();
        s2.setUsername("studentC" + i);
        s2.setPassword(passwordEncoder.encode("passwordC" + i));
        s2.setRole(UserRole.ROLE_STUDENT);
        s2.setEstablishment(polytech);
        s2.setClassroom(classC);
        s2.setCreationDate(LocalDateTime.now());
        userRepo.save(s2);
      }

      // --- Establishment Managers ---
      EstablishmentUser manager1 = new EstablishmentUser();
      manager1.setUsername("manager1");
      manager1.setPassword(passwordEncoder.encode("managerpass1"));
      manager1.setRole(UserRole.ROLE_ESTABLISHMENT);
      manager1.setEstablishment(etna);
      manager1.setCreationDate(LocalDateTime.now());
      establishmentUserRepo.save(manager1);

      EstablishmentUser manager2 = new EstablishmentUser();
      manager2.setUsername("manager2");
      manager2.setPassword(passwordEncoder.encode("managerpass2"));
      manager2.setRole(UserRole.ROLE_ESTABLISHMENT);
      manager2.setEstablishment(polytech);
      manager2.setCreationDate(LocalDateTime.now());
      establishmentUserRepo.save(manager2);

      // --- Admin ---
      Admin admin = new Admin();
      admin.setUsername("admin");
      admin.setPassword(passwordEncoder.encode("adminpass"));
      admin.setRole(UserRole.ROLE_ADMIN);
      admin.setCreationDate(LocalDateTime.now());
      userRepo.save(admin);

      System.out.println(">>> DATABASE SEEDING COMPLETED <<<");
    };
  }
}