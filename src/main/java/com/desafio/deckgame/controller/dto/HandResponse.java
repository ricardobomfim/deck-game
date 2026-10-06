package com.desafio.deckgame.controller.dto;

import java.util.Arrays;
import java.util.List;

public class HandResponse {

    private int player;
    private List<String> cards;
    private int score;
    private boolean winner;

    public HandResponse(int player, List<String> cards, int score, boolean winner) {
        this.player = player;
        this.cards = cards;
        this.score = score;
        this.winner = winner;
    }

    public static HandResponse of(int player, String cardsCsv, int score, boolean winner) {
        return new HandResponse(player, Arrays.asList(cardsCsv.split(",")), score, winner);
    }

    public int getPlayer() {
        return player;
    }

    public List<String> getCards() {
        return cards;
    }

    public int getScore() {
        return score;
    }

    public boolean isWinner() {
        return winner;
    }
}
