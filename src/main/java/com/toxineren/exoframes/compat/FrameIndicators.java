package com.toxineren.exoframes.compat;

import com.toxineren.exoframes.core.energy.EnergyState;
import com.toxineren.exoframes.core.frame.FrameEffects;
import com.toxineren.exoframes.core.module.ModuleType;
import java.util.Objects;
import java.util.Set;

/**
 * Gli indicatori che il pacchetto al proprietario porta con lo stato del telaio (design §5.3, §12.4): li calcola il
 * server con {@code RedstoneExoframes.rules()} al momento del pacchetto, cosi' il client non valuta mai le regole con
 * la propria config e non confronta l'energia con una soglia propria. {@code canSwim} in M3 e' sempre falso e nessuno
 * lo legge (servira' a un modulo di nuoto). {@code enabledModules} sono i moduli accesi adesso,
 * {@code operationalModules} quelli in ordine qualunque sia l'energia, come negli {@link FrameEffects}: con
 * {@code energyState} danno lo stato di ogni modulo ({@code ModuleStatus.of}, design moduli §5.4). Letti sul client con
 * {@link FrameStateAccess#clientIndicators}.
 */
public record FrameIndicators(boolean canSprint, boolean canSwim, EnergyState energyState,
        Set<ModuleType> enabledModules, Set<ModuleType> operationalModules) {
    public FrameIndicators {
        Objects.requireNonNull(energyState, "energyState");
        enabledModules = Set.copyOf(enabledModules);
        operationalModules = Set.copyOf(operationalModules);
    }

    /** Gli indicatori degli effetti calcolati dalle regole. */
    public static FrameIndicators of(FrameEffects fx) {
        return new FrameIndicators(fx.canSprint(), fx.canSwim(), fx.energyState(), fx.enabledModules(),
                fx.operationalModules());
    }
}
