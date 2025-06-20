package com.quest.etna.utils;

import com.quest.etna.model.User;
import com.quest.etna.model.UserRole;

public class RolesUtils {

  public static boolean isTeacher(User user) {
    return user.getRole() == UserRole.ROLE_TEACHER;
  }

  public static boolean isStudent(User user) {
    return user.getRole() == UserRole.ROLE_STUDENT;
  }

  public static boolean isEstablishment(User user) {
    return user.getRole() == UserRole.ROLE_ESTABLISHMENT;
  }

  public static boolean isAdmin(User user) {
    return user.getRole() == UserRole.ROLE_ADMIN;
  }

  public static boolean isTeacherOrAdmin(User user) {
    return isTeacher(user) || isAdmin(user);
  }

  public static boolean isStudentOrAdmin(User user) {
    return isStudent(user) || isAdmin(user);
  }

  public static boolean isEstablishmentOrAdmin(User user) {
    return isEstablishment(user) || isAdmin(user);
  }
}
