package com.adventureBook.Library.dto;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public record AdventureBookPlayer(int health, String playerId) {

    private static final Logger log = LoggerFactory.getLogger(AdventureBookPlayer.class);

    public AdventureBookPlayer() {
        this(100, null);
    }

    public AdventureBookPlayer applyHealthChange(String action, String value) {
        int val = Integer.parseInt(value);
        int adventureBookPlayerNewHealth = switch (action.toLowerCase()) {
            case "lose" -> this.health - val;
            case "gain" -> this.health + val;
            default -> this.health;
        };
        log.info("AdventureBookPlayer current health: {} ", adventureBookPlayerNewHealth);
        return new AdventureBookPlayer(adventureBookPlayerNewHealth, this.playerId);
    }


}