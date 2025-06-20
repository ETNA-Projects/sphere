package com.quest.etna.model;

public enum ClassLevel {
  // Collège
  SIXIEME("6e"),
  CINQUIEME("5e"),
  QUATRIEME("4e"),
  TROISIEME("3e"),

  // Lycée général/technologique
  SECONDE("2nde"),
  PREMIERE("1re"),
  TERMINALE("Terminale"),

  // Lycée professionnel
  CAP1("CAP 1ère année"),
  CAP2("CAP 2e année"),
  BAC_PRO1("Bac Pro 1ère année"),
  BAC_PRO2("Bac Pro 2e année"),
  BAC_PRO3("Bac Pro Terminale"),

  // BTS / IUT
  BTS1("BTS 1ère année"),
  BTS2("BTS 2e année"),
  BUT1("BUT 1ère année"),
  BUT2("BUT 2e année"),
  BUT3("BUT 3e année"),

  // Autre
  AUTRE("Autre");

  private final String label;

  ClassLevel(String label) {
    this.label = label;
  }

  public String getLabel() {
    return label;
  }
}
