package com.desafio.deckgame.service;

/**
 * Resolve o valor numerico de uma carta segundo as regras do jogo.
 * Interface criada para permitir novas regras de pontuacao sem alterar
 * os consumidores (Open/Closed + Dependency Inversion).
 */
public interface CardValueResolver {

    /**
     * @param apiValue valor retornado pela API ("ACE", "KING", "QUEEN", "JACK", "2" a "10")
     * @return valor numerico da carta (A=1, J=11, Q=12, K=13)
     */
    int resolve(String apiValue);
}
