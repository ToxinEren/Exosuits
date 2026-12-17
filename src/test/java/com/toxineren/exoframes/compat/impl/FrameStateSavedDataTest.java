package com.toxineren.exoframes.compat.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.toxineren.exoframes.compat.NbtKeys;
import com.toxineren.exoframes.core.armor.Piece;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.armor.Tier;
import com.toxineren.exoframes.core.config.ExoframesConfig;
import com.toxineren.exoframes.core.energy.EnergyCell;
import com.toxineren.exoframes.core.frame.FrameBuild;
import com.toxineren.exoframes.core.frame.FrameState;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import org.junit.jupiter.api.Test;

/** Registro dei telai del dato salvato: mappe indossati e piazzati, voci non lette, marcatore di schema (solo NBT). */
class FrameStateSavedDataTest {

    private static final UUID GOOD = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID BAD = UUID.fromString("00000000-0000-0000-0000-000000000002");
    private static final UUID OTHER = UUID.fromString("00000000-0000-0000-0000-000000000004");
    private static final UUID FRAME_A = UUID.fromString("00000000-0000-0000-0000-00000000000a");
    private static final UUID FRAME_B = UUID.fromString("00000000-0000-0000-0000-00000000000b");
    private static final PlacedSpot OVERWORLD_SPOT = new PlacedSpot("minecraft:overworld", 1.5, 64.0, -2.25, 90.0F);
    private static final PlacedSpot NETHER_SPOT = new PlacedSpot("minecraft:the_nether", -8.0, 32.5, 4.0, -45.0F);

    private static FrameState state() {
        FrameState state = new FrameState(ExoframesConfig.defaults());
        state.mount(new Piece(PieceSlot.HELMET, Tier.ARMORED, 400, 321));
        state.setUnlocked(true);
        return state;
    }

    /** Uno stato come tag (forma della voce di schema 1 e del campo {@code state} dello schema 2). */
    private static CompoundTag stateTag() {
        return FrameStateCodec.write(state());
    }

    /** Una voce di armatura stivata come la scrivera' il livello degli stack: qui e' solo un tag opaco. */
    private static CompoundTag stowedEntry(String slot, String itemId) {
        CompoundTag item = new CompoundTag();
        item.putString("id", itemId);
        item.putInt("count", 1);
        CompoundTag entry = new CompoundTag();
        entry.putString(NbtKeys.SLOT, slot);
        entry.putInt(NbtKeys.DATA_VERSION, 3955);
        entry.put(NbtKeys.ITEM, item);
        return entry;
    }

    /** Un record indossato di schema 2 con l'identita' data. */
    private static CompoundTag wornRecordTag(UUID frameId, CompoundTag state) {
        CompoundTag record = new CompoundTag();
        record.put(NbtKeys.ID, NbtUtils.createUUID(frameId));
        record.put(NbtKeys.STATE, state);
        record.put(NbtKeys.STOWED, new ListTag());
        return record;
    }

    /** Un record piazzato di schema 2 (la chiave della voce e' l'identita'). */
    private static CompoundTag placedRecordTag(CompoundTag state) {
        CompoundTag record = new CompoundTag();
        record.put(NbtKeys.STATE, state);
        record.put(NbtKeys.STOWED, new ListTag());
        record.putString(NbtKeys.DIM, "minecraft:overworld");
        ListTag pos = new ListTag();
        pos.add(DoubleTag.valueOf(1.0));
        pos.add(DoubleTag.valueOf(2.0));
        pos.add(DoubleTag.valueOf(3.0));
        record.put(NbtKeys.POS, pos);
        record.putFloat(NbtKeys.YAW, 0.0F);
        return record;
    }

    /**
     * Dato di schema 2 con un record indossato buono, uno il cui stato fa lanciare il lettore, uno con chiave non
     * UUID e uno non compound; fra i piazzati uno buono, uno senza posizione e uno con chiave non UUID.
     */
    private static CompoundTag mixedRoot() {
        CompoundTag worn = new CompoundTag();
        worn.put(GOOD.toString(), wornRecordTag(FRAME_A, stateTag()));
        CompoundTag corrupt = stateTag();
        corrupt.putBoolean("test_corrupt", true);
        worn.put(BAD.toString(), wornRecordTag(FRAME_B, corrupt));
        worn.put("not-a-uuid", wornRecordTag(UUID.randomUUID(), stateTag()));
        worn.put("00000000-0000-0000-0000-000000000003", StringTag.valueOf("garbage"));
        CompoundTag root = new CompoundTag();
        root.putInt(NbtKeys.SCHEMA, 2);
        root.put(NbtKeys.WORN, worn);
        CompoundTag placed = new CompoundTag();
        placed.put(FRAME_B.toString(), placedRecordTag(stateTag()));
        CompoundTag noPos = placedRecordTag(stateTag());
        noPos.remove(NbtKeys.POS);
        placed.put(UUID.randomUUID().toString(), noPos);
        placed.put("not-a-frame-id", placedRecordTag(stateTag()));
        root.put(NbtKeys.PLACED, placed);
        return root;
    }

    private static FrameStateSavedData loadThrowingOnMarked(CompoundTag root) {
        return FrameStateSavedData.load(root, (tag, config) -> {
            if (tag.getBoolean("test_corrupt")) {
                throw new IllegalStateException("corrupt entry");
            }
            return FrameStateCodec.read(tag, config);
        });
    }

    private static FrameStateSavedData empty() {
        return FrameStateSavedData.createEmpty();
    }

    private static FrameStateSavedData roundTrip(FrameStateSavedData data) {
        return FrameStateSavedData.load(data.write(new CompoundTag()), FrameStateCodec::read);
    }

    @Test
    void schema2RoundTripsWornAndPlaced() {
        FrameStateSavedData data = empty();
        FrameRecord worn = data.getOrCreateWorn(GOOD, FrameStateSavedDataTest::state);
        UUID placedId = data.place(new FrameRecord(FRAME_B, state()), OVERWORLD_SPOT);
        assertEquals(FRAME_B, placedId);

        CompoundTag written = data.write(new CompoundTag());
        assertEquals(2, written.getInt(NbtKeys.SCHEMA));
        assertFalse(written.contains("frames"));
        CompoundTag wornTag = written.getCompound(NbtKeys.WORN).getCompound(GOOD.toString());
        assertEquals(worn.frameId(), wornTag.getUUID(NbtKeys.ID));
        CompoundTag placedTag = written.getCompound(NbtKeys.PLACED).getCompound(FRAME_B.toString());
        assertEquals("minecraft:overworld", placedTag.getString(NbtKeys.DIM));

        FrameStateSavedData again = FrameStateSavedData.load(written, FrameStateCodec::read);
        assertEquals(worn.frameId(), again.worn(GOOD).frameId());
        assertEquals(FrameStateCodec.write(worn.state()), FrameStateCodec.write(again.worn(GOOD).state()));
        assertEquals(Set.of(GOOD), again.frames().keySet());
        assertEquals(FRAME_B, again.placed(FRAME_B).frameId());
        assertEquals(stateTag(), FrameStateCodec.write(again.placed(FRAME_B).state()));
        assertEquals(OVERWORLD_SPOT, again.spot(FRAME_B));
        assertEquals(written, again.write(new CompoundTag()));
    }

    /**
     * Il giro che tagliava la carica per sempre: un registro scritto con celle da 50 000, letto con la capacita' della
     * config a 10 000 (un avvio con la config ai predefiniti), salvato e riletto. La cella con 40 000 RE resta 40 000 di
     * 50 000 a ogni giro; quella con 4 000 RE, che ci sta, prende la capacita' della config (design §12.10).
     */
    @Test
    void loadAndSaveNeverCutAChargeAboveTheConfigCapacity() {
        ExoframesConfig big = ExoframesConfig.defaults();
        big.energy.cellCapacity = 50_000;
        ExoframesConfig small = ExoframesConfig.defaults();
        assertEquals(10_000, small.energy.cellCapacity);
        FrameStateSavedData data = empty();
        data.getOrCreateWorn(GOOD, () -> {
            FrameState state = new FrameState(big);
            state.insertCell(new EnergyCell(50_000, 40_000));
            return state;
        });
        FrameState placedState = new FrameState(big);
        placedState.insertCell(new EnergyCell(50_000, 4_000));
        data.place(new FrameRecord(FRAME_B, placedState), OVERWORLD_SPOT);

        CompoundTag written = data.write(new CompoundTag());
        for (int round = 1; round <= 2; round++) {
            FrameStateSavedData again = FrameStateSavedData.load(written,
                    (tag, config) -> FrameStateCodec.read(tag, small));
            EnergyCell worn = again.worn(GOOD).state().cell();
            assertEquals(50_000, worn.capacity(), "round " + round);
            assertEquals(40_000, worn.stored(), "round " + round);
            EnergyCell placed = again.placed(FRAME_B).state().cell();
            assertEquals(10_000, placed.capacity(), "round " + round);
            assertEquals(4_000, placed.stored(), "round " + round);
            written = again.write(new CompoundTag());
        }
    }

    @Test
    void enterMovesTheSameRecord() {
        FrameStateSavedData data = empty();
        FrameRecord record = new FrameRecord(FRAME_A, state());
        data.place(record, OVERWORLD_SPOT);

        assertTrue(data.enter(GOOD, FRAME_A));
        assertSame(record, data.worn(GOOD));
        assertNull(data.placed(FRAME_A));
        assertNull(data.spot(FRAME_A));
        assertTrue(data.placedIn("minecraft:overworld").isEmpty());
        assertSame(record.state(), data.frames().get(GOOD));
        assertFalse(data.enter(OTHER, FRAME_A));

        CompoundTag written = data.write(new CompoundTag());
        assertTrue(written.getCompound(NbtKeys.PLACED).isEmpty());
        assertEquals(Set.of(GOOD.toString()), written.getCompound(NbtKeys.WORN).getAllKeys());
    }

    @Test
    void enterFailsWhenPlayerAlreadyWearsOne() {
        FrameStateSavedData data = empty();
        FrameRecord worn = data.getOrCreateWorn(GOOD, FrameStateSavedDataTest::state);
        FrameRecord placed = new FrameRecord(FRAME_A, state());
        data.place(placed, OVERWORLD_SPOT);

        assertFalse(data.enter(GOOD, FRAME_A));
        assertSame(worn, data.worn(GOOD));
        assertSame(placed, data.placed(FRAME_A));
        assertEquals(OVERWORLD_SPOT, data.spot(FRAME_A));
        assertFalse(data.enter(OTHER, UUID.randomUUID()));
        assertNull(data.worn(OTHER));
    }

    @Test
    void exitMovesBackWithTheSpot() {
        FrameStateSavedData data = empty();
        FrameRecord worn = data.getOrCreateWorn(GOOD, FrameStateSavedDataTest::state);

        assertEquals(Optional.of(worn.frameId()), data.exit(GOOD, NETHER_SPOT));
        assertNull(data.worn(GOOD));
        assertTrue(data.frames().isEmpty());
        assertSame(worn, data.placed(worn.frameId()));
        assertEquals(NETHER_SPOT, data.spot(worn.frameId()));
        assertEquals(Optional.empty(), data.exit(GOOD, NETHER_SPOT));

        assertTrue(data.enter(OTHER, worn.frameId()));
        assertSame(worn, data.worn(OTHER));
    }

    @Test
    void placedInFiltersByDimension() {
        FrameStateSavedData data = empty();
        data.place(new FrameRecord(FRAME_A, state()), OVERWORLD_SPOT);
        data.place(new FrameRecord(FRAME_B, state()), NETHER_SPOT);
        UUID third = UUID.randomUUID();
        data.place(new FrameRecord(third, state()), new PlacedSpot("minecraft:overworld", 0, 70, 0, 0));

        assertEquals(List.of(FRAME_A, third), data.placedIn("minecraft:overworld"));
        assertEquals(List.of(FRAME_B), data.placedIn("minecraft:the_nether"));
        assertTrue(data.placedIn("minecraft:the_end").isEmpty());
        assertNull(data.place(new FrameRecord(FRAME_A, state()), NETHER_SPOT));
        assertEquals(OVERWORLD_SPOT, data.spot(FRAME_A));

        assertTrue(data.removePlaced(FRAME_A));
        assertFalse(data.removePlaced(FRAME_A));
        assertEquals(List.of(third), data.placedIn("minecraft:overworld"));
    }

    @Test
    void schema1FileBecomesWornRecords() {
        CompoundTag frames = new CompoundTag();
        frames.put(GOOD.toString(), stateTag());
        frames.put(OTHER.toString(), stateTag());
        CompoundTag corrupt = stateTag();
        corrupt.putBoolean("test_corrupt", true);
        frames.put(BAD.toString(), corrupt);
        CompoundTag root = new CompoundTag();
        root.putInt(NbtKeys.SCHEMA, 1);
        root.put("frames", frames);

        FrameStateSavedData data = loadThrowingOnMarked(root);
        assertEquals(Set.of(GOOD, OTHER), data.frames().keySet());
        assertNotNull(data.worn(GOOD).frameId());
        assertNotEquals(data.worn(GOOD).frameId(), data.worn(OTHER).frameId());
        assertEquals(stateTag(), FrameStateCodec.write(data.worn(GOOD).state()));
        assertTrue(data.worn(GOOD).stowed().isEmpty());
        // le identita' nuove vanno salvate subito, o cambierebbero a ogni caricamento
        assertTrue(data.isDirty());

        CompoundTag written = data.write(new CompoundTag());
        assertEquals(2, written.getInt(NbtKeys.SCHEMA));
        assertEquals(Set.of(GOOD.toString(), OTHER.toString()), written.getCompound(NbtKeys.WORN).getAllKeys());
        // la voce di schema 1 che non si legge resta com'era, nella sezione di schema 1
        assertEquals(Set.of(BAD.toString()), written.getCompound("frames").getAllKeys());
        assertEquals(corrupt, written.getCompound("frames").get(BAD.toString()));

        FrameStateSavedData again = loadThrowingOnMarked(written);
        assertEquals(data.worn(GOOD).frameId(), again.worn(GOOD).frameId());
        assertEquals(written, again.write(new CompoundTag()));
        // creare e togliere lo stato di quel giocatore non toglie la voce di schema 1 non letta
        again.getOrCreateWorn(BAD, FrameStateSavedDataTest::state);
        assertEquals(corrupt, again.write(new CompoundTag()).getCompound("frames").get(BAD.toString()));
        assertTrue(again.removeWorn(BAD));
        assertEquals(corrupt, again.write(new CompoundTag()).getCompound("frames").get(BAD.toString()));
        CompoundTag reloaded = roundTripThrowing(again).write(new CompoundTag());
        assertEquals(corrupt, reloaded.getCompound("frames").get(BAD.toString()));
    }

    @Test
    void writeStampsTheSchemaAndAbsentSchemaReadsAsOne() {
        CompoundTag frames = new CompoundTag();
        frames.put(GOOD.toString(), stateTag());
        CompoundTag root = new CompoundTag();
        root.put("frames", frames);
        FrameStateSavedData data = FrameStateSavedData.load(root, FrameStateCodec::read);
        assertEquals(Set.of(GOOD), data.frames().keySet());
        CompoundTag written = data.write(new CompoundTag());
        assertEquals(FrameStateSavedData.CURRENT_SCHEMA, written.getInt(NbtKeys.SCHEMA));
        assertEquals(2, FrameStateSavedData.CURRENT_SCHEMA);

        FrameStateSavedData again = FrameStateSavedData.load(written, FrameStateCodec::read);
        assertEquals(Set.of(GOOD), again.frames().keySet());
    }

    @Test
    void duplicateFrameIdStaysUnread() {
        CompoundTag worn = new CompoundTag();
        worn.put(GOOD.toString(), wornRecordTag(FRAME_A, stateTag()));
        CompoundTag placed = new CompoundTag();
        CompoundTag duplicatePlaced = placedRecordTag(stateTag());
        placed.put(FRAME_A.toString(), duplicatePlaced);
        placed.put(FRAME_B.toString(), placedRecordTag(stateTag()));
        CompoundTag root = new CompoundTag();
        root.putInt(NbtKeys.SCHEMA, 2);
        root.put(NbtKeys.WORN, worn);
        root.put(NbtKeys.PLACED, placed);

        FrameStateSavedData data = FrameStateSavedData.load(root, FrameStateCodec::read);
        assertEquals(FRAME_A, data.worn(GOOD).frameId());
        assertNull(data.placed(FRAME_A));
        assertNotNull(data.placed(FRAME_B));
        assertEquals(List.of(FRAME_B), data.placedIn("minecraft:overworld"));
        CompoundTag written = data.write(new CompoundTag());
        assertEquals(duplicatePlaced, written.getCompound(NbtKeys.PLACED).get(FRAME_A.toString()));

        // il telaio indossato esce: il record vivo prende la chiave, il doppione grezzo resta accanto, identico
        FrameRecord live = data.worn(GOOD);
        assertEquals(Optional.of(FRAME_A), data.exit(GOOD, NETHER_SPOT));
        CompoundTag afterExit = data.write(new CompoundTag()).getCompound(NbtKeys.PLACED);
        assertEquals("minecraft:the_nether", afterExit.getCompound(FRAME_A.toString()).getString(NbtKeys.DIM));
        assertTrue(containsValue(afterExit, duplicatePlaced));
        assertEquals(3, afterExit.size());
        FrameStateSavedData reloaded = roundTrip(data);
        assertEquals(NETHER_SPOT, reloaded.spot(FRAME_A));
        assertEquals(FrameStateCodec.write(live.state()), FrameStateCodec.write(reloaded.placed(FRAME_A).state()));
        CompoundTag afterReload = reloaded.write(new CompoundTag()).getCompound(NbtKeys.PLACED);
        assertTrue(containsValue(afterReload, duplicatePlaced));
        assertEquals(afterExit, afterReload);

        // due indossati con la stessa identita': uno solo si legge, l'altro resta identico fra i non letti
        CompoundTag twice = new CompoundTag();
        twice.put(GOOD.toString(), wornRecordTag(FRAME_A, stateTag()));
        twice.put(OTHER.toString(), wornRecordTag(FRAME_A, stateTag()));
        CompoundTag root2 = new CompoundTag();
        root2.putInt(NbtKeys.SCHEMA, 2);
        root2.put(NbtKeys.WORN, twice);
        FrameStateSavedData data2 = FrameStateSavedData.load(root2, FrameStateCodec::read);
        assertEquals(1, data2.frames().size());
        // fra due voci della stessa sezione vince la prima in ordine di chiave, non l'ordine della HashMap
        assertEquals(FRAME_A, data2.worn(GOOD).frameId());
        assertEquals(twice, data2.write(new CompoundTag()).getCompound(NbtKeys.WORN));
    }

    @Test
    void stowedTagsSurviveARoundTrip() {
        FrameStateSavedData data = empty();
        FrameRecord worn = data.getOrCreateWorn(GOOD, FrameStateSavedDataTest::state);
        worn.stowed().add(stowedEntry("head", "minecraft:iron_helmet"));
        worn.stowed().add(stowedEntry("feet", "minecraft:leather_boots"));
        FrameRecord placed = new FrameRecord(FRAME_A, state(), List.of(stowedEntry("chest", "minecraft:elytra")));
        data.place(placed, OVERWORLD_SPOT);

        FrameStateSavedData again = roundTrip(data);
        assertEquals(List.of(stowedEntry("head", "minecraft:iron_helmet"), stowedEntry("feet", "minecraft:leather_boots")),
                again.worn(GOOD).stowed());
        assertEquals(List.of(stowedEntry("chest", "minecraft:elytra")), again.placed(FRAME_A).stowed());
        again.placed(FRAME_A).stowed().clear();
        assertTrue(roundTrip(again).placed(FRAME_A).stowed().isEmpty());

        // uno stowed che non e' una lista di compound non si legge: il record resta intero fra i non letti
        CompoundTag root = new CompoundTag();
        CompoundTag wornSection = new CompoundTag();
        CompoundTag broken = wornRecordTag(FRAME_B, stateTag());
        broken.putString(NbtKeys.STOWED, "not a list");
        wornSection.put(OTHER.toString(), broken);
        root.put(NbtKeys.WORN, wornSection);
        FrameStateSavedData withBroken = FrameStateSavedData.load(root, FrameStateCodec::read);
        assertNull(withBroken.worn(OTHER));
        assertEquals(broken, withBroken.write(new CompoundTag()).getCompound(NbtKeys.WORN).get(OTHER.toString()));
    }

    @Test
    void removedRecordsKeepTheirStowedEntriesAsOrphans() {
        FrameStateSavedData data = empty();
        FrameState owned = state();
        owned.setOwner(OTHER);
        CompoundTag unknownItem = stowedEntry("head", "removed_mod:helmet");
        CompoundTag boots = stowedEntry("feet", "minecraft:leather_boots");
        data.place(new FrameRecord(FRAME_A, owned, List.of(unknownItem, boots)), OVERWORLD_SPOT);
        data.place(new FrameRecord(FRAME_B, state()), NETHER_SPOT);
        FrameRecord worn = data.getOrCreateWorn(GOOD, FrameStateSavedDataTest::state);
        data.addStowed(GOOD, List.of(stowedEntry("chest", "minecraft:elytra")));

        assertTrue(data.removePlaced(FRAME_A));
        assertTrue(data.removePlaced(FRAME_B)); // nessuna voce: nessun gruppo
        assertTrue(data.removeWorn(GOOD));

        CompoundTag placedGroup = new CompoundTag();
        placedGroup.put(NbtKeys.FRAME, NbtUtils.createUUID(FRAME_A));
        placedGroup.put(NbtKeys.OWNER, NbtUtils.createUUID(OTHER));
        ListTag placedEntries = new ListTag();
        placedEntries.add(unknownItem);
        placedEntries.add(boots);
        placedGroup.put(NbtKeys.ENTRIES, placedEntries);
        // il telaio indossato non ha proprietario: vale chi lo indossava
        CompoundTag wornGroup = new CompoundTag();
        wornGroup.put(NbtKeys.FRAME, NbtUtils.createUUID(worn.frameId()));
        wornGroup.put(NbtKeys.OWNER, NbtUtils.createUUID(GOOD));
        ListTag wornEntries = new ListTag();
        wornEntries.add(stowedEntry("chest", "minecraft:elytra"));
        wornGroup.put(NbtKeys.ENTRIES, wornEntries);
        assertEquals(List.of(placedGroup, wornGroup), data.orphaned());

        // si scrive e si rilegge identica, a ogni giro
        CompoundTag written = data.write(new CompoundTag());
        FrameStateSavedData again = FrameStateSavedData.load(written.copy(), FrameStateCodec::read);
        assertEquals(List.of(placedGroup, wornGroup), again.orphaned());
        assertEquals(written, again.write(new CompoundTag()));
    }

    @Test
    void orphanedListIsWrittenBackUnchanged() {
        CompoundTag group = new CompoundTag();
        group.put(NbtKeys.FRAME, NbtUtils.createUUID(FRAME_A));
        group.put(NbtKeys.ENTRIES, new ListTag());
        group.putString("added_later", "kept");
        ListTag list = new ListTag();
        list.add(group);
        CompoundTag root = new CompoundTag();
        root.putInt(NbtKeys.SCHEMA, 2);
        root.put(NbtKeys.WORN, new CompoundTag());
        root.put(NbtKeys.PLACED, new CompoundTag());
        root.put(NbtKeys.ORPHANED, list);
        CompoundTag original = root.copy();
        FrameStateSavedData data = FrameStateSavedData.load(root, FrameStateCodec::read);
        assertEquals(List.of(group), data.orphaned());
        assertEquals(original, data.write(new CompoundTag()));

        // un file senza la lista va bene, e non la scrive
        assertFalse(empty().write(new CompoundTag()).contains(NbtKeys.ORPHANED));

        // un valore inatteso non si perde: resta identico dentro un gruppo
        CompoundTag odd = new CompoundTag();
        odd.putInt(NbtKeys.SCHEMA, 2);
        odd.putString(NbtKeys.ORPHANED, "not a list");
        FrameStateSavedData withOdd = FrameStateSavedData.load(odd, FrameStateCodec::read);
        assertEquals(StringTag.valueOf("not a list"), withOdd.orphaned().get(0).get(NbtKeys.ENTRIES));
        assertEquals(withOdd.orphaned(), roundTrip(withOdd).orphaned());
    }

    @Test
    void takeStowedRemovesOnlyWhatTheReaderReads() {
        FrameStateSavedData data = empty();
        FrameRecord worn = data.getOrCreateWorn(GOOD, FrameStateSavedDataTest::state);
        CompoundTag head = stowedEntry("head", "minecraft:iron_helmet");
        CompoundTag unreadable = stowedEntry("legs", "removed_mod:legs");
        CompoundTag feet = stowedEntry("feet", "minecraft:leather_boots");
        assertTrue(data.addStowed(GOOD, List.of(head, unreadable, feet)));
        assertThrows(IllegalStateException.class, () -> data.addStowed(OTHER, List.of(head)));

        List<UUID> frames = new java.util.ArrayList<>();
        List<String> taken = data.takeStowedOfWorn(GOOD, (frameId, tag) -> {
            frames.add(frameId);
            String id = tag.getCompound(NbtKeys.ITEM).getString("id");
            return id.startsWith("minecraft:") ? Optional.of(id) : Optional.empty();
        });
        assertEquals(List.of("minecraft:iron_helmet", "minecraft:leather_boots"), taken);
        assertEquals(List.of(worn.frameId(), worn.frameId(), worn.frameId()), frames);
        assertEquals(List.of(unreadable), worn.stowed());
        assertEquals(List.of(), data.takeStowedOfWorn(OTHER, (frameId, tag) -> Optional.of(tag)));

        data.place(new FrameRecord(FRAME_A, state(), List.of(head, unreadable)), OVERWORLD_SPOT);
        assertEquals(List.of(head), data.takeStowedOfPlaced(FRAME_A,
                (frameId, tag) -> tag.equals(head) ? Optional.of(tag) : Optional.empty()));
        assertEquals(List.of(unreadable), data.placed(FRAME_A).stowed());
        assertEquals(List.of(), data.takeStowedOfPlaced(FRAME_B, (frameId, tag) -> Optional.of(tag)));
    }

    @Test
    void updatePlacedChangesOnlyAPlacedRecord() {
        FrameStateSavedData data = empty();
        data.place(new FrameRecord(FRAME_A, state()), OVERWORLD_SPOT);
        data.getOrCreateWorn(GOOD, FrameStateSavedDataTest::state);
        assertTrue(data.updatePlaced(FRAME_A, s -> s.setReinforced(true)));
        assertTrue(data.placed(FRAME_A).state().reinforced());
        assertTrue(data.isDirty());
        assertFalse(data.updatePlaced(data.worn(GOOD).frameId(), s -> s.setReinforced(true)));
        assertFalse(data.worn(GOOD).state().reinforced());
        assertFalse(data.updatePlaced(FRAME_B, s -> s.setReinforced(true)));
        assertThrows(NullPointerException.class, () -> data.updatePlaced(FRAME_B, null));
    }

    @Test
    void skippedEntriesAreWrittenBackVerbatim() {
        CompoundTag root = mixedRoot();
        CompoundTag original = root.copy();
        FrameStateSavedData data = loadThrowingOnMarked(root);
        assertEquals(Set.of(GOOD), data.frames().keySet());
        assertEquals(List.of(FRAME_B), data.placedIn("minecraft:overworld"));

        // le voci lette si riscrivono uguali (stesso codec), quelle saltate identiche
        assertEquals(original, data.write(new CompoundTag()));
    }

    @Test
    void placedEntryWithAnInvalidDimensionStaysUnread() {
        CompoundTag badDim = placedRecordTag(stateTag());
        badDim.putString(NbtKeys.DIM, "Not A Dimension!");
        CompoundTag placed = new CompoundTag();
        placed.put(FRAME_A.toString(), badDim);
        placed.put(FRAME_B.toString(), placedRecordTag(stateTag()));
        CompoundTag root = new CompoundTag();
        root.putInt(NbtKeys.SCHEMA, 2);
        root.put(NbtKeys.PLACED, placed);
        CompoundTag original = root.copy();

        FrameStateSavedData data = FrameStateSavedData.load(root, FrameStateCodec::read);
        assertNull(data.placed(FRAME_A));
        assertEquals(List.of(FRAME_B), data.placedIn("minecraft:overworld"));
        assertEquals(original.getCompound(NbtKeys.PLACED), data.write(new CompoundTag()).getCompound(NbtKeys.PLACED));
    }

    /**
     * Un registro scritto da una versione con una corporatura che questa non conosce (design exoframe pesante §2.7):
     * di due voci piazzate con lo stesso stato, quella con {@code build: "heavy"} si legge, con la corporatura del
     * pesante, e quella con {@code build: "giant"} resta grezza, con l'armatura stivata che ha dentro. Salvato di
     * nuovo, il file ha la voce sconosciuta identica, tag per tag, e il pesante con {@code build: "heavy"}; e cosi' al
     * salvataggio dopo.
     */
    @Test
    void unknownBuildIdKeepsTheEntryUnread() {
        CompoundTag heavyState = stateTag();
        heavyState.putString(NbtKeys.BUILD, "heavy");
        CompoundTag heavyRecord = placedRecordTag(heavyState);
        CompoundTag giantState = stateTag();
        giantState.putString(NbtKeys.BUILD, "giant");
        CompoundTag giantRecord = placedRecordTag(giantState);
        ListTag stowed = new ListTag();
        stowed.add(stowedEntry("head", "minecraft:iron_helmet"));
        giantRecord.put(NbtKeys.STOWED, stowed);
        CompoundTag placed = new CompoundTag();
        placed.put(FRAME_A.toString(), heavyRecord);
        placed.put(FRAME_B.toString(), giantRecord);
        CompoundTag root = new CompoundTag();
        root.putInt(NbtKeys.SCHEMA, 2);
        root.put(NbtKeys.PLACED, placed);
        CompoundTag heavyBefore = heavyRecord.copy();
        CompoundTag giantBefore = giantRecord.copy();

        FrameStateSavedData data = FrameStateSavedData.load(root, FrameStateCodec::read);
        assertEquals(FrameBuild.HEAVY, data.placed(FRAME_A).state().build());
        assertNull(data.placed(FRAME_B));
        assertEquals(List.of(FRAME_A), data.placedIn("minecraft:overworld"));

        CompoundTag written = data.write(new CompoundTag());
        CompoundTag writtenPlaced = written.getCompound(NbtKeys.PLACED);
        assertEquals(giantBefore, writtenPlaced.get(FRAME_B.toString()));
        assertEquals(StringTag.valueOf("heavy"),
                writtenPlaced.getCompound(FRAME_A.toString()).getCompound(NbtKeys.STATE).get(NbtKeys.BUILD));
        assertEquals(heavyBefore, writtenPlaced.get(FRAME_A.toString()));
        assertEquals(written, FrameStateSavedData.load(written.copy(), FrameStateCodec::read).write(new CompoundTag()));
    }

    @Test
    void unreadWornEntryIsNeverDropped() {
        CompoundTag root = mixedRoot();
        // la voce non letta del giocatore porta armatura stivata: non deve mai sparire
        CompoundTag corrupt = root.getCompound(NbtKeys.WORN).getCompound(BAD.toString());
        ListTag stowed = new ListTag();
        stowed.add(stowedEntry("head", "minecraft:iron_helmet"));
        corrupt.put(NbtKeys.STOWED, stowed);
        Tag raw = corrupt.copy();
        String moved = BAD + "~unread";

        // come update(): il record vivo prende la chiave, la voce grezza va accanto, una volta sola
        FrameStateSavedData data = loadThrowingOnMarked(root);
        data.getOrCreateWorn(BAD, FrameStateSavedDataTest::state);
        CompoundTag worn = data.write(new CompoundTag()).getCompound(NbtKeys.WORN);
        assertEquals(raw, worn.get(moved));
        assertEquals(1, countValue(worn, raw));
        assertTrue(worn.contains(GOOD.toString()) && worn.contains("not-a-uuid")
                && worn.contains("00000000-0000-0000-0000-000000000003"));

        // salvataggi e caricamenti ripetuti: sempre una sola copia, sotto lo stesso nome
        FrameStateSavedData reloaded = data;
        for (int i = 0; i < 3; i++) {
            reloaded = loadThrowingOnMarked(reloaded.write(new CompoundTag()));
            CompoundTag again = reloaded.write(new CompoundTag()).getCompound(NbtKeys.WORN);
            assertEquals(raw, again.get(moved));
            assertEquals(1, countValue(again, raw));
            assertFalse(again.contains(moved + "2"));
        }

        // come clear(): il record vivo sparisce, la voce grezza resta, identica, una volta sola
        assertTrue(reloaded.removeWorn(BAD));
        CompoundTag cleared = loadThrowingOnMarked(reloaded.write(new CompoundTag())).write(new CompoundTag())
                .getCompound(NbtKeys.WORN);
        assertFalse(cleared.contains(BAD.toString()));
        assertEquals(raw, cleared.get(moved));
        assertEquals(1, countValue(cleared, raw));

        // creato e tolto nella stessa sessione, senza ricaricare: la voce torna sotto la sua chiave
        FrameStateSavedData session = loadThrowingOnMarked(mixedRootWith(raw));
        session.getOrCreateWorn(BAD, FrameStateSavedDataTest::state);
        assertTrue(session.removeWorn(BAD));
        CompoundTag own = session.write(new CompoundTag()).getCompound(NbtKeys.WORN);
        assertEquals(raw, own.get(BAD.toString()));
        assertEquals(1, countValue(own, raw));
        CompoundTag ownReloaded = roundTripThrowing(session).write(new CompoundTag()).getCompound(NbtKeys.WORN);
        assertEquals(raw, ownReloaded.get(BAD.toString()));
        assertEquals(1, countValue(ownReloaded, raw));
    }

    @Test
    void enterKeepsTheUnreadWornRecordOfThePlayer() {
        CompoundTag root = mixedRoot();
        Tag corrupt = root.getCompound(NbtKeys.WORN).get(BAD.toString()).copy();
        FrameStateSavedData data = loadThrowingOnMarked(root);
        FrameRecord placed = new FrameRecord(UUID.randomUUID(), state());
        data.place(placed, OVERWORLD_SPOT);
        assertTrue(data.enter(BAD, placed.frameId()));
        assertSame(placed, data.worn(BAD));

        // il record vivo prende la chiave del giocatore, la voce grezza resta accanto, identica, anche dopo un giro
        CompoundTag worn = data.write(new CompoundTag()).getCompound(NbtKeys.WORN);
        assertEquals(placed.frameId(), worn.getCompound(BAD.toString()).getUUID(NbtKeys.ID));
        assertTrue(containsValue(worn, corrupt));
        FrameStateSavedData reloaded = loadThrowingOnMarked(data.write(new CompoundTag()));
        assertEquals(placed.frameId(), reloaded.worn(BAD).frameId());
        assertEquals(worn, reloaded.write(new CompoundTag()).getCompound(NbtKeys.WORN));
    }

    @Test
    void nullSpotsAndNullStowedEntriesAreRejectedAtTheDoor() {
        FrameStateSavedData data = empty();
        FrameRecord worn = data.getOrCreateWorn(GOOD, FrameStateSavedDataTest::state);
        assertThrows(NullPointerException.class, () -> data.place(new FrameRecord(FRAME_A, state()), null));
        assertNull(data.placed(FRAME_A));
        assertThrows(NullPointerException.class, () -> data.exit(GOOD, null));
        assertSame(worn, data.worn(GOOD));
        assertThrows(NullPointerException.class, () -> worn.stowed().add(null));
        worn.stowed().add(stowedEntry("head", "minecraft:iron_helmet"));
        assertThrows(NullPointerException.class, () -> worn.stowed().set(0, null));
        assertThrows(NullPointerException.class,
                () -> new FrameRecord(FRAME_B, state(), Arrays.asList(stowedEntry("feet", "x"), null)));
        assertEquals(1, roundTrip(data).worn(GOOD).stowed().size());
    }

    /** Quante voci della sezione sono uguali al valore. */
    private static int countValue(CompoundTag section, Tag value) {
        int count = 0;
        for (String key : section.getAllKeys()) {
            if (value.equals(section.get(key))) {
                count++;
            }
        }
        return count;
    }

    /** {@link #mixedRoot()} con la voce indossata di BAD sostituita da {@code bad}. */
    private static CompoundTag mixedRootWith(Tag bad) {
        CompoundTag root = mixedRoot();
        root.getCompound(NbtKeys.WORN).put(BAD.toString(), bad.copy());
        return root;
    }

    private static FrameStateSavedData roundTripThrowing(FrameStateSavedData data) {
        return loadThrowingOnMarked(data.write(new CompoundTag()));
    }

    /** Vero se la sezione ha, sotto qualunque chiave, un valore uguale a {@code value}. */
    private static boolean containsValue(CompoundTag section, Tag value) {
        for (String key : section.getAllKeys()) {
            if (value.equals(section.get(key))) {
                return true;
            }
        }
        return false;
    }

    /** Prova ogni punto di modifica del dato e controlla che il salvataggio riproduca l'ingresso. */
    private static void assertReadOnlyAndUnchanged(CompoundTag root) {
        CompoundTag original = root.copy();
        FrameStateSavedData data = FrameStateSavedData.load(root, FrameStateCodec::read);
        assertTrue(data.readOnly());
        assertTrue(data.frames().isEmpty());
        assertNull(data.worn(GOOD));
        assertNull(data.placed(FRAME_A));
        assertTrue(data.placedIn("minecraft:overworld").isEmpty());

        assertNull(data.getOrCreateWorn(GOOD, FrameStateSavedDataTest::state));
        assertNull(data.getOrCreateWorn(UUID.randomUUID(), FrameStateSavedDataTest::state));
        assertFalse(data.removeWorn(GOOD));
        assertNull(data.place(new FrameRecord(UUID.randomUUID(), state()), OVERWORLD_SPOT));
        assertFalse(data.removePlaced(FRAME_A));
        assertFalse(data.enter(OTHER, FRAME_A));
        assertEquals(Optional.empty(), data.exit(GOOD, OVERWORLD_SPOT));
        assertFalse(data.updatePlaced(FRAME_A, s -> s.setReinforced(true)));
        assertFalse(data.changeWorn(GOOD, s -> s.setReinforced(true)));
        assertFalse(data.addStowed(GOOD, List.of(stowedEntry("head", "minecraft:iron_helmet"))));
        assertFalse(data.addStowed(OTHER, List.of(stowedEntry("head", "minecraft:iron_helmet"))));
        assertEquals(List.of(), data.takeStowedOfWorn(GOOD, (frameId, tag) -> Optional.of(tag)));
        assertEquals(List.of(), data.takeStowedOfPlaced(FRAME_A, (frameId, tag) -> Optional.of(tag)));
        assertTrue(data.orphaned().isEmpty());
        data.setDirty();
        assertFalse(data.isDirty());
        assertTrue(data.frames().isEmpty());

        assertEquals(original, data.write(new CompoundTag()));
    }

    /**
     * Un file che si legge ma non ha {@code schema} ne' alcuna sezione non e' un registro: sola lettura come uno schema
     * piu' recente, nulla si cambia e la scrittura riproduce il tag. Cosi' anche il tag vuoto che il gioco passa per un
     * file senza {@code data}.
     */
    @Test
    void fileWithoutSectionsIsReadOnly() {
        CompoundTag root = new CompoundTag();
        root.putInt("foo", 1);
        assertReadOnlyAndUnchanged(root);
        assertTrue(FrameStateSavedData.load(new CompoundTag(), FrameStateCodec::read).readOnly());
    }

    /** Basta una sola sezione, anche vuota, o il solo marcatore di schema: il file e' un registro, scrivibile. */
    @Test
    void schemaOneFileIsStillARegistry() {
        CompoundTag frames = new CompoundTag();
        frames.put(FrameRegistryFormat.FRAMES, new CompoundTag());
        CompoundTag placed = new CompoundTag();
        placed.put(NbtKeys.PLACED, new CompoundTag());
        CompoundTag schema = new CompoundTag();
        schema.putInt(NbtKeys.SCHEMA, 2);
        for (CompoundTag root : List.of(frames, placed, schema)) {
            FrameStateSavedData data = FrameStateSavedData.load(root, FrameStateCodec::read);
            assertFalse(data.readOnly(), root.toString());
            assertNotNull(data.getOrCreateWorn(GOOD, FrameStateSavedDataTest::state), root.toString());
        }
    }

    /** Il registro vuoto dei test: scrivibile, non da salvare finche' non cambia, con lo schema corrente. */
    @Test
    void createEmptyIsWritable() {
        FrameStateSavedData data = FrameStateSavedData.createEmpty();
        assertFalse(data.readOnly());
        assertFalse(data.isDirty());
        assertNotNull(data.getOrCreateWorn(GOOD, FrameStateSavedDataTest::state));
        assertTrue(data.structuralUnsaved());
        assertEquals(FrameStateSavedData.CURRENT_SCHEMA, data.write(new CompoundTag()).getInt(NbtKeys.SCHEMA));
    }

    @Test
    void newerSchemaIsStillReadOnly() {
        CompoundTag root = mixedRoot();
        root.putInt(NbtKeys.SCHEMA, 3);
        root.getCompound(NbtKeys.PLACED).put(FRAME_A.toString(), placedRecordTag(stateTag()));
        root.putString("added_by_schema_3", "kept");
        assertReadOnlyAndUnchanged(root);
    }

    @Test
    void schema99IsReadOnlyForEveryRegistryWrite() {
        CompoundTag root = mixedRoot();
        root.putInt(NbtKeys.SCHEMA, 99);
        CompoundTag withStowed = placedRecordTag(stateTag());
        ListTag stowed = new ListTag();
        stowed.add(stowedEntry("head", "minecraft:iron_helmet"));
        withStowed.put(NbtKeys.STOWED, stowed);
        root.getCompound(NbtKeys.PLACED).put(FRAME_A.toString(), withStowed);
        CompoundTag group = new CompoundTag();
        group.put(NbtKeys.FRAME, NbtUtils.createUUID(FRAME_B));
        ListTag orphaned = new ListTag();
        orphaned.add(group);
        root.put(NbtKeys.ORPHANED, orphaned);
        assertReadOnlyAndUnchanged(root);
    }

    @Test
    void nonNumericSchemaIsReadOnly() {
        CompoundTag root = mixedRoot();
        root.putString(NbtKeys.SCHEMA, "2");
        assertReadOnlyAndUnchanged(root);
    }

    @Test
    void currentSchemaIsWritable() {
        CompoundTag root = new CompoundTag();
        root.put(NbtKeys.WORN, new CompoundTag());
        root.put(NbtKeys.PLACED, new CompoundTag());
        root.putInt(NbtKeys.SCHEMA, 2);
        FrameStateSavedData data = FrameStateSavedData.load(root, FrameStateCodec::read);
        assertFalse(data.readOnly());
        assertFalse(data.isDirty());
        FrameRecord created = data.getOrCreateWorn(GOOD, FrameStateSavedDataTest::state);
        assertSame(created, data.getOrCreateWorn(GOOD, FrameStateSavedDataTest::state));
        assertEquals(Set.of(GOOD), data.frames().keySet());
        data.setDirty();
        assertTrue(data.isDirty());
        assertTrue(data.removeWorn(GOOD));
        assertFalse(data.removeWorn(GOOD));
        assertTrue(data.frames().isEmpty());
    }

    /**
     * Ogni operazione del registro che cambia il dato lo segna come da salvare, e quelle strutturali anche come cambio
     * strutturale (l'uscita di un giocatore salva allora tutto insieme); {@code mutateWorn}, la scrittura ad alta
     * frequenza, solo come da salvare. Un'operazione rifiutata non segna nulla; {@code markSaved} toglie entrambi.
     */
    @Test
    void everyRegistryChangeMarksTheDataToBeSaved() {
        FrameStateSavedData data = empty();
        CompoundTag helmet = stowedEntry("head", "minecraft:iron_helmet");
        assertMarks(data, true, "create worn", () -> assertNotNull(data.getOrCreateWorn(GOOD,
                FrameStateSavedDataTest::state)));
        assertMarks(data, false, "existing worn", () -> data.getOrCreateWorn(GOOD, FrameStateSavedDataTest::state));
        assertMarks(data, true, "update worn", () -> assertTrue(data.updateWorn(GOOD, FrameStateSavedDataTest::state,
                s -> s.setReinforced(true))));
        assertDirtyNotStructural(data, () -> assertTrue(data.mutateWorn(GOOD, s -> s.setReinforced(false))));
        assertMarks(data, false, "mutate without a worn frame", () -> assertFalse(data.mutateWorn(OTHER,
                s -> s.setReinforced(true))));
        assertMarks(data, true, "stow", () -> assertTrue(data.addStowed(GOOD, List.of(helmet))));
        assertMarks(data, true, "take from worn", () -> data.takeStowedOfWorn(GOOD, (id, tag) -> Optional.of(tag)));
        UUID worn = data.worn(GOOD).frameId();
        assertMarks(data, true, "exit", () -> assertTrue(data.exit(GOOD, OVERWORLD_SPOT).isPresent()));
        assertMarks(data, true, "update placed", () -> assertTrue(data.updatePlaced(worn,
                s -> s.setUnlocked(false))));
        assertMarks(data, false, "update of a frame that is not placed", () -> assertFalse(data.updatePlaced(FRAME_B,
                s -> s.setUnlocked(true))));
        assertMarks(data, true, "take from placed", () -> data.takeStowedOfPlaced(worn,
                (id, tag) -> Optional.of(tag)));
        assertMarks(data, true, "enter", () -> assertTrue(data.enter(OTHER, worn)));
        assertMarks(data, false, "refused enter", () -> assertFalse(data.enter(OTHER, worn)));
        assertMarks(data, true, "remove worn", () -> assertTrue(data.removeWorn(OTHER)));
        assertMarks(data, true, "place", () -> assertEquals(FRAME_A, data.place(new FrameRecord(FRAME_A, state()),
                NETHER_SPOT)));
        assertMarks(data, false, "refused place", () -> assertNull(data.place(new FrameRecord(FRAME_A, state()),
                OVERWORLD_SPOT)));
        assertMarks(data, true, "remove placed", () -> assertTrue(data.removePlaced(FRAME_A)));
        assertMarks(data, false, "refused remove", () -> assertFalse(data.removePlaced(FRAME_A)));
    }

    /**
     * {@code changeWorn} cambia solo un record indossato che esiste, come cambio strutturale; senza record la modifica
     * non gira, nulla si crea e nulla si segna.
     */
    @Test
    void changeWornChangesOnlyAnExistingRecord() {
        FrameStateSavedData data = FrameStateSavedData.createEmpty();
        boolean[] ran = {false};
        assertFalse(data.changeWorn(GOOD, s -> ran[0] = true));
        assertFalse(ran[0]);
        assertNull(data.worn(GOOD));
        assertFalse(data.isDirty());
        assertFalse(data.structuralUnsaved());
        FrameRecord record = data.getOrCreateWorn(GOOD, FrameStateSavedDataTest::state);
        data.markSaved();
        assertTrue(data.changeWorn(GOOD, s -> s.setReinforced(true)));
        assertSame(record, data.worn(GOOD));
        assertTrue(record.state().reinforced());
        assertTrue(data.structuralUnsaved());
        assertTrue(data.isDirty());
    }

    /**
     * In sola lettura {@code changeWorn} da' falso senza far girare la modifica, senza segnare nulla e senza cambiare
     * cio' che si scrive: per un file senza sezioni e per uno schema piu' recente con un record indossato non letto.
     */
    @Test
    void changeWornRefusedWhenReadOnly() {
        CompoundTag withoutSections = new CompoundTag();
        withoutSections.putInt("foo", 1);
        CompoundTag newer = mixedRoot();
        newer.putInt(NbtKeys.SCHEMA, 3);
        for (CompoundTag root : List.of(withoutSections, newer)) {
            boolean[] ran = {false};
            CompoundTag original = root.copy();
            FrameStateSavedData data = FrameStateSavedData.load(root, FrameStateCodec::read);
            assertTrue(data.readOnly());
            assertFalse(data.changeWorn(GOOD, s -> ran[0] = true));
            assertFalse(ran[0]);
            assertFalse(data.isDirty());
            assertFalse(data.structuralUnsaved());
            assertEquals(original, data.write(new CompoundTag()));
        }
    }

    /** Una modifica che lancia lascia comunque il dato da salvare come cambio strutturale, e il record al suo posto. */
    @Test
    void changeWornMarksStructuralEvenWhenTheChangeThrows() {
        FrameStateSavedData data = FrameStateSavedData.createEmpty();
        data.getOrCreateWorn(GOOD, FrameStateSavedDataTest::state);
        data.markSaved();
        assertThrows(IllegalStateException.class, () -> data.changeWorn(GOOD, s -> {
            throw new IllegalStateException("boom");
        }));
        assertTrue(data.structuralUnsaved());
        assertTrue(data.isDirty());
        assertNotNull(data.worn(GOOD));
    }

    /** Dopo {@code markSaved}, l'operazione segna il dato come da salvare e strutturale se {@code marks}, o nulla. */
    private static void assertMarks(FrameStateSavedData data, boolean marks, String operation, Runnable change) {
        data.markSaved();
        assertFalse(data.isDirty() || data.structuralUnsaved(), "markSaved left a mark");
        change.run();
        assertEquals(marks, data.isDirty(), operation + ": dirty");
        assertEquals(marks, data.structuralUnsaved(), operation + ": structural");
    }

    private static void assertDirtyNotStructural(FrameStateSavedData data, Runnable change) {
        data.markSaved();
        change.run();
        assertTrue(data.isDirty(), "mutate: not dirty");
        assertFalse(data.structuralUnsaved(), "mutate: marked as structural");
    }
}
