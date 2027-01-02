package com.toxineren.exoframes.art;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * Le maschere luminose della tuta contro i loro atlanti: quella del telaio di oggi, generata da tools/art/build.py,
 * quella del pesante, generata da tools/art/heavy.py (design exoframe pesante §14.5), e quelle dei moduli dell'uno e
 * dell'altro (design moduli §15.5). Il renderer della tuta ridisegna il modello con la maschera della sua corporatura,
 * a luce piena e con il tipo di disegno della tuta, quindi alla stessa profondita': dove la maschera e' accesa
 * ridisegna sopra la tuta i colori dell'atlante, altrove non disegna nulla (design M4 §16); quello dei moduli fa lo
 * stesso. Regge solo se la maschera ha la grandezza dell'atlante, una trasparenza 0 o 255 e, nei texel accesi, i colori
 * dell'atlante: queste prove tengono ferme le tre proprieta' per le quattro coppie, ciascuna nominata nei messaggi dal
 * percorso della sua maschera. Altre due guardano i texel che la maschera lascia spenti: quelli delle zone che si
 * dipingono, che nel telaio di oggi devono esserlo tutti, e quelli dell'elmo, che non devono sembrare accesi. Il
 * percorso della maschera e' un contratto fra il generatore e il renderer, provato nel client vero.
 */
class GlowMaskTest {

    private static final String ENTITY_TEXTURES = "/assets/redstone_exoframes/textures/entity/";
    private static final String GEOMETRIES = "/assets/redstone_exoframes/geo/";

    /** Le coppie lette: quella del telaio di oggi, quella del pesante, poi quelle dei moduli dell'uno e dell'altro. */
    private static final List<Pair> PAIRS = new ArrayList<>();

    @BeforeAll
    static void load() throws IOException {
        PAIRS.add(pair("exoframe", "python3 tools/art/build.py"));
        PAIRS.add(pair("exoframe_heavy",
                "python3 -I tools/art/heavy.py --out src/main/resources/assets/redstone_exoframes"));
        PAIRS.add(modules("exoframe_modules"));
        PAIRS.add(modules("exoframe_heavy_modules"));
    }

    @Test
    void maskHasTheAtlasSize() {
        for (Pair pair : PAIRS) {
            assertEquals(pair.atlas().getWidth(), pair.mask().getWidth(),
                    pair.path() + " width (the atlas is " + pair.atlas().getWidth() + " wide)");
            assertEquals(pair.atlas().getHeight(), pair.mask().getHeight(),
                    pair.path() + " height (the atlas is " + pair.atlas().getHeight() + " high)");
        }
    }

    @Test
    void maskAlphaIsZeroOrOpaque() {
        for (Pair pair : PAIRS) {
            BufferedImage mask = pair.mask();
            for (int v = 0; v < mask.getHeight(); v++) {
                for (int u = 0; u < mask.getWidth(); u++) {
                    int alpha = mask.getRGB(u, v) >>> 24;
                    if (alpha != 0 && alpha != 255) {
                        fail(pair.path() + " texel at u=" + u + ", v=" + v + " has alpha " + alpha
                                + ", neither 0 nor 255");
                    }
                }
            }
        }
    }

    @Test
    void litTexelsCopyTheOpaqueAtlas() {
        for (Pair pair : PAIRS) {
            BufferedImage atlas = pair.atlas();
            BufferedImage mask = pair.mask();
            int width = Math.min(mask.getWidth(), atlas.getWidth());
            int height = Math.min(mask.getHeight(), atlas.getHeight());
            for (int v = 0; v < height; v++) {
                for (int u = 0; u < width; u++) {
                    int lit = mask.getRGB(u, v);
                    int under = atlas.getRGB(u, v);
                    // un texel acceso (alfa 255) uguale in tutti e quattro i canali: atlante opaco, stesso RGB
                    if (lit >>> 24 == 255 && lit != under) {
                        fail(String.format("%s texel at u=%d, v=%d is lit with RGB %06X, but the atlas has ARGB %08X"
                                + " there (lit texels must copy an opaque atlas texel)", pair.path(), u, v,
                                lit & 0xFFFFFF, under));
                    }
                }
            }
        }
    }

    @Test
    void maskLightsSomeTexels() {
        for (Pair pair : PAIRS) {
            assertTrue(lightsSomeTexel(pair.mask()), pair.path() + " lights no texel: every alpha is 0");
        }
    }

    /**
     * Sul telaio di oggi nessuna luce sta su una zona che si dipinge, la primaria e la secondaria di ogni pezzo in ogni
     * stato (design M4 §5.9): li' la maschera ridisegnerebbe sopra la vernice il grigio dell'atlante. Per il pesante lo
     * dice {@link HeavyGeometryTest}.
     */
    @Test
    void noLitTexelOnPaintedZonesOfTodaysFrame() throws IOException {
        Pair today = PAIRS.get(0);
        Set<String> lit = new LinkedHashSet<>();
        for (int[] patch : patches(GEOMETRIES + "exoframe.geo.json", "python3 tools/art/build.py",
                bone -> bone.matches("piece.*_p[12]"))) {
            for (int v = patch[1]; v < patch[3]; v++) {
                for (int u = patch[0]; u < patch[2]; u++) {
                    if (today.mask().getRGB(u, v) >>> 24 != 0) {
                        lit.add("(" + u + ", " + v + ")");
                    }
                }
            }
        }
        assertEquals(Set.of(), lit, "texels (u, v) of a painted zone that " + today.path() + " lights");
    }

    /**
     * Un occhio rotto non sembra acceso (design exoframe pesante §14.4). Non sta nella maschera, quindi con la cella
     * vuota non si spegne insieme agli altri: di un rosso vivo brillerebbe piu' di quelli sani. Nessun texel dell'elmo
     * fuori dalla maschera e' rosso per la regola della misura {@code luci} (tools/client/arm_measure.sh).
     */
    @Test
    void brokenEyesAreNotRed() {
        for (Pair pair : PAIRS) {
            Set<String> red = new LinkedHashSet<>();
            for (int[] patch : pair.helmet()) {
                for (int v = patch[1]; v < patch[3]; v++) {
                    for (int u = patch[0]; u < patch[2]; u++) {
                        if (pair.mask().getRGB(u, v) >>> 24 == 0 && looksLit(pair.atlas().getRGB(u, v))) {
                            red.add("(" + u + ", " + v + ")");
                        }
                    }
                }
            }
            assertEquals(Set.of(), red, "red texels (u, v) of the helmet that " + pair.path() + " does not light");
        }
    }

    /** La regola di {@code luci}: il rosso oltre 0,2, il verde e il blu sotto 0,45 volte il rosso. */
    private static boolean looksLit(int rgb) {
        int red = rgb >> 16 & 0xFF;
        return red > 0.2 * 255 && (rgb >> 8 & 0xFF) < 0.45 * red && (rgb & 0xFF) < 0.45 * red;
    }

    /** Vero se la maschera accende almeno un texel (alfa 255). */
    private static boolean lightsSomeTexel(BufferedImage mask) {
        for (int v = 0; v < mask.getHeight(); v++) {
            for (int u = 0; u < mask.getWidth(); u++) {
                if (mask.getRGB(u, v) >>> 24 == 255) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * L'atlante {@code <name>.png} e la sua maschera {@code <name>_glowmask.png}, fra le texture delle entita', con le
     * toppe che la geometria {@code <name>.geo.json} da' all'elmo.
     */
    private static Pair pair(String name, String regenerate) throws IOException {
        String mask = ENTITY_TEXTURES + name + "_glowmask.png";
        return new Pair(mask, read(ENTITY_TEXTURES + name + ".png", regenerate), read(mask, regenerate),
                patches(GEOMETRIES + name + ".geo.json", regenerate, bone -> bone.startsWith("pieceHelmet_")));
    }

    /** La stessa coppia per i moduli, che non hanno un elmo. */
    private static Pair modules(String name) throws IOException {
        String regenerate = "the generator of the module graphics";
        String mask = ENTITY_TEXTURES + name + "_glowmask.png";
        return new Pair(mask, read(ENTITY_TEXTURES + name + ".png", regenerate), read(mask, regenerate), List.of());
    }

    /** Le toppe delle facce delle ossa scelte per nome, ciascuna come {u0, v0, u1, v1} in texel. */
    private static List<int[]> patches(String path, String regenerate, Predicate<String> bones) throws IOException {
        List<int[]> patches = new ArrayList<>();
        try (InputStream in = GlowMaskTest.class.getResourceAsStream(path)) {
            assertNotNull(in, "missing resource: " + path + " (regenerate with " + regenerate + ")");
            JsonObject geometry = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8))
                    .getAsJsonObject().getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
            for (JsonElement element : geometry.getAsJsonArray("bones")) {
                JsonObject bone = element.getAsJsonObject();
                if (!bones.test(bone.get("name").getAsString()) || !bone.has("cubes")) {
                    continue;
                }
                for (JsonElement cube : bone.getAsJsonArray("cubes")) {
                    for (JsonElement face : cube.getAsJsonObject().getAsJsonObject("uv").asMap().values()) {
                        int u = texels(face.getAsJsonObject(), "uv", 0);
                        int v = texels(face.getAsJsonObject(), "uv", 1);
                        int width = texels(face.getAsJsonObject(), "uv_size", 0);
                        int height = texels(face.getAsJsonObject(), "uv_size", 1);
                        patches.add(new int[] {Math.min(u, u + width), Math.min(v, v + height),
                            Math.max(u, u + width), Math.max(v, v + height)});
                    }
                }
            }
        }
        assertFalse(patches.isEmpty(), "no face of the chosen bones in " + path);
        return patches;
    }

    /** Una misura della UV di una faccia, che deve essere un numero intero di texel. */
    private static int texels(JsonObject face, String key, int index) {
        return face.getAsJsonArray(key).get(index).getAsBigDecimal().intValueExact();
    }

    private static BufferedImage read(String path, String regenerate) throws IOException {
        try (InputStream in = GlowMaskTest.class.getResourceAsStream(path)) {
            assertNotNull(in, "missing resource: " + path + " (regenerate with " + regenerate + ")");
            BufferedImage image = ImageIO.read(in);
            assertNotNull(image, "unreadable image: " + path);
            return image;
        }
    }

    /** Una coppia letta: il percorso della maschera, per i messaggi, l'atlante, la maschera e le toppe dell'elmo. */
    private record Pair(String path, BufferedImage atlas, BufferedImage mask, List<int[]> helmet) {
    }
}
