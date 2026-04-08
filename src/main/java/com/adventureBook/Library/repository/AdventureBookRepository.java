package com.adventureBook.Library.repository;

import com.adventureBook.Library.dto.AdventureBook;
import com.adventureBook.Library.factory.AdventureBookFactory;
import com.adventureBook.Library.loader.AdventureBookLoader;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class AdventureBookRepository {

    private final AdventureBookLoader adventureBookLoader;
    private final AdventureBookFactory adventureBookFactory;
    private Set<AdventureBook> adventureBooks;

    @Autowired
    public AdventureBookRepository(AdventureBookLoader adventureBookLoader, AdventureBookFactory adventureBookFactory){
        this.adventureBookLoader = adventureBookLoader;
        this.adventureBookFactory = adventureBookFactory;
        this.adventureBooks = new HashSet<>();
    }

    @PostConstruct
    public void initializeInMemoryDB(){
        Resource[] resources = adventureBookLoader.loadAllAdventureBook();
        if(resources != null){
            adventureBooks = Arrays.stream(resources).map( adventureBookResource -> {
                try{
                    byte[] adventureBookFileContent = adventureBookLoader.readAdventureBook(adventureBookResource);
                    return adventureBookFactory.buildAdventureBookFromBytes(adventureBookFileContent, adventureBookResource.getFilename());
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }).collect(Collectors.toSet());
        }

    }

    public Set<AdventureBook> getAllAdventureBooks() {
        return adventureBooks;
    }
}
