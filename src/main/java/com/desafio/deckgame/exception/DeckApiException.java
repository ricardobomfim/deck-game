package com.desafio.deckgame.exception;

public class DeckApiException extends RuntimeException {

    public DeckApiException(String message) {
        super(message);
    }

    public DeckApiException(String message, Throwable cause) {
        super(message, cause);
    }
}
