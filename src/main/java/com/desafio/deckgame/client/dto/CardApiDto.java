package com.desafio.deckgame.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class CardApiDto {

    /** Codigo da carta, ex.: "AS" (as de espadas), "0H" (10 de copas), "KD". */
    private String code;

    /** Valor retornado pela API: "ACE", "KING", "QUEEN", "JACK" ou "2".."10". */
    private String value;
    private String suit;

    @JsonProperty("image")
    private String imageUrl;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public String getSuit() {
        return suit;
    }

    public void setSuit(String suit) {
        this.suit = suit;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
}
