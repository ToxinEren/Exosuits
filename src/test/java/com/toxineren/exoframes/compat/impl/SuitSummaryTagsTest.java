package com.toxineren.exoframes.compat.impl;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.toxineren.exoframes.compat.NbtKeys;
import com.toxineren.exoframes.compat.SuitSummary;
import com.toxineren.exoframes.compat.SuitSummary.PieceLook;
import com.toxineren.exoframes.core.armor.Appearance;
import com.toxineren.exoframes.core.armor.Decal;
import com.toxineren.exoframes.core.armor.Piece;
import com.toxineren.exoframes.core.armor.PieceCondition;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.armor.Tier;
import com.toxineren.exoframes.core.config.ExoframesConfig;
import com.toxineren.exoframes.core.energy.EnergyCell;
import com.toxineren.exoframes.core.frame.FrameBuild;
import com.toxineren.exoframes.core.frame.FrameRules;
import com.toxineren.exoframes.core.frame.FrameState;
import com.toxineren.exoframes.core.module.ModuleType;
import com.toxineren.exoframes.core.module.MountedModule;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.StringTag;
import org.junit.jupiter.api.Test;

/** Riassunto visivo nel tag radice dello stack (solo classi NBT, nessun bootstrap). */
class SuitSummaryTagsTest {

    private static final Appearance PAINTED = new Appearance(0x123456, 0xABCDEF,
            List.of(new Decal("minecraft:creeper", "red")));

    /** Le regole del server, con i valori predefiniti. */
    private static final FrameRules RULES = new FrameRules(ExoframesConfig.defaults());

    private static SuitSummary roundTrip(SuitSummary summary) {
        CompoundTag root = new CompoundTag();
        SuitSummaryTags.write(root, summary);
        return SuitSummaryTags.read(root).orElseThrow();
    }

    /** Un tag radice con un riassunto scritto a mano: una voce per slot con livello e condizione dati. */
    private static CompoundTag rootWith(Map<String, CompoundTag> entries) {
        CompoundTag pieces = new CompoundTag();
        entries.forEach(pieces::put);
        CompoundTag visual = new CompoundTag();
        visual.put(NbtKeys.PIECES, pieces);
        CompoundTag root = new CompoundTag();
        root.put(NbtKeys.VISUAL, visual);
        return root;
    }

    private static CompoundTag entry(String tier, String condition) {
        CompoundTag tag = new CompoundTag();
        tag.putString(NbtKeys.TIER, tier);
        if (condition != null) {
            tag.putString(NbtKeys.CONDITION, condition);
        }
        return tag;
    }

    @Test
    void roundTripKeepsEveryPiece() {
        Map<PieceSlot, PieceLook> pieces = new EnumMap<>(PieceSlot.class);
        PieceCondition[] conditions = PieceCondition.values();
        for (PieceSlot slot : PieceSlot.values()) {
            Appearance appearance = slot == PieceSlot.TORSO ? PAINTED : Appearance.DEFAULT;
            pieces.put(slot, new PieceLook(Tier.SCRAP, conditions[slot.ordinal() % conditions.length], appearance));
        }
        SuitSummary summary = new SuitSummary(pieces);
        assertEquals(summary, roundTrip(summary));
        assertEquals(6, roundTrip(summary).pieces().size());
    }

    @Test
    void secondWriteReplacesTheFirst() {
        Map<PieceSlot, PieceLook> six = new EnumMap<>(PieceSlot.class);
        for (PieceSlot slot : PieceSlot.values()) {
            six.put(slot, new PieceLook(Tier.ARMORED, PieceCondition.INTACT, PAINTED));
        }
        assertEquals(6, six.size());
        SuitSummary two = new SuitSummary(Map.of(
                PieceSlot.HELMET, new PieceLook(Tier.SCRAP, PieceCondition.BROKEN, Appearance.DEFAULT),
                PieceSlot.LEFT_LEG, new PieceLook(Tier.PROTOTYPE, PieceCondition.DAMAGED, Appearance.DEFAULT)));

        CompoundTag root = new CompoundTag();
        SuitSummaryTags.write(root, new SuitSummary(six));
        SuitSummaryTags.write(root, two);
        assertEquals(Optional.of(two), SuitSummaryTags.read(root));
        assertEquals(2, root.getCompound(NbtKeys.VISUAL).getCompound(NbtKeys.PIECES).size());
    }

    @Test
    void bareFrameRoundTrips() {
        CompoundTag root = new CompoundTag();
        SuitSummaryTags.write(root, SuitSummary.BARE);
        assertTrue(root.contains(NbtKeys.VISUAL));
        assertEquals(Optional.of(SuitSummary.BARE), SuitSummaryTags.read(root));
    }

    @Test
    void missingVisualIsEmpty() {
        CompoundTag root = new CompoundTag();
        root.putInt(NbtKeys.ENERGY, 5);
        assertEquals(Optional.empty(), SuitSummaryTags.read(root));
    }

    @Test
    void visualOfWrongTypeIsEmpty() {
        CompoundTag root = new CompoundTag();
        root.putString(NbtKeys.VISUAL, "not a compound");
        assertEquals(Optional.empty(), SuitSummaryTags.read(root));
        root.put(NbtKeys.VISUAL, new ListTag());
        assertEquals(Optional.empty(), SuitSummaryTags.read(root));

        // visual compound ma con pieces o voci di tipo sbagliato: riassunto presente, pezzi saltati
        CompoundTag visual = new CompoundTag();
        visual.putInt(NbtKeys.PIECES, 7);
        root.put(NbtKeys.VISUAL, visual);
        assertEquals(Optional.of(SuitSummary.BARE), SuitSummaryTags.read(root));
        CompoundTag pieces = new CompoundTag();
        pieces.putInt("helmet", 3);
        CompoundTag wrongTier = new CompoundTag();
        wrongTier.putInt(NbtKeys.TIER, 1);
        pieces.put("torso", wrongTier);
        visual.put(NbtKeys.PIECES, pieces);
        assertEquals(Optional.of(SuitSummary.BARE), SuitSummaryTags.read(root));
    }

    @Test
    void unknownTierSkipsOnlyThatPiece() {
        Map<String, CompoundTag> entries = new HashMap<>();
        entries.put("helmet", entry("mythril", "intact"));
        entries.put("torso", entry(Tier.ARMORED.id(), "damaged"));
        entries.put("tail", entry(Tier.SCRAP.id(), "intact"));
        SuitSummary read = SuitSummaryTags.read(rootWith(entries)).orElseThrow();
        assertEquals(Map.of(PieceSlot.TORSO, new PieceLook(Tier.ARMORED, PieceCondition.DAMAGED, Appearance.DEFAULT)),
                read.pieces());
    }

    @Test
    void unknownConditionReadsAsIntact() {
        Map<String, CompoundTag> entries = new HashMap<>();
        entries.put("helmet", entry(Tier.SCRAP.id(), "melted"));
        entries.put("torso", entry(Tier.SCRAP.id(), null));
        CompoundTag wrongType = entry(Tier.SCRAP.id(), null);
        wrongType.put(NbtKeys.CONDITION, IntTag.valueOf(3));
        entries.put("left_arm", wrongType);
        entries.put("right_arm", entry(Tier.SCRAP.id(), "broken"));
        SuitSummary read = SuitSummaryTags.read(rootWith(entries)).orElseThrow();
        assertEquals(PieceCondition.INTACT, read.pieces().get(PieceSlot.HELMET).condition());
        assertEquals(PieceCondition.INTACT, read.pieces().get(PieceSlot.TORSO).condition());
        assertEquals(PieceCondition.INTACT, read.pieces().get(PieceSlot.LEFT_ARM).condition());
        assertEquals(PieceCondition.BROKEN, read.pieces().get(PieceSlot.RIGHT_ARM).condition());
    }

    @Test
    void ofFrameStateCopiesTierConditionAndAppearance() {
        FrameState state = new FrameState(ExoframesConfig.defaults());
        state.mount(new Piece(PieceSlot.HELMET, Tier.ARMORED, 400, 400));
        state.mount(new Piece(PieceSlot.TORSO, Tier.SCRAP, 100, 30));
        state.mount(new Piece(PieceSlot.LEFT_LEG, Tier.PROTOTYPE, 200, 0));
        state.setAppearance(PieceSlot.TORSO, PAINTED);

        SuitSummary summary = SuitSummary.of(state, RULES);
        assertEquals(Map.of(
                PieceSlot.HELMET, new PieceLook(Tier.ARMORED, PieceCondition.INTACT, Appearance.DEFAULT),
                PieceSlot.TORSO, new PieceLook(Tier.SCRAP, PieceCondition.DAMAGED, PAINTED),
                PieceSlot.LEFT_LEG, new PieceLook(Tier.PROTOTYPE, PieceCondition.BROKEN, Appearance.DEFAULT)),
                summary.pieces());
        // uno stato vuoto non ha la cella: telaio nudo a luci spente, non BARE
        assertEquals(new SuitSummary(Map.of(), false, false),
                SuitSummary.of(new FrameState(ExoframesConfig.defaults()), RULES));

        // la mappa e' una copia non modificabile
        state.unmount(PieceSlot.HELMET);
        assertTrue(summary.pieces().containsKey(PieceSlot.HELMET));
        assertThrows(UnsupportedOperationException.class, () -> summary.pieces().remove(PieceSlot.TORSO));
        assertFalse(SuitSummary.of(state, RULES).pieces().containsKey(PieceSlot.HELMET));
    }

    /**
     * Le luci sono accese solo se il telaio ha una cella con almeno 1 RE, nelle due corporature (design exoframe
     * pesante §12.8): sotto il 10 % restano accese, a 0 RE e senza cella si spengono, e i pezzi non cambiano. Un
     * riassunto fatto dai soli pezzi e' acceso.
     */
    @Test
    void lightsFollowTheCellOfTheState() {
        Map<PieceSlot, PieceLook> pieces = Map.of(PieceSlot.TORSO,
                new PieceLook(Tier.SCRAP, PieceCondition.DAMAGED, PAINTED));
        assertTrue(new SuitSummary(pieces).lit(), "a summary made of pieces only is lit");
        assertTrue(SuitSummary.BARE.lit(), "BARE is lit");

        for (FrameBuild build : FrameBuild.values()) {
            FrameState state = new FrameState(ExoframesConfig.defaults(), build);
            state.mount(new Piece(PieceSlot.TORSO, Tier.SCRAP, 100, 30));
            state.setAppearance(PieceSlot.TORSO, PAINTED);
            state.insertCell(EnergyCell.full(10_000));
            assertEquals(new SuitSummary(pieces), SuitSummary.of(state, RULES), build + ": lit with a full cell");
            state.insertCell(new EnergyCell(10_000, 1));
            assertEquals(new SuitSummary(pieces), SuitSummary.of(state, RULES), build + ": lit at 1 RE");

            state.insertCell(EnergyCell.empty(10_000));
            assertEquals(new SuitSummary(pieces, false, false), SuitSummary.of(state, RULES), build + ": off at 0 RE");
            state.removeCell();
            assertEquals(new SuitSummary(pieces, false, false), SuitSummary.of(state, RULES),
                    build + ": off without a cell");
        }
    }

    /**
     * Nel tag {@code visual} la chiave {@code unlit} c'e' solo a luci spente (design exoframe pesante §12.8): un telaio
     * acceso resta scritto com'era, e un {@code visual} senza la chiave (quello di un jar di prima), con la chiave a
     * falso o con un testo al suo posto si legge acceso.
     */
    @Test
    void unlitIsWrittenOnlyWithTheLightsOff() {
        Map<PieceSlot, PieceLook> pieces = Map.of(PieceSlot.TORSO,
                new PieceLook(Tier.SCRAP, PieceCondition.DAMAGED, PAINTED));
        SuitSummary lit = new SuitSummary(pieces);
        SuitSummary unlit = new SuitSummary(pieces, false, false);
        CompoundTag root = new CompoundTag();
        SuitSummaryTags.write(root, lit);
        CompoundTag litVisual = root.getCompound(NbtKeys.VISUAL);
        assertEquals(Set.of(NbtKeys.PIECES), litVisual.getAllKeys(), "keys of a lit visual");
        assertEquals(Optional.of(lit), SuitSummaryTags.read(root));

        SuitSummaryTags.write(root, unlit);
        CompoundTag visual = root.getCompound(NbtKeys.VISUAL);
        assertEquals(Set.of(NbtKeys.PIECES, NbtKeys.UNLIT), visual.getAllKeys(), "keys of an unlit visual");
        assertEquals(ByteTag.valueOf(true), visual.get(NbtKeys.UNLIT));
        assertEquals(litVisual.get(NbtKeys.PIECES), visual.get(NbtKeys.PIECES), "the pieces do not change");
        assertEquals(Optional.of(unlit), SuitSummaryTags.read(root));

        visual.putBoolean(NbtKeys.UNLIT, false);
        assertEquals(Optional.of(lit), SuitSummaryTags.read(root), "unlit set to false");
        visual.putString(NbtKeys.UNLIT, "true");
        assertEquals(Optional.of(lit), SuitSummaryTags.read(root), "a text in place of unlit");
        visual.remove(NbtKeys.UNLIT);
        assertEquals(Optional.of(lit), SuitSummaryTags.read(root), "no unlit, as an older jar writes it");

        // le luci tornano accese: la chiave se ne va
        SuitSummaryTags.write(root, unlit);
        SuitSummaryTags.write(root, lit);
        assertEquals(Set.of(NbtKeys.PIECES), root.getCompound(NbtKeys.VISUAL).getAllKeys(), "keys once lit again");
    }

    /**
     * Il riassunto di una tuta senza moduli resta quello di prima di loro, al byte (design moduli §15.3): i dati che il
     * gioco manda a chi la vede non cambiano, e una tuta che li ha persi torna a scriversi cosi'.
     */
    @Test
    void aSuitWithoutModulesWritesNothingNew() throws IOException {
        for (FrameBuild build : FrameBuild.values()) {
            FrameState state = sixPieces(build);
            state.setAppearance(PieceSlot.TORSO, PAINTED);
            CompoundTag pieces = new CompoundTag();
            for (PieceSlot slot : PieceSlot.values()) {
                CompoundTag piece = entry(Tier.SCRAP.id(), "intact");
                if (slot == PieceSlot.TORSO) {
                    piece.putInt("color_primary", 0x123456);
                    piece.putInt("color_secondary", 0xABCDEF);
                    CompoundTag decal = new CompoundTag();
                    decal.putString("pattern", "minecraft:creeper");
                    decal.putString("color", "red");
                    ListTag decals = new ListTag();
                    decals.add(decal);
                    piece.put("decals", decals);
                }
                pieces.put(slot.name().toLowerCase(Locale.ROOT), piece);
            }
            CompoundTag visual = new CompoundTag();
            visual.put("pieces", pieces);
            CompoundTag before = new CompoundTag();
            before.put("visual", visual);

            assertWritten(before, SuitSummary.of(state, RULES), build + " with a charged cell");
            state.installModule(PieceSlot.HELMET, ModuleType.NIGHT_VISION);
            state.activeToggles().add(ModuleType.NIGHT_VISION);
            assertNotEquals(before, written(SuitSummary.of(state, RULES)), "premise: " + build + " with a module");
            state.uninstallModule(PieceSlot.HELMET, ModuleType.NIGHT_VISION);
            assertWritten(before, SuitSummary.of(state, RULES), build + " after losing its module");

            state.removeCell();
            visual.putBoolean("unlit", true);
            assertWritten(before, SuitSummary.of(state, RULES), build + " without a cell");
        }
    }

    /**
     * Il riassunto dice a chi vede la tuta i moduli di ogni pezzo nell'ordine di montaggio, quali funzionano per le
     * regole del server, e se il visore e' acceso (design moduli §15.3, §15.5).
     */
    @Test
    void summaryCarriesModulesAndWhichWork() {
        FrameState state = sixPieces(FrameBuild.STANDARD);
        state.setReinforced(true); // due posti per gamba
        state.installModule(PieceSlot.HELMET, ModuleType.NIGHT_VISION);
        state.installModule(PieceSlot.LEFT_ARM, ModuleType.HYDRAULIC_BLADE);
        state.installModule(PieceSlot.LEFT_LEG, ModuleType.SHOCKWAVE);
        state.installModule(PieceSlot.LEFT_LEG, ModuleType.SERVOS);
        state.installModule(PieceSlot.RIGHT_LEG, ModuleType.SERVOS);

        SuitSummary off = assertRoundTrip(state, "visor off");
        assertFalse(off.visorOn(), "visor switched off");
        assertEquals(List.of(new MountedModule(ModuleType.NIGHT_VISION, true)), modulesOf(off, PieceSlot.HELMET));
        // onda d'urto su una gamba sola: montata, ma non va
        assertEquals(List.of(new MountedModule(ModuleType.SHOCKWAVE, false),
                new MountedModule(ModuleType.SERVOS, true)), modulesOf(off, PieceSlot.LEFT_LEG));
        assertEquals(List.of(), modulesOf(off, PieceSlot.TORSO));

        state.activeToggles().add(ModuleType.NIGHT_VISION);
        assertTrue(assertRoundTrip(state, "visor on").visorOn(), "visor switched on");

        state.pieces().get(PieceSlot.LEFT_ARM).damage(Integer.MAX_VALUE);
        SuitSummary broken = assertRoundTrip(state, "broken arm");
        assertEquals(List.of(new MountedModule(ModuleType.HYDRAULIC_BLADE, false)),
                modulesOf(broken, PieceSlot.LEFT_ARM));
        assertTrue(broken.visorOn(), "the visor does not care about the arm");

        state.insertCell(new EnergyCell(10_000, 999));
        SuitSummary low = assertRoundTrip(state, "low energy");
        assertFalse(low.visorOn(), "the visor goes off under ten percent");
        for (PieceSlot slot : PieceSlot.values()) {
            assertTrue(modulesOf(low, slot).stream().noneMatch(MountedModule::works), "nothing works at low energy");
        }
        assertTrue(low.lit(), "the lamps of the suit stay on at low energy");
    }

    /**
     * Gli id che questo jar non conosce si saltano, e solo loro; una lista che non e' di testi, o una chiave di un
     * altro tipo, vale nessun modulo (i dati degli item non sono fidati). Un modulo fuori dall'elenco di quelli fermi
     * funziona.
     */
    @Test
    void unknownModuleIdsAreSkipped() {
        CompoundTag leg = entry(Tier.SCRAP.id(), "intact");
        leg.put("modules", strings("gravity_gun", "servos", "", "shockwave", "servos"));
        leg.put("idle", strings("shockwave", "gravity_gun", "jetpack"));
        CompoundTag numbers = entry(Tier.SCRAP.id(), "intact");
        ListTag ints = new ListTag();
        ints.add(IntTag.valueOf(3));
        numbers.put("modules", ints);
        CompoundTag text = entry(Tier.SCRAP.id(), "intact");
        text.putString("modules", "servos");
        CompoundTag root = rootWith(Map.of("left_leg", leg, "right_leg", numbers, "torso", text));

        SuitSummary read = SuitSummaryTags.read(root).orElseThrow();

        assertEquals(List.of(new MountedModule(ModuleType.SERVOS, true),
                new MountedModule(ModuleType.SHOCKWAVE, false)), modulesOf(read, PieceSlot.LEFT_LEG));
        assertEquals(List.of(), modulesOf(read, PieceSlot.RIGHT_LEG), "a list of numbers");
        assertEquals(List.of(), modulesOf(read, PieceSlot.TORSO), "a text in place of the list");
        assertFalse(read.visorOn(), "no visor key");
    }

    /** I sei pezzi di Rottame integri, con una cella carica, senza moduli. */
    private static FrameState sixPieces(FrameBuild build) {
        FrameState state = new FrameState(ExoframesConfig.defaults(), build);
        for (PieceSlot slot : PieceSlot.values()) {
            state.mount(new Piece(slot, Tier.SCRAP, 100, 100));
        }
        state.insertCell(EnergyCell.full(10_000));
        return state;
    }

    private static List<MountedModule> modulesOf(SuitSummary summary, PieceSlot slot) {
        return summary.pieces().get(slot).modules();
    }

    /** Il riassunto dello stato, che letto dal suo tag torna uguale. */
    private static SuitSummary assertRoundTrip(FrameState state, String what) {
        SuitSummary summary = SuitSummary.of(state, RULES);
        assertEquals(summary, roundTrip(summary), what);
        return summary;
    }

    private static CompoundTag written(SuitSummary summary) {
        CompoundTag root = new CompoundTag();
        SuitSummaryTags.write(root, summary);
        return root;
    }

    /** Il tag di quel riassunto e' quello dato, al byte. */
    private static void assertWritten(CompoundTag expected, SuitSummary summary, String what) throws IOException {
        CompoundTag root = written(summary);
        assertEquals(expected, root, what);
        assertArrayEquals(bytes(expected), bytes(root), "bytes " + what);
    }

    private static byte[] bytes(CompoundTag tag) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        NbtIo.write(tag, new DataOutputStream(out));
        return out.toByteArray();
    }

    private static ListTag strings(String... values) {
        ListTag list = new ListTag();
        for (String value : values) {
            list.add(StringTag.valueOf(value));
        }
        return list;
    }

    @Test
    void writeKeepsOtherRootKeysAndAppearanceKeys() {
        CompoundTag root = new CompoundTag();
        root.putInt(NbtKeys.ENERGY, 42);
        SuitSummaryTags.write(root, new SuitSummary(
                Map.of(PieceSlot.TORSO, new PieceLook(Tier.SCRAP, PieceCondition.CRITICAL, PAINTED))));
        assertEquals(42, root.getInt(NbtKeys.ENERGY));
        CompoundTag torso = root.getCompound(NbtKeys.VISUAL).getCompound(NbtKeys.PIECES).getCompound("torso");
        assertEquals("scrap", torso.getString(NbtKeys.TIER));
        assertEquals("critical", torso.getString(NbtKeys.CONDITION));
        assertEquals(0x123456, torso.getInt(NbtKeys.COLOR_PRIMARY));
        assertEquals(StringTag.valueOf("red"),
                torso.getList(NbtKeys.DECALS, 10).getCompound(0).get(NbtKeys.COLOR));
    }
}
