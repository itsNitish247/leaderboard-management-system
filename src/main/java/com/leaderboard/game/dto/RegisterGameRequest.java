package com.leaderboard.game.dto;

import java.util.List;

import com.leaderboard.game.enums.GameMode;
import com.leaderboard.game.enums.RankingStrategy;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class RegisterGameRequest {

	@Schema(description = "Unique game name", example = "BGMI", requiredMode = Schema.RequiredMode.REQUIRED)
	@NotBlank
	private String name;

	@Schema(description = "Short description about the game", 
			example = "Battle Royale Game")

	private String description;

	@Schema(description = "Developer or organizer name", example = "Krafton", requiredMode = Schema.RequiredMode.REQUIRED)
	@NotBlank
	private String developerName;

	@Schema(description = "Supported game modes", example = "[\"SOLO\",\"DUO\",\"SQUAD\"]")
	@NotEmpty
	private List<GameMode> supportedModes;
	
	@Schema(
		    description = "Maximum number of players to maintain in the leaderboard",
		    example = "500"
		)
		private Integer leaderboardLimit = 500;
	
	private RankingStrategy rankingStrategy;

}
