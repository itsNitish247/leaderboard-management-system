package com.leaderboard.ranking.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.leaderboard.game.entity.Game;
import com.leaderboard.game.enums.GameMode;
import com.leaderboard.player.entity.Player;
import com.leaderboard.ranking.entity.LeaderboardEntry;
import com.leaderboard.ranking.repository.LeaderboardRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class RankingServiceImpl implements RankingService {

//    private static final int LEADERBOARD_LIMIT = 500;

    private final LeaderboardRepository leaderboardRepository;
  

    @Override
    public void updateRanking(Game game,
                              Player player,
                              GameMode mode,
                              Long score) {

        LeaderboardEntry entry = leaderboardRepository
                .findByGameAndPlayerAndMode(game, player, mode)
                .orElse(null);

        if (entry == null) {

            entry = LeaderboardEntry.builder()
                    .game(game)
                    .player(player)
                    .mode(mode)
                    .bestScore(score)
                    .build();

            leaderboardRepository.save(entry);

        } else {

            switch (game.getRankingStrategy()) {

                case BEST_SCORE:

                    if (score > entry.getBestScore()) {
                        entry.setBestScore(score);
                        leaderboardRepository.save(entry);
                    } else {
                        return;
                    }
                    break;

                case CURRENT_SCORE:

                    entry.setBestScore(score);
                    leaderboardRepository.save(entry);
                    break;
            }
        }

        recalculateRanking(game, mode);
    }
    private void recalculateRanking(Game game,
                                    GameMode mode) {
    	
    	 int leaderboardLimit = game.getLeaderboardLimit();
    

        List<LeaderboardEntry> leaderboard =
                leaderboardRepository
                        .findByGameAndModeOrderByBestScoreDesc(game, mode);

        int rank = 1;

        for (LeaderboardEntry entry : leaderboard) {

            entry.setRank(rank++);

        }

        if (leaderboard.size() > leaderboardLimit) {

            List<LeaderboardEntry> removeEntries =
                    leaderboard.subList(leaderboardLimit, leaderboard.size());

            leaderboardRepository.deleteAll(removeEntries);

            leaderboard =
                    leaderboard.subList(0, leaderboardLimit);
        }

        leaderboardRepository.saveAll(leaderboard);
    }
}