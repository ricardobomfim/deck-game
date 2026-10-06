package com.desafio.deckgame.exception;

public class GameNotFoundException extends RuntimeException {

    public GameNotFoundException(Long gameId) {
        super("Partida nao encontrada: id=" + gameId);
    }
}
