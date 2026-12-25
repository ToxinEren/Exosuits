package com.toxineren.exoframes.compat.impl;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.toxineren.exoframes.compat.NbtKeys;
import com.toxineren.exoframes.compat.impl.PresetSavedData.Start;
import com.toxineren.exoframes.compat.impl.RegistryFile.Kind;
import com.toxineren.exoframes.compat.impl.RegistryFile.Recovery;
import com.toxineren.exoframes.core.armor.Appearance;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.station.ColorPreset;
import com.toxineren.exoframes.core.station.Colors;
import com.toxineren.exoframes.core.station.DyePalette;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;
import net.minecraft.SharedConstants;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * I preset di colori dei giocatori come stanno nel loro file (design M4 §21.5): il tag che si legge e si riscrive, la
 * sola lettura, e che cosa si usa quando il gioco non ha letto il file, su cartelle temporanee. Solo classi NBT e
 * la versione del gioco, nessun bootstrap. Un preset perso qui e' perso per il giocatore: i casi del punto 7 sono
 * provati uno per uno.
 */
class PresetSavedDataTest {
    private static final int LIME = DyePalette.rgb(5);
    private static final int BLUE = DyePalette.rgb(11);
    /** Un colore che nessuna tinta fa: nel file ci sta come gli altri. */
    private static final int STEEL = 0x3A6EA5;
    private static final int UNPAINTED = Appearance.UNPAINTED;
    private static final UUID PLAYER = UUID.fromString("00000000-0000-0000-0000-00000000000a");
    private static final UUID OTHER = UUID.fromString("00000000-0000-0000-0000-00000000000b");
    /** I tre preset di chi non ne ha salvato nessuno. */
    private static final List<ColorPreset> NONE = List.of(ColorPreset.EMPTY, ColorPreset.EMPTY, ColorPreset.EMPTY);
    /** Tre preset diversi: la tuta intera, uno slot con il secondario del livello, uno slot riportato al livello. */
    private static final List<ColorPreset> SAVED = List.of(suit(LIME, BLUE),
            new ColorPreset(Map.of(PieceSlot.TORSO, new Colors(STEEL, UNPAINTED))),
            new ColorPreset(Map.of(PieceSlot.LEFT_LEG, new Colors(UNPAINTED, UNPAINTED))));
    private static final int DATA_VERSION = 3955;

    @TempDir
    Path folder;

    private Path file() {
        return folder.resolve("redstone_exoframes_presets.dat");
    }

    /** Un file con un nome di 240 caratteri, che con il suffisso di chi lo mette da parte non ci sta piu'. */
    private Path unmovable() {
        return folder.resolve("p".repeat(236) + ".dat");
    }

    /** La tuta intera in quei due colori. */
    private static ColorPreset suit(int primary, int secondary) {
        Map<PieceSlot, Colors> slots = new EnumMap<>(PieceSlot.class);
        for (PieceSlot slot : PieceSlot.values()) {
            slots.put(slot, new Colors(primary, secondary));
        }
        return new ColorPreset(slots);
    }

    /** Un compound con quelle chiavi e quei valori, a coppie: un numero vale un int, un testo una stringa. */
    private static CompoundTag tag(Object... entries) {
        CompoundTag tag = new CompoundTag();
        for (int i = 0; i < entries.length; i += 2) {
            Object value = entries[i + 1];
            tag.put((String) entries[i], value instanceof Integer number ? IntTag.valueOf(number)
                    : value instanceof String text ? StringTag.valueOf(text) : (Tag) value);
        }
        return tag;
    }

    /** Il tag sotto {@code data} di un file con quella sola voce in {@code players}. */
    private static CompoundTag data(UUID player, CompoundTag entry) {
        return tag(NbtKeys.SCHEMA, 1, NbtKeys.PLAYERS, tag(player.toString(), entry));
    }

    private static CompoundTag contents(PresetSavedData data) {
        return data.write(new CompoundTag());
    }

    /** La voce di quel giocatore come la scrive il dato, o null se non la scrive. */
    private static Tag entry(PresetSavedData data, UUID player) {
        return contents(data).getCompound(NbtKeys.PLAYERS).get(player.toString());
    }

    private static void save(PresetSavedData data, UUID player, List<ColorPreset> presets) {
        for (int preset = 0; preset < presets.size(); preset++) {
            assertTrue(data.savePreset(player, preset, presets.get(preset)), "preset not saved: " + preset);
        }
    }

    /** Il dato con i tre preset {@link #SAVED} di {@link #PLAYER}. */
    private static PresetSavedData saved() {
        PresetSavedData data = new PresetSavedData();
        save(data, PLAYER, SAVED);
        return data;
    }

    /** Il salvataggio del gioco, con {@link #DATA_VERSION} al posto della versione vera dei dati. */
    private static boolean saveTo(Path file, PresetSavedData data) {
        return data.saveTo(file, data.fileRoot(DATA_VERSION), NbtIo::writeCompressed);
    }

    /** Il file con quel tag sotto {@code data}, scritto senza passare dalla mod. */
    private static byte[] writeData(Path file, CompoundTag data) throws IOException {
        try (var out = Files.newOutputStream(file)) {
            NbtIo.writeCompressed(tag("data", data, "DataVersion", DATA_VERSION), out);
        }
        return Files.readAllBytes(file);
    }

    /** Il dato come lo legge il gioco da un file sano. */
    private static PresetSavedData open(Path file) throws IOException {
        return PresetSavedData.load(RegistryFile.read(file).getCompound("data"));
    }

    /** Rovina il file come un arresto durante la scrittura: ne resta la prima meta'. Da' cio' che resta. */
    private static byte[] damage(Path file) throws IOException {
        byte[] whole = Files.readAllBytes(file);
        byte[] half = Arrays.copyOf(whole, whole.length / 2);
        Files.write(file, half);
        // IOException, o una RuntimeException se il file finisce dentro un tag (1.21.1)
        assertThrows(Exception.class, () -> RegistryFile.read(file), "the damaged file can still be read");
        return half;
    }

    private List<String> files() throws IOException {
        try (Stream<Path> files = Files.list(folder)) {
            return files.map(path -> path.getFileName().toString()).sorted().toList();
        }
    }

    /** L'unico file messo da parte accanto a quello. */
    private Path keptAside(Path file) throws IOException {
        List<String> kept = files().stream().filter(name -> name.startsWith(file.getFileName() + ".unreadable-"))
                .toList();
        assertEquals(1, kept.size(), "unreadable files kept aside: " + kept);
        return folder.resolve(kept.get(0));
    }

    @Test
    void roundTripKeepsEveryPreset() throws IOException {
        List<ColorPreset> others = List.of(ColorPreset.EMPTY, suit(STEEL, LIME), SAVED.get(1));
        PresetSavedData data = saved();
        save(data, OTHER, others);
        assertTrue(saveTo(file(), data));

        PresetSavedData read = open(file());
        assertFalse(read.readOnly());
        assertFalse(read.isDirty(), "presets just read are to be saved");
        assertEquals(SAVED, read.presets(PLAYER));
        assertEquals(others, read.presets(OTHER));
        assertEquals(NONE, read.presets(new UUID(0, 1)), "a player who never saved a preset");
        assertEquals(contents(data), contents(read));
    }

    /**
     * Il file con ogni chiave scritta per esteso, come lo trova chi aggiorna la mod: una costante di {@link NbtKeys} o
     * un id di slot che cambia toglierebbe i preset a tutti con ogni altro test verde.
     */
    @Test
    void literalTagIsReadAndWrittenBackTheSame() {
        CompoundTag literal = tag("schema", 1, "players", tag("00000000-0000-0000-0000-00000000000a", tag(
                "p1", tag(
                        "helmet", tag("color_primary", 0x10, "color_secondary", 0x20),
                        "torso", tag("color_primary", 0x11, "color_secondary", 0x21),
                        "left_arm", tag("color_primary", 0x12, "color_secondary", 0x22),
                        "right_arm", tag("color_primary", 0x13, "color_secondary", 0x23),
                        "left_leg", tag("color_primary", 0x14, "color_secondary", 0x24),
                        "right_leg", tag("color_primary", 0x15, "color_secondary", 0x25)),
                "p2", tag("torso", tag("color_primary", 0xFFFFFF)),
                "p3", tag("right_leg", tag("color_secondary", 0)))));

        PresetSavedData read = PresetSavedData.load(literal.copy());
        assertFalse(read.readOnly());
        assertEquals(List.of(
                new ColorPreset(Map.of(
                        PieceSlot.HELMET, new Colors(0x10, 0x20), PieceSlot.TORSO, new Colors(0x11, 0x21),
                        PieceSlot.LEFT_ARM, new Colors(0x12, 0x22), PieceSlot.RIGHT_ARM, new Colors(0x13, 0x23),
                        PieceSlot.LEFT_LEG, new Colors(0x14, 0x24), PieceSlot.RIGHT_LEG, new Colors(0x15, 0x25))),
                new ColorPreset(Map.of(PieceSlot.TORSO, new Colors(0xFFFFFF, UNPAINTED))),
                new ColorPreset(Map.of(PieceSlot.RIGHT_LEG, new Colors(UNPAINTED, 0)))), read.presets(PLAYER));
        assertEquals(literal, contents(read));
        assertEquals(tag("data", literal, "DataVersion", DATA_VERSION), read.fileRoot(DATA_VERSION));
        assertEquals("redstone_exoframes_presets", PresetSavedData.NAME);
    }

    /**
     * Uno slot presente ma vuoto riporta il pezzo al colore del livello, uno assente non lo tocca. Cio' che in un
     * preset non si capisce vale come assente, mai come vuoto, e non si riscrive (design M4 §21.5, punti 5 e 10).
     */
    @Test
    void emptySlotIsNotAnAbsentSlot() {
        CompoundTag entry = tag(
                NbtKeys.PRESET_1, tag("helmet", tag()),
                NbtKeys.PRESET_2, tag("torso", tag(NbtKeys.COLOR_PRIMARY, LIME)));
        PresetSavedData read = PresetSavedData.load(data(PLAYER, entry));

        assertEquals(Map.of(PieceSlot.HELMET, new Colors(UNPAINTED, UNPAINTED)), read.presets(PLAYER).get(0).slots(),
                "an empty slot");
        assertEquals(Map.of(PieceSlot.TORSO, new Colors(LIME, UNPAINTED)), read.presets(PLAYER).get(1).slots(),
                "an absent slot");
        assertEquals(ColorPreset.EMPTY, read.presets(PLAYER).get(2), "an absent preset");
        assertEquals(entry, entry(read, PLAYER), "the three absences are not written back as they were");

        PresetSavedData written = new PresetSavedData();
        save(written, PLAYER, List.of(read.presets(PLAYER).get(0), ColorPreset.EMPTY));
        assertEquals(tag("p1", tag("helmet", tag())), entry(written, PLAYER), "a pair of tier colours is not written");
        assertTrue(written.savePreset(PLAYER, 0, ColorPreset.EMPTY));
        assertEquals(tag(), contents(written).get(NbtKeys.PLAYERS), "a player without presets has an entry");

        CompoundTag lime = tag("color_primary", LIME);
        PresetSavedData odd = PresetSavedData.load(data(PLAYER, tag(
                "p1", tag("helmet", "not a compound", "torso", lime, "cape", lime, "HELMET", lime),
                "p2", "not a compound",
                "p3", new ListTag(),
                "p4", tag("helmet", lime))));
        assertEquals(List.of(new ColorPreset(Map.of(PieceSlot.TORSO, new Colors(LIME, UNPAINTED))),
                ColorPreset.EMPTY, ColorPreset.EMPTY), odd.presets(PLAYER));
        assertEquals(tag("p1", tag("torso", lime)), entry(odd, PLAYER));
    }

    /**
     * In {@code players}, cio' che non e' la voce di un giocatore si salta e si riscrive identico (design M4 §21.5,
     * punto 10): una chiave che non e' un UUID come lo scrive la mod, o un valore che non e' un compound. Solo il
     * preset che quel giocatore salva prende il posto del suo.
     */
    @Test
    void entryWithoutAnUuidIsWrittenBackVerbatim() {
        CompoundTag strange = tag("p1", tag("helmet", tag("color_primary", 0x1FFFFFF)), "note", "kept");
        List<String> notPlayers = List.of("not-a-uuid", "1-1-1-1-1", OTHER.toString().toUpperCase(Locale.ROOT), "");
        CompoundTag players = tag(PLAYER.toString(), tag("p1", tag("helmet", tag("color_primary", LIME))),
                OTHER.toString(), "not a compound");
        notPlayers.forEach(key -> players.put(key, strange.copy()));

        PresetSavedData read = PresetSavedData.load(tag(NbtKeys.SCHEMA, 1, NbtKeys.PLAYERS, players.copy()));
        assertFalse(read.readOnly());
        assertEquals(Map.of(PieceSlot.HELMET, new Colors(LIME, UNPAINTED)), read.presets(PLAYER).get(0).slots());
        assertEquals(NONE, read.presets(OTHER), "presets read from a value that is not a compound");
        assertEquals(NONE, read.presets(UUID.fromString("1-1-1-1-1")), "presets read under a key the mod never writes");
        assertEquals(players, contents(read).get(NbtKeys.PLAYERS));

        save(read, PLAYER, SAVED);
        assertTrue(read.savePreset(OTHER, 1, ColorPreset.EMPTY), "an empty preset over an empty one");
        for (String key : notPlayers) {
            assertEquals(strange, contents(read).getCompound(NbtKeys.PLAYERS).get(key), "entry changed: " + key);
        }
        assertEquals(StringTag.valueOf("not a compound"), entry(read, OTHER), "entry lost without a preset of theirs");

        assertTrue(read.savePreset(OTHER, 2, SAVED.get(1)));
        assertEquals(tag("p3", tag("torso", tag("color_primary", STEEL))), entry(read, OTHER));
        assertTrue(read.savePreset(OTHER, 2, ColorPreset.EMPTY));
        assertEquals(1 + notPlayers.size(), contents(read).getCompound(NbtKeys.PLAYERS).size(),
                "the replaced entry came back");
    }

    /**
     * Un file che questa versione non deve leggere ne' riscrivere: nessun preset, mai da salvare, il tag identico;
     * accanto al file, che resta identico, non compare nulla.
     */
    private void assertReadOnlyAndNeverWritten(CompoundTag newer) throws IOException {
        byte[] before = writeData(file(), newer);
        PresetSavedData read = open(file());
        assertTrue(read.readOnly(), () -> "not read-only: " + newer);
        assertEquals(NONE, read.presets(PLAYER), () -> "presets read from " + newer);
        assertSame(read, read.orRecovered(folder), "a file of a newer version is not a damaged one");
        read.setDirty();
        assertFalse(read.isDirty(), "read-only presets are to be saved");
        read.saveFile(file());
        assertArrayEquals(before, Files.readAllBytes(file()), "the file of a newer version was written");
        assertEquals(List.of(file().getFileName().toString()), files());
        assertEquals(newer, contents(read));
    }

    @Test
    void newerSchemaIsReadOnly() throws IOException {
        CompoundTag players = tag(PLAYER.toString(), tag("p1", tag("helmet", tag("color_primary", LIME)),
                "p4", tag("cape", tag("color_tertiary", BLUE))));
        assertReadOnlyAndNeverWritten(tag(NbtKeys.SCHEMA, 2, NbtKeys.PLAYERS, players, "added_later", tag("x", 1)));
        assertReadOnlyAndNeverWritten(tag(NbtKeys.SCHEMA, 2, NbtKeys.PLAYERS, "a format of tomorrow"));
        assertReadOnlyAndNeverWritten(tag(NbtKeys.SCHEMA, 2));

        // il file rovinato con la copia di una versione piu' recente: vale la copia, che neanche cosi' si riscrive
        CompoundTag newer = tag(NbtKeys.SCHEMA, 2, NbtKeys.PLAYERS, players);
        byte[] previous = writeData(RegistryFile.oldCopy(file()), newer);
        damage(file());
        PresetSavedData used = PresetSavedData.afterUnreadFile(file());
        assertTrue(used.readOnly(), "the previous copy of a newer version is writable");
        assertEquals(newer, contents(used));
        used.saveFile(file());
        assertFalse(Files.exists(file()), "a file was written from the copy of a newer version");
        assertArrayEquals(previous, Files.readAllBytes(RegistryFile.oldCopy(file())));
    }

    @Test
    void nonNumericSchemaIsReadOnly() throws IOException {
        CompoundTag players = tag(PLAYER.toString(), tag("p1", tag("helmet", tag("color_primary", LIME))));
        assertReadOnlyAndNeverWritten(tag(NbtKeys.SCHEMA, "1", NbtKeys.PLAYERS, players));
        assertReadOnlyAndNeverWritten(tag(NbtKeys.SCHEMA, tag("major", 1), NbtKeys.PLAYERS, players));
        assertReadOnlyAndNeverWritten(tag(NbtKeys.SCHEMA, "one"));
    }

    /**
     * In sola lettura, per uno schema piu' recente o per un file che non si puo' riscrivere, salvare da' falso. Cosi'
     * anche finche' un test in mondo tiene aperto un rifiuto ({@code GameTests.refusePresets}), ma li' non c'e' un tag
     * da tenere: il dato scriverebbe i preset che ha, che tornano appena il rifiuto si chiude.
     */
    @Test
    void readOnlyRefusesToSave() throws IOException {
        Files.write(unmovable(), new byte[] {31, -117, 8, 0});
        for (PresetSavedData data : List.of(
                PresetSavedData.load(tag(NbtKeys.SCHEMA, 2, NbtKeys.PLAYERS, tag())),
                PresetSavedData.afterUnreadFile(unmovable()))) {
            assertTrue(data.readOnly());
            CompoundTag before = contents(data);
            for (int preset = 0; preset < 3; preset++) {
                assertFalse(data.savePreset(PLAYER, preset, SAVED.get(preset)), "preset saved in read-only: " + preset);
                assertFalse(data.savePreset(PLAYER, preset, ColorPreset.EMPTY), "even an empty one: " + preset);
            }
            assertEquals(NONE, data.presets(PLAYER));
            assertFalse(data.isDirty(), "a refused preset is to be saved");
            assertEquals(before, contents(data));
            // chi rilegge cio' che il dato scriverebbe lo trova ancora in sola lettura, mai un file senza preset
            assertTrue(PresetSavedData.load(before).readOnly(), () -> "read back as writable: " + before);
        }

        PresetSavedData refused = saved();
        CompoundTag before = contents(refused);
        refused.refusals++;
        assertTrue(refused.readOnly());
        assertEquals(NONE, refused.presets(PLAYER), "presets shown while a test refuses them");
        assertFalse(refused.savePreset(PLAYER, 0, SAVED.get(1)), "preset saved while a test refuses it");
        assertFalse(refused.isDirty(), "to be saved while a test refuses it");
        assertEquals(before, contents(refused), "a refusal has no tag to keep: the presets are still to be written");
        refused.refusals--;
        assertFalse(refused.readOnly());
        assertEquals(SAVED, refused.presets(PLAYER), "the presets of before did not come back");
        assertTrue(refused.isDirty(), "the presets of before would never reach the disk");
    }

    @Test
    void everySaveMarksTheDataToBeSaved() throws IOException {
        PresetSavedData data = new PresetSavedData();
        assertFalse(data.isDirty(), "new data is to be saved");
        List<ColorPreset> before = data.presets(PLAYER);

        assertTrue(data.savePreset(PLAYER, 1, SAVED.get(1)));
        assertTrue(data.isDirty(), "a saved preset would never reach the disk");
        assertEquals(List.of(ColorPreset.EMPTY, SAVED.get(1), ColorPreset.EMPTY), data.presets(PLAYER));
        assertEquals(NONE, before, "a list already given away has changed");
        assertThrows(UnsupportedOperationException.class, () -> data.presets(PLAYER).set(0, ColorPreset.EMPTY));
        assertEquals(NONE, data.presets(OTHER), "saved for another player");

        assertTrue(saveTo(file(), data));
        assertFalse(data.isDirty(), "still to be saved after a write");
        assertTrue(data.savePreset(PLAYER, 1, new ColorPreset(SAVED.get(1).slots())), "the same colours again");
        assertFalse(data.isDirty(), "nothing changed, and the data is to be saved");

        assertTrue(data.savePreset(PLAYER, 1, SAVED.get(0)), "in the place of another preset");
        assertTrue(data.isDirty());
        assertEquals(SAVED.get(0), data.presets(PLAYER).get(1));
        assertTrue(saveTo(file(), data));
        assertTrue(data.savePreset(PLAYER, 1, ColorPreset.EMPTY), "an empty one in the place of a preset");
        assertTrue(data.isDirty());

        assertThrows(IndexOutOfBoundsException.class, () -> data.savePreset(PLAYER, 3, SAVED.get(0)));
        assertThrows(IndexOutOfBoundsException.class, () -> data.savePreset(PLAYER, -1, SAVED.get(0)));
        assertThrows(NullPointerException.class, () -> data.savePreset(PLAYER, 0, null));
    }

    /**
     * Un mondo senza file ha preset vuoti e scrivibili, e finche' nessuno salva nessun file. Cosi' anche un file con
     * il solo {@code schema}. Un dato senza {@code schema} ne' {@code players}, o con un {@code players} che non e' un
     * compound, invece non e' un file di preset, anche se il gioco l'ha letto: vale come rovinato (design M4 §21.5,
     * punto 8), e con la copia buona accanto si usa quella.
     */
    @Test
    void emptyWorldIsWritable() throws IOException {
        PresetSavedData fresh = PresetSavedData.afterUnreadFile(file());
        assertFalse(fresh.readOnly());
        assertFalse(fresh.isDirty(), "a new world has presets to save");
        assertEquals(NONE, fresh.presets(PLAYER));
        fresh.saveFile(file());
        assertEquals(List.of(), files(), "a file was written for a world without presets");
        save(fresh, PLAYER, SAVED);
        assertTrue(saveTo(file(), fresh));
        assertEquals(SAVED, open(file()).presets(PLAYER));

        PresetSavedData withoutPlayers = PresetSavedData.load(tag(NbtKeys.SCHEMA, 1));
        assertSame(withoutPlayers, withoutPlayers.orRecovered(folder), "schema without players is a damaged file");
        assertFalse(withoutPlayers.readOnly() || withoutPlayers.isDirty());
        assertEquals(NONE, withoutPlayers.presets(PLAYER));
        CompoundTag withoutSchema = contents(saved());
        withoutSchema.remove(NbtKeys.SCHEMA);
        assertEquals(SAVED, PresetSavedData.load(withoutSchema).presets(PLAYER), "players without schema");

        for (CompoundTag notPresets : List.of(tag(), tag("foo", 1), tag(NbtKeys.PLAYERS, "not a compound"),
                tag(NbtKeys.SCHEMA, 1, NbtKeys.PLAYERS, new ListTag()))) {
            writeData(RegistryFile.oldCopy(file()), contents(saved()));
            byte[] bytes = writeData(file(), notPresets);
            PresetSavedData used = open(file()).orRecovered(folder);
            assertEquals(SAVED, used.presets(PLAYER), () -> "the good previous copy was not used: " + notPresets);
            assertTrue(used.isDirty(), "the presets from the previous copy are not to be saved");
            Path kept = keptAside(file());
            assertArrayEquals(bytes, Files.readAllBytes(kept));
            Files.delete(kept);
        }
    }

    /** I colori si leggono come quelli dei pezzi: 24 bit, e cio' che non e' un numero vale il colore del livello. */
    @Test
    void coloursAreMaskedTo24Bits() {
        CompoundTag entry = tag("p1", tag(
                "helmet", tag(NbtKeys.COLOR_PRIMARY, 0xFF000000 | LIME, NbtKeys.COLOR_SECONDARY, -1),
                "torso", tag(NbtKeys.COLOR_PRIMARY, "red", NbtKeys.COLOR_SECONDARY, tag("rgb", BLUE)),
                "left_arm", tag(NbtKeys.COLOR_PRIMARY, DoubleTag.valueOf(BLUE + 0.5),
                        NbtKeys.COLOR_SECONDARY, LongTag.valueOf(0x1_0000_0000L + STEEL))));
        PresetSavedData read = PresetSavedData.load(data(PLAYER, entry));

        assertEquals(Map.of(
                PieceSlot.HELMET, new Colors(LIME, 0xFFFFFF),
                PieceSlot.TORSO, new Colors(UNPAINTED, UNPAINTED),
                PieceSlot.LEFT_ARM, new Colors(BLUE, STEEL)), read.presets(PLAYER).get(0).slots());
        assertEquals(tag("p1", tag(
                "helmet", tag(NbtKeys.COLOR_PRIMARY, LIME, NbtKeys.COLOR_SECONDARY, 0xFFFFFF),
                "torso", tag(),
                "left_arm", tag(NbtKeys.COLOR_PRIMARY, BLUE, NbtKeys.COLOR_SECONDARY, STEEL))), entry(read, PLAYER));
    }

    /**
     * Un file che il gioco dice di non aver letto ma che si legge si usa com'e'. Rovinato, o mancante, con la copia
     * precedente buona: valgono i preset della copia, da salvare, il file rovinato e' messo da parte intero, e il primo
     * salvataggio rimette il file senza toccare la copia.
     */
    @Test
    void damagedFileFallsBackToThePreviousCopy() throws IOException {
        PresetSavedData data = new PresetSavedData();
        save(data, PLAYER, SAVED.subList(0, 2));
        assertTrue(saveTo(file(), data));
        save(data, PLAYER, SAVED);
        assertTrue(saveTo(file(), data));
        List<ColorPreset> before = List.of(SAVED.get(0), SAVED.get(1), ColorPreset.EMPTY);
        byte[] previous = Files.readAllBytes(RegistryFile.oldCopy(file()));

        PresetSavedData healthy = PresetSavedData.afterUnreadFile(file());
        assertEquals(SAVED, healthy.presets(PLAYER), "a file that can be read was not used");
        assertFalse(healthy.readOnly() || healthy.isDirty());
        assertEquals(2, files().size(), () -> "a file that can be read was moved: " + folder);

        byte[] half = damage(file());
        PresetSavedData fromCopy = PresetSavedData.afterUnreadFile(file());
        assertEquals(before, fromCopy.presets(PLAYER));
        assertFalse(fromCopy.readOnly());
        assertTrue(fromCopy.isDirty(), "the presets from the previous copy are not to be saved");
        assertFalse(Files.exists(file()), "the damaged file is still in place");
        assertArrayEquals(half, Files.readAllBytes(keptAside(file())));
        assertTrue(saveTo(file(), fromCopy));
        assertArrayEquals(previous, Files.readAllBytes(RegistryFile.oldCopy(file())), "the good copy was written over");
        assertEquals(before, open(file()).presets(PLAYER));

        Files.delete(file());
        PresetSavedData missing = PresetSavedData.afterUnreadFile(file());
        assertEquals(before, missing.presets(PLAYER), "the file is missing and its copy is good");
        assertTrue(missing.isDirty() && !missing.readOnly());
        assertTrue(saveTo(file(), missing));
        assertArrayEquals(previous, Files.readAllBytes(RegistryFile.oldCopy(file())));
        assertArrayEquals(half, Files.readAllBytes(keptAside(file())), "a file kept aside was changed");
    }

    /**
     * I cinque casi di design M4 §21.5, punto 7, dall'esito che ne da' {@link RegistryFile#recover}, poi quelli veri:
     * si riparte da vuoto solo quando non c'e' una copia buona da perdere e il file rovinato e' al sicuro.
     */
    @Test
    void bothDamagedFollowsTheDecision() throws IOException {
        CompoundTag good = saved().fileRoot(DATA_VERSION);
        Path kept = folder.resolve("kept");
        assertEquals(Start.COPY, PresetSavedData.start(new Recovery(Kind.PREVIOUS, good, kept, false, true)),
                "damaged and moved aside, good copy");
        assertEquals(Start.COPY, PresetSavedData.start(new Recovery(Kind.PREVIOUS, good, null, true, true)),
                "missing, good copy");
        assertEquals(Start.READ_ONLY, PresetSavedData.start(new Recovery(Kind.UNREADABLE, null, kept, false, true)),
                "damaged and only copied aside, good copy: a write would destroy it");
        assertEquals(Start.READ_ONLY, PresetSavedData.start(new Recovery(Kind.UNREADABLE, null, null, false, true)),
                "damaged and not even copied aside, good copy");
        assertEquals(Start.EMPTY, PresetSavedData.start(new Recovery(Kind.UNREADABLE, null, kept, false, false)),
                "damaged and kept aside, no good copy");
        assertEquals(Start.EMPTY, PresetSavedData.start(new Recovery(Kind.UNREADABLE, null, null, true, false)),
                "missing, damaged copy");
        assertEquals(Start.READ_ONLY, PresetSavedData.start(new Recovery(Kind.UNREADABLE, null, null, false, false)),
                "damaged and not kept aside, no good copy");
        // una copia che si legge ma non e' un file di preset (svuotata, scritta da altro) e' rovinata anche lei
        for (CompoundTag other : List.of(tag(), tag("data", tag()), tag("data", tag(NbtKeys.PLAYERS, 1)))) {
            assertEquals(Start.EMPTY, PresetSavedData.start(new Recovery(Kind.PREVIOUS, other, kept, false, true)));
            assertEquals(Start.EMPTY, PresetSavedData.start(new Recovery(Kind.PREVIOUS, other, null, true, true)));
        }

        // rovinati tutti e due: vuoto, scrivibile, da salvare, e il file rovinato al sicuro
        writeData(file(), contents(saved()));
        writeData(RegistryFile.oldCopy(file()), contents(saved()));
        byte[] half = damage(file());
        damage(RegistryFile.oldCopy(file()));
        PresetSavedData empty = PresetSavedData.afterUnreadFile(file());
        assertEquals(NONE, empty.presets(PLAYER));
        assertFalse(empty.readOnly());
        assertTrue(empty.isDirty(), "presets that start empty are not to be saved");
        assertArrayEquals(half, Files.readAllBytes(keptAside(file())));
        save(empty, PLAYER, SAVED);
        assertTrue(saveTo(file(), empty));
        assertEquals(SAVED, open(file()).presets(PLAYER));
        assertArrayEquals(half, Files.readAllBytes(keptAside(file())));

        // il file manca e la copia e' rovinata
        Files.delete(file());
        PresetSavedData missing = PresetSavedData.afterUnreadFile(file());
        assertEquals(NONE, missing.presets(PLAYER));
        assertTrue(missing.isDirty() && !missing.readOnly());

        // un file che non si riesce a mettere da parte: sola lettura e nulla scritto, con la copia rovinata ...
        Path stuck = unmovable();
        Path stuckCopy = RegistryFile.oldCopy(stuck);
        byte[] whole = writeData(stuck, contents(saved()));
        byte[] stuckHalf = damage(stuck);
        Files.write(stuckCopy, Arrays.copyOf(whole, whole.length / 3));
        assertEquals(new Recovery(Kind.UNREADABLE, null, null, false, false), RegistryFile.recover(stuck));
        assertNothingWritten(stuck, stuckHalf, Arrays.copyOf(whole, whole.length / 3));
        // ... e con la copia buona, che un salvataggio coprirebbe con il file rovinato
        Files.write(stuckCopy, whole);
        assertEquals(new Recovery(Kind.UNREADABLE, null, null, false, true), RegistryFile.recover(stuck));
        assertNothingWritten(stuck, stuckHalf, whole);
        assertEquals(SAVED, open(stuckCopy).presets(PLAYER), "the only good copy was lost");
    }

    /**
     * I due file che non si possono riscrivere danno preset vuoti in sola lettura, e restano come sono. Il nome di
     * {@code file} non lascia posto nemmeno al file temporaneo di una scrittura, che non riuscirebbe comunque: per
     * vedere che il dato non scrive, lo si salva anche in un file dal nome corto, che c'e' gia' con la sua copia.
     */
    private void assertNothingWritten(Path file, byte[] bytes, byte[] copy) throws IOException {
        byte[] shortBytes = writeData(file(), contents(saved()));
        byte[] shortCopy = writeData(RegistryFile.oldCopy(file()), tag(NbtKeys.SCHEMA, 1));
        List<String> before = files();
        PresetSavedData data = PresetSavedData.afterUnreadFile(file);
        assertTrue(data.readOnly(), "writable next to a file that could not be kept aside");
        assertEquals(NONE, data.presets(PLAYER));
        assertFalse(data.savePreset(PLAYER, 0, SAVED.get(0)));
        data.setDirty();
        SharedConstants.tryDetectVersion(); // senza, un salvataggio lancerebbe prima di scrivere
        data.saveFile(file);
        data.saveFile(file());
        assertArrayEquals(bytes, Files.readAllBytes(file), "the damaged file was written over");
        assertArrayEquals(copy, Files.readAllBytes(RegistryFile.oldCopy(file)), "the previous copy was written over");
        assertArrayEquals(shortBytes, Files.readAllBytes(file()), "read-only presets were written over a file");
        assertArrayEquals(shortCopy, Files.readAllBytes(RegistryFile.oldCopy(file())),
                "read-only presets moved a file over its previous copy");
        assertEquals(before, files());
        assertFalse(data.isDirty(), "read-only presets are to be saved");
    }

    /**
     * Una scrittura che si interrompe a meta' (un disco pieno) lascia il file, la copia precedente e i preset come
     * erano, e il dato ancora da salvare: riprova il salvataggio dopo.
     */
    @Test
    void failedWriteLeavesTheDataDirty() throws IOException {
        PresetSavedData data = saved();
        assertTrue(saveTo(file(), data));
        assertTrue(data.savePreset(PLAYER, 0, SAVED.get(1)));
        assertTrue(saveTo(file(), data));
        byte[] current = Files.readAllBytes(file());
        byte[] previous = Files.readAllBytes(RegistryFile.oldCopy(file()));

        assertTrue(data.savePreset(PLAYER, 0, SAVED.get(2)));
        for (int attempt = 0; attempt < 2; attempt++) {
            assertFalse(data.saveTo(file(), data.fileRoot(DATA_VERSION), (root, out) -> {
                out.write(new byte[] {31, -117, 8, 0});
                throw new IOException("No space left on device");
            }));
            assertTrue(data.isDirty(), "a failed write marked the data as saved");
            assertArrayEquals(current, Files.readAllBytes(file()), "the file was touched by a failed write");
            assertArrayEquals(previous, Files.readAllBytes(RegistryFile.oldCopy(file())), "the previous copy changed");
            assertEquals(2, files().size(), "temporary file left after a failed write");
        }

        assertTrue(saveTo(file(), data));
        assertFalse(data.isDirty());
        assertEquals(List.of(SAVED.get(2), SAVED.get(1), SAVED.get(2)), open(file()).presets(PLAYER));
        assertArrayEquals(current, Files.readAllBytes(RegistryFile.oldCopy(file())));
    }
}
