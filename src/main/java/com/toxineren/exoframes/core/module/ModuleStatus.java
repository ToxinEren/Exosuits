package com.toxineren.exoframes.core.module;

import com.toxineren.exoframes.core.energy.EnergyState;
import java.util.Objects;
import java.util.Set;

/** Lo stato di un tipo di modulo montato, com'e' per chi indossa il telaio (design moduli §8). */
public enum ModuleStatus {
    /** Acceso, o pronto se non si accende e si spegne (un passivo, uno a evento). */
    ON,
    /** In ordine e con energia, ma spento dal giocatore. */
    OFF,
    /** In ordine, ma l'energia e' bassa o finita. */
    LOW_ENERGY,
    /** Montato e non in ordine: pezzo rotto, gamba senza la sua coppia, oltre i posti. */
    INACTIVE;

    /**
     * Lo stato del modulo {@code m} dai due insiemi e dall'energia che manda il server (design moduli §5.4),
     * nell'ordine: non in ordine, senza energia, spento, acceso.
     *
     * @param enabled     i moduli accesi adesso ({@code FrameEffects.enabledModules})
     * @param operational i moduli in ordine, qualunque sia l'energia ({@code FrameEffects.operationalModules})
     */
    public static ModuleStatus of(ModuleType m, Set<ModuleType> enabled, Set<ModuleType> operational,
            EnergyState energy) {
        Objects.requireNonNull(energy, "energy");
        if (!operational.contains(m)) {
            return INACTIVE;
        }
        if (energy != EnergyState.NORMAL) {
            return LOW_ENERGY;
        }
        return m.activation() == Activation.TOGGLE && !enabled.contains(m) ? OFF : ON;
    }
}
