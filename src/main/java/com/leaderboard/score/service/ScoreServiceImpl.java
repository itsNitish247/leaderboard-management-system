package com.leaderboard.score.service;

import org.springframework.stereotype.Service;

import com.leaderboard.game.entity.Game;
import com.leaderboard.game.repository.GameRepository;
import com.leaderboard.player.entity.Player;
import com.leaderboard.player.repository.PlayerRepository;
import com.leaderboard.ranking.service.RankingService;
import com.leaderboard.score.dto.SubmitScoreRequest;
import com.leaderboard.score.entity.Score;
import com.leaderboard.score.repository.ScoreRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ScoreServiceImpl implements ScoreService {

	private final GameRepository gameRepository;
	private final PlayerRepository playerRepository;
	private final ScoreRepository scoreRepository;
	private final RankingService rankingService;

	@Override
	public void submitScore(SubmitScoreRequest request) {
		Game game = validateGame(request.getGameId());
		Player player = getOrCreatePlayer(game, request);
		saveScore(game, player, request);
		rankingService.updateRanking(game, player, request.getMode(), request.getScore());

	}

//	helper methods
	public Game validateGame(Long gameId) {
		return gameRepository.findById(gameId).orElseThrow(() -> new RuntimeException("Game not found"));
	}

//	private Player getOrCreatePlayer(Game game, SubmitScoreRequest request) {
//
//		return playerRepository.findByGameAndExternalPlayerId(game, request.getPlayerId())
//				.orElseGet(() -> createPlayer(game, request));
//
//	}
	private Player getOrCreatePlayer(Game game, SubmitScoreRequest request) {

		return playerRepository.findByGameAndExternalPlayerId(game, request.getExternalPlayerId()).map(player -> {

            // Update display name if it changed
			player.setPlayerName(request.getPlayerName());

			return playerRepository.save(player);

		}).orElseGet(() -> createPlayer(game, request));
	}

	private Player createPlayer(Game game, SubmitScoreRequest request) {

		Player player = Player.builder().game(game).externalPlayerId(request.getExternalPlayerId())
				.playerName(request.getPlayerName()).build();

		return playerRepository.save(player);

	}

	private void saveScore(Game game, Player player, SubmitScoreRequest request) {

		Score score = Score.builder().game(game).player(player).mode(request.getMode()).score(request.getScore())
				.build();

		scoreRepository.save(score);

	}
}
