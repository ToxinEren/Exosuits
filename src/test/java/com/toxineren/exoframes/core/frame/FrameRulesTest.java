package com.toxineren.exoframes.core.frame;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.toxineren.exoframes.core.armor.Piece;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.armor.Tier;
import com.toxineren.exoframes.core.config.ExoframesConfig;
import com.toxineren.exoframes.core.energy.Activity;
import com.toxineren.exoframes.core.energy.EnergyCell;
import com.toxineren.exoframes.core.energy.EnergyMeter;
import com.toxineren.exoframes.core.energy.EnergyRates;
import com.toxineren.exoframes.core.energy.EnergyState;
import com.toxineren.exoframes.core.module.ModuleCondition;
import com.toxineren.exoframes.core.module.ModuleInstaller;
import com.toxineren.exoframes.core.module.ModuleType;
import com.toxineren.exoframes.core.module.MountedModule;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.DoubleStream;
import org.junit.jupiter.api.Test;

class FrameRulesTest {

    private static final double EPS = 1e-9;

    private final ExoframesConfig cfg = ExoframesConfig.defaults();
    private final FrameRules rules = new FrameRules(cfg);

    /** Telaio con una cella piena e nessun pezzo. */
    private FrameState poweredFrame() {
        FrameState s = new FrameState(cfg);
        s.insertCell(EnergyCell.full(cfg.energy.cellCapacity));
        return s;
    }

    private Piece scrap(PieceSlot slot) {
        return Piece.fresh(slot, Tier.SCRAP, cfg.tiers);
    }

    private FrameState fullScrapSet() {
        return fullSet(Tier.SCRAP);
    }

    private FrameState fullSet(Tier tier) {
        FrameState s = poweredFrame();
        for (PieceSlot slot : PieceSlot.values()) {
            s.mount(Piece.fresh(slot, tier, cfg.tiers));
        }
        return s;
    }

    private static void breakPiece(FrameState s, PieceSlot slot) {
        Piece p = s.pieces().get(slot);
        p.damage(p.durability());
    }

    private static int run(FrameRules rules, FrameState s, Activity a, EnergyMeter meter, int ticks) {
        int total = 0;
        for (int i = 0; i < ticks; i++) {
            total += rules.tick(s, a, meter);
        }
        return total;
    }

    private static int run(FrameRules rules, FrameState s, Activity a, EnergyMeter meter, FrameContext ctx,
            Set<ModuleType> held, int ticks) {
        int total = 0;
        for (int i = 0; i < ticks; i++) {
            total += rules.tick(s, a, meter, ctx, held);
        }
        return total;
    }

    private EnergyMeter meter() {
        return new EnergyMeter(EnergyRates.from(cfg.energy));
    }

    /** Telaio con cella piena e onda d'urto installata su entrambe le gambe. */
    private FrameState shockwaveFrame() {
        FrameState s = poweredFrame();
        s.mount(scrap(PieceSlot.LEFT_LEG));
        s.mount(scrap(PieceSlot.RIGHT_LEG));
        s.installModule(PieceSlot.LEFT_LEG, ModuleType.SHOCKWAVE);
        s.installModule(PieceSlot.RIGHT_LEG, ModuleType.SHOCKWAVE);
        return s;
    }

    /** Telaio con cella piena e servomotori su entrambe le gambe. */
    private FrameState servosFrame() {
        FrameState s = poweredFrame();
        mountServos(s);
        return s;
    }

    /** Monta due gambe Rottame con i servomotori, uno per gamba. */
    private void mountServos(FrameState s) {
        for (PieceSlot leg : List.of(PieceSlot.LEFT_LEG, PieceSlot.RIGHT_LEG)) {
            s.mount(scrap(leg));
            assertEquals(ModuleInstaller.Reason.OK, s.installModule(leg, ModuleType.SERVOS));
        }
    }

    private FrameState jetpackFrame() {
        FrameState s = poweredFrame();
        s.mount(scrap(PieceSlot.TORSO));
        assertEquals(ModuleInstaller.Reason.OK, s.installModule(PieceSlot.TORSO, ModuleType.JETPACK));
        return s;
    }

    @Test
    void rebreatherCostsOnlyUnderwater() {
        FrameState s = poweredFrame();
        s.mount(scrap(PieceSlot.HELMET));
        s.installModule(PieceSlot.HELMET, ModuleType.REBREATHER);
        assertEquals(ModuleCondition.SUBMERGED, ModuleType.REBREATHER.condition());
        assertFalse(rules.evaluate(s).enabledModules().contains(ModuleType.REBREATHER));
        assertFalse(rules.evaluate(s, FrameContext.NONE).enabledModules().contains(ModuleType.REBREATHER));
        FrameContext underwater = new FrameContext(true);
        assertTrue(rules.evaluate(s, underwater).enabledModules().contains(ModuleType.REBREATHER));

        assertEquals(2, run(rules, s, Activity.IDLE, meter(), 20));
        assertEquals(2, run(rules, s, Activity.IDLE, meter(), FrameContext.NONE, Set.of(), 20));
        assertEquals(6, run(rules, s, Activity.IDLE, meter(), underwater, Set.of(), 20));
        assertEquals(cfg.energy.cellCapacity - 10, s.cell().stored());
    }

    @Test
    void heldJetpackCostsSixtyPerSecond() {
        FrameState s = jetpackFrame();
        assertEquals(62, run(rules, s, Activity.IDLE, meter(), FrameContext.NONE, Set.of(ModuleType.JETPACK), 20));
        // senza tenerlo premuto costa solo l'attivita'
        assertEquals(2, run(rules, s, Activity.IDLE, meter(), FrameContext.NONE, Set.of(), 20));
    }

    @Test
    void heldIgnoresNonHoldAndUnmountedModules() {
        FrameState s = poweredFrame();
        s.mount(scrap(PieceSlot.HELMET));
        s.installModule(PieceSlot.HELMET, ModuleType.NIGHT_VISION);
        // NIGHT_VISION e' un toggle spento: tenerlo non costa; JETPACK non e' installato
        Set<ModuleType> held = Set.of(ModuleType.NIGHT_VISION, ModuleType.JETPACK, ModuleType.SHOCKWAVE);
        assertEquals(2, run(rules, s, Activity.IDLE, meter(), FrameContext.NONE, held, 20));
    }

    @Test
    void lowEnergyBlocksActivation() {
        FrameState s = jetpackFrame();
        assertTrue(rules.canActivate(s, ModuleType.JETPACK));
        s.insertCell(new EnergyCell(cfg.energy.cellCapacity, 999));
        assertFalse(rules.canActivate(s, ModuleType.JETPACK));
        // il jetpack tenuto non costa nulla: restano i 2 RE dell'attivita'
        assertEquals(2, run(rules, s, Activity.IDLE, meter(), FrameContext.NONE, Set.of(ModuleType.JETPACK), 20));
        s.insertCell(new EnergyCell(cfg.energy.cellCapacity, 1_000));
        assertTrue(rules.canActivate(s, ModuleType.JETPACK));
        s.removeCell();
        assertFalse(rules.canActivate(s, ModuleType.JETPACK));
        assertFalse(rules.canActivate(poweredFrame(), ModuleType.JETPACK)); // non installato
    }

    @Test
    void useDrainsPerUseCostOnce() {
        FrameState s = shockwaveFrame();
        assertTrue(rules.use(s, ModuleType.SHOCKWAVE));
        assertEquals(cfg.energy.cellCapacity - 200, s.cell().stored());

        // 150 RE su 10 000: sotto il 10 %, stato LOW
        s.insertCell(new EnergyCell(cfg.energy.cellCapacity, 150));
        assertFalse(rules.canActivate(s, ModuleType.SHOCKWAVE));
        assertFalse(rules.use(s, ModuleType.SHOCKWAVE));
        assertEquals(150, s.cell().stored());

        // 150 RE su 1 000: stato NORMAL ma meno del costo per uso
        s.insertCell(new EnergyCell(1_000, 150));
        assertFalse(rules.canActivate(s, ModuleType.SHOCKWAVE));
        assertFalse(rules.use(s, ModuleType.SHOCKWAVE));
        assertEquals(150, s.cell().stored());

        // modulo non operativo: nessun costo
        FrameState noBlade = poweredFrame();
        assertFalse(rules.use(noBlade, ModuleType.HYDRAULIC_BLADE));
        assertEquals(cfg.energy.cellCapacity, noBlade.cell().stored());
    }

    @Test
    void useRejectsModulesThatAreNotPerUse() {
        FrameState s = jetpackFrame();
        IllegalArgumentException e =
                assertThrows(IllegalArgumentException.class, () -> rules.use(s, ModuleType.JETPACK));
        assertEquals("not a per-use module: JETPACK", e.getMessage());
        assertEquals(cfg.energy.cellCapacity, s.cell().stored());
    }

    @Test
    void brokenTorsoRaisesJumpCost() {
        FrameState s = poweredFrame();
        assertEquals(15, rules.jump(s, meter()));
        s.mount(scrap(PieceSlot.TORSO));
        breakPiece(s, PieceSlot.TORSO);
        assertEquals(19, rules.jump(s, meter()));
        assertEquals(cfg.energy.cellCapacity - 15 - 19, s.cell().stored());
    }

    @Test
    void jumpWithoutCellIsFree() {
        assertEquals(0, rules.jump(new FrameState(cfg), meter()));
    }

    @Test
    void unmountResetsDamageCarry() {
        FrameState s = poweredFrame();
        s.mount(scrap(PieceSlot.TORSO));
        s.damageCarryMilli().put(PieceSlot.TORSO, 700);
        s.damageCarryMilli().put(PieceSlot.HELMET, 200);
        s.unmount(PieceSlot.TORSO);
        assertEquals(0, s.damageCarryMilli().getOrDefault(PieceSlot.TORSO, 0));
        assertEquals(200, s.damageCarryMilli().get(PieceSlot.HELMET));

        // sostituire il pezzo con mount equivale a smontarlo: il nuovo pezzo parte senza riporto
        s.mount(scrap(PieceSlot.HELMET));
        assertEquals(0, s.damageCarryMilli().getOrDefault(PieceSlot.HELMET, 0));
    }

    @Test
    void emptyFrameHasBaseSpeedPenalty() {
        FrameEffects fx = rules.evaluate(poweredFrame());
        assertEquals(0.85, fx.speedMultiplier(), EPS);
        assertTrue(fx.canSprint());
        assertTrue(fx.fallDamageImmune());
        assertFalse(fx.canSwim());
        assertEquals(0.5, fx.knockbackResistance(), EPS);
        assertEquals(0.0, fx.protectionPoints(), EPS);
        assertEquals(EnergyState.NORMAL, fx.energyState());
    }

    @Test
    void servosCancelBasePenalty() {
        FrameEffects fx = rules.evaluate(servosFrame());
        assertEquals(1.02, fx.speedMultiplier(), EPS);
        assertTrue(fx.enabledModules().contains(ModuleType.SERVOS));
    }

    /**
     * I servomotori vanno in coppia (design moduli §5.3): con una gamba sola la velocita' e' quella di chi non li ha,
     * con due 1,02; con una delle due rotta di nuovo come senza, cioe' la penalita' di base e quella della gamba rotta.
     */
    @Test
    void servosNeedBothLegs() {
        FrameState s = poweredFrame();
        s.mount(scrap(PieceSlot.LEFT_LEG));
        s.mount(scrap(PieceSlot.RIGHT_LEG));
        assertEquals(ModuleInstaller.Reason.OK, s.installModule(PieceSlot.LEFT_LEG, ModuleType.SERVOS));
        assertEquals(0.85, rules.evaluate(s).speedMultiplier(), EPS, "one leg");
        assertEquals(Set.of(), rules.evaluate(s).enabledModules(), "one leg");
        assertFalse(rules.moduleWorks(s, PieceSlot.LEFT_LEG, ModuleType.SERVOS), "one leg");
        assertEquals(ModuleInstaller.Reason.OK, s.installModule(PieceSlot.RIGHT_LEG, ModuleType.SERVOS));
        assertEquals(1.02, rules.evaluate(s).speedMultiplier(), EPS, "both legs");
        assertTrue(rules.moduleWorks(s, PieceSlot.LEFT_LEG, ModuleType.SERVOS), "both legs");
        breakPiece(s, PieceSlot.RIGHT_LEG);
        assertEquals(0.85 * 0.85, rules.evaluate(s).speedMultiplier(), EPS, "one of them broken");
        assertEquals(Set.of(), rules.evaluate(s).enabledModules(), "one of them broken");
        assertFalse(rules.moduleWorks(s, PieceSlot.LEFT_LEG, ModuleType.SERVOS), "the intact leg of the two");
    }

    /**
     * I servomotori consumano solo quando ci si muove (design moduli §9): in 5 secondi fermi 10 RE, come senza;
     * camminando 65 (40 senza), correndo 125 (100 senza). Solo loro: un visore acceso si paga anche da fermi. Il costo
     * scritto negli effetti resta quello di un tick in movimento, e da fermi il modulo e' acceso lo stesso.
     */
    @Test
    void servosPayOnlyWhileMoving() {
        assertEquals(10, run(rules, poweredFrame(), Activity.IDLE, meter(), 100));
        assertEquals(40, run(rules, poweredFrame(), Activity.WALK, meter(), 100));
        assertEquals(100, run(rules, poweredFrame(), Activity.SPRINT, meter(), 100));
        FrameState s = servosFrame();
        assertEquals(10, run(rules, s, Activity.IDLE, meter(), 100), "servos, idle");
        assertEquals(65, run(rules, s, Activity.WALK, meter(), 100), "servos, walking");
        assertEquals(125, run(rules, s, Activity.SPRINT, meter(), 100), "servos, sprinting");
        assertEquals(250, rules.evaluate(s).moduleMilliRePerTick());
        assertEquals(Set.of(ModuleType.SERVOS), rules.evaluate(s).enabledModules());

        s.mount(scrap(PieceSlot.HELMET));
        assertEquals(ModuleInstaller.Reason.OK, s.installModule(PieceSlot.HELMET, ModuleType.NIGHT_VISION));
        s.activeToggles().add(ModuleType.NIGHT_VISION);
        assertEquals(25, run(rules, s, Activity.IDLE, meter(), 100), "servos and a lit night visor, idle");
        assertEquals(80, run(rules, s, Activity.WALK, meter(), 100), "servos and a lit night visor, walking");
    }

    /**
     * Un modulo oltre i posti del pezzo resta montato e spento (design moduli §5.1): conta l'ordine in cui i moduli
     * sono stati montati. Una gamba Rottame ha un posto: con servomotori e onda d'urto su tutte e due vanno i primi e
     * non la seconda, che non si puo' usare e non si paga; nel telaio rinforzato, che ha un posto in piu', vanno tutti
     * e due. Con l'ordine scambiato su una gamba sola nessuno dei due ha la sua coppia entro i posti. I posti sono
     * quelli della config delle regole.
     */
    @Test
    void modulesPastTheCapacityStayOff() {
        FrameState s = poweredFrame();
        List<ModuleType> both = List.of(ModuleType.SERVOS, ModuleType.SHOCKWAVE);
        for (PieceSlot leg : List.of(PieceSlot.LEFT_LEG, PieceSlot.RIGHT_LEG)) {
            s.mount(scrap(leg));
            s.restoreModules(leg, both);
        }
        assertLegs(s, "scrap legs", true, false);
        assertEquals(Set.of(ModuleType.SERVOS), rules.evaluate(s).operationalModules());
        assertEquals(1.02, rules.evaluate(s).speedMultiplier(), EPS);
        assertFalse(rules.canActivate(s, ModuleType.SHOCKWAVE));
        assertFalse(rules.use(s, ModuleType.SHOCKWAVE));
        assertEquals(cfg.energy.cellCapacity, s.cell().stored(), "RE paid for a module past the places");

        s.setReinforced(true);
        assertLegs(s, "scrap legs of a reinforced frame", true, true);
        assertEquals(Set.of(ModuleType.SERVOS, ModuleType.SHOCKWAVE), rules.evaluate(s).operationalModules());
        assertTrue(rules.use(s, ModuleType.SHOCKWAVE));
        assertEquals(cfg.energy.cellCapacity - 200, s.cell().stored());

        s.setReinforced(false);
        s.restoreModules(PieceSlot.RIGHT_LEG, List.of(ModuleType.SHOCKWAVE, ModuleType.SERVOS));
        assertEquals(List.of(new MountedModule(ModuleType.SERVOS, false),
                new MountedModule(ModuleType.SHOCKWAVE, false)), rules.modulesOn(s, PieceSlot.LEFT_LEG));
        assertEquals(List.of(new MountedModule(ModuleType.SHOCKWAVE, false),
                new MountedModule(ModuleType.SERVOS, false)), rules.modulesOn(s, PieceSlot.RIGHT_LEG));
        assertEquals(Set.of(), rules.evaluate(s).operationalModules());

        s.restoreModules(PieceSlot.RIGHT_LEG, both);
        ExoframesConfig tight = ExoframesConfig.defaults();
        tight.pieces.baseModuleSlots.put(PieceSlot.RIGHT_LEG, 0);
        assertEquals(Set.of(), new FrameRules(tight).evaluate(s).operationalModules(), "no places on one leg");
        assertEquals(both, s.modules().get(PieceSlot.RIGHT_LEG), "the modules are still mounted");
    }

    /** Le due gambe hanno, in quest'ordine, i servomotori e l'onda d'urto, che funzionano o no come detto. */
    private void assertLegs(FrameState s, String what, boolean servos, boolean shockwave) {
        for (PieceSlot leg : List.of(PieceSlot.LEFT_LEG, PieceSlot.RIGHT_LEG)) {
            assertEquals(List.of(new MountedModule(ModuleType.SERVOS, servos),
                    new MountedModule(ModuleType.SHOCKWAVE, shockwave)), rules.modulesOn(s, leg), what + ", " + leg);
        }
    }

    /**
     * I moduli in ordine sono gli stessi a cella piena, sotto il 10 %, vuota e senza cella, accesi o no: con l'energia
     * che viaggia accanto, chi li riceve distingue un modulo che non va da uno a cui manca energia (design moduli
     * §5.4). Quelli accesi invece spariscono, e sul pezzo nessuno funziona. Togliere un modulo a energia bassa cambia
     * questo insieme, e quindi gli effetti: da li' parte la sincronizzazione. Un pezzo rotto toglie i suoi.
     */
    @Test
    void operationalModulesIgnoreEnergy() {
        FrameState s = fullScrapSet();
        mountServos(s);
        assertEquals(ModuleInstaller.Reason.OK, s.installModule(PieceSlot.HELMET, ModuleType.NIGHT_VISION));
        assertEquals(ModuleInstaller.Reason.OK, s.installModule(PieceSlot.TORSO, ModuleType.JETPACK));
        assertEquals(ModuleInstaller.Reason.OK, s.installModule(PieceSlot.LEFT_ARM, ModuleType.HYDRAULIC_BLADE));
        Set<ModuleType> inOrder = Set.of(ModuleType.SERVOS, ModuleType.NIGHT_VISION, ModuleType.JETPACK,
                ModuleType.HYDRAULIC_BLADE);
        FrameEffects charged = rules.evaluate(s);
        assertEquals(inOrder, charged.operationalModules());
        assertEquals(Set.of(ModuleType.SERVOS), charged.enabledModules());
        assertTrue(rules.moduleWorks(s, PieceSlot.HELMET, ModuleType.NIGHT_VISION), "in order, even if switched off");
        assertFalse(rules.moduleWorks(s, PieceSlot.LEFT_ARM, ModuleType.JETPACK), "mounted elsewhere");

        int capacity = cfg.energy.cellCapacity;
        for (EnergyCell cell : new EnergyCell[] {new EnergyCell(capacity, 999), EnergyCell.empty(capacity), null}) {
            s.removeCell();
            if (cell != null) {
                s.insertCell(cell);
            }
            FrameEffects fx = rules.evaluate(s);
            String what = "energy " + fx.energyState();
            assertEquals(inOrder, fx.operationalModules(), what);
            assertEquals(Set.of(), fx.enabledModules(), what);
            for (PieceSlot slot : PieceSlot.values()) {
                for (MountedModule module : rules.modulesOn(s, slot)) {
                    assertFalse(module.works(), what + ", " + module.type() + " in " + slot);
                }
            }
        }

        s.insertCell(new EnergyCell(capacity, 999));
        FrameEffects low = rules.evaluate(s);
        assertTrue(s.uninstallModule(PieceSlot.LEFT_ARM, ModuleType.HYDRAULIC_BLADE));
        FrameEffects lowWithoutBlade = rules.evaluate(s);
        assertEquals(Set.of(ModuleType.SERVOS, ModuleType.NIGHT_VISION, ModuleType.JETPACK),
                lowWithoutBlade.operationalModules());
        assertNotEquals(low, lowWithoutBlade);
        breakPiece(s, PieceSlot.TORSO);
        assertEquals(Set.of(ModuleType.SERVOS, ModuleType.NIGHT_VISION), rules.evaluate(s).operationalModules());
    }

    /**
     * Il danno in piu' della lama c'e' solo finche' la lama si puo' usare (design moduli §11): 6, e 0 senza lama, sotto
     * il 10 %, senza i 10 RE di un colpo e a braccio rotto. Due lame danno 6 e non 12, e la seconda e' di scorta: 6
     * anche con un braccio rotto, 0 con tutti e due. Il numero e' quello della config.
     */
    @Test
    void bladeBonusOnlyWhileUsable() {
        FrameState s = poweredFrame();
        s.mount(scrap(PieceSlot.RIGHT_ARM));
        assertEquals(0.0, rules.evaluate(s).attackDamageBonus(), "no blade");
        assertEquals(ModuleInstaller.Reason.OK, s.installModule(PieceSlot.RIGHT_ARM, ModuleType.HYDRAULIC_BLADE));
        assertEquals(6.0, rules.evaluate(s).attackDamageBonus(), "one blade");
        s.insertCell(new EnergyCell(cfg.energy.cellCapacity, 999));
        assertEquals(0.0, rules.evaluate(s).attackDamageBonus(), "below 10 %");
        s.insertCell(new EnergyCell(50, 9));
        assertEquals(EnergyState.NORMAL, rules.evaluate(s).energyState());
        assertEquals(0.0, rules.evaluate(s).attackDamageBonus(), "9 RE, and a hit costs 10");
        s.insertCell(new EnergyCell(50, 10));
        assertEquals(6.0, rules.evaluate(s).attackDamageBonus(), "10 RE");

        s.insertCell(EnergyCell.full(cfg.energy.cellCapacity));
        s.mount(scrap(PieceSlot.LEFT_ARM));
        assertEquals(ModuleInstaller.Reason.OK, s.installModule(PieceSlot.LEFT_ARM, ModuleType.HYDRAULIC_BLADE));
        assertEquals(6.0, rules.evaluate(s).attackDamageBonus(), "two blades");
        breakPiece(s, PieceSlot.RIGHT_ARM);
        assertEquals(6.0, rules.evaluate(s).attackDamageBonus(), "two blades, one broken arm");
        breakPiece(s, PieceSlot.LEFT_ARM);
        assertEquals(0.0, rules.evaluate(s).attackDamageBonus(), "two broken arms");

        ExoframesConfig custom = ExoframesConfig.defaults();
        custom.modules.bladeBonusDamage = 3;
        s.mount(scrap(PieceSlot.LEFT_ARM));
        assertEquals(ModuleInstaller.Reason.OK, s.installModule(PieceSlot.LEFT_ARM, ModuleType.HYDRAULIC_BLADE));
        assertEquals(3.0, new FrameRules(custom).evaluate(s).attackDamageBonus(), "bladeBonusDamage 3");
    }

    @Test
    void brokenLegSlowsFurther() {
        FrameState s = poweredFrame();
        s.mount(scrap(PieceSlot.LEFT_LEG));
        s.mount(scrap(PieceSlot.RIGHT_LEG));
        breakPiece(s, PieceSlot.LEFT_LEG);
        assertEquals(0.85 * 0.85, rules.evaluate(s).speedMultiplier(), EPS);
        breakPiece(s, PieceSlot.RIGHT_LEG);
        assertEquals(0.85 * 0.85 * 0.85, rules.evaluate(s).speedMultiplier(), EPS);
    }

    @Test
    void fullScrapSetProtectsLikeIron() {
        assertEquals(15.0, rules.evaluate(fullScrapSet()).protectionPoints(), EPS);
        assertEquals(15, rules.evaluate(fullScrapSet()).armorPoints());
        assertEquals(15, rules.protectionPointsFor(Tier.SCRAP));
        assertEquals(30, rules.protectionPointsFor(Tier.PROTOTYPE));
    }

    @Test
    void brokenHelmetRemovesItsShare() {
        FrameState s = fullScrapSet();
        breakPiece(s, PieceSlot.HELMET);
        assertEquals(12.75, rules.evaluate(s).protectionPoints(), EPS);
    }

    @Test
    void lowEnergyDisablesModulesAndSprint() {
        FrameState s = new FrameState(cfg);
        s.insertCell(new EnergyCell(10_000, 500));
        mountServos(s);
        s.mount(scrap(PieceSlot.HELMET));
        s.installModule(PieceSlot.HELMET, ModuleType.NIGHT_VISION);
        s.activeToggles().add(ModuleType.NIGHT_VISION);
        FrameEffects fx = rules.evaluate(s);
        assertEquals(EnergyState.LOW, fx.energyState());
        assertFalse(fx.canSprint());
        assertTrue(fx.enabledModules().isEmpty());
        assertEquals(0, fx.moduleMilliRePerTick());
        assertEquals(0.85, fx.speedMultiplier(), EPS);
    }

    @Test
    void emptyEnergyHalvesProtection() {
        FrameState s = fullScrapSet();
        s.removeCell();
        s.insertCell(EnergyCell.empty(cfg.energy.cellCapacity));
        FrameEffects fx = rules.evaluate(s);
        assertEquals(EnergyState.EMPTY, fx.energyState());
        assertEquals(7.5, fx.protectionPoints(), EPS);
        assertEquals(0.85 * 0.30, fx.speedMultiplier(), EPS);
    }

    @Test
    void shockwaveNeedsBothLegs() {
        FrameState s = poweredFrame();
        s.mount(scrap(PieceSlot.LEFT_LEG));
        assertEquals(ModuleInstaller.Reason.OK, s.installModule(PieceSlot.LEFT_LEG, ModuleType.SHOCKWAVE));
        assertFalse(rules.moduleOperational(s, ModuleType.SHOCKWAVE));
        s.mount(scrap(PieceSlot.RIGHT_LEG));
        assertEquals(ModuleInstaller.Reason.OK, s.installModule(PieceSlot.RIGHT_LEG, ModuleType.SHOCKWAVE));
        assertTrue(rules.moduleOperational(s, ModuleType.SHOCKWAVE));
        breakPiece(s, PieceSlot.RIGHT_LEG);
        assertFalse(rules.moduleOperational(s, ModuleType.SHOCKWAVE));
        // evento all'atterraggio: mai abilitato per tick, quindi nessun costo continuo
        assertFalse(rules.evaluate(s).enabledModules().contains(ModuleType.SHOCKWAVE));
    }

    @Test
    void swappingPieceDropsItsModules() {
        FrameState s = poweredFrame();
        s.mount(Piece.fresh(PieceSlot.TORSO, Tier.ARMORED, cfg.tiers));
        assertEquals(ModuleInstaller.Reason.OK, s.installModule(PieceSlot.TORSO, ModuleType.ENERGY_SHIELD));
        s.activeToggles().add(ModuleType.ENERGY_SHIELD);
        assertTrue(rules.evaluate(s).enabledModules().contains(ModuleType.ENERGY_SHIELD));

        s.unmount(PieceSlot.TORSO);
        s.mount(scrap(PieceSlot.TORSO));

        assertFalse(rules.evaluate(s).enabledModules().contains(ModuleType.ENERGY_SHIELD));
        assertTrue(s.modules().getOrDefault(PieceSlot.TORSO, List.of()).isEmpty());
        assertFalse(s.activeToggles().contains(ModuleType.ENERGY_SHIELD));
    }

    @Test
    void takeModulesHandsBackTheSlotModules() {
        FrameState s = poweredFrame();
        s.mount(scrap(PieceSlot.HELMET));
        s.installModule(PieceSlot.HELMET, ModuleType.NIGHT_VISION);
        s.activeToggles().add(ModuleType.NIGHT_VISION);
        assertEquals(List.of(ModuleType.NIGHT_VISION), s.takeModules(PieceSlot.HELMET));
        assertTrue(s.modules().getOrDefault(PieceSlot.HELMET, List.of()).isEmpty());
        assertFalse(s.activeToggles().contains(ModuleType.NIGHT_VISION));
        assertEquals(List.of(), s.takeModules(PieceSlot.HELMET));
    }

    @Test
    void tickChargesActiveModules() {
        FrameState s = poweredFrame();
        s.mount(scrap(PieceSlot.HELMET));
        s.installModule(PieceSlot.HELMET, ModuleType.NIGHT_VISION);
        s.activeToggles().add(ModuleType.NIGHT_VISION);
        EnergyMeter meter = new EnergyMeter(EnergyRates.from(cfg.energy));
        assertEquals(5, run(rules, s, Activity.IDLE, meter, 20));
        assertEquals(cfg.energy.cellCapacity - 5, s.cell().stored());
    }

    @Test
    void brokenTorsoRaisesConsumption() {
        FrameState s = poweredFrame();
        s.mount(scrap(PieceSlot.TORSO));
        breakPiece(s, PieceSlot.TORSO);
        assertEquals(1.25, rules.evaluate(s).consumptionMultiplier(), EPS);
        EnergyMeter meter = new EnergyMeter(EnergyRates.from(cfg.energy));
        assertEquals(10, run(rules, s, Activity.WALK, meter, 20));
    }

    @Test
    void brokenTorsoRaisesPerUseCost() {
        FrameState s = shockwaveFrame();
        s.mount(scrap(PieceSlot.TORSO));
        breakPiece(s, PieceSlot.TORSO);
        assertTrue(rules.use(s, ModuleType.SHOCKWAVE));
        assertEquals(cfg.energy.cellCapacity - 250, s.cell().stored());

        // 240 RE su 1 000: stato NORMAL, bastano per i 200 di base ma non per i 250 con il torso rotto
        s.insertCell(new EnergyCell(1_000, 240));
        assertFalse(rules.canActivate(s, ModuleType.SHOCKWAVE));
        assertFalse(rules.use(s, ModuleType.SHOCKWAVE));
        assertEquals(240, s.cell().stored());
    }

    @Test
    void heldModuleCostFollowsBrokenTorso() {
        FrameState s = poweredFrame();
        s.mount(scrap(PieceSlot.TORSO));
        breakPiece(s, PieceSlot.TORSO);
        s.mount(Piece.fresh(PieceSlot.RIGHT_ARM, Tier.ARMORED, cfg.tiers));
        assertEquals(ModuleInstaller.Reason.OK, s.installModule(PieceSlot.RIGHT_ARM, ModuleType.DRILL));
        EnergyMeter meter = meter();
        // (100 + 1 250) milliRE x 1.25 = 1 687.5 -> 1 688 per tick: 33 RE in 20 tick, 760 di riporto
        assertEquals(33, run(rules, s, Activity.IDLE, meter, FrameContext.NONE, Set.of(ModuleType.DRILL), 20));
        assertEquals(760, meter.carryMilliRe());
    }

    @Test
    void perUseCostEqualToChargeIsAllowed() {
        FrameState s = shockwaveFrame();
        s.insertCell(new EnergyCell(1_000, 200));
        assertTrue(rules.canActivate(s, ModuleType.SHOCKWAVE));
        assertTrue(rules.use(s, ModuleType.SHOCKWAVE));
        assertEquals(0, s.cell().stored());
    }

    @Test
    void bladeUseDrainsItsCost() {
        FrameState s = poweredFrame();
        s.mount(scrap(PieceSlot.RIGHT_ARM));
        assertEquals(ModuleInstaller.Reason.OK, s.installModule(PieceSlot.RIGHT_ARM, ModuleType.HYDRAULIC_BLADE));
        assertTrue(rules.use(s, ModuleType.HYDRAULIC_BLADE));
        assertEquals(cfg.energy.cellCapacity - 10, s.cell().stored());
    }

    @Test
    void brokenTorsoJumpCostIsRounded() {
        ExoframesConfig custom = ExoframesConfig.defaults();
        custom.energy.jumpCost = 17;
        FrameRules customRules = new FrameRules(custom);
        FrameState s = new FrameState(custom);
        s.insertCell(EnergyCell.full(custom.energy.cellCapacity));
        s.mount(Piece.fresh(PieceSlot.TORSO, Tier.SCRAP, custom.tiers));
        breakPiece(s, PieceSlot.TORSO);
        // 17 x 1.25 = 21.25: arrotondato a 21
        assertEquals(21, customRules.jump(s, new EnergyMeter(EnergyRates.from(custom.energy))));
    }

    @Test
    void rulesFollowTheConfig() {
        ExoframesConfig custom = ExoframesConfig.defaults();
        custom.modules.costPerSecond.put(ModuleType.REBREATHER, 10);
        custom.modules.costPerSecond.put(ModuleType.JETPACK, 20);
        custom.modules.costPerUse.put(ModuleType.SHOCKWAVE, 50);
        custom.energy.jumpCost = 30;
        custom.energy.lowThreshold = 0.5;
        custom.damage.brokenTorsoConsumptionMultiplier = 2.0;
        FrameRules customRules = new FrameRules(custom);

        FrameState s = new FrameState(custom);
        s.insertCell(EnergyCell.full(custom.energy.cellCapacity));
        for (PieceSlot slot : PieceSlot.values()) {
            s.mount(Piece.fresh(slot, Tier.SCRAP, custom.tiers));
        }
        assertEquals(ModuleInstaller.Reason.OK, s.installModule(PieceSlot.HELMET, ModuleType.REBREATHER));
        assertEquals(ModuleInstaller.Reason.OK, s.installModule(PieceSlot.TORSO, ModuleType.JETPACK));
        assertEquals(ModuleInstaller.Reason.OK, s.installModule(PieceSlot.LEFT_LEG, ModuleType.SHOCKWAVE));
        assertEquals(ModuleInstaller.Reason.OK, s.installModule(PieceSlot.RIGHT_LEG, ModuleType.SHOCKWAVE));
        EnergyRates rates = EnergyRates.from(custom.energy);

        // respiratore sott'acqua: 2 + 10 RE/s
        assertEquals(12, run(customRules, s, Activity.IDLE, new EnergyMeter(rates), new FrameContext(true), Set.of(),
                20));
        // jetpack tenuto: 2 + 20 RE/s
        assertEquals(22, run(customRules, s, Activity.IDLE, new EnergyMeter(rates), FrameContext.NONE,
                Set.of(ModuleType.JETPACK), 20));
        assertEquals(30, customRules.jump(s, new EnergyMeter(rates)));
        int before = s.cell().stored();
        assertTrue(customRules.use(s, ModuleType.SHOCKWAVE));
        assertEquals(before - 50, s.cell().stored());

        // soglia LOW al 50 %: 4 000 su 10 000 non basta per attivare
        s.insertCell(new EnergyCell(custom.energy.cellCapacity, 4_000));
        assertFalse(customRules.canActivate(s, ModuleType.SHOCKWAVE));
        s.insertCell(EnergyCell.full(custom.energy.cellCapacity));

        // torso rotto: moltiplicatore 2.0 su attivita', moduli, salto e costi a uso
        breakPiece(s, PieceSlot.TORSO);
        assertEquals(2.0, customRules.evaluate(s).consumptionMultiplier(), EPS);
        assertEquals(16, run(customRules, s, Activity.WALK, new EnergyMeter(rates), 20));
        assertEquals(60, customRules.jump(s, new EnergyMeter(rates)));
        before = s.cell().stored();
        assertTrue(customRules.use(s, ModuleType.SHOCKWAVE));
        assertEquals(before - 100, s.cell().stored());
    }

    @Test
    void shockwaveOnLeftLegOnlyIsNotOperational() {
        FrameState s = poweredFrame();
        s.mount(scrap(PieceSlot.LEFT_LEG));
        s.mount(scrap(PieceSlot.RIGHT_LEG));
        assertEquals(ModuleInstaller.Reason.OK, s.installModule(PieceSlot.LEFT_LEG, ModuleType.SHOCKWAVE));
        assertFalse(rules.moduleOperational(s, ModuleType.SHOCKWAVE));
    }

    @Test
    void fullIndustrialSetProtectsLikeDiamond() {
        FrameEffects fx = rules.evaluate(fullSet(Tier.INDUSTRIAL));
        assertEquals(15 * 1.333, fx.protectionPoints(), EPS); // 19,995: l'attributo vanilla (floor) darebbe 19
        assertEquals(20, fx.armorPoints());
    }

    @Test
    void fullArmoredSetIsDiamondPlusThirtyPercent() {
        FrameEffects fx = rules.evaluate(fullSet(Tier.ARMORED));
        assertEquals(15 * 1.733, fx.protectionPoints(), EPS); // 25,995
        assertEquals(26, fx.armorPoints());
    }

    @Test
    void fullNetheriteSetHas24ArmorPoints() {
        assertEquals(24, rules.evaluate(fullSet(Tier.NETHERITE)).armorPoints());
    }

    @Test
    void fullPrototypeSetHas30ArmorPoints() {
        assertEquals(30, rules.evaluate(fullSet(Tier.PROTOTYPE)).armorPoints());
    }

    /**
     * Set misto, calcolato a mano con le quote e i moltiplicatori di default:
     * elmo PROTOTYPE 0,15 x 15 x 2,000 = 4,5; torso ARMORED 0,30 x 15 x 1,733 = 7,7985;
     * braccia INDUSTRIAL 2 x 0,125 x 15 x 1,333 = 4,99875; gambe NETHERITE 2 x 0,15 x 15 x 1,600 = 7,2;
     * totale 24,49725 → 24 punti armatura.
     */
    @Test
    void mixedTierSetHas24ArmorPoints() {
        FrameState s = poweredFrame();
        s.mount(Piece.fresh(PieceSlot.HELMET, Tier.PROTOTYPE, cfg.tiers));
        s.mount(Piece.fresh(PieceSlot.TORSO, Tier.ARMORED, cfg.tiers));
        s.mount(Piece.fresh(PieceSlot.LEFT_ARM, Tier.INDUSTRIAL, cfg.tiers));
        s.mount(Piece.fresh(PieceSlot.RIGHT_ARM, Tier.INDUSTRIAL, cfg.tiers));
        s.mount(Piece.fresh(PieceSlot.LEFT_LEG, Tier.NETHERITE, cfg.tiers));
        s.mount(Piece.fresh(PieceSlot.RIGHT_LEG, Tier.NETHERITE, cfg.tiers));
        FrameEffects fx = rules.evaluate(s);
        assertEquals(24.49725, fx.protectionPoints(), EPS);
        assertEquals(24, fx.armorPoints());
        assertEquals(EnergyState.NORMAL, fx.energyState());
    }

    @Test
    void frameWithoutCellIsEmptyAndTickDrainsNothing() {
        FrameState s = new FrameState(cfg);
        for (PieceSlot slot : PieceSlot.values()) {
            s.mount(scrap(slot));
        }
        mountServos(s);
        FrameEffects fx = rules.evaluate(s);
        assertEquals(EnergyState.EMPTY, fx.energyState());
        assertTrue(fx.enabledModules().isEmpty());
        assertEquals(7.5, fx.protectionPoints(), EPS);
        assertEquals(0.85 * 0.30, fx.speedMultiplier(), EPS);
        EnergyMeter meter = new EnergyMeter(EnergyRates.from(cfg.energy));
        assertEquals(0, rules.tick(s, Activity.SPRINT, meter));
        assertEquals(0, run(rules, s, Activity.WALK, meter, 20));
    }

    /** I numeri che i tre moltiplicatori del pesante cambiano. */
    private record Tripled(double protection, double speed, double consumption) {
    }

    /** Sei pezzi Rottame integri e la cella data, su un telaio senza pezzi. */
    private void fit(FrameState s, EnergyCell cell) {
        for (PieceSlot slot : PieceSlot.values()) {
            s.mount(scrap(slot));
        }
        s.insertCell(cell);
    }

    /** Un telaio della corporatura data con sei pezzi Rottame e la cella piena. */
    private FrameState fullScrapSet(FrameBuild build) {
        FrameState s = new FrameState(cfg, build);
        fit(s, EnergyCell.full(cfg.energy.cellCapacity));
        return s;
    }

    /**
     * Il pesante accanto al telaio di oggi (design exoframe pesante §12.5): cambiano la protezione, la velocita', i
     * consumi e il bonus della portata, che e' della corporatura qualunque siano energia e pezzi (§3.4), e nient'altro.
     */
    @Test
    void heavyDiffersFromTodayOnlyInItsOwnNumbers() {
        assertHeavyAndToday("no pieces nor cell", s -> {
        }, new Tripled(0, 0.165, 3), new Tripled(0, 0.255, 1));
        assertHeavyAndToday("six pieces and an empty cell", s -> fit(s, EnergyCell.empty(cfg.energy.cellCapacity)),
                new Tripled(15, 0.165, 3), new Tripled(7.5, 0.255, 1));
        assertHeavyAndToday("six pieces and a full cell", s -> fit(s, EnergyCell.full(cfg.energy.cellCapacity)),
                new Tripled(30, 0.55, 3), new Tripled(15, 0.85, 1));
        assertHeavyAndToday("both legs broken and a full cell", s -> {
            fit(s, EnergyCell.full(cfg.energy.cellCapacity));
            breakPiece(s, PieceSlot.LEFT_LEG);
            breakPiece(s, PieceSlot.RIGHT_LEG);
        }, new Tripled(30, 0.397375, 3), new Tripled(10.5, 0.614125, 1));
        assertHeavyAndToday("torso broken and a full cell", s -> {
            fit(s, EnergyCell.full(cfg.energy.cellCapacity));
            breakPiece(s, PieceSlot.TORSO);
        }, new Tripled(30, 0.55, 3.75), new Tripled(10.5, 0.85, 1.25));
    }

    /**
     * Un pesante e un telaio di oggi preparati allo stesso modo: ciascuno ha i numeri dati; il pesante ha il bonus
     * della portata, il telaio di oggi 0 esatto (con un bonus diverso da 0 i suoi attributi non sarebbero piu' quelli
     * di oggi); tutti gli altri effetti sono uguali.
     */
    private void assertHeavyAndToday(String what, Consumer<FrameState> prepare, Tripled heavyNumbers,
            Tripled todayNumbers) {
        FrameState heavy = new FrameState(cfg, FrameBuild.HEAVY);
        FrameState today = new FrameState(cfg, FrameBuild.STANDARD);
        prepare.accept(heavy);
        prepare.accept(today);
        FrameEffects heavyFx = rules.evaluate(heavy);
        FrameEffects todayFx = rules.evaluate(today);
        assertNumbers(what + ", today's frame", todayNumbers, todayFx);
        assertNumbers(what + ", the heavy", heavyNumbers, heavyFx);
        assertEquals(1.25, heavyFx.blockReachBonus(), EPS, what + ": heavy block reach bonus");
        assertEquals(1.5, heavyFx.entityReachBonus(), EPS, what + ": heavy entity reach bonus");
        assertEquals(0.0, todayFx.blockReachBonus(), what + ": block reach bonus of today's frame");
        assertEquals(0.0, todayFx.entityReachBonus(), what + ": entity reach bonus of today's frame");
        FrameEffects todayWithTheHeavysNumbers = new FrameEffects(heavyFx.speedMultiplier(), todayFx.canSprint(),
                todayFx.fallDamageImmune(), todayFx.knockbackResistance(), todayFx.canSwim(),
                heavyFx.protectionPoints(), todayFx.toughness(), todayFx.enabledModules(),
                todayFx.moduleMilliRePerTick(), heavyFx.consumptionMultiplier(), todayFx.energyState(),
                heavyFx.blockReachBonus(), heavyFx.entityReachBonus(), todayFx.operationalModules(),
                todayFx.attackDamageBonus());
        assertEquals(todayWithTheHeavysNumbers, heavyFx, what + ": the heavy differs beyond its own numbers");
    }

    /** Protezione, velocita' e consumi degli effetti, tutti e tre nel messaggio se piu' d'uno e' sbagliato. */
    private static void assertNumbers(String what, Tripled expected, FrameEffects fx) {
        assertAll(what,
                () -> assertEquals(expected.protection(), fx.protectionPoints(), EPS, "protection points"),
                () -> assertEquals(expected.speed(), fx.speedMultiplier(), EPS, "speed multiplier"),
                () -> assertEquals(expected.consumption(), fx.consumptionMultiplier(), EPS, "consumption multiplier"));
    }

    /**
     * Il tetto di 30 punti del pesante viene prima della riduzione a cella vuota (design exoframe pesante §12.1): 30 e
     * non 45 con sei pezzi, 15 e non 22,5 a cella vuota, ancora 30 senza il torso; sotto il tetto vale il per 3. Il
     * telaio di oggi non ha un tetto.
     */
    @Test
    void heavyProtectionStopsAtThirtyBeforeTheEmptyCell() {
        FrameState s = fullScrapSet(FrameBuild.HEAVY);
        assertEquals(30.0, rules.evaluate(s).protectionPoints(), EPS, "six pieces");
        s.insertCell(EnergyCell.empty(cfg.energy.cellCapacity));
        assertEquals(15.0, rules.evaluate(s).protectionPoints(), EPS, "six pieces and an empty cell");
        s.insertCell(EnergyCell.full(cfg.energy.cellCapacity));
        s.unmount(PieceSlot.TORSO);
        assertEquals(30.0, rules.evaluate(s).protectionPoints(), EPS, "no torso");
        s.unmount(PieceSlot.HELMET);
        assertEquals(24.75, rules.evaluate(s).protectionPoints(), EPS, "no torso nor helmet");
        assertEquals(25, rules.evaluate(s).armorPoints(), "no torso nor helmet");

        FrameState torsoOnly = new FrameState(cfg, FrameBuild.HEAVY);
        torsoOnly.insertCell(EnergyCell.full(cfg.energy.cellCapacity));
        torsoOnly.mount(scrap(PieceSlot.TORSO));
        assertEquals(13.5, rules.evaluate(torsoOnly).protectionPoints(), EPS, "torso only");
        assertEquals(14, rules.evaluate(torsoOnly).armorPoints(), "torso only");

        ExoframesConfig strongScrap = ExoframesConfig.defaults();
        strongScrap.tiers.protectionMultiplier.put(Tier.SCRAP, 3.0);
        FrameRules strongRules = new FrameRules(strongScrap);
        assertEquals(45.0, strongRules.evaluate(fullScrapSet(FrameBuild.STANDARD)).protectionPoints(), EPS,
                "today's frame with SCRAP at 3.0");
        assertEquals(30.0, strongRules.evaluate(fullScrapSet(FrameBuild.HEAVY)).protectionPoints(), EPS,
                "the heavy with SCRAP at 3.0");
    }

    /**
     * La penalita' di base del pesante (design exoframe pesante §12.3): prima le quattro righe della tabella del
     * design, base, moltiplicatore e velocita' con sei pezzi e la cella piena; poi, con ogni base e con un
     * moltiplicatore da 1 in su, il pesante non e' mai piu' svelto del telaio di oggi e non va mai sotto zero.
     */
    @Test
    void heavyBasePenaltyNeverMakesItFasterThanToday() {
        double[][] rows = {{0.15, 3, 0.55}, {0.50, 3, 0.25}, {0.90, 3, 0.10}, {0.15, 0.5, 0.925}};
        for (double[] row : rows) {
            assertEquals(row[2], speed(FrameBuild.HEAVY, row[0], row[1]), EPS,
                    "base penalty " + row[0] + ", multiplier " + row[1]);
        }

        for (double base : new double[] {0, 0.15, 0.5, 0.75, 0.9, 1}) {
            for (double multiplier : new double[] {1, 3, 10}) {
                String what = "base penalty " + base + ", multiplier " + multiplier;
                double today = speed(FrameBuild.STANDARD, base, multiplier);
                assertEquals(1.0 - base, today, EPS, what + ": today's frame");
                double heavy = speed(FrameBuild.HEAVY, base, multiplier);
                assertTrue(heavy >= 0.0 && heavy <= today, what + ": heavy " + heavy + ", today " + today);
            }
        }
    }

    /**
     * La velocita' di un telaio con sei pezzi e la cella piena, con {@code frame.baseSpeedPenalty} e
     * {@code heavy.speedPenaltyMultiplier} dati.
     */
    private double speed(FrameBuild build, double basePenalty, double multiplier) {
        ExoframesConfig custom = ExoframesConfig.defaults();
        custom.frame.baseSpeedPenalty = basePenalty;
        custom.heavy.speedPenaltyMultiplier = multiplier;
        return new FrameRules(custom).evaluate(fullScrapSet(build)).speedMultiplier();
    }

    /**
     * I tre moltiplicatori del pesante vengono dalla config, ciascuno al suo posto, e il telaio di oggi non li legge
     * (design exoframe pesante §12.4). Premessa: sono diversi fra loro e da 3, cosi' uno scambio o un numero fisso si
     * vedono; con la protezione per 1,5 il tetto di 30 non si tocca.
     */
    @Test
    void heavyReadsItsMultipliersFromTheConfig() {
        ExoframesConfig custom = ExoframesConfig.defaults();
        custom.heavy.protectionMultiplier = 1.5;
        custom.heavy.consumptionMultiplier = 5.0;
        custom.heavy.speedPenaltyMultiplier = 2.0;
        assertEquals(4, DoubleStream.of(custom.heavy.protectionMultiplier, custom.heavy.consumptionMultiplier,
                custom.heavy.speedPenaltyMultiplier, 3.0).distinct().count(), "the multipliers are not all different");
        FrameRules customRules = new FrameRules(custom);

        FrameState heavy = fullScrapSet(FrameBuild.HEAVY);
        assertNumbers("the heavy", new Tripled(22.5, 0.70, 5), customRules.evaluate(heavy));
        assertEquals(75, customRules.jump(heavy, meter()), "RE of a jump of the heavy");
        heavy.installModule(PieceSlot.LEFT_LEG, ModuleType.SHOCKWAVE);
        heavy.installModule(PieceSlot.RIGHT_LEG, ModuleType.SHOCKWAVE);
        int before = heavy.cell().stored();
        assertTrue(customRules.use(heavy, ModuleType.SHOCKWAVE), "shockwave refused");
        assertEquals(1_000, before - heavy.cell().stored(), "RE of a shockwave of the heavy");

        FrameState today = fullScrapSet(FrameBuild.STANDARD);
        assertNumbers("today's frame", new Tripled(15, 0.85, 1), customRules.evaluate(today));
        assertEquals(15, customRules.jump(today, meter()), "RE of a jump of today's frame");
    }
}
