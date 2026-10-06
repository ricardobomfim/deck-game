package com.desafio.deckgame.config;

import com.desafio.deckgame.exception.DeckApiException;
import feign.Response;
import feign.codec.ErrorDecoder;

/**
 * Traduz falhas HTTP da Deck of Cards API para uma excecao de dominio,
 * desacoplando o restante da aplicacao dos detalhes do Feign/HTTP.
 */
public class DeckApiErrorDecoder implements ErrorDecoder {

    private final ErrorDecoder defaultDecoder = new ErrorDecoder.Default();

    @Override
    public Exception decode(String methodKey, Response response) {
        if (response.status() >= 400) {
            return new DeckApiException(
                    "Falha ao comunicar com a Deck of Cards API (HTTP " + response.status() + ")");
        }
        return defaultDecoder.decode(methodKey, response);
    }
}
