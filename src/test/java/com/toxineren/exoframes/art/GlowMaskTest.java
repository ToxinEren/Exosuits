package com.toxineren.exoframes.art;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.fail;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * La maschera luminosa della tuta, generata da tools/art/build.py accanto all'atlante, contro l'atlante stesso. Il
 * renderer della tuta ridisegna il modello con la maschera, a luce piena e con il tipo di disegno della tuta, quindi
 * alla stessa profondita': dove la maschera e' accesa ridisegna sopra la tuta i colori dell'atlante, altrove non
 * disegna nulla (design M4 §16). Regge solo se la maschera ha la grandezza dell'atlante, una trasparenza 0 o 255 e,
 * nei texel accesi, i colori dell'atlante: queste prove tengono ferme le tre proprieta'. Il percorso della maschera e'
 * un contratto fra il generatore e il renderer, provato nel client vero.
 */
class GlowMaskTest {

    private static final String ATLAS = "/assets/redstone_exoframes/textures/entity/exoframe.png";
    private static final String MASK = "/assets/redstone_exoframes/textures/entity/exoframe_glowmask.png";

    private static BufferedImage atlas;
    private static BufferedImage mask;

    @BeforeAll
    static void load() throws IOException {
        atlas = read(ATLAS);
        mask = read(MASK);
    }

    @Test
    void maskHasTheAtlasSize() {
        assertEquals(atlas.getWidth(), mask.getWidth(), "mask width (the atlas is " + atlas.getWidth() + " wide)");
        assertEquals(atlas.getHeight(), mask.getHeight(), "mask height (the atlas is " + atlas.getHeight() + " high)");
    }

    @Test
    void maskAlphaIsZeroOrOpaque() {
        for (int v = 0; v < mask.getHeight(); v++) {
            for (int u = 0; u < mask.getWidth(); u++) {
                int alpha = mask.getRGB(u, v) >>> 24;
                if (alpha != 0 && alpha != 255) {
                    fail("mask texel at u=" + u + ", v=" + v + " has alpha " + alpha + ", neither 0 nor 255");
                }
            }
        }
    }

    @Test
    void litTexelsCopyTheOpaqueAtlas() {
        int width = Math.min(mask.getWidth(), atlas.getWidth());
        int height = Math.min(mask.getHeight(), atlas.getHeight());
        for (int v = 0; v < height; v++) {
            for (int u = 0; u < width; u++) {
                int lit = mask.getRGB(u, v);
                int under = atlas.getRGB(u, v);
                // un texel acceso (alfa 255) uguale in tutti e quattro i canali: atlante opaco, stesso RGB
                if (lit >>> 24 == 255 && lit != under) {
                    fail(String.format("mask texel at u=%d, v=%d is lit with RGB %06X, but the atlas has ARGB %08X"
                            + " there (lit texels must copy an opaque atlas texel)", u, v, lit & 0xFFFFFF, under));
                }
            }
        }
    }

    @Test
    void maskLightsSomeTexels() {
        for (int v = 0; v < mask.getHeight(); v++) {
            for (int u = 0; u < mask.getWidth(); u++) {
                if (mask.getRGB(u, v) >>> 24 == 255) {
                    return;
                }
            }
        }
        fail("the mask lights no texel: every alpha is 0");
    }

    private static BufferedImage read(String path) throws IOException {
        try (InputStream in = GlowMaskTest.class.getResourceAsStream(path)) {
            assertNotNull(in, "missing resource: " + path + " (regenerate with python3 tools/art/build.py)");
            BufferedImage image = ImageIO.read(in);
            assertNotNull(image, "unreadable image: " + path);
            return image;
        }
    }
}
