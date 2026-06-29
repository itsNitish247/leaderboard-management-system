package com.leaderboard.ranking.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.leaderboard.game.entity.Game;
import com.leaderboard.game.enums.GameMode;
import com.leaderboard.player.entity.Player;
import com.leaderboard.ranking.entity.LeaderboardEntry;

public interface LeaderboardRepository extends JpaRepository<LeaderboardEntry, Long>{
Optional<LeaderboardEntry> 
findByGameAndPlayerAndMode(Game game ,Player player , GameMode mode);

List<LeaderboardEntry> 
findByGameAndModeOrderByBestScoreDesc(Game game , GameMode mdoe);
}
