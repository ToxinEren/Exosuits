package com.toxineren.exoframes.core.station;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.toxineren.exoframes.art.HeavyGeometryTest;
import com.toxineren.exoframes.compat.SuitBones;
import com.toxineren.exoframes.core.armor.Appearance;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.frame.FrameBuild;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.api.Test;

/**
 * Le regioni di un pezzo che si dipingono (design M4 §5.9 e §21.3, punto 2): il primario c'e' in ogni pezzo sui due
 * telai, il secondario manca solo alle gambe del telaio di oggi. La regola e' scritta nel codice, e la seconda prova la
 * lega alle due geometrie generate: se la grafica toglie o aggiunge una zona, cade finche' la regola non cambia.
 */
class PaintRegionsTest {
    /** Vero se la vernice arriva a quella regione: il piano di una tinta su un pezzo mai dipinto cambia il pezzo. */
    private static boolean takesPaint(FrameBuild build, PieceSlot slot, PaintRegion region) {
        Map<PieceSlot, Colors> neverPainted =
                Map.of(slot, new Colors(Appearance.UNPAINTED, Appearance.UNPAINTED));
        PaintPlan plan = PaintPlan.paint(build, neverPainted, StationView.selectionOf(slot), region,
                DyePalette.rgb(0), 1);
        return plan.after().containsKey(slot);
    }

    /**
     * Due corporature per sei slot per due regioni: ventiquattro valori, e i due falsi scritti qui. La regola e il
     * piano che la usa devono dire lo stesso.
     */
    @Test
    void tableOfEveryBuildSlotAndRegion() {
        int values = 0;
        Set<String> withoutSecondary = new TreeSet<>();
        Set<String> withoutPaint = new TreeSet<>();
        for (FrameBuild build : FrameBuild.values()) {
            for (PieceSlot slot : PieceSlot.values()) {
                if (!PaintRegions.hasSecondary(build, slot)) {
                    withoutSecondary.add(build + " " + slot);
                }
                for (PaintRegion region : PaintRegion.values()) {
                    values++;
                    if (!takesPaint(build, slot, region)) {
                        withoutPaint.add(build + " " + slot + " " + region);
                    }
                }
            }
        }
        assertEquals(24, values, "builds x slots x regions");
        assertEquals(Set.of("STANDARD LEFT_LEG", "STANDARD RIGHT_LEG"), withoutSecondary, "without a secondary");
        assertEquals(Set.of("STANDARD LEFT_LEG SECONDARY", "STANDARD RIGHT_LEG SECONDARY"), withoutPaint,
                "regions that no paint reaches");
    }

    /** Una regione c'e' se e solo se il suo osso ha almeno un cubo, in ognuno dei quattro stati del pezzo. */
    @Test
    void ruleMatchesTheGeneratedGeometry() {
        for (FrameBuild build : FrameBuild.values()) {
            Map<String, Integer> cubes = HeavyGeometryTest.cubeCounts(build);
            for (PieceSlot slot : PieceSlot.values()) {
                for (int state = 0; state < SuitBones.STATES; state++) {
                    assertHasCubes(true, cubes, build, SuitBones.piece(slot, state, SuitBones.PRIMARY));
                    assertHasCubes(PaintRegions.hasSecondary(build, slot), cubes, build,
                            SuitBones.piece(slot, state, SuitBones.SECONDARY));
                }
            }
        }
    }

    private static void assertHasCubes(boolean expected, Map<String, Integer> cubes, FrameBuild build, String bone) {
        Integer count = cubes.get(bone);
        assertNotNull(count, "missing bone " + bone + " of " + build);
        assertEquals(expected, count > 0, "cubes in " + bone + " of " + build + " (" + count + "), as the rule says");
    }
}
