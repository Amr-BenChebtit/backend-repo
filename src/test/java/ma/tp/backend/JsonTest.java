package ma.tp.backend;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class JsonTest {
    @Test
    void listeVide() {
        assertEquals("[]", Json.array(List.of()));
    }

    @Test
    void echappeLesGuillemets() {
        assertEquals("[\"a\",\"b\\\"c\"]", Json.array(List.of("a", "b\"c")));
    }
}
