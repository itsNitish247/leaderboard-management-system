package com.leaderboard.game.dto;

import java.util.List;

import com.leaderboard.game.enums.GameMode;
import com.leaderboard.game.enums.RankingStrategy;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RegisterGameResponse {

    @Schema(description = "Generated Game ID", example = "1")
    private Long gameId;

    @Schema(description = "Game Name", example = "BGMI")
    private String name;

    @Schema(description = "Developer Name", example = "Krafton")
    private String developerName;

    @Schema(description = "Game Description", example = "Battle Royale Game")
    private String description;

    @Schema(description = "Supported Modes")
    private List<GameMode> supportedModes;
    
    private Integer leaderboardLimit;
    
    private RankingStrategy rankingStrategy;
}
