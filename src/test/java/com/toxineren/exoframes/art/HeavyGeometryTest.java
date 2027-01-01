package com.toxineren.exoframes.art;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import com.toxineren.exoframes.core.frame.FrameBuild;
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
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;

/**
 * Le regole della geometria del pesante (design exoframe pesante §14.7): {@code geo/exoframe_heavy.geo.json}, l'atlante
 * e la maschera, letti dalle risorse della mod come li scrive tools/art/heavy.py. Le ossa sono quelle del telaio di
 * oggi, perche' il renderer le cerca per nome e le mette sui perni del modello armatura, e in piu' le dita e il pollice
 * di ogni mano (design exoframe pesante §16); ogni osso tocca i sei lati del suo ingombro, che e' quello su cui sono
 * tarati grandezza, ritaglio dell'anteprima e culling; i quattro stati di un pezzo hanno gli stessi cubi e il lato
 * sinistro e' lo specchio del destro. Il pilota ci sta senza toccare nulla e si vede dalla finestra finche' il torso
 * non la chiude, e la cella e' accesa dietro le sue lamelle. I messaggi nominano un cubo con il suo osso e la sua
 * posizione nell'osso, da zero.
 */
public class HeavyGeometryTest {

    private static final String GEO = "/assets/redstone_exoframes/geo/exoframe_heavy.geo.json";
    private static final String MOD_GEO = "/assets/redstone_exoframes/geo/exoframe.geo.json";
    private static final String ATLAS = "/assets/redstone_exoframes/textures/entity/exoframe_heavy.png";
    private static final String MASK = "/assets/redstone_exoframes/textures/entity/exoframe_heavy_glowmask.png";
    private static final String REGENERATE =
            "python3 -I tools/art/heavy.py --out src/main/resources/assets/redstone_exoframes";

    /**
     * Tolleranza sulle misure, in pixel del modello. Il file arrotonda a quattro decimali, e due cubi ruotati delle
     * braccia differiscono dal loro specchio di 0,0001.
     */
    private static final double TOLERANCE = 0.001;

    /** Due scatole si intersecano se entrano l'una nell'altra di piu' di cosi': toccarsi su una faccia non conta. */
    private static final double TOUCH = 1e-6;

    /** Lato dell'atlante, in texel. */
    private static final int ATLAS_SIZE = 1024;

    /** Le fasce dell'atlante, in righe: il telaio dalla prima, poi le decalcomanie, poi i quattro stati di usura. */
    private static final int DECAL_ROWS_FROM = 224;
    private static final int STATE_ROWS_FROM = 256;
    private static final int ROWS_PER_STATE = 192;
    private static final int STATES = 4;

    /** Osso di uno stato di un pezzo: piece<Slot>_s<stato>_<zona>. */
    private static final Pattern STATE_BONE = Pattern.compile("piece[A-Za-z]+_s([0-3])_(p1|p2|n)");

    /**
     * Le quattro ossa che il pesante ha in piu' del telaio di oggi, le dita e il pollice di ogni mano (design exoframe
     * pesante §16): il posto nell'elenco, da zero, subito dopo il loro genitore -> nome, genitore e perno.
     */
    private static final Map<Integer, String> HAND_BONES = new TreeMap<>(Map.of(
            31, "frameRightArm_fingers parent frameRightArm pivot [-7.75, 12.25, 0.0]",
            32, "frameRightArm_thumb parent frameRightArm pivot [-6.25, 12.25, -2.0]",
            47, "frameLeftArm_fingers parent frameLeftArm pivot [7.75, 12.25, 0.0]",
            48, "frameLeftArm_thumb parent frameLeftArm pivot [6.25, 12.25, -2.0]"));

    /**
     * Gli ingombri della tabella di design exoframe pesante §4.5, con quelli della mano di §16, in pixel del modello e
     * coordinate del file: osso (con {@code _s*_} per i quattro stati di un pezzo) -> {x0, y0, z0, x1, y1, z1}. Il lato
     * sinistro e' lo specchio in x del destro; un ingombro null e' un osso senza cubi.
     */
    private static final Map<String, double[]> ENVELOPES = envelopes();

    private static Map<String, double[]> envelopes() {
        Map<String, double[]> envelopes = new LinkedHashMap<>();
        envelopes.put("frameHead", new double[] {-1.25, 23.5, -2, 1.25, 26.75, 0.25});
        envelopes.put("frameBody", new double[] {-5.25, 13.5, -4, 5.25, 26, 4.75});
        envelopes.put("frameRightArm", new double[] {-9.5, 12, -3.625, -3.547, 23.5, 2.75});
        envelopes.put("frameRightArm_fingers", new double[] {-8, 10.75, -1.5, -6.75, 12, 1.25});
        envelopes.put("frameRightArm_thumb", new double[] {-6.5, 11.25, -2.25, -6, 12.5, -1.75});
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

    /** Quanti cubi ruotati ha ogni osso che ne ha, con {@code _s*_} per i quattro stati di un pezzo: 116 in tutto. */
    private static final Map<String, Integer> ROTATED_CUBES = Map.of(
            "frameBody", 4,
            "frameRightArm", 4, "frameLeftArm", 4,
            "frameRightLeg", 4, "frameLeftLeg", 4,
            "pieceHelmet_s*_p1", 2, "pieceHelmet_s*_p2", 6,
            "pieceTorso_s*_p2", 6,
            "pieceRightLeg_s*_p2", 5, "pieceLeftLeg_s*_p2", 5);

    /** La cella (design exoframe pesante §4.4): il suo cubo in {@code frameBody} e la toppa della faccia di dietro. */
    private static final int CELL_INDEX = 22;
    private static final double[] CELL = {-1.75, 17.5, 2.75, 1.75, 19, 3};
    private static final Patch CELL_PATCH = new Patch(357, 25, 371, 31);

    /** Dietro la cella, fino oltre la schiena. */
    private static final double[] BEHIND_CELL = {-1.75, 17.5, 3, 1.75, 19, 10};

    /**
     * Le sei lamelle davanti alla cella per chi guarda da dietro, i cubi di {@code frameBody} subito dopo il suo: la x
     * dove comincia ciascuna, larga e spessa 0,25 e alta quanto la cella.
     */
    private static final double[] SLATS_X = {-0.5, 0.25, -1, 0.75, -1.5, 1.25};

    /**
     * Il taglio della mano, quello di {@code PilotPoseTest}: i cubi del telaio del braccio che finiscono a
     * quest'altezza o sotto. E il gomito, dove l'avambraccio finisce.
     */
    private static final double HAND_CUT = 14.25;
    private static final double ELBOW_Y = 17.75;

    /**
     * Il cavo della mano destra chiusa, dove passa il manico di cio' che impugna (design exoframe pesante §16): che la
     * mano ci si chiuda attorno lo prova {@code PilotPoseTest}.
     */
    private static final double[] HOLLOW = {-7.5, 12.5, -1.5, -6.75, 13.25, 1.25};

    /**
     * Grandezza e sollevamento con cui il pilota sta nel pesante (design exoframe pesante §2.3): quelli della tabella
     * della corporatura, che e' codice del client e qui non si nomina.
     */
    private static final double SUIT_SCALE = 3;
    private static final double PILOT_RAISE_PX = 36;

    /** Le scatole del pilota e il margine che chiedono attorno (design exoframe pesante §14.6). */
    private static final List<PilotBox> PILOT = List.of(
            new PilotBox("head", new double[] {-4, 24, -4, 4, 32, 4}, 0.5),
            new PilotBox("body", new double[] {-4, 12, -2, 4, 24, 2}, 0.25),
            new PilotBox("right arm", new double[] {-8, 12, -2, -4, 24, 2}, 0.25),
            new PilotBox("left arm", new double[] {4, 12, -2, 8, 24, 2}, 0.25));

    /** La finestra dell'abitacolo (design exoframe pesante §4.5), dal davanti del pilota fin oltre ogni pezzo. */
    private static final double[] WINDOW = {-2.25, 16.5, -10, 2.25, 22.5, -1.5};

    /** Il passo della griglia con cui si misura la finestra: i cubi dritti stanno tutti sui quarti di pixel. */
    private static final double WINDOW_STEP = 0.25;

    /**
     * La geometria del pesante, letta una volta, quando la classe si carica: questa e le collezioni qui sotto non
     * cambiano dopo, e nessun test ne aggiunge o ne toglie.
     */
    private static final JsonObject GEOMETRY = geometry(GEO, REGENERATE);
    /** La sua descrizione: identificatore e grandezza dell'atlante. */
    private static final JsonObject DESCRIPTION = GEOMETRY.getAsJsonObject("description");
    /** Le sue ossa, nell'ordine del file. */
    private static final List<JsonObject> BONES = bones(GEOMETRY);
    /** I cubi di ogni osso, per nome dell'osso, nell'ordine del file. */
    private static final Map<String, List<Cube>> CUBES = cubesByBone(BONES);
    /** Gli stessi cubi, tutti in fila. */
    private static final List<Cube> ALL_CUBES = CUBES.values().stream().flatMap(List::stream).toList();
    /** Le ossa della geometria del telaio di oggi, nell'ordine del file. */
    private static final List<JsonObject> MOD_BONES = bones(geometry(MOD_GEO, "python3 tools/art/build.py"));

    /**
     * Le 86 ossa della mod, con i nomi, i genitori, i perni e l'ordine della geometria del telaio di oggi, e fra loro
     * le quattro della mano. Nessuna e' ruotata: nel file la mano e' aperta.
     */
    @Test
    void bonesAreTheModsAndTheHandsWithTheirPivotsAndNoRotation() {
        assertEquals("geometry.exoframe_heavy", DESCRIPTION.get("identifier").getAsString(), "identifier of " + GEO);
        assertEquals(86, MOD_BONES.size(), "bones in " + MOD_GEO);
        List<String> expected = new ArrayList<>(MOD_BONES.stream().map(HeavyGeometryTest::outline).toList());
        HAND_BONES.forEach((place, bone) -> expected.add(place, bone));
        assertEquals(90, expected.size(), "bones of today's frame and of the hands");
        assertEquals(expected.size(), BONES.size(), "bones in " + GEO);
        for (int i = 0; i < BONES.size(); i++) {
            assertEquals(expected.get(i), outline(BONES.get(i)), "bone " + i + ": name, parent, pivot");
            assertFalse(BONES.get(i).has("rotation"), "rotated bone " + BONES.get(i).get("name"));
        }
    }

    /**
     * I cubi ruotati stanno solo nelle ossa di {@link #ROTATED_CUBES}, girano su un asse solo, x o z, e attorno al
     * proprio centro. Ognuno ha il suo specchio, nell'osso dell'altro lato o, per la testa e il busto, nello stesso:
     * l'angolo su x e' uguale, quello su z opposto.
     */
    @Test
    void rotatedCubesTurnAboutTheirOwnCentre() {
        int aboutX = 0;
        int aboutZ = 0;
        for (Map.Entry<String, List<Cube>> bone : CUBES.entrySet()) {
            List<Cube> rotated = bone.getValue().stream().filter(Cube::rotated).toList();
            assertEquals(ROTATED_CUBES.getOrDefault(anyState(bone.getKey()), 0), rotated.size(),
                    "rotated cubes of " + bone.getKey());
            for (Cube cube : rotated) {
                double[] angle = vec(cube.json(), "rotation");
                assertTrue(angle[1] == 0 && (angle[0] == 0) != (angle[2] == 0),
                        cube + " does not turn about x alone or z alone: " + Arrays.toString(angle));
                double[] box = cube.box();
                double[] centre = {(box[0] + box[3]) / 2, (box[1] + box[4]) / 2, (box[2] + box[5]) / 2};
                assertArrayEquals(centre, vec(cube.json(), "pivot"), TOLERANCE, "pivot of " + cube + ", its centre");
                assertArrayEquals(new double[] {angle[0], 0, -angle[2]}, vec(twin(cube).json(), "rotation"), TOLERANCE,
                        "rotation of the mirror image of " + cube);
                if (angle[0] != 0) {
                    aboutX++;
                } else {
                    aboutZ++;
                }
            }
        }
        assertEquals(60, aboutX, "cubes turned about x");
        assertEquals(56, aboutZ, "cubes turned about z");
    }

    /**
     * Il segno delle rotazioni, che l'ingombro non prova: un cubo che gira attorno al proprio centro lo ha uguale nei
     * due versi. Di un cubo che gira su z e di uno che gira su x si scrive a mano dove finisce un vertice: lo
     * spallaccio destro scende verso l'esterno, e il cilindro del pistone fuori dal braccio scende verso il davanti.
     */
    @Test
    void rotationSignMatchesTwoHandWrittenVertices() {
        assertUpperVertex(cube("pieceTorso_s0_p2", 7),
                new double[] {-6.5294, 24.3676, -4.125}, new double[] {-6.75, 23.25, -4.125});
        assertUpperVertex(cube("frameRightArm", 26),
                new double[] {-9.25, 23.1621, 1.2563}, new double[] {-9.25, 20.6161, 1.3394});
    }

    @Test
    void atlasIs1024AndEveryUvStaysInside() throws IOException {
        assertEquals(ATLAS_SIZE, DESCRIPTION.get("texture_width").getAsInt(), "texture_width");
        assertEquals(ATLAS_SIZE, DESCRIPTION.get("texture_height").getAsInt(), "texture_height");
        BufferedImage atlas = image(ATLAS);
        assertEquals(ATLAS_SIZE, atlas.getWidth(), "atlas width");
        assertEquals(ATLAS_SIZE, atlas.getHeight(), "atlas height");
        int faces = 0;
        for (Cube cube : ALL_CUBES) {
            for (Face face : cube.faces()) {
                Patch patch = face.patch();
                assertTrue(patch.u0() >= 0 && patch.u1() <= ATLAS_SIZE, "u outside the atlas: " + face);
                assertTrue(patch.v0() >= 0 && patch.v1() <= ATLAS_SIZE, "v outside the atlas: " + face);
                faces++;
            }
        }
        assertTrue(faces > 0, "no face has a UV");
    }

    /**
     * I cubi degli stati 1, 2 e 3 di ogni pezzo e zona sono quelli dello stato 0, nello stesso ordine, e ogni faccia
     * dello stato k prende la toppa di quella dello stato 0, 192 righe piu' in basso per ogni stato.
     */
    @Test
    void stateCopiesShareGeometryAndShiftTheUv() {
        int copies = 0;
        for (Map.Entry<String, List<Cube>> bone : CUBES.entrySet()) {
            Matcher m = STATE_BONE.matcher(bone.getKey());
            if (!m.matches() || m.group(1).equals("0")) {
                continue;
            }
            int rows = ROWS_PER_STATE * Integer.parseInt(m.group(1));
            String intact = bone.getKey().replaceFirst("_s[1-3]_", "_s0_");
            assertEquals(cubes(intact).size(), bone.getValue().size(), "cubes of " + bone.getKey());
            for (Cube cube : bone.getValue()) {
                assertEquals(lowered(cube(intact, cube.index()).json(), rows), cube.json(),
                        cube + " is not the cube of " + intact + " with its UV " + rows + " rows lower");
            }
            copies++;
        }
        assertEquals(6 * 3 * 3, copies, "state copies checked (six pieces, three zones, three states)");
    }

    /** I cubi di ogni osso sinistro sono quelli del destro con x -> -x, uno per uno, in qualunque ordine. */
    @Test
    void leftAndRightAreMirrored() {
        int pairs = 0;
        for (String right : CUBES.keySet()) {
            if (!right.contains("Right")) {
                continue;
            }
            String left = right.replace("Right", "Left");
            assertEquals(cubes(right).size(), cubes(left).size(), "cubes of " + left + ", as many as " + right);
            assertEquals(cubes(left).size(), cubes(right).stream().map(cube -> twin(cube).index()).distinct().count(),
                    "cubes of " + left + " that mirror one of " + right);
            pairs++;
        }
        // armorRightArm, frameRightArm, le due della mano e dodici ossa del pezzo; lo stesso per la gamba, senza mano
        assertEquals(30, pairs, "right bones checked");
    }

    /**
     * Ogni osso della tabella (e il suo specchio a sinistra) ha cubi solo dentro il suo ingombro, con le rotazioni
     * applicate, e insieme lo toccano sui sei lati; le ossa di primo livello e quelle senza ingombro non hanno cubi.
     */
    @Test
    void everyBoneFillsItsEnvelope() {
        for (Map.Entry<String, List<Cube>> bone : CUBES.entrySet()) {
            String name = bone.getKey();
            double[] envelope = name.startsWith("armor") ? null : envelope(name);
            if (envelope == null) {
                assertTrue(bone.getValue().isEmpty(), name + " has cubes, but no envelope");
                continue;
            }
            assertFalse(bone.getValue().isEmpty(), name + " has no cubes");
            double[] reached = null;
            for (Cube cube : bone.getValue()) {
                assertFalse(cube.json().has("inflate"), "inflated cube: " + cube);
                double[] bounds = cube.bounds();
                assertTrue(contains(envelope, bounds), cube + " leaves the envelope of " + name + ": "
                        + Arrays.toString(bounds) + ", not inside " + Arrays.toString(envelope));
                reached = reached == null ? bounds : union(reached, bounds);
            }
            for (int side = 0; side < SIDES.size(); side++) {
                assertEquals(envelope[side], reached[side], TOLERANCE,
                        name + " does not touch the " + SIDES.get(side) + " side of its envelope");
            }
        }
        assertEquals(1535, ALL_CUBES.size(), "cubes in " + GEO);
    }

    /**
     * Ogni osso prende i texel della sua fascia: il telaio sopra, poi le decalcomanie, trasparenti finche' non hanno un
     * disegno, poi i quattro stati, uno sotto l'altro. Una toppa e' di una faccia sola, o di una faccia e della sua
     * copia specchiata, e due toppe diverse non hanno texel in comune.
     */
    @Test
    void atlasRegionsHoldTheirOwnPatches() throws IOException {
        Map<Patch, List<Face>> patches = new LinkedHashMap<>();
        for (Cube cube : ALL_CUBES) {
            Matcher m = STATE_BONE.matcher(cube.bone());
            int from = 0;
            int to = DECAL_ROWS_FROM;
            if (m.matches()) {
                from = STATE_ROWS_FROM + ROWS_PER_STATE * Integer.parseInt(m.group(1));
                to = from + ROWS_PER_STATE;
            } else if (cube.bone().endsWith("_decal")) {
                from = DECAL_ROWS_FROM;
                to = STATE_ROWS_FROM;
            }
            for (Face face : cube.faces()) {
                assertTrue(face.patch().v0() >= from && face.patch().v1() <= to,
                        face + " leaves the rows " + from + ".." + (to - 1) + " of its bone");
                patches.computeIfAbsent(face.patch(), patch -> new ArrayList<>()).add(face);
            }
        }
        int shared = 0;
        Patch[][] owners = new Patch[ATLAS_SIZE][ATLAS_SIZE];
        for (Map.Entry<Patch, List<Face>> entry : patches.entrySet()) {
            Patch patch = entry.getKey();
            List<Face> faces = entry.getValue();
            if (faces.size() > 1) {
                assertTrue(faces.size() == 2 && faces.get(0).flipped() != faces.get(1).flipped(),
                        "one patch for faces that are not a face and its mirrored copy: " + faces);
                shared++;
            }
            for (int v = patch.v0(); v < patch.v1(); v++) {
                for (int u = patch.u0(); u < patch.u1(); u++) {
                    assertNull(owners[v][u], "overlapping patches, the other is " + patch);
                    owners[v][u] = patch;
                }
            }
        }
        assertEquals(4781, patches.size(), "patches in the atlas");
        assertEquals(2620, shared, "patches used by a face and its mirrored copy");

        assertDecal("pieceTorso_decal", new Patch(0, 224, 14, 238));
        assertDecal("pieceLeftArm_decal", new Patch(14, 224, 28, 238));
    }

    /**
     * La cella (design exoframe pesante §4.4): la faccia di dietro del suo cubo e' tutta accesa nella maschera, e
     * dietro di lei, in ogni osso e in ogni stato, ci sono solo le sei lamelle, che la lasciano vedere negli spazi fra
     * l'una e l'altra. Che i texel accesi siano quelli dell'atlante lo prova {@link GlowMaskTest}.
     */
    @Test
    void cellFaceIsLitBehindTheSlats() throws IOException {
        Cube cell = cube("frameBody", CELL_INDEX);
        assertArrayEquals(CELL, cell.box(), TOLERANCE, "the cell cube, " + cell);
        List<Patch> south = cell.faces().stream()
                .filter(face -> face.side().equals("south")).map(Face::patch).toList();
        assertEquals(List.of(CELL_PATCH), south, "south face of the cell");
        assertAlpha(255, image(MASK), CELL_PATCH, "the cell in " + MASK);

        List<Cube> behind = ALL_CUBES.stream().filter(cube -> intersect(cube.bounds(), BEHIND_CELL)).toList();
        assertEquals("[frameBody 23, frameBody 24, frameBody 25, frameBody 26, frameBody 27, frameBody 28]",
                behind.toString(), "cubes behind the cell: only its slats");
        for (int i = 0; i < SLATS_X.length; i++) {
            assertArrayEquals(new double[] {SLATS_X[i], 17.5, 3, SLATS_X[i] + 0.25, 19, 3.25}, behind.get(i).bounds(),
                    TOLERANCE, "slat of the cell, " + behind.get(i));
        }
    }

    /**
     * La mano e l'avambraccio (design exoframe pesante §16), dai due lati: il taglio della mano prende i 6 cubi che
     * stanno fermi, con un quarto di pixel di margine sotto e sopra, e altri 8 sono nelle dita e 2 nel pollice; dei
     * pezzi del braccio nella mano entra solo la piastra delle nocche, di 0,25 px nel dente della staffa del pollice;
     * nel cavo dove passa il manico non entra nulla; e sotto il gomito i pezzi arrivano davanti a z -2,75.
     */
    @Test
    void handAndForearmKeepTheGripFree() {
        for (String side : List.of("Right", "Left")) {
            String arm = "frame" + side + "Arm";
            double[] hollow = side.equals("Right") ? HOLLOW : mirror(HOLLOW);
            List<Cube> still = cubes(arm).stream().filter(cube -> cube.bounds()[4] <= HAND_CUT).toList();
            assertEquals(6, still.size(), "cubes of " + arm + " ending at y <= " + HAND_CUT);
            assertEquals(14, still.stream().mapToDouble(cube -> cube.bounds()[4]).max().orElseThrow(), TOLERANCE,
                    "top of the hand of " + arm);
            assertEquals(14.5, cubes(arm).stream().filter(cube -> !still.contains(cube))
                    .mapToDouble(cube -> cube.bounds()[4]).min().orElseThrow(), TOLERANCE,
                    "lowest top above the hand of " + arm);
            assertEquals(8, cubes(arm + "_fingers").size(), "cubes of the fingers of " + arm);
            assertEquals(2, cubes(arm + "_thumb").size(), "cubes of the thumb of " + arm);
            List<Cube> hand = new ArrayList<>(still);
            hand.addAll(cubes(arm + "_fingers"));
            hand.addAll(cubes(arm + "_thumb"));
            assertEquals(List.of(), hand.stream().filter(cube -> intersect(cube.bounds(), hollow)).toList(),
                    "cubes of the open hand of " + arm + " in the hollow of the grip");
            for (int state = 0; state < STATES; state++) {
                String piece = "piece" + side + "Arm_s" + state;
                List<Cube> cubes = new ArrayList<>(cubes(piece + "_p1"));
                cubes.addAll(cubes(piece + "_p2"));
                cubes.addAll(cubes(piece + "_n"));
                List<String> entering = new ArrayList<>();
                for (Cube cube : cubes) {
                    for (Cube part : hand) {
                        if (intersect(cube.bounds(), part.bounds())) {
                            entering.add(cube + " enters " + part + " by " + depth(cube.bounds(), part.bounds()));
                        }
                    }
                }
                assertEquals(List.of(piece + "_p2 6 enters " + arm + " 18 by 0.25"), entering,
                        "cubes of " + piece + " in the hand: only the knuckle guard, in the lug of the thumb");
                assertEquals(List.of(), cubes.stream().filter(cube -> intersect(cube.bounds(), hollow)).toList(),
                        "cubes of " + piece + " in the hollow of the grip");
                assertEquals(-2.75, cubes.stream().filter(cube -> cube.bounds()[1] < ELBOW_Y)
                        .mapToDouble(cube -> cube.bounds()[2]).min().orElseThrow(), TOLERANCE,
                        "front of " + piece + " below the elbow");
            }
        }
    }

    /**
     * Il pilota (design exoframe pesante §14.6) non tocca nessun cubo di nessun osso, e gli restano attorno mezzo pixel
     * dei suoi alla testa e un quarto al busto e alle braccia. Dei cubi ruotati si conta la scatola che li contiene,
     * piu' larga del vero: vale anche cosi'.
     */
    @Test
    void pilotBoxesStayClear() {
        for (PilotBox part : PILOT) {
            for (Cube cube : ALL_CUBES) {
                assertFalse(intersect(cube.bounds(), part.inTheSuit()), cube + " enters the space of the pilot's "
                        + part.name() + ": " + Arrays.toString(cube.bounds()));
            }
        }
    }

    /**
     * La finestra (design exoframe pesante §4.5): del telaio la attraversano solo due sbarre e due montanti, e fra
     * loro, guardando dritto davanti dal posto del pilota, restano liberi 17,75 pixel quadrati su 27, cosi' il pilota
     * si vede. Con il torso montato, in ogni stato, le due zone dipinte insieme la chiudono tutta.
     */
    @Test
    void windowShowsThePilotUntilTheTorsoClosesIt() {
        List<Cube> bars = ALL_CUBES.stream()
                .filter(cube -> cube.bone().startsWith("frame") && intersect(cube.bounds(), WINDOW)).toList();
        assertEquals("[frameBody 0, frameBody 1, frameBody 2, frameBody 3]", bars.toString(),
                "cubes of the frame in the window");
        assertEquals(17.75, openWindow(bars), "square pixels of the window left open by the bare frame");
        for (int state = 0; state < STATES; state++) {
            List<Cube> torso = new ArrayList<>(cubes("pieceTorso_s" + state + "_p1"));
            torso.addAll(cubes("pieceTorso_s" + state + "_p2"));
            assertEquals(0, openWindow(torso), "square pixels of the window left open by the torso, state " + state);
        }
    }

    /**
     * La luce sta solo su cubi dritti e non dipinti: nessun texel acceso su un cubo ruotato, su una zona che prende il
     * colore scelto dal giocatore o su una decalcomania.
     */
    @Test
    void lightStaysOffRotatedAndPaintedCubes() throws IOException {
        BufferedImage mask = image(MASK);
        for (Cube cube : ALL_CUBES) {
            if (cube.rotated() || cube.bone().matches(".*_(p1|p2|decal)")) {
                for (Face face : cube.faces()) {
                    assertAlpha(0, mask, face.patch(), face + " in " + MASK);
                }
            }
        }
    }

    /** Il vertice di x minima, y massima e z minima di un cubo: dov'e' nel file e dove va quando il cubo gira. */
    private static void assertUpperVertex(Cube cube, double[] inTheFile, double[] turned) {
        double[] box = cube.box();
        double[] vertex = {box[0], box[4], box[2]};
        assertArrayEquals(inTheFile, vertex, TOLERANCE, "vertex of " + cube + " in the file");
        assertArrayEquals(turned, turned(cube.json(), vertex), TOLERANCE, "the same vertex of " + cube + ", turned");
    }

    /** L'osso di una decalcomania ha una faccia sola, sulla toppa data, tutta trasparente nell'atlante. */
    private static void assertDecal(String bone, Patch patch) throws IOException {
        assertEquals(List.of(patch), cubes(bone).stream().flatMap(cube -> cube.faces().stream()).map(Face::patch)
                .toList(), "patches of " + bone);
        assertAlpha(0, image(ATLAS), patch, bone + " in " + ATLAS);
    }

    /** Ogni texel della toppa ha nell'immagine l'alfa dato. */
    private static void assertAlpha(int alpha, BufferedImage image, Patch patch, String what) {
        for (int v = patch.v0(); v < patch.v1(); v++) {
            for (int u = patch.u0(); u < patch.u1(); u++) {
                assertEquals(alpha, image.getRGB(u, v) >>> 24, "alpha of texel u=" + u + ", v=" + v + " of " + what);
            }
        }
    }

    /**
     * Quanta finestra, in pixel quadrati, resta libera guardando dritto lungo z attraverso i cubi dati. I cubi ruotati
     * non contano: il loro contorno non e' un rettangolo, e quelli del torso non servono a chiuderla.
     */
    private static double openWindow(List<Cube> cubes) {
        int open = 0;
        for (double x = WINDOW[0]; x < WINDOW[3]; x += WINDOW_STEP) {
            for (double y = WINDOW[1]; y < WINDOW[4]; y += WINDOW_STEP) {
                double[] cell = {x, y, WINDOW[2], x + WINDOW_STEP, y + WINDOW_STEP, WINDOW[5]};
                if (cubes.stream().noneMatch(cube -> !cube.rotated() && intersect(cube.bounds(), cell))) {
                    open++;
                }
            }
        }
        return open * WINDOW_STEP * WINDOW_STEP;
    }

    /**
     * L'ingombro di un osso dalla tabella, specchiato in x per il lato sinistro; null per un osso senza cubi. Fallisce
     * per un osso che la tabella non copre.
     */
    private static double[] envelope(String bone) {
        String row = anyState(bone);
        if (ENVELOPES.containsKey(row)) {
            return ENVELOPES.get(row);
        }
        String right = row.replace("Left", "Right");
        assertTrue(!right.equals(row) && ENVELOPES.containsKey(right), "no envelope for " + bone);
        double[] envelope = ENVELOPES.get(right);
        return envelope == null ? null : mirror(envelope);
    }

    /** Il nome dell'osso con {@code _s*_} al posto dello stato, come nelle tabelle. */
    private static String anyState(String bone) {
        return bone.replaceFirst("_s[0-3]_", "_s*_");
    }

    /**
     * Il cubo specchiato in x: nell'osso dell'altro lato o, per la testa e il busto, nello stesso osso. Le scatole si
     * confrontano entro la tolleranza: arrotondate, due misure uguali possono finire ai due lati di un mezzo.
     */
    private static Cube twin(Cube cube) {
        String bone = cube.bone().contains("Right")
                ? cube.bone().replace("Right", "Left") : cube.bone().replace("Left", "Right");
        double[] mirrored = mirror(cube.box());
        for (Cube other : cubes(bone)) {
            if (contains(mirrored, other.box()) && contains(other.box(), mirrored)) {
                return other;
            }
        }
        return fail(cube + " has no mirror image in " + bone);
    }

    /** Lo specchio in x di una scatola {x0, y0, z0, x1, y1, z1}. */
    private static double[] mirror(double[] box) {
        return new double[] {-box[3], box[1], box[2], -box[0], box[4], box[5]};
    }

    /** Vero se la seconda scatola sta nella prima, entro la tolleranza. */
    private static boolean contains(double[] outer, double[] inner) {
        for (int axis = 0; axis < 3; axis++) {
            if (inner[axis] < outer[axis] - TOLERANCE || inner[axis + 3] > outer[axis + 3] + TOLERANCE) {
                return false;
            }
        }
        return true;
    }

    /** La scatola piu' piccola che contiene le due. */
    private static double[] union(double[] a, double[] b) {
        double[] union = new double[6];
        for (int axis = 0; axis < 3; axis++) {
            union[axis] = Math.min(a[axis], b[axis]);
            union[axis + 3] = Math.max(a[axis + 3], b[axis + 3]);
        }
        return union;
    }

    /** Di quanto due scatole entrano l'una nell'altra, sull'asse dove entrano meno; zero o meno se sono staccate. */
    private static double depth(double[] a, double[] b) {
        double depth = Double.MAX_VALUE;
        for (int axis = 0; axis < 3; axis++) {
            depth = Math.min(depth, Math.min(a[axis + 3], b[axis + 3]) - Math.max(a[axis], b[axis]));
        }
        return depth;
    }

    private static boolean intersect(double[] a, double[] b) {
        return depth(a, b) > TOUCH;
    }

    /**
     * Dove va un punto di un cubo quando il gioco lo disegna. Un cubo ruotato gira attorno al suo perno di (-rx, +ry,
     * -rz) nelle coordinate del file, un asse alla volta; qui solo x e z, gli unici che la geometria usa.
     */
    private static double[] turned(JsonObject cube, double[] point) {
        if (!cube.has("rotation")) {
            return point;
        }
        double[] angle = vec(cube, "rotation");
        double[] pivot = vec(cube, "pivot");
        double aboutX = Math.toRadians(-angle[0]);
        double aboutZ = Math.toRadians(-angle[2]);
        double x = point[0] - pivot[0];
        double y = (point[1] - pivot[1]) * Math.cos(aboutX) - (point[2] - pivot[2]) * Math.sin(aboutX);
        double z = (point[1] - pivot[1]) * Math.sin(aboutX) + (point[2] - pivot[2]) * Math.cos(aboutX);
        return new double[] {pivot[0] + x * Math.cos(aboutZ) - y * Math.sin(aboutZ),
            pivot[1] + x * Math.sin(aboutZ) + y * Math.cos(aboutZ), pivot[2] + z};
    }

    /** Lo stesso cubo con la UV di ogni faccia piu' in basso di tante righe. */
    private static JsonObject lowered(JsonObject cube, int rows) {
        JsonObject lowered = cube.deepCopy();
        for (Map.Entry<String, JsonElement> face : lowered.getAsJsonObject("uv").entrySet()) {
            JsonArray uv = face.getValue().getAsJsonObject().getAsJsonArray("uv");
            uv.set(1, new JsonPrimitive(uv.get(1).getAsInt() + rows));
        }
        return lowered;
    }

    /** Nome, genitore e perno di un osso. */
    private static String outline(JsonObject bone) {
        String parent = bone.has("parent") ? bone.get("parent").getAsString() : "-";
        return bone.get("name").getAsString() + " parent " + parent + " pivot " + Arrays.toString(vec(bone, "pivot"));
    }

    /** I cubi di un osso, che deve esserci. */
    private static List<Cube> cubes(String bone) {
        List<Cube> cubes = CUBES.get(bone);
        assertNotNull(cubes, "missing bone " + bone);
        return cubes;
    }

    /** Il cubo in quella posizione dell'osso, che deve esserci. */
    private static Cube cube(String bone, int index) {
        assertTrue(index < cubes(bone).size(), "no cube " + index + " in " + bone);
        return cubes(bone).get(index);
    }

    private static double[] vec(JsonObject object, String key) {
        JsonArray array = object.getAsJsonArray(key);
        assertNotNull(array, "missing " + key + " in " + object);
        assertEquals(3, array.size(), key + " of " + object);
        return new double[] {array.get(0).getAsDouble(), array.get(1).getAsDouble(), array.get(2).getAsDouble()};
    }

    /** La geometria del file, dopo averne controllato il formato. */
    private static JsonObject geometry(String path, String regenerate) {
        try (InputStream in = HeavyGeometryTest.class.getResourceAsStream(path)) {
            assertNotNull(in, "missing resource: " + path + " (regenerate with " + regenerate + ")");
            try (Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
                assertEquals("1.12.0", root.get("format_version").getAsString(), "format_version of " + path);
                JsonArray geometries = root.getAsJsonArray("minecraft:geometry");
                assertEquals(1, geometries.size(), "geometries in " + path);
                return geometries.get(0).getAsJsonObject();
            }
        } catch (IOException e) {
            throw new UncheckedIOException("unreadable resource: " + path, e);
        }
    }

    /** Le ossa di una geometria, nell'ordine del file, in una lista che non si modifica. */
    private static List<JsonObject> bones(JsonObject geometry) {
        return geometry.getAsJsonArray("bones").asList().stream().map(JsonElement::getAsJsonObject).toList();
    }

    /** I cubi per nome dell'osso, in una mappa che non si modifica; fallisce per un nome ripetuto. */
    private static Map<String, List<Cube>> cubesByBone(List<JsonObject> bones) {
        Map<String, List<Cube>> byBone = new LinkedHashMap<>();
        for (JsonObject bone : bones) {
            String name = bone.get("name").getAsString();
            List<Cube> cubes = new ArrayList<>();
            if (bone.has("cubes")) {
                for (JsonElement cube : bone.getAsJsonArray("cubes")) {
                    cubes.add(Cube.of(name, cubes.size(), cube.getAsJsonObject()));
                }
            }
            assertNull(byBone.put(name, Collections.unmodifiableList(cubes)), "duplicate bone " + name);
        }
        return Collections.unmodifiableMap(byBone);
    }

    /**
     * Quanti cubi ha ogni osso nella geometria di una corporatura, per nome dell'osso, in una mappa che non si
     * modifica. E' pubblico, con la classe, per la prova delle regioni che si dipingono, {@code PaintRegionsTest}: sta
     * con le regole della stazione, in un altro package, e conta le zone con questo lettore.
     */
    public static Map<String, Integer> cubeCounts(FrameBuild build) {
        Map<String, List<Cube>> cubes = switch (build) {
            case STANDARD -> cubesByBone(MOD_BONES);
            case HEAVY -> CUBES;
        };
        Map<String, Integer> counts = new LinkedHashMap<>();
        cubes.forEach((bone, itsCubes) -> counts.put(bone, itsCubes.size()));
        return Collections.unmodifiableMap(counts);
    }

    private static BufferedImage image(String path) throws IOException {
        try (InputStream in = HeavyGeometryTest.class.getResourceAsStream(path)) {
            assertNotNull(in, "missing resource: " + path + " (regenerate with " + REGENERATE + ")");
            BufferedImage image = ImageIO.read(in);
            assertNotNull(image, "unreadable image: " + path);
            return image;
        }
    }

    /**
     * Un cubo della geometria: il suo osso, la posizione nell'osso, il JSON, la scatola {x0, y0, z0, x1, y1, z1} del
     * file, senza la rotazione, e quella allineata agli assi che lo contiene una volta girato.
     */
    private record Cube(String bone, int index, JsonObject json, double[] box, double[] bounds) {

        static Cube of(String bone, int index, JsonObject json) {
            double[] origin = vec(json, "origin");
            double[] size = vec(json, "size");
            double[] box = {origin[0], origin[1], origin[2],
                origin[0] + size[0], origin[1] + size[1], origin[2] + size[2]};
            double[] bounds = null;
            for (int corner = 0; corner < 8; corner++) {
                double[] p = turned(json, new double[] {box[(corner & 1) * 3], box[1 + (corner >> 1 & 1) * 3],
                    box[2 + (corner >> 2) * 3]});
                double[] point = {p[0], p[1], p[2], p[0], p[1], p[2]};
                bounds = bounds == null ? point : union(bounds, point);
            }
            return new Cube(bone, index, json, box, bounds);
        }

        boolean rotated() {
            return json.has("rotation");
        }

        /** Le facce che il file disegna, con la loro toppa dell'atlante. */
        List<Face> faces() {
            JsonObject uv = json.getAsJsonObject("uv");
            assertNotNull(uv, "no UV by face in " + this);
            return uv.entrySet().stream().map(side -> Face.of(this, side.getKey(), side.getValue().getAsJsonObject()))
                    .toList();
        }

        @Override
        public String toString() {
            return bone + " " + index;
        }
    }

    /** Una faccia di un cubo: il lato, la toppa e se la prende specchiata (larghezza della UV negativa). */
    private record Face(Cube cube, String side, Patch patch, boolean flipped) {

        static Face of(Cube cube, String side, JsonObject json) {
            int u = texels(json, "uv", 0);
            int v = texels(json, "uv", 1);
            int width = texels(json, "uv_size", 0);
            int height = texels(json, "uv_size", 1);
            return new Face(cube, side, new Patch(Math.min(u, u + width), Math.min(v, v + height),
                    Math.max(u, u + width), Math.max(v, v + height)), width < 0);
        }

        /** Una misura della UV, che deve essere un numero intero di texel. */
        private static int texels(JsonObject json, String key, int index) {
            return json.getAsJsonArray(key).get(index).getAsBigDecimal().intValueExact();
        }

        @Override
        public String toString() {
            return cube + " " + side + " " + patch;
        }
    }

    /** Un rettangolo dell'atlante, in texel: gli estremi {@code u1} e {@code v1} sono fuori. */
    private record Patch(int u0, int v0, int u1, int v1) {
    }

    /** Una parte del pilota, {x0, y0, z0, x1, y1, z1} in pixel del giocatore, con il margine da lasciarle attorno. */
    private record PilotBox(String name, double[] box, double margin) {

        /** La scatola con il suo margine, dove il pilota sta dentro la tuta, in pixel del modello. */
        double[] inTheSuit() {
            double[] inTheSuit = new double[6];
            for (int side = 0; side < 6; side++) {
                double grown = box[side] + (side < 3 ? -margin : margin);
                inTheSuit[side] = (side % 3 == 1 ? grown + PILOT_RAISE_PX : grown) / SUIT_SCALE;
            }
            return inTheSuit;
        }
    }
}
