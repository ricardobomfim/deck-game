package com.desafio.deckgame.domain.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "games")
public class Game {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String deckId;

    @Column(nullable = false)
    private int playersCount;

    @Column(nullable = false)
    private int cardsPerHand;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "game", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PlayerHand> hands = new ArrayList<>();

    protected Game() {
        // Construtor
    }

    public Game(String deckId, int playersCount, int cardsPerHand) {
        this.deckId = deckId;
        this.playersCount = playersCount;
        this.cardsPerHand = cardsPerHand;
        this.createdAt = LocalDateTime.now();
    }

    public void addHand(PlayerHand hand) {
        hand.setGame(this);
        this.hands.add(hand);
    }

    public Long getId() {
        return id;
    }

    public String getDeckId() {
        return deckId;
    }

    public int getPlayersCount() {
        return playersCount;
    }

    public int getCardsPerHand() {
        return cardsPerHand;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public List<PlayerHand> getHands() {
        return hands;
    }
}
