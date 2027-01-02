package com.toxineren.exoframes.compat.impl.client;

import static com.toxineren.exoframes.compat.impl.client.RendererBench.PLACE_LIGHT;
import static com.toxineren.exoframes.compat.impl.client.RendererBench.allocate;
import static com.toxineren.exoframes.compat.impl.client.RendererBench.baseModel;
import static com.toxineren.exoframes.compat.impl.client.RendererBench.corners;
import static com.toxineren.exoframes.compat.impl.client.RendererBench.difference;
import static com.toxineren.exoframes.compat.impl.client.RendererBench.forget;
import static com.toxineren.exoframes.compat.impl.client.RendererBench.maskOf;
import static com.toxineren.exoframes.compat.impl.client.RendererBench.name;
import static com.toxineren.exoframes.compat.impl.client.RendererBench.put;
import static com.toxineren.exoframes.compat.impl.client.RendererBench.set;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.toxineren.exoframes.compat.Ids;
import com.toxineren.exoframes.compat.SuitBones;
import com.toxineren.exoframes.compat.client.OpeningBones;
import com.toxineren.exoframes.compat.client.SuitBoneRules;
import com.toxineren.exoframes.compat.client.SuitView;
import com.toxineren.exoframes.compat.client.SuitView.PieceView;
import com.toxineren.exoframes.compat.impl.client.RendererBench.Drawing;
import com.toxineren.exoframes.compat.impl.client.RendererBench.Face;
import com.toxineren.exoframes.compat.impl.client.RendererBench.MaskFile;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.frame.FrameBuild;
import com.toxineren.exoframes.core.frame.SuitOpening;
import com.toxineren.exoframes.core.frame.SuitOpening.Pose;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.cache.object.GeoCube;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

/**
 * La posa che il renderer da' alle ossa prima di disegnare, cioe' il limite della testa della tuta (design exoframe
 * pesante §3.2, §10.3) e la tuta che si apre (design M4 §23.4), e cio' che disegna nelle due passate (design moduli
 * §15.2).
 * <ul>
 * <li>Il renderer del pesante copia la testa dal modello di base come fa GeckoLib e poi non la lascia guardare in giu'
 * oltre 20 gradi; verso l'alto e di lato resta com'e', e il modello di base non si tocca. Il renderer del telaio di
 * oggi copia la testa intera.</li>
 * <li>Le ossa sono le stesse per tutte le tute di una corporatura, e tengono cio' che si e' scritto: dopo una tuta
 * aperta una ferma deve averle tutte a riposo, e la passata delle luci, che rifa' la posa, deve ritrovare gli stessi
 * numeri.</li>
 * <li>La passata delle luci ridisegna tutti e soli i cubi con un texel acceso nella maschera, e dopo una ricarica delle
 * risorse quelli della maschera nuova; ogni tuta si disegna come se fosse la prima.</li>
 * </ul>
 * Il test chiama i metodi veri del renderer, {@code applyBaseTransformations} per la posa e {@code reRender} per una
 * passata intera, e non solo le funzioni del limite e del movimento: un renderer che si dimentica di chiamarle lo fa
 * fallire (design exoframe pesante §10.3).
 * <p>
 * Gira senza il gioco ({@link RendererBench}). Il renderer nasce senza costruttore, e cio' che il metodo legge si mette
 * per riflessione ({@link #renderer}): la corporatura, il modello con le ossa che il movimento scrive, sotto i loro
 * padri, e la posa. Gli altri campi restano vuoti, e GeckoLib copia solo le ossa che ci sono. Il modello di base e' un
 * {@code HumanoidModel} fatto da una radice con le sette parti, vuote. Guardare in giu' e' una xRot positiva della
 * parte, che GeckoLib copia nell'osso con il segno cambiato: una rotX negativa. Il test sta nel package del renderer,
 * da cui il metodo protetto si chiama.
 * <p>
 * Per le passate intere ({@link #drawing}, {@link #draw}) la geometria e la maschera sono i file veri. Quali cubi sono
 * accesi lo conta il test, sull'immagine della maschera.
 */
class SuitRendererImplTest {
    /** Lo scarto ammesso sugli angoli calcolati, in radianti. */
    private static final double TOLERANCE = 1e-5;

    /** Il beccheggio a cui il pesante ferma la testa (design exoframe pesante §3.2). */
    private static final double HEAVY_LIMIT_DEG = 20;

    /** I numeri di un osso a riposo ({@link #numbers}); fra {@code Float} uno zero negativo non e' uguale. */
    private static final List<Float> REST = List.of(0f, 0f, 0f, 0f, 0f, 0f);

    /** I padri delle ossa che il movimento scrive, ciascuno con il campo di {@code GeoArmorRenderer} che lo tiene. */
    private static final Map<String, String> PARENTS = Map.of(SuitBones.ARMOR_HEAD, "head",
            SuitBones.ARMOR_RIGHT_ARM, "rightArm", SuitBones.ARMOR_LEFT_ARM, "leftArm");

    @AfterEach
    void forgetTheGeometries() throws ReflectiveOperationException {
        forget();
    }

    @Test
    void heavyRendererHoldsTheHeadAtTwentyDegreesDown() throws ReflectiveOperationException {
        HumanoidModel<LivingEntity> base = baseModel(60, 30, 10);
        GeoBone heavy = headAfter(FrameBuild.HEAVY, base);
        GeoBone standard = headAfter(FrameBuild.STANDARD, base);

        assertEquals(Math.toRadians(-HEAVY_LIMIT_DEG), heavy.getRotX(), TOLERANCE, "pitch of the heavy head");
        assertEquals(standard.getRotY(), heavy.getRotY(), "yaw of the heavy head, as the standard renderer gives it");
        assertEquals(standard.getRotZ(), heavy.getRotZ(), "roll of the heavy head, as the standard renderer gives it");
        assertEquals((float) Math.toRadians(60), base.head.xRot, "pitch of the base model's head");
        assertEquals((float) Math.toRadians(30), base.head.yRot, "yaw of the base model's head");
        assertEquals((float) Math.toRadians(10), base.head.zRot, "roll of the base model's head");
    }

    @Test
    void heavyRendererLeavesSmallerPitchesAndUpwardsAlone() throws ReflectiveOperationException {
        // in giu' 20, 10 e 0; in su 30 e 90
        for (double down : new double[] {20, 10, 0, -30, -90}) {
            HumanoidModel<LivingEntity> base = baseModel(down, 0, 0);
            GeoBone heavy = headAfter(FrameBuild.HEAVY, base);
            assertEquals(-base.head.xRot, heavy.getRotX(), TOLERANCE, "pitch of the heavy head at " + down + " down");
        }
    }

    @Test
    void standardRendererKeepsTheFullPitch() throws ReflectiveOperationException {
        GeoBone standard = headAfter(FrameBuild.STANDARD, baseModel(60, 0, 0));
        assertEquals(Math.toRadians(-60), standard.getRotX(), TOLERANCE, "pitch of the standard head");
    }

    /** Una tuta ferma accanto a una aperta: lo stesso renderer disegna prima quella aperta, e poi quella ferma. */
    @Test
    void aStillSuitAfterAnOpenOneIsAtRest() throws ReflectiveOperationException {
        for (FrameBuild build : FrameBuild.values()) {
            SuitRendererImpl renderer = renderer(build);

            pose(renderer, baseModel(0, 0, 0), SuitOpening.still(build, 100)).forEach((bone, numbers) -> {
                if (build == FrameBuild.HEAVY || bone.startsWith("piece")) {
                    assertNotEquals(REST, numbers, "premise: " + build + " " + bone + " of the open suit");
                }
            });

            pose(renderer, baseModel(0, 0, 0), Pose.REST).forEach((bone, numbers) ->
                    assertEquals(REST, numbers, build + " " + bone + " of a still suit after an open one"));
        }
    }

    /** GeckoLib rifa' la posa due volte per disegno, per la tuta e per le luci: la seconda non si somma alla prima. */
    @Test
    void bothPassesWriteTheSameNumbers() throws ReflectiveOperationException {
        for (FrameBuild build : FrameBuild.values()) {
            SuitRendererImpl renderer = renderer(build);
            Pose half = SuitOpening.still(build, 50);

            Map<String, List<Float>> suit = pose(renderer, baseModel(0, 0, 0), half);

            assertNotEquals(REST, suit.get("pieceRightArm_s0_p1"), "premise: " + build + " half open");
            assertEquals(suit, pose(renderer, baseModel(0, 0, 0), half), build + " in the pass of the lights");
        }
    }

    /**
     * Con le braccia del corpo gia' girate e spostate, come in un colpo, le ossa di primo livello restano quelle di una
     * tuta ferma, e le loro figlie si aprono come con le braccia giu': i due movimenti si sommano.
     */
    @Test
    void theOpeningAddsToTheArmPose() throws ReflectiveOperationException {
        HumanoidModel<LivingEntity> swinging = baseModel(0, 0, 0);
        swinging.rightArm.setPos(-4f, 3f, 1f);
        swinging.rightArm.setRotation(-1.2f, 0.3f, 0.1f);
        swinging.leftArm.setPos(6f, 3.5f, -1f);
        swinging.leftArm.setRotation(0.5f, 0.2f, -0.1f);
        for (FrameBuild build : FrameBuild.values()) {
            SuitRendererImpl renderer = renderer(build);
            Pose open = SuitOpening.still(build, 100);
            Map<String, List<Float>> armsDown = pose(renderer, baseModel(0, 0, 0), open);
            pose(renderer, swinging, Pose.REST);
            List<Float> right = numbers(bone(renderer, SuitBones.ARMOR_RIGHT_ARM));
            List<Float> left = numbers(bone(renderer, SuitBones.ARMOR_LEFT_ARM));

            assertNotEquals(REST, right, "premise: the right arm of the body swings");
            assertNotEquals(REST, armsDown.get("pieceRightArm_s0_p1"), "premise: " + build + " open");

            assertEquals(armsDown, pose(renderer, swinging, open), build + " opening with the arms swinging");

            assertEquals(right, numbers(bone(renderer, SuitBones.ARMOR_RIGHT_ARM)), build + " right arm of the body");
            assertEquals(left, numbers(bone(renderer, SuitBones.ARMOR_LEFT_ARM)), build + " left arm of the body");
        }
    }

    /**
     * La passata delle luci ridisegna solo cubi con almeno un texel acceso, una volta ciascuno: a luce piena e con i
     * loro colori se le luci sono accese, scuri e con la luce del posto se sono spente.
     */
    @Test
    void glowPassDrawsOnlyCubesWithALitTexel() throws ReflectiveOperationException, IOException {
        for (FrameBuild build : FrameBuild.values()) {
            MaskFile mask = new MaskFile(maskOf(build));
            SuitRendererImpl renderer = drawing(build, mask);
            BakedGeoModel model = load(build);
            for (Look look : looks(build)) {
                String what = build + " " + look.name();
                Drawing drawing = draw(renderer, look);
                List<Cube> cubes = cubes(model, drawing, mask);

                Set<String> dark = new TreeSet<>();
                for (Face face : drawing.lights()) {
                    Cube cube = cubes.stream().filter(drawn -> drawn.faces().contains(face.corners())).findFirst()
                            .orElseThrow();
                    if (cube.litTexels() == 0) {
                        dark.add(cube.bone());
                    }
                }
                assertEquals(Set.of(), dark, what + ": bones with a cube redrawn by the lights though none of its"
                        + " texels is lit");
                assertEquals(lit(cubes).stream().mapToInt(cube -> cube.faces().size()).sum(),
                        drawing.lights().size(), what + ": faces redrawn by the lights");

                boolean on = look.view().lit();
                for (Face face : drawing.lights()) {
                    assertEquals(on ? LightTexture.FULL_BRIGHT : PLACE_LIGHT, face.light(), what + ": light of a face");
                    assertEquals(on ? 0xFFFFFF : 0x383838, face.rgb(), what + ": color of a face");
                }
            }
        }
    }

    /**
     * La prima passata disegna ogni faccia con la luce del posto, a luci accese o spente, e con il colore del suo osso:
     * i due colori del pezzo del suo slot per le regioni che si dipingono, bianco per ogni altro. Ogni pezzo ha i suoi
     * due, tutti diversi.
     */
    @Test
    void firstPassGivesEveryBoneItsColour() throws ReflectiveOperationException, IOException {
        for (FrameBuild build : FrameBuild.values()) {
            MaskFile mask = new MaskFile(maskOf(build));
            SuitRendererImpl renderer = drawing(build, mask);
            BakedGeoModel model = load(build);
            for (int state = 0; state < SuitBones.STATES; state++) {
                Map<PieceSlot, PieceView> pieces = new EnumMap<>(PieceSlot.class);
                Map<String, Integer> painted = new HashMap<>();
                for (PieceSlot slot : PieceSlot.values()) {
                    PieceView piece = new PieceView(state, 0x201000 * (slot.ordinal() + 1), 0x002010 + slot.ordinal());
                    pieces.put(slot, piece);
                    painted.put(SuitBones.piece(slot, state, SuitBones.PRIMARY), piece.primaryRgb());
                    painted.put(SuitBones.piece(slot, state, SuitBones.SECONDARY), piece.secondaryRgb());
                }
                String what = build + " in state " + state;
                SuitView view = new SuitView(pieces, build, state % 2 == 0, Map.of(), false);
                Drawing drawing = draw(renderer, new Look(what, view, null, Pose.REST, baseModel(0, 0, 0)));

                Set<String> drawn = new HashSet<>();
                int at = 0;
                for (Cube cube : cubes(model, drawing, mask)) {
                    drawn.add(cube.bone());
                    for (Face face : drawing.suit().subList(at, at + cube.faces().size())) {
                        assertEquals(painted.getOrDefault(cube.bone(), 0xFFFFFF), face.rgb(),
                                what + ": color of a face of " + cube.bone());
                        assertEquals(PLACE_LIGHT, face.light(), what + ": light of a face of " + cube.bone());
                    }
                    at += cube.faces().size();
                }
                for (PieceSlot slot : PieceSlot.values()) {
                    assertTrue(drawn.contains(SuitBones.piece(slot, state, SuitBones.PRIMARY)),
                            "premise: the primary zone of the " + slot + " is drawn, " + what);
                }
            }
        }
    }

    /** Nessun cubo con un texel acceso manca dalla passata delle luci: quali sono lo dice la maschera, contata qui. */
    @Test
    void noLitCubeIsLeftOut() throws ReflectiveOperationException, IOException {
        for (FrameBuild build : FrameBuild.values()) {
            MaskFile mask = new MaskFile(maskOf(build));
            SuitRendererImpl renderer = drawing(build, mask);
            BakedGeoModel model = load(build);
            for (Look look : looks(build)) {
                String what = build + " " + look.name();
                Drawing drawing = draw(renderer, look);
                List<Cube> lit = lit(cubes(model, drawing, mask));
                assertNotEquals(List.of(), lit, "premise: " + what + " has lit cubes");

                List<List<Float>> redrawn = corners(drawing.lights());
                for (Cube cube : lit) {
                    assertEquals(cube.faces().size(), cube.faces().stream().filter(redrawn::contains).count(),
                            what + ": faces redrawn by the lights of a lit cube of " + cube.bone());
                }
            }
        }
    }

    /**
     * Le ossa sono le stesse per tutte le tute di una corporatura: dopo una tuta rotta, spenta, aperta e con le braccia
     * in un colpo, e dopo un braccio solo, ogni altra si disegna come se fosse la prima, nelle due passate.
     */
    @Test
    void nothingIsInheritedFromTheDrawBefore() throws ReflectiveOperationException, IOException {
        HumanoidModel<LivingEntity> swinging = baseModel(50, 20, 5);
        swinging.rightArm.setRotation(-1.2f, 0.3f, 0.1f);
        swinging.leftLeg.setPos(1f, 11f, 2f);
        for (FrameBuild build : FrameBuild.values()) {
            SuitView broken = new SuitView(armed(3, 0x112233), build, false, Map.of(), false);
            Look open = new Look("open, broken and unlit", broken, null, SuitOpening.still(build, 100), swinging);
            Look arm = new Look("left arm only", broken, PieceSlot.LEFT_ARM, Pose.REST, swinging);
            SuitRendererImpl used = drawing(build, new MaskFile(maskOf(build)));
            BakedGeoModel worn = load(build);
            for (Look look : looks(build)) {
                load(build);
                Drawing alone = draw(drawing(build, new MaskFile(maskOf(build))), look);
                put(geometry(build), worn);
                for (Look before : List.of(open, arm)) {
                    assertNotEquals("", difference(alone.suit(), draw(used, before).suit()),
                            "premise: " + build + " " + before.name() + " against " + look.name());
                }

                Drawing after = draw(used, look);

                String what = build + " " + look.name() + " after other draws";
                assertEquals("", difference(alone.suit(), after.suit()), what);
                assertEquals("", difference(alone.lights(), after.lights()), what + ", lights");
            }
        }
    }

    /**
     * Una ricarica delle risorse da' una geometria nuova e forse un'altra maschera: i cubi accesi sono quelli della
     * maschera nuova, che si legge una volta sola. Se non si legge, la passata delle luci ridisegna tutta la tuta.
     */
    @Test
    void reloadReadsTheMaskAgain() throws ReflectiveOperationException, IOException {
        for (FrameBuild build : FrameBuild.values()) {
            Look look = looks(build).get(1); // i sei pezzi integri
            MaskFile mask = new MaskFile(maskOf(build));
            SuitRendererImpl renderer = drawing(build, mask);
            BakedGeoModel model = load(build);
            Drawing drawing = draw(renderer, look);
            Cube chosen = cubes(model, drawing, mask).stream().filter(cube -> cube.litTexels() == 0
                    && cube.bone().equals(SuitBones.frame("Body"))).findFirst().orElseThrow();

            // un'altra maschera, che accende solo le toppe di un cubo che quella vera lascia spento
            mask.image = onlyLit(chosen, mask.image);
            assertEquals("", difference(drawing.lights(), draw(renderer, look).lights()), build + " before the reload");
            assertEquals(1, mask.reads, "times " + build + " read its mask in two draws");

            model = load(build);
            Drawing reloaded = draw(renderer, look);

            List<List<Float>> wanted = lit(cubes(model, reloaded, mask)).stream()
                    .flatMap(cube -> cube.faces().stream()).toList();
            assertEquals(List.of(), chosen.faces().stream().filter(face -> !wanted.contains(face)).toList(),
                    "premise: faces of the chosen cube of " + build + " that the new mask leaves dark");
            assertEquals(wanted, corners(reloaded.lights()), build + " lights after the reload");
            assertEquals(2, mask.reads, "times " + build + " read its mask after the reload");

            mask.image = null;
            load(build);
            Drawing unread = draw(renderer, look);

            assertEquals("", difference(corners(drawing.suit()), corners(unread.lights())),
                    build + " lights without a mask, against the whole suit");
        }
    }

    /** L'osso della testa dopo il metodo vero del renderer della corporatura data, con quel modello di base. */
    private static GeoBone headAfter(FrameBuild build, HumanoidModel<?> base) throws ReflectiveOperationException {
        SuitRendererImpl renderer = renderer(build);
        pose(renderer, base, Pose.REST);
        return bone(renderer, SuitBones.ARMOR_HEAD);
    }

    /**
     * Le ossa del movimento, per nome, con i loro numeri dopo una passata del renderer: il metodo vero, con quel
     * modello di base e la tuta aperta cosi'.
     */
    private static Map<String, List<Float>> pose(SuitRendererImpl renderer, HumanoidModel<?> base, Pose opening)
            throws ReflectiveOperationException {
        set(SuitRendererImpl.class, "opening", renderer, opening);
        renderer.applyBaseTransformations(base);
        Map<String, List<Float>> posed = new LinkedHashMap<>();
        for (String name : OpeningBones.BONES) {
            posed.put(name, numbers(bone(renderer, name)));
        }
        return posed;
    }

    /** Spostamento e rotazione di un osso, sui tre assi. */
    private static List<Float> numbers(GeoBone bone) {
        return List.of(bone.getPosX(), bone.getPosY(), bone.getPosZ(), bone.getRotX(), bone.getRotY(), bone.getRotZ());
    }

    private static GeoBone bone(SuitRendererImpl renderer, String name) {
        return renderer.getGeoModel().getBone(name).orElseThrow();
    }

    /**
     * Un renderer senza costruttore (vedi il Javadoc della classe) della corporatura data, con il suo modello e, sotto
     * i loro {@link #PARENTS}, le ossa di {@link OpeningBones#BONES}.
     */
    private static SuitRendererImpl renderer(FrameBuild build) throws ReflectiveOperationException {
        SuitRendererImpl renderer = allocate(SuitRendererImpl.class);
        SuitModel model = new SuitModel(build);
        set(GeoSuitRenderer.class, "build", renderer, build);
        set(GeoArmorRenderer.class, "model", renderer, model);
        for (Map.Entry<String, String> parent : PARENTS.entrySet()) {
            GeoBone bone = new GeoBone(null, parent.getKey(), false, null, null, null);
            for (String name : OpeningBones.BONES) {
                // frameRightArm e pieceRightArm_s0_p1 stanno sotto armorRightArm; l'elmo sotto armorHead
                if (name.replace("Helmet", "Head").contains(parent.getKey().substring("armor".length()))) {
                    bone.getChildBones().add(new GeoBone(bone, name, false, null, null, null));
                }
            }
            model.getAnimationProcessor().registerGeoBone(bone);
            set(GeoArmorRenderer.class, parent.getValue(), renderer, bone);
        }
        return renderer;
    }

    /** Le tute di prova: nuda, con i sei pezzi in ogni stato, a luci spente, aperta a meta', e un braccio solo. */
    private static List<Look> looks(FrameBuild build) {
        HumanoidModel<?> base = baseModel(0, 0, 0);
        List<Look> looks = new ArrayList<>();
        looks.add(new Look("bare", new SuitView(Map.of(), build, true, Map.of(), false), null, Pose.REST, base));
        for (int state = 0; state < SuitBones.STATES; state++) {
            SuitView view = new SuitView(armed(state, 0xFF8040), build, true, Map.of(), false);
            looks.add(new Look("in state " + state, view, null, Pose.REST, base));
        }
        SuitView unlit = new SuitView(armed(0, 0xFF8040), build, false, Map.of(), false);
        looks.add(new Look("unlit", unlit, null, Pose.REST, base));
        looks.add(new Look("unlit, half open", unlit, null, SuitOpening.still(build, 50), base));
        SuitView critical = new SuitView(armed(2, 0xFF8040), build, true, Map.of(), false);
        looks.add(new Look("right arm only", critical, PieceSlot.RIGHT_ARM, Pose.REST, base));
        return looks;
    }

    /** I sei pezzi in uno stato, con il colore dato e il suo opposto. */
    private static Map<PieceSlot, PieceView> armed(int state, int rgb) {
        Map<PieceSlot, PieceView> pieces = new EnumMap<>(PieceSlot.class);
        for (PieceSlot slot : PieceSlot.values()) {
            pieces.put(slot, new PieceView(state, rgb, ~rgb));
        }
        return pieces;
    }

    /** Un renderer senza costruttore che disegna la geometria vera della corporatura e legge la maschera data. */
    private static SuitRendererImpl drawing(FrameBuild build, MaskFile mask) throws ReflectiveOperationException {
        return RendererBench.drawing(SuitRendererImpl.class, build, new SuitModel(build),
                Ids.of("textures/entity/" + name(build) + "_glowmask.png"), SuitBoneRules.BONES, mask);
    }

    private static ResourceLocation geometry(FrameBuild build) {
        return Ids.of("geo/" + name(build) + ".geo.json");
    }

    private static BakedGeoModel load(FrameBuild build) throws ReflectiveOperationException {
        return RendererBench.load(geometry(build));
    }

    /** Le due passate di un disegno ({@link RendererBench#draw}). */
    private static Drawing draw(SuitRendererImpl renderer, Look look) throws ReflectiveOperationException {
        set(SuitRendererImpl.class, "view", renderer, look.view());
        set(SuitRendererImpl.class, "arm", renderer, look.arm());
        set(SuitRendererImpl.class, "opening", renderer, look.opening());
        return RendererBench.draw(renderer, look.base(), geometry(look.view().build()));
    }

    /**
     * I cubi che il disegno appena fatto mostra, nell'ordine di GeckoLib: a ciascuno le facce della prima passata, che
     * non ne salta, e i texel accesi che coprono, contati qui sulla maschera.
     */
    private static List<Cube> cubes(BakedGeoModel model, Drawing drawing, MaskFile mask) {
        List<Cube> cubes = new ArrayList<>();
        int faces = collect(model.topLevelBones(), corners(drawing.suit()), 0, mask.image, cubes);
        assertEquals(drawing.suit().size(), faces, "faces of the cubes of the visible bones");
        return cubes;
    }

    private static List<Cube> lit(List<Cube> cubes) {
        return cubes.stream().filter(cube -> cube.litTexels() > 0).toList();
    }

    private static int collect(List<GeoBone> bones, List<List<Float>> drawn, int from, BufferedImage mask,
            List<Cube> cubes) {
        int at = from;
        for (GeoBone bone : bones) {
            for (GeoCube cube : bone.isHidden() ? List.<GeoCube>of() : bone.getCubes()) {
                int faces = (int) Arrays.stream(cube.quads()).filter(quad -> quad != null).count();
                List<List<Float>> own = drawn.subList(at, at + faces);
                cubes.add(new Cube(bone.getName(), own, own.stream().mapToInt(face -> litTexels(face, mask)).sum()));
                at += faces;
            }
            if (!bone.isHidingChildren()) {
                at = collect(bone.getChildBones(), drawn, at, mask, cubes);
            }
        }
        return at;
    }

    private static int litTexels(List<Float> face, BufferedImage mask) {
        int[] patch = patch(face, mask);
        int lit = 0;
        for (int v = patch[1]; v < patch[3]; v++) {
            for (int u = patch[0]; u < patch[2]; u++) {
                lit += mask.getRGB(u, v) >>> 24 == 0 ? 0 : 1;
            }
        }
        return lit;
    }

    /** La toppa di una faccia, {u0, v0, u1, v1}: comincia e finisce fra un texel e l'altro. */
    private static int[] patch(List<Float> face, BufferedImage mask) {
        float u0 = 1;
        float v0 = 1;
        float u1 = 0;
        float v1 = 0;
        for (int corner = 0; corner < face.size(); corner += 5) {
            u0 = Math.min(u0, face.get(corner + 3));
            u1 = Math.max(u1, face.get(corner + 3));
            v0 = Math.min(v0, face.get(corner + 4));
            v1 = Math.max(v1, face.get(corner + 4));
        }
        return new int[] {Math.round(u0 * mask.getWidth()), Math.round(v0 * mask.getHeight()),
            Math.round(u1 * mask.getWidth()), Math.round(v1 * mask.getHeight())};
    }

    /** Una maschera della stessa grandezza, accesa solo sulle toppe di quel cubo. */
    private static BufferedImage onlyLit(Cube cube, BufferedImage like) {
        BufferedImage mask = new BufferedImage(like.getWidth(), like.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (List<Float> face : cube.faces()) {
            int[] patch = patch(face, mask);
            for (int v = patch[1]; v < patch[3]; v++) {
                for (int u = patch[0]; u < patch[2]; u++) {
                    mask.setRGB(u, v, 0xFFFF0000);
                }
            }
        }
        return mask;
    }

    /** Un disegno da provare: la vista, il braccio solo o null, quanto e' aperta la tuta e il modello di base. */
    private record Look(String name, SuitView view, PieceSlot arm, Pose opening, HumanoidModel<?> base) {
    }

    /** Un cubo disegnato: il suo osso, le sue facce e quanti texel accesi coprono. */
    private record Cube(String bone, List<List<Float>> faces, int litTexels) {
    }
}
