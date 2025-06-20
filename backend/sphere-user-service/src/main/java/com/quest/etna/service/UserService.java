package com.quest.etna.service;

import com.quest.etna.dto.UserFullDto;
import com.quest.etna.dto.UserRegisterDto;
import com.quest.etna.dto.CreateUserDto;
import com.quest.etna.interfaces.IUserService;
import com.quest.etna.model.User;
import com.quest.etna.model.UserRole;
import com.quest.etna.model.Address;
import com.quest.etna.model.Student;
import com.quest.etna.model.Teacher;
import com.quest.etna.model.Admin;
import com.quest.etna.model.EstablishmentUser;
import com.quest.etna.model.Establishment;
import com.quest.etna.repositories.AddressRepository;
import com.quest.etna.repositories.UserRepository;
import com.quest.etna.repositories.EstablishmentRepository;
import com.quest.etna.repositories.ClassroomRepository;
import com.quest.etna.exception.ResourceNotFoundException;
import com.quest.etna.exception.ForbiddenException;
import com.quest.etna.exception.ConflictException;
import com.quest.etna.utils.RolesUtils;
import com.quest.etna.model.Classroom;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.stream.Collectors;

@Service
public class UserService implements IUserService {

  @Autowired
  private UserRepository userRepository;

  @Autowired
  private AddressRepository addressRepository;

  @Autowired
  private EstablishmentRepository establishmentRepository;

  @Autowired
  private ClassroomRepository classroomRepository;

  @Autowired
  private PasswordEncoder passwordEncoder;

  @Override
  public List<UserRegisterDto> getAllUsers(User currentUser) {
    List<UserRegisterDto> users = new ArrayList<>();
    userRepository.findAll().forEach(user -> users.add(new UserRegisterDto(user)));
    return users;
  }

  @Override
  public UserRegisterDto getUserById(int id) {
    User user = userRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    return new UserRegisterDto(user);
  }

  @Override
  public UserFullDto getUserFullById(int id) {
    User user = userRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    return new UserFullDto(user);
  }

  @Override
  public List<UserFullDto> getStudentsByEstablishment(int establishmentId, User currentUser) {
    // Vérifier les permissions : seuls les admins et les teachers peuvent voir les
    // étudiants d'un établissement
    if (!RolesUtils.isTeacherOrAdmin(currentUser)) {
      throw new ForbiddenException("Vous n'avez pas les permissions pour voir les étudiants de cet établissement.");
    }

    // Si c'est un teacher, vérifier qu'il appartient à cet établissement
    if (RolesUtils.isTeacher(currentUser)) {
      Teacher teacher = (Teacher) currentUser;
      // Vérifier que l'enseignant a un établissement assigné
      if (teacher.getEstablishment() == null) {
        throw new ForbiddenException("Vous n'êtes assigné à aucun établissement.");
      }
      if (teacher.getEstablishment().getId() != establishmentId) {
        throw new ForbiddenException("Vous n'avez pas les permissions pour voir les étudiants de cet établissement.");
      }
    }

    List<Student> students = userRepository.findStudentsByEstablishmentId(establishmentId);
    return students.stream()
        .map(UserFullDto::new)
        .collect(Collectors.toList());
  }

  @Override
  public List<UserFullDto> getUsersByClassroom(int classroomId, User currentUser) {
    // Vérifier que la classe existe
    Classroom classroom = classroomRepository.findById(classroomId)
        .orElseThrow(() -> new ResourceNotFoundException("Classe introuvable avec l'ID: " + classroomId));

    // Vérifier les permissions : seuls les admins et les teachers peuvent voir les
    // utilisateurs d'une classe
    if (!RolesUtils.isTeacherOrAdmin(currentUser)) {
      throw new ForbiddenException("Vous n'avez pas les permissions pour voir les utilisateurs de cette classe.");
    }

    // Si c'est un teacher, vérifier qu'il a accès à cette classe
    if (RolesUtils.isTeacher(currentUser)) {
      Teacher teacher = (Teacher) currentUser;

      // Vérifier que l'enseignant a un établissement assigné
      if (teacher.getEstablishment() == null) {
        throw new ForbiddenException("Vous n'êtes assigné à aucun établissement.");
      }

      // Vérifier que la classe appartient au même établissement que l'enseignant
      if (classroom.getEstablishment() == null ||
          !classroom.getEstablishment().getId().equals(teacher.getEstablishment().getId())) {
        throw new ForbiddenException("Vous n'avez pas les permissions pour voir les utilisateurs de cette classe.");
      }
    }

    // Récupérer tous les utilisateurs de la classe
    List<User> users = userRepository.findUsersByClassroomId(classroomId);
    return users.stream()
        .map(UserFullDto::new)
        .collect(Collectors.toList());
  }

  @Override
  public UserRegisterDto updateUser(int id, Map<String, Object> updates, User currentUser) {
    User targetUser = userRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("User not found"));

    if (!currentUser.getRole().equals(UserRole.ROLE_ADMIN) && currentUser.getId() != targetUser.getId()) {
      throw new ForbiddenException("Access denied");
    }

    if (updates.containsKey("username")) {
      String newUsername = ((String) updates.get("username")).toLowerCase();

      if (!newUsername.equals(targetUser.getUsername())) {
        boolean usernameTaken = userRepository.findByUsername(newUsername).isPresent();
        if (usernameTaken) {
          throw new ConflictException("Ce nom d'utilisateur est déjà utilisé");
        }
        targetUser.setUsername(newUsername);
      }
    }

    if (updates.containsKey("role") && currentUser.getRole().equals(UserRole.ROLE_ADMIN)) {
      try {
        targetUser.setRole(UserRole.valueOf((String) updates.get("role")));
      } catch (IllegalArgumentException e) {
        throw new IllegalArgumentException("Invalid role");
      }
    }

    userRepository.save(targetUser);
    return new UserRegisterDto(targetUser);
  }

  @Override
  public UserFullDto updateUserFull(int id, UserFullDto updatedData, User currentUser) {
    User user = userRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("User not found"));

    if (!currentUser.getRole().equals(UserRole.ROLE_ADMIN) && currentUser.getId() != user.getId()) {
      throw new ForbiddenException("Access denied");
    }

    String newUsername = updatedData.getUsername().toLowerCase();
    if (!newUsername.equals(user.getUsername())) {
      boolean usernameTaken = userRepository.findByUsername(newUsername).isPresent();
      if (usernameTaken) {
        throw new ConflictException("Ce nom d'utilisateur est déjà utilisé");
      }
      user.setUsername(newUsername);
    }

    if (currentUser.getRole().equals(UserRole.ROLE_ADMIN)) {
      try {
        user.setRole(UserRole.valueOf(updatedData.getRole()));
      } catch (IllegalArgumentException e) {
        throw new IllegalArgumentException("Invalid role");
      }
    }

    // Mise à jour des adresses
    if (updatedData.getAddresses() != null) {
      user.getAddresses().clear();
      updatedData.getAddresses().forEach(addressDto -> {
        Address address = addressRepository.findById(Long.valueOf(addressDto.getId()))
            .orElseThrow(() -> new ResourceNotFoundException("Address not found"));

        if (address.getUser().getId() != user.getId() &&
            !currentUser.getRole().equals(UserRole.ROLE_ADMIN)) {
          throw new ForbiddenException("Access denied to one of the addresses");
        }

        address.setStreet(addressDto.getStreet());
        address.setCity(addressDto.getCity());
        address.setPostalCode(addressDto.getPostalCode());
        address.setCountry(addressDto.getCountry());
      });
    }

    userRepository.save(user);
    return new UserFullDto(user);
  }

  @Override
  public void deleteUser(int id, User currentUser) {
    User targetUser = userRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("User not found"));

    if (!currentUser.getRole().equals(UserRole.ROLE_ADMIN) && currentUser.getId() != targetUser.getId()) {
      throw new ForbiddenException("Access denied");
    }

    userRepository.delete(targetUser);
  }

  @Override
  public UserRegisterDto createUser(CreateUserDto createUserDto, User currentUser) {
    // Vérifier les permissions : seuls les admins peuvent créer des utilisateurs
    if (!RolesUtils.isAdmin(currentUser)) {
      throw new ForbiddenException("Vous n'avez pas les permissions pour créer des utilisateurs.");
    }

    // Vérifier que le nom d'utilisateur n'est pas déjà pris
    String username = createUserDto.getUsername().toLowerCase();
    boolean usernameTaken = userRepository.findByUsername(username).isPresent();
    if (usernameTaken) {
      throw new ConflictException("Ce nom d'utilisateur est déjà utilisé");
    }

    // Vérifier que l'établissement existe
    Establishment establishment = establishmentRepository.findById(createUserDto.getEstablishmentId())
        .orElseThrow(() -> new ResourceNotFoundException(
            "Établissement introuvable avec l'ID: " + createUserDto.getEstablishmentId()));

    // Créer l'utilisateur selon son rôle
    User newUser;
    switch (createUserDto.getRole()) {
      case ROLE_STUDENT:
        newUser = new Student();
        break;
      case ROLE_TEACHER:
        newUser = new Teacher();
        break;
      case ROLE_ADMIN:
        newUser = new Admin();
        break;
      case ROLE_ESTABLISHMENT:
        newUser = new EstablishmentUser();
        break;
      default:
        throw new IllegalArgumentException("Rôle invalide: " + createUserDto.getRole());
    }

    // Configurer les propriétés de base
    newUser.setUsername(username);
    newUser.setPassword(passwordEncoder.encode(createUserDto.getPassword()));
    newUser.setRole(createUserDto.getRole());
    newUser.setEstablishment(establishment);

    // Sauvegarder l'utilisateur
    User savedUser = userRepository.save(newUser);

    return new UserRegisterDto(savedUser);
  }

  @Override
  public UserRegisterDto assignUserToEstablishment(int userId, int establishmentId, User currentUser) {
    // Vérifier les permissions : seuls les admins peuvent assigner des utilisateurs
    // à des établissements
    if (!RolesUtils.isAdmin(currentUser)) {
      throw new ForbiddenException(
          "Vous n'avez pas les permissions pour assigner des utilisateurs à des établissements.");
    }

    // Vérifier que l'utilisateur existe
    User targetUser = userRepository.findById(userId)
        .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable avec l'ID: " + userId));

    // Vérifier que l'établissement existe
    Establishment establishment = establishmentRepository.findById(establishmentId)
        .orElseThrow(() -> new ResourceNotFoundException("Établissement introuvable avec l'ID: " + establishmentId));

    // Assigner l'utilisateur à l'établissement
    targetUser.setEstablishment(establishment);

    // Sauvegarder les modifications
    User updatedUser = userRepository.save(targetUser);

    return new UserRegisterDto(updatedUser);
  }
}
