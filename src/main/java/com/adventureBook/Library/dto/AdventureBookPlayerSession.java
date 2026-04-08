package com.adventureBook.Library.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;
@JsonInclude(JsonInclude.Include.NON_NULL)
public record AdventureBookPlayerSession(AdventureBookPlayer adventureBookPlayer,
                                         AdventureBook adventureBook,
                                         AdventureBookSection adventureBookSection,
                                         AdventureBookOption adventureBookOption) {

    private static final Logger log = LoggerFactory.getLogger(AdventureBookPlayerSession.class);
    private static final Map<AdventureBookPlayer, AdventureBookPlayerSession> adventureBookSessionMemory = new HashMap<>();

    public void saveAdventureBookPlayerSession() {
        log.info("Adventure book session saved for adventure book player {} ", adventureBookPlayer);
        adventureBookSessionMemory.put(adventureBookPlayer, this);
    }


    public static AdventureBookPlayerSession getAdventureBookPlayerSession(AdventureBookPlayer player) {
        return adventureBookSessionMemory.get(player);
    }

}
