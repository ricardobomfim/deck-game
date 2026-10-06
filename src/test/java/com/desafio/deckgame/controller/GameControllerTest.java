package com.desafio.deckgame.controller;

import com.desafio.deckgame.domain.model.Game;
import com.desafio.deckgame.domain.model.PlayerHand;
import com.desafio.deckgame.exception.GameNotFoundException;
import com.desafio.deckgame.service.GameService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(GameController.class)
class GameControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private GameService gameService;

    @Test
    @DisplayName("POST /api/games cria partida e retorna 201 com vencedor")
    void shouldCreateGame() throws Exception {
        Game game = new Game("deck-1", 2, 2);
        game.addHand(new PlayerHand(1, "AS,2H", 3, false));
        game.addHand(new PlayerHand(2, "KD,QH", 25, true));
        when(gameService.play(eq(2), eq(2))).thenReturn(game);

        mockMvc.perform(post("/api/games")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"players\": 2, \"cardsPerHand\": 2}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.deckId").value("deck-1"))
                .andExpect(jsonPath("$.hands.length()").value(2))
                .andExpect(jsonPath("$.hands[1].score").value(25))
                .andExpect(jsonPath("$.winners[0]").value(2));
    }

    @Test
    @DisplayName("POST /api/games com jogadores=0 retorna 400")
    void shouldRejectInvalidPlayers() throws Exception {
        mockMvc.perform(post("/api/games")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"players\": 0, \"cardsPerHand\": 5}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/games acima da capacidade do baralho retorna 400")
    void shouldRejectWhenDeckCapacityExceeded() throws Exception {
        when(gameService.play(eq(10), eq(10)))
                .thenThrow(new IllegalArgumentException("Um baralho de 52 cartas nao comporta"));

        mockMvc.perform(post("/api/games")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"players\": 10, \"cardsPerHand\": 10}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /api/games/{id} retorna partida persistida")
    void shouldFindGame() throws Exception {
        Game game = new Game("deck-9", 1, 1);
        game.addHand(new PlayerHand(1, "KD", 13, true));
        when(gameService.findById(anyLong())).thenReturn(game);

        mockMvc.perform(get("/api/games/7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hands[0].cards[0]").value("KD"));
    }

    @Test
    @DisplayName("GET /api/games/{id} inexistente retorna 404")
    void shouldReturn404WhenNotFound() throws Exception {
        when(gameService.findById(anyLong())).thenThrow(new GameNotFoundException(7L));

        mockMvc.perform(get("/api/games/7"))
                .andExpect(status().isNotFound());
    }
}
