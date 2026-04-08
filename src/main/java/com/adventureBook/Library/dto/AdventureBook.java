package com.adventureBook.Library.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Set;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record AdventureBook(
        String title,
        String author,
        String difficulty,
        @JsonProperty("type")
        String category,
        Set<String> categories,
        List<AdventureBookSection> sections
       ) {

    public AdventureBook(String title, String author, String difficulty, Set<String> categories) {
        this(title, author, difficulty, null, categories,null );

    }


}
