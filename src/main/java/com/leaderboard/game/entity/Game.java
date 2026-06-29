package com.leaderboard.game.entity;

import java.util.List;

import com.leaderboard.common.BaseEntity;
import com.leaderboard.game.enums.GameMode;
import com.leaderboard.game.enums.RankingStrategy;

import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
public class Game extends BaseEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private String name;
	private String developerName;
	private String description;
	@ElementCollection
	@Enumerated(EnumType.STRING)
	private List<GameMode> supportedModes;
	@Enumerated(EnumType.STRING)
	private RankingStrategy rankingStrategy;
	@Builder.Default
	private Integer leaderboardLimit = 500;

}
