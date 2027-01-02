package com.toxineren.exoframes.compat.impl.client;

import static com.toxineren.exoframes.compat.impl.client.RendererBench.PLACE_LIGHT;
import static com.toxineren.exoframes.compat.impl.client.RendererBench.baseModel;
import static com.toxineren.exoframes.compat.impl.client.RendererBench.corners;
import static com.toxineren.exoframes.compat.impl.client.RendererBench.forget;
import static com.toxineren.exoframes.compat.impl.client.RendererBench.load;
import static com.toxineren.exoframes.compat.impl.client.RendererBench.maskOf;
import static com.toxineren.exoframes.compat.impl.client.RendererBench.name;
import static com.toxineren.exoframes.compat.impl.client.RendererBench.open;
import static com.toxineren.exoframes.compat.impl.client.RendererBench.set;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.toxineren.exoframes.compat.Ids;
import com.toxineren.exoframes.compat.ModuleBones;
import com.toxineren.exoframes.compat.ModuleBones.Bone;
import com.toxineren.exoframes.compat.ModuleBones.Part;
import com.toxineren.exoframes.compat.client.ModuleBoneRules;
import com.toxineren.exoframes.compat.client.SuitBoneRules;
import com.toxineren.exoframes.compat.client.SuitView;
import com.toxineren.exoframes.compat.client.SuitView.PieceView;
import com.toxineren.exoframes.compat.impl.SuitModelItem;
import com.toxineren.exoframes.compat.impl.client.RendererBench.Drawing;
import com.toxineren.exoframes.compat.impl.client.RendererBench.Face;
import com.toxineren.exoframes.compat.impl.client.RendererBench.MaskFile;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.frame.FrameBuild;
import com.toxineren.exoframes.core.frame.SuitOpening;
import com.toxineren.exoframes.core.frame.SuitOpening.Pose;
import com.toxineren.exoframes.core.module.ModuleType;
import com.toxineren.exoframes.core.module.MountedModule;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.lang.reflect.Constructor;
import java.nio.charset.StandardCharsets;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Vector3f;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import software.bernie.geckolib.model.GeoModel;

/**
 * Il renderer dei moduli, senza il gioco ({@link RendererBench}): sta nella posa della tuta, e disegna colori e luci di
 * {@link ModuleBoneRules} (design moduli §15.1, §15.5). Le ossa sono quelle vere dei moduli, con cubi messi qui.
 */
class ModuleRendererImplTest {
    /** Lo scarto ammesso fra due vertici che passano da conti diversi, in blocchi. */
    private static final float TOLERANCE = 1e-5f;

    /** Le ossa della tuta i cui cubi fanno da moduli nella prova della posa, per modulo. */
    private static final Map<String, List<String>> MIRROR = Map.of(
            "moduleJetpack", List.of("frameBody"),
            "moduleNightVision", piece("Helmet"),
            "moduleBladeRight", piece("RightArm"),
            "moduleBladeLeft", piece("LeftArm"),
            "moduleServosRight", List.of("frameRightLeg"),
            "moduleServosLeft", List.of("frameLeftLeg"));

    @AfterEach
    void forgetTheGeometries() throws ReflectiveOperationException {
        forget();
    }

    /**
     * I moduli stanno dove sta la tuta: fatti con i cubi dei suoi pezzi, hanno gli stessi vertici, al bit, con la tuta
     * aperta e chiusa, le braccia in un colpo e la testa in giu', che nel pesante si ferma a 20 gradi. Con i cubi sulle
     * parti, e un altro perno a ogni osso, cambia solo l'arrotondamento.
     */
    @Test
    void modulesTakeThePoseOfTheSuit() throws ReflectiveOperationException, IOException {
        HumanoidModel<LivingEntity> swinging = baseModel(60, 20, 5);
        swinging.rightArm.setRotation(-1.2f, 0.3f, 0.1f);
        swinging.leftArm.setPos(6f, 3.5f, -1f);
        swinging.leftLeg.setRotation(0.4f, 0f, 0f);
        for (FrameBuild build : FrameBuild.values()) {
            SuitRendererImpl suit = RendererBench.drawing(SuitRendererImpl.class, build, new SuitModel(build),
                    Ids.of("textures/entity/" + name(build) + "_glowmask.png"), SuitBoneRules.BONES,
                    new MaskFile(maskOf(build)));
            load(Ids.of("geo/" + name(build) + ".geo.json"));
            SuitView view = new SuitView(pieces(0), build, true, allWorking(), true);
            for (int open : new int[] {0, 50, 100}) {
                for (HumanoidModel<LivingEntity> base : List.of(baseModel(0, 0, 0), swinging)) {
                    String what = build + " open at " + open + (base == swinging ? ", swinging" : "");
                    Pose opening = SuitOpening.still(build, open);
                    set(SuitRendererImpl.class, "view", suit, view);
                    set(SuitRendererImpl.class, "opening", suit, opening);
                    Set<List<Float>> ofTheSuit = new HashSet<>(corners(RendererBench.draw(suit, base,
                            Ids.of("geo/" + name(build) + ".geo.json")).suit()));

                    JsonObject mirror = mirror(build, false);
                    List<List<Float>> modules = corners(draw(build, mirror, view, null, opening, base).suit());
                    assertEquals(faces(mirror), modules.size(), what + ": faces drawn");
                    assertEquals(List.of(), modules.stream().filter(face -> !ofTheSuit.contains(face)).limit(3)
                            .toList(), what + ": faces of the modules that are not where the suit has them");

                    List<List<Float>> moved = corners(draw(build, mirror(build, true), view, null, opening, base)
                            .suit());
                    assertEquals(modules.size(), moved.size(), what + ": faces drawn on the parts");
                    for (int i = 0; i < modules.size(); i++) {
                        assertArrayEquals(floats(modules.get(i)), floats(moved.get(i)), TOLERANCE,
                                what + ": face " + i + " on a part with another pivot");
                    }
                }
            }
        }
    }

    /**
     * Un cubo per osso, con qualche texel acceso su ogni faccia. La prima passata disegna i moduli montati, senza le
     * fiamme e con il visore solo se e' acceso, con il colore dell'usura del loro pezzo e la luce del posto. Quella
     * delle luci ridisegna quei cubi: le spie a luce piena se il modulo funziona, se no scure, con la loro normale; la
     * lente a luce piena, con la normale verso l'alto. Le luci della tuta non c'entrano.
     */
    @Test
    void modulesHaveTheirOwnColoursAndLights() throws ReflectiveOperationException, IOException {
        for (FrameBuild build : FrameBuild.values()) {
            JsonObject file = file(build);
            List<String> names = ModuleBones.of(build).stream().map(Bone::name).toList();
            int width = model(file).getAsJsonObject("description").get("texture_width").getAsInt();
            for (int i = 0; i < names.size(); i++) {
                String cube = """
                        [{"origin": [0, 0, 0], "size": [1, 1, 1], "uv": {"north": U, "south": U, "east": U, "west": U,
                          "up": U, "down": U}}]""".replace("U", "{\"uv\": [" + i + ", 0], \"uv_size\": [1, 2]}");
                bone(file, names.get(i)).add("cubes", JsonParser.parseString(cube));
            }
            for (boolean visorOn : new boolean[] {true, false}) {
                for (int state = 0; state < 4; state++) {
                    Map<PieceSlot, List<MountedModule>> modules = allWorking();
                    modules.put(PieceSlot.LEFT_ARM, List.of(new MountedModule(ModuleType.HYDRAULIC_BLADE, false)));
                    SuitView view = new SuitView(pieces(state), build, false, modules, visorOn);
                    Drawing drawing = draw(build, file, view, null, Pose.REST, baseModel(0, 0, 0));
                    String what = build + " in state " + state + (visorOn ? ", visor on" : "");

                    int grey = Math.round(ModuleBoneRules.wear(build, state) * 255) * 0x010101;
                    Set<String> drawn = new HashSet<>();
                    for (Face face : drawing.suit()) {
                        String name = names.get(column(face, width));
                        drawn.add(name);
                        assertEquals(grey, face.rgb(), what + ": color of " + name);
                        assertEquals(PLACE_LIGHT, face.light(), what + ": light of " + name);
                    }
                    assertEquals(ModuleBones.of(build).stream().filter(bone -> bone.part() != Part.FLAME
                            && (visorOn || bone.part() != Part.VISOR)).map(Bone::name).collect(Collectors.toSet()),
                            drawn, what + ": bones drawn");

                    assertEquals(drawing.suit().size(), drawing.lights().size(), what + ": faces of the lights");
                    Map<String, Bone> bones = ModuleBones.of(build).stream()
                            .collect(Collectors.toMap(Bone::name, Function.identity()));
                    for (int i = 0; i < drawing.lights().size(); i++) {
                        Face face = drawing.lights().get(i);
                        String name = names.get(column(face, width));
                        boolean lens = bones.get(name).part() == Part.VISOR;
                        boolean on = bones.get(name).slot() != PieceSlot.LEFT_ARM;
                        assertEquals(on ? LightTexture.FULL_BRIGHT : PLACE_LIGHT, face.light(),
                                what + ": light of " + name);
                        assertEquals(on ? 0xFFFFFF : 0x383838, face.rgb(), what + ": color of the light of " + name);
                        assertEquals(lens ? List.of(0f, -1f, 0f) : drawing.suit().get(i).normal(),
                                face.normal(), what + ": normal of the light of " + name);
                    }
                }
            }
        }
    }

    /**
     * Il renderer dei moduli si chiama solo se c'e' un modulo con dei cubi: se la geometria non ne ha, mai; se ne ha,
     * solo per chi ha uno di quelli montato, e il visore solo acceso. Una ricarica con un'altra grafica si vede.
     */
    @Test
    void aGeometryWithoutCubesDrawsNothing() throws ReflectiveOperationException, IOException {
        for (FrameBuild build : FrameBuild.values()) {
            ModuleRendererImpl renderer = renderer(build, new MaskFile(maskOf(build)));
            SuitView all = new SuitView(pieces(0), build, true, allWorking(), true);
            SuitView servosOnly = new SuitView(pieces(0), build, true, Map.of(PieceSlot.LEFT_LEG,
                    List.of(new MountedModule(ModuleType.SERVOS, true))), true);

            load(geometry(build), file(build));
            assertFalse(renderer.draws(all, null), build + ", no cubes");

            JsonObject blade = file(build);
            bone(blade, "moduleBladeRight_edge").add("cubes", bone(suit(build), "frameRightArm").get("cubes"));
            load(geometry(build), blade);
            assertTrue(renderer.draws(all, null), build + ", cubes on the right blade");
            assertTrue(renderer.draws(all, PieceSlot.RIGHT_ARM), build + ", cubes on the right blade, right arm only");
            assertFalse(renderer.draws(all, PieceSlot.LEFT_ARM), build + ", cubes on the right blade, left arm only");
            assertFalse(renderer.draws(servosOnly, null), build + ", cubes on a module that is not fitted");

            JsonObject visor = file(build);
            bone(visor, "moduleNightVision_visor").add("cubes", bone(suit(build), "frameBody").get("cubes"));
            load(geometry(build), visor);
            assertTrue(renderer.draws(all, null), build + ", cubes on the visor, which is on");
            assertFalse(renderer.draws(new SuitView(pieces(0), build, true, allWorking(), false), null),
                    build + ", cubes on the visor, which is off");
        }
    }

    /**
     * La normale delle luci a colore pieno guarda in su comunque sia girata la tuta, nello spazio in cui la disegnano
     * il layer e l'anteprima: {@code SuitPreview.frameSpace}, che ribalta la y del modello.
     */
    @Test
    void fullColourNormalPointsUp() {
        for (float yaw : new float[] {0f, 37f, 180f, 271f}) {
            PoseStack pose = new PoseStack();
            pose.mulPose(Axis.YP.rotationDegrees(180f - yaw));
            pose.scale(-1f, -1f, 1f);
            pose.scale(0.9375f, 0.9375f, 0.9375f);
            pose.translate(0f, -1.501f, 0f);
            pose.scale(3f, 3f, 3f);
            Vector3f up = GeoSuitRenderer.up(pose);
            assertEquals(0f, up.distance(0f, 1f, 0f), TOLERANCE, "up at yaw " + yaw + ": " + up);
        }
        assertNotEquals(new Vector3f(0f, 1f, 0f), GeoSuitRenderer.up(new PoseStack()), "premise: the model is y down");
    }

    private static Map<PieceSlot, PieceView> pieces(int state) {
        Map<PieceSlot, PieceView> pieces = new EnumMap<>(PieceSlot.class);
        for (PieceSlot slot : PieceSlot.values()) {
            pieces.put(slot, new PieceView(state, 0xFFFFFF, 0xFFFFFF));
        }
        return pieces;
    }

    /** I cinque moduli montati, tutti in funzione. */
    private static Map<PieceSlot, List<MountedModule>> allWorking() {
        Map<PieceSlot, List<MountedModule>> modules = new EnumMap<>(PieceSlot.class);
        modules.put(PieceSlot.HELMET, List.of(new MountedModule(ModuleType.NIGHT_VISION, true)));
        modules.put(PieceSlot.TORSO, List.of(new MountedModule(ModuleType.JETPACK, true)));
        for (PieceSlot arm : List.of(PieceSlot.LEFT_ARM, PieceSlot.RIGHT_ARM)) {
            modules.put(arm, List.of(new MountedModule(ModuleType.HYDRAULIC_BLADE, true)));
        }
        for (PieceSlot leg : List.of(PieceSlot.LEFT_LEG, PieceSlot.RIGHT_LEG)) {
            modules.put(leg, List.of(new MountedModule(ModuleType.SHOCKWAVE, true),
                    new MountedModule(ModuleType.SERVOS, true)));
        }
        return modules;
    }

    private static List<String> piece(String slot) {
        return List.of("piece" + slot + "_s0_p1", "piece" + slot + "_s0_p2", "piece" + slot + "_s0_n");
    }

    /**
     * La geometria dei moduli con i cubi di {@link #MIRROR} e l'atlante della tuta: sui moduli, con i loro perni, o
     * sull'ultima parte di ciascuno, con ogni perno spostato.
     */
    private static JsonObject mirror(FrameBuild build, boolean onParts) throws IOException {
        JsonObject file = file(build);
        JsonObject suit = suit(build);
        for (String key : List.of("texture_width", "texture_height")) {
            model(file).getAsJsonObject("description").add(key, model(suit).getAsJsonObject("description").get(key));
        }
        MIRROR.forEach((module, sources) -> {
            JsonArray cubes = new JsonArray();
            sources.forEach(name -> cubes.addAll(bone(suit, name).getAsJsonArray("cubes")));
            String target = onParts ? ModuleBones.of(build).stream()
                    .filter(bone -> bone.name().startsWith(module) && bone.part() != Part.FLAME).map(Bone::name)
                    .reduce((first, last) -> last).orElseThrow() : module;
            bone(file, target).add("cubes", cubes);
        });
        for (Bone bone : onParts ? ModuleBones.of(build) : List.<Bone>of()) {
            JsonArray pivot = bone(file, bone.name()).getAsJsonArray("pivot");
            for (int axis = 0; axis < 3; axis++) {
                pivot.set(axis, new JsonPrimitive(pivot.get(axis).getAsDouble() + 1.5 * (axis + 1)));
            }
        }
        return file;
    }

    private static int faces(JsonObject file) {
        int faces = 0;
        for (JsonElement bone : model(file).getAsJsonArray("bones")) {
            if (bone.getAsJsonObject().has("cubes")) {
                for (JsonElement cube : bone.getAsJsonObject().getAsJsonArray("cubes")) {
                    faces += cube.getAsJsonObject().getAsJsonObject("uv").size();
                }
            }
        }
        return faces;
    }

    private static Drawing draw(FrameBuild build, JsonObject geometry, SuitView view, PieceSlot arm, Pose opening,
            HumanoidModel<?> base) throws ReflectiveOperationException {
        // accesa la prima riga di texel, che ogni faccia della prova dei colori ha
        BufferedImage mask = new BufferedImage(1024, 1024, BufferedImage.TYPE_INT_ARGB);
        for (int x = 0; x < mask.getWidth(); x++) {
            mask.setRGB(x, 0, 0xFFFF0000);
        }
        ModuleRendererImpl renderer = renderer(build, new MaskFile(mask));
        load(geometry(build), geometry);
        set(ModuleRendererImpl.class, "view", renderer, view);
        set(ModuleRendererImpl.class, "arm", renderer, arm);
        set(ModuleRendererImpl.class, "opening", renderer, opening);
        return RendererBench.draw(renderer, base, geometry(build));
    }

    /** Un renderer senza costruttore, che disegna la geometria dei moduli in quel momento nella cache. */
    @SuppressWarnings("unchecked")
    private static ModuleRendererImpl renderer(FrameBuild build, MaskFile mask) throws ReflectiveOperationException {
        Constructor<?> model = Class.forName(ModuleRendererImpl.class.getName() + "$Model")
                .getDeclaredConstructor(String.class);
        model.setAccessible(true);
        ModuleRendererImpl renderer = RendererBench.drawing(ModuleRendererImpl.class, build,
                (GeoModel<SuitModelItem>) model.newInstance(name(build) + "_modules"),
                Ids.of("textures/entity/" + name(build) + "_modules_glowmask.png"),
                ModuleBones.of(build).stream().map(Bone::name).toList(), mask);
        set(ModuleRendererImpl.class, "geometry", renderer, geometry(build));
        set(ModuleRendererImpl.class, "moduleBones", renderer, ModuleBones.of(build).stream()
                .collect(Collectors.toMap(Bone::name, Function.identity())));
        set(ModuleRendererImpl.class, "withCubes", renderer, Set.of());
        return renderer;
    }

    private static ResourceLocation geometry(FrameBuild build) {
        return Ids.of("geo/" + name(build) + "_modules.geo.json");
    }

    /** La geometria dei moduli senza i suoi cubi: qui contano le ossa. */
    private static JsonObject file(FrameBuild build) throws IOException {
        JsonObject file = json("geo/" + name(build) + "_modules.geo.json");
        model(file).getAsJsonArray("bones").forEach(bone -> bone.getAsJsonObject().remove("cubes"));
        return file;
    }

    private static JsonObject suit(FrameBuild build) throws IOException {
        return json("geo/" + name(build) + ".geo.json");
    }

    private static JsonObject json(String path) throws IOException {
        try (Reader in = new InputStreamReader(open(path), StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(in).getAsJsonObject();
        }
    }

    private static JsonObject model(JsonObject file) {
        return file.getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
    }

    private static JsonObject bone(JsonObject file, String name) {
        for (JsonElement bone : model(file).getAsJsonArray("bones")) {
            if (bone.getAsJsonObject().get("name").getAsString().equals(name)) {
                return bone.getAsJsonObject();
            }
        }
        throw new AssertionError("no bone " + name);
    }

    /** La colonna di texel da cui comincia la toppa di una faccia: nella prova dei colori, il numero del suo osso. */
    private static int column(Face face, int width) {
        List<Float> corners = face.corners();
        return Math.round(Math.min(Math.min(corners.get(3), corners.get(8)), corners.get(13)) * width);
    }

    private static float[] floats(List<Float> values) {
        float[] floats = new float[values.size()];
        for (int i = 0; i < floats.length; i++) {
            floats[i] = values.get(i);
        }
        return floats;
    }
}
