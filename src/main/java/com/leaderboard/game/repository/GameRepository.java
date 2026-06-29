package com.leaderboard.game.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.leaderboard.game.entity.Game;
@Repository
public interface GameRepository extends JpaRepository<Game, Long> {
boolean existsByName(String name);
Optional<Game> findByName(String name);
}
