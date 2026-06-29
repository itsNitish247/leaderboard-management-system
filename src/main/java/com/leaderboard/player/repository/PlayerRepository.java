package com.leaderboard.player.repository;


import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.leaderboard.game.entity.Game;
import com.leaderboard.player.entity.Player;

@Repository
public interface PlayerRepository extends JpaRepository<Player,Long>{
	Optional<Player> findByGameAndExternalPlayerId(Game game ,String externalPlayerId);

}
