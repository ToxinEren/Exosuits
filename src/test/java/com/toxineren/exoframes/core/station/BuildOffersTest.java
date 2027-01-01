package com.toxineren.exoframes.core.station;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.toxineren.exoframes.core.station.BuildCost.Line;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Il listino che la stazione manda a chi la apre (design moduli §7.4). */
class BuildOffersTest {
    private static BuildCost cost(String... items) {
        return new BuildCost(List.of(items).stream().map(item -> new Line(item, 1)).toList());
    }

    /**
     * I materiali sono quelli delle voci, ognuno una volta sola, nell'ordine in cui compaiono: la vista manda i conti
     * di cio' che si possiede in quest'ordine, quindi uno spostato scambierebbe i conti. Una voce gratis non ne ha. Il
     * listino e' una copia, nell'ordine in cui glielo si da'.
     */
    @Test
    void materialsAreDistinctInTheOrderOfTheOffers() {
        Map<String, BuildCost> source = new LinkedHashMap<>();
        source.put("servos", cost("iron", "copper", "piston"));
        source.put("free", cost());
        source.put("blade", cost("iron", "diamond", "copper"));
        source.put("any", cost("apple"));
        BuildOffers offers = new BuildOffers(source);
        List<String> materials = List.of("iron", "copper", "piston", "diamond", "apple");
        assertEquals(materials, offers.materials());

        source.clear();
        assertEquals(List.of("servos", "free", "blade", "any"), List.copyOf(offers.offers().keySet()));
        assertEquals(materials, offers.materials(), "after the source was emptied");
        assertThrows(UnsupportedOperationException.class, () -> offers.offers().clear());
        assertEquals(List.of(), new BuildOffers(Map.of()).materials());

        assertThrows(NullPointerException.class, () -> new BuildOffers(null));
        source.put("servos", null);
        assertThrows(NullPointerException.class, () -> new BuildOffers(source));
    }
}
