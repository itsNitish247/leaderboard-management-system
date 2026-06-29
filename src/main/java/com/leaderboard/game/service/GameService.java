package com.leaderboard.game.service;


import com.leaderboard.game.dto.RegisterGameRequest;
import com.leaderboard.game.dto.RegisterGameResponse;

public interface GameService {
RegisterGameResponse registerGame(RegisterGameRequest request);

}
