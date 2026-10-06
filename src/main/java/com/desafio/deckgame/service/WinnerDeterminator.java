package com.desafio.deckgame.service;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Determina os vencedores a partir das pontuações das mãos.
 * Em caso de empate na maior pontuação, retorna todos os empatados.
 */
@Component
public class WinnerDeterminator {

    /**
     * @param scores pontuações indexadas pelo número do jogador (indice 0 = jogador 1)
     * @return números dos jogadores vencedores; mais de um em caso de empate.
     */
    public List<Integer> determineWinners(List<Integer> scores) {
        int highest = scores.stream()
                .mapToInt(Integer::intValue)
                .max()
                .orElseThrow(() -> new IllegalArgumentException("Lista de pontuacoes vazia"));

        return IntStream.range(0, scores.size())
                .filter(i -> scores.get(i) == highest)
                .map(i -> i + 1)
                .boxed()
                .collect(Collectors.toList());
    }
}
