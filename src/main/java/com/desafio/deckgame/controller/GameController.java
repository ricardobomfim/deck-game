package com.desafio.deckgame.controller;

import com.desafio.deckgame.controller.dto.CreateGameRequest;
import com.desafio.deckgame.controller.dto.GameResponse;
import com.desafio.deckgame.domain.model.Game;
import com.desafio.deckgame.service.GameService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/games")
public class GameController {

    private final GameService gameService;

    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    /**
     * Inicia uma nova partida: cria o baralho, distribui as cartas,
     * pontua as mãos e retorna os vencedores.
     */
    @PostMapping
    public ResponseEntity<GameResponse> play(@Valid @RequestBody CreateGameRequest request) {
        Game game = gameService.play(request.getPlayers(), request.getCardsPerHand());
        return ResponseEntity.status(HttpStatus.CREATED).body(GameResponse.from(game));
    }

    /** Consulta uma partida realizada. */
    @GetMapping("/{id}")
    public GameResponse findById(@PathVariable Long id) {
        return GameResponse.from(gameService.findById(id));
    }
}
