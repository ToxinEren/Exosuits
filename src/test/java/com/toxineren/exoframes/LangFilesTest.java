package com.toxineren.exoframes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.stream.JsonReader;
import com.toxineren.exoframes.command.ExoframeCommand;
import com.toxineren.exoframes.core.module.ModuleType;
import com.toxineren.exoframes.core.station.BuildCosts;
import com.toxineren.exoframes.frame.EntryHints;
import com.toxineren.exoframes.frame.FrameInteractions;
import com.toxineren.exoframes.frame.ModuleToggle;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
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

    /**
     * I testi dei moduli ci sono tutti: una chiave che manca il gioco la scriverebbe com'e'. Ogni modulo che si
     * costruisce e' un oggetto, con il nome e due righe di suggerimento, dove va e che cosa fa (design moduli §6), e
     * quella del visore lascia il posto al nome del suo tasto; poi il messaggio del clic con un modulo in mano, il
     * tasto del visore con la risposta a chi non ne ha uno e la riga all'ingresso che lo nomina per quarto (§8), e le
     * risposte del comando di prova (§16).
     */
    @Test
    void theTextsOfTheModulesAreAllThere() {
        List<String> wanted = new ArrayList<>(List.of(FrameInteractions.MODULE_AT_STATION,
                ExoframeCommand.MODULE_ADDED, ExoframeCommand.MODULE_REMOVED, ExoframeCommand.MODULE_NO_PIECE,
                ExoframeCommand.MODULE_NOT_FITTED, "key.redstone_exoframes.night_visor", ModuleToggle.NO_NIGHT_VISOR,
                EntryHints.KEYS_HINT_VISOR));
        for (ModuleType type : ModuleType.values()) {
            String id = BuildCosts.keyOf(type);
            if (BuildCosts.standard(id).isPresent()) {
                wanted.add("item.redstone_exoframes." + id);
                wanted.add("tooltip.redstone_exoframes." + id + ".where");
                wanted.add("tooltip.redstone_exoframes." + id + ".what");
            }
        }
        Map<String, String> texts = english.stream()
                .collect(Collectors.toMap(Entry::key, Entry::value, (first, second) -> first));
        for (String key : wanted) {
            assertTrue(texts.containsKey(key), "key '" + key + "' is missing in " + EN_US);
        }
        String visor = texts.get("tooltip.redstone_exoframes.module_night_vision.what");
        assertTrue(visor.contains("%s"), "'" + visor + "' has no room for the key of the visor");
        String hint = texts.get(EntryHints.KEYS_HINT_VISOR);
        assertEquals(4, hint.split("%s", -1).length - 1, "the keys named by '" + hint + "'");
    }
}
