package com.leaderboard.ranking.entity;

import com.leaderboard.common.BaseEntity;
import com.leaderboard.game.entity.Game;
import com.leaderboard.game.enums.GameMode;
import com.leaderboard.player.entity.Player;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "leaderboard",
       uniqueConstraints = {
           @UniqueConstraint(columnNames = {"game_id","player_id","mode"})
       })
public class LeaderboardEntry extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "game_id", nullable = false)
    private Game game;

    @ManyToOne
    @JoinColumn(name = "player_id", nullable = false)
    private Player player;

    @Enumerated(EnumType.STRING)
    private GameMode mode;

    private Long bestScore;

    private Integer rank;
}