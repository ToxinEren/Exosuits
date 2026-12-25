package com.toxineren.exoframes.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.toxineren.exoframes.client.StationLayout.Rect;
import com.toxineren.exoframes.client.StationTarget.Widget;
import com.toxineren.exoframes.core.armor.PieceSlot;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/**
 * Che cosa c'e' sotto il puntatore nella schermata della stazione (design M4 §21.7): i widget di prima della vernice
 * dove li trovava la schermata, e in nessun altro punto; poi le due regioni e, nella vaschetta della tavolozza, le zone
 * delle sedici tinte e del predefinito, che si toccano (design M4 §21.4, punti 2 e 3).
 */
class StationTargetTest {
    /** Il passo dei punti provati, in pixel dell'interfaccia: a scala 2 il puntatore sta anche a meta' pixel. */
    private static final double STEP = 0.5;

    /**
     * Ogni punto della vaschetta 80,87-208,111 sta in una zona sola: fra una tinta e l'altra la tuta in prova non
     * lampeggia. Un pixel fuori non c'e' nulla.
     */
    @Test
    void dyesAreFoundUnderThePointer() {
        List<Rect> zones = new ArrayList<>();
        for (int dye = 0; dye < 16; dye++) {
            Rect zone = StationLayout.dyeZone(dye);
            assertEquals(14, zone.width(), "width of the zone of dye " + dye);
            assertEquals(12, zone.height(), "height of the zone of dye " + dye);
            assertEquals(StationLayout.dye(dye).grow(1), zone, "the zone of dye " + dye + " and its swatch");
            zones.add(zone);
        }
        assertEquals(StationLayout.TIER_COLOUR.grow(1), StationLayout.TIER_COLOUR_ZONE, "the tier colour and its zone");
        zones.add(StationLayout.TIER_COLOUR_ZONE);
        for (double y = 86; y < 112; y += STEP) {
            for (double x = 79; x < 209; x += STEP) {
                String point = x + "," + y;
                Optional<StationTarget> expected = inTheTray(x, y);
                double px = x;
                double py = y;
                assertEquals(expected.isPresent() ? 1 : 0, zones.stream().filter(r -> r.contains(px, py)).count(),
                        "zones at " + point);
                assertEquals(expected, StationTarget.at(x, y), "at " + point);
            }
        }
        // il riquadro di una tinta, il colore con la sua cornice, sta un pixel dentro la sua zona
        assertEquals(new Rect(81, 88, 93, 98), StationLayout.dye(0));
        assertEquals(new Rect(179, 88, 191, 98), StationLayout.dye(7));
        assertEquals(new Rect(81, 100, 93, 110), StationLayout.dye(8));
        assertEquals(new Rect(179, 100, 191, 110), StationLayout.dye(15));

        // sopra la vaschetta le due regioni, nell'ordine di PaintRegion: 0 il primario, 1 il secondario
        assertFound(new StationTarget(Widget.REGION, 0), new Rect(81, 73, 143, 85));
        assertFound(new StationTarget(Widget.REGION, 1), new Rect(145, 73, 207, 85));
    }

    /**
     * I widget che c'erano prima della vernice, con lo stesso numero per i posti: il centro e i quattro angoli di
     * ognuno, e fuori dal suo rettangolo mai. Il riquadro del materiale, lo scudo e la riga dell'armatura non prendono
     * il clic, e non sono fra loro.
     */
    @Test
    void todaysWidgetsAreFoundWhereTheyWere() {
        Map<StationTarget, Rect> today = new LinkedHashMap<>();
        for (PieceSlot slot : PieceSlot.values()) {
            today.put(new StationTarget(Widget.PLACE, slot.ordinal()), StationLayout.PIECE_SLOTS.get(slot));
        }
        today.put(new StationTarget(Widget.PLACE, 6), StationLayout.CELL);
        today.put(new StationTarget(Widget.ALL, 0), StationLayout.ALL_BUTTON);
        today.put(new StationTarget(Widget.UNMOUNT, 0), StationLayout.UNMOUNT);
        today.put(new StationTarget(Widget.REPAIR, 0), StationLayout.REPAIR);
        today.put(new StationTarget(Widget.REPAIR_ALL, 0), StationLayout.REPAIR_ALL);
        today.put(new StationTarget(Widget.LOCK, 0), StationLayout.LOCK);
        today.forEach(StationTargetTest::assertFound);

        for (double y = 0; y < StationLayout.HEIGHT; y += STEP) {
            for (double x = 0; x < StationLayout.WIDTH; x += STEP) {
                Optional<StationTarget> found = StationTarget.at(x, y);
                if (found.isPresent() && today.containsKey(found.get())) {
                    String point = found.get() + " at " + x + "," + y;
                    assertTrue(today.get(found.get()).contains(x, y), point + " is out of its rectangle");
                }
            }
        }
        for (Rect silent : List.of(StationLayout.MATERIAL, StationLayout.SHIELD, StationLayout.STOWED)) {
            assertEquals(Optional.empty(), StationTarget.at(silent.x0(), silent.y0()), "the corner of " + silent);
        }
    }

    /** La vaschetta contata a mano: due file di otto zone da 14x12, e il predefinito dalla colonna 192 in poi. */
    private static Optional<StationTarget> inTheTray(double x, double y) {
        if (x < 80 || x >= 208 || y < 87 || y >= 111) {
            return Optional.empty();
        }
        if (x >= 192) {
            return Optional.of(new StationTarget(Widget.TIER_COLOUR, 0));
        }
        int column = (int) ((x - 80) / 14);
        int row = y < 99 ? 0 : 1;
        return Optional.of(new StationTarget(Widget.DYE, 8 * row + column));
    }

    /** Il bersaglio sta al centro e nei quattro angoli del rettangolo; un pixel piu' in la' di ogni angolo, nulla. */
    private static void assertFound(StationTarget target, Rect r) {
        double[][] inside = {{(r.x0() + r.x1()) / 2.0, (r.y0() + r.y1()) / 2.0}, {r.x0(), r.y0()},
            {r.x1() - 1, r.y0()}, {r.x0(), r.y1() - 1}, {r.x1() - 1, r.y1() - 1}};
        for (double[] point : inside) {
            assertEquals(Optional.of(target), StationTarget.at(point[0], point[1]), "at " + point[0] + "," + point[1]);
        }
        double[][] outside = {{r.x0() - 1, r.y0() - 1}, {r.x1(), r.y0() - 1}, {r.x0() - 1, r.y1()}, {r.x1(), r.y1()}};
        for (double[] point : outside) {
            assertFalse(StationTarget.at(point[0], point[1]).isPresent(),
                    target + " or another widget at " + point[0] + "," + point[1]);
        }
    }
}
