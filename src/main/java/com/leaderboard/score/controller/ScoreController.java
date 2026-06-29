package com.leaderboard.score.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.leaderboard.score.dto.SubmitScoreRequest;
import com.leaderboard.score.service.ScoreService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/scores")
@RequiredArgsConstructor
@Tag(name = "Score API")
public class ScoreController {

    private final ScoreService scoreService;

    @PostMapping
    @Operation(summary = "Submit player score")
    public ResponseEntity<String> submitScore(
            @Valid @RequestBody SubmitScoreRequest request) {

        scoreService.submitScore(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body("Score submitted successfully");
    }
}