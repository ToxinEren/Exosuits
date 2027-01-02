package com.toxineren.exoframes.art;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import com.toxineren.exoframes.compat.ModuleBones;
import com.toxineren.exoframes.compat.ModuleBones.Bone;
import com.toxineren.exoframes.compat.ModuleBones.Part;
import com.toxineren.exoframes.compat.SuitBones;
import com.toxineren.exoframes.core.frame.FrameBuild;
import com.toxineren.exoframes.core.frame.ModuleModel;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;

/**
 * Le geometrie dei moduli delle due corporature contro l'incarico della grafica
 * (docs/superpowers/specs/2027-01-01-m5-moduli-grafica-incarico.md, §4-§6), le misure consegnate con lei e i numeri che
 * il codice ne usa: le ossa di {@link ModuleBones} e {@link ModuleModel}. Un guasto alla volta prova che ogni controllo
 * lo vede.
 */
class ModuleGeometryTest {
    private static final String ASSETS = "/assets/redstone_exoframes/";

    /** Al piu' tanti cubi con i cinque moduli, per corporatura. */
    private static final int MAX_CUBES = 250;

    /** Di quanto un segmento della lama resta infilato in quello prima, a fine corsa. */
    private static final double INSERTED = 0.5;

    /** A che altezza si fermano i martelli dell'onda d'urto, a fine corsa. */
    private static final double RAM_BOTTOM = 0.25;

    private static final double TOLERANCE = 1e-3;

    /**
     * Un osso con dei cubi: il perno, se ne ha uno suo, e l'ingombro dei suoi cubi a riposo, {x0, y0, z0, x1, y1, z1}.
     * Dei due lati il destro: il sinistro e' il suo specchio.
     */
    private record Measures(List<Double> pivot, double... box) {
    }

    private static final Map<String, Measures> STANDARD = Map.of(
            "moduleNightVision_visor", new Measures(List.of(0.0, 26.875, -5.5), -3, 26.25, -5.75, 3, 27.5, -5.5),
            "moduleJetpack", new Measures(null, -7.5, 14.25, 9, 7.5, 27.25, 14.75),
            "moduleJetpack_flameRight", new Measures(List.of(-4.75, 14.25, 12.25),
                    -5.75, 7.5, 11.25, -3.75, 14.25, 13.25),
            "moduleBladeRight", new Measures(null, -14.25, 10, -1.25, -13, 17.5, 1.25),
            "moduleBladeRight_edge", new Measures(List.of(-13.75, 10.25, 0.0), -14, 10.5, -0.75, -13.5, 16.5, 0.75),
            "moduleShockwaveRight", new Measures(null, -7.75, 1.5, 0.5, -1, 5.75, 7.25),
            "moduleShockwaveRight_ram", new Measures(List.of(-3.0, 2.5, 6.0), -7.75, 1, 1.25, -1.25, 4.75, 7.25),
            "moduleServosRight", new Measures(null, -7.5, 2.75, -4.25, -5.75, 6.75, -0.25),
            "moduleServosRight_wheel", new Measures(List.of(-7.25, 4.25, -2.5), -8, 3, -3.75, -6.75, 5.5, -1.25));

    private static final Map<String, Measures> HEAVY = Map.of(
            "moduleNightVision_visor", new Measures(List.of(0.0, 25.625, -2.375), -1.5, 25.25, -2.5, 1.5, 26, -2.25),
            "moduleJetpack", new Measures(null, -5.25, 16, 3.75, 5.25, 24.5, 9.5),
            "moduleJetpack_flameRight", new Measures(List.of(-3.75, 16.0, 7.25),
                    -4.75, 10.75, 6.25, -2.75, 16, 8.25),
            "moduleBladeRight", new Measures(null, -10.25, 11.25, -1, -9, 17.75, 1),
            "moduleBladeRight_edge", new Measures(List.of(-9.875, 11.5, 0.0), -10, 12.25, -0.75, -9.75, 16.75, 0.75),
            "moduleBladeRight_edge2", new Measures(List.of(-9.875, 11.5, 0.0), -9.75, 12.25, -0.5, -9.5, 16.5, 0.5),
            "moduleShockwaveRight", new Measures(null, -4.5, 3.25, 1.75, -2.25, 6.75, 4.5),
            "moduleShockwaveRight_ram", new Measures(List.of(-3.25, 3.5, 3.0), -3.75, 1.5, 2.5, -2.75, 6, 4),
            "moduleServosRight", new Measures(null, -7.75, 6.75, -2.25, -5.25, 9.75, 1.25),
            "moduleServosRight_wheel", new Measures(List.of(-7.0, 7.75, -0.5), -7.75, 6.75, -1.5, -6.75, 8.75, 0.5));

    @Test
    void moduleFilesFollowTheBrief() {
        for (FrameBuild build : FrameBuild.values()) {
            assertEquals(List.of(), problems(build, geometry(name(build) + "_modules")),
                    name(build) + "_modules.geo.json");
        }
    }

    @Test
    void theChecksSeeEveryDefect() {
        Map<String, Consumer<JsonObject>> defects = new LinkedHashMap<>();
        defects.put("another identifier", file -> description(file).addProperty("identifier", "geometry.exoframe"));
        defects.put("a texture of another size", file -> description(file).addProperty("texture_width", 64));
        defects.put("a bone with another name", file -> bone(file, "moduleServosLeft_wheel").addProperty("name",
                "moduleServosLeft_disc"));
        defects.put("a bone that is not in the brief", file -> bones(file).add(JsonParser.parseString(
                "{\"name\": \"moduleHook\", \"parent\": \"armorBody\", \"pivot\": [0, 24, 0]}")));
        defects.put("a bone under another parent", file -> bone(file, "moduleShockwaveRight_ram").addProperty("parent",
                "armorRightLeg"));
        defects.put("a module with a pivot of its own", file -> move(bone(file, "moduleNightVision"), "pivot", 1,
                -4.5));
        defects.put("a bone of the suit with another pivot", file -> move(bone(file, "armorLeftArm"), "pivot", 0, 1));
        defects.put("a cube on a bone of the suit", file -> bone(file, "armorHead").add("cubes",
                bone(file, "moduleNightVision_visor").get("cubes").deepCopy()));
        defects.put("the visor on the bone of its module", file -> bone(file, "moduleNightVision").add("cubes",
                bone(file, "moduleNightVision_visor").remove("cubes")));
        defects.put("a module without cubes", file -> bothSides(file, "moduleServos", bone -> bone.remove("cubes")));
        defects.put("a part without a pivot", file -> bone(file, "moduleBladeLeft_edge").remove("pivot"));
        defects.put("a left cube off the mirror", file -> move(cube(file, "moduleServosLeft"), "origin", 1, 0.25));
        defects.put("a part pivot off the mirror", file -> move(bone(file, "moduleBladeLeft_edge"), "pivot", 0, 0.25));
        defects.put("a cube more on one side", file -> addCube(file, "moduleBladeLeft"));
        defects.put("more cubes than allowed", file -> {
            for (int i = 0; i < MAX_CUBES; i++) {
                addCube(file, "moduleJetpack");
            }
        });
        defects.put("flames that start elsewhere", file -> bothSides(file, "moduleJetpack_flame",
                bone -> move(bone, "pivot", 1, 0.25)));
        defects.put("taller rams", file -> bothSides(file, "moduleShockwave#_ram", bone -> cubes(bone)
                .forEach(cube -> move(cube, "origin", 1, 0.25))));
        defects.put("blades that reach out of their sheath", file -> bothSides(file, "moduleBlade#_edge",
                bone -> cubes(bone).forEach(cube -> move(cube, "origin", 1, -0.5))));
        for (FrameBuild build : FrameBuild.values()) {
            JsonObject right = geometry(name(build) + "_modules");
            defects.forEach((what, spoil) -> {
                JsonObject wrong = right.deepCopy();
                spoil.accept(wrong);
                assertNotEquals(List.of(), problems(build, wrong), build + " with " + what);
            });
        }
    }

    /**
     * Lame e martelli a fine corsa: ogni segmento della lama resta infilato in quello prima, la custodia o l'altro
     * segmento, e i martelli si fermano appena sopra terra. Le corse sono quelle del codice.
     */
    @Test
    void travelsFitTheModels() {
        for (FrameBuild build : FrameBuild.values()) {
            JsonObject file = geometry(name(build) + "_modules");
            ModuleModel model = ModuleModel.of(build);
            double[] sheath = box(bone(file, "moduleBladeRight"));
            double[] edge = box(bone(file, "moduleBladeRight_edge"));
            inserted(edge, model.edgeTravel(), sheath, 0, build + ": the blade in its sheath");
            if (build == FrameBuild.HEAVY) {
                inserted(box(bone(file, "moduleBladeRight_edge2")), model.edgeTravel() + model.secondEdgeTravel(), edge,
                        model.edgeTravel(), build + ": the second segment in the first");
            } else {
                assertEquals(0f, model.secondEdgeTravel(), build + " has one segment");
            }
            assertEquals(RAM_BOTTOM, box(bone(file, "moduleShockwaveRight_ram"))[1] - model.ramTravel(), TOLERANCE,
                    build + ": where the rams stop");
        }
    }

    /** Un segmento, sceso di {@code down}, sta ancora abbastanza in quello prima, sceso di {@code downBefore}. */
    private static void inserted(double[] segment, double down, double[] before, double downBefore, String what) {
        double in = segment[4] - down - (before[1] - downBefore);
        assertTrue(in >= INSERTED, what + " stays in by " + in + ", at least " + INSERTED + " wanted");
    }

    /** Che cosa non torna in un file dei moduli; vuota se va bene. */
    private static List<String> problems(FrameBuild build, JsonObject file) {
        List<String> problems = new ArrayList<>();
        check(problems, description(file).get("identifier").getAsString(), "geometry." + name(build) + "_modules",
                "identifier");
        BufferedImage atlas = atlas(build);
        check(problems, description(file).get("texture_width").getAsInt(), atlas.getWidth(), "texture_width");
        check(problems, description(file).get("texture_height").getAsInt(), atlas.getHeight(), "texture_height");

        // le ossa dell'incarico e nessun'altra: nomi e padri
        Map<String, String> parents = new LinkedHashMap<>();
        SuitBones.TOP_LEVEL.forEach(name -> parents.put(name, "none"));
        ModuleBones.of(build).forEach(bone -> parents.put(bone.name(), bone.parent()));
        Map<String, JsonObject> bones = new LinkedHashMap<>();
        Map<String, String> found = new LinkedHashMap<>();
        int cubes = 0;
        for (JsonElement element : bones(file)) {
            JsonObject bone = element.getAsJsonObject();
            bones.put(bone.get("name").getAsString(), bone);
            found.put(bone.get("name").getAsString(), bone.has("parent") ? bone.get("parent").getAsString() : "none");
            cubes += cubes(bone).size();
        }
        check(problems, found, parents, "bones and their parents");
        if (!problems.isEmpty()) {
            return problems;
        }
        if (cubes > MAX_CUBES) {
            problems.add(cubes + " cubes, more than " + MAX_CUBES);
        }

        JsonObject suit = geometry(name(build));
        for (String top : SuitBones.TOP_LEVEL) {
            check(problems, pivot(bones.get(top)), pivot(bone(suit, top)), "pivot of " + top + ", as in the suit");
            check(problems, cubes(bones.get(top)).size(), 0, "cubes of " + top);
        }
        Map<String, Measures> measures = build == FrameBuild.HEAVY ? HEAVY : STANDARD;
        ModuleModel model = ModuleModel.of(build);
        for (Bone bone : ModuleBones.of(build)) {
            JsonObject json = bones.get(bone.name());
            if (bone.part() == Part.BODY) {
                check(problems, pivot(json), pivot(bones.get(bone.parent())), "pivot of " + bone.name()
                        + ", as its parent's");
            }
            if (bone.part() == Part.FLAME) {
                float side = bone.name().endsWith("Right") ? -model.flameX() : model.flameX();
                check(problems, pivot(json), List.of((double) side, (double) model.flameY(), (double) model.flameZ()),
                        "pivot of " + bone.name() + ", as in the code");
            }
            if (bone.name().contains("Left")) {
                JsonObject twin = bones.get(bone.name().replace("Left", "Right"));
                check(problems, outline(json), mirrored(twin), bone.name() + ", the mirror of the right one");
                continue;
            }
            Measures wanted = measures.get(bone.name());
            check(problems, cubes(json).isEmpty(), wanted == null, "no cubes on " + bone.name());
            if (wanted != null && !cubes(json).isEmpty()) {
                check(problems, rounded(box(json)), rounded(wanted.box()), "box of " + bone.name());
                if (wanted.pivot() != null) {
                    check(problems, pivot(json), wanted.pivot(), "pivot of " + bone.name());
                }
            }
        }
        return problems;
    }

    private static void check(List<String> problems, Object found, Object wanted, String what) {
        if (!found.equals(wanted)) {
            problems.add(what + ": " + found + " instead of " + wanted);
        }
    }

    /** L'osso com'e': perno e cubi, arrotondati, senza le uv. */
    private static List<String> outline(JsonObject bone) {
        List<String> lines = new ArrayList<>();
        lines.add("pivot " + pivot(bone));
        cubes(bone).stream().map(cube -> numbers(cube, "origin") + " " + numbers(cube, "size") + " "
                + numbers(cube, "pivot") + " " + numbers(cube, "rotation")).sorted().forEach(lines::add);
        return lines;
    }

    /** Lo stesso osso portato dall'altro lato, x con il segno cambiato. */
    private static List<String> mirrored(JsonObject bone) {
        JsonObject twin = bone.deepCopy();
        flip(twin, "pivot", 0);
        for (JsonObject cube : cubes(twin)) {
            JsonArray origin = cube.getAsJsonArray("origin");
            origin.set(0, number(-(origin.get(0).getAsDouble()
                    + cube.getAsJsonArray("size").get(0).getAsDouble())));
            flip(cube, "pivot", 0);
            flip(cube, "rotation", 1);
            flip(cube, "rotation", 2);
        }
        return outline(twin);
    }

    private static void flip(JsonObject object, String key, int axis) {
        if (object.has(key)) {
            JsonArray values = object.getAsJsonArray(key);
            values.set(axis, number(-values.get(axis).getAsDouble()));
        }
    }

    /** L'ingombro dei cubi di un osso, {x0, y0, z0, x1, y1, z1}, ciascuno girato come lo gira il gioco. */
    private static double[] box(JsonObject bone) {
        double[] box = {Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY,
            Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY};
        for (JsonObject cube : cubes(bone)) {
            List<Double> origin = numbers(cube, "origin");
            List<Double> size = numbers(cube, "size");
            for (int corner = 0; corner < 8; corner++) {
                double[] point = turned(cube, new double[] {origin.get(0) + (corner & 1) * size.get(0),
                    origin.get(1) + (corner >> 1 & 1) * size.get(1), origin.get(2) + (corner >> 2) * size.get(2)});
                for (int axis = 0; axis < 3; axis++) {
                    box[axis] = Math.min(box[axis], point[axis]);
                    box[axis + 3] = Math.max(box[axis + 3], point[axis]);
                }
            }
        }
        return box;
    }

    /**
     * Un cubo ruotato gira attorno al suo perno di (-rx, ry, -rz) nelle coordinate del file
     * ({@link HeavyGeometryTest}).
     */
    private static double[] turned(JsonObject cube, double[] point) {
        if (!cube.has("rotation")) {
            return point;
        }
        List<Double> angle = numbers(cube, "rotation");
        List<Double> pivot = numbers(cube, "pivot");
        double[] at = {point[0] - pivot.get(0), point[1] - pivot.get(1), point[2] - pivot.get(2)};
        for (int axis = 0; axis < 3; axis++) {
            double turn = Math.toRadians(axis == 1 ? angle.get(1) : -angle.get(axis));
            int a = (axis + 1) % 3;
            int b = (axis + 2) % 3;
            double first = at[a] * Math.cos(turn) - at[b] * Math.sin(turn);
            at[b] = at[a] * Math.sin(turn) + at[b] * Math.cos(turn);
            at[a] = first;
        }
        return new double[] {at[0] + pivot.get(0), at[1] + pivot.get(1), at[2] + pivot.get(2)};
    }

    /** Guasta un osso sui due lati, cosi' lo specchio torna; il lato sta al posto di #, o in fondo al nome. */
    private static void bothSides(JsonObject file, String name, Consumer<JsonObject> spoil) {
        for (String side : List.of("Right", "Left")) {
            spoil.accept(bone(file, name.contains("#") ? name.replace("#", side) : name + side));
        }
    }

    private static void addCube(JsonObject file, String bone) {
        bone(file, bone).getAsJsonArray("cubes").add(cube(file, bone).deepCopy());
    }

    private static void move(JsonObject object, String key, int axis, double by) {
        JsonArray values = object.getAsJsonArray(key);
        values.set(axis, number(values.get(axis).getAsDouble() + by));
    }

    private static JsonObject cube(JsonObject file, String bone) {
        return cubes(bone(file, bone)).get(0);
    }

    private static List<JsonObject> cubes(JsonObject bone) {
        return bone.has("cubes") ? bone.getAsJsonArray("cubes").asList().stream().map(JsonElement::getAsJsonObject)
                .toList() : List.of();
    }

    private static List<Double> pivot(JsonObject bone) {
        return numbers(bone, "pivot");
    }

    /** I numeri di una lista, arrotondati al millesimo; vuota se non c'e'. */
    private static List<Double> numbers(JsonObject object, String key) {
        return object.has(key) ? rounded(object.getAsJsonArray(key).asList().stream()
                .mapToDouble(JsonElement::getAsDouble).toArray()) : List.of();
    }

    private static List<Double> rounded(double... values) {
        List<Double> rounded = new ArrayList<>();
        for (double value : values) {
            rounded.add(Math.round(value * 1000) / 1000.0 + 0.0); // + 0.0: uno zero solo, senza segno
        }
        return rounded;
    }

    private static JsonElement number(double value) {
        return new JsonPrimitive(value);
    }

    private static JsonObject bone(JsonObject file, String name) {
        for (JsonElement element : bones(file)) {
            if (element.getAsJsonObject().get("name").getAsString().equals(name)) {
                return element.getAsJsonObject();
            }
        }
        throw new AssertionError("no bone " + name);
    }

    private static JsonObject description(JsonObject file) {
        return model(file).getAsJsonObject("description");
    }

    private static JsonArray bones(JsonObject file) {
        return model(file).getAsJsonArray("bones");
    }

    private static JsonObject model(JsonObject file) {
        JsonArray models = file.getAsJsonArray("minecraft:geometry");
        assertEquals(1, models.size(), "geometries in one file");
        return models.get(0).getAsJsonObject();
    }

    private static String name(FrameBuild build) {
        return build == FrameBuild.HEAVY ? "exoframe_heavy" : "exoframe";
    }

    private static JsonObject geometry(String name) {
        try (InputStream in = open("geo/" + name + ".geo.json")) {
            return JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (IOException e) {
            throw new AssertionError(e);
        }
    }

    private static BufferedImage atlas(FrameBuild build) {
        try (InputStream in = open("textures/entity/" + name(build) + "_modules.png")) {
            return ImageIO.read(in);
        } catch (IOException e) {
            throw new AssertionError(e);
        }
    }

    private static InputStream open(String path) {
        InputStream in = ModuleGeometryTest.class.getResourceAsStream(ASSETS + path);
        assertNotNull(in, "missing resource: " + path);
        return in;
    }
}
