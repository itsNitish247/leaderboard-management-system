package com.leaderboard.score.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.leaderboard.score.entity.Score;

public interface ScoreRepository extends JpaRepository<Score, Long>{

}
