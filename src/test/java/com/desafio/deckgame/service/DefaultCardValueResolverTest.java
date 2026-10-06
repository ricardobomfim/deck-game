package com.desafio.deckgame.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DefaultCardValueResolverTest {

    private final DefaultCardValueResolver resolver = new DefaultCardValueResolver();

    @ParameterizedTest(name = "{0} deve valer {1}")
    @CsvSource({
            "ACE, 1",
            "JACK, 11",
            "QUEEN, 12",
            "KING, 13",
            "2, 2",
            "9, 9",
            "10, 10"
    })
    @DisplayName("Mapeia valores da API para pontuacao do jogo")
    void shouldResolveCardValues(String apiValue, int expected) {
        assertThat(resolver.resolve(apiValue)).isEqualTo(expected);
    }

    @Test
    @DisplayName("Rejeita valor de carta desconhecida")
    void shouldRejectUnknownValue() {
        assertThatThrownBy(() -> resolver.resolve("JOKER"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("JOKER");
    }
}
