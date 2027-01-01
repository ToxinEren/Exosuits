package com.toxineren.exoframes.core.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.armor.Tier;
import com.toxineren.exoframes.core.config.ExoframesConfig.CostLine;
import com.toxineren.exoframes.core.module.ModuleType;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;
import org.junit.jupiter.api.Test;

class ExoframesConfigTest {

    private static double sharesSum(ExoframesConfig cfg) {
        return cfg.pieces.shares.values().stream().mapToDouble(Double::doubleValue).sum();
    }

    @Test
    void defaultsMatchSpec() {
        ExoframesConfig cfg = ExoframesConfig.defaults();
        assertEquals(10_000, cfg.energy.cellCapacity);
        assertEquals(2, cfg.energy.idlePerSecond);
        assertEquals(8, cfg.energy.walkPerSecond);
        assertEquals(20, cfg.energy.sprintPerSecond);
        assertEquals(15, cfg.energy.jumpCost);
        assertEquals(0.10, cfg.energy.lowThreshold, 1e-9);
        assertEquals(0.30, cfg.energy.emptySpeedMultiplier, 1e-9);
        assertEquals(0.50, cfg.energy.emptyProtectionMultiplier, 1e-9);
        assertEquals(500, cfg.energy.chargerRePerRedstone);
        assertEquals(50, cfg.energy.chargerRePerSecond);
        assertEquals(2, cfg.energy.cellSwapSeconds);
        assertEquals(0.60, cfg.damage.primaryShare, 1e-9);
        assertEquals(0.25, cfg.damage.repairKitFraction, 1e-9);
        assertEquals(1.25, cfg.damage.brokenTorsoConsumptionMultiplier, 1e-9);
        assertEquals(0.15, cfg.damage.brokenLegSpeedPenalty, 1e-9);
        assertEquals(0.30, cfg.pieces.shares.get(PieceSlot.TORSO), 1e-9);
        assertEquals(0.125, cfg.pieces.shares.get(PieceSlot.LEFT_ARM), 1e-9);
        assertEquals(2, cfg.pieces.baseModuleSlots.get(PieceSlot.TORSO));
        assertEquals(1, cfg.pieces.baseModuleSlots.get(PieceSlot.HELMET));
        assertEquals(180, cfg.tiers.maxDurability.get(Tier.SCRAP));
        assertEquals(360, cfg.tiers.maxDurability.get(Tier.INDUSTRIAL));
        assertEquals(520, cfg.tiers.maxDurability.get(Tier.ARMORED));
        assertEquals(650, cfg.tiers.maxDurability.get(Tier.NETHERITE));
        assertEquals(800, cfg.tiers.maxDurability.get(Tier.PROTOTYPE));
        assertEquals(1.733, cfg.tiers.protectionMultiplier.get(Tier.ARMORED), 1e-9);
        assertEquals(60, cfg.modules.costPerSecond.get(ModuleType.JETPACK));
        assertEquals(200, cfg.modules.costPerUse.get(ModuleType.SHOCKWAVE));
        assertEquals(10, cfg.modules.costPerUse.get(ModuleType.HYDRAULIC_BLADE));
        assertEquals(4, cfg.modules.jetpackMaxSeconds);
        assertEquals(6, cfg.modules.shockwaveMinFallBlocks);
        assertEquals(0.20, cfg.modules.servosSpeedBonus, 1e-9);
        assertEquals(6, cfg.modules.bladeBonusDamage);
        assertEquals(0.15, cfg.frame.baseSpeedPenalty, 1e-9);
        assertEquals(0.5, cfg.frame.knockbackResistance, 1e-9);
        assertEquals(1, cfg.frame.exitHoldSeconds);
        assertTrue(cfg.world.ruinedVillage);
        assertTrue(cfg.world.buriedLab);
        assertTrue(cfg.world.armoredIllager);
        assertTrue(cfg.world.chestLoot);
        assertTrue(cfg.server.ownerOnlyFrames);
        assertEquals(2.0, cfg.station.reachBlocks, 1e-9);
        assertEquals("minecraft:iron_ingot", cfg.station.repairMaterialScrap);
        assertEquals(0.25, cfg.station.repairUnitFraction, 1e-9);
        assertEquals(1, cfg.station.paintDyesPerRegion);
        assertEquals(1, cfg.station.presetDyesPerRegion);
        assertEquals(Map.of(), cfg.station.buildCosts);
        assertEquals(3.0, cfg.heavy.protectionMultiplier, 1e-9);
        assertEquals(3.0, cfg.heavy.consumptionMultiplier, 1e-9);
        assertEquals(3.0, cfg.heavy.speedPenaltyMultiplier, 1e-9);
    }

    @Test
    void stationReachBlocksStaysBetweenHalfAndEight() {
        assertEquals(0.5, ConfigValidation.MIN_REACH_BLOCKS, 1e-12);
        assertEquals(8.0, ConfigValidation.MAX_REACH_BLOCKS, 1e-12);

        for (double kept : new double[] {0.5, 8.0}) {
            ExoframesConfig cfg = ExoframesConfig.defaults();
            cfg.station.reachBlocks = kept;
            ConfigValidation.ValidationResult result = ConfigValidation.validate(cfg);
            assertTrue(result.problems().isEmpty(), kept + " " + result.problems());
            assertEquals(kept, result.normalized().station.reachBlocks, 1e-12);
        }

        for (double invalid : new double[] {0.49, 8.01, Double.NaN, Double.POSITIVE_INFINITY,
                Double.NEGATIVE_INFINITY}) {
            ExoframesConfig cfg = ExoframesConfig.defaults();
            cfg.station.reachBlocks = invalid;
            ConfigValidation.ValidationResult result = ConfigValidation.validate(cfg);
            assertEquals(2.0, result.normalized().station.reachBlocks, 1e-12, String.valueOf(invalid));
            assertEquals(List.of("station.reachBlocks: " + invalid
                    + " is invalid (must be between 0.5 and 8.0), using default 2.0"), result.problems());
        }
        ExoframesConfig small = ExoframesConfig.defaults();
        small.station.reachBlocks = 0.49;
        assertEquals(List.of("station.reachBlocks: 0.49 is invalid (must be between 0.5 and 8.0), using default 2.0"),
                ConfigValidation.validate(small).problems());

        ExoframesConfig missing = ExoframesConfig.defaults();
        missing.station = null;
        ConfigValidation.ValidationResult result = ConfigValidation.validate(missing);
        assertEquals(2.0, result.normalized().station.reachBlocks, 1e-12);
        assertEquals(List.of("station: section missing, using defaults"), result.problems());
    }

    /** Un id di {@code length} caratteri nella forma giusta: lo spazio {@code some_mod} e un percorso di sole a. */
    private static String itemIdOfLength(int length) {
        String namespace = "some_mod:";
        return namespace + "a".repeat(length - namespace.length());
    }

    @Test
    void repairMaterialScrapKeepsAnItemId() {
        assertEquals(94, ConfigValidation.MAX_ITEM_ID_LENGTH);
        String longest = itemIdOfLength(ConfigValidation.MAX_ITEM_ID_LENGTH);
        assertEquals(94, longest.length());

        for (String kept : List.of("minecraft:iron_ingot", "minecraft:copper_ingot", "some_mod:sub/path.item-2",
                longest)) {
            ExoframesConfig cfg = ExoframesConfig.defaults();
            cfg.station.repairMaterialScrap = kept;
            ConfigValidation.ValidationResult result = ConfigValidation.validate(cfg);
            assertTrue(result.problems().isEmpty(), kept + " " + result.problems());
            assertEquals(kept, result.normalized().station.repairMaterialScrap);
        }
    }

    @Test
    void repairMaterialScrapRefusesABadId() {
        String tooLong = itemIdOfLength(ConfigValidation.MAX_ITEM_ID_LENGTH + 1);
        assertEquals(95, tooLong.length());

        for (String invalid : List.of("iron_ingot", "Minecraft:Iron", "minecraft:iron ingot", "minecraft:ferro_\u00e8",
                "", tooLong)) {
            ExoframesConfig cfg = ExoframesConfig.defaults();
            cfg.station.repairMaterialScrap = invalid;
            ConfigValidation.ValidationResult result = ConfigValidation.validate(cfg);
            assertEquals("minecraft:iron_ingot", result.normalized().station.repairMaterialScrap, invalid);
            assertEquals(List.of("station.repairMaterialScrap: " + invalid + " is invalid (must be namespace:path,"
                    + " at most 94 characters), using default minecraft:iron_ingot"), result.problems(), invalid);
        }
    }

    @Test
    void nullRepairMaterialScrapFallsBackWithAProblem() {
        ExoframesConfig cfg = ExoframesConfig.defaults();
        cfg.station.repairMaterialScrap = null;
        ConfigValidation.ValidationResult result = ConfigValidation.validate(cfg);
        assertEquals("minecraft:iron_ingot", result.normalized().station.repairMaterialScrap);
        assertEquals(List.of("station.repairMaterialScrap: missing, using default minecraft:iron_ingot"),
                result.problems());
    }

    @Test
    void repairUnitFractionStaysAboveZeroAndAtMostOne() {
        for (double kept : new double[] {1.0, 0.001}) {
            ExoframesConfig cfg = ExoframesConfig.defaults();
            cfg.station.repairUnitFraction = kept;
            ConfigValidation.ValidationResult result = ConfigValidation.validate(cfg);
            assertTrue(result.problems().isEmpty(), kept + " " + result.problems());
            assertEquals(kept, result.normalized().station.repairUnitFraction, 1e-12);
        }

        for (double invalid : new double[] {0.0, -0.5, Double.NaN, Double.POSITIVE_INFINITY}) {
            ExoframesConfig cfg = ExoframesConfig.defaults();
            cfg.station.repairUnitFraction = invalid;
            ConfigValidation.ValidationResult result = ConfigValidation.validate(cfg);
            assertEquals(0.25, result.normalized().station.repairUnitFraction, 1e-12, String.valueOf(invalid));
            assertEquals(List.of("station.repairUnitFraction: " + invalid
                    + " is invalid (must be > 0), using default 0.25"), result.problems());
        }

        ExoframesConfig over = ExoframesConfig.defaults();
        over.station.repairUnitFraction = 1.0001;
        ConfigValidation.ValidationResult result = ConfigValidation.validate(over);
        assertEquals(0.25, result.normalized().station.repairUnitFraction, 1e-12);
        assertEquals(List.of("station.repairUnitFraction: 1.0001 is invalid (must be <= 1.0), using default 0.25"),
                result.problems());
    }

    /** Le due chiavi con le tinte per una regione che cambia (design M4 §21.6). */
    private static final Bounded PAINT_DYES = intField("station.paintDyesPerRegion",
            (cfg, value) -> cfg.station.paintDyesPerRegion = value, cfg -> cfg.station.paintDyesPerRegion, 64);
    private static final Bounded PRESET_DYES = intField("station.presetDyesPerRegion",
            (cfg, value) -> cfg.station.presetDyesPerRegion = value, cfg -> cfg.station.presetDyesPerRegion, 64);

    /** L'esito della convalida di una config predefinita con questa sola chiave cambiata. */
    private static ConfigValidation.ValidationResult validated(Bounded key, double value) {
        ExoframesConfig cfg = ExoframesConfig.defaults();
        key.set().accept(cfg, value);
        return ConfigValidation.validate(cfg);
    }

    /**
     * Da 0, gratis per tutti, a 64. Ogni limite si prova su ognuna delle due chiavi: la convalida costruisce una config
     * nuova, e una chiave che non copia varrebbe sempre 1, in silenzio.
     */
    @Test
    void dyesPerRegionStayBetweenZeroAndSixtyFour() {
        assertEquals(64, ConfigValidation.MAX_DYES_PER_REGION);
        for (Bounded key : List.of(PAINT_DYES, PRESET_DYES)) {
            Bounded other = key == PAINT_DYES ? PRESET_DYES : PAINT_DYES;
            for (double kept : new double[] {0, 64}) {
                ConfigValidation.ValidationResult result = validated(key, kept);
                assertEquals(List.of(), result.problems(), key.field() + " " + kept);
                assertEquals(kept, key.get().apply(result.normalized()), key.field());
                assertEquals(1, other.get().apply(result.normalized()), other.field() + ", not written");
            }

            ConfigValidation.ValidationResult below = validated(key, -1);
            assertEquals(1, key.get().apply(below.normalized()), key.field() + " -1");
            assertEquals(List.of(key.field() + ": -1 is invalid (must be >= 0), using default 1"), below.problems());

            ConfigValidation.ValidationResult above = validated(key, 65);
            assertEquals(1, key.get().apply(above.normalized()), key.field() + " 65");
            assertEquals(List.of(key.field() + ": 65 is invalid (must be <= 64), using default 1"), above.problems());
        }
    }

    @Test
    void aWrongKeyLeavesTheOther() {
        for (Bounded wrong : List.of(PAINT_DYES, PRESET_DYES)) {
            Bounded good = wrong == PAINT_DYES ? PRESET_DYES : PAINT_DYES;
            ExoframesConfig cfg = ExoframesConfig.defaults();
            cfg.station.repairUnitFraction = 0.5;
            wrong.set().accept(cfg, 65.0);
            good.set().accept(cfg, 7.0);

            ConfigValidation.ValidationResult result = ConfigValidation.validate(cfg);
            assertEquals(1, wrong.get().apply(result.normalized()), wrong.field());
            assertEquals(7, good.get().apply(result.normalized()), good.field());
            assertEquals(0.5, result.normalized().station.repairUnitFraction, 1e-12);
            assertEquals(List.of(wrong.field() + ": 65 is invalid (must be <= 64), using default 1"),
                    result.problems());
        }
    }

    /** L'esito della convalida di una config predefinita con questa sola voce nella tabella dei costi. */
    private static ConfigValidation.ValidationResult withCost(String key, List<CostLine> lines) {
        ExoframesConfig cfg = ExoframesConfig.defaults();
        cfg.station.buildCosts.put(key, lines);
        return ConfigValidation.validate(cfg);
    }

    /** I materiali che la voce ha nella config normalizzata, scritti "quanti id", nel loro ordine. */
    private static List<String> materials(ConfigValidation.ValidationResult result, String key) {
        return result.normalized().station.buildCosts.get(key).stream().map(line -> line.count + " " + line.item)
                .toList();
    }

    /** La voce di un modulo con quei materiali si toglie dalla tabella, intera e con questo avviso solo. */
    private static void assertCostRefused(String problem, CostLine... lines) {
        ConfigValidation.ValidationResult result = withCost("module_servos", Arrays.asList(lines));
        assertEquals(List.of("station.buildCosts.module_servos: " + problem + ", using the mod's own cost"),
                result.problems());
        assertEquals(Map.of(), result.normalized().station.buildCosts, problem);
    }

    /**
     * La tabella dei costi (design moduli §6): una voce passa intera, o intera si toglie, cioe' vale il costo della
     * mod, con un avviso solo; la lista vuota resta, e vuol dire gratis; una chiave sconosciuta si salta con il suo
     * avviso.
     */
    @Test
    void costLinesAreChecked() {
        String longest = itemIdOfLength(ConfigValidation.MAX_ITEM_ID_LENGTH);
        List<CostLine> four = List.of(new CostLine("minecraft:iron_ingot", 1),
                new CostLine("some_mod:sub/path.item-2", 64), new CostLine(longest, 2),
                new CostLine("minecraft:redstone", 3));
        ConfigValidation.ValidationResult good = withCost("module_servos", four);
        four.get(0).count = 50;
        assertEquals(List.of(), good.problems());
        assertEquals(List.of("module_servos"), List.copyOf(good.normalized().station.buildCosts.keySet()));
        assertEquals(List.of("1 minecraft:iron_ingot", "64 some_mod:sub/path.item-2", "2 " + longest,
                "3 minecraft:redstone"), materials(good, "module_servos"), "a copy of the lines, in order");

        ConfigValidation.ValidationResult free = withCost("module_servos", List.of());
        assertEquals(List.of(), free.problems());
        assertEquals(Map.of("module_servos", List.of()), free.normalized().station.buildCosts, "an empty list stays");

        CostLine iron = new CostLine("minecraft:iron_ingot", 4);
        CostLine stick = new CostLine("minecraft:stick", 1);
        assertCostRefused("5 materials are too many (must be at most 4)", iron, stick,
                new CostLine("minecraft:stone", 1), new CostLine("minecraft:dirt", 1),
                new CostLine("minecraft:clay", 1));
        assertCostRefused("count 0 of minecraft:dirt is invalid (must be between 1 and 64)", iron,
                new CostLine("minecraft:dirt", 0));
        assertCostRefused("count 65 of minecraft:dirt is invalid (must be between 1 and 64)",
                new CostLine("minecraft:dirt", 65), iron);
        assertCostRefused("Minecraft:Dirt is invalid (must be namespace:path, at most 94 characters)", iron,
                new CostLine("Minecraft:Dirt", 1));
        String tooLong = itemIdOfLength(ConfigValidation.MAX_ITEM_ID_LENGTH + 1);
        assertCostRefused(tooLong + " is invalid (must be namespace:path, at most 94 characters)",
                new CostLine(tooLong, 1));
        assertCostRefused("minecraft:iron_ingot is listed twice", iron, stick,
                new CostLine("minecraft:iron_ingot", 1));
        assertCostRefused("a material has no item", iron, new CostLine(null, 1));
        assertCostRefused("a material has no item", iron, null);
        // di tanti difetti si dice il primo
        assertCostRefused("dirt is invalid (must be namespace:path, at most 94 characters)", new CostLine("dirt", 0),
                new CostLine("minecraft:stone", 65), iron, iron);

        ExoframesConfig cfg = ExoframesConfig.defaults();
        cfg.station.buildCosts.put("module_servo", List.of(iron));
        cfg.station.buildCosts.put("module_servos", null);
        cfg.station.buildCosts.put("module_hydraulic_blade", List.of(iron, iron));
        cfg.station.buildCosts.put("module_night_vision", List.of(stick, iron));
        cfg.station.paintDyesPerRegion = 7;
        ConfigValidation.ValidationResult mixed = ConfigValidation.validate(cfg);
        assertEquals(List.of("station.buildCosts.module_servo: unknown entry, ignored",
                "station.buildCosts.module_servos: missing, using the mod's own cost",
                "station.buildCosts.module_hydraulic_blade: minecraft:iron_ingot is listed twice, using the mod's own "
                        + "cost"), mixed.problems());
        assertEquals(List.of("module_night_vision"), List.copyOf(mixed.normalized().station.buildCosts.keySet()));
        assertEquals(List.of("1 minecraft:stick", "4 minecraft:iron_ingot"), materials(mixed, "module_night_vision"));
        assertEquals(7, mixed.normalized().station.paintDyesPerRegion, "the other keys stay");

        cfg.station.buildCosts = null;
        ConfigValidation.ValidationResult none = ConfigValidation.validate(cfg);
        assertEquals(List.of("station.buildCosts: missing, using defaults"), none.problems());
        assertEquals(Map.of(), none.normalized().station.buildCosts);
    }

    @Test
    void sharesSumToOne() {
        ExoframesConfig cfg = ExoframesConfig.defaults();
        assertEquals(PieceSlot.values().length, cfg.pieces.shares.size());
        assertEquals(1.0, sharesSum(cfg), 1e-9);
    }

    @Test
    void validateNormalizesShares() {
        ExoframesConfig cfg = ExoframesConfig.defaults();
        for (PieceSlot slot : PieceSlot.values()) {
            cfg.pieces.shares.put(slot, 0.5);
        }
        ConfigValidation.ValidationResult result = ConfigValidation.validate(cfg);
        for (PieceSlot slot : PieceSlot.values()) {
            assertEquals(1.0 / 6.0, result.normalized().pieces.shares.get(slot), 1e-9, slot.name());
        }
        assertEquals(1.0, sharesSum(result.normalized()), 1e-9);
        assertEquals(1, result.problems().size(), result.problems().toString());
        assertTrue(result.problems().get(0).contains("pieces.shares"), result.problems().toString());
        // L'input non viene modificato.
        assertEquals(0.5, cfg.pieces.shares.get(PieceSlot.TORSO), 1e-9);
        assertNotSame(cfg, result.normalized());
    }

    @Test
    void validateClampsThresholds() {
        ExoframesConfig cfg = ExoframesConfig.defaults();
        cfg.energy.lowThreshold = 1.5;
        cfg.energy.emptySpeedMultiplier = -0.2;
        cfg.damage.primaryShare = 2.0;
        ConfigValidation.ValidationResult result = ConfigValidation.validate(cfg);
        assertEquals(1.0, result.normalized().energy.lowThreshold, 1e-9);
        assertEquals(0.0, result.normalized().energy.emptySpeedMultiplier, 1e-9);
        assertEquals(1.0, result.normalized().damage.primaryShare, 1e-9);
        assertEquals(3, result.problems().size(), result.problems().toString());
        assertTrue(result.problems().stream().anyMatch(p -> p.contains("energy.lowThreshold")));
        assertTrue(result.problems().stream().anyMatch(p -> p.contains("energy.emptySpeedMultiplier")));
        assertTrue(result.problems().stream().anyMatch(p -> p.contains("damage.primaryShare")));
        assertEquals(1.5, cfg.energy.lowThreshold, 1e-9);
    }

    @Test
    void validateReplacesNegativeCapacity() {
        ExoframesConfig cfg = ExoframesConfig.defaults();
        cfg.energy.cellCapacity = -5;
        cfg.tiers.maxDurability.put(Tier.ARMORED, 0);
        cfg.modules.costPerSecond.put(ModuleType.DRILL, -1);
        ConfigValidation.ValidationResult result = ConfigValidation.validate(cfg);
        assertEquals(10_000, result.normalized().energy.cellCapacity);
        assertEquals(520, result.normalized().tiers.maxDurability.get(Tier.ARMORED));
        assertEquals(25, result.normalized().modules.costPerSecond.get(ModuleType.DRILL));
        assertEquals(3, result.problems().size(), result.problems().toString());
        assertTrue(result.problems().stream().anyMatch(p -> p.contains("energy.cellCapacity")));
        assertEquals(-5, cfg.energy.cellCapacity);
    }

    @Test
    void validatedDefaultsHaveNoProblems() {
        ExoframesConfig cfg = ExoframesConfig.defaults();
        ConfigValidation.ValidationResult result = ConfigValidation.validate(cfg);
        assertTrue(result.problems().isEmpty(), result.problems().toString());
        assertNotSame(cfg, result.normalized());
        assertEquals(10_000, result.normalized().energy.cellCapacity);
        assertEquals(1.0, sharesSum(result.normalized()), 1e-9);
        assertFalse(result.normalized().pieces.shares.isEmpty());
    }

    @Test
    void validateAcceptsZeroRatesAndCosts() {
        ExoframesConfig cfg = ExoframesConfig.defaults();
        cfg.energy.idlePerSecond = 0;
        cfg.energy.walkPerSecond = 0;
        cfg.energy.sprintPerSecond = 0;
        cfg.energy.jumpCost = 0;
        cfg.modules.costPerSecond.put(ModuleType.REBREATHER, 0);
        cfg.modules.costPerUse.put(ModuleType.SHOCKWAVE, 0);
        ConfigValidation.ValidationResult result = ConfigValidation.validate(cfg);
        assertTrue(result.problems().isEmpty(), result.problems().toString());
        assertEquals(0, result.normalized().energy.idlePerSecond);
        assertEquals(0, result.normalized().energy.walkPerSecond);
        assertEquals(0, result.normalized().energy.sprintPerSecond);
        assertEquals(0, result.normalized().energy.jumpCost);
        assertEquals(0, result.normalized().modules.costPerSecond.get(ModuleType.REBREATHER));
        assertEquals(0, result.normalized().modules.costPerUse.get(ModuleType.SHOCKWAVE));
    }

    @Test
    void validateKeepsCapacityDurabilityAndChargerStrictlyPositive() {
        ExoframesConfig cfg = ExoframesConfig.defaults();
        cfg.energy.cellCapacity = 0;
        cfg.energy.chargerRePerRedstone = 0;
        cfg.tiers.maxDurability.put(Tier.SCRAP, 0);
        cfg.energy.idlePerSecond = -1;
        ConfigValidation.ValidationResult result = ConfigValidation.validate(cfg);
        assertEquals(10_000, result.normalized().energy.cellCapacity);
        assertEquals(500, result.normalized().energy.chargerRePerRedstone);
        assertEquals(180, result.normalized().tiers.maxDurability.get(Tier.SCRAP));
        assertEquals(2, result.normalized().energy.idlePerSecond);
        assertEquals(4, result.problems().size(), result.problems().toString());
        assertTrue(result.problems().stream().anyMatch(p -> p.contains("energy.cellCapacity")));
        assertTrue(result.problems().stream().anyMatch(p -> p.contains("energy.chargerRePerRedstone")));
        assertTrue(result.problems().stream().anyMatch(p -> p.contains("tiers.maxDurability.SCRAP")));
        assertTrue(result.problems().stream().anyMatch(p -> p.contains("energy.idlePerSecond")));
    }

    @Test
    void upperBoundsFallBackToDefaults() {
        assertEquals(1_000_000, ConfigValidation.MAX_CELL_CAPACITY);
        assertEquals(100_000, ConfigValidation.MAX_RATE);
        assertEquals(1_000_000, ConfigValidation.MAX_RE_PER_REDSTONE);
        assertEquals(30, ConfigValidation.MAX_HOLD_SECONDS);
        assertEquals(10.0, ConfigValidation.MAX_MULTIPLIER, 1e-12);

        ExoframesConfig over = ExoframesConfig.defaults();
        over.energy.cellCapacity = ConfigValidation.MAX_CELL_CAPACITY + 1;
        over.energy.walkPerSecond = ConfigValidation.MAX_RATE + 1;
        over.energy.chargerRePerRedstone = ConfigValidation.MAX_RE_PER_REDSTONE + 1;
        over.frame.exitHoldSeconds = ConfigValidation.MAX_HOLD_SECONDS + 1;
        over.damage.brokenTorsoConsumptionMultiplier = ConfigValidation.MAX_MULTIPLIER + 0.5;
        ConfigValidation.ValidationResult result = ConfigValidation.validate(over);
        assertEquals(10_000, result.normalized().energy.cellCapacity);
        assertEquals(8, result.normalized().energy.walkPerSecond);
        assertEquals(500, result.normalized().energy.chargerRePerRedstone);
        assertEquals(1, result.normalized().frame.exitHoldSeconds);
        assertEquals(1.25, result.normalized().damage.brokenTorsoConsumptionMultiplier, 1e-12);
        assertEquals(5, result.problems().size(), result.problems().toString());
        for (String field : new String[] {"energy.cellCapacity", "energy.walkPerSecond", "energy.chargerRePerRedstone",
                "frame.exitHoldSeconds", "damage.brokenTorsoConsumptionMultiplier"}) {
            assertTrue(result.problems().stream().anyMatch(p -> p.startsWith(field)),
                    field + " " + result.problems());
        }

        ExoframesConfig atLimit = ExoframesConfig.defaults();
        atLimit.energy.cellCapacity = ConfigValidation.MAX_CELL_CAPACITY;
        atLimit.energy.walkPerSecond = ConfigValidation.MAX_RATE;
        atLimit.energy.chargerRePerRedstone = ConfigValidation.MAX_RE_PER_REDSTONE;
        atLimit.frame.exitHoldSeconds = ConfigValidation.MAX_HOLD_SECONDS;
        atLimit.damage.brokenTorsoConsumptionMultiplier = ConfigValidation.MAX_MULTIPLIER;
        ConfigValidation.ValidationResult kept = ConfigValidation.validate(atLimit);
        assertTrue(kept.problems().isEmpty(), kept.problems().toString());
        assertEquals(ConfigValidation.MAX_CELL_CAPACITY, kept.normalized().energy.cellCapacity);
        assertEquals(ConfigValidation.MAX_RATE, kept.normalized().energy.walkPerSecond);
        assertEquals(ConfigValidation.MAX_RE_PER_REDSTONE, kept.normalized().energy.chargerRePerRedstone);
        assertEquals(ConfigValidation.MAX_HOLD_SECONDS, kept.normalized().frame.exitHoldSeconds);
        assertEquals(ConfigValidation.MAX_MULTIPLIER, kept.normalized().damage.brokenTorsoConsumptionMultiplier, 1e-12);
    }

    /** Un campo con limite superiore: come scriverlo nella config e come rileggerlo da quella normalizzata. */
    private record Bounded(String field, BiConsumer<ExoframesConfig, Double> set, Function<ExoframesConfig, Double> get,
            double max, double over) {
    }

    private static Bounded intField(String field, BiConsumer<ExoframesConfig, Integer> set,
            Function<ExoframesConfig, Integer> get, int max) {
        return new Bounded(field, (cfg, v) -> set.accept(cfg, v.intValue()), cfg -> get.apply(cfg).doubleValue(),
                max, max + 1);
    }

    @Test
    void otherUpperBoundsFallBackToDefaults() {
        int rate = ConfigValidation.MAX_RATE;
        List<Bounded> fields = List.of(
                intField("energy.idlePerSecond", (c, v) -> c.energy.idlePerSecond = v, c -> c.energy.idlePerSecond,
                        rate),
                intField("energy.sprintPerSecond", (c, v) -> c.energy.sprintPerSecond = v,
                        c -> c.energy.sprintPerSecond, rate),
                intField("energy.jumpCost", (c, v) -> c.energy.jumpCost = v, c -> c.energy.jumpCost, rate),
                intField("energy.cellSwapSeconds", (c, v) -> c.energy.cellSwapSeconds = v,
                        c -> c.energy.cellSwapSeconds, ConfigValidation.MAX_HOLD_SECONDS),
                intField("modules.costPerSecond.JETPACK", (c, v) -> c.modules.costPerSecond.put(ModuleType.JETPACK, v),
                        c -> c.modules.costPerSecond.get(ModuleType.JETPACK), rate),
                intField("modules.costPerUse.SHOCKWAVE", (c, v) -> c.modules.costPerUse.put(ModuleType.SHOCKWAVE, v),
                        c -> c.modules.costPerUse.get(ModuleType.SHOCKWAVE), rate),
                new Bounded("tiers.protectionMultiplier.ARMORED",
                        (c, v) -> c.tiers.protectionMultiplier.put(Tier.ARMORED, v),
                        c -> c.tiers.protectionMultiplier.get(Tier.ARMORED),
                        ConfigValidation.MAX_MULTIPLIER, ConfigValidation.MAX_MULTIPLIER + 0.5));
        for (Bounded f : fields) {
            double def = f.get().apply(ExoframesConfig.defaults());
            boolean isInt = !f.field().startsWith("tiers.");
            String shown = isInt ? String.valueOf((long) f.over()) : String.valueOf(f.over());
            String max = isInt ? String.valueOf((long) f.max()) : String.valueOf(f.max());
            String defShown = isInt ? String.valueOf((long) def) : String.valueOf(def);

            ExoframesConfig over = ExoframesConfig.defaults();
            f.set().accept(over, f.over());
            ConfigValidation.ValidationResult result = ConfigValidation.validate(over);
            assertEquals(def, f.get().apply(result.normalized()), 1e-12, f.field());
            assertEquals(List.of(f.field() + ": " + shown + " is invalid (must be <= " + max + "), using default "
                    + defShown), result.problems(), f.field());

            ExoframesConfig atLimit = ExoframesConfig.defaults();
            f.set().accept(atLimit, f.max());
            ConfigValidation.ValidationResult kept = ConfigValidation.validate(atLimit);
            assertTrue(kept.problems().isEmpty(), f.field() + " " + kept.problems());
            assertEquals(f.max(), f.get().apply(kept.normalized()), 1e-12, f.field());
        }
    }

    /** I tre moltiplicatori del pesante, ciascuno per conto suo (design exoframe pesante §12.4). */
    @Test
    void heavyMultipliersStayAboveZeroAndAtMostTen() {
        List<Bounded> fields = List.of(
                new Bounded("heavy.protectionMultiplier", (c, v) -> c.heavy.protectionMultiplier = v,
                        c -> c.heavy.protectionMultiplier, 10.0, 10.5),
                new Bounded("heavy.consumptionMultiplier", (c, v) -> c.heavy.consumptionMultiplier = v,
                        c -> c.heavy.consumptionMultiplier, 10.0, 10.5),
                new Bounded("heavy.speedPenaltyMultiplier", (c, v) -> c.heavy.speedPenaltyMultiplier = v,
                        c -> c.heavy.speedPenaltyMultiplier, 10.0, 10.5));
        for (Bounded f : fields) {
            for (double kept : new double[] {0.001, 1.0, f.max()}) {
                ExoframesConfig cfg = ExoframesConfig.defaults();
                f.set().accept(cfg, kept);
                ConfigValidation.ValidationResult result = ConfigValidation.validate(cfg);
                assertTrue(result.problems().isEmpty(), f.field() + " " + kept + " " + result.problems());
                assertEquals(kept, f.get().apply(result.normalized()), 1e-12, f.field());
            }

            for (double invalid : new double[] {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY, f.over()}) {
                ExoframesConfig cfg = ExoframesConfig.defaults();
                f.set().accept(cfg, invalid);
                ConfigValidation.ValidationResult result = ConfigValidation.validate(cfg);
                assertEquals(3.0, f.get().apply(result.normalized()), 1e-12, f.field() + " " + invalid);
                assertEquals(List.of(f.field() + ": " + invalid + " is invalid (must be "
                        + (invalid == f.over() ? "<= 10.0" : "> 0") + "), using default 3.0"), result.problems());
            }
        }
    }

    @Test
    void chargerRePerSecondDefaultsToFifty() {
        assertEquals(50, ExoframesConfig.defaults().energy.chargerRePerSecond);
        int[][] cases = {{0, 50, 1}, {ConfigValidation.MAX_RATE + 1, 50, 1}, {70, 70, 0}};
        for (int[] c : cases) {
            ExoframesConfig cfg = ExoframesConfig.defaults();
            cfg.energy.chargerRePerSecond = c[0];
            ConfigValidation.ValidationResult result = ConfigValidation.validate(cfg);
            assertEquals(c[1], result.normalized().energy.chargerRePerSecond, "input " + c[0]);
            assertEquals(c[2], result.problems().size(), "input " + c[0] + " " + result.problems());
            if (c[2] == 1) {
                assertTrue(result.problems().get(0).startsWith("energy.chargerRePerSecond"),
                        result.problems().toString());
            }
        }
    }

    @Test
    void overflowingSharesRestoreDefaults() {
        ExoframesConfig cfg = ExoframesConfig.defaults();
        for (PieceSlot slot : PieceSlot.values()) {
            cfg.pieces.shares.put(slot, Double.MAX_VALUE); // finite ciascuna, somma +inf
        }
        assertDefaultSharesRestored(ConfigValidation.validate(cfg));
    }

    @Test
    void allZeroSharesRestoreDefaults() {
        ExoframesConfig cfg = ExoframesConfig.defaults();
        for (PieceSlot slot : PieceSlot.values()) {
            cfg.pieces.shares.put(slot, 0.0);
        }
        assertDefaultSharesRestored(ConfigValidation.validate(cfg));
    }

    private static void assertDefaultSharesRestored(ConfigValidation.ValidationResult result) {
        for (PieceSlot slot : PieceSlot.values()) {
            assertEquals(slot.protectionShare(), result.normalized().pieces.shares.get(slot), 1e-12, slot.name());
        }
        assertEquals(1.0, sharesSum(result.normalized()), 1e-9);
        assertEquals(1, result.problems().size(), result.problems().toString());
        assertTrue(result.problems().get(0).startsWith("pieces.shares"), result.problems().toString());
    }
}
