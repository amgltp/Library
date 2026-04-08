package com.adventureBook.Library.factory;

import com.adventureBook.Library.dto.AdventureBook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
public class AdventureBookFactory {

    private final ObjectMapper objectMapper;
    private static final Logger LOGGER = LoggerFactory.getLogger(AdventureBookFactory.class);

    @Autowired
    public AdventureBookFactory(ObjectMapper objectMapper){
        this.objectMapper = objectMapper;
    }

    public AdventureBook buildAdventureBookFromBytes(byte[] adventureBookFileContent,String adventureBookName){
        if(adventureBookFileContent.length == 0){
            LOGGER.warn("Empty AdventureBook: {}", adventureBookName);
            return buildEmptyAdventureBookWithId(adventureBookName);
        }else{
            try{
                AdventureBook adventureBook = objectMapper.readValue(adventureBookFileContent,AdventureBook.class);
                adventureBook = buildAdventureBookWithId(adventureBook);
                LOGGER.warn("{}", adventureBook);
                return adventureBook;
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    public AdventureBook buildEmptyAdventureBookWithId(String adventureBookTitle) {
        return new AdventureBook(adventureBookTitle, null,
                null, null, null,null);

    }

    public AdventureBook buildAdventureBookWithId(Object bookObj) {
        if (bookObj instanceof AdventureBook book) {
            return new AdventureBook(book.title(), book.author(),
                    book.difficulty(), book.category(), null,book.sections());
        }
        return null;
    }
}
