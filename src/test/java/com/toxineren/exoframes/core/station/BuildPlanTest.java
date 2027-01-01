package com.toxineren.exoframes.core.station;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.toxineren.exoframes.core.station.BuildCost.Line;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.ToIntFunction;
import org.junit.jupiter.api.Test;

/**
 * Se i materiali bastano per costruire (design moduli §6, §7.3): la prima riga del costo che manca, con il totale che
 * ne serve, come dice la risposta della stazione, e nulla se bastano tutti o se e' gratis.
 */
class BuildPlanTest {
    private static final Line IRON = new Line("minecraft:iron_ingot", 4);
    private static final Line COPPER = new Line("minecraft:copper_ingot", 3);
    private static final Line PISTON = new Line("minecraft:piston", 2);
    private static final BuildCost COST = new BuildCost(List.of(IRON, COPPER, PISTON));

    /** Quanti se ne hanno dei tre materiali del costo; di ogni altro, nessuno. */
    private static ToIntFunction<String> owned(int iron, int copper, int piston) {
        Map<String, Integer> counts = Map.of(IRON.item(), iron, COPPER.item(), copper, PISTON.item(), piston);
        return item -> counts.getOrDefault(item, 0);
    }

    @Test
    void missingIsTheFirstShortLine() {
        assertEquals(Optional.empty(), BuildPlan.missing(COST, owned(4, 3, 2)), "just enough of each");
        assertEquals(Optional.empty(), BuildPlan.missing(COST, owned(64, 4, 64)), "more than enough");

        assertEquals(Optional.of(PISTON), BuildPlan.missing(COST, owned(4, 3, 1)), "only the last is short");
        assertEquals(Optional.of(COPPER), BuildPlan.missing(COST, owned(4, 2, 0)), "the last two are short");
        assertEquals(Optional.of(IRON), BuildPlan.missing(COST, owned(0, 0, 0)), "nothing at all");
        assertEquals(Optional.of(IRON), BuildPlan.missing(COST, owned(3, 64, 64)), "plenty of the others");
    }

    @Test
    void freeCostMissesNothing() {
        assertEquals(Optional.empty(), BuildPlan.missing(new BuildCost(List.of()), owned(0, 0, 0)));
    }
}
