# Deck Game — Desafio Técnico

API REST em **Java 17 + Spring Boot 3** que cria um baralho real via
[Deck of Cards API](https://deckofcardsapi.com/), distribui cartas para `N` jogadores
(parametrizável), pontua cada mão e aponta o(s) vencedor(es) — em caso de empate na
maior pontuação, todos os empatados são retornados.

## Regras de pontuação

| Carta | Valor |
|-------|-------|
| A (ACE) | 1 |
| 2–10 | valor da própria carta |
| J (JACK) | 11 |
| Q (QUEEN) | 12 |
| K (KING) | 13 |

**Exemplo do enunciado:** `[K,Q,J,10,9]` = 13+12+11+10+9 = **55 pontos** (vencedor: jogador 2).

## Linha de raciocínio e arquitetura

O desafio foi modelado como um fluxo de orquestração com regras de negócio isoladas
em componentes pequenos e testáveis:

```
Controller (REST)  →  GameService (orquestração)  →  DeckApiClient (Feign → deckofcardsapi.com)
                           │
                           ├─ CardValueResolver  (interface — regra de pontuação da carta)
                           ├─ HandScoreCalculator (soma da mão)
                           ├─ WinnerDeterminator  (maior somatória + desempate)
                           └─ GameRepository      (JPA → PostgreSQL)
```

**Decisões:**

1. **Feign para a API externa** — cliente HTTP declarativo (`DeckApiClient`), com
   `ErrorDecoder` próprio que traduz falhas HTTP em `DeckApiException` (502 na borda),
   retry configurado e URL externalizada (`deck-api.base-url`), o que viabiliza testes
   de contrato com WireMock.
2. **Distribuição sequencial das cartas** — a API compra as `jogadores × cartas` de uma
   vez (`/draw/?count=N`) e o serviço fatia a lista em mãos. Isso reduz o número de
   chamadas HTTP (1 para criar o baralho + 1 para comprar) e garante atomicidade lógica.
3. **Persistência do resultado** — cada partida (`Game`) é gravada com suas mãos
   (`PlayerHand`: número do jogador, cartas em CSV, pontuação e flag de vencedor),
   permitindo auditoria/consulta posterior via `GET /api/games/{id}`.
4. **Validação em duas camadas** — Bean Validation no request (limites 1–52) e regra de
   capacidade no serviço (`jogadores × cartasPorMao ≤ 52`), pois um baralho padrão tem
   52 cartas.

### SOLID na prática

- **S** — cada componente tem uma única responsabilidade: resolver valor de carta,
  somar mão, determinar vencedor, orquestrar, persistir.
- **O** — `CardValueResolver` é interface: uma nova regra de pontuação (ex.: A valendo 14)
  entra como nova implementação, sem tocar em quem consome.
- **L** — qualquer implementação de `CardValueResolver` substitui a padrão sem
  quebrar o `HandScoreCalculator`.
- **I** — interfaces enxutas e coesas (um método por contrato de regra).
- **D** — `GameService` depende das abstrações (`DeckApiClient`, `CardValueResolver`,
  repositório), injetadas pelo Spring — nunca de HTTP ou JDBC diretamente.

## Endpoints

### `POST /api/games` — inicia uma partida

```bash
curl -X POST http://localhost:8080/api/games \
  -H "Content-Type: application/json" \
  -d '{"players": 4, "cardsPerHand": 5}'
```

```json
{
  "gameId": 1,
  "deckId": "d1auong4506q",
  "players": 4,
  "cardsPerHand": 5,
  "hands": [
    {"player": 1, "cards": ["0C","8C","4S","2S","2H"], "score": 26, "winner": false},
    {"player": 3, "cards": ["3C","JS","QD","5S","KC"], "score": 44, "winner": true}
  ],
  "winners": [3],
  "createdAt": "2026-10-03T05:11:51"
}
```

> Em empate, `winners` contém todos os jogadores empatados e apenas eles têm `winner: true`.

### `GET /api/games/{id}` — consulta partida persistida

| Erro | HTTP |
|------|------|
| Parâmetros inválidos / baralho insuficiente | 400 |
| Partida inexistente | 404 |
| Falha na Deck of Cards API | 502 |

## Como executar

### Com Docker (app + MySQL)

```bash
docker compose up --build
```

A API sobe em `http://localhost:8080`. O `docker-compose.yml` provisiona o
MySQL, e o Dockerfile usa build multi-stage
(Maven → JRE 17).


### Testes

**28 testes**, cobrindo:

- **Unitários** — mapeamento de valores (A/J/Q/K), soma das mãos (incluindo o exemplo do
  enunciado), desempate, orquestração do `GameService` com mocks (capacidade do baralho,
  falhas da API, persistência).
- **Controller** — `@WebMvcTest` com MockMvc (201, 400, 404).
- **Integração Feign** — `@SpringBootTest` + WireMock simulando os contratos
  `/api/deck/new/shuffle/` e `/api/deck/{id}/draw/`.

## Stack

Java 17 · Spring Boot 3.3 · Spring Cloud OpenFeign · Spring Data JPA · MySQL 8 ·
H2 (testes) · JUnit 5 · Mockito · WireMock · Docker / Docker Compose

## Estrutura

```
src/main/java/com/desafio/deckgame
├── client/            # DeckApiClient (Feign) + DTOs da API externa
├── config/            # FeignConfig (retry, ErrorDecoder)
├── controller/        # GameController + DTOs de request/response
├── domain/model/      # Entidades JPA: Game, PlayerHand
├── exception/         # Exceções de negócio + GlobalExceptionHandler
├── repository/        # GameRepository (Spring Data JPA)
└── service/           # Regras: CardValueResolver, HandScoreCalculator,
                       # WinnerDeterminator, GameService
```



