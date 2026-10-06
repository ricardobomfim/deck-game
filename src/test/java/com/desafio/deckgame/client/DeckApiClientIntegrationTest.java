package com.desafio.deckgame.client;

import com.desafio.deckgame.DeckGameApplication;
import com.desafio.deckgame.client.dto.DrawCardsResponse;
import com.desafio.deckgame.client.dto.NewDeckResponse;
import com.github.tomakehurst.wiremock.WireMockServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Teste de integração do cliente Feign contra um stub WireMock
 * que simula os contratos da Deck of Cards API.
 */
@SpringBootTest(classes = DeckGameApplication.class)
@ActiveProfiles("test")
class DeckApiClientIntegrationTest {

    private static WireMockServer wireMock;

    @Autowired
    private DeckApiClient client;

    @BeforeAll
    static void startWireMock() {
        wireMock = new WireMockServer(0);
        wireMock.start();
    }

    @AfterAll
    static void stopWireMock() {
        wireMock.stop();
    }

    @DynamicPropertySource
    static void overrideDeckApiUrl(DynamicPropertyRegistry registry) {
        registry.add("deck-api.base-url", () -> "http://localhost:" + wireMock.port());
    }

    @Test
    @DisplayName("Cria baralho embaralhado e desserializa deck_id")
    void shouldCreateShuffledDeck() {
        wireMock.stubFor(get(urlPathEqualTo("/api/deck/new/shuffle/"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                {"success": true, "deck_id": "abc123", "shuffled": true, "remaining": 52}
                                """)));

        NewDeckResponse response = client.createShuffledDeck();

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getDeckId()).isEqualTo("abc123");
        assertThat(response.getRemaining()).isEqualTo(52);
    }

    @Test
    @DisplayName("Compra cartas do baralho com parametro count")
    void shouldDrawCards() {
        wireMock.stubFor(get(urlPathEqualTo("/api/deck/abc123/draw/"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                {
                                  "success": true,
                                  "deck_id": "abc123",
                                  "cards": [
                                    {"code": "KD", "value": "KING", "suit": "DIAMONDS"},
                                    {"code": "AS", "value": "ACE", "suit": "SPADES"}
                                  ],
                                  "remaining": 50
                                }
                                """)));

        DrawCardsResponse response = client.drawCards("abc123", 2);

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getCards()).hasSize(2);
        assertThat(response.getCards().get(0).getCode()).isEqualTo("KD");
        assertThat(response.getCards().get(1).getValue()).isEqualTo("ACE");
        wireMock.verify(getRequestedFor(urlPathEqualTo("/api/deck/abc123/draw/"))
                .withQueryParam("count", com.github.tomakehurst.wiremock.client.WireMock.equalTo("2")));
    }
}
