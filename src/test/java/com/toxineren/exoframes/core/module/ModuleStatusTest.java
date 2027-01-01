package com.toxineren.exoframes.core.module;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.toxineren.exoframes.core.energy.EnergyState;
import java.util.EnumSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** Lo stato di un modulo montato, dai due insiemi e dall'energia che manda il server (design moduli §5.4, §8). */
class ModuleStatusTest {

    private static final Set<ModuleType> NONE = Set.of();

    /**
     * I quattro casi, e che cosa vince quando ne valgono due: un modulo non in ordine e' {@code INACTIVE} qualunque sia
     * l'energia, e con l'energia bassa o finita anche un modulo spento dal giocatore e' {@code LOW_ENERGY}. Solo un
     * modulo che si accende e si spegne puo' essere {@code OFF}: un passivo o uno a evento, in ordine e con energia, e'
     * pronto anche se non e' fra quelli accesi.
     */
    @Test
    void statusOfAModule() {
        Set<ModuleType> visor = Set.of(ModuleType.NIGHT_VISION);
        assertEquals(ModuleStatus.ON, ModuleStatus.of(ModuleType.NIGHT_VISION, visor, visor, EnergyState.NORMAL));
        assertEquals(ModuleStatus.OFF, ModuleStatus.of(ModuleType.NIGHT_VISION, NONE, visor, EnergyState.NORMAL));
        assertEquals(ModuleStatus.LOW_ENERGY, ModuleStatus.of(ModuleType.NIGHT_VISION, NONE, visor, EnergyState.LOW));
        assertEquals(ModuleStatus.LOW_ENERGY, ModuleStatus.of(ModuleType.NIGHT_VISION, NONE, visor, EnergyState.EMPTY));
        for (EnergyState energy : EnergyState.values()) {
            assertEquals(ModuleStatus.INACTIVE, ModuleStatus.of(ModuleType.NIGHT_VISION, NONE, NONE, energy),
                    "night visor not in order, energy " + energy);
            assertEquals(ModuleStatus.INACTIVE, ModuleStatus.of(ModuleType.SERVOS, NONE, visor, energy),
                    "servos not in order, energy " + energy);
        }

        Set<ModuleType> all = EnumSet.allOf(ModuleType.class);
        for (ModuleType type : ModuleType.values()) {
            ModuleStatus expected = type.activation() == Activation.TOGGLE ? ModuleStatus.OFF : ModuleStatus.ON;
            assertEquals(expected, ModuleStatus.of(type, NONE, all, EnergyState.NORMAL), type.id());
            assertEquals(ModuleStatus.ON, ModuleStatus.of(type, all, all, EnergyState.NORMAL), type.id());
        }
    }
}
