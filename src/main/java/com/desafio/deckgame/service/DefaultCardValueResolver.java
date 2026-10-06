package com.desafio.deckgame.service;

import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Regra oficial do desafio: A=1, J=11, Q=12, K=13, demais cartas valem seu proprio número.
 */
@Component
public class DefaultCardValueResolver implements CardValueResolver {

    private static final Map<String, Integer> FACE_CARD_VALUES = Map.of(
            "ACE", 1,
            "JACK", 11,
            "QUEEN", 12,
            "KING", 13
    );

    @Override
    public int resolve(String apiValue) {
        Integer faceValue = FACE_CARD_VALUES.get(apiValue);
        if (faceValue != null) {
            return faceValue;
        }
        try {
            return Integer.parseInt(apiValue);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Valor da carta desconhecido: " + apiValue, e);
        }
    }
}
