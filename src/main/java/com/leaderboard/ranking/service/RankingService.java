package com.leaderboard.ranking.service;

import com.leaderboard.game.entity.Game;
import com.leaderboard.game.enums.GameMode;
import com.leaderboard.player.entity.Player;

public interface RankingService {
	
	void updateRanking(Game game , Player player , GameMode mode , Long score);

}
