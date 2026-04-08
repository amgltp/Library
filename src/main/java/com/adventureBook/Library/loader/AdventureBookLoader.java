package com.adventureBook.Library.loader;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.stereotype.Component;
import java.io.IOException;
import java.io.InputStream;

@Component
public class AdventureBookLoader {

    private final ResourcePatternResolver resourcePatternResolver;

    @Autowired
    public AdventureBookLoader(ResourcePatternResolver resourcePatternResolver) {
        this.resourcePatternResolver = resourcePatternResolver;
    }

    public Resource[] loadAllAdventureBook() {
        try {
            return resourcePatternResolver.getResources("classpath:books/*.json");
        } catch (IOException ioException) {
            throw new RuntimeException("An error occurend when trying loading the adventure books from the classpath", ioException);
        }
    }

    public byte[] readAdventureBook(Resource resources) {
        try (InputStream adventureBookInputStream = resources.getInputStream()) {
            return adventureBookInputStream.readAllBytes();
        } catch (IOException ioException) {
            throw new RuntimeException("A reading error occured when trying to read the bytes of the input stream",ioException);
        }
    }

}
