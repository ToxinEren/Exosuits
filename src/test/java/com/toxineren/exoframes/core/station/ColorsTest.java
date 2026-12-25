package com.toxineren.exoframes.core.station;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.toxineren.exoframes.core.armor.Appearance;
import com.toxineren.exoframes.core.armor.Decal;
import java.util.List;
import org.junit.jupiter.api.Test;

/** I due colori di un pezzo (design M4 §21.7): una regione cambia senza l'altra, e le decalcomanie restano. */
class ColorsTest {
    private static final int LIME = DyePalette.rgb(5);
    private static final int BLUE = DyePalette.rgb(11);

    @Test
    void withChangesOneRegion() {
        Colors before = new Colors(LIME, Appearance.UNPAINTED);
        assertEquals(LIME, before.get(PaintRegion.PRIMARY));
        assertEquals(Appearance.UNPAINTED, before.get(PaintRegion.SECONDARY));

        assertEquals(new Colors(BLUE, Appearance.UNPAINTED), before.with(PaintRegion.PRIMARY, BLUE));
        assertEquals(new Colors(LIME, BLUE), before.with(PaintRegion.SECONDARY, BLUE));
        assertEquals(new Colors(Appearance.UNPAINTED, Appearance.UNPAINTED),
                before.with(PaintRegion.PRIMARY, Appearance.UNPAINTED));
        assertEquals(new Colors(LIME, Appearance.UNPAINTED), before, "the pair given to with");
    }

    @Test
    void overKeepsTheDecals() {
        List<Decal> decals = List.of(new Decal("minecraft:stripe_bottom", "red"),
                new Decal("minecraft:creeper", "black"));
        Appearance old = new Appearance(0x112233, BLUE, decals);
        assertEquals(new Colors(0x112233, BLUE), Colors.of(old));

        Appearance painted = new Colors(LIME, Appearance.UNPAINTED).over(old);
        assertEquals(new Appearance(LIME, Appearance.UNPAINTED, decals), painted);
    }
}
