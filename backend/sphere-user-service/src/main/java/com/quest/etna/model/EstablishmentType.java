package com.quest.etna.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum EstablishmentType {
  COLLEGE,
  LYCEE_GENERAL,
  LYCEE_TECHNOLOGIQUE,
  LYCEE_PROFESSIONNEL,
  BTS,
  IUT,
  CFA,
  AUTRE;

  @JsonCreator
  public static EstablishmentType from(String value) {
    return EstablishmentType.valueOf(value.toUpperCase());
  }

  @JsonValue
  public String toValue() {
    return this.name();
  }
}
