package com.desafio.deckgame.controller.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public class CreateGameRequest {

    @Min(value = 1, message = "Deve haver ao menos 1 jogador")
    @Max(value = 52, message = "Numero maximo de jogadores: 52")
    private int players;

    @Min(value = 1, message = "Cada mao deve ter ao menos 1 carta")
    @Max(value = 52, message = "Numero maximo de cartas por mao: 52")
    private int cardsPerHand;

    public int getPlayers() {
        return players;
    }

    public void setPlayers(int players) {
        this.players = players;
    }

    public int getCardsPerHand() {
        return cardsPerHand;
    }

    public void setCardsPerHand(int cardsPerHand) {
        this.cardsPerHand = cardsPerHand;
    }
}
