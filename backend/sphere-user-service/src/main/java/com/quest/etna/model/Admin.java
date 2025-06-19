package com.quest.etna.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "admin")
public class Admin extends User {
  // Pas d'attributs supplémentaires pour l'instant
  // Ajoute ici des champs spécifiques à l'admin si besoin
}