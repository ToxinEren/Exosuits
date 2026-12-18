package com.toxineren.exoframes.core.frame;

import com.toxineren.exoframes.core.energy.EnergyState;
import com.toxineren.exoframes.core.module.ModuleType;
import java.util.Set;

/**
 * Effetti del telaio sul portatore, calcolati da {@link FrameRules#evaluate(FrameState, FrameContext)}.
 * {@code enabledModules} contiene solo i moduli attivi per tick (passivi e toggle accesi); i moduli a evento
 * ({@code HOLD}, {@code ON_LANDING}, {@code ON_ATTACK}) non compaiono mai.
 * <p>
 * {@code blockReachBonus} ed {@code entityReachBonus} sono il bonus della portata della corporatura (design exoframe
 * pesante §3.4), in blocchi: la portata sui blocchi e sulle entita' meno quella del gioco
 * ({@link FrameBuild#blockReachBonus()}, {@link FrameBuild#entityReachBonus()}), indipendente da energia e pezzi; 0
 * per il telaio di oggi.
 */
public record FrameEffects(
        double speedMultiplier,
        boolean canSprint,
        boolean fallDamageImmune,
        double knockbackResistance,
        boolean canSwim,
        double protectionPoints,
        double toughness,
        Set<ModuleType> enabledModules,
        int moduleMilliRePerTick,
        double consumptionMultiplier,
        EnergyState energyState,
        double blockReachBonus,
        double entityReachBonus) {

    public FrameEffects {
        enabledModules = Set.copyOf(enabledModules);
    }

    /**
     * Punti armatura interi: {@code Math.round(protectionPoints)}. E' il valore da scrivere nell'attributo
     * armatura vanilla, che {@code LivingEntity.getArmorValue()} tronca per difetto (floor): scrivere il double
     * non arrotondato farebbe valere 19 un set Industriale completo (19,995) invece di 20.
     * {@code protectionPoints} resta il valore esatto, non arrotondato.
     */
    public int armorPoints() {
        return (int) Math.round(protectionPoints);
    }
}
