package com.toxineren.exoframes.configfile;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.toxineren.exoframes.core.armor.Tier;
import com.toxineren.exoframes.core.config.ExoframesConfig;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.nio.file.attribute.PosixFileAttributeView;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ConfigFileTest {

    private static final String NOT_JSON = "{energy: [";
    private static final String WRONG_TYPE = "{\"energy\": {\"cellCapacity\": \"big\", \"walkPerSecond\": 5}}";
    private static final String UNKNOWN_ENUM_KEY =
            "{\"pieces\": {\"shares\": {\"WING\": 0.1}}, \"energy\": {\"walkPerSecond\": 5}}";
    private static final String OUT_OF_RANGE = "{\"energy\": {\"cellCapacity\": 2000000, \"walkPerSecond\": 5}}";
    private static final String DECIMAL_IN_INT = "{\"energy\": {\"walkPerSecond\": 0.5}}";
    private static final String BEYOND_INT = "{\"energy\": {\"cellCapacity\": 4294977296}}";

    @TempDir
    Path dir;

    private Path file() {
        return dir.resolve(ConfigFile.FILE_NAME);
    }

    private ConfigFile.Result loadText(String text) throws IOException {
        Files.writeString(file(), text, UTF_8);
        return ConfigFile.load(file());
    }

    private static void assertDefaults(ExoframesConfig config) {
        Gson gson = new Gson();
        assertEquals(gson.toJson(ExoframesConfig.defaults()), gson.toJson(config));
    }

    private List<Path> listDir() throws IOException {
        try (Stream<Path> files = Files.list(dir)) {
            return files.collect(Collectors.toList());
        }
    }

    @Test
    void missingFileWritesTheDefaults() throws IOException {
        ConfigFile.Result r = ConfigFile.load(file());
        assertTrue(r.wroteDefaults());
        assertTrue(r.problems().isEmpty(), r.problems().toString());
        assertDefaults(r.config());
        assertTrue(Files.isRegularFile(file()));
        String text = Files.readString(file(), UTF_8);
        assertTrue(text.contains("\"cellCapacity\": 10000"), text);
        assertTrue(text.contains("\n  "), text);
        assertEquals(List.of(file()), listDir());

        ConfigFile.Result again = ConfigFile.load(file());
        assertFalse(again.wroteDefaults());
        assertTrue(again.problems().isEmpty(), again.problems().toString());
        assertDefaults(again.config());
    }

    @Test
    void validFileIsUsed() throws IOException {
        ConfigFile.Result r = loadText("{\"energy\": {\"cellCapacity\": 20000, \"walkPerSecond\": 5}}");
        assertEquals(20_000, r.config().energy.cellCapacity);
        assertEquals(5, r.config().energy.walkPerSecond);
        assertEquals(2, r.config().energy.idlePerSecond);
        assertTrue(r.problems().isEmpty(), r.problems().toString());
        assertFalse(r.wroteDefaults());
    }

    @Test
    void unreadableFileFallsBackToDefaults() throws IOException {
        Files.createDirectory(file());
        ConfigFile.Result r = ConfigFile.load(file());
        assertEquals(1, r.problems().size(), r.problems().toString());
        assertDefaults(r.config());
        assertFalse(r.wroteDefaults());
        assertTrue(Files.isDirectory(file()));
    }

    @Test
    void notJsonFallsBackToDefaults() throws IOException {
        ConfigFile.Result r = loadText(NOT_JSON);
        assertEquals(1, r.problems().size(), r.problems().toString());
        assertDefaults(r.config());
    }

    @Test
    void wrongTypeFallsBackToDefaults() throws IOException {
        ConfigFile.Result r = loadText(WRONG_TYPE);
        assertEquals(1, r.problems().size(), r.problems().toString());
        assertEquals(8, r.config().energy.walkPerSecond);
        assertDefaults(r.config());
    }

    @Test
    void unknownEnumKeyFallsBackToDefaults() throws IOException {
        ConfigFile.Result r = loadText(UNKNOWN_ENUM_KEY);
        assertEquals(1, r.problems().size(), r.problems().toString());
        assertEquals(8, r.config().energy.walkPerSecond);
        assertDefaults(r.config());
    }

    @Test
    void decimalInAnIntFieldFallsBackToDefaults() throws IOException {
        assertWholeFileRefused(loadText(DECIMAL_IN_INT), "0.5");
    }

    @Test
    void integerBeyondIntFallsBackToDefaults() throws IOException {
        // 2^32 + 10000: troncato a 32 bit diventerebbe 10000, un valore valido.
        assertWholeFileRefused(loadText(BEYOND_INT), "4294977296");
    }

    @Test
    void halfADyeRefusesTheWholeFile() throws IOException {
        // la portata scritta accanto torna anche lei al predefinito (design M4 §21.6)
        for (String key : List.of("paintDyesPerRegion", "presetDyesPerRegion")) {
            assertWholeFileRefused(loadText("{\"station\": {\"reachBlocks\": 3.5, \"" + key + "\": 0.5}}"), "0.5");
        }
    }

    /** Un numero che un campo intero non puo' tenere e' un tipo sbagliato: un problema, tutto ai predefiniti. */
    private static void assertWholeFileRefused(ConfigFile.Result r, String written) {
        assertEquals(1, r.problems().size(), r.problems().toString());
        assertTrue(r.problems().get(0).startsWith("does not match the config format"), r.problems().toString());
        assertTrue(r.problems().get(0).contains(written), r.problems().toString());
        assertDefaults(r.config());
        assertFalse(r.wroteDefaults());
    }

    @Test
    void nullSectionFallsBackForThatSectionOnly() throws IOException {
        ConfigFile.Result r = loadText("{\"energy\": null, \"frame\": {\"exitHoldSeconds\": 3}}");
        assertEquals(1, r.problems().size(), r.problems().toString());
        assertTrue(r.problems().get(0).startsWith("energy"), r.problems().toString());
        assertEquals(10_000, r.config().energy.cellCapacity);
        assertEquals(3, r.config().frame.exitHoldSeconds);
    }

    @Test
    void fileWithoutTheStationSectionTakesItsDefaultsSilently() throws IOException {
        // Il file scritto dalla parte 3c: i predefiniti di oggi senza la sezione station, indentati come li scrive
        // ConfigFile.
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        JsonObject tree = gson.toJsonTree(ExoframesConfig.defaults()).getAsJsonObject();
        assertNotNull(tree.remove("station"), "the defaults have no station section");
        Files.writeString(file(), gson.toJson(tree), UTF_8);
        byte[] before = Files.readAllBytes(file());

        ConfigFile.Result r = ConfigFile.load(file());
        assertTrue(r.problems().isEmpty(), r.problems().toString());
        assertEquals(2.0, r.config().station.reachBlocks, 1e-12);
        assertEquals("minecraft:iron_ingot", r.config().station.repairMaterialScrap);
        assertEquals(0.25, r.config().station.repairUnitFraction, 1e-12);
        assertEquals(1, r.config().station.paintDyesPerRegion);
        assertEquals(1, r.config().station.presetDyesPerRegion);
        assertDefaults(r.config());
        assertFalse(r.wroteDefaults());
        assertArrayEquals(before, Files.readAllBytes(file()));
    }

    @Test
    void fileWrittenByPart4aTakesTheNewKeysSilently() throws IOException {
        // Il file scritto dalla parte 4a: i predefiniti di oggi con la sola reachBlocks nella sezione station,
        // indentati come li scrive ConfigFile.
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        JsonObject tree = gson.toJsonTree(ExoframesConfig.defaults()).getAsJsonObject();
        JsonObject station = new JsonObject();
        station.addProperty("reachBlocks", 2.0);
        tree.add("station", station);
        String text = gson.toJson(tree);
        for (String newKey : List.of("repairMaterialScrap", "repairUnitFraction", "paintDyesPerRegion",
                "presetDyesPerRegion", "buildCosts")) {
            assertFalse(text.contains(newKey), newKey + " in " + text);
        }
        Files.writeString(file(), text, UTF_8);
        byte[] before = Files.readAllBytes(file());

        ConfigFile.Result r = ConfigFile.load(file());
        assertTrue(r.problems().isEmpty(), r.problems().toString());
        assertEquals(2.0, r.config().station.reachBlocks, 1e-12);
        assertEquals("minecraft:iron_ingot", r.config().station.repairMaterialScrap);
        assertEquals(0.25, r.config().station.repairUnitFraction, 1e-12);
        assertEquals(1, r.config().station.paintDyesPerRegion);
        assertEquals(1, r.config().station.presetDyesPerRegion);
        assertDefaults(r.config());
        assertFalse(r.wroteDefaults());
        assertArrayEquals(before, Files.readAllBytes(file()));
    }

    @Test
    void fileWrittenByPart4b1TakesTheNewKeysSilently() throws IOException {
        // Il file scritto dalla parte 4b-1, prima del pesante: senza la sezione heavy.
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        ExoframesConfig written = withTheStationChangedByHand();
        JsonObject tree = gson.toJsonTree(written).getAsJsonObject();
        assertNotNull(tree.remove("heavy"), "the defaults have no heavy section");
        assertTakesTheDyeKeysSilently(tree, written);
    }

    @Test
    void fileWrittenByPart4pTakesTheNewKeysSilently() throws IOException {
        // Il file scritto con i moltiplicatori del pesante, anche loro cambiati a mano.
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        ExoframesConfig written = withTheStationChangedByHand();
        written.heavy.protectionMultiplier = 2.5;
        written.heavy.consumptionMultiplier = 2.0;
        written.heavy.speedPenaltyMultiplier = 1.5;
        assertTakesTheDyeKeysSilently(gson.toJsonTree(written).getAsJsonObject(), written);
    }

    /** I predefiniti con le tre chiavi che station aveva gia' cambiate a mano: cosi' si vede se restano. */
    private static ExoframesConfig withTheStationChangedByHand() {
        ExoframesConfig config = ExoframesConfig.defaults();
        config.station.reachBlocks = 3.5;
        config.station.repairMaterialScrap = "minecraft:copper_ingot";
        config.station.repairUnitFraction = 0.5;
        return config;
    }

    /** Toglie dal file la tabella dei costi, che le parti prima dei moduli non scrivevano (design moduli §6). */
    private static void removeTheCostTable(JsonObject tree) {
        assertNotNull(tree.getAsJsonObject("station").remove("buildCosts"), "the defaults have no station.buildCosts");
    }

    /**
     * Toglie dal file le tinte per regione, le due chiavi di station che le parti prima della vernice non scrivevano
     * (design M4 §21.6), e con loro la tabella dei costi, che e' venuta dopo.
     */
    private static void removeTheDyeKeys(JsonObject tree) {
        removeTheCostTable(tree);
        JsonObject station = tree.getAsJsonObject("station");
        assertNotNull(station.remove("paintDyesPerRegion"), "the defaults have no station.paintDyesPerRegion");
        assertNotNull(station.remove("presetDyesPerRegion"), "the defaults have no station.presetDyesPerRegion");
    }

    /** Il file senza le tinte per regione si legge senza una riga: le due chiavi a 1, ogni altra com'e' scritta. */
    private void assertTakesTheDyeKeysSilently(JsonObject tree, ExoframesConfig written) throws IOException {
        removeTheDyeKeys(tree);
        ConfigFile.Result r = assertReadSilently(tree, written);
        assertEquals(1, r.config().station.paintDyesPerRegion);
        assertEquals(1, r.config().station.presetDyesPerRegion);
    }

    /** Il file di una parte prima si legge senza una riga, da' la config {@code written} e non si riscrive. */
    private ConfigFile.Result assertReadSilently(JsonObject tree, ExoframesConfig written) throws IOException {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        Files.writeString(file(), gson.toJson(tree), UTF_8);
        byte[] before = Files.readAllBytes(file());

        ConfigFile.Result r = ConfigFile.load(file());
        assertEquals(List.of(), r.problems());
        assertEquals(gson.toJson(written), gson.toJson(r.config()));
        assertFalse(r.wroteDefaults());
        assertArrayEquals(before, Files.readAllBytes(file()));
        return r;
    }

    @Test
    void freshConfigHasAnEmptyTable() throws IOException {
        // Il file si scrive una volta sola: con i costi dentro, chi ce l'ha terrebbe per sempre quelli vecchi (design
        // moduli §6).
        ConfigFile.Result r = ConfigFile.load(file());
        assertTrue(r.wroteDefaults());
        assertEquals(Map.of(), r.config().station.buildCosts);
        String text = Files.readString(file(), UTF_8);
        assertTrue(text.contains("    \"presetDyesPerRegion\": 1,\n    \"buildCosts\": {}\n  }"), text);

        ConfigFile.Result again = ConfigFile.load(file());
        assertEquals(List.of(), again.problems());
        assertEquals(Map.of(), again.config().station.buildCosts);
    }

    @Test
    void configFromBeforeTakesTheNewKeySilently() throws IOException {
        // Il file scritto dalla parte 4b-2, prima dei moduli, con le tinte per regione cambiate a mano.
        ExoframesConfig written = withTheStationChangedByHand();
        written.station.paintDyesPerRegion = 2;
        written.station.presetDyesPerRegion = 3;
        JsonObject tree = new Gson().toJsonTree(written).getAsJsonObject();
        removeTheCostTable(tree);
        ConfigFile.Result r = assertReadSilently(tree, written);
        assertEquals(Map.of(), r.config().station.buildCosts);
    }

    /** Il file con questa sola tabella dei costi. */
    private ConfigFile.Result loadCosts(String table) throws IOException {
        return loadText("{\"station\": {\"reachBlocks\": 3.5, \"buildCosts\": " + table + "}}");
    }

    @Test
    void costsAreReadFromTheFile() throws IOException {
        ConfigFile.Result r = loadCosts("{\"module_night_vision\": [], \"module_servos\": "
                + "[{\"item\": \"minecraft:stick\", \"count\": 3}, {\"item\": \"minecraft:dirt\", \"count\": 1}]}");
        assertEquals(List.of(), r.problems());
        Map<String, List<ExoframesConfig.CostLine>> costs = r.config().station.buildCosts;
        assertEquals(List.of("module_night_vision", "module_servos"), List.copyOf(costs.keySet()));
        assertEquals(List.of(), costs.get("module_night_vision"));
        assertEquals(List.of("3 minecraft:stick", "1 minecraft:dirt"),
                costs.get("module_servos").stream().map(line -> line.count + " " + line.item).toList());

        // Un materiale senza il suo numero, o una virgola di troppo, toglie la sola voce: il resto del file resta.
        ConfigFile.Result wrong = loadCosts("{\"module_servos\": [{\"item\": \"minecraft:stick\"}], "
                + "\"module_night_vision\": [{\"item\": \"minecraft:dirt\", \"count\": 1},]}");
        assertEquals(List.of("station.buildCosts.module_servos: count 0 of minecraft:stick is invalid (must be between "
                + "1 and 64), using the mod's own cost",
                "station.buildCosts.module_night_vision: a material has no item, using the mod's own cost"),
                wrong.problems());
        assertEquals(Map.of(), wrong.config().station.buildCosts);
        assertEquals(3.5, wrong.config().station.reachBlocks, 1e-12);

        // Un numero con la virgola, o una chiave scritta due volte, riporta ai predefiniti tutto il file.
        assertWholeFileRefused(loadCosts("{\"module_servos\": [{\"item\": \"minecraft:stick\", \"count\": 1.5}]}"),
                "1.5");
        assertWholeFileRefused(loadCosts("{\"module_servos\": [], \"module_servos\": []}"), "module_servos");
    }

    @Test
    void nullStationSectionIsOneProblem() throws IOException {
        ConfigFile.Result r = loadText("{\"station\": null}");
        assertEquals(1, r.problems().size(), r.problems().toString());
        assertTrue(r.problems().get(0).startsWith("station: section missing"), r.problems().toString());
        assertEquals(2.0, r.config().station.reachBlocks, 1e-12);

        // Un campo di testo scritto null: Gson ci mette davvero null (design M4 §19.6), che torna al predefinito.
        ConfigFile.Result nullId = loadText("{\"station\": {\"repairMaterialScrap\": null}}");
        assertEquals(List.of("station.repairMaterialScrap: missing, using default minecraft:iron_ingot"),
                nullId.problems());
        assertEquals("minecraft:iron_ingot", nullId.config().station.repairMaterialScrap);
        assertDefaults(nullId.config());

        // Una chiave intera scritta null: un int non lo puo' tenere e resta il predefinito, senza una riga (§21.6).
        ConfigFile.Result nullDyes =
                loadText("{\"station\": {\"paintDyesPerRegion\": null, \"presetDyesPerRegion\": null}}");
        assertEquals(List.of(), nullDyes.problems());
        assertDefaults(nullDyes.config());
    }

    @Test
    void fileWithoutTheHeavySectionTakesItsDefaultsSilently() throws IOException {
        // Il file scritto prima dei moltiplicatori del pesante (design exoframe pesante §12.4) e della vernice: i
        // predefiniti di oggi senza la sezione heavy e senza le tinte per regione, indentati come li scrive ConfigFile.
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        JsonObject tree = gson.toJsonTree(ExoframesConfig.defaults()).getAsJsonObject();
        assertNotNull(tree.remove("heavy"), "the defaults have no heavy section");
        removeTheDyeKeys(tree);
        Files.writeString(file(), gson.toJson(tree), UTF_8);
        byte[] before = Files.readAllBytes(file());

        ConfigFile.Result r = ConfigFile.load(file());
        assertTrue(r.problems().isEmpty(), r.problems().toString());
        assertEquals(3.0, r.config().heavy.protectionMultiplier, 1e-12);
        assertEquals(3.0, r.config().heavy.consumptionMultiplier, 1e-12);
        assertEquals(3.0, r.config().heavy.speedPenaltyMultiplier, 1e-12);
        assertEquals(1, r.config().station.paintDyesPerRegion);
        assertEquals(1, r.config().station.presetDyesPerRegion);
        assertDefaults(r.config());
        assertFalse(r.wroteDefaults());
        assertArrayEquals(before, Files.readAllBytes(file()));
    }

    @Test
    void nullHeavySectionIsOneProblem() throws IOException {
        ConfigFile.Result r = loadText("{\"heavy\": null}");
        assertEquals(List.of("heavy: section missing, using defaults"), r.problems());
        assertDefaults(r.config());
    }

    @Test
    void missingFieldTakesItsDefault() throws IOException {
        ConfigFile.Result r = loadText("{\"energy\": {\"walkPerSecond\": 5}}");
        assertTrue(r.problems().isEmpty(), r.problems().toString());
        assertEquals(10_000, r.config().energy.cellCapacity);
        assertEquals(2, r.config().energy.idlePerSecond);
    }

    @Test
    void partialMapReportsTheMissingKeys() throws IOException {
        String text = "{\"tiers\": {\"maxDurability\": {\"SCRAP\": 200}}}";
        ConfigFile.Result r = loadText(text);
        ExoframesConfig defaults = ExoframesConfig.defaults();
        assertEquals(200, r.config().tiers.maxDurability.get(Tier.SCRAP));
        for (Tier tier : Tier.values()) {
            if (tier != Tier.SCRAP) {
                int def = defaults.tiers.maxDurability.get(tier);
                assertEquals(def, r.config().tiers.maxDurability.get(tier), tier.name());
                assertTrue(r.problems().contains("tiers.maxDurability." + tier + ": missing, using default " + def),
                        r.problems().toString());
            }
        }
        assertEquals(Tier.values().length - 1, r.problems().size(), r.problems().toString());
        assertEquals(text, Files.readString(file(), UTF_8));
        assertFalse(r.wroteDefaults());
    }

    @Test
    void extraKeysAreIgnored() throws IOException {
        ConfigFile.Result r = loadText("{\"energy\": {\"walkPerSecond\": 5, \"warpDrive\": 9}, \"colour\": \"red\"}");
        assertTrue(r.problems().isEmpty(), r.problems().toString());
        assertEquals(5, r.config().energy.walkPerSecond);
    }

    @Test
    void outOfRangeValuesFallBackOneByOne() throws IOException {
        ConfigFile.Result r = loadText(OUT_OF_RANGE);
        assertEquals(1, r.problems().size(), r.problems().toString());
        assertTrue(r.problems().get(0).startsWith("energy.cellCapacity"), r.problems().toString());
        assertEquals(10_000, r.config().energy.cellCapacity);
        assertEquals(5, r.config().energy.walkPerSecond);
    }

    @Test
    void brokenFileIsNeverRewritten() throws IOException {
        for (String text : List.of(NOT_JSON, WRONG_TYPE, UNKNOWN_ENUM_KEY, OUT_OF_RANGE, DECIMAL_IN_INT, BEYOND_INT)) {
            Files.writeString(file(), text, UTF_8);
            // Un'ora indietro: una riscrittura durante load cambierebbe l'ora anche su un file system a grana grossa.
            FileTime before = FileTime.fromMillis(Files.getLastModifiedTime(file()).toMillis() - 3_600_000L);
            Files.setLastModifiedTime(file(), before);
            byte[] bytes = Files.readAllBytes(file());
            ConfigFile.Result r = ConfigFile.load(file());
            assertFalse(r.problems().isEmpty(), text);
            assertFalse(r.wroteDefaults(), text);
            assertArrayEquals(bytes, Files.readAllBytes(file()), text);
            assertEquals(before, Files.getLastModifiedTime(file()), text);
            assertEquals(List.of(file()), listDir(), text);
        }
    }

    @Test
    void defaultsFileFollowsTheUmask() throws IOException {
        assumeTrue(Files.getFileAttributeView(dir, PosixFileAttributeView.class) != null, "not a POSIX file system");
        ConfigFile.load(file());
        Path reference = dir.resolve("reference.json");
        Files.writeString(reference, "{}", UTF_8);
        assertEquals(Files.getPosixFilePermissions(reference), Files.getPosixFilePermissions(file()));
    }

    @Test
    void writeFailureIsOneProblem() throws IOException {
        Files.writeString(dir.resolve("blocker"), "not a folder", UTF_8);
        ConfigFile.Result r = ConfigFile.load(dir.resolve("blocker").resolve(ConfigFile.FILE_NAME));
        assertFalse(r.wroteDefaults());
        assertEquals(1, r.problems().size(), r.problems().toString());
        assertTrue(r.problems().get(0).contains("could not be written"), r.problems().toString());
        assertDefaults(r.config());
    }
}
