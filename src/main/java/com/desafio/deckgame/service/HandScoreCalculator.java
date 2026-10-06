package com.desafio.deckgame.service;

import com.desafio.deckgame.client.dto.CardApiDto;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Responsável exclusivamente por calcular a pontuação de uma mão.
 */
@Component
public class HandScoreCalculator {

    private final CardValueResolver cardValueResolver;

    public HandScoreCalculator(CardValueResolver cardValueResolver) {
        this.cardValueResolver = cardValueResolver;
    }

    public int calculate(List<CardApiDto> cards) {
        return cards.stream()
                .mapToInt(card -> cardValueResolver.resolve(card.getValue()))
                .sum();
    }
}
