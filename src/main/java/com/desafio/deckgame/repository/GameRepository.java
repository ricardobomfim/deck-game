package com.desafio.deckgame.repository;

import com.desafio.deckgame.domain.model.Game;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface GameRepository extends JpaRepository<Game, Long> {

    @EntityGraph(attributePaths = "hands")
    Optional<Game> findWithHandsById(Long id);
}
