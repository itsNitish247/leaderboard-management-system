package com.leaderboard.game.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.leaderboard.game.dto.RegisterGameRequest;
import com.leaderboard.game.dto.RegisterGameResponse;
import com.leaderboard.game.service.GameService;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("api/v1/games")
public class GameController {
	
	private final GameService gameService;
	
	@PostMapping
	public ResponseEntity<RegisterGameResponse>registerGame(@RequestBody @Valid RegisterGameRequest request){
		return ResponseEntity.status(HttpStatus.CREATED)
				.body(gameService.registerGame(request));
	}

}
