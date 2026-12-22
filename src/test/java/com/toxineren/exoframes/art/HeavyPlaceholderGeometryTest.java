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
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;

/**
 * Le regole del segnaposto del pesante (design exoframe pesante §4.5), che valgono finche' la grafica vera non lo
 * sostituisce (design exoframe pesante §6.3). Legge dalle risorse della mod la geometria
 * {@code geo/exoframe_heavy.geo.json}, l'atlante e la maschera, scritti da tools/art/heavy_placeholder.py. Le ossa
 * sono quelle della mod, perche' il renderer le cerca per nome e le mette sui perni del modello armatura; ogni osso sta
 * nel suo ingombro e ne tocca i sei lati, cosi' grandezza, ritaglio dell'anteprima e culling sono quelli veri, salvo le
 * facce di {@code p2} che starebbero sullo stesso piano di quelle di un altro osso disegnato insieme, che rientrano di
 * 0,05 px, e il davanti della zona {@code n} del braccio, stretto con l'avambraccio (design exoframe pesante §10.4), e
 * lo riempie tolti i vuoti: l'abitacolo, la finestra, il tunnel della cella, e nel braccio la mano del pacchetto e
 * l'avambraccio non piu' largo di quello vero, e davanti non oltre z -2. I quattro stati di un pezzo hanno gli stessi
 * cubi e il lato sinistro e' lo specchio del destro; la cella e' accesa e si vede da dietro.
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
    private static final Map<String, double[]> ENVELOPES = envelopes();

    private static Map<String, double[]> envelopes() {
        Map<String, double[]> envelopes = new LinkedHashMap<>();
        envelopes.put("frameHead", new double[] {-1.25, 23.5, -2, 1.25, 26.75, 0.25});
        envelopes.put("frameBody", new double[] {-5.25, 13.5, -4, 5.25, 26, 4.75});
        envelopes.put("frameRightArm", new double[] {-9.5, 10.75, -3.625, -3.547, 23.5, 2.75});
        envelopes.put("frameRightLeg", new double[] {-6.25, 0, -3.5, -0.75, 15, 2});
        envelopes.put("pieceHelmet_s*_p1", new double[] {-1.75, 24.25, -3, 1.75, 28, 1});
        envelopes.put("pieceHelmet_s*_p2", new double[] {-1.5, 24.25, -2.5, 1.5, 27.75, 0.5});
        envelopes.put("pieceHelmet_s*_n", new double[] {-1.5, 25.25, -2.25, 1.5, 26, -2});
        envelopes.put("pieceTorso_s*_p1", new double[] {-4.5, 13, -5, 4.5, 24, 4.25});
        envelopes.put("pieceTorso_s*_p2", new double[] {-6.75, 15, -5, 6.75, 25.311, 4.75});
        envelopes.put("pieceTorso_s*_n", new double[] {-2, 24, -3, 2, 24.25, 1.25});
        envelopes.put("pieceRightArm_s*_p1", new double[] {-8.5, 14.25, -2.5, -4.75, 23.25, 2.5});
        envelopes.put("pieceRightArm_s*_p2", new double[] {-9.5, 12.75, -2.25, -5, 20, 2.25});
        envelopes.put("pieceRightArm_s*_n", new double[] {-9.5, 14.75, -2.75, -7, 15.5, -1.75});
        envelopes.put("pieceRightLeg_s*_p1", new double[] {-5.5, 1.25, -3.25, -1, 15, 2.25});
        envelopes.put("pieceRightLeg_s*_p2", new double[] {-5.25, 0, -5, -1.25, 9.862, 3.75});
        envelopes.put("pieceRightLeg_s*_n", null);
        envelopes.put("pieceTorso_decal", new double[] {-2.5, 20.25, -5.25, -0.5, 22.25, -5});
        envelopes.put("pieceLeftArm_decal", new double[] {8, 20.25, -1.5, 8.25, 22.5, 0.75});
        return Collections.unmodifiableMap(envelopes);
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

    /** L'abitacolo (design exoframe pesante §4.5), vuoto in ogni osso: ci sta il pilota. */
    private static final double[] COCKPIT = {-2.75, 15.75, -1.5, 2.75, 23, 1.5};

    /** La finestra davanti all'abitacolo: vuota nel telaio del busto, chiusa davanti dai pezzi del torso. */
    private static final double[] WINDOW = {-2.25, 16.5, -4, 2.25, 22.5, -1.5};

    /**
     * La mano del braccio destro (design exoframe pesante §4.5): i 12 cubi della mano del pacchetto, dritti, nel telaio
     * del braccio. Le quattro colonne di dita, ciascuna con la punta e la base, il pollice in due cubi, il palmo e il
     * polso.
     */
    private static final List<double[]> HAND = List.of(
            new double[] {-8.5, 10.75, -1.25, -8, 11.75, 0.5},
            new double[] {-8.5, 11.75, -1.5, -8, 12.5, 0.25},
            new double[] {-7.75, 10.75, -1.25, -7.25, 11.75, 0.5},
            new double[] {-7.75, 11.75, -1.5, -7.25, 12.5, 0.25},
            new double[] {-7, 10.75, -1.25, -6.5, 11.75, 0.5},
            new double[] {-7, 11.75, -1.5, -6.5, 12.5, 0.25},
            new double[] {-6.25, 10.75, -1.25, -5.75, 11.75, 0.5},
            new double[] {-6.25, 11.75, -1.5, -5.75, 12.5, 0.25},
            new double[] {-6.5, 11.25, -2, -6, 11.75, -1.5},
            new double[] {-6.5, 11.75, -2.25, -6, 13.25, -1.5},
            new double[] {-8.5, 12.5, -1.5, -5.75, 13.75, 1.25},
            new double[] {-8.5, 13.75, -1.75, -6, 14, 1.75});

    /** Il taglio della mano: i cubi del telaio del braccio che finiscono a quest'altezza o sotto sono la mano. */
    private static final double HAND_TOP = 14.25;

    /** Il polso, dove la mano finisce e l'avambraccio comincia, e il gomito, dove l'avambraccio finisce. */
    private static final double WRIST_Y = 14;
    private static final double ELBOW_Y = 17.75;

    /** L'avambraccio del telaio del braccio destro, dal polso al gomito: non piu' largo di quello vero. */
    private static final double[] FRAME_FOREARM = {-8.25, WRIST_Y, -1.5, -6.25, ELBOW_Y, 1.5};

    /**
     * Lo spazio dei pezzi del braccio destro sotto il gomito: in x e in z non piu' larghi dell'avambraccio vero, e
     * davanti non oltre z -2. Con l'ingombro intero, in prima persona a K 1,3 le facce davanti dei pezzi
     * dell'avambraccio entravano nel rettangolo della barra degli oggetti: una scatola del segnaposto che ci entra si
     * stringe, e K resta (design exoframe pesante §10.4). Cosi' il bordo del braccio armato verso la barra e' quello
     * del telaio nudo, il pollice. La zona n ci sta con la faccia davanti a z -2.
     */
    private static final double[] PIECE_FOREARM = {-9.5, Double.NEGATIVE_INFINITY, -2, -5.75, ELBOW_Y, 2};

    /**
     * La faccia davanti di p1 e quella di p2 sotto il gomito. Le tre zone vi si scalano nell'ordine del pacchetto, n
     * davanti, poi p1, poi p2, cosi' due zone non hanno mai la faccia davanti sullo stesso piano dove si coprono
     * (design exoframe pesante §4.5): p1 {@link #COPLANAR_INSET} dietro n; p2 a z -1,75, dove sotto il polso le sue
     * lastre davanti al palmo e accanto al pollice restano spesse 0,25 px (fra -2 e -1,75 quelle davanti al polso, che
     * finisce a z -1,75, sarebbero piu' sottili, e a -1,75 non ci sono piu').
     */
    private static final double P1_FOREARM_FRONT = PIECE_FOREARM[2] + COPLANAR_INSET;
    private static final double P2_FOREARM_FRONT = -1.75;

    /** Lo spazio di p1 sotto il gomito: {@link #PIECE_FOREARM} con la faccia davanti di p1. */
    private static final String P1_FOREARM_ROW = "pieceRightArm_s*_p1";
    private static final double[] P1_FOREARM = {-9.5, Double.NEGATIVE_INFINITY, P1_FOREARM_FRONT, -5.75, ELBOW_Y, 2};

    /**
     * Le ossa che non toccano il davanti del loro ingombro: la zona n dei pezzi del braccio, in ogni stato e dai due
     * lati, che l'ingombro porta davanti fino a z -2,75 e che sta tutta sotto il gomito, quindi si ferma alla faccia
     * davanti di {@link #PIECE_FOREARM} (design exoframe pesante §10.4: la scatola del segnaposto che entra nella barra
     * si stringe, e K resta). p1 e p2 toccano ancora il loro davanti sopra il gomito.
     */
    private static final Pattern SHRUNK_FRONT = Pattern.compile("piece(Right|Left)Arm_s[0-3]_n");

    /**
     * L'eccezione nell'avambraccio, come {@link #COPLANAR_FACES} (design exoframe pesante §4.5), in ogni stato di p2
     * del braccio, a sinistra lo specchio: le facce di p2 che starebbero sullo stesso piano di quelle di un altro osso
     * rientrano di {@link #COPLANAR_INSET}. Dal polso al gomito il fianco interno (x -5,75) e il gradino del gomito
     * (y 17,75), contro p1 e il telaio del braccio: li' p2 sta in {@link #COPLANAR_FOREARM_SPACE}. Sotto il gomito
     * anche il dietro (z 2), contro p1 e, sotto il polso, contro il telaio della gamba: sotto il polso p2 sta in
     * {@link #COPLANAR_HAND_SPACE}, piu' {@link #BEHIND_THE_WRIST}. Davanti, nei due spazi, p2 comincia a
     * {@link #P2_FOREARM_FRONT}.
     */
    private static final String COPLANAR_FOREARM = "pieceRightArm_s*_p2";
    private static final double[] COPLANAR_FOREARM_SPACE = {-9.5, WRIST_Y, P2_FOREARM_FRONT, -5.75 - COPLANAR_INSET,
            ELBOW_Y + COPLANAR_INSET, 2 - COPLANAR_INSET};
    private static final double[] COPLANAR_HAND_SPACE = {-9.5, Double.NEGATIVE_INFINITY, P2_FOREARM_FRONT, -5.75,
            WRIST_Y, 2 - COPLANAR_INSET};

    /**
     * Cio' che la regola lascia: la lastra di p2 dietro il polso, fra la faccia dietro del polso (z 1,75) e il dietro
     * dello spazio dei pezzi (z 2), spessa 0,25 px. Rientrando scenderebbe sotto lo spessore minimo dei pezzi di
     * scatola, quindi il suo dietro resta a z 2, sullo stesso piano del dietro del telaio della gamba per x -6,25..-6
     * e y 13,75..14: 0,0625 px² per braccio.
     */
    private static final double[] BEHIND_THE_WRIST = {-8.5, 13.75, 1.75, -6, WRIST_Y, 2};

    /**
     * Le righe degli ingombri in cui il tunnel della cella e' vuoto: il telaio del busto e le zone p1 e p2 del torso.
     */
    private static final Set<String> TUNNEL_ROWS = Set.of("frameBody", "pieceTorso_s*_p1", "pieceTorso_s*_p2");

    /** I pezzi del braccio: piece<Lato>Arm_s<stato>_<zona>. */
    private static final Pattern ARM_PIECE = Pattern.compile("piece(Right|Left)Arm_s[0-3]_(p1|p2|n)");

    /** Osso del primo stato di un pezzo: piece<Slot>_s0_<zona>. */
    private static final Pattern FIRST_STATE = Pattern.compile("piece([A-Za-z]+)_s0_(p1|p2|n)");

    /**
     * La geometria del segnaposto, letta una volta, quando la classe si carica: questa e le collezioni qui sotto non
     * cambiano dopo, e nessun test ne aggiunge o ne toglie.
     */
    private static final JsonObject GEOMETRY = geometry(GEO, "geometry.exoframe_heavy", REGENERATE);
    /** La sua descrizione: identificatore, atlante, limiti visibili. */
    private static final JsonObject DESCRIPTION = GEOMETRY.getAsJsonObject("description");
    /** Le ossa del segnaposto, nell'ordine del file. */
    private static final List<JsonObject> HEAVY_BONES = bones(GEOMETRY);
    /** Le stesse, per nome. */
    private static final Map<String, JsonObject> BONES = byName(HEAVY_BONES);
    /** Le ossa della geometria del telaio di oggi, nell'ordine del file. */
    private static final List<JsonObject> MOD_BONES =
            bones(geometry(MOD_GEO, "geometry.exoframe", "python3 tools/art/build.py"));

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
        assertEquals(ATLAS_SIZE, DESCRIPTION.get("texture_width").getAsInt(), "texture_width");
        assertEquals(ATLAS_SIZE, DESCRIPTION.get("texture_height").getAsInt(), "texture_height");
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
     * px, e il davanti delle ossa di {@link #SHRUNK_FRONT}, la zona n dei pezzi del braccio, che si ferma esattamente
     * alla faccia davanti dello spazio dei pezzi sotto il gomito, z -2 invece di -2,75: in prima persona, a K 1,3, la
     * scatola del segnaposto che entra nel rettangolo della barra degli oggetti si stringe, e K resta (design exoframe
     * pesante §10.4); le ossa di primo livello e quelle senza ingombro non hanno cubi. E i cubi lo riempiono, senza
     * sovrapporsi, tolti i vuoti di design exoframe pesante §4.5 ({@link #wanted}): un buco non voluto, un cubo di
     * troppo o un rientro mancato fanno fallire la prova.
     */
    @Test
    void everyBoneFillsItsEnvelopeExceptTheVoids() {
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
                } else if (side == SIDES.indexOf("z min") && SHRUNK_FRONT.matcher(name).matches()) {
                    assertEquals(PIECE_FOREARM[side], reached[side], EPS, name + " does not stop its front at z "
                            + PIECE_FOREARM[side] + ", the front of the arm pieces below the elbow");
                } else {
                    assertEquals(envelope[side], reached[side], EPS,
                            name + " does not touch the " + SIDES.get(side) + " side of its envelope");
                }
            }
            assertFillsItsShape(name, cubes);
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
     * La mano (design exoframe pesante §4.5): i cubi del telaio del braccio destro che finiscono a y 14,25 o sotto
     * sono esattamente i 12 cubi della mano del pacchetto, quelli del sinistro il loro specchio, cosi' il palmo e
     * l'impugnatura cadono dove cadono nella geometria vera; nessun cubo dei pezzi del braccio entra nella mano.
     */
    @Test
    void handIsTheTwelveCubesOfThePackage() {
        for (String side : List.of("Right", "Left")) {
            List<double[]> want = new ArrayList<>();
            for (double[] cube : HAND) {
                want.add(side.equals("Left") ? mirror(cube) : cube);
            }
            List<double[]> hand = new ArrayList<>();
            for (JsonObject cube : cubes(bone("frame" + side + "Arm"))) {
                double[] box = box(cube);
                if (box[4] <= HAND_TOP + EPS) {
                    hand.add(box);
                }
            }
            want.sort(Arrays::compare);
            hand.sort(Arrays::compare);
            assertEquals(want.size(), hand.size(), "cubes of frame" + side + "Arm ending at y <= " + HAND_TOP);
            for (int i = 0; i < want.size(); i++) {
                for (int c = 0; c < 6; c++) {
                    assertEquals(want.get(i)[c], hand.get(i)[c], EPS, "hand cube of frame" + side + "Arm: expected "
                            + Arrays.toString(want.get(i)) + " but was " + Arrays.toString(hand.get(i)));
                }
            }
            int pieces = 0;
            for (Map.Entry<String, JsonObject> entry : BONES.entrySet()) {
                Matcher m = ARM_PIECE.matcher(entry.getKey());
                if (!m.matches() || !m.group(1).equals(side)) {
                    continue;
                }
                for (JsonObject cube : cubes(entry.getValue())) {
                    for (double[] finger : want) {
                        assertFalse(intersects(box(cube), finger), entry.getKey() + " enters the hand: "
                                + Arrays.toString(box(cube)) + " against " + Arrays.toString(finger));
                    }
                }
                pieces++;
            }
            assertEquals(12, pieces, "arm piece bones on the " + side + " side");
        }
    }

    /**
     * L'avambraccio (design exoframe pesante §4.5), fino al gomito, non e' piu' largo di quello vero, cosi' verso la
     * barra degli oggetti il braccio in prima persona non e' piu' grosso; verso destra lo resta, 249 pixel contro 231,
     * perche' le scatole dei pezzi sono piene. Ogni cubo del telaio del braccio che non e' della mano e scende sotto il
     * gomito sta nell'avambraccio del telaio in x e in z, ogni cubo dei pezzi del braccio che scende sotto il gomito
     * sta nello spazio dei pezzi, che davanti non va oltre z -2 e cosi' resta fuori dalla barra degli oggetti (design
     * exoframe pesante §10.4); a sinistra lo specchio.
     */
    @Test
    void forearmIsNoWiderThanTheRealOne() {
        for (String side : List.of("Right", "Left")) {
            boolean left = side.equals("Left");
            double[] frameForearm = left ? mirror(FRAME_FOREARM) : FRAME_FOREARM;
            double[] pieceForearm = left ? mirror(PIECE_FOREARM) : PIECE_FOREARM;
            int frame = 0;
            for (JsonObject cube : cubes(bone("frame" + side + "Arm"))) {
                double[] box = box(cube);
                if (box[4] > HAND_TOP + EPS && box[1] < ELBOW_Y - EPS) {
                    assertTrue(withinXZ(box, frameForearm), "frame" + side + "Arm below the elbow is wider than the"
                            + " forearm " + Arrays.toString(frameForearm) + ": " + Arrays.toString(box));
                    frame++;
                }
            }
            assertTrue(frame > 0, "frame" + side + "Arm has no forearm cube");
            int pieces = 0;
            for (Map.Entry<String, JsonObject> entry : BONES.entrySet()) {
                Matcher m = ARM_PIECE.matcher(entry.getKey());
                if (!m.matches() || !m.group(1).equals(side)) {
                    continue;
                }
                for (JsonObject cube : cubes(entry.getValue())) {
                    double[] box = box(cube);
                    if (box[1] < ELBOW_Y - EPS) {
                        assertTrue(withinXZ(box, pieceForearm), entry.getKey() + " below the elbow is wider than "
                                + Arrays.toString(pieceForearm) + ": " + Arrays.toString(box));
                        pieces++;
                    }
                }
            }
            assertTrue(pieces > 0, "no " + side + " arm piece reaches below the elbow");
        }
    }

    /**
     * L'abitacolo e la finestra (design exoframe pesante §4.5): nessun cubo di nessun osso entra nell'abitacolo,
     * nessun cubo del telaio del busto entra nella finestra, e in ogni stato la zona p1 del torso ha un cubo che chiude
     * tutta la finestra davanti al telaio (davanti a z -4), cosi' con il torso il pilota non si vede.
     */
    @Test
    void cockpitIsEmptyAndTheWindowOpen() {
        for (Map.Entry<String, JsonObject> entry : BONES.entrySet()) {
            for (JsonObject cube : cubes(entry.getValue())) {
                assertFalse(intersects(box(cube), COCKPIT),
                        entry.getKey() + " enters the cockpit: " + Arrays.toString(box(cube)));
            }
        }
        for (JsonObject cube : cubes(bone("frameBody"))) {
            assertFalse(intersects(box(cube), WINDOW), "frameBody closes the window: " + Arrays.toString(box(cube)));
        }
        for (int state = 0; state < 4; state++) {
            String name = "pieceTorso_s" + state + "_p1";
            boolean closed = false;
            for (JsonObject cube : cubes(bone(name))) {
                double[] box = box(cube);
                closed |= box[0] <= WINDOW[0] + EPS && box[3] >= WINDOW[3] - EPS && box[1] <= WINDOW[1] + EPS
                        && box[4] >= WINDOW[4] - EPS && box[2] < WINDOW[2] - EPS;
            }
            assertTrue(closed, name + " has no cube covering the window " + Arrays.toString(WINDOW)
                    + " in front of z " + WINDOW[2]);
        }
    }

    /**
     * I cubi di un osso riempiono esattamente la forma che il segnaposto vuole ({@link #wanted}): ogni punto della
     * forma sta in un cubo solo, ogni punto fuori in nessuno. Si provano i centri delle celle della griglia fatta dalle
     * coordinate dei cubi, dell'ingombro (anche con le facce di {@link #COPLANAR_FACES} rientrate), delle scatole dei
     * vuoti e degli spazi dei pezzi del braccio, cosi' ogni cella e' tutta dentro o tutta fuori da ogni scatola e la
     * prova e' esatta. Un osso sinistro senza riga sua si prova specchiato, con la riga del destro.
     */
    private static void assertFillsItsShape(String name, List<JsonObject> cubes) {
        String row = name.replaceFirst("_s[0-3]_", "_s*_");
        boolean left = !ENVELOPES.containsKey(row);
        if (left) {
            row = row.replace("Left", "Right");
        }
        double[] envelope = ENVELOPES.get(row);
        List<double[]> boxes = new ArrayList<>();
        for (JsonObject cube : cubes) {
            boxes.add(left ? mirror(box(cube)) : box(cube));
        }
        List<double[]> bounds = new ArrayList<>(boxes);
        bounds.addAll(List.of(envelope, insetEnvelope(row, envelope), COCKPIT, WINDOW, tunnel(envelope), CELL,
                FRAME_FOREARM, PIECE_FOREARM, P1_FOREARM, COPLANAR_FOREARM_SPACE, COPLANAR_HAND_SPACE,
                BEHIND_THE_WRIST));
        bounds.addAll(HAND);
        double[][] grid = new double[3][];
        for (int axis = 0; axis < 3; axis++) {
            List<Double> coords = new ArrayList<>();
            for (double[] box : bounds) {
                for (double v : new double[] {box[axis], box[axis + 3]}) {
                    if (v >= envelope[axis] - EPS && v <= envelope[axis + 3] + EPS) {
                        coords.add(v);
                    }
                }
            }
            Collections.sort(coords);
            // un valore solo per ogni coordinata, anche se il file e le tabelle la arrotondano in modo diverso
            List<Double> distinct = new ArrayList<>();
            for (double v : coords) {
                if (distinct.isEmpty() || v - distinct.get(distinct.size() - 1) > 1e-6) {
                    distinct.add(v);
                }
            }
            grid[axis] = distinct.stream().mapToDouble(Double::doubleValue).toArray();
        }
        for (int i = 0; i + 1 < grid[0].length; i++) {
            for (int j = 0; j + 1 < grid[1].length; j++) {
                for (int k = 0; k + 1 < grid[2].length; k++) {
                    double[] p = {(grid[0][i] + grid[0][i + 1]) / 2, (grid[1][j] + grid[1][j + 1]) / 2,
                            (grid[2][k] + grid[2][k + 1]) / 2};
                    int covering = 0;
                    for (double[] box : boxes) {
                        covering += inside(box, p) ? 1 : 0;
                    }
                    boolean want = wanted(row, envelope, p);
                    assertEquals(want ? 1 : 0, covering, () -> name + (left ? " (mirrored)" : "") + " at "
                            + Arrays.toString(p) + ": cubes covering the point, where the placeholder wants "
                            + (want ? "one" : "none"));
                }
            }
        }
    }

    /**
     * Vero se il punto, nelle coordinate del file e dal lato destro, sta nella forma che il segnaposto vuole per l'osso
     * della riga data (design exoframe pesante §4.5): l'ingombro, con le facce di {@link #COPLANAR_FACES} rientrate,
     * fuori dall'abitacolo; nel telaio del busto anche fuori dalla finestra e dal tunnel, con la cella; nel torso fuori
     * dal tunnel; nel telaio del braccio, sotto il gomito, solo l'avambraccio e la mano; nei pezzi del braccio, sotto
     * il gomito, solo nello spazio della zona ({@link #inPieceForearm}) e fuori dalla mano.
     */
    private static boolean wanted(String row, double[] envelope, double[] p) {
        if (row.equals("frameBody") && inside(CELL, p)) {
            return true;
        }
        if (!inside(insetEnvelope(row, envelope), p) || inside(COCKPIT, p)) {
            return false;
        }
        boolean hand = HAND.stream().anyMatch(cube -> inside(cube, p));
        boolean tunnel = TUNNEL_ROWS.contains(row) && inside(tunnel(envelope), p);
        return switch (row) {
            case "frameBody" -> !inside(WINDOW, p) && !tunnel;
            case "frameRightArm" -> p[1] > ELBOW_Y || inside(FRAME_FOREARM, p) || hand;
            case "pieceRightArm_s*_p1", "pieceRightArm_s*_p2", "pieceRightArm_s*_n" ->
                    !hand && inPieceForearm(row, p);
            default -> !tunnel;
        };
    }

    /** L'ingombro della riga con le facce di {@link #COPLANAR_FACES} rientrate di {@link #COPLANAR_INSET}. */
    private static double[] insetEnvelope(String row, double[] envelope) {
        double[] shape = envelope.clone();
        for (String side : COPLANAR_FACES.getOrDefault(row, List.of())) {
            int i = SIDES.indexOf(side);
            shape[i] += i < 3 ? COPLANAR_INSET : -COPLANAR_INSET;
        }
        return shape;
    }

    /**
     * Vero se il punto sta nello spazio della zona dei pezzi del braccio destro: sopra il gomito tutto, sotto
     * {@link #PIECE_FOREARM} per n e {@link #P1_FOREARM} per p1; per p2, con le facce rientrate di
     * {@link #COPLANAR_FOREARM}, sopra il gomito rialzato tutto, dal polso al gomito {@link #COPLANAR_FOREARM_SPACE},
     * sotto il polso {@link #COPLANAR_HAND_SPACE} e {@link #BEHIND_THE_WRIST}.
     */
    private static boolean inPieceForearm(String row, double[] p) {
        if (row.equals(COPLANAR_FOREARM)) {
            return p[1] > COPLANAR_FOREARM_SPACE[4] || inside(COPLANAR_FOREARM_SPACE, p)
                    || inside(COPLANAR_HAND_SPACE, p) || inside(BEHIND_THE_WRIST, p);
        }
        return p[1] > ELBOW_Y || inside(row.equals(P1_FOREARM_ROW) ? P1_FOREARM : PIECE_FOREARM, p);
    }

    /** Il tunnel della cella in un ingombro: x +-1,75, y 17,5..19, da z 2,75 alla faccia dietro dell'ingombro. */
    private static double[] tunnel(double[] envelope) {
        return new double[] {-1.75, 17.5, 2.75, 1.75, 19, envelope[5]};
    }

    /** Vero se il punto sta dentro la scatola (i punti provati non stanno mai su una faccia). */
    private static boolean inside(double[] box, double[] p) {
        return box[0] < p[0] && p[0] < box[3] && box[1] < p[1] && p[1] < box[4] && box[2] < p[2] && p[2] < box[5];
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

    /** Lo specchio in x di una scatola {x0, y0, z0, x1, y1, z1}. */
    private static double[] mirror(double[] box) {
        return new double[] {-box[3], box[1], box[2], -box[0], box[4], box[5]};
    }

    /** Vero se la scatola sta in x e in z dentro lo spazio dato (in y no). */
    private static boolean withinXZ(double[] box, double[] space) {
        return box[0] >= space[0] - EPS && box[3] <= space[3] + EPS && box[2] >= space[2] - EPS
                && box[5] <= space[5] + EPS;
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

    /** La geometria del file, dopo averne controllato il formato e l'identificatore. */
    private static JsonObject geometry(String path, String identifier, String regenerate) {
        try (InputStream in = HeavyPlaceholderGeometryTest.class.getResourceAsStream(path)) {
            assertNotNull(in, "missing resource: " + path + " (regenerate with " + regenerate + ")");
            try (Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
                assertEquals("1.12.0", root.get("format_version").getAsString(), "format_version of " + path);
                JsonArray geometries = root.getAsJsonArray("minecraft:geometry");
                assertEquals(1, geometries.size(), "geometries in " + path);
                JsonObject geometry = geometries.get(0).getAsJsonObject();
                assertEquals(identifier, geometry.getAsJsonObject("description").get("identifier").getAsString(),
                        "identifier of " + path);
                return geometry;
            }
        } catch (IOException e) {
            throw new UncheckedIOException("unreadable resource: " + path, e);
        }
    }

    /** Le ossa di una geometria, nell'ordine del file, in una lista che non si modifica. */
    private static List<JsonObject> bones(JsonObject geometry) {
        return geometry.getAsJsonArray("bones").asList().stream().map(JsonElement::getAsJsonObject).toList();
    }

    /** Le ossa per nome, nell'ordine del file, in una mappa che non si modifica; fallisce per un nome ripetuto. */
    private static Map<String, JsonObject> byName(List<JsonObject> bones) {
        Map<String, JsonObject> byName = new LinkedHashMap<>();
        for (JsonObject bone : bones) {
            assertNull(byName.put(bone.get("name").getAsString(), bone), "duplicate bone " + bone.get("name"));
        }
        return Collections.unmodifiableMap(byName);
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
