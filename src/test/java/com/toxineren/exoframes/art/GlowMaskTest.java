package com.toxineren.exoframes.art;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * Le maschere luminose della tuta contro i loro atlanti: quella del telaio di oggi, generata da tools/art/build.py, e
 * quella del segnaposto del pesante, generata da tools/art/heavy_placeholder.py (design exoframe pesante §4.5). Il
 * renderer della tuta ridisegna il modello con la maschera della sua corporatura, a luce piena e con il tipo di
 * disegno della tuta, quindi alla stessa profondita': dove la maschera e' accesa ridisegna sopra la tuta i colori
 * dell'atlante, altrove non disegna nulla (design M4 §16). Regge solo se la maschera ha la grandezza dell'atlante, una
 * trasparenza 0 o 255 e, nei texel accesi, i colori dell'atlante: queste prove tengono ferme le tre proprieta' per le
 * due coppie, ciascuna nominata nei messaggi dal percorso della sua maschera. Il percorso della maschera e' un
 * contratto fra il generatore e il renderer, provato nel client vero.
 */
class GlowMaskTest {

    private static final String ENTITY_TEXTURES = "/assets/redstone_exoframes/textures/entity/";

    /** Le coppie lette: quella del telaio di oggi, poi quella del pesante. */
    private static final List<Pair> PAIRS = new ArrayList<>();

    @BeforeAll
    static void load() throws IOException {
        PAIRS.add(pair("exoframe", "python3 tools/art/build.py"));
        PAIRS.add(pair("exoframe_heavy", "python3 -I tools/art/heavy_placeholder.py"));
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

    /** L'atlante {@code <name>.png} e la sua maschera {@code <name>_glowmask.png}, fra le texture delle entita'. */
    private static Pair pair(String name, String regenerate) throws IOException {
        String mask = ENTITY_TEXTURES + name + "_glowmask.png";
        return new Pair(mask, read(ENTITY_TEXTURES + name + ".png", regenerate), read(mask, regenerate));
    }

    private static BufferedImage read(String path, String regenerate) throws IOException {
        try (InputStream in = GlowMaskTest.class.getResourceAsStream(path)) {
            assertNotNull(in, "missing resource: " + path + " (regenerate with " + regenerate + ")");
            BufferedImage image = ImageIO.read(in);
            assertNotNull(image, "unreadable image: " + path);
            return image;
        }
    }

    /** Una coppia letta: il percorso della maschera, per i messaggi, l'atlante e la maschera. */
    private record Pair(String path, BufferedImage atlas, BufferedImage mask) {
    }
}
