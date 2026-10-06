package com.desafio.deckgame.client;

import com.desafio.deckgame.client.dto.DrawCardsResponse;
import com.desafio.deckgame.client.dto.NewDeckResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Cliente HTTP para a Deck of Cards API (https://deckofcardsapi.com).
 */
@FeignClient(name = "deck-api", url = "${deck-api.base-url}")
public interface DeckApiClient {

    @GetMapping("/api/deck/new/shuffle/?deck_count=1")
    NewDeckResponse createShuffledDeck();

    @GetMapping("/api/deck/{deckId}/draw/")
    DrawCardsResponse drawCards(@PathVariable("deckId") String deckId,
                                @RequestParam("count") int count);
}
