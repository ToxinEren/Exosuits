package com.toxineren.exoframes.art;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * Le regole del segnaposto del pesante (design exoframe pesante §4.5), che valgono finche' la grafica vera non lo
 * sostituisce (design exoframe pesante §6.3). Legge dalle risorse della mod la geometria
 * {@code geo/exoframe_heavy.geo.json}, l'atlante e la maschera, scritti da tools/art/heavy_placeholder.py. Le ossa
 * sono quelle della mod, perche' il renderer le cerca per nome e le mette sui perni del modello armatura; ogni osso sta
 * nel suo ingombro e ne tocca i sei lati, cosi' grandezza, ritaglio dell'anteprima e culling sono quelli veri, salvo le
 * facce di {@code p2} che starebbero sullo stesso piano di quelle di un altro osso disegnato insieme, che rientrano di
 * 0,05 px; i quattro stati di un pezzo hanno gli stessi cubi e il lato sinistro e' lo specchio del destro; la cella e'
 * accesa e si vede da dietro.
 */
class HeavyPlaceholderGeometryTest {

    private static final String GEO = "/assets/redstone_exoframes/geo/exoframe_heavy.geo.json";
    private static final String MOD_GEO = "/assets/redstone_exoframes/geo/exoframe.geo.json";
    private static final String ATLAS = "/assets/redstone_exoframes/textures/entity/exoframe_heavy.png";
    private static final String MASK = "/assets/redstone_exoframes/textures/entity/exoframe_heavy_glowmask.png";
    private static final String REGENERATE = "python3 -I tools/art/heavy_placeholder.py";

    /** Tolleranza sulle coordinate, che il file scrive con al piu' quattro decimali. */
    private static final double EPS = 1e-9;

    /** Lato dell'atlante, in texel. */
    private static final int ATLAS_SIZE = 1024;

    /**
     * Gli ingombri della tabella di design exoframe pesante §4.5, in pixel del modello e coordinate del file: osso (con
     * {@code _s*_} per i quattro stati di un pezzo) -> {x0, y0, z0, x1, y1, z1}. Il lato sinistro e' lo specchio in x
     * del destro; un ingombro null e' un osso senza cubi.
     */
    private static final Map<String, double[]> ENVELOPES = new LinkedHashMap<>();

    static {
        ENVELOPES.put("frameHead", new double[] {-1.25, 23.5, -2, 1.25, 26.75, 0.25});
        ENVELOPES.put("frameBody", new double[] {-5.25, 13.5, -4, 5.25, 26, 4.75});
        ENVELOPES.put("frameRightArm", new double[] {-9.5, 10.75, -3.625, -3.547, 23.5, 2.75});
        ENVELOPES.put("frameRightLeg", new double[] {-6.25, 0, -3.5, -0.75, 15, 2});
        ENVELOPES.put("pieceHelmet_s*_p1", new double[] {-1.75, 24.25, -3, 1.75, 28, 1});
        ENVELOPES.put("pieceHelmet_s*_p2", new double[] {-1.5, 24.25, -2.5, 1.5, 27.75, 0.5});
        ENVELOPES.put("pieceHelmet_s*_n", new double[] {-1.5, 25.25, -2.25, 1.5, 26, -2});
        ENVELOPES.put("pieceTorso_s*_p1", new double[] {-4.5, 13, -5, 4.5, 24, 4.25});
        ENVELOPES.put("pieceTorso_s*_p2", new double[] {-6.75, 15, -5, 6.75, 25.311, 4.75});
        ENVELOPES.put("pieceTorso_s*_n", new double[] {-2, 24, -3, 2, 24.25, 1.25});
        ENVELOPES.put("pieceRightArm_s*_p1", new double[] {-8.5, 14.25, -2.5, -4.75, 23.25, 2.5});
        ENVELOPES.put("pieceRightArm_s*_p2", new double[] {-9.5, 12.75, -2.25, -5, 20, 2.25});
        ENVELOPES.put("pieceRightArm_s*_n", new double[] {-9.5, 14.75, -2.75, -7, 15.5, -1.75});
        ENVELOPES.put("pieceRightLeg_s*_p1", new double[] {-5.5, 1.25, -3.25, -1, 15, 2.25});
        ENVELOPES.put("pieceRightLeg_s*_p2", new double[] {-5.25, 0, -5, -1.25, 9.862, 3.75});
        ENVELOPES.put("pieceRightLeg_s*_n", null);
        ENVELOPES.put("pieceTorso_decal", new double[] {-2.5, 20.25, -5.25, -0.5, 22.25, -5});
        ENVELOPES.put("pieceLeftArm_decal", new double[] {8, 20.25, -1.5, 8.25, 22.5, 0.75});
    }

    /** I nomi dei sei lati di un ingombro, nell'ordine di {x0, y0, z0, x1, y1, z1}. */
    private static final List<String> SIDES = List.of("x min", "y min", "z min", "x max", "y max", "z max");

    /**
     * L'eccezione alla regola dei sei lati (design exoframe pesante §4.5): le facce di {@code p2} che starebbero sullo
     * stesso piano di quelle di un altro osso disegnato insieme, e che nel client vero si vedrebbero a strisce,
     * rientrano di {@link #COPLANAR_INSET} px nel loro ingombro. Sono il davanti del torso (z -5, con p1), il dietro
     * del torso (z 4,75, con frameBody), il fianco esterno del braccio (x -9,5, con il telaio del braccio) e la suola
     * della gamba (y 0, con il telaio della gamba): riga degli ingombri -> lati, come in {@link #SIDES}, in ogni stato
     * del pezzo; a sinistra lo specchio in x.
     */
    private static final Map<String, List<String>> COPLANAR_FACES = Map.of(
            "pieceTorso_s*_p2", List.of("z min", "z max"),
            "pieceRightArm_s*_p2", List.of("x min"),
            "pieceRightLeg_s*_p2", List.of("y min"));

    /** Quanto rientra, in pixel del modello, ogni faccia di {@link #COPLANAR_FACES}. */
    private static final double COPLANAR_INSET = 0.05;

    /** Il cubo della cella in {@code frameBody} (design exoframe pesante §4.4, §4.5), {x0, y0, z0, x1, y1, z1}. */
    private static final double[] CELL = {-1.75, 17.5, 2.75, 1.75, 19, 3};

    /** La faccia sud (dietro) della cella nell'atlante: u, v, larghezza, altezza in texel. */
    private static final List<Integer> CELL_FACE = List.of(357, 25, 14, 6);

    /** Dietro la cella, fino oltre la schiena: vuoto, perche' la cella si veda da dietro. */
    private static final double[] BEHIND_CELL = {-1.75, 17.5, 3, 1.75, 19, 10};

    /** Osso del primo stato di un pezzo: piece<Slot>_s0_<zona>. */
    private static final Pattern FIRST_STATE = Pattern.compile("piece([A-Za-z]+)_s0_(p1|p2|n)");

    private static JsonObject description;
    private static final List<JsonObject> HEAVY_BONES = new ArrayList<>();
    private static final Map<String, JsonObject> BONES = new LinkedHashMap<>();
    private static final List<JsonObject> MOD_BONES = new ArrayList<>();

    @BeforeAll
    static void load() throws IOException {
        JsonObject geometry = geometry(GEO, REGENERATE);
        description = geometry.getAsJsonObject("description");
        assertEquals("geometry.exoframe_heavy", description.get("identifier").getAsString(), "identifier");
        for (JsonElement element : geometry.getAsJsonArray("bones")) {
            JsonObject bone = element.getAsJsonObject();
            HEAVY_BONES.add(bone);
            assertNull(BONES.put(bone.get("name").getAsString(), bone), "duplicate bone " + bone.get("name"));
        }
        for (JsonElement element : geometry(MOD_GEO, "python3 tools/art/build.py").getAsJsonArray("bones")) {
            MOD_BONES.add(element.getAsJsonObject());
        }
    }

    /** Le 86 ossa della mod, con i nomi, i genitori, i perni e l'ordine della geometria del telaio di oggi. */
    @Test
    void bonesAreTheModsWithTheirPivotsAndNoRotation() {
        assertEquals(86, MOD_BONES.size(), "bones in " + MOD_GEO);
        assertEquals(outline(MOD_BONES), outline(HEAVY_BONES),
                "bones of the placeholder: names, parents, pivots, order");
        for (JsonObject bone : HEAVY_BONES) {
            String name = bone.get("name").getAsString();
            assertFalse(bone.has("rotation"), "rotated bone " + name);
            for (JsonObject cube : cubes(bone)) {
                assertFalse(cube.has("rotation"), "rotated cube in " + name + ": " + cube);
            }
        }
    }

    @Test
    void atlasIs1024AndEveryUvStaysInside() throws IOException {
        assertEquals(ATLAS_SIZE, description.get("texture_width").getAsInt(), "texture_width");
        assertEquals(ATLAS_SIZE, description.get("texture_height").getAsInt(), "texture_height");
        BufferedImage atlas = image(ATLAS);
        assertEquals(ATLAS_SIZE, atlas.getWidth(), "atlas width");
        assertEquals(ATLAS_SIZE, atlas.getHeight(), "atlas height");
        int faces = 0;
        for (JsonObject bone : HEAVY_BONES) {
            String name = bone.get("name").getAsString();
            for (JsonObject cube : cubes(bone)) {
                JsonObject uv = cube.getAsJsonObject("uv");
                assertNotNull(uv, "cube without per-face UV in " + name + ": " + cube);
                for (Map.Entry<String, JsonElement> face : uv.entrySet()) {
                    JsonObject rect = face.getValue().getAsJsonObject();
                    double u0 = rect.getAsJsonArray("uv").get(0).getAsDouble();
                    double v0 = rect.getAsJsonArray("uv").get(1).getAsDouble();
                    double u1 = u0 + rect.getAsJsonArray("uv_size").get(0).getAsDouble();
                    double v1 = v0 + rect.getAsJsonArray("uv_size").get(1).getAsDouble();
                    String where = name + " " + face.getKey() + " " + rect;
                    assertTrue(Math.min(u0, u1) >= 0 && Math.max(u0, u1) <= ATLAS_SIZE,
                            "u outside the atlas: " + where);
                    assertTrue(Math.min(v0, v1) >= 0 && Math.max(v0, v1) <= ATLAS_SIZE,
                            "v outside the atlas: " + where);
                    faces++;
                }
            }
        }
        assertTrue(faces > 0, "no face has a UV");
    }

    /** I cubi degli stati 1, 2 e 3 di ogni pezzo e zona sono quelli dello stato 0, nello stesso ordine. */
    @Test
    void stateCopiesShareGeometry() {
        int copies = 0;
        for (Map.Entry<String, JsonObject> entry : BONES.entrySet()) {
            Matcher m = FIRST_STATE.matcher(entry.getKey());
            if (!m.matches()) {
                continue;
            }
            JsonArray first = cubeArray(entry.getValue());
            for (int state = 1; state < 4; state++) {
                String name = "piece" + m.group(1) + "_s" + state + "_" + m.group(2);
                JsonObject bone = BONES.get(name);
                assertNotNull(bone, "missing bone " + name);
                assertEquals(first, cubeArray(bone), "cubes of " + name + " differ from state 0");
                copies++;
            }
        }
        assertEquals(6 * 3 * 3, copies, "state copies checked (six pieces, three zones, three states)");
    }

    /** I cubi di ogni osso sinistro sono quelli del destro con x -> -x, a meno dell'ordine. */
    @Test
    void leftAndRightAreMirrored() {
        int pairs = 0;
        for (Map.Entry<String, JsonObject> entry : BONES.entrySet()) {
            String right = entry.getKey();
            if (!right.contains("Right")) {
                continue;
            }
            String left = right.replace("Right", "Left");
            assertNotNull(BONES.get(left), "missing bone " + left);
            List<String> mirrored = new ArrayList<>();
            for (JsonObject cube : cubes(entry.getValue())) {
                double[] box = box(cube);
                mirrored.add(key(new double[] {-box[3], box[1], box[2], -box[0], box[4], box[5]}));
            }
            List<String> actual = new ArrayList<>();
            for (JsonObject cube : cubes(BONES.get(left))) {
                actual.add(key(box(cube)));
            }
            Collections.sort(mirrored);
            Collections.sort(actual);
            assertEquals(mirrored, actual, "cubes of " + left + " are not those of " + right + " mirrored in x");
            pairs++;
        }
        // armorRightArm, frameRightArm e dodici ossa del pezzo; lo stesso per la gamba
        assertEquals(28, pairs, "right bones checked");
    }

    /**
     * Ogni osso della tabella (e il suo specchio a sinistra) ha cubi solo dentro il suo ingombro, e insieme lo toccano
     * sui sei lati, salvo le facce di {@link #COPLANAR_FACES}, che ne rientrano di esattamente {@link #COPLANAR_INSET}
     * px; le ossa di primo livello e quelle senza ingombro non hanno cubi.
     */
    @Test
    void everyBoneStaysInsideItsEnvelopeAndTouchesIt() {
        for (Map.Entry<String, JsonObject> entry : BONES.entrySet()) {
            String name = entry.getKey();
            List<JsonObject> cubes = cubes(entry.getValue());
            if (name.startsWith("armor")) {
                assertTrue(cubes.isEmpty(), "top level bone " + name + " has cubes");
                continue;
            }
            double[] envelope = envelope(name);
            if (envelope == null) {
                assertTrue(cubes.isEmpty(), name + " has cubes, but no envelope");
                continue;
            }
            assertFalse(cubes.isEmpty(), name + " has no cubes");
            double[] reached = {Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE,
                    -Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
            for (JsonObject cube : cubes) {
                assertFalse(cube.has("inflate"), "inflated cube in " + name + ": " + cube);
                double[] box = box(cube);
                for (int axis = 0; axis < 3; axis++) {
                    assertTrue(box[axis] < box[axis + 3], "empty cube in " + name + ": " + cube);
                    assertTrue(box[axis] >= envelope[axis] - EPS && box[axis + 3] <= envelope[axis + 3] + EPS,
                            "cube outside the envelope of " + name + ": " + Arrays.toString(box));
                    reached[axis] = Math.min(reached[axis], box[axis]);
                    reached[axis + 3] = Math.max(reached[axis + 3], box[axis + 3]);
                }
            }
            List<String> inset = coplanarFaces(name);
            for (int side = 0; side < 6; side++) {
                if (inset.contains(SIDES.get(side))) {
                    double inward = side < 3 ? envelope[side] + COPLANAR_INSET : envelope[side] - COPLANAR_INSET;
                    assertEquals(inward, reached[side], EPS, name + " does not inset its " + SIDES.get(side)
                            + " face by " + COPLANAR_INSET + " px, where it would be coplanar with another bone");
                } else {
                    assertEquals(envelope[side], reached[side], EPS,
                            name + " does not touch the " + SIDES.get(side) + " side of its envelope");
                }
            }
        }
    }

    /**
     * La cella (design exoframe pesante §4.4): un cubo di {@code frameBody} con la faccia sud a UV (357, 25), 14x6,
     * accesa nella maschera con i colori dell'atlante; dietro di lei nessun cubo del telaio del busto ne' del torso.
     */
    @Test
    void cellFaceIsLitAndOpenFromBehind() throws IOException {
        JsonObject cell = null;
        for (JsonObject cube : cubes(bone("frameBody"))) {
            if (key(box(cube)).equals(key(CELL))) {
                cell = cube;
            }
        }
        assertNotNull(cell, "frameBody has no cell cube " + Arrays.toString(CELL));
        JsonObject south = cell.getAsJsonObject("uv").getAsJsonObject("south");
        assertNotNull(south, "the cell cube has no south face");
        List<Integer> face = List.of(south.getAsJsonArray("uv").get(0).getAsInt(),
                south.getAsJsonArray("uv").get(1).getAsInt(), south.getAsJsonArray("uv_size").get(0).getAsInt(),
                south.getAsJsonArray("uv_size").get(1).getAsInt());
        assertEquals(CELL_FACE, face, "south face of the cell: u, v, width, height");

        BufferedImage atlas = image(ATLAS);
        BufferedImage mask = image(MASK);
        for (int v = CELL_FACE.get(1); v < CELL_FACE.get(1) + CELL_FACE.get(3); v++) {
            for (int u = CELL_FACE.get(0); u < CELL_FACE.get(0) + CELL_FACE.get(2); u++) {
                String where = "texel u=" + u + ", v=" + v + " of the cell face";
                assertEquals(255, mask.getRGB(u, v) >>> 24, "mask " + where + " is not lit");
                assertEquals(atlas.getRGB(u, v), mask.getRGB(u, v), "mask " + where + " differs from the atlas");
            }
        }

        for (Map.Entry<String, JsonObject> entry : BONES.entrySet()) {
            String name = entry.getKey();
            if (!name.equals("frameBody") && !name.startsWith("pieceTorso_")) {
                continue;
            }
            for (JsonObject cube : cubes(entry.getValue())) {
                assertFalse(intersects(box(cube), BEHIND_CELL),
                        name + " closes the cell from behind: " + Arrays.toString(box(cube)));
            }
        }
    }

    /**
     * L'ingombro di un osso dalla tabella, specchiato in x per il lato sinistro; null per un osso senza cubi. Fallisce
     * per un osso che la tabella non copre.
     */
    private static double[] envelope(String name) {
        String row = name.replaceFirst("_s[0-3]_", "_s*_");
        if (ENVELOPES.containsKey(row)) {
            return ENVELOPES.get(row);
        }
        String right = row.replace("Left", "Right");
        assertTrue(!right.equals(row) && ENVELOPES.containsKey(right), "no envelope for " + name);
        double[] e = ENVELOPES.get(right);
        return e == null ? null : new double[] {-e[3], e[1], e[2], -e[0], e[4], e[5]};
    }

    /**
     * I lati di un osso che {@link #COPLANAR_FACES} fa rientrare, con x min e x max scambiati per il lato sinistro;
     * nessuno per le altre ossa.
     */
    private static List<String> coplanarFaces(String name) {
        String row = name.replaceFirst("_s[0-3]_", "_s*_");
        if (COPLANAR_FACES.containsKey(row)) {
            return COPLANAR_FACES.get(row);
        }
        if (!row.contains("Left")) {
            return List.of();
        }
        return COPLANAR_FACES.getOrDefault(row.replace("Left", "Right"), List.of()).stream()
                .map(side -> side.equals("x min") ? "x max" : side.equals("x max") ? "x min" : side)
                .toList();
    }

    /** Vero se le due scatole hanno interno in comune: due scatole che si toccano su una faccia non si intersecano. */
    private static boolean intersects(double[] a, double[] b) {
        for (int axis = 0; axis < 3; axis++) {
            if (a[axis] >= b[axis + 3] - EPS || b[axis] >= a[axis + 3] - EPS) {
                return false;
            }
        }
        return true;
    }

    /** Il cubo come {x0, y0, z0, x1, y1, z1}. */
    private static double[] box(JsonObject cube) {
        double[] origin = vec(cube, "origin");
        double[] size = vec(cube, "size");
        return new double[] {origin[0], origin[1], origin[2],
            origin[0] + size[0], origin[1] + size[1], origin[2] + size[2]};
    }

    /** Una scatola come testo, in decimillesimi di pixel: due scatole uguali entro l'arrotondamento del file. */
    private static String key(double[] box) {
        long[] rounded = new long[box.length];
        for (int i = 0; i < box.length; i++) {
            rounded[i] = Math.round(box[i] * 10_000);
        }
        return Arrays.toString(rounded);
    }

    /** Nome, genitore e perno di ogni osso, nell'ordine del file. */
    private static List<String> outline(List<JsonObject> bones) {
        List<String> out = new ArrayList<>();
        for (JsonObject bone : bones) {
            String parent = bone.has("parent") ? bone.get("parent").getAsString() : "-";
            out.add(bone.get("name").getAsString() + " parent " + parent + " pivot "
                    + Arrays.toString(vec(bone, "pivot")));
        }
        return out;
    }

    private static JsonObject bone(String name) {
        JsonObject bone = BONES.get(name);
        assertNotNull(bone, "missing bone " + name);
        return bone;
    }

    private static List<JsonObject> cubes(JsonObject bone) {
        return cubeArray(bone).asList().stream().map(JsonElement::getAsJsonObject).toList();
    }

    private static JsonArray cubeArray(JsonObject bone) {
        JsonArray cubes = bone.getAsJsonArray("cubes");
        return cubes == null ? new JsonArray() : cubes;
    }

    private static double[] vec(JsonObject object, String key) {
        JsonArray array = object.getAsJsonArray(key);
        assertNotNull(array, "missing " + key + " in " + object);
        assertEquals(3, array.size(), key + " of " + object);
        return new double[] {array.get(0).getAsDouble(), array.get(1).getAsDouble(), array.get(2).getAsDouble()};
    }

    /** La geometria del file, dopo averne controllato il formato. */
    private static JsonObject geometry(String path, String regenerate) throws IOException {
        try (InputStream in = HeavyPlaceholderGeometryTest.class.getResourceAsStream(path)) {
            assertNotNull(in, "missing resource: " + path + " (regenerate with " + regenerate + ")");
            try (Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
                assertEquals("1.12.0", root.get("format_version").getAsString(), "format_version of " + path);
                JsonArray geometries = root.getAsJsonArray("minecraft:geometry");
                assertEquals(1, geometries.size(), "geometries in " + path);
                return geometries.get(0).getAsJsonObject();
            }
        }
    }

    private static BufferedImage image(String path) throws IOException {
        try (InputStream in = HeavyPlaceholderGeometryTest.class.getResourceAsStream(path)) {
            assertNotNull(in, "missing resource: " + path + " (regenerate with " + REGENERATE + ")");
            BufferedImage image = ImageIO.read(in);
            assertNotNull(image, "unreadable image: " + path);
            return image;
        }
    }
}
