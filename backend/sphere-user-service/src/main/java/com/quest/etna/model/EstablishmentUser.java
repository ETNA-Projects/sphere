package com.quest.etna.model;

import jakarta.persistence.*;

@Entity
@Table(name = "establishment_user")
public class EstablishmentUser extends User {
  @ManyToOne
  @JoinColumn(name = "establishment_id")
  private Establishment establishment;

  public Establishment getEstablishment() {
    return establishment;
  }

  public void setEstablishment(Establishment establishment) {
    this.establishment = establishment;
  }
}