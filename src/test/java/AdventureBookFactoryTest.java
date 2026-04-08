import com.adventureBook.Library.AdventureBookApp;
import com.adventureBook.Library.dto.AdventureBook;
import com.adventureBook.Library.factory.AdventureBookFactory;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

@SpringBootTest(classes = AdventureBookApp.class)
class AdventureBookFactoryTest {


    @Test
    public void testFactoryBuildingAdventureBookFromBytes() {

        ObjectMapper objectMapper = spy(new ObjectMapper());
        AdventureBookFactory adventureBookFactory = spy(new AdventureBookFactory(objectMapper));

        byte[] adventureBookByte = AdventureBookTestUtils.json.getBytes(StandardCharsets.UTF_8);

        AdventureBook adventureBook = adventureBookFactory.buildAdventureBookFromBytes(adventureBookByte,
                "The Crystal Caverns");

        assertNotNull(adventureBook);
        assertEquals("The Crystal Caverns", adventureBook.title());
        assertEquals("Evelyn Stormrider", adventureBook.author());
        assertEquals("Evelyn Stormrider", adventureBook.author());
        assertEquals(13, adventureBook.sections().size());

        verify(objectMapper).readValue(adventureBookByte, AdventureBook.class);
    }
}
