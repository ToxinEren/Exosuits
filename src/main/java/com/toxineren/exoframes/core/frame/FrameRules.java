package com.toxineren.exoframes.core.frame;

import com.toxineren.exoframes.core.armor.Piece;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.armor.Tier;
import com.toxineren.exoframes.core.config.ExoframesConfig;
import com.toxineren.exoframes.core.energy.Activity;
import com.toxineren.exoframes.core.energy.EnergyCell;
import com.toxineren.exoframes.core.energy.EnergyMeter;
import com.toxineren.exoframes.core.energy.EnergyPenalties;
import com.toxineren.exoframes.core.energy.EnergyRates;
import com.toxineren.exoframes.core.energy.EnergyState;
import com.toxineren.exoframes.core.module.Activation;
import com.toxineren.exoframes.core.module.ModuleCondition;
import com.toxineren.exoframes.core.module.ModuleSlots;
import com.toxineren.exoframes.core.module.ModuleType;
import com.toxineren.exoframes.core.module.MountedModule;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Regole che trasformano uno {@link FrameState} negli {@link FrameEffects} sul portatore. I valori vengono dalla
 * config, tranne le tariffe per attivita' (fermo, camminata, corsa) e il costo del salto, che vengono dalle
 * {@link EnergyRates} dell'{@link EnergyMeter} passato a {@link #tick} e {@link #jump}: il contatore va costruito con
 * {@code new EnergyMeter(EnergyRates.from(config.energy))} e ricostruito quando la config cambia.
 * <p>
 * Il moltiplicatore del torso rotto ({@code damage.brokenTorsoConsumptionMultiplier}) vale per ogni consumo:
 * attivita', moduli per tick, salto e costi a uso.
 * <p>
 * Il pesante ({@link FrameBuild#HEAVY}) segue le stesse regole con i tre moltiplicatori della sezione {@code heavy}
 * della config, che il telaio di oggi non legge (design exoframe pesante §12.4): {@code protectionMultiplier} sui punti
 * di armatura dei pezzi integri, fino a {@link #HEAVY_MAX_ARMOR_POINTS} e prima della riduzione a cella vuota (§12.1);
 * {@code consumptionMultiplier} su ogni consumo, insieme a quello del torso rotto (§12.2);
 * {@code speedPenaltyMultiplier} sulla sola penalita' di base, {@code frame.baseSpeedPenalty}, e non sulle gambe rotte
 * ne' sulla cella vuota (§12.3).
 */
public final class FrameRules {

    /** Punti armatura di un set completo di ferro vanilla: la protezione di riferimento del livello SCRAP. */
    public static final int IRON_ARMOR_POINTS = 15;

    /**
     * I punti di armatura che il pesante ha al massimo, prima della riduzione a cella vuota: 30, il massimo
     * dell'attributo del gioco (design exoframe pesante §12.1). Il telaio di oggi non ha un tetto.
     */
    public static final int HEAVY_MAX_ARMOR_POINTS = 30;

    /**
     * La penalita' di base a cui il pesante si ferma, se quella del telaio di oggi non e' gia' piu' alta (design
     * exoframe pesante §12.3).
     */
    static final double HEAVY_MAX_SPEED_PENALTY = 0.75;

    /** La spec non assegna robustezza (toughness) al telaio, come il ferro vanilla. */
    private static final double TOUGHNESS = 0.0;

    private static final int MILLI_PER_RE = 1000;

    private final ExoframesConfig cfg;

    public FrameRules(ExoframesConfig cfg) {
        this.cfg = Objects.requireNonNull(cfg, "cfg");
    }

    /** Scorciatoia per {@link #evaluate(FrameState, FrameContext)} con {@link FrameContext#NONE}. */
    public FrameEffects evaluate(FrameState s) {
        return evaluate(s, FrameContext.NONE);
    }

    /**
     * Calcola gli effetti attuali del telaio. Senza cella lo stato energetico e' EMPTY. Un modulo passivo o toggle
     * e' abilitato (e consuma) solo se la sua {@link ModuleCondition} e' soddisfatta dal contesto.
     * <p>
     * Il bonus della portata e' quello della corporatura dello stato ({@link FrameBuild#blockReachBonus()},
     * {@link FrameBuild#entityReachBonus()}), qualunque siano energia e pezzi (design exoframe pesante §3.4): sta
     * negli effetti perche' la regola che rimette gli attributi quando gli effetti cambiano lo metta e lo tolga.
     */
    public FrameEffects evaluate(FrameState s, FrameContext ctx) {
        Objects.requireNonNull(ctx, "ctx");
        EnergyState energy = energyState(s);
        EnergyPenalties penalties = EnergyPenalties.forState(energy, cfg.energy);

        Set<ModuleType> operational = EnumSet.noneOf(ModuleType.class);
        for (ModuleType m : installed(s)) {
            if (moduleOperational(s, m)) {
                operational.add(m);
            }
        }
        Set<ModuleType> enabled = EnumSet.noneOf(ModuleType.class);
        if (penalties.modulesEnabled()) {
            for (ModuleType m : operational) {
                if (activeEachTick(s, m) && conditionMet(m, ctx)) {
                    enabled.add(m);
                }
            }
        }

        int moduleMilli = 0;
        for (ModuleType m : enabled) {
            moduleMilli += milliRePerTick(m);
        }

        double speed = 1.0 - baseSpeedPenalty(s.build());
        if (enabled.contains(ModuleType.SERVOS)) {
            speed *= 1.0 + cfg.modules.servosSpeedBonus;
        }
        for (PieceSlot leg : new PieceSlot[] {PieceSlot.LEFT_LEG, PieceSlot.RIGHT_LEG}) {
            if (mountedAndBroken(s, leg)) {
                speed *= 1.0 - cfg.damage.brokenLegSpeedPenalty;
            }
        }
        speed *= penalties.speedMultiplier();

        double protection = 0.0;
        for (Piece p : s.pieces().values()) {
            if (!p.isBroken()) {
                protection += cfg.pieces.shares.getOrDefault(p.slot(), 0.0) * IRON_ARMOR_POINTS * multiplier(p.tier());
            }
        }
        protection = chargedProtection(s.build(), protection) * penalties.protectionMultiplier();

        double consumption = consumptionMultiplier(s);

        return new FrameEffects(
                speed,
                penalties.canSprint(),
                true,
                cfg.frame.knockbackResistance,
                false,
                protection,
                TOUGHNESS,
                enabled,
                moduleMilli,
                consumption,
                energy,
                s.build().blockReachBonus(),
                s.build().entityReachBonus(),
                operational,
                canActivate(s, ModuleType.HYDRAULIC_BLADE) ? cfg.modules.bladeBonusDamage : 0.0);
    }

    /**
     * True se il modulo e' in ordine, acceso o no e qualunque sia l'energia: montato in uno slot con un pezzo integro,
     * entro i posti del pezzo (design moduli §5.1). I moduli che vanno in coppia
     * ({@link ModuleType#requiresBothLegs()}) lo devono essere su ENTRAMBE le gambe (§5.3). E' la sola regola che lo
     * dice: da qui passano gli effetti, l'uso e cio' che si mostra.
     */
    public boolean moduleOperational(FrameState s, ModuleType m) {
        if (m.requiresBothLegs()) {
            return inPlace(s, PieceSlot.LEFT_LEG, m) && inPlace(s, PieceSlot.RIGHT_LEG, m);
        }
        for (PieceSlot slot : s.modules().keySet()) {
            if (inPlace(s, slot, m)) {
                return true;
            }
        }
        return false;
    }

    /**
     * True se il modulo montato in quello slot funziona adesso: il pezzo e' integro, il modulo sta entro i suoi posti e
     * ha la sua coppia, se la vuole ({@link #moduleOperational}), e lo stato energetico e' NORMAL. Se il giocatore l'ha
     * spento non conta.
     */
    public boolean moduleWorks(FrameState s, PieceSlot slot, ModuleType m) {
        return inPlace(s, slot, m) && moduleOperational(s, m) && energyState(s) == EnergyState.NORMAL;
    }

    /** I moduli montati nello slot, nell'ordine di montaggio, ciascuno con {@link #moduleWorks}; vuota senza moduli. */
    public List<MountedModule> modulesOn(FrameState s, PieceSlot slot) {
        return s.modules().getOrDefault(Objects.requireNonNull(slot, "slot"), List.of()).stream()
                .map(m -> new MountedModule(m, moduleWorks(s, slot, m)))
                .toList();
    }

    /**
     * True se il modulo puo' essere attivato ora: e' operativo, lo stato energetico e' NORMAL e, per i moduli a
     * singolo uso, la cella contiene almeno il costo a uso ({@code modules.costPerUse} per il moltiplicatore dei
     * consumi).
     */
    public boolean canActivate(FrameState s, ModuleType m) {
        Objects.requireNonNull(m, "module");
        if (!moduleOperational(s, m) || energyState(s) != EnergyState.NORMAL) {
            return false;
        }
        int perUse = perUseCost(s, m);
        return perUse <= 0 || s.cell().stored() >= perUse;
    }

    /** Scorciatoia per {@link #tick(FrameState, Activity, EnergyMeter, FrameContext, Set)} senza contesto ne' moduli tenuti. */
    public int tick(FrameState s, Activity a, EnergyMeter meter) {
        return tick(s, a, meter, FrameContext.NONE, Set.of());
    }

    /**
     * Consuma un tick: attivita' piu' moduli abilitati nel contesto, piu' i moduli {@code HOLD} tenuti premuti
     * ({@code held}) che {@link #canActivate} consente, il tutto per il moltiplicatore dei consumi. I servomotori
     * pagano solo in movimento: con {@link Activity#IDLE} il loro costo non si conta, anche se sono accesi (design
     * moduli §9). I moduli di {@code held} che non sono {@code HOLD} vengono ignorati. Restituisce gli RE tolti dalla
     * cella (0 senza cella).
     */
    public int tick(FrameState s, Activity a, EnergyMeter meter, FrameContext ctx, Set<ModuleType> held) {
        Objects.requireNonNull(held, "held");
        EnergyCell cell = s.cell();
        if (cell == null) {
            return 0;
        }
        FrameEffects fx = evaluate(s, ctx);
        int moduleMilli = fx.moduleMilliRePerTick();
        if (a == Activity.IDLE && fx.enabledModules().contains(ModuleType.SERVOS)) {
            moduleMilli -= milliRePerTick(ModuleType.SERVOS);
        }
        for (ModuleType m : held) {
            if (m.activation() == Activation.HOLD && canActivate(s, m)) {
                moduleMilli += milliRePerTick(m);
            }
        }
        return meter.tick(cell, a, moduleMilli, fx.consumptionMultiplier());
    }

    /**
     * Usa un modulo a evento ({@code ON_LANDING} o {@code ON_ATTACK}): se {@link #canActivate} lo consente toglie
     * dalla cella il costo a uso, {@code Math.round(modules.costPerUse x moltiplicatore di consumo)}, e restituisce
     * true, altrimenti restituisce false senza toccare la cella.
     *
     * @throws IllegalArgumentException se il modulo non e' a singolo uso
     */
    public boolean use(FrameState s, ModuleType m) {
        Objects.requireNonNull(m, "module");
        if (m.activation() != Activation.ON_LANDING && m.activation() != Activation.ON_ATTACK) {
            throw new IllegalArgumentException("not a per-use module: " + m);
        }
        if (!canActivate(s, m)) {
            return false;
        }
        s.cell().drain(perUseCost(s, m));
        return true;
    }

    /**
     * Toglie il costo del salto, {@code Math.round(jumpCost x moltiplicatore di consumo)} con il costo letto dalle
     * tariffe del contatore; restituisce gli RE effettivamente tolti (0 senza cella).
     */
    public int jump(FrameState s, EnergyMeter meter) {
        EnergyCell cell = s.cell();
        if (cell == null) {
            return 0;
        }
        return cell.drain((int) Math.round(meter.rates().jumpCost() * consumptionMultiplier(s)));
    }

    /**
     * Punti armatura di un set completo del livello nel telaio di oggi: round(IRON_ARMOR_POINTS x moltiplicatore del
     * livello).
     */
    public int protectionPointsFor(Tier t) {
        return (int) Math.round(IRON_ARMOR_POINTS * multiplier(t));
    }

    /** Costo a uso del modulo con il moltiplicatore dei consumi: round(costPerUse x moltiplicatore). */
    private int perUseCost(FrameState s, ModuleType m) {
        return (int) Math.round(cfg.modules.costPerUse.getOrDefault(m, 0) * consumptionMultiplier(s));
    }

    private int milliRePerTick(ModuleType m) {
        return cfg.modules.costPerSecond.getOrDefault(m, 0) * MILLI_PER_RE / EnergyRates.TICKS_PER_SECOND;
    }

    /**
     * La penalita' di base della velocita': nel telaio di oggi {@code frame.baseSpeedPenalty}; nel pesante quella per
     * {@code heavy.speedPenaltyMultiplier}, al piu' {@link #HEAVY_MAX_SPEED_PENALTY} o quella di oggi se e' piu' alta.
     * Cosi' il pesante cammina dove cammina il telaio di oggi, e non e' piu' svelto di lui se il moltiplicatore non e'
     * sotto 1 (design exoframe pesante §12.3).
     */
    private double baseSpeedPenalty(FrameBuild build) {
        double base = cfg.frame.baseSpeedPenalty;
        return switch (build) {
            case STANDARD -> base;
            case HEAVY -> Math.min(base * cfg.heavy.speedPenaltyMultiplier, Math.max(base, HEAVY_MAX_SPEED_PENALTY));
        };
    }

    /**
     * I punti di armatura a cella carica, cioe' prima della riduzione a cella vuota, dalla somma dei pezzi integri: nel
     * telaio di oggi la somma, nel pesante la somma per {@code heavy.protectionMultiplier}, al piu'
     * {@link #HEAVY_MAX_ARMOR_POINTS} (design exoframe pesante §12.1).
     */
    private double chargedProtection(FrameBuild build, double intactSum) {
        return switch (build) {
            case STANDARD -> intactSum;
            case HEAVY -> Math.min(HEAVY_MAX_ARMOR_POINTS, intactSum * cfg.heavy.protectionMultiplier);
        };
    }

    /**
     * Moltiplicatore dei consumi: quello del torso rotto se il torso e' montato e rotto, altrimenti 1; nel pesante, per
     * {@code heavy.consumptionMultiplier} (design exoframe pesante §12.2).
     */
    private double consumptionMultiplier(FrameState s) {
        double torso = mountedAndBroken(s, PieceSlot.TORSO) ? cfg.damage.brokenTorsoConsumptionMultiplier : 1.0;
        return switch (s.build()) {
            case STANDARD -> torso;
            case HEAVY -> torso * cfg.heavy.consumptionMultiplier;
        };
    }

    private static boolean conditionMet(ModuleType m, FrameContext ctx) {
        return switch (m.condition()) {
            case ALWAYS -> true;
            case SUBMERGED -> ctx.submerged();
        };
    }

    private double multiplier(Tier t) {
        return cfg.tiers.protectionMultiplier.getOrDefault(t, 0.0);
    }

    private EnergyState energyState(FrameState s) {
        EnergyCell cell = s.cell();
        return cell == null ? EnergyState.EMPTY : EnergyState.of(cell, cfg.energy.lowThreshold);
    }

    private static Set<ModuleType> installed(FrameState s) {
        Set<ModuleType> all = EnumSet.noneOf(ModuleType.class);
        s.modules().values().forEach(all::addAll);
        return all;
    }

    /** Passivi sempre, toggle se accesi; HOLD e ON_* sono a evento e non contano per tick. */
    private static boolean activeEachTick(FrameState s, ModuleType m) {
        Activation a = m.activation();
        return a == Activation.PASSIVE || (a == Activation.TOGGLE && s.activeToggles().contains(m));
    }

    /**
     * True se il modulo e' montato nello slot, il pezzo e' integro e il modulo sta entro i posti del pezzo: la sua
     * posizione e' l'indice nella lista dello slot, cioe' l'ordine di montaggio, e i posti
     * ({@link ModuleSlots#capacity}) contano il rinforzo del telaio. Uno oltre i posti resta montato e spento (design
     * moduli §5.1).
     */
    private boolean inPlace(FrameState s, PieceSlot slot, ModuleType m) {
        int index = s.modules().getOrDefault(slot, List.of()).indexOf(m);
        return index >= 0 && mountedAndIntact(s, slot)
                && index < ModuleSlots.capacity(slot, s.pieces().get(slot).tier(), s.reinforced(), cfg.pieces);
    }

    private static boolean mountedAndIntact(FrameState s, PieceSlot slot) {
        Piece p = s.pieces().get(slot);
        return p != null && !p.isBroken();
    }

    private static boolean mountedAndBroken(FrameState s, PieceSlot slot) {
        Piece p = s.pieces().get(slot);
        return p != null && p.isBroken();
    }
}
