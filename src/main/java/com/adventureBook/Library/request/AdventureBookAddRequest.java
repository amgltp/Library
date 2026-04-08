package com.adventureBook.Library.request;

import com.adventureBook.Library.dto.AdventureBook;

public class AdventureBookAddRequest {

    private AdventureBook adventuroBook;

    public AdventureBookAddRequest(AdventureBook adventuroBook) {
        this.adventuroBook = adventuroBook;
    }

    public AdventureBook getAdventuroBook() {
        return adventuroBook;
    }

}
