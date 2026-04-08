package com.adventureBook.Library.dto;


import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record AdventureBookCriteria(String adventureBookTitle,
                                    String adventureBookAuthor,
                                    String adventureBookCategory,
                                    String adventureBookDifficulty,
                                    Integer adventureBookSectionId,
                                    Integer adventureBookOptionId) {

    public AdventureBookCriteria(String adventureBookTitle, Integer adventureBookSectionId, Integer adventureBookOption) {
        this(adventureBookTitle, null, null, null, adventureBookSectionId, adventureBookOption);
    }




}
