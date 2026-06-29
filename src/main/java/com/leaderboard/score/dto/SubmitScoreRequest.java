package com.leaderboard.score.dto;

import com.leaderboard.game.enums.GameMode;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SubmitScoreRequest {

    @Schema(example = "1")
    @NotNull
    private Long gameId;

    @Schema(example = "PLAYER_001")
    @NotBlank
    private String externalPlayerId;

    @Schema(example = "Nitish")
    @NotBlank
    private String playerName;

    @Schema(example = "SOLO")
    @NotNull
    private GameMode mode;

    @Schema(example = "9800")
    @NotNull
    @Min(0)
    private Long score;
}