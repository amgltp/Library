import com.adventureBook.Library.AdventureBookApp;
import com.adventureBook.Library.loader.AdventureBookLoader;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourcePatternResolver;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

@SpringBootTest(classes = AdventureBookApp.class)
class AdventureBookLoaderTest {



    @Test
    public void testAdventureBookLoaderFetchingResource() throws IOException {

        ResourcePatternResolver mockedResourcePatternResolver = mock(ResourcePatternResolver.class);
        Resource[] mockedAdventureBookResource = new Resource[]{mock(Resource.class), mock(Resource.class)
                ,mock(Resource.class), mock(Resource.class)};

        when(mockedResourcePatternResolver.getResources("classpath:books/*.json")).thenReturn(mockedAdventureBookResource);

        AdventureBookLoader adventureBookLoader = new AdventureBookLoader(mockedResourcePatternResolver);

        Resource[] adventureBooks = adventureBookLoader.loadAllAdventureBook();

        assertNotNull(adventureBooks);
        assertEquals(4, adventureBooks.length);

        verify(mockedResourcePatternResolver).getResources("classpath:books/*.json");

    }

    @Test
    public void testAdventureBookLoaderReadingResource() throws IOException {

         var json =
                """
                {   
                    "title" : "Adventure Book REST API",
                    "author" : "Alvaro Pinto",
                    "difficulty" : "HARD",
                    "category" : ""
                }
                """;

        ResourcePatternResolver mockedResourcePatternResolver = mock(ResourcePatternResolver.class);

        AdventureBookLoader adventureBookLoader = new AdventureBookLoader(mockedResourcePatternResolver);

        InputStream jsonInputStream = spy(new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8)));

        Resource adventureBookResource = mock(Resource.class);

        when(adventureBookResource.getInputStream()).thenReturn(jsonInputStream);

        byte[] jsonAdventureBookByte = adventureBookLoader.readAdventureBook(adventureBookResource);

        String jsonAdventureBook = new String(jsonAdventureBookByte, StandardCharsets.UTF_8);

        assertEquals(json, jsonAdventureBook);

        verify(adventureBookResource).getInputStream();

        verify(jsonInputStream).readAllBytes();

    }

}
