package com.leaderboard.game.service;

import org.springframework.stereotype.Service;

import com.leaderboard.exception.GameAlreadyExistsException;
import com.leaderboard.game.dto.RegisterGameRequest;
import com.leaderboard.game.dto.RegisterGameResponse;
import com.leaderboard.game.entity.Game;
import com.leaderboard.game.mapper.GameMapper;
import com.leaderboard.game.repository.GameRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class GamerServiceimpl implements GameService {

	private final GameRepository gameRepository;

	private final GameMapper gameMapper;

	@Override
	public RegisterGameResponse registerGame(RegisterGameRequest request) {
		if (gameRepository.existsByName(request.getName())) {
//			throw new RuntimeException("Game already exists");
			throw new GameAlreadyExistsException("Game already exists");
		} 
		Game game = gameMapper.toEntity(request);
		Game saveGame = gameRepository.save(game);

		return gameMapper.toResponse(saveGame);
	}

}
