package com.toxineren.exoframes;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.stream.JsonReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * Controllo senza gioco del file di lingua della mod, l'inglese, l'unico (design M4 §19.7): nessuna chiave scritta due
 * volte, nessun testo vuoto. Il file si legge con {@link JsonReader}, un nome alla volta: l'albero di Gson terrebbe
 * solo l'ultimo valore di una chiave ripetuta e la nasconderebbe.
 */
class LangFilesTest {

    private static final String EN_US = "/assets/redstone_exoframes/lang/en_us.json";

    /** Una riga del file di lingua. */
    private record Entry(String key, String value) {
    }

    private static List<Entry> english;

    @BeforeAll
    static void load() throws IOException {
        english = read(EN_US);
    }

    /** Le righe del file nell'ordine in cui sono scritte, ripetizioni comprese. */
    private static List<Entry> read(String resource) throws IOException {
        List<Entry> entries = new ArrayList<>();
        try (InputStream in = LangFilesTest.class.getResourceAsStream(resource)) {
            assertNotNull(in, resource);
            try (JsonReader reader = new JsonReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
                reader.beginObject();
                while (reader.hasNext()) {
                    String key = reader.nextName();
                    entries.add(new Entry(key, reader.nextString()));
                }
                reader.endObject();
            }
        }
        assertFalse(entries.isEmpty(), resource + " has no keys");
        return entries;
    }

    @Test
    void noKeyIsWrittenTwice() {
        assertNoRepeatedKey(EN_US, english);
    }

    private static void assertNoRepeatedKey(String resource, List<Entry> entries) {
        Set<String> seen = new HashSet<>();
        for (Entry entry : entries) {
            assertTrue(seen.add(entry.key()), "key '" + entry.key() + "' is written twice in " + resource);
        }
    }

    @Test
    void noValueIsEmpty() {
        assertNoEmptyValue(EN_US, english);
    }

    private static void assertNoEmptyValue(String resource, List<Entry> entries) {
        for (Entry entry : entries) {
            assertFalse(entry.value().isBlank(), "key '" + entry.key() + "' has an empty value in " + resource);
        }
    }
}
