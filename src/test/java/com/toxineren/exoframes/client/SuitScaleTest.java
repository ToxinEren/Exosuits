package com.toxineren.exoframes.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

/** Scala della tuta e sollevamento del pilota (design, par. 4.7; per il pesante design exoframe pesante §3.1). */
class SuitScaleTest {

    /** La geometria generata della tuta. */
    private static final String GEO = "/assets/redstone_exoframes/geo/exoframe.geo.json";

    /** Il generatore della grafica, che ha la sua copia della scala. */
    private static final String ART_GENERATOR = "tools/art/exo.py";

    /** I controlli del generatore del pesante, che hanno la loro copia della scala e del sollevamento. */
    private static final String HEAVY_ART_CHECKS = "tools/art/heavy_design/checks.py";

    @Test
    void raiseAlignsTheHeadPivots() {
        // Il perno di testa e busto (y = 24 px) della tuta in scala attorno ai piedi finisce a 24 * S: il pilota
        // sollevato di PILOT_RAISE_PX ci arriva con il proprio.
        assertEquals(24f * SuitScale.S, 24f + SuitScale.PILOT_RAISE_PX, 1e-4);
    }

    @Test
    void raiseIsFifteenPointSixPixels() {
        assertEquals(15.6f, SuitScale.PILOT_RAISE_PX, 1e-4);
    }

    /**
     * Nel pesante il pilota sta con i piedi al bacino della tuta, nell'abitacolo: il sollevamento e' 12 volte la scala,
     * 36 px, e non i 24 (S - 1) = 48 px che allineano i perni della testa come nel telaio di oggi, con cui il pilota
     * toccherebbe il modello da fermo (design exoframe pesante §3.1).
     */
    @Test
    void heavyRaiseIsTwelveTimesTheScaleNotTheHeadAlignment() {
        BuildLook heavy = BuildLook.HEAVY;
        float headAlignment = 24f * (heavy.scale() - 1f);

        assertEquals(36f, heavy.pilotRaisePx());
        assertEquals(12f * heavy.scale(), heavy.pilotRaisePx());
        assertEquals(48f, headAlignment);
        assertNotEquals(headAlignment, heavy.pilotRaisePx(), "the heavy raise is not the head alignment");
    }

    @Test
    void suitArmPivotOffsetMatchesTheScale() {
        // Perno del braccio destro nelle coordinate del modello armatura (piedi a y = 0, y verso l'alto).
        float pivotX = -5f;
        float pivotY = 22f;
        // La tuta e' scalata di S attorno ai piedi e poi abbassata del sollevamento (SuitLayer), perche' il disegno
        // del giocatore e' gia' sollevato; il pilota resta con il perno dov'e'.
        float suitX = pivotX * SuitScale.S;
        float suitY = pivotY * SuitScale.S - SuitScale.PILOT_RAISE_PX;
        // Differenza in pixel del modello, con y verso il basso come nello spazio del modello del giocatore.
        float dx = suitX - pivotX;
        float dyDown = -(suitY - pivotY);
        assertEquals(-3.25f, dx, 1e-4);
        assertEquals(1.3f, dyDown, 1e-4);
        // Gli stessi numeri che PilotPose usa per portare l'oggetto impugnato sul perno del braccio della tuta.
        assertEquals(dx, PilotPose.handShiftPx(pivotX, 24f - pivotY, 0f).x(), 1e-4);
        assertEquals(dyDown, PilotPose.handShiftPx(pivotX, 24f - pivotY, 0f).y(), 1e-4);
    }

    /**
     * Richiesta del proprietario: la tuta e' alta almeno 3 blocchi, gia' il telaio nudo (ossa frame* della geometria
     * generata). Nel gioco si disegna scalata di S attorno ai piedi, e un blocco vale 16 / 0,9375 pixel del modello.
     */
    @Test
    void bareFrameIsAtLeastThreeBlocksTall() throws IOException {
        double top = 0;
        try (InputStream in = SuitScaleTest.class.getResourceAsStream(GEO)) {
            assertNotNull(in, "risorsa assente: " + GEO);
            try (Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                JsonObject geometry = JsonParser.parseReader(reader).getAsJsonObject()
                        .getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
                for (JsonElement element : geometry.getAsJsonArray("bones")) {
                    JsonObject bone = element.getAsJsonObject();
                    if (!bone.get("name").getAsString().startsWith("frame") || !bone.has("cubes")) {
                        continue;
                    }
                    for (JsonElement cube : bone.getAsJsonArray("cubes")) {
                        JsonObject c = cube.getAsJsonObject();
                        top = Math.max(top, c.getAsJsonArray("origin").get(1).getAsDouble()
                                + c.getAsJsonArray("size").get(1).getAsDouble());
                    }
                }
            }
        }
        double blocks = top * SuitScale.S * 0.9375 / 16;
        assertTrue(blocks >= 3, "telaio nudo alto " + blocks + " blocchi (" + top + " px non scalati)");
    }

    /**
     * Il generatore della grafica (tools/art/exo.py) controlla le distanze dal pilota con la stessa scala con cui il
     * gioco disegna la tuta: se una cambia, l'altra deve seguirla.
     */
    @Test
    void matchesTheArtGenerator() throws IOException {
        assertEquals(constantIn(ART_GENERATOR, "SUIT_SCALE"), SuitScale.S, 0f);
    }

    /**
     * Lo stesso per il pesante (design exoframe pesante §14.7): i controlli del suo generatore mettono il pilota
     * nell'abitacolo con la scala e il sollevamento con cui il gioco disegna la tuta e il pilota.
     */
    @Test
    void heavyMatchesTheArtGenerator() throws IOException {
        BuildLook heavy = BuildLook.HEAVY;

        assertEquals(constantIn(HEAVY_ART_CHECKS, "SUIT_SCALE"), heavy.scale(), 0f, "scale of the heavy suit");
        assertEquals(constantIn(HEAVY_ART_CHECKS, "PILOT_LIFT_PX"), heavy.pilotRaisePx(), 0f, "raise of its pilot");
    }

    /** Il numero di una costante di uno script, scritta da sola sulla sua riga: "NOME = numero". */
    private static float constantIn(String script, String name) throws IOException {
        String text = Files.readString(findInRepository(script), StandardCharsets.UTF_8);
        Matcher m = Pattern.compile("(?m)^" + name + " = ([0-9]+(?:\\.[0-9]+)?)$").matcher(text);
        assertTrue(m.find(), name + " not found in " + script);
        return Float.parseFloat(m.group(1));
    }

    /** Un file del repository, cercato risalendo dalla cartella di lavoro (i test girano in versions/<variante>). */
    private static Path findInRepository(String relative) {
        Path dir = Path.of(System.getProperty("user.dir")).toAbsolutePath();
        while (dir != null) {
            Path candidate = dir.resolve(relative);
            if (Files.isRegularFile(candidate)) {
                return candidate;
            }
            dir = dir.getParent();
        }
        return fail(relative + " non trovato risalendo da " + System.getProperty("user.dir"));
    }
}
