package com.toxineren.exoframes.core.station;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.toxineren.exoframes.core.module.ModuleType;
import com.toxineren.exoframes.core.station.BuildCost.Line;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/**
 * Quanto costa cio' che si costruisce alla stazione (design moduli §6): i costi della mod, scritti qui una seconda
 * volta, a mano, con le loro chiavi nella config, e i limiti di un costo qualunque.
 */
class BuildCostTest {

    @Test
    void standardCostsAreTheOnesOfTheDesign() {
        Map<String, BuildCost> design = new LinkedHashMap<>();
        design.put("module_servos", new BuildCost(List.of(new Line("minecraft:iron_ingot", 4),
                new Line("minecraft:copper_ingot", 4), new Line("minecraft:piston", 2),
                new Line("minecraft:redstone", 4))));
        design.put("module_night_vision", new BuildCost(List.of(new Line("minecraft:iron_ingot", 6),
                new Line("minecraft:copper_ingot", 4), new Line("minecraft:spyglass", 1),
                new Line("minecraft:glowstone_dust", 4))));
        design.put("module_hydraulic_blade", new BuildCost(List.of(new Line("minecraft:iron_ingot", 12),
                new Line("minecraft:copper_ingot", 4), new Line("minecraft:piston", 2),
                new Line("minecraft:diamond", 3))));

        assertEquals(List.copyOf(design.keySet()), List.copyOf(BuildCosts.keys()), "the keys, in order");
        design.forEach((key, cost) -> assertEquals(Optional.of(cost), BuildCosts.standard(key), key));
        assertEquals("module_servos", BuildCosts.keyOf(ModuleType.SERVOS));
        assertEquals("module_night_vision", BuildCosts.keyOf(ModuleType.NIGHT_VISION));
        assertEquals("module_hydraulic_blade", BuildCosts.keyOf(ModuleType.HYDRAULIC_BLADE));
        for (ModuleType type : ModuleType.values()) {
            String key = BuildCosts.keyOf(type);
            assertEquals(Optional.ofNullable(design.get(key)), BuildCosts.standard(key), "three have a cost: " + key);
        }
        assertThrows(UnsupportedOperationException.class, () -> BuildCosts.keys().clear());
    }

    @Test
    void aCostHasAtMostFourDifferentMaterialsFromOneToSixtyFour() {
        assertEquals(4, BuildCost.MAX_LINES);
        assertEquals(64, BuildCost.MAX_COUNT);
        List<Line> lines = new ArrayList<>(List.of(new Line("minecraft:iron_ingot", 1),
                new Line("minecraft:copper_ingot", 64), new Line("minecraft:piston", 2),
                new Line("minecraft:redstone", 4)));
        List<Line> four = List.copyOf(lines);
        BuildCost cost = new BuildCost(lines);
        lines.add(new Line("minecraft:diamond", 3));
        assertEquals(four, cost.lines(), "a copy of the lines");
        assertEquals(List.of(), new BuildCost(List.of()).lines(), "no line, free");

        assertThrows(IllegalArgumentException.class, () -> new BuildCost(lines), "five lines");
        assertThrows(IllegalArgumentException.class, () -> new Line("minecraft:piston", 0));
        assertThrows(IllegalArgumentException.class, () -> new Line("minecraft:piston", 65));
        assertThrows(IllegalArgumentException.class, () -> new BuildCost(
                List.of(new Line("minecraft:piston", 1), new Line("minecraft:piston", 2))), "the same item twice");
        assertThrows(NullPointerException.class, () -> new Line(null, 1));
        assertThrows(NullPointerException.class, () -> new BuildCost(null));
        assertThrows(NullPointerException.class, () -> new BuildCost(Collections.singletonList(null)));
    }
}
