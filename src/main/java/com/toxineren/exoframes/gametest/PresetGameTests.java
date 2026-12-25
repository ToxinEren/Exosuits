package com.toxineren.exoframes.gametest;

import static com.toxineren.exoframes.gametest.GameTestKit.*;

import com.toxineren.exoframes.RedstoneExoframes;
import com.toxineren.exoframes.compat.Compat;
import com.toxineren.exoframes.compat.GameTests;
import com.toxineren.exoframes.compat.NbtKeys;
import com.toxineren.exoframes.compat.PresetAccess;
import com.toxineren.exoframes.core.armor.Appearance;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.config.ExoframesConfig;
import com.toxineren.exoframes.core.frame.FrameBuild;
import com.toxineren.exoframes.core.frame.FrameState;
import com.toxineren.exoframes.core.station.ColorPreset;
import com.toxineren.exoframes.core.station.Colors;
import com.toxineren.exoframes.core.station.DyePalette;
import com.toxineren.exoframes.core.station.PaintRegion;
import com.toxineren.exoframes.core.station.StationView;
import com.toxineren.exoframes.entity.ExoframeEntity;
import com.toxineren.exoframes.frame.FrameEntry;
import com.toxineren.exoframes.frame.FramePlacement;
import com.toxineren.exoframes.frame.FrameSounds.Sound;
import com.toxineren.exoframes.station.StationActions;
import com.toxineren.exoframes.station.StationActions.Outcome;
import com.toxineren.exoframes.station.StationMenu;
import com.toxineren.exoframes.station.StationTexts;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;
import net.minecraft.SharedConstants;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;

/**
 * Test in gioco dei preset di colori (design M4 §5.10 e §21.5), sulle quattro varianti.
 * <p>
 * I pulsanti della stazione: 96-98 applicano il preset 1-3 e 100-102 lo salvano. I test stanno sul banco dei test della
 * stazione ({@code Bench}), con A in sopravvivenza e un suo telaio, e le tinte delle prove sono il lime e il blu. Dopo
 * un pulsante si guardano tutti i pezzi del telaio, nel registro e sull'entita' insieme ({@link #assertPieces}), le
 * tinte rimaste a chi preme, la risposta del suo menu, i suoni e che nessun messaggio della mod sia arrivato sulla
 * barra delle azioni ({@link #assertAfter}). Un test che non prova come si salva mette il preset da se'
 * ({@link #keep}); la pulizia del banco toglie i preset dei suoi giocatori. Quali regioni cambiano e quanto costano lo
 * provano, caso per caso, i JUnit di {@code PaintPlan}: qui si prova che la stazione chiede quello, lo applica e lo fa
 * pagare.
 * <p>
 * Il file, come lo leggono e lo scrivono il gioco e la mod. Un file rovinato, o di una versione piu' recente della mod,
 * sta solo in una cartella temporanea, mai in quella del mondo, e il suo nome e quello della cartella sono nelle righe
 * del log che tools/log_allowlist.txt aspetta da questi test. Le regole del formato e i casi che qui non si provocano
 * sono in {@code PresetSavedDataTest}.
 */
public final class PresetGameTests {
    /** Il pulsante 96, che applica il preset 1; 97 e 98 gli altri due (la tabella di design M4 §5.6). */
    private static final int APPLY = 96;
    /** Il pulsante 100, che salva nel preset 1; 101 e 102 negli altri due (la tabella di design M4 §5.6). */
    private static final int SAVE = 100;
    /** Il file dei preset, come si chiama nella cartella dei dati del mondo. */
    private static final String FILE = "redstone_exoframes_presets.dat";
    /** L'inizio del nome delle cartelle temporanee: lo conosce tools/log_allowlist.txt. */
    private static final String TEMPORARY = "exoframes-preset-test";
    private static final int LIME = DyePalette.rgb(5);
    private static final int BLUE = DyePalette.rgb(11);
    /** Un colore che nessuna tinta fa: un telaio lo ha solo da un comando. */
    private static final int STEEL = 0x3A6EA5;
    private static final int UNPAINTED = Appearance.UNPAINTED;
    /** I tre preset di chi non ne ha salvato nessuno. */
    private static final List<ColorPreset> NONE = List.of(ColorPreset.EMPTY, ColorPreset.EMPTY, ColorPreset.EMPTY);
    /** Tre preset diversi: due slot dipinti, uno con il secondario del livello, uno riportato al livello. */
    private static final List<ColorPreset> SAVED = List.of(
            new ColorPreset(Map.of(PieceSlot.HELMET, new Colors(LIME, BLUE), PieceSlot.TORSO, new Colors(BLUE, LIME))),
            new ColorPreset(Map.of(PieceSlot.RIGHT_LEG, new Colors(LIME, UNPAINTED))),
            new ColorPreset(Map.of(PieceSlot.LEFT_ARM, new Colors(UNPAINTED, UNPAINTED))));
    /** I preset dei file scritti da {@link #writePresets}: il primo, con il solo elmo. */
    private static final List<ColorPreset> HELMET_ONLY = List.of(
            new ColorPreset(Map.of(PieceSlot.HELMET, new Colors(LIME, BLUE))), ColorPreset.EMPTY, ColorPreset.EMPTY);

    @GameTestGenerator
    public Collection<TestFunction> presets() {
        List<TestFunction> tests = new ArrayList<>();
        add(tests, "presetsAreReadBack", PresetGameTests::presetsAreReadBack);
        add(tests, "newerPresetSchemaIsReadOnly", PresetGameTests::newerPresetSchemaIsReadOnly);
        add(tests, "damagedPresetFileFollowsTheDecision", PresetGameTests::damagedPresetFileFollowsTheDecision);
        add(tests, "savingIsFreeAndTravelsInTheView", PresetGameTests::savingIsFreeAndTravelsInTheView);
        add(tests, "savingReplacesTheOldPreset", PresetGameTests::savingReplacesTheOldPreset);
        add(tests, "bareFrameDoesNotSave", PresetGameTests::bareFrameDoesNotSave);
        add(tests, "applyingPaysEachDyeOnce", PresetGameTests::applyingPaysEachDyeOnce);
        add(tests, "applyingIsAllOrNothing", PresetGameTests::applyingIsAllOrNothing);
        add(tests, "slotsWithoutAPairOrAPieceStay", PresetGameTests::slotsWithoutAPairOrAPieceStay);
        add(tests, "tierColoursInAPresetAreFree", PresetGameTests::tierColoursInAPresetAreFree);
        add(tests, "colourNoDyeMakesRefusesThePreset", PresetGameTests::colourNoDyeMakesRefusesThePreset);
        add(tests, "emptyPresetDoesNothing", PresetGameTests::emptyPresetDoesNothing);
        add(tests, "presetsBelongToThePlayer", PresetGameTests::presetsBelongToThePlayer);
        add(tests, "refusedWriteKeepsDyes", PresetGameTests::refusedWriteKeepsDyes);
        add(tests, "readOnlyPresetsAreClosed", PresetGameTests::readOnlyPresetsAreClosed);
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
            forgetPresets(server, player); // nel file del mondo non resta nulla del test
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
            assertReplaced(helper, copy, half);
            read = tests.readPresets(server, copy, player);
            helper.assertTrue(read.equals(Optional.of(HELMET_ONLY)),
                    "the preset file put back differs from the copy: " + read);

            Files.write(file, half);
            Files.write(previous, Arrays.copyOf(whole, whole.length / 3));
            read = tests.readPresets(server, copy, player);
            helper.assertTrue(read.equals(Optional.of(NONE)),
                    "with both files truncated the presets do not start empty and writable: " + read);
            assertReplaced(helper, copy, half);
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

    /**
     * Il file che non si leggeva e' da parte, uno solo e con lo stesso contenuto, e al suo posto il primo salvataggio
     * ne ha gia' messo un altro: l'archivio del gioco tiene il dato recuperato, non quello vuoto da cui era partito.
     */
    private static void assertReplaced(GameTestHelper helper, Path folder, byte[] damaged) throws IOException {
        helper.assertTrue(Files.isRegularFile(folder.resolve(FILE)),
                "the first save after the recovery did not put a preset file back");
        try (Stream<Path> files = Files.list(folder)) {
            List<Path> kept = files.filter(path -> path.getFileName().toString().startsWith(FILE + ".unreadable-"))
                    .toList();
            helper.assertTrue(kept.size() == 1 && Arrays.equals(damaged, Files.readAllBytes(kept.get(0))),
                    "the unreadable preset file is not kept aside once and whole: " + kept);
        }
    }

    /**
     * Salvare e' gratis e viaggia con la vista (design M4 §5.10 e §21.5, punto 2). Il telaio di A ha tre pezzi: l'elmo
     * dipinto nelle due regioni, il torso nella sola secondaria, la gamba sinistra al colore del livello. Il 100 da'
     * {@code DONE}: il preset 1 di A ha quelle tre coppie, anche quella del livello, e gli altri due sono vuoti; il
     * telaio non cambia, A tiene le sue tinte, suona una volta {@code PRESET_SAVED} e non c'e' risposta. Salvare prende
     * il turno di scrittura del menu: il 96 dello stesso tick da' {@code THROTTLED}. Al tick dopo il menu ha mandato
     * una vista, con i tre preset e senza la sola lettura.
     */
    private static void savingIsFreeAndTravelsInTheView(GameTestHelper helper) {
        Bench bench = new Bench(helper);
        bench.run(() -> {
            Map<PieceSlot, Colors> colours = Map.of(PieceSlot.HELMET, new Colors(LIME, BLUE),
                    PieceSlot.TORSO, new Colors(UNPAINTED, LIME),
                    PieceSlot.LEFT_LEG, new Colors(UNPAINTED, UNPAINTED));
            ExoframeEntity frame = onStation(bench, FrameBuild.STANDARD, colours);
            giveDyes(bench.a, 3, 3);
            StationMenu menu = bench.open(bench.a);
            assertPress(helper, menu, bench.a, SAVE, Outcome.DONE);
            assertPress(helper, menu, bench.a, APPLY, Outcome.THROTTLED);
            assertPresets(helper, bench.a, only(0, colours), "after 100");
            assertPieces(helper, frame, colours, "after 100");
            assertAfter(helper, bench, bench.a, menu, 3, 3, Optional.empty(), List.of(Sound.PRESET_SAVED),
                    "after 100");
            bench.last(1, h -> {
                StationView.PaintInfo sent = menu.lastSentView().paint();
                h.assertTrue(menu.viewsSent() == 1 && sent.presets().equals(only(0, colours))
                        && !sent.presetsReadOnly(), "a tick after 100 the menu has sent " + menu.viewsSent()
                        + " views, the last with " + sent + ", expected the presets " + only(0, colours));
            });
        });
    }

    /**
     * Salvare sostituisce tutto il preset di prima (design M4 §21.5, punto 2): A salva con il 101 un telaio con sei
     * pezzi lime e blu; poi, su un altro telaio con il solo elmo e la sola gamba destra di altri colori, lo stesso
     * pulsante lascia nel preset 2 quelle due coppie, senza nessuna di quelle vecchie.
     */
    private static void savingReplacesTheOldPreset(GameTestHelper helper) {
        Bench bench = new Bench(helper);
        bench.run(() -> {
            ExoframeEntity six = onStation(bench, FrameBuild.STANDARD, suit(LIME, BLUE));
            assertPress(helper, bench.open(bench.a), bench.a, SAVE + 1, Outcome.DONE);
            assertPresets(helper, bench.a, only(1, suit(LIME, BLUE)), "after the first 101");

            removeFrame(helper.getLevel().getServer(), six);
            Map<PieceSlot, Colors> two = Map.of(PieceSlot.HELMET, new Colors(BLUE, UNPAINTED),
                    PieceSlot.RIGHT_LEG, new Colors(UNPAINTED, UNPAINTED));
            ExoframeEntity frame = onStation(bench, FrameBuild.STANDARD, two);
            StationMenu menu = bench.open(bench.a);
            assertPress(helper, menu, bench.a, SAVE + 1, Outcome.DONE);
            assertPresets(helper, bench.a, only(1, two), "after the second 101");
            assertPieces(helper, frame, two, "after the second 101");
            assertAfter(helper, bench, bench.a, menu, 0, 0, Optional.empty(),
                    List.of(Sound.PRESET_SAVED, Sound.PRESET_SAVED), "after the second 101");
        });
    }

    /**
     * Un telaio senza pezzi non si salva e non si dipinge, nemmeno se ha la cella (design M4 §5.18; §21.3, punto 7;
     * §21.5, punto 2). A ha il preset 1 e le tinte per pagarlo: il 100, il 37 con "All" scelto e il 96, ognuno dal suo
     * menu nello stesso tick, danno {@code REFUSED} senza risposta e senza suono. Il preset 1 e le tinte restano, e il
     * telaio non cambia.
     */
    private static void bareFrameDoesNotSave(GameTestHelper helper) {
        Bench bench = new Bench(helper);
        bench.run(() -> {
            keep(helper, bench.a, 0, suit(LIME, BLUE));
            ExoframeEntity frame = bench.frame(charged(ownedBy(bench.a)));
            giveDyes(bench.a, 7, 7);
            StationMenu saving = bench.open(bench.a);
            StationMenu painting = bench.open(bench.a);
            StationMenu applying = bench.open(bench.a);
            assertPress(helper, saving, bench.a, SAVE, Outcome.REFUSED);
            assertPress(helper, painting, bench.a, 7, Outcome.SELECTED);
            assertPress(helper, painting, bench.a, paintButton(PaintRegion.PRIMARY, 5), Outcome.REFUSED);
            assertPress(helper, applying, bench.a, APPLY, Outcome.REFUSED);
            assertPresets(helper, bench.a, only(0, suit(LIME, BLUE)), "after 100, 37 and 96 on a bare frame");
            assertPieces(helper, frame, Map.of(), "after 100, 37 and 96 on a bare frame");
            for (StationMenu menu : List.of(saving, painting, applying)) {
                assertAfter(helper, bench, bench.a, menu, 7, 7, Optional.empty(), List.of(),
                        "after 100, 37 and 96 on a bare frame");
            }
        });
    }

    /**
     * Applicare paga una tinta per ogni regione che cambia, ciascuna con la sua (design M4 §5.10 e §21.3, punto 7): su
     * un telaio di oggi al colore del livello il preset di una tuta lime e blu vuole sei lime, per i primari, e quattro
     * blu, per i secondari senza quelli delle gambe. Il 96 da' {@code DONE} e prende quelle, con un suono solo e senza
     * risposta. Quante tinte vuole una regione lo dice {@code station.presetDyesPerRegion}, non la chiave della
     * vernice: al tick dopo, con 2 e 3 nella config, il 97 scambia i due colori dell'elmo e prende tre lime e tre blu.
     * Le due chiavi si cambiano e si rimettono nello stesso corpo sincrono, perche' i test girano insieme sullo stesso
     * server.
     */
    private static void applyingPaysEachDyeOnce(GameTestHelper helper) {
        Bench bench = new Bench(helper);
        bench.run(() -> {
            keep(helper, bench.a, 0, suit(LIME, BLUE));
            keep(helper, bench.a, 1, Map.of(PieceSlot.HELMET, new Colors(BLUE, LIME)));
            ExoframeEntity frame = onStation(bench, FrameBuild.STANDARD, suit(UNPAINTED, UNPAINTED));
            giveDyes(bench.a, 10, 9);
            StationMenu menu = bench.open(bench.a);
            assertPress(helper, menu, bench.a, APPLY, Outcome.DONE);
            Map<PieceSlot, Colors> painted = suit(LIME, BLUE);
            painted.put(PieceSlot.LEFT_LEG, new Colors(LIME, UNPAINTED));
            painted.put(PieceSlot.RIGHT_LEG, new Colors(LIME, UNPAINTED));
            assertPieces(helper, frame, painted, "after 96");
            assertAfter(helper, bench, bench.a, menu, 4, 5, Optional.empty(), List.of(Sound.PAINT), "after 96");
            bench.last(1, h -> {
                ExoframesConfig.Station config = RedstoneExoframes.config().station;
                int dyesPerRegion = config.paintDyesPerRegion;
                int presetDyesPerRegion = config.presetDyesPerRegion;
                try {
                    config.paintDyesPerRegion = 2;
                    config.presetDyesPerRegion = 3;
                    assertPress(h, menu, bench.a, APPLY + 1, Outcome.DONE);
                } finally {
                    config.paintDyesPerRegion = dyesPerRegion;
                    config.presetDyesPerRegion = presetDyesPerRegion;
                }
                painted.put(PieceSlot.HELMET, new Colors(BLUE, LIME));
                assertPieces(h, frame, painted, "after 97, three dyes for each region");
                assertAfter(h, bench, bench.a, menu, 1, 2, Optional.empty(), List.of(Sound.PAINT, Sound.PAINT),
                        "after 97, three dyes for each region");
            });
        });
    }

    /**
     * Tutto o niente anche con due tinte (design M4 §21.3, punto 7): lo stesso preset vuole sei lime e quattro blu, e A
     * ha tutte le lime ma tre blu. Il 98 da' {@code REFUSED}: nessun pezzo cambia, nemmeno una lime e' presa e nulla
     * suona; la risposta {@code missing} dice "4" e il nome del blu. Al tick dopo A ha una lime in meno: ora non
     * bastano ne' l'una ne' l'altra, e la risposta nomina la prima nell'ordine della tavolozza, "6" e il lime.
     */
    private static void applyingIsAllOrNothing(GameTestHelper helper) {
        Bench bench = new Bench(helper);
        bench.run(() -> {
            keep(helper, bench.a, 2, suit(LIME, BLUE));
            ExoframeEntity frame = onStation(bench, FrameBuild.STANDARD, suit(UNPAINTED, UNPAINTED));
            giveDyes(bench.a, 6, 3);
            StationMenu menu = bench.open(bench.a);
            assertPress(helper, menu, bench.a, APPLY + 2, Outcome.REFUSED);
            assertPieces(helper, frame, suit(UNPAINTED, UNPAINTED), "after 98 without a blue dye");
            assertAfter(helper, bench, bench.a, menu, 6, 3, missing(1, "4", "blue"), List.of(),
                    "after 98 without a blue dye");
            bench.last(1, h -> {
                giveDyes(bench.a, 5, 3);
                assertPress(h, menu, bench.a, APPLY + 2, Outcome.REFUSED);
                assertPieces(h, frame, suit(UNPAINTED, UNPAINTED), "after 98 without a lime and a blue dye");
                assertAfter(h, bench, bench.a, menu, 5, 3, missing(2, "6", "lime"), List.of(),
                        "after 98 without a lime and a blue dye");
            });
        });
    }

    /**
     * Uno slot senza coppia o senza pezzo non si tocca e non si paga (design M4 §21.5, punti 3 e 4). Un preset con le
     * coppie dell'elmo e del braccio destro, su un telaio con l'elmo, il torso e il braccio sinistro: cambia solo
     * l'elmo, per una lime e una blu, e non compare nessun braccio destro. Poi A salva con il 102 un pesante tutto
     * lime, gambe comprese, e lo applica con il 98 a un telaio di oggi con il torso e le gambe: bastano le quattro lime
     * che ha, perche' il secondario delle gambe di oggi non si paga, e nel registro resta com'era, blu nella sinistra
     * (una gamba dipinta su un pesante) e del livello nella destra.
     */
    private static void slotsWithoutAPairOrAPieceStay(GameTestHelper helper) {
        Bench bench = new Bench(helper);
        bench.run(() -> {
            MinecraftServer server = helper.getLevel().getServer();
            keep(helper, bench.a, 0, Map.of(PieceSlot.HELMET, new Colors(LIME, BLUE),
                    PieceSlot.RIGHT_ARM, new Colors(BLUE, LIME)));
            Map<PieceSlot, Colors> pieces = new EnumMap<>(Map.of(PieceSlot.HELMET, new Colors(UNPAINTED, UNPAINTED),
                    PieceSlot.TORSO, new Colors(BLUE, UNPAINTED), PieceSlot.LEFT_ARM, new Colors(UNPAINTED, LIME)));
            ExoframeEntity frame = onStation(bench, FrameBuild.STANDARD, pieces);
            giveDyes(bench.a, 5, 1);
            StationMenu menu = bench.open(bench.a);
            assertPress(helper, menu, bench.a, APPLY, Outcome.DONE);
            pieces.put(PieceSlot.HELMET, new Colors(LIME, BLUE));
            assertPieces(helper, frame, pieces, "after 96");
            assertAfter(helper, bench, bench.a, menu, 4, 0, Optional.empty(), List.of(Sound.PAINT), "after 96");

            removeFrame(server, frame);
            ExoframeEntity heavy = onStation(bench, FrameBuild.HEAVY, suit(LIME, LIME));
            assertPress(helper, bench.open(bench.a), bench.a, SAVE + 2, Outcome.DONE);
            ColorPreset ofTheHeavy = presetsOf(bench.a).get(2);
            helper.assertTrue(ofTheHeavy.slots().equals(suit(LIME, LIME)), "after 102 on the heavy the preset 3 is "
                    + ofTheHeavy + ", expected all lime, legs included");

            removeFrame(server, heavy);
            ExoframeEntity today = onStation(bench, FrameBuild.STANDARD, Map.of(
                    PieceSlot.TORSO, new Colors(UNPAINTED, UNPAINTED),
                    PieceSlot.LEFT_LEG, new Colors(UNPAINTED, BLUE),
                    PieceSlot.RIGHT_LEG, new Colors(UNPAINTED, UNPAINTED)));
            StationMenu onToday = bench.open(bench.a);
            assertPress(helper, onToday, bench.a, APPLY + 2, Outcome.DONE);
            assertPieces(helper, today, Map.of(PieceSlot.TORSO, new Colors(LIME, LIME),
                    PieceSlot.LEFT_LEG, new Colors(LIME, BLUE),
                    PieceSlot.RIGHT_LEG, new Colors(LIME, UNPAINTED)), "after 98 with the preset of the heavy");
            assertAfter(helper, bench, bench.a, onToday, 0, 0, Optional.empty(),
                    List.of(Sound.PAINT, Sound.PRESET_SAVED, Sound.PAINT), "after 98 with the preset of the heavy");
        });
    }

    /**
     * Il colore del livello di un preset e' gratis (design M4 §5.10): A, senza tinte, salva con il 100 un telaio di
     * oggi mai dipinto, che non da' un preset vuoto ma sei coppie al colore del livello. Applicato con il 96 a un
     * pesante dipinto, anche con un colore che nessuna tinta fa, da' {@code DONE} e lo riporta tutto al livello,
     * compreso il secondario di una gamba, che sul telaio di oggi non c'e' (design M4 §21.5, punto 4).
     */
    private static void tierColoursInAPresetAreFree(GameTestHelper helper) {
        Bench bench = new Bench(helper);
        bench.run(() -> {
            ExoframeEntity plain = onStation(bench, FrameBuild.STANDARD, suit(UNPAINTED, UNPAINTED));
            assertPress(helper, bench.open(bench.a), bench.a, SAVE, Outcome.DONE);

            removeFrame(helper.getLevel().getServer(), plain);
            ExoframeEntity frame = onStation(bench, FrameBuild.HEAVY, Map.of(
                    PieceSlot.HELMET, new Colors(LIME, BLUE), PieceSlot.TORSO, new Colors(STEEL, UNPAINTED),
                    PieceSlot.RIGHT_LEG, new Colors(UNPAINTED, LIME)));
            StationMenu menu = bench.open(bench.a);
            assertPress(helper, menu, bench.a, APPLY, Outcome.DONE);
            Colors tier = new Colors(UNPAINTED, UNPAINTED);
            assertPieces(helper, frame, Map.of(PieceSlot.HELMET, tier, PieceSlot.TORSO, tier,
                    PieceSlot.RIGHT_LEG, tier), "after 96 with the colors of the tier");
            assertAfter(helper, bench, bench.a, menu, 0, 0, Optional.empty(),
                    List.of(Sound.PRESET_SAVED, Sound.PAINT), "after 96 with the colors of the tier");
        });
    }

    /**
     * Un colore che nessuna tinta fa chiude il preset fuori dalla creativa (design M4 §21.3, punto 7, e §21.8). A
     * indossa un telaio dipinto {@code 3A6EA5} dal comando di debug, lo lascia accanto alla stazione e lo salva con il
     * 100. Applicato a un altro telaio il 96 da' {@code REFUSED} con la risposta {@code not_a_dye}: nessun pezzo cambia
     * e A tiene le sue tinte. Al tick dopo, in creativa, lo stesso clic da' {@code DONE}, e le tinte restano.
     */
    private static void colourNoDyeMakesRefusesThePreset(GameTestHelper helper) {
        Bench bench = new Bench(helper);
        bench.run(() -> {
            ExoframeEntity byCommand = leftByTheCommand(bench, "3A6EA5");
            assertPieces(helper, byCommand, suit(STEEL, STEEL), "after debug wear scrap 0 3A6EA5 3A6EA5");
            assertPress(helper, bench.open(bench.a), bench.a, SAVE, Outcome.DONE);

            removeFrame(helper.getLevel().getServer(), byCommand);
            ExoframeEntity frame = onStation(bench, FrameBuild.STANDARD, suit(UNPAINTED, UNPAINTED));
            giveDyes(bench.a, 7, 7);
            StationMenu menu = bench.open(bench.a);
            assertPress(helper, menu, bench.a, APPLY, Outcome.REFUSED);
            assertPieces(helper, frame, suit(UNPAINTED, UNPAINTED), "after 96 with a color no dye makes");
            assertAfter(helper, bench, bench.a, menu, 7, 7, reply(1, StationTexts.NOT_A_DYE),
                    List.of(Sound.EXIT, Sound.PRESET_SAVED), "after 96 with a color no dye makes");
            bench.last(1, h -> {
                bench.a.setGameMode(GameType.CREATIVE);
                assertPress(h, menu, bench.a, APPLY, Outcome.DONE);
                Map<PieceSlot, Colors> painted = suit(STEEL, STEEL);
                painted.put(PieceSlot.LEFT_LEG, new Colors(STEEL, UNPAINTED));
                painted.put(PieceSlot.RIGHT_LEG, new Colors(STEEL, UNPAINTED));
                assertPieces(h, frame, painted, "after 96 in creative");
                assertAfter(h, bench, bench.a, menu, 7, 7, reply(1, StationTexts.NOT_A_DYE),
                        List.of(Sound.EXIT, Sound.PRESET_SAVED, Sound.PAINT), "after 96 in creative");
            });
        });
    }

    /**
     * Un preset vuoto non fa nulla (design M4 §21.3, punto 7): A ha il preset 1 e le tinte per pagarlo, ma il 97 da'
     * {@code REFUSED} senza risposta, senza suono e senza cambiare il telaio, le tinte o i preset.
     */
    private static void emptyPresetDoesNothing(GameTestHelper helper) {
        Bench bench = new Bench(helper);
        bench.run(() -> {
            keep(helper, bench.a, 0, suit(LIME, BLUE));
            ExoframeEntity frame = onStation(bench, FrameBuild.STANDARD, suit(BLUE, UNPAINTED));
            giveDyes(bench.a, 7, 7);
            StationMenu menu = bench.open(bench.a);
            assertPress(helper, menu, bench.a, APPLY + 1, Outcome.REFUSED);
            assertPieces(helper, frame, suit(BLUE, UNPAINTED), "after 97 with an empty preset");
            assertPresets(helper, bench.a, only(0, suit(LIME, BLUE)), "after 97 with an empty preset");
            assertAfter(helper, bench, bench.a, menu, 7, 7, Optional.empty(), List.of(),
                    "after 97 with an empty preset");
        });
    }

    /**
     * I preset sono di chi preme, non del telaio (design M4 §21.5, punto 1). A salva con il 101 il suo telaio, che e'
     * sbloccato. B, che apre lo stesso telaio, non vede nessun preset, il suo 97 da' {@code REFUSED} senza risposta, e
     * il suo 101 salva nei preset di B e lascia com'e' quello di A, anche dopo che i colori sono cambiati. A riapre su
     * un altro telaio, ritrova il suo preset nella vista e lo applica.
     */
    private static void presetsBelongToThePlayer(GameTestHelper helper) {
        Bench bench = new Bench(helper);
        bench.run(() -> {
            MinecraftServer server = helper.getLevel().getServer();
            ServerPlayer b = bench.player(Bench.OTHER_STAND);
            Map<PieceSlot, Colors> ofA = Map.of(PieceSlot.HELMET, new Colors(LIME, BLUE));
            ExoframeEntity first = onStation(bench, FrameBuild.STANDARD, ofA);
            assertPress(helper, bench.open(bench.a), bench.a, SAVE + 1, Outcome.DONE);
            assertPresets(helper, bench.a, only(1, ofA), "after the 101 of A");

            Map<PieceSlot, Colors> ofB = Map.of(PieceSlot.HELMET, new Colors(BLUE, UNPAINTED));
            helper.assertTrue(Compat.frameState().updatePlaced(server, first.frameId(), state -> {
                state.setUnlocked(true);
                state.setAppearance(PieceSlot.HELMET, new Appearance(BLUE, UNPAINTED, List.of()));
            }), "premise: the frame of A does not change");
            FramePlacement.refreshView(helper.getLevel(), first.frameId());
            giveDyes(b, 3, 3);
            StationMenu menuOfB = bench.open(b);
            helper.assertTrue(menuOfB.view().paint().presets().equals(NONE), "B sees the presets "
                    + menuOfB.view().paint().presets() + " and has saved none");
            assertPress(helper, menuOfB, b, APPLY + 1, Outcome.REFUSED);
            assertPieces(helper, first, ofB, "after the 97 of B");
            assertAfter(helper, bench, b, menuOfB, 3, 3, Optional.empty(), List.of(Sound.PRESET_SAVED),
                    "after the 97 of B");
            assertPress(helper, bench.open(b), b, SAVE + 1, Outcome.DONE);
            assertPresets(helper, b, only(1, ofB), "after the 101 of B");
            assertPresets(helper, bench.a, only(1, ofA), "after the 101 of B");

            removeFrame(server, first);
            ExoframeEntity second = onStation(bench, FrameBuild.STANDARD,
                    Map.of(PieceSlot.HELMET, new Colors(UNPAINTED, UNPAINTED)));
            giveDyes(bench.a, 1, 1);
            StationMenu again = bench.open(bench.a);
            helper.assertTrue(again.view().paint().presets().equals(only(1, ofA)), "A reopens on another frame and "
                    + "sees the presets " + again.view().paint().presets() + ", expected " + only(1, ofA));
            assertPress(helper, again, bench.a, APPLY + 1, Outcome.DONE);
            assertPieces(helper, second, ofA, "after the 97 of A");
            assertAfter(helper, bench, bench.a, again, 0, 0, Optional.empty(),
                    List.of(Sound.PRESET_SAVED, Sound.PRESET_SAVED, Sound.PAINT), "after the 97 of A");
        });
    }

    /**
     * Il registro che rifiuta la scrittura non prende tinte nemmeno per un preset (design M4 §21.3, punto 7): il 96 da'
     * {@code FAILED} con la risposta {@code failed}; nessun pezzo cambia, A tiene tutte e due le tinte e nulla suona.
     * Salvare invece non scrive nel registro (design M4 §21.5, punto 2): il 100, da un secondo menu, riesce lo stesso.
     * La scrittura rifiutata si apre e si chiude nello stesso corpo sincrono: i test girano insieme sullo stesso
     * registro.
     */
    private static void refusedWriteKeepsDyes(GameTestHelper helper) {
        Bench bench = new Bench(helper);
        bench.run(() -> {
            keep(helper, bench.a, 0, suit(LIME, BLUE));
            ExoframeEntity frame = onStation(bench, FrameBuild.STANDARD, suit(UNPAINTED, UNPAINTED));
            giveDyes(bench.a, 7, 7);
            StationMenu menu = bench.open(bench.a);
            StationMenu saving = bench.open(bench.a);
            MinecraftServer server = helper.getLevel().getServer();
            Outcome outcome;
            try (GameTests.Refusal refusal = Compat.gameTests().refusePlacedUpdates(server)) {
                outcome = StationActions.press(menu, bench.a, APPLY);
            }
            helper.assertTrue(outcome == Outcome.FAILED, "96 with the write refused gave " + outcome);
            assertPieces(helper, frame, suit(UNPAINTED, UNPAINTED), "after 96 with the write refused");
            assertAfter(helper, bench, bench.a, menu, 7, 7, reply(1, StationTexts.FAILED), List.of(),
                    "after 96 with the write refused");
            try (GameTests.Refusal refusal = Compat.gameTests().refusePlacedUpdates(server)) {
                outcome = StationActions.press(saving, bench.a, SAVE);
            }
            helper.assertTrue(outcome == Outcome.DONE, "100 with the write refused gave " + outcome);
            assertPresets(helper, bench.a, only(0, suit(UNPAINTED, UNPAINTED)), "after 100 with the write refused");
        });
    }

    /**
     * Con i preset in sola lettura "applica" e "salva" sono chiusi (design M4 §21.5, punto 9): A ha il preset 1 e le
     * tinte per pagarlo, e i preset del server diventano in sola lettura ({@code GameTests.refusePresets}). La vista
     * lo dice e ne porta tre vuoti; il 96, e il 100 da un secondo menu dello stesso tick, danno {@code REFUSED} senza
     * risposta; il telaio e le tinte restano, e nulla suona. Finita la sola lettura il preset di prima c'e' ancora. Si
     * apre e si chiude nello stesso corpo sincrono: i test girano insieme sugli stessi preset.
     */
    private static void readOnlyPresetsAreClosed(GameTestHelper helper) {
        Bench bench = new Bench(helper);
        bench.run(() -> {
            keep(helper, bench.a, 0, suit(LIME, BLUE));
            ExoframeEntity frame = onStation(bench, FrameBuild.STANDARD, suit(BLUE, LIME));
            giveDyes(bench.a, 7, 7);
            StationMenu applying = bench.open(bench.a);
            StationMenu saving = bench.open(bench.a);
            Outcome applied;
            Outcome saved;
            StationView.PaintInfo closed;
            try (GameTests.Refusal refusal = Compat.gameTests().refusePresets(helper.getLevel().getServer())) {
                applied = StationActions.press(applying, bench.a, APPLY);
                saved = StationActions.press(saving, bench.a, SAVE);
                closed = openingPaint(helper, saving, bench.a, frame);
            }
            helper.assertTrue(applied == Outcome.REFUSED && saved == Outcome.REFUSED,
                    "with the presets read-only 96 gave " + applied + " and 100 gave " + saved);
            helper.assertTrue(closed.presetsReadOnly() && closed.presets().equals(NONE),
                    "with the presets read-only an opening view carries " + closed);
            assertPieces(helper, frame, suit(BLUE, LIME), "after 96 and 100 with the presets read-only");
            for (StationMenu menu : List.of(applying, saving)) {
                assertAfter(helper, bench, bench.a, menu, 7, 7, Optional.empty(), List.of(),
                        "after 96 and 100 with the presets read-only");
            }
            StationView.PaintInfo open = openingPaint(helper, saving, bench.a, frame);
            helper.assertTrue(!open.presetsReadOnly() && open.presets().equals(only(0, suit(LIME, BLUE))),
                    "with the presets writable again an opening view carries " + open);
        });
    }

    /** I sei slot con quei due colori, in una mappa nuova che chi chiama puo' cambiare. */
    private static Map<PieceSlot, Colors> suit(int primary, int secondary) {
        Map<PieceSlot, Colors> suit = new EnumMap<>(PieceSlot.class);
        for (PieceSlot slot : PieceSlot.values()) {
            suit.put(slot, new Colors(primary, secondary));
        }
        return suit;
    }

    /** I tre preset di chi ha solo quello dato (0-2), con quelle coppie. */
    private static List<ColorPreset> only(int preset, Map<PieceSlot, Colors> colours) {
        List<ColorPreset> presets = new ArrayList<>(NONE);
        presets.set(preset, new ColorPreset(colours));
        return presets;
    }

    /** I tre preset del giocatore sul server. */
    private static List<ColorPreset> presetsOf(ServerPlayer player) {
        return Compat.presets().presets(player.getServer(), player.getUUID());
    }

    /** Mette quelle coppie nel preset (0-2) del giocatore, senza passare dalla stazione. */
    private static void keep(GameTestHelper helper, ServerPlayer player, int preset, Map<PieceSlot, Colors> colours) {
        helper.assertTrue(Compat.presets().save(player.getServer(), player.getUUID(), preset,
                new ColorPreset(colours)), "premise: preset not saved: " + preset);
    }

    /**
     * Un telaio di A sulla stazione, della corporatura data, con un pezzo Rottame nuovo in ogni slot della mappa, gia'
     * di quei colori. Il riassunto dell'entita' e' gia' fatto dal record, come dopo il suo primo tick: cosi'
     * {@link #assertPieces} vale anche dopo un pulsante che non cambia nulla.
     */
    private static ExoframeEntity onStation(Bench bench, FrameBuild build, Map<PieceSlot, Colors> pieces) {
        FrameState state = withPieces(bench.a, build, pieces.keySet().toArray(PieceSlot[]::new));
        pieces.forEach((slot, colours) -> state.setAppearance(slot, colours.over(Appearance.DEFAULT)));
        ExoframeEntity frame = bench.frame(state);
        FramePlacement.refreshView(bench.helper.getLevel(), frame.frameId());
        return frame;
    }

    /**
     * Un telaio di A dipinto tutto di quel colore dal comando di debug, che lo mette addosso ad A, e lasciato dove sta
     * A, a portata della stazione: l'uscita sposta A di un passo.
     */
    private static ExoframeEntity leftByTheCommand(Bench bench, String colour) {
        GameTestHelper helper = bench.helper;
        String command = "debug wear scrap 0 " + colour + " " + colour;
        UUID frameId;
        try {
            helper.assertTrue(exoframeCommand(helper, bench.a, 2, command) == 1, command + " failed");
            frameId = Compat.frameState().wornFrameId(bench.a).orElseThrow();
            helper.assertTrue(FrameEntry.exit(bench.a), "exit refused");
        } finally {
            leaveTestFrame(bench.a);
        }
        Entity left = helper.getLevel().getEntity(frameId);
        helper.assertTrue(left instanceof ExoframeEntity, "after the exit the entity of the frame is " + left);
        return bench.adopt((ExoframeEntity) left);
    }

    /** Da' al giocatore quelle lime nel posto 0 della barra e quelle blu nel posto 1, al posto di cio' che c'era. */
    private static void giveDyes(ServerPlayer player, int lime, int blue) {
        player.getInventory().setItem(0, new ItemStack(Items.LIME_DYE, lime));
        player.getInventory().setItem(1, new ItemStack(Items.BLUE_DYE, blue));
    }

    /** I dati della vernice che la stazione del menu darebbe adesso al giocatore se riaprisse sul telaio. */
    private static StationView.PaintInfo openingPaint(GameTestHelper helper, StationMenu menu, ServerPlayer player,
            ExoframeEntity frame) {
        return StationMenu.opening(player, menu.stationPos(), placedRecord(helper, frame)).view().paint();
    }

    /** La risposta delle tinte che mancano: quante ne vuole il clic, come testo, e il nome della tinta, da tradurre. */
    private static Optional<StationView.Reply> missing(int serial, String units, String dye) {
        return reply(serial, StationTexts.MISSING, StationView.ReplyArg.plain(units),
                StationView.ReplyArg.translatable("item.minecraft." + dye + "_dye"));
    }

    /** I tre preset del giocatore sul server sono quelli. */
    private static void assertPresets(GameTestHelper helper, ServerPlayer player, List<ColorPreset> expected,
            String when) {
        helper.assertTrue(presetsOf(player).equals(expected), when + " the presets of "
                + player.getGameProfile().getName() + " are " + presetsOf(player) + ", expected " + expected);
    }

    /**
     * Sul telaio ci sono i pezzi della mappa e nessun altro, con quei colori nel registro e sull'entita' insieme
     * ({@link GameTestKit#assertColours}).
     */
    private static void assertPieces(GameTestHelper helper, ExoframeEntity frame, Map<PieceSlot, Colors> expected,
            String when) {
        Set<PieceSlot> mounted = recordState(helper, frame).pieces().keySet();
        helper.assertTrue(mounted.equals(expected.keySet()), when + " the record has the pieces " + mounted
                + ", expected " + expected.keySet());
        expected.forEach((slot, colours) -> assertColours(helper, frame, slot, colours.primary(), colours.secondary(),
                when));
    }

    /** {@link GameTestKit#assertAfter} per le due tinte delle prove: le lime rimaste, e le blu. */
    private static void assertAfter(GameTestHelper helper, Bench bench, ServerPlayer player, StationMenu menu,
            int lime, int blue, Optional<StationView.Reply> reply, List<Sound> sounds, String when) {
        GameTestKit.assertAfter(helper, bench, player, menu, Items.LIME_DYE, lime, reply, sounds, when);
        GameTestKit.assertAfter(helper, bench, player, menu, Items.BLUE_DYE, blue, reply, sounds, when);
    }
}
