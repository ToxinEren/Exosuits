package com.toxineren.exoframes.compat.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.toxineren.exoframes.compat.NbtKeys;
import com.toxineren.exoframes.core.armor.Appearance;
import com.toxineren.exoframes.core.armor.Decal;
import com.toxineren.exoframes.core.armor.Piece;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.armor.Tier;
import com.toxineren.exoframes.core.config.ExoframesConfig;
import com.toxineren.exoframes.core.energy.EnergyCell;
import com.toxineren.exoframes.core.frame.FrameBuild;
import com.toxineren.exoframes.core.frame.FrameRules;
import com.toxineren.exoframes.core.frame.FrameState;
import com.toxineren.exoframes.core.module.ModuleInstaller;
import com.toxineren.exoframes.core.module.ModuleType;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import org.junit.jupiter.api.Test;

/** Round trip e lettura tollerante dello schema NBT dello stato del telaio (solo classi NBT, nessun bootstrap). */
class FrameStateCodecTest {

    private final ExoframesConfig cfg = ExoframesConfig.defaults();

    private FrameState populated() {
        return populated(FrameBuild.STANDARD);
    }

    /** Lo stato con pezzi, moduli, riporti, cella, toggle e bandierine, della corporatura data. */
    private FrameState populated(FrameBuild build) {
        FrameState state = new FrameState(cfg, build);
        state.mount(new Piece(PieceSlot.HELMET, Tier.ARMORED, 400, 321));
        state.mount(new Piece(PieceSlot.TORSO, Tier.ARMORED, 500, 17));
        state.mount(new Piece(PieceSlot.LEFT_LEG, Tier.SCRAP, 100, 100));
        assertEquals(ModuleInstaller.Reason.OK, state.installModule(PieceSlot.HELMET, ModuleType.NIGHT_VISION));
        assertEquals(ModuleInstaller.Reason.OK, state.installModule(PieceSlot.HELMET, ModuleType.SCANNER));
        assertEquals(ModuleInstaller.Reason.OK, state.installModule(PieceSlot.TORSO, ModuleType.ENERGY_SHIELD));
        assertEquals(ModuleInstaller.Reason.OK, state.installModule(PieceSlot.LEFT_LEG, ModuleType.SERVOS));
        state.damageCarryMilli().put(PieceSlot.HELMET, 250);
        state.damageCarryMilli().put(PieceSlot.TORSO, 999);
        state.insertCell(new EnergyCell(cfg.energy.cellCapacity, 4_321));
        state.activeToggles().add(ModuleType.NIGHT_VISION);
        state.activeToggles().add(ModuleType.ENERGY_SHIELD);
        state.setReinforced(true);
        state.setOwner(UUID.fromString("12345678-9abc-def0-1234-56789abcdef0"));
        state.setUnlocked(true);
        return state;
    }

    private static void assertSameState(FrameState expected, FrameState actual) {
        assertEquals(expected.build(), actual.build());
        assertEquals(expected.pieces().keySet(), actual.pieces().keySet());
        for (Map.Entry<PieceSlot, Piece> e : expected.pieces().entrySet()) {
            Piece a = actual.pieces().get(e.getKey());
            assertEquals(e.getValue().slot(), a.slot());
            assertEquals(e.getValue().tier(), a.tier());
            assertEquals(e.getValue().durability(), a.durability());
            assertEquals(e.getValue().maxDurability(), a.maxDurability());
        }
        assertEquals(expected.modules(), actual.modules());
        assertEquals(expected.damageCarryMilli(), actual.damageCarryMilli());
        for (PieceSlot slot : PieceSlot.values()) {
            assertEquals(expected.appearance(slot), actual.appearance(slot));
        }
        if (expected.cell() == null) {
            assertNull(actual.cell());
        } else {
            assertEquals(expected.cell().capacity(), actual.cell().capacity());
            assertEquals(expected.cell().stored(), actual.cell().stored());
        }
        assertEquals(expected.activeToggles(), actual.activeToggles());
        assertEquals(expected.reinforced(), actual.reinforced());
        assertEquals(expected.owner(), actual.owner());
        assertEquals(expected.unlocked(), actual.unlocked());
    }

    @Test
    void populatedStateRoundTrips() {
        FrameState state = populated();
        assertSameState(state, FrameStateCodec.read(FrameStateCodec.write(state), cfg));
    }

    @Test
    void appearanceRoundTripsAfterMount() {
        FrameState state = populated();
        Appearance torso = new Appearance(0x112233, Appearance.UNPAINTED,
                List.of(new Decal("minecraft:stripe_bottom", "red"), new Decal("minecraft:creeper", "black")));
        state.setAppearance(PieceSlot.TORSO, torso);
        CompoundTag tag = FrameStateCodec.write(state);
        CompoundTag torsoTag = tag.getCompound(NbtKeys.PIECES).getCompound("torso");
        assertEquals(0x112233, torsoTag.getInt(NbtKeys.COLOR_PRIMARY));
        assertFalse(torsoTag.contains(NbtKeys.COLOR_SECONDARY));
        FrameState read = FrameStateCodec.read(tag, cfg);
        assertEquals(torso, read.appearance(PieceSlot.TORSO));
        assertEquals(Appearance.DEFAULT, read.appearance(PieceSlot.HELMET));
        assertSameState(state, read);
    }

    @Test
    void emptyStateRoundTrips() {
        FrameState state = new FrameState(cfg);
        FrameState read = FrameStateCodec.read(FrameStateCodec.write(state), cfg);
        assertSameState(state, read);
        assertTrue(read.pieces().isEmpty());
        assertNull(read.owner());
    }

    /**
     * Il tag che la versione di prima del pesante scriveva per {@link #populated()}, scritto a mano chiave per chiave,
     * con le chiavi e gli id come stanno sul disco: il telaio di oggi deve scriverlo ancora identico (design exoframe
     * pesante §2.6).
     */
    private static CompoundTag populatedTagBeforeTheHeavy() {
        CompoundTag pieces = new CompoundTag();
        pieces.put("helmet", pieceTagBeforeTheHeavy("armored", 321, 400, List.of("night_vision", "scanner"), 250));
        pieces.put("torso", pieceTagBeforeTheHeavy("armored", 17, 500, List.of("energy_shield"), 999));
        pieces.put("left_leg", pieceTagBeforeTheHeavy("scrap", 100, 100, List.of("servos"), 0));
        CompoundTag cell = new CompoundTag();
        cell.putInt("energy", 4_321);
        cell.putInt("capacity", 10_000);
        CompoundTag root = new CompoundTag();
        root.put("pieces", pieces);
        root.put("cell", cell);
        root.put("active", stringList(List.of("night_vision", "energy_shield")));
        root.putBoolean("reinforced", true);
        root.put("owner", new IntArrayTag(new int[] {0x12345678, 0x9abcdef0, 0x12345678, 0x9abcdef0}));
        root.putBoolean("unlocked", true);
        return root;
    }

    /** La voce di un pezzo senza colori ne' decalcomanie, come la scriveva la versione di prima del pesante. */
    private static CompoundTag pieceTagBeforeTheHeavy(String tier, int durability, int maxDurability,
            List<String> modules, int carryMilli) {
        CompoundTag piece = new CompoundTag();
        piece.putString("tier", tier);
        piece.putInt("durability", durability);
        piece.putInt("max_durability", maxDurability);
        piece.put("modules", stringList(modules));
        piece.putInt("carry_milli", carryMilli);
        return piece;
    }

    private static ListTag stringList(List<String> values) {
        ListTag list = new ListTag();
        for (String value : values) {
            list.add(StringTag.valueOf(value));
        }
        return list;
    }

    /**
     * Un record scritto prima del pesante, senza la chiave {@code build}, e' il telaio di oggi: si legge con
     * {@code STANDARD} e con tutto il resto, con {@code read} e con {@code readTrusted} (design exoframe pesante §2.3).
     */
    @Test
    void recordWithoutBuildKeyIsStandard() {
        CompoundTag before = populatedTagBeforeTheHeavy();
        assertFalse(before.contains(NbtKeys.BUILD));
        FrameState read = FrameStateCodec.read(before, cfg);
        FrameState trusted = FrameStateCodec.readTrusted(before, cfg);
        assertEquals(FrameBuild.STANDARD, read.build());
        assertEquals(FrameBuild.STANDARD, trusted.build());
        assertSameState(populated(), read);
        assertSameState(populated(), trusted);
    }

    /**
     * I colori dei pezzi come stanno sul disco, con le due chiavi scritte qui per esteso: con un altro nome la vernice
     * di ogni telaio salvato, che si paga, sparirebbe senza una riga (design M4 §21.9). Un elmo a due colori, un torso
     * con il solo primario e una gamba mai dipinta, scritti a mano, si leggono con {@code read} e con
     * {@code readTrusted} e si riscrivono identici.
     */
    @Test
    void paintedRecordWithLiteralKeys() {
        CompoundTag onDisk = populatedTagBeforeTheHeavy();
        CompoundTag pieces = onDisk.getCompound("pieces");
        pieces.getCompound("helmet").putInt("color_primary", 0x3A6EA5);
        pieces.getCompound("helmet").putInt("color_secondary", 0xD9D9D9);
        pieces.getCompound("torso").putInt("color_primary", 0x112233);

        FrameState painted = populated();
        painted.setAppearance(PieceSlot.HELMET, new Appearance(0x3A6EA5, 0xD9D9D9, List.of()));
        painted.setAppearance(PieceSlot.TORSO, new Appearance(0x112233, Appearance.UNPAINTED, List.of()));
        assertSameState(painted, FrameStateCodec.read(onDisk, cfg));
        assertSameState(painted, FrameStateCodec.readTrusted(onDisk, cfg));
        assertEquals(onDisk, FrameStateCodec.write(painted));
    }

    /**
     * Il telaio di oggi scrive il tag di prima del pesante, chiave per chiave e senza {@code build} (design exoframe
     * pesante §2.6); il pesante con lo stesso contenuto scrive in piu' solo {@code build: "heavy"}, e va e torna con la
     * sua corporatura (§2.3), con {@code read} e con {@code readTrusted}, anche nel record del registro con l'armatura
     * stivata, che sta accanto allo stato.
     */
    @Test
    void heavyBuildRoundTripsAndStandardWritesNoKey() {
        CompoundTag standard = FrameStateCodec.write(populated());
        assertFalse(standard.contains(NbtKeys.BUILD));
        assertEquals(populatedTagBeforeTheHeavy(), standard);

        FrameState heavy = populated(FrameBuild.HEAVY);
        CompoundTag tag = FrameStateCodec.write(heavy);
        assertEquals(StringTag.valueOf("heavy"), tag.get(NbtKeys.BUILD));
        CompoundTag withoutBuild = tag.copy();
        withoutBuild.remove(NbtKeys.BUILD);
        assertEquals(standard, withoutBuild);
        assertSameState(heavy, FrameStateCodec.read(tag, cfg));
        assertSameState(heavy, FrameStateCodec.readTrusted(tag, cfg));

        // l'armatura stivata non e' nello stato: la conserva il record del registro, accanto allo stato
        CompoundTag item = new CompoundTag();
        item.putString("id", "minecraft:iron_helmet");
        item.putInt("count", 1);
        CompoundTag helmet = new CompoundTag();
        helmet.putString(NbtKeys.SLOT, "head");
        helmet.putInt(NbtKeys.DATA_VERSION, 3955);
        helmet.put(NbtKeys.ITEM, item);
        UUID frameId = UUID.fromString("00000000-0000-0000-0000-00000000000a");
        FrameStateSavedData data = FrameStateSavedData.createEmpty();
        data.place(new FrameRecord(frameId, heavy, List.of(helmet)),
                new PlacedSpot("minecraft:overworld", 1.5, 64.0, -2.25, 90.0F));
        FrameRecord again = FrameStateSavedData.load(data.write(new CompoundTag()), FrameStateCodec::read)
                .placed(frameId);
        assertSameState(heavy, again.state());
        assertEquals(List.of(helmet), again.stowed());
    }

    /**
     * Un id di corporatura che questa versione non conosce, anche vuoto, o un valore che non e' una stringa: la
     * lettura lancia, con il valore nel messaggio, invece di leggere il telaio come uno di oggi, che il salvataggio
     * dopo cambierebbe per sempre (design exoframe pesante §2.7).
     */
    @Test
    void unknownBuildIdIsRefused() {
        assertBuildRefused(StringTag.valueOf("giant"), "unknown frame build: giant");
        assertBuildRefused(StringTag.valueOf(""), "unknown frame build: ");
        assertBuildRefused(IntTag.valueOf(3), "unknown frame build: 3");
    }

    /** Lo stato del pesante con {@code value} sotto {@code build}: {@code read} e {@code readTrusted} lanciano. */
    private void assertBuildRefused(Tag value, String message) {
        CompoundTag tag = FrameStateCodec.write(populated(FrameBuild.HEAVY));
        tag.put(NbtKeys.BUILD, value);
        assertEquals(message, assertThrows(IllegalArgumentException.class,
                () -> FrameStateCodec.read(tag, cfg)).getMessage());
        assertEquals(message, assertThrows(IllegalArgumentException.class,
                () -> FrameStateCodec.readTrusted(tag, cfg)).getMessage());
    }

    @Test
    void carryOutOfRangeIsClamped() {
        CompoundTag tag = FrameStateCodec.write(populated());
        CompoundTag pieces = tag.getCompound(NbtKeys.PIECES);
        pieces.getCompound("helmet").putInt(NbtKeys.CARRY_MILLI, 5_000);
        pieces.getCompound("torso").putInt(NbtKeys.CARRY_MILLI, -7);
        FrameState read = FrameStateCodec.read(tag, cfg);
        assertEquals(999, read.damageCarryMilli().get(PieceSlot.HELMET));
        assertEquals(0, read.damageCarryMilli().getOrDefault(PieceSlot.TORSO, 0));
    }

    @Test
    void unknownIdsAreIgnored() {
        CompoundTag tag = FrameStateCodec.write(populated());
        CompoundTag pieces = tag.getCompound(NbtKeys.PIECES);
        pieces.put("tail", pieces.getCompound("helmet").copy());
        pieces.getCompound("left_leg").putString(NbtKeys.TIER, "adamantium");
        ListTag helmetModules = pieces.getCompound("helmet").getList(NbtKeys.MODULES, 8);
        helmetModules.add(StringTag.valueOf("laser_eyes"));
        tag.getList(NbtKeys.ACTIVE, 8).add(StringTag.valueOf("cloak"));
        FrameState read = FrameStateCodec.read(tag, cfg);
        assertEquals(Set.of(PieceSlot.HELMET, PieceSlot.TORSO), read.pieces().keySet());
        assertEquals(List.of(ModuleType.NIGHT_VISION, ModuleType.SCANNER), read.modules().get(PieceSlot.HELMET));
        assertEquals(Set.of(ModuleType.NIGHT_VISION, ModuleType.ENERGY_SHIELD), read.activeToggles());
    }

    @Test
    void togglesAreRestoredOnlyForInstalledToggleModules() {
        CompoundTag tag = FrameStateCodec.write(populated());
        ListTag active = tag.getList(NbtKeys.ACTIVE, 8);
        active.add(StringTag.valueOf(ModuleType.SCANNER.id()));
        active.add(StringTag.valueOf(ModuleType.SERVOS.id()));
        active.add(StringTag.valueOf(ModuleType.JETPACK.id()));
        FrameState read = FrameStateCodec.read(tag, cfg);
        // SCANNER e' un toggle installato; SERVOS e' installato ma passivo; JETPACK non e' installato
        assertEquals(Set.of(ModuleType.NIGHT_VISION, ModuleType.ENERGY_SHIELD, ModuleType.SCANNER),
                read.activeToggles());

        CompoundTag bare = FrameStateCodec.write(new FrameState(cfg));
        bare.getList(NbtKeys.ACTIVE, 8).add(StringTag.valueOf(ModuleType.NIGHT_VISION.id()));
        assertTrue(FrameStateCodec.read(bare, cfg).activeToggles().isEmpty());
    }

    @Test
    void pieceEntriesUseTheSharedReader() {
        CompoundTag tag = FrameStateCodec.write(populated());
        CompoundTag pieces = tag.getCompound(NbtKeys.PIECES);
        pieces.getCompound("helmet").putInt(NbtKeys.DURABILITY, 9_999);
        pieces.getCompound("torso").putInt(NbtKeys.MAX_DURABILITY, 0);
        ListTag legModules = pieces.getCompound("left_leg").getList(NbtKeys.MODULES, 8);
        legModules.add(StringTag.valueOf(ModuleType.SERVOS.id()));
        legModules.add(StringTag.valueOf(ModuleType.SHOCKWAVE.id()));
        FrameState read = FrameStateCodec.read(tag, cfg);
        assertEquals(400, read.pieces().get(PieceSlot.HELMET).durability());
        assertFalse(read.pieces().containsKey(PieceSlot.TORSO));
        assertEquals(List.of(ModuleType.SERVOS, ModuleType.SHOCKWAVE), read.modules().get(PieceSlot.LEFT_LEG));
    }

    /**
     * Il caricamento sul server non butta i moduli che la sua config non ammette, perche' sono oggetti pagati (design
     * moduli §5.2). Un elmo con due moduli e un torso con due, uno dei quali vuole un livello piu' alto, letti da una
     * config che a quei pezzi non da' posti: con {@code read}, come con {@code readTrusted}, restano tutti, con i
     * toggle accesi. Restano anche nell'ordine di montaggio, che nell'elmo non e' quello di {@link ModuleType}: decide
     * chi ha il posto (§5.1). Le regole li tengono spenti, con un posto riaccendono il primo dell'elmo, e l'altro si
     * puo' togliere.
     */
    @Test
    void serverKeepsModulesItsConfigWouldRefuse() {
        ExoframesConfig reader = ExoframesConfig.defaults();
        reader.pieces.baseModuleSlots.put(PieceSlot.HELMET, 0);
        reader.pieces.baseModuleSlots.put(PieceSlot.TORSO, 0);
        FrameState state = new FrameState(cfg);
        state.insertCell(EnergyCell.full(cfg.energy.cellCapacity));
        state.mount(Piece.fresh(PieceSlot.HELMET, Tier.SCRAP, cfg.tiers));
        state.mount(Piece.fresh(PieceSlot.TORSO, Tier.SCRAP, cfg.tiers));
        state.restoreModules(PieceSlot.HELMET, List.of(ModuleType.SCANNER, ModuleType.NIGHT_VISION));
        state.restoreModules(PieceSlot.TORSO, List.of(ModuleType.JETPACK, ModuleType.ENERGY_SHIELD));
        state.activeToggles().add(ModuleType.NIGHT_VISION);
        state.activeToggles().add(ModuleType.ENERGY_SHIELD);
        CompoundTag tag = FrameStateCodec.write(state);

        FrameState loaded = FrameStateCodec.read(tag, reader);
        assertSameState(state, loaded);
        assertSameState(state, FrameStateCodec.readTrusted(tag, reader));
        assertEquals(Map.of(PieceSlot.HELMET, List.of(ModuleType.SCANNER, ModuleType.NIGHT_VISION),
                PieceSlot.TORSO, List.of(ModuleType.JETPACK, ModuleType.ENERGY_SHIELD)), loaded.modules());
        assertEquals(Set.of(ModuleType.NIGHT_VISION, ModuleType.ENERGY_SHIELD), loaded.activeToggles());

        assertEquals(Set.of(), new FrameRules(reader).evaluate(loaded).operationalModules(), "no places");
        reader.pieces.baseModuleSlots.put(PieceSlot.HELMET, 1);
        assertEquals(Set.of(ModuleType.SCANNER), new FrameRules(reader).evaluate(loaded).operationalModules(),
                "one place in the helmet");
        assertTrue(loaded.uninstallModule(PieceSlot.HELMET, ModuleType.NIGHT_VISION), "a module past the places");
    }

    @Test
    void trustedReadDropsDuplicateModules() {
        CompoundTag tag = FrameStateCodec.write(populated());
        ListTag helmetModules = tag.getCompound(NbtKeys.PIECES).getCompound("helmet").getList(NbtKeys.MODULES, 8);
        helmetModules.add(StringTag.valueOf(ModuleType.SCANNER.id()));
        helmetModules.add(StringTag.valueOf(ModuleType.NIGHT_VISION.id()));
        helmetModules.add(StringTag.valueOf("laser_eyes"));
        FrameState read = FrameStateCodec.readTrusted(tag, cfg);
        assertEquals(List.of(ModuleType.NIGHT_VISION, ModuleType.SCANNER), read.modules().get(PieceSlot.HELMET));
        assertSameState(populated(), read);
    }

    /** Lo stato di una cella da 20 000 con 15 000 RE, scritto con {@code write}. */
    private CompoundTag bigCellTag() {
        FrameState state = new FrameState(cfg);
        state.insertCell(new EnergyCell(20_000, 15_000));
        return FrameStateCodec.write(state);
    }

    /**
     * Una cella la cui carica salvata sta nella capacita' della config prende quella capacita' (design §12.10), anche
     * se la capacita' scritta e' piu' grande o manca.
     */
    @Test
    void readGivesTheConfigCapacityToACellWhoseChargeFits() {
        CompoundTag tag = cellTag(50_000, 4_000);
        EnergyCell cell = FrameStateCodec.read(tag, cfg).cell();
        assertEquals(10_000, cell.capacity());
        assertEquals(4_000, cell.stored());

        tag.getCompound(NbtKeys.CELL).remove(NbtKeys.CAPACITY);
        tag.getCompound(NbtKeys.CELL).putInt(NbtKeys.ENERGY, 3_000);
        EnergyCell withoutCapacity = FrameStateCodec.read(tag, cfg).cell();
        assertEquals(10_000, withoutCapacity.capacity());
        assertEquals(3_000, withoutCapacity.stored());
    }

    /**
     * Una cella che tiene piu' della capacita' della config non perde nulla al caricamento: tiene la capacita' scritta
     * e la sua carica (design §12.10, un avvio con la config rovinata non distrugge l'energia salvata).
     */
    @Test
    void readNeverCutsAChargeAboveTheConfigCapacity() {
        EnergyCell cell = FrameStateCodec.read(cellTag(50_000, 40_000), cfg).cell();
        assertEquals(50_000, cell.capacity());
        assertEquals(40_000, cell.stored());

        EnergyCell big = FrameStateCodec.read(bigCellTag(), cfg).cell();
        assertEquals(20_000, big.capacity());
        assertEquals(15_000, big.stored());
    }

    /**
     * Senza una capacita' scritta valida (assente, zero, negativa o piu' piccola della carica) la cella che tiene piu'
     * della config prende come capacita' la carica stessa.
     */
    @Test
    void readUsesTheChargeAsCapacityWithoutAValidWrittenOne() {
        for (int written : new int[] {0, -5, 30_000}) {
            CompoundTag tag = cellTag(written, 40_000);
            EnergyCell cell = FrameStateCodec.read(tag, cfg).cell();
            assertEquals(40_000, cell.capacity(), "written capacity " + written);
            assertEquals(40_000, cell.stored(), "written capacity " + written);
        }
        CompoundTag missing = cellTag(50_000, 40_000);
        missing.getCompound(NbtKeys.CELL).remove(NbtKeys.CAPACITY);
        EnergyCell cell = FrameStateCodec.read(missing, cfg).cell();
        assertEquals(40_000, cell.capacity());
        assertEquals(40_000, cell.stored());
    }

    /** Lo stato con la sola cella, scritta a mano: capacita' {@code capacity} e carica {@code energy}. */
    private CompoundTag cellTag(int capacity, int energy) {
        CompoundTag tag = FrameStateCodec.write(new FrameState(cfg));
        CompoundTag cell = new CompoundTag();
        cell.putInt(NbtKeys.ENERGY, energy);
        cell.putInt(NbtKeys.CAPACITY, capacity);
        tag.put(NbtKeys.CELL, cell);
        return tag;
    }

    @Test
    void readTrustedKeepsTheSentCapacity() {
        EnergyCell cell = FrameStateCodec.readTrusted(bigCellTag(), cfg).cell();
        assertEquals(20_000, cell.capacity());
        assertEquals(15_000, cell.stored());
    }

    @Test
    void writeStillHasTheCapacityKey() {
        CompoundTag cellTag = bigCellTag().getCompound(NbtKeys.CELL);
        assertEquals(20_000, cellTag.getInt(NbtKeys.CAPACITY));
        assertEquals(15_000, cellTag.getInt(NbtKeys.ENERGY));
    }

    @Test
    void malformedOwnerIsAbsent() {
        CompoundTag tag = FrameStateCodec.write(populated());
        tag.put(NbtKeys.OWNER, new IntArrayTag(new int[] {1, 2, 3}));
        FrameState read = FrameStateCodec.read(tag, cfg);
        assertNull(read.owner());
        assertTrue(read.unlocked());
    }

    @Test
    void schemaReadUuidRequiresFourInts() {
        CompoundTag tag = new CompoundTag();
        assertFalse(SchemaIds.readUuid(tag, NbtKeys.OWNER).isPresent());
        tag.put(NbtKeys.OWNER, new IntArrayTag(new int[] {1, 2, 3}));
        assertFalse(SchemaIds.readUuid(tag, NbtKeys.OWNER).isPresent());
        tag.put(NbtKeys.OWNER, new IntArrayTag(new int[] {1, 2, 3, 4, 5}));
        assertFalse(SchemaIds.readUuid(tag, NbtKeys.OWNER).isPresent());
        tag.putString(NbtKeys.OWNER, "not-an-array");
        assertFalse(SchemaIds.readUuid(tag, NbtKeys.OWNER).isPresent());
        tag.put(NbtKeys.OWNER, new IntArrayTag(new int[] {1, 2, 3, 4}));
        assertEquals(new UUID(0x0000000100000002L, 0x0000000300000004L),
                SchemaIds.readUuid(tag, NbtKeys.OWNER).orElseThrow());
    }

    @Test
    void savedDataWithMalformedOwnerKeepsBothEntries() {
        UUID good = UUID.fromString("00000000-0000-0000-0000-000000000001");
        UUID odd = UUID.fromString("00000000-0000-0000-0000-000000000002");
        CompoundTag frames = new CompoundTag();
        frames.put(good.toString(), FrameStateCodec.write(populated()));
        CompoundTag malformed = FrameStateCodec.write(populated());
        malformed.put(NbtKeys.OWNER, new IntArrayTag(new int[] {1, 2, 3}));
        frames.put(odd.toString(), malformed);
        CompoundTag root = new CompoundTag();
        root.put("frames", frames);
        FrameStateSavedData data = FrameStateSavedData.load(root, FrameStateCodec::read);
        assertSameState(populated(), data.frames().get(good));
        assertNull(data.frames().get(odd).owner());
    }

    @Test
    void savedDataSkipsOnlyTheEntryWhoseReadThrows() {
        UUID good = UUID.fromString("00000000-0000-0000-0000-000000000001");
        UUID bad = UUID.fromString("00000000-0000-0000-0000-000000000002");
        CompoundTag frames = new CompoundTag();
        frames.put(good.toString(), FrameStateCodec.write(populated()));
        CompoundTag corrupt = FrameStateCodec.write(populated());
        corrupt.putBoolean("test_corrupt", true);
        frames.put(bad.toString(), corrupt);
        frames.put("not-a-uuid", FrameStateCodec.write(populated()));
        CompoundTag root = new CompoundTag();
        root.put("frames", frames);
        FrameStateSavedData data = FrameStateSavedData.load(root, (tag, config) -> {
            if (tag.getBoolean("test_corrupt")) {
                throw new IllegalStateException("corrupt entry");
            }
            return FrameStateCodec.read(tag, config);
        });
        assertEquals(Set.of(good), data.frames().keySet());
        assertSameState(populated(), data.frames().get(good));
    }
}
