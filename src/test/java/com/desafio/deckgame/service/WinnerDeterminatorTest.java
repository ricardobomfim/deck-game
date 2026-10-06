package com.desafio.deckgame.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class WinnerDeterminatorTest {

    private final WinnerDeterminator determinator = new WinnerDeterminator();

    @Test
    @DisplayName("Exemplo do enunciado: jogador 2 vence com 55 pontos")
    void shouldReturnSingleWinner() {
        List<Integer> winners = determinator.determineWinners(List.of(15, 55, 31, 18));

        assertThat(winners).containsExactly(2);
    }

    @Test
    @DisplayName("Empate na maior pontuacao retorna todos os empatados")
    void shouldReturnAllTiedWinners() {
        List<Integer> winners = determinator.determineWinners(List.of(40, 55, 55, 10));

        assertThat(winners).containsExactlyInAnyOrder(2, 3);
    }

    @Test
    @DisplayName("Todos empatados retorna todos os jogadores")
    void shouldReturnAllPlayersWhenAllTied() {
        List<Integer> winners = determinator.determineWinners(List.of(20, 20, 20));

        assertThat(winners).containsExactlyInAnyOrder(1, 2, 3);
    }

    @Test
    @DisplayName("Lista vazia de pontuacoes gera erro")
    void shouldRejectEmptyScores() {
        assertThatThrownBy(() -> determinator.determineWinners(List.of()))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
