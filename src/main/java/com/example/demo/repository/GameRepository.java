package com.example.demo.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.model.Game;

public interface GameRepository extends JpaRepository<Game, Long> {

    Optional<Game> findByGameCode(String gameCode);
}
