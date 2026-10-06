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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GameServiceTest {

    @Mock
    private DeckApiClient deckApiClient;

    @Spy
    private HandScoreCalculator scoreCalculator = new HandScoreCalculator(new DefaultCardValueResolver());

    @Spy
    private WinnerDeterminator winnerDeterminator = new WinnerDeterminator();

    @Mock
    private GameRepository gameRepository;

    @InjectMocks
    private GameService gameService;

    @BeforeEach
    void stubRepository() {
        // Lenient: nem todo teste chega a persistir (ex.: validacoes e falhas da API)
        org.mockito.Mockito.lenient()
                .when(gameRepository.save(any(Game.class)))
                .thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    @DisplayName("Exemplo do enunciado: 4 jogadores, 5 cartas; jogador 2 vence com 55 pontos")
    void shouldPlayStatementExample() {
        stubDeck("deck-1");
        // J1=[A,2,3,4,5] J2=[K,Q,J,10,9] J3=[8,9,2,A,J] J4=[2,2,5,7,2]
        stubDraw("deck-1",
                cards("ACE", "2", "3", "4", "5"),
                cards("KING", "QUEEN", "JACK", "10", "9"),
                cards("8", "9", "2", "ACE", "JACK"),
                cards("2", "2", "5", "7", "2"));

        Game game = gameService.play(4, 5);

        assertThat(game.getHands()).hasSize(4);
        assertThat(scoreOf(game, 1)).isEqualTo(15);
        assertThat(scoreOf(game, 2)).isEqualTo(55);
        assertThat(scoreOf(game, 3)).isEqualTo(31);
        assertThat(scoreOf(game, 4)).isEqualTo(18);

        List<Integer> winners = winnersOf(game);
        assertThat(winners).containsExactly(2);
    }

    @Test
    @DisplayName("Empate: retorna apenas os vencedores empatados")
    void shouldReturnTiedWinners() {
        stubDeck("deck-2");
        // J1=[K,K]=26  J2=[K,K]=26  J3=[2,3]=5
        stubDraw("deck-2",
                cards("KING", "KING"),
                cards("KING", "KING"),
                cards("2", "3"));

        Game game = gameService.play(3, 2);

        assertThat(winnersOf(game)).containsExactlyInAnyOrder(1, 2);
        assertThat(handOf(game, 3).isWinner()).isFalse();
    }

    @Test
    @DisplayName("Compra exatamente jogadores x cartasPorMao do baralho")
    void shouldDrawExactAmountOfCards() {
        stubDeck("deck-3");
        stubDraw("deck-3", cards("ACE", "2"), cards("3", "4"), cards("5", "6"));

        gameService.play(3, 2);

        verify(deckApiClient).drawCards("deck-3", 6);
    }

    @Test
    @DisplayName("Rejeita configuracao que excede as 52 cartas do baralho")
    void shouldRejectWhenDeckIsNotEnough() {
        assertThatThrownBy(() -> gameService.play(6, 10))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("52");

        verify(deckApiClient, never()).createShuffledDeck();
        verify(gameRepository, never()).save(any());
    }

    @Test
    @DisplayName("Falha ao criar baralho lanca DeckApiException")
    void shouldFailWhenDeckCreationFails() {
        NewDeckResponse failed = new NewDeckResponse();
        failed.setSuccess(false);
        when(deckApiClient.createShuffledDeck()).thenReturn(failed);

        assertThatThrownBy(() -> gameService.play(2, 2))
                .isInstanceOf(DeckApiException.class);
    }

    @Test
    @DisplayName("Persiste a partida com todas as maos")
    void shouldPersistGame() {
        stubDeck("deck-4");
        stubDraw("deck-4", cards("ACE", "2"), cards("KING", "QUEEN"));

        gameService.play(2, 2);

        ArgumentCaptor<Game> captor = ArgumentCaptor.forClass(Game.class);
        verify(gameRepository).save(captor.capture());
        assertThat(captor.getValue().getDeckId()).isEqualTo("deck-4");
        assertThat(captor.getValue().getHands()).hasSize(2);
    }

    @Test
    @DisplayName("Busca por id inexistente lanca GameNotFoundException")
    void shouldFailWhenGameNotFound() {
        when(gameRepository.findWithHandsById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> gameService.findById(99L))
                .isInstanceOf(GameNotFoundException.class);
    }

    // ---------- helpers ----------

    private void stubDeck(String deckId) {
        NewDeckResponse deck = new NewDeckResponse();
        deck.setSuccess(true);
        deck.setDeckId(deckId);
        when(deckApiClient.createShuffledDeck()).thenReturn(deck);
    }

    private void stubDraw(String deckId, List<CardApiDto>... hands) {
        DrawCardsResponse draw = new DrawCardsResponse();
        draw.setSuccess(true);
        draw.setDeckId(deckId);
        List<CardApiDto> all = new java.util.ArrayList<>();
        for (List<CardApiDto> hand : hands) {
            all.addAll(hand);
        }
        draw.setCards(all);
        when(deckApiClient.drawCards(anyString(), anyInt())).thenReturn(draw);
    }

    private List<CardApiDto> cards(String... values) {
        List<CardApiDto> list = new java.util.ArrayList<>();
        for (String v : values) {
            CardApiDto c = new CardApiDto();
            c.setValue(v);
            c.setCode(v);
            list.add(c);
        }
        return list;
    }

    private PlayerHand handOf(Game game, int playerNumber) {
        return game.getHands().stream()
                .filter(h -> h.getPlayerNumber() == playerNumber)
                .findFirst()
                .orElseThrow();
    }

    private int scoreOf(Game game, int playerNumber) {
        return handOf(game, playerNumber).getScore();
    }

    private List<Integer> winnersOf(Game game) {
        return game.getHands().stream()
                .filter(PlayerHand::isWinner)
                .map(PlayerHand::getPlayerNumber)
                .toList();
    }
}
