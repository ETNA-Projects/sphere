package com.quest.etna.repositories;

import com.quest.etna.model.Establishment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EstablishmentRepository extends JpaRepository<Establishment, Integer> {

  Optional<Establishment> findByName(String name);

  List<Establishment> findByNameContainingIgnoreCase(String name);
}