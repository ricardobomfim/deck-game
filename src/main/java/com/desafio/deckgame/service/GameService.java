package com.desafio.deckgame.service;

import com.desafio.deckgame.client.DeckApiClient;
import com.desafio.deckgame.client.dto.CardApiDto;
import com.desafio.deckgame.client.dto.DrawCardsResponse;
import com.desafio.deckgame.client.dto.NewDeckResponse;
import com.desafio.deckgame.domain.model.Game;
import com.desafio.deckgame.domain.model.PlayerHand;
import com.desafio.deckgame.exception.DeckApiException;
import com.desafio.deckgame.exception.GameNotFoundException;
import com.desafio.deckgame.repository.GameRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Gera o fluxo do jogo: cria o baralho, distribui as cartas,
 * pontua as maos, determina vencedores e persiste o resultado.
 */
@Service
public class GameService {

    private static final Logger log = LoggerFactory.getLogger(GameService.class);
    private static final int DECK_SIZE = 52;

    private final DeckApiClient deckApiClient;
    private final HandScoreCalculator scoreCalculator;
    private final WinnerDeterminator winnerDeterminator;
    private final GameRepository gameRepository;

    public GameService(DeckApiClient deckApiClient,
                       HandScoreCalculator scoreCalculator,
                       WinnerDeterminator winnerDeterminator,
                       GameRepository gameRepository) {
        this.deckApiClient = deckApiClient;
        this.scoreCalculator = scoreCalculator;
        this.winnerDeterminator = winnerDeterminator;
        this.gameRepository = gameRepository;
    }

    @Transactional
    public Game play(int players, int cardsPerHand) {
        validateCapacity(players, cardsPerHand);

        NewDeckResponse deck = deckApiClient.createShuffledDeck();
        if (deck == null || !deck.isSuccess() || deck.getDeckId() == null) {
            throw new DeckApiException("Nao foi possível criar o baralho na Deck of Cards API");
        }
        log.info("Baralho criado: {}", deck.getDeckId());

        int totalCards = players * cardsPerHand;
        DrawCardsResponse draw = deckApiClient.drawCards(deck.getDeckId(), totalCards);
        if (draw == null || !draw.isSuccess() || draw.getCards() == null || draw.getCards().size() < totalCards) {
            throw new DeckApiException("Nao foi possível comprar " + totalCards + " cartas do baralho " + deck.getDeckId());
        }

        Game game = new Game(deck.getDeckId(), players, cardsPerHand);
        List<List<CardApiDto>> hands = dealHands(draw.getCards(), players, cardsPerHand);
        List<Integer> scores = hands.stream()
                .map(scoreCalculator::calculate)
                .collect(Collectors.toList());
        List<Integer> winnerNumbers = winnerDeterminator.determineWinners(scores);

        for (int i = 0; i < players; i++) {
            int playerNumber = i + 1;
            String cardCodes = hands.get(i).stream()
                    .map(CardApiDto::getCode)
                    .collect(Collectors.joining(","));
            game.addHand(new PlayerHand(playerNumber, cardCodes, scores.get(i), winnerNumbers.contains(playerNumber)));
        }

        Game saved = gameRepository.save(game);
        log.info("Partida {} finalizada. Vencedor(es): {}", saved.getId(), winnerNumbers);
        return saved;
    }

    @Transactional(readOnly = true)
    public Game findById(Long id) {
        return gameRepository.findWithHandsById(id)
                .orElseThrow(() -> new GameNotFoundException(id));
    }

    private void validateCapacity(int players, int cardsPerHand) {
        if ((long) players * cardsPerHand > DECK_SIZE) {
            throw new IllegalArgumentException(
                    "Um baralho de 52 cartas nao comporta " + players + " jogadores com "
                            + cardsPerHand + " cartas cada (" + ((long) players * cardsPerHand) + " cartas necessarias)");
        }
    }

    private List<List<CardApiDto>> dealHands(List<CardApiDto> cards, int players, int cardsPerHand) {
        List<List<CardApiDto>> hands = new ArrayList<>();
        for (int p = 0; p < players; p++) {
            hands.add(new ArrayList<>(cards.subList(p * cardsPerHand, (p + 1) * cardsPerHand)));
        }
        return hands;
    }
}
