package com.desafio.deckgame;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@EnableFeignClients
@SpringBootApplication
public class DeckGameApplication {

    public static void main(String[] args) {
        SpringApplication.run(DeckGameApplication.class, args);
    }
}
