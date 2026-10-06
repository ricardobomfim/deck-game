package com.desafio.deckgame.service;

import com.desafio.deckgame.client.dto.CardApiDto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class HandScoreCalculatorTest {

    private final HandScoreCalculator calculator = new HandScoreCalculator(new DefaultCardValueResolver());

    @Test
    @DisplayName("Exemplo do enunciado: [K,Q,J,10,9] deve somar 55 pontos")
    void shouldSumExampleHand() {
        List<CardApiDto> hand = List.of(
                card("KING"), card("QUEEN"), card("JACK"), card("10"), card("9"));

        assertThat(calculator.calculate(hand)).isEqualTo(55);
    }

    @Test
    @DisplayName("[A,2,3,4,5] deve somar 15 pontos")
    void shouldSumLowHand() {
        List<CardApiDto> hand = List.of(
                card("ACE"), card("2"), card("3"), card("4"), card("5"));

        assertThat(calculator.calculate(hand)).isEqualTo(15);
    }

    private CardApiDto card(String value) {
        CardApiDto dto = new CardApiDto();
        dto.setValue(value);
        dto.setCode(value);
        return dto;
    }
}
