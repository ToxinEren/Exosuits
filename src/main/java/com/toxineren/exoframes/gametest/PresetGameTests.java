package com.toxineren.exoframes.gametest;

import static com.toxineren.exoframes.gametest.GameTestKit.*;

import com.toxineren.exoframes.compat.Compat;
import com.toxineren.exoframes.compat.GameTests;
import com.toxineren.exoframes.compat.NbtKeys;
import com.toxineren.exoframes.compat.PresetAccess;
import com.toxineren.exoframes.core.armor.Appearance;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.station.ColorPreset;
import com.toxineren.exoframes.core.station.Colors;
import com.toxineren.exoframes.core.station.DyePalette;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;
import net.minecraft.SharedConstants;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.server.MinecraftServer;

/**
 * Test in gioco dei preset di colori (design M4 §21.5): il loro file come lo leggono e lo scrivono il gioco e la mod
 * sulle quattro varianti. Un file rovinato, o di una versione piu' recente della mod, sta solo in una cartella
 * temporanea, mai in quella del mondo, e il suo nome e quello della cartella sono nelle righe del log che
 * tools/log_allowlist.txt aspetta da questi test. Le regole del formato e i casi che qui non si provocano sono in
 * {@code PresetSavedDataTest}.
 */
public final class PresetGameTests {
    /** Il file dei preset, come si chiama nella cartella dei dati del mondo. */
    private static final String FILE = "redstone_exoframes_presets.dat";
    /** L'inizio del nome delle cartelle temporanee: lo conosce tools/log_allowlist.txt. */
    private static final String TEMPORARY = "exoframes-preset-test";
    private static final int LIME = DyePalette.rgb(5);
    private static final int BLUE = DyePalette.rgb(11);
    /** I tre preset di chi non ne ha salvato nessuno. */
    private static final List<ColorPreset> NONE = List.of(ColorPreset.EMPTY, ColorPreset.EMPTY, ColorPreset.EMPTY);
    /** Tre preset diversi: due slot dipinti, uno con il secondario del livello, uno riportato al livello. */
    private static final List<ColorPreset> SAVED = List.of(
            new ColorPreset(Map.of(PieceSlot.HELMET, new Colors(LIME, BLUE), PieceSlot.TORSO, new Colors(BLUE, LIME))),
            new ColorPreset(Map.of(PieceSlot.RIGHT_LEG, new Colors(LIME, Appearance.UNPAINTED))),
            new ColorPreset(Map.of(PieceSlot.LEFT_ARM, new Colors(Appearance.UNPAINTED, Appearance.UNPAINTED))));
    /** I preset dei file scritti da {@link #writePresets}: il primo, con il solo elmo. */
    private static final List<ColorPreset> HELMET_ONLY = List.of(
            new ColorPreset(Map.of(PieceSlot.HELMET, new Colors(LIME, BLUE))), ColorPreset.EMPTY, ColorPreset.EMPTY);

    @GameTestGenerator
    public Collection<TestFunction> presets() {
        List<TestFunction> tests = new ArrayList<>();
        add(tests, "presetsAreReadBack", PresetGameTests::presetsAreReadBack);
        add(tests, "newerPresetSchemaIsReadOnly", PresetGameTests::newerPresetSchemaIsReadOnly);
        add(tests, "damagedPresetFileFollowsTheDecision", PresetGameTests::damagedPresetFileFollowsTheDecision);
        return tests;
    }

    /**
     * Scrive in {@code file}, senza passare dalla mod, un file dei preset con quello {@code schema} e i preset
     * {@link #HELMET_ONLY} del giocatore. Da' i suoi byte.
     */
    private static byte[] writePresets(Path file, int schema, UUID player) throws IOException {
        CompoundTag colours = new CompoundTag();
        colours.putInt(NbtKeys.COLOR_PRIMARY, LIME);
        colours.putInt(NbtKeys.COLOR_SECONDARY, BLUE);
        CompoundTag slots = new CompoundTag();
        slots.put("helmet", colours);
        CompoundTag entry = new CompoundTag();
        entry.put(NbtKeys.PRESET_1, slots);
        CompoundTag players = new CompoundTag();
        players.put(player.toString(), entry);
        CompoundTag data = new CompoundTag();
        data.putInt(NbtKeys.SCHEMA, schema);
        data.put(NbtKeys.PLAYERS, players);
        CompoundTag root = new CompoundTag();
        root.put("data", data);
        root.putInt("DataVersion", SharedConstants.getCurrentVersion().getDataVersion().getVersion());
        try (OutputStream out = Files.newOutputStream(file)) {
            NbtIo.writeCompressed(root, out);
        }
        return Files.readAllBytes(file);
    }

    /**
     * Tre preset salvati dalla cucitura per un giocatore finto arrivano nel file quando salva il gioco: un secondo
     * archivio, aperto su una copia del file, li rilegge uguali, e a un altro giocatore non ne da' nessuno.
     */
    private static void presetsAreReadBack(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        GameTests tests = Compat.gameTests();
        PresetAccess presets = Compat.presets();
        UUID player = tests.mockServerPlayer(helper).getUUID();
        Path copy = null;
        try {
            helper.assertTrue(!presets.readOnly(server), "the presets of the world are read-only");
            helper.assertTrue(NONE.equals(presets.presets(server, player)), "a new player already has presets");
            for (int preset = 0; preset < SAVED.size(); preset++) {
                helper.assertTrue(presets.save(server, player, preset, SAVED.get(preset)),
                        "preset not saved: " + preset);
            }
            helper.assertTrue(SAVED.equals(presets.presets(server, player)), "presets differ from the saved ones");

            tests.saveRegistry(server);
            Path file = tests.registryFolder(server).resolve(FILE);
            helper.assertTrue(Files.isRegularFile(file), "preset file not written by the game's save: " + file);
            copy = Files.createTempDirectory(TEMPORARY);
            byte[] whole = Files.readAllBytes(file);
            Files.write(copy.resolve(FILE), whole);
            Optional<List<ColorPreset>> read = tests.readPresets(server, copy, player);
            helper.assertTrue(read.equals(Optional.of(SAVED)), "presets read back differ: " + read);
            read = tests.readPresets(server, copy, UUID.randomUUID());
            helper.assertTrue(read.equals(Optional.of(NONE)), "presets of a player who never saved any: " + read);
            helper.assertTrue(Arrays.equals(whole, Files.readAllBytes(copy.resolve(FILE))),
                    "reading a healthy preset file changed it");
        } catch (IOException e) {
            throw new IllegalStateException("could not copy the preset file", e);
        } finally {
            for (int preset = 0; preset < NONE.size(); preset++) {
                presets.save(server, player, preset, ColorPreset.EMPTY); // nel file del mondo non resta nulla del test
            }
            deleteTree(copy);
        }
        helper.succeed();
    }

    /**
     * Un file scritto da una versione piu' recente della mod ({@code schema} 2, con un preset che questa leggerebbe):
     * nulla si legge, i preset sono in sola lettura con un ERROR, e neanche il salvataggio dell'archivio tocca il file
     * (design M4 §21.5, punto 8). Che salvare un preset in sola lettura dia falso lo prova {@code PresetSavedDataTest}.
     */
    private static void newerPresetSchemaIsReadOnly(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        UUID player = UUID.randomUUID();
        Path copy = null;
        try {
            copy = Files.createTempDirectory(TEMPORARY);
            Path file = copy.resolve(FILE);
            byte[] before = writePresets(file, 2, player);
            Optional<List<ColorPreset>> read = Compat.gameTests().readPresets(server, copy, player);
            helper.assertTrue(read.isEmpty(), "a preset file of a newer version is not read-only: " + read);
            helper.assertTrue(Arrays.equals(before, Files.readAllBytes(file)),
                    "the preset file of a newer version was changed");
            try (Stream<Path> files = Files.list(copy)) {
                helper.assertTrue(files.count() == 1, "extra files next to the preset file");
            }
        } catch (IOException e) {
            throw new IllegalStateException("could not prepare the preset file of a newer version", e);
        } finally {
            deleteTree(copy);
        }
        helper.succeed();
    }

    /**
     * Un file dei preset troncato (design M4 §21.5, punto 7). Con la copia precedente buona valgono i preset della
     * copia, che non si tocca; con la copia rovinata anche lei si riparte da preset vuoti e scrivibili. Tutte e due le
     * volte il file rovinato resta intero da parte, e il primo salvataggio ne mette uno sano al suo posto: la lettura
     * dopo non trova piu' nulla da dire (tools/log_allowlist.txt conta le righe).
     */
    private static void damagedPresetFileFollowsTheDecision(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        GameTests tests = Compat.gameTests();
        UUID player = UUID.randomUUID();
        Path copy = null;
        try {
            copy = Files.createTempDirectory(TEMPORARY);
            Path file = copy.resolve(FILE);
            // la copia precedente sta accanto con "_old" in coda, come il gioco fa per i file dei giocatori
            Path previous = copy.resolve(FILE + "_old");
            byte[] whole = writePresets(file, 1, player);
            byte[] half = Arrays.copyOf(whole, whole.length / 2);
            Files.write(previous, whole);
            Files.write(file, half);
            Optional<List<ColorPreset>> read = tests.readPresets(server, copy, player);
            helper.assertTrue(read.equals(Optional.of(HELMET_ONLY)),
                    "truncated preset file with a good previous copy not read from the copy: " + read);
            helper.assertTrue(Arrays.equals(whole, Files.readAllBytes(previous)), "the good previous copy was changed");
            assertKeptAside(helper, copy, half);
            read = tests.readPresets(server, copy, player);
            helper.assertTrue(read.equals(Optional.of(HELMET_ONLY)),
                    "the preset file put back differs from the copy: " + read);

            Files.write(file, half);
            Files.write(previous, Arrays.copyOf(whole, whole.length / 3));
            read = tests.readPresets(server, copy, player);
            helper.assertTrue(read.equals(Optional.of(NONE)),
                    "with both files truncated the presets do not start empty and writable: " + read);
            assertKeptAside(helper, copy, half);
            read = tests.readPresets(server, copy, player);
            helper.assertTrue(read.equals(Optional.of(NONE)),
                    "the preset file saved after that cannot be read: " + read);
        } catch (IOException e) {
            throw new IllegalStateException("could not prepare the damaged preset file", e);
        } finally {
            deleteTree(copy);
        }
        helper.succeed();
    }

    /** Il file che non si leggeva e' da parte, uno solo e con lo stesso contenuto. */
    private static void assertKeptAside(GameTestHelper helper, Path folder, byte[] damaged) throws IOException {
        try (Stream<Path> files = Files.list(folder)) {
            List<Path> kept = files.filter(path -> path.getFileName().toString().startsWith(FILE + ".unreadable-"))
                    .toList();
            helper.assertTrue(kept.size() == 1 && Arrays.equals(damaged, Files.readAllBytes(kept.get(0))),
                    "the unreadable preset file is not kept aside once and whole: " + kept);
        }
    }
}
