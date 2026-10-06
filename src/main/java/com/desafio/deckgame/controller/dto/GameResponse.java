package com.desafio.deckgame.controller.dto;

import com.desafio.deckgame.domain.model.Game;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public class GameResponse {

    private Long gameId;
    private String deckId;
    private int players;
    private int cardsPerHand;
    private List<HandResponse> hands;
    private List<Integer> winners;
    private LocalDateTime createdAt;

    public static GameResponse from(Game game) {
        GameResponse response = new GameResponse();
        response.gameId = game.getId();
        response.deckId = game.getDeckId();
        response.players = game.getPlayersCount();
        response.cardsPerHand = game.getCardsPerHand();
        response.createdAt = game.getCreatedAt();
        response.hands = game.getHands().stream()
                .map(h -> HandResponse.of(h.getPlayerNumber(), h.getCards(), h.getScore(), h.isWinner()))
                .collect(Collectors.toList());
        response.winners = game.getHands().stream()
                .filter(h -> h.isWinner())
                .map(h -> h.getPlayerNumber())
                .collect(Collectors.toList());
        return response;
    }

    public Long getGameId() {
        return gameId;
    }

    public String getDeckId() {
        return deckId;
    }

    public int getPlayers() {
        return players;
    }

    public int getCardsPerHand() {
        return cardsPerHand;
    }

    public List<HandResponse> getHands() {
        return hands;
    }

    public List<Integer> getWinners() {
        return winners;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
