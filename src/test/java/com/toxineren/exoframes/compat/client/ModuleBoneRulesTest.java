package com.toxineren.exoframes.compat.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.toxineren.exoframes.compat.ModuleBones;
import com.toxineren.exoframes.compat.ModuleBones.Bone;
import com.toxineren.exoframes.compat.ModuleBones.Part;
import com.toxineren.exoframes.compat.SuitSummary;
import com.toxineren.exoframes.compat.client.SuitView.PieceView;
import com.toxineren.exoframes.core.armor.Piece;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.armor.Tier;
import com.toxineren.exoframes.core.config.ExoframesConfig;
import com.toxineren.exoframes.core.energy.EnergyCell;
import com.toxineren.exoframes.core.frame.FrameBuild;
import com.toxineren.exoframes.core.frame.FrameRules;
import com.toxineren.exoframes.core.frame.FrameState;
import com.toxineren.exoframes.core.module.ModuleType;
import com.toxineren.exoframes.core.module.MountedModule;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;

/** Che cosa si vede dei moduli, di che colore e con che luci (design moduli §15.5, §15.7), senza il gioco. */
class ModuleBoneRulesTest {
    private static final String ASSETS = "/assets/redstone_exoframes/";
    private static final FrameRules RULES = new FrameRules(ExoframesConfig.defaults());

    /** I colori predefiniti del livello Rottame ({@code TierPalette}), con cui si misura l'usura. */
    private static final int SCRAP_PRIMARY = 0x8A6F52;
    private static final int SCRAP_SECONDARY = 0x4A4F55;

    /**
     * Un modulo senza un cubo in nessuno dei suoi ossa non fa disegnare nulla; con dei cubi, in lui o in una sua parte,
     * si', quando e' montato, e in prima persona solo se sta su quel braccio.
     */
    @Test
    void aModuleWithoutCubesIsNotDrawn() {
        for (FrameBuild build : FrameBuild.values()) {
            SuitView all = view(build, 0, true, allWorking());
            assertFalse(ModuleBoneRules.drawsSomething(all, null, bone -> false), build + ": no module has cubes");
            assertFalse(ModuleBoneRules.drawsSomething(view(build, 0, true, Map.of()), null, bone -> true),
                    build + ": no module fitted");
            for (Bone bone : ModuleBones.of(build)) {
                SuitView alone = view(build, 0, true, Map.of(bone.slot(), List.of(new MountedModule(bone.module(),
                        true))));
                String what = build + " " + bone.name();
                boolean flame = bone.part() == Part.FLAME;
                assertEquals(!flame, ModuleBoneRules.drawsSomething(alone, null, bone.name()::equals), what);
                // si vedono le ossa di quel modulo su quel pezzo, e nessun'altra
                for (Bone other : ModuleBones.of(build)) {
                    assertEquals(other.module() == bone.module() && other.slot() == bone.slot()
                            && other.part() != Part.FLAME, ModuleBoneRules.visible(other, alone, null),
                            build + " with the module of " + bone.name() + " alone: " + other.name());
                }
                assertEquals(!flame, ModuleBoneRules.visible(bone, all, null), what + " with every module");
                for (PieceSlot arm : List.of(PieceSlot.LEFT_ARM, PieceSlot.RIGHT_ARM)) {
                    assertEquals(bone.slot() == arm, ModuleBoneRules.visible(bone, all, arm), what + " on the " + arm);
                }
            }
        }
    }

    /**
     * Il visore, integrato nell'elmo, si vede solo mentre e' acceso e funziona: spento e' come non montato, e da solo
     * non fa disegnare nulla. Gli altri moduli si vedono anche fermi.
     */
    @Test
    void theVisorIsSeenOnlyWhileItIsOn() {
        for (FrameBuild build : FrameBuild.values()) {
            for (boolean visorOn : new boolean[] {true, false}) {
                for (boolean works : new boolean[] {true, false}) {
                    Map<PieceSlot, List<MountedModule>> modules = allWorking();
                    modules.replaceAll((slot, mounted) -> mounted.stream()
                            .map(module -> new MountedModule(module.type(), works)).toList());
                    SuitView view = view(build, 0, visorOn, modules);
                    String what = build + ", visor " + (visorOn ? "on" : "off") + (works ? "" : ", not working");
                    for (Bone bone : ModuleBones.of(build)) {
                        assertEquals(switch (bone.part()) {
                            case VISOR -> visorOn && works;
                            case FLAME -> false;
                            default -> true;
                        }, ModuleBoneRules.visible(bone, view, null), what + ": " + bone.name());
                    }
                    SuitView alone = view(build, 0, visorOn, Map.of(PieceSlot.HELMET, modules.get(PieceSlot.HELMET)));
                    assertEquals(visorOn && works, ModuleBoneRules.drawsSomething(alone, null,
                            "moduleNightVision_visor"::equals), what + ": something to draw");
                }
            }
        }
    }

    /**
     * Ogni spia segue il suo modulo su quel pezzo: una lama che va e una che non va hanno luci diverse. Lente e fiamme,
     * che si vedono solo in uso, sono sempre accese, e hanno il colore pieno da ogni lato; le spie no. Le luci della
     * tuta non c'entrano.
     */
    @Test
    void lightsFollowEachModule() {
        for (FrameBuild build : FrameBuild.values()) {
            for (boolean suitLit : new boolean[] {true, false}) {
                for (boolean visorOn : new boolean[] {true, false}) {
                    Map<PieceSlot, List<MountedModule>> modules = allWorking();
                    modules.put(PieceSlot.LEFT_LEG, List.of(new MountedModule(ModuleType.SHOCKWAVE, false),
                            new MountedModule(ModuleType.SERVOS, true)));
                    modules.put(PieceSlot.RIGHT_ARM, List.of(new MountedModule(ModuleType.HYDRAULIC_BLADE, false)));
                    modules.put(PieceSlot.TORSO, List.of(new MountedModule(ModuleType.JETPACK, false)));
                    SuitView view = new SuitView(pieces(0), build, suitLit, modules, visorOn);
                    for (Bone bone : ModuleBones.of(build)) {
                        boolean works = bone.slot() != PieceSlot.RIGHT_ARM && bone.slot() != PieceSlot.TORSO
                                && !(bone.slot() == PieceSlot.LEFT_LEG && bone.module() == ModuleType.SHOCKWAVE);
                        boolean inUse = bone.part() == Part.VISOR || bone.part() == Part.FLAME;
                        assertEquals(inUse || works, ModuleBoneRules.lit(bone, view), build + " " + bone.name()
                                + ", visor " + visorOn + ", suit lights " + suitLit);
                        assertEquals(inUse, ModuleBoneRules.fullColour(bone), bone.name() + " drawn in full colour");
                    }
                }
            }
        }
    }

    /**
     * Il modulo si scurisce quanto il suo pezzo: i fattori di ogni stato sono la luminanza media dei pezzi in quello
     * stato rispetto a quelli integri, pesata con l'area delle facce e senza le luci, con i colori del livello,
     * arrotondata a due cifre. Se la grafica della tuta cambia, qui si vede.
     */
    @Test
    void wearDarkensWithThePiece() throws IOException {
        for (FrameBuild build : FrameBuild.values()) {
            double[] worn = brightness(build);
            for (int state = 0; state < 4; state++) {
                assertEquals(Math.round(100 * worn[state] / worn[0]),
                        Math.round(100 * ModuleBoneRules.wear(build, state)),
                        build + " in state " + state + ": " + worn[state] / worn[0]);
                int level = Math.round(ModuleBoneRules.wear(build, state) * 255);
                SuitView view = view(build, state, true, allWorking());
                for (Bone bone : ModuleBones.of(build)) {
                    String what = build + " " + bone.name() + " in state " + state;
                    assertEquals(level * 0x010101, ModuleBoneRules.rgb(bone, view, false), what);
                    assertEquals(0xFFFFFF, ModuleBoneRules.rgb(bone, view, true), what + ", its lights");
                }
            }
        }
    }

    /**
     * Un pezzo che si rompe spegne i moduli che porta, scuri come lui: le spie, il visore, che non si vede piu', e, per
     * chi va in coppia, anche l'altra gamba, che pero' resta chiara. Gli altri moduli restano accesi. Dal registro al
     * disegno, con le regole del server.
     */
    @Test
    void brokenPieceTurnsItsModulesOff() {
        for (FrameBuild build : FrameBuild.values()) {
            for (PieceSlot broken : PieceSlot.values()) {
                FrameState state = new FrameState(ExoframesConfig.defaults(), build);
                for (PieceSlot slot : PieceSlot.values()) {
                    state.mount(new Piece(slot, Tier.SCRAP, 100, 100));
                }
                state.setReinforced(true); // due posti per gamba
                state.insertCell(EnergyCell.full(10_000));
                allWorking().forEach((slot, modules) -> modules.forEach(module ->
                        state.installModule(slot, module.type())));
                state.activeToggles().add(ModuleType.NIGHT_VISION);
                assertEquals(Set.of(), dark(SuitView.of(SuitSummary.of(state, RULES), tier -> 0, tier -> 0)
                        .withBuild(build)), "premise: " + build + " with every module working");

                state.pieces().get(broken).damage(Integer.MAX_VALUE);
                SuitView view = SuitView.of(SuitSummary.of(state, RULES), tier -> 0, tier -> 0).withBuild(build);

                boolean legs = broken == PieceSlot.LEFT_LEG || broken == PieceSlot.RIGHT_LEG;
                Set<String> off = ModuleBones.of(build).stream().filter(bone -> bone.slot() == broken
                        || legs && bone.module().requiresBothLegs()).filter(bone -> bone.part() != Part.FLAME)
                        .map(Bone::name).collect(Collectors.toSet());
                assertEquals(off, dark(view), build + " with the " + broken + " broken: bones off");
                for (Bone bone : ModuleBones.of(build)) {
                    float wear = bone.slot() == broken ? build == FrameBuild.STANDARD ? 0.31f : 0.45f : 1f;
                    assertEquals(Math.round(wear * 255) * 0x010101, ModuleBoneRules.rgb(bone, view, false),
                            build + " " + bone.name() + " with the " + broken + " broken");
                }
            }
        }
    }

    /** Le ossa con le luci spente, o che spente non si vedono; senza le fiamme, che a riposo non ci sono. */
    private static Set<String> dark(SuitView view) {
        return ModuleBones.of(view.build()).stream().filter(bone -> bone.part() != Part.FLAME)
                .filter(bone -> !ModuleBoneRules.lit(bone, view) || !ModuleBoneRules.visible(bone, view, null))
                .map(Bone::name).collect(Collectors.toSet());
    }

    private static SuitView view(FrameBuild build, int state, boolean visorOn,
            Map<PieceSlot, List<MountedModule>> modules) {
        return new SuitView(pieces(state), build, true, modules, visorOn);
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

    /**
     * La luminanza media dei pezzi in ogni stato visivo, pesata con l'area delle facce; i texel delle luci non contano.
     * Di braccia e gambe solo le destre, perche' le sinistre sono il loro specchio.
     */
    private static double[] brightness(FrameBuild build) throws IOException {
        String name = build == FrameBuild.HEAVY ? "exoframe_heavy" : "exoframe";
        BufferedImage atlas = image("textures/entity/" + name + ".png");
        BufferedImage mask = image("textures/entity/" + name + "_glowmask.png");
        double[] light = new double[4];
        double[] area = new double[4];
        Pattern pieces = Pattern.compile("piece(?!Left)[A-Za-z]+_s([0-3])_(p1|p2|n)");
        for (JsonElement element : bones(name)) {
            JsonObject bone = element.getAsJsonObject();
            Matcher piece = pieces.matcher(bone.get("name").getAsString());
            if (!piece.matches() || !bone.has("cubes")) {
                continue;
            }
            int state = Integer.parseInt(piece.group(1));
            int tint = switch (piece.group(2)) {
                case "p1" -> SCRAP_PRIMARY;
                case "p2" -> SCRAP_SECONDARY;
                default -> 0xFFFFFF;
            };
            for (JsonElement cube : bone.getAsJsonArray("cubes")) {
                double x = cube.getAsJsonObject().getAsJsonArray("size").get(0).getAsDouble();
                double y = cube.getAsJsonObject().getAsJsonArray("size").get(1).getAsDouble();
                double z = cube.getAsJsonObject().getAsJsonArray("size").get(2).getAsDouble();
                for (Map.Entry<String, JsonElement> face : cube.getAsJsonObject().getAsJsonObject("uv").entrySet()) {
                    double size = switch (face.getKey()) {
                        case "north", "south" -> x * y;
                        case "east", "west" -> z * y;
                        default -> x * z;
                    };
                    double mean = brightness(face.getValue().getAsJsonObject(), atlas, mask, tint);
                    if (!Double.isNaN(mean)) {
                        light[state] += mean * size;
                        area[state] += size;
                    }
                }
            }
        }
        double[] mean = new double[4];
        for (int state = 0; state < 4; state++) {
            mean[state] = light[state] / area[state];
        }
        return mean;
    }

    /** La luminanza media di una faccia, tinta: NaN se ogni suo texel e' trasparente o acceso. */
    private static double brightness(JsonObject face, BufferedImage atlas, BufferedImage mask, int tint) {
        int u = face.getAsJsonArray("uv").get(0).getAsInt();
        int v = face.getAsJsonArray("uv").get(1).getAsInt();
        int width = face.getAsJsonArray("uv_size").get(0).getAsInt();
        int height = face.getAsJsonArray("uv_size").get(1).getAsInt();
        double total = 0;
        int texels = 0;
        for (int y = Math.min(v, v + height); y < Math.max(v, v + height); y++) {
            for (int x = Math.min(u, u + width); x < Math.max(u, u + width); x++) {
                int colour = atlas.getRGB(x, y);
                if (colour >>> 24 < 26 || mask.getRGB(x, y) >>> 24 != 0) {
                    continue;
                }
                total += 0.2126 * (colour >> 16 & 255) * (tint >> 16 & 255) + 0.7152 * (colour >> 8 & 255)
                        * (tint >> 8 & 255) + 0.0722 * (colour & 255) * (tint & 255);
                texels++;
            }
        }
        return texels == 0 ? Double.NaN : total / texels / 255;
    }

    private static Iterable<JsonElement> bones(String name) throws IOException {
        try (InputStream in = open("geo/" + name + ".geo.json")) {
            return JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject()
                    .getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject().getAsJsonArray("bones");
        }
    }

    private static BufferedImage image(String path) throws IOException {
        try (InputStream in = open(path)) {
            return ImageIO.read(in);
        }
    }

    private static InputStream open(String path) {
        InputStream in = ModuleBoneRulesTest.class.getResourceAsStream(ASSETS + path);
        assertNotNull(in, "missing resource: " + path);
        return in;
    }
}
