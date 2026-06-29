package com.leaderboard.game.mapper;

import org.springframework.stereotype.Component;

import com.leaderboard.game.dto.RegisterGameRequest;
import com.leaderboard.game.dto.RegisterGameResponse;
import com.leaderboard.game.entity.Game;

@Component
public class GameMapper {
public Game toEntity(RegisterGameRequest request) {
	return Game.builder()
			.name(request.getName())
			.description(request.getDescription())
			.developerName(request.getDeveloperName())
			.supportedModes(request.getSupportedModes())
			 .leaderboardLimit(
		                request.getLeaderboardLimit() != null
		                    ? request.getLeaderboardLimit()
		                    : 500
		                    )
			 .rankingStrategy(request.getRankingStrategy())
			.build();
}

public RegisterGameResponse toResponse(Game game) {

    return RegisterGameResponse.builder()
    		.gameId(game.getId())
            .name(game.getName())
            .developerName(game.getDeveloperName())
            .description(game.getDescription())
            .supportedModes(game.getSupportedModes())
            .leaderboardLimit(game.getLeaderboardLimit())
            .rankingStrategy(game.getRankingStrategy())
            .build();
}
}
