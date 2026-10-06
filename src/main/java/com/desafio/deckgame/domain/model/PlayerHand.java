package com.desafio.deckgame.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "player_hands")
public class PlayerHand {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private int playerNumber;
   
    @Column(nullable = false)
    private String cards;

    @Column(nullable = false)
    private int score;

    @Column(nullable = false)
    private boolean winner;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "game_id", nullable = false)
    private Game game;

    protected PlayerHand() {
        // Construtor 
    }

    public PlayerHand(int playerNumber, String cards, int score, boolean winner) {
        this.playerNumber = playerNumber;
        this.cards = cards;
        this.score = score;
        this.winner = winner;
    }

    void setGame(Game game) {
        this.game = game;
    }

    public Long getId() {
        return id;
    }

    public int getPlayerNumber() {
        return playerNumber;
    }

    public String getCards() {
        return cards;
    }

    public int getScore() {
        return score;
    }

    public boolean isWinner() {
        return winner;
    }
}
