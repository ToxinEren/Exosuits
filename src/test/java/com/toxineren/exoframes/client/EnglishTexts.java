package com.toxineren.exoframes.client;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.toxineren.exoframes.client.StationPaintRules.Line;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

/**
 * Le scritte della schermata della stazione come le mostra un client in inglese, e quanto sono larghe nel font del
 * gioco: per i JUnit delle sue regole.
 */
final class EnglishTexts {
    /** Il file di lingua della mod. */
    private static final JsonObject EN_US = load();

    private EnglishTexts() {
    }

    private static JsonObject load() {
        try (InputStream in = EnglishTexts.class.getResourceAsStream(
                "/assets/redstone_exoframes/lang/en_us.json")) {
            assertNotNull(in, "en_us.json");
            return JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** La riga come la scrive un client in inglese. */
    static String english(Line line) {
        return String.format(text(line.key()), line.args().stream()
                .map(arg -> arg.translatable() ? text(arg.text()) : arg.text()).toArray());
    }

    /**
     * Il testo inglese di una chiave: quello del file della mod o, per il nome di una tinta, quello del gioco, cioe' il
     * suo nome con le iniziali maiuscole e "Dye".
     */
    static String text(String key) {
        if (key.startsWith("item.minecraft.") && key.endsWith("_dye")) {
            StringBuilder name = new StringBuilder();
            for (String word : key.substring("item.minecraft.".length()).split("_")) {
                name.append(name.isEmpty() ? "" : " ").append(Character.toUpperCase(word.charAt(0)))
                        .append(word.substring(1));
            }
            return name.toString();
        }
        assertTrue(EN_US.has(key), "en_us.json lacks " + key);
        return EN_US.get(key).getAsString();
    }

    /** La larghezza di un testo nel font del gioco, come la dice {@code Font.width}: gli avanzamenti sommati. */
    static int width(String text) {
        return text.chars().map(EnglishTexts::advance).sum();
    }

    /**
     * L'avanzamento di un carattere ASCII stampabile, o del segno per, nel font del gioco: le colonne del suo disegno
     * piu' una vuota, e 4 per lo spazio. Lo stesso su ogni versione.
     */
    private static int advance(int c) {
        if (c == '\u00D7') {
            return 6;
        }
        assertTrue(c >= 0x20 && c <= 0x7E, "not a printable ASCII character: " + c);
        if ("!',.:;i|".indexOf(c) >= 0) {
            return 2;
        }
        if ("`l".indexOf(c) >= 0) {
            return 3;
        }
        if (" \"()*I[]t{}".indexOf(c) >= 0) {
            return 4;
        }
        if ("<>fk".indexOf(c) >= 0) {
            return 5;
        }
        return "@~".indexOf(c) >= 0 ? 7 : 6;
    }
}
