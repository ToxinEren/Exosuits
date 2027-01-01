package com.toxineren.exoframes.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.toxineren.exoframes.client.HudModel.Paint;
import com.toxineren.exoframes.compat.FrameIndicators;
import com.toxineren.exoframes.core.armor.Piece;
import com.toxineren.exoframes.core.armor.PieceCondition;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.armor.Tier;
import com.toxineren.exoframes.core.config.ExoframesConfig;
import com.toxineren.exoframes.core.energy.EnergyCell;
import com.toxineren.exoframes.core.energy.EnergyState;
import com.toxineren.exoframes.core.frame.FrameState;
import com.toxineren.exoframes.core.frame.HudLevel;
import com.toxineren.exoframes.core.module.ModuleStatus;
import com.toxineren.exoframes.core.module.ModuleType;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;

/**
 * Che cosa disegna l'HUD ({@link HudModel}, design §5.12): percentuale e riempimento per difetto, il colore
 * dell'energia dallo stato del server, l'avviso che lampeggia dal tick del cambio, la sagoma con la legenda, che e'
 * anche quella della stazione, le celle di scorta, le righe della barra e i contorni, e nessun colore dei testi e dei
 * bordi magenta per i controlli degli scatti (quelli dei disegni li controlla HudLayoutTest sulla texture). Poi la
 * striscia dei moduli (design moduli §8): quando c'e', quali riquadri ha e come si disegna ogni stato.
 */
class HudModelTest {

    private static final Optional<EnergyState> NORMAL = Optional.of(EnergyState.NORMAL);
    private static final Optional<EnergyState> LOW = Optional.of(EnergyState.LOW);
    private static final Optional<EnergyState> EMPTY = Optional.of(EnergyState.EMPTY);
    /** Prima del primo pacchetto con gli indicatori. */
    private static final Optional<EnergyState> NO_INDICATORS = Optional.empty();
    /** La durata massima del Rottame nella config predefinita. */
    private static final int SCRAP_MAX = 180;

    @Test
    void percentRoundsDownAndTheBarFollowsTheCharge() {
        HudModel model = model(HudLevel.FULL, withCell(10_000, 7_429), NORMAL, 0, 0);
        assertTrue(model.hasCell());
        assertEquals(74, model.percent());
        assertEquals(45, model.fillWidth());
        assertCharge(10_000, 10_000, 100, 61);
        assertCharge(10_000, 0, 0, 0);
        assertCharge(10_000, 1, 0, 0);
        assertCharge(20_000, 19_999, 99, 60);
        // il costruttore tiene la percentuale in [0, 100] e il riempimento in [0, FILL_MAX]
        assertThrows(IllegalArgumentException.class, () -> charge(101, 0));
        assertThrows(IllegalArgumentException.class, () -> charge(-1, 0));
        assertThrows(IllegalArgumentException.class, () -> charge(100, HudModel.FILL_MAX + 1));
        assertThrows(IllegalArgumentException.class, () -> charge(0, -1));
    }

    @Test
    void energyColourFollowsTheServerState() {
        assertEquals(0xFF55FF55, HudModel.energyColor(NORMAL));
        assertEquals(0xFFFF5555, HudModel.energyColor(LOW));
        assertEquals(0xFF8A8A8A, HudModel.energyColor(EMPTY));
        assertEquals(0xFFFFFFFF, HudModel.energyColor(NO_INDICATORS));
        assertEquals(0xFFFF5555, model(HudLevel.FULL, withCell(10_000, 5_000), LOW, 0, 0).energyColor());
    }

    @Test
    void lowWarningBlinksEveryHalfSecondFromTheChange() {
        for (long t = 0; t <= 9; t++) {
            assertTrue(HudModel.warningOn(LOW, t), "LOW after " + t + " ticks");
        }
        for (long t = 10; t <= 19; t++) {
            assertFalse(HudModel.warningOn(LOW, t), "LOW after " + t + " ticks");
        }
        assertTrue(HudModel.warningOn(LOW, 20));
        assertFalse(HudModel.warningOn(LOW, 39));
        for (long t : new long[] {0, 10, 15}) {
            assertTrue(HudModel.warningOn(EMPTY, t), "EMPTY after " + t + " ticks");
            assertFalse(HudModel.warningOn(NORMAL, t), "NORMAL after " + t + " ticks");
            assertFalse(HudModel.warningOn(NO_INDICATORS, t), "no indicators after " + t + " ticks");
        }

        FrameState state = withCell(10_000, 500);
        // nel mezzo secondo spento il posto dell'avviso resta: la percentuale non salta due volte al secondo
        HudModel low = model(HudLevel.FULL, state, LOW, 0, 15);
        assertTrue(low.warningSlot());
        assertFalse(low.warningOn());
        HudModel empty = model(HudLevel.FULL, state, EMPTY, 0, 15);
        assertTrue(empty.warningSlot());
        assertTrue(empty.warningOn());
        for (Optional<EnergyState> energy : List.of(NORMAL, NO_INDICATORS)) {
            HudModel model = model(HudLevel.FULL, state, energy, 0, 15);
            assertFalse(model.warningSlot(), "warning slot with " + energy);
            assertFalse(model.warningOn(), "warning with " + energy);
        }
    }

    @Test
    void blinkRestartsWhenTheStateChanges() {
        assertEquals(0, HudModel.ticksInState(NO_INDICATORS, LOW, 99));
        assertEquals(1, HudModel.ticksInState(LOW, LOW, 0));
        assertEquals(8, HudModel.ticksInState(LOW, LOW, 7));
        assertEquals(0, HudModel.ticksInState(LOW, NORMAL, 30));
        assertEquals(0, HudModel.ticksInState(NORMAL, LOW, 30));
        assertEquals(0, HudModel.ticksInState(LOW, EMPTY, 5));
        assertEquals(5, HudModel.ticksInState(NO_INDICATORS, NO_INDICATORS, 4));
    }

    @Test
    void silhouetteColoursFollowTheLegend() {
        FrameState state = withCell(10_000, 5_000);
        state.mount(piece(PieceSlot.HELMET, 180));
        state.mount(piece(PieceSlot.TORSO, 90));
        state.mount(piece(PieceSlot.LEFT_ARM, 26));
        state.mount(piece(PieceSlot.RIGHT_ARM, 0));
        Map<PieceSlot, Paint> silhouette = model(HudLevel.FULL, state, NORMAL, 0, 0).silhouette();

        assertEquals(List.of(PieceSlot.values()), new ArrayList<>(silhouette.keySet()), "the six slots");
        assertEquals(new Paint(0xFF55FF55, 0xFF1C551C), silhouette.get(PieceSlot.HELMET), "intact helmet");
        assertEquals(new Paint(0xFFFFFF55, 0xFF55551C), silhouette.get(PieceSlot.TORSO), "damaged torso");
        assertEquals(new Paint(0xFFFF5555, 0xFF551C1C), silhouette.get(PieceSlot.LEFT_ARM), "critical left arm");
        assertEquals(new Paint(0xFF8A8A8A, 0xFF2E2E2E), silhouette.get(PieceSlot.RIGHT_ARM), "broken right arm");
        assertEquals(new Paint(0x5A000000, 0xFF464646), silhouette.get(PieceSlot.LEFT_LEG), "unmounted left leg");
        assertEquals(new Paint(0x5A000000, 0xFF464646), silhouette.get(PieceSlot.RIGHT_LEG), "unmounted right leg");
        assertThrows(UnsupportedOperationException.class, () -> silhouette.remove(PieceSlot.HELMET));

        assertEquals(0xFF55FF55, HudModel.conditionColor(PieceCondition.INTACT));
        assertEquals(0xFFFFFF55, HudModel.conditionColor(PieceCondition.DAMAGED));
        assertEquals(0xFFFF5555, HudModel.conditionColor(PieceCondition.CRITICAL));
        assertEquals(0xFF8A8A8A, HudModel.conditionColor(PieceCondition.BROKEN));
        // una legenda sola: la stazione prende la sua da qui (design §5.3 e §5.12)
        for (PieceCondition condition : PieceCondition.values()) {
            assertEquals(HudModel.conditionColor(condition), StationLayout.conditionColor(condition),
                    "the station's colour of " + condition);
        }
    }

    @Test
    void barOnlyCarriesNoSilhouette() {
        FrameState state = withCell(10_000, 7_429);
        state.mount(piece(PieceSlot.HELMET, 0));
        state.mount(piece(PieceSlot.TORSO, 180));
        HudModel model = model(HudLevel.BAR_ONLY, state, NORMAL, 2, 0);
        assertEquals(HudLevel.BAR_ONLY, model.level());
        assertTrue(model.silhouette().isEmpty(), "silhouette " + model.silhouette());
        assertEquals(74, model.percent());
        assertEquals(45, model.fillWidth());
        assertEquals(2, model.spareCells());

        assertSame(HudModel.NONE, model(HudLevel.NONE, null, NO_INDICATORS, 0, 0));
        assertEquals(HudLevel.NONE, HudModel.NONE.level());
        // con un livello da disegnare lo stato serve
        assertThrows(NullPointerException.class, () -> model(HudLevel.BAR_ONLY, null, NORMAL, 0, 0));
    }

    @Test
    void noCellMeansNoPercentAndNoBar() {
        FrameState state = new FrameState(ExoframesConfig.defaults());
        state.mount(piece(PieceSlot.HELMET, 180));
        // senza cella il server manda EMPTY
        HudModel model = model(HudLevel.FULL, state, EMPTY, 0, 0);
        assertFalse(model.hasCell());
        assertEquals(0, model.percent());
        assertEquals(0, model.fillWidth());
        assertEquals(0xFF8A8A8A, model.energyColor());
        assertTrue(model.warningSlot());
        assertTrue(model.warningOn());
    }

    @Test
    void spareCellsAreWhiteOrGreyAtZero() {
        FrameState state = withCell(10_000, 5_000);
        assertEquals(0xFF8A8A8A, model(HudLevel.FULL, state, NORMAL, 0, 0).spareColor());
        HudModel three = model(HudLevel.FULL, state, NORMAL, 3, 0);
        assertEquals(0xFFFFFFFF, three.spareColor());
        assertEquals(3, three.spareCells());
        assertThrows(IllegalArgumentException.class, () -> model(HudLevel.FULL, state, NORMAL, -1, 0));
    }

    @Test
    void barFirstRowIsLighterAndOutlinesAreAThird() {
        assertEquals(0xFFAAFFAA, HudModel.lighter(0xFF55FF55));
        assertEquals(0xFFFFAAAA, HudModel.lighter(0xFFFF5555));
        assertEquals(0xFFC4C4C4, HudModel.lighter(0xFF8A8A8A));
        assertEquals(0xFFFFFFFF, HudModel.lighter(0xFFFFFFFF));
        assertEquals(0xFF1C551C, HudModel.outline(0xFF55FF55));
        assertEquals(0xFF55551C, HudModel.outline(0xFFFFFF55));
        assertEquals(0xFF551C1C, HudModel.outline(0xFFFF5555));
        assertEquals(0xFF2E2E2E, HudModel.outline(0xFF8A8A8A));
    }

    @Test
    void noHudColourIsMagentaForTheChecks() {
        assertTrue(SpriteSheet.magenta(0xFFFF00FF), "control: FF00FF is magenta for arm_measure.sh");
        // i colori dei testi: la percentuale nel colore dell'energia, "xN" bianco o grigio, il testo senza cella
        // grigio; tutto il resto viene dalla texture, e i suoi texel li controlla HudLayoutTest
        List<Integer> drawn = new ArrayList<>();
        for (Optional<EnergyState> energy : List.of(NORMAL, LOW, EMPTY, NO_INDICATORS)) {
            drawn.add(HudModel.energyColor(energy));
        }
        FrameState state = withCell(10_000, 5_000);
        drawn.add(model(HudLevel.FULL, state, NORMAL, 0, 0).spareColor());
        drawn.add(model(HudLevel.FULL, state, NORMAL, 1, 0).spareColor());
        drawn.add(HudModel.GREY);
        // e i bordi dei riquadri dei moduli
        for (ModuleStatus status : ModuleStatus.values()) {
            drawn.add(HudModel.moduleBorder(status));
        }
        for (int colour : drawn) {
            assertTrue(HudModel.ALL_COLOURS.contains(colour), "ALL_COLOURS lacks " + Integer.toHexString(colour));
        }
        // con la mano destra l'HUD sta nella meta' sinistra degli scatti, dove il controllo "dipinto" di
        // m3d_shots.sh vuole zero magenta; con la sinistra nella meta' destra ("mancino")
        for (int colour : HudModel.ALL_COLOURS) {
            assertFalse(SpriteSheet.magenta(colour), Integer.toHexString(colour) + " is magenta for arm_measure.sh");
        }
    }

    /**
     * La striscia dei moduli c'e' solo con un elmo che funziona, come la sagoma (design moduli §8): un elmo critico
     * funziona ancora, con uno rotto o senza elmo non c'e' nessun riquadro. Come sta un modulo lo dice solo il server:
     * prima dei suoi indicatori nessun riquadro.
     */
    @Test
    void onlyWithAWorkingHelmet() {
        FrameState state = withCell(10_000, 5_000);
        state.mount(piece(PieceSlot.HELMET, SCRAP_MAX));
        state.mount(piece(PieceSlot.LEFT_ARM, SCRAP_MAX));
        state.restoreModules(PieceSlot.LEFT_ARM, List.of(ModuleType.HYDRAULIC_BLADE));
        FrameIndicators server = indicators(EnergyState.NORMAL, Set.of(), Set.of(ModuleType.HYDRAULIC_BLADE));
        Map<ModuleType, ModuleStatus> blade = Map.of(ModuleType.HYDRAULIC_BLADE, ModuleStatus.ON);

        assertEquals(blade, modules(state, server), "intact helmet");
        state.pieces().get(PieceSlot.HELMET).damage(SCRAP_MAX - 1);
        assertEquals(blade, modules(state, server), "critical helmet");
        state.pieces().get(PieceSlot.HELMET).damage(1);
        assertEquals(Map.of(), modules(state, server), "broken helmet");
        state.unmount(PieceSlot.HELMET);
        assertEquals(Map.of(), modules(state, server), "no helmet");
        assertEquals(Map.of(), HudModel.NONE.modules(), "no suit");

        state.mount(piece(PieceSlot.HELMET, SCRAP_MAX));
        assertEquals(blade, modules(state, server), "a new helmet");
        assertEquals(Map.of(), HudModel.of(HudLevel.FULL, state, Optional.empty(), 0, 0).modules(), "no indicators");
    }

    /**
     * Un riquadro per tipo montato e non per copia, nell'ordine di {@link ModuleType} qualunque sia quello di montaggio
     * (design moduli §8): due servomotori e due lame ne fanno due. Ogni riquadro ha lo stato che dicono gli insiemi del
     * server, anche dove le regole valutate qui direbbero altro (design moduli §5.4): l'onda d'urto sta su una gamba
     * sola e il server la da' in ordine, le lame stanno su due bracci interi e il server non le da'.
     */
    @Test
    void oneBoxPerTypeInOrder() {
        FrameState state = withCell(10_000, 5_000);
        for (PieceSlot slot : PieceSlot.values()) {
            state.mount(piece(slot, SCRAP_MAX));
        }
        assertEquals(Map.of(), modules(state, indicators(EnergyState.NORMAL, Set.of(), Set.of())), "no modules");

        state.restoreModules(PieceSlot.RIGHT_LEG, List.of(ModuleType.SERVOS, ModuleType.SHOCKWAVE));
        state.restoreModules(PieceSlot.LEFT_LEG, List.of(ModuleType.SERVOS));
        state.restoreModules(PieceSlot.LEFT_ARM, List.of(ModuleType.HYDRAULIC_BLADE));
        state.restoreModules(PieceSlot.RIGHT_ARM, List.of(ModuleType.HYDRAULIC_BLADE));
        state.restoreModules(PieceSlot.HELMET, List.of(ModuleType.NIGHT_VISION));
        state.restoreModules(PieceSlot.TORSO, List.of(ModuleType.JETPACK));
        Map<ModuleType, ModuleStatus> boxes = modules(state, indicators(EnergyState.NORMAL, Set.of(ModuleType.SERVOS),
                Set.of(ModuleType.SERVOS, ModuleType.SHOCKWAVE, ModuleType.NIGHT_VISION, ModuleType.JETPACK)));

        assertEquals(List.of(ModuleType.JETPACK, ModuleType.SHOCKWAVE, ModuleType.NIGHT_VISION,
                ModuleType.HYDRAULIC_BLADE, ModuleType.SERVOS), new ArrayList<>(boxes.keySet()));
        assertEquals(List.of(ModuleStatus.ON, ModuleStatus.ON, ModuleStatus.OFF, ModuleStatus.INACTIVE,
                ModuleStatus.ON), new ArrayList<>(boxes.values()));
        assertThrows(UnsupportedOperationException.class, () -> boxes.remove(ModuleType.SERVOS));

        for (EnergyState energy : List.of(EnergyState.LOW, EnergyState.EMPTY)) {
            assertEquals(ModuleStatus.LOW_ENERGY, modules(state, indicators(energy, Set.of(),
                    Set.of(ModuleType.NIGHT_VISION))).get(ModuleType.NIGHT_VISION), "the visor with energy " + energy);
        }
    }

    /**
     * Ogni stato ha il suo bordo, con i colori della legenda (design moduli §8): verde acceso, scuro spento, rosso
     * l'energia, grigio non in ordine; l'icona e' piena solo se il modulo va.
     */
    @Test
    void borderOfEachStatus() {
        Map<ModuleStatus, Integer> borders = Map.of(ModuleStatus.ON, 0xFF55FF55, ModuleStatus.OFF, 0xFF464646,
                ModuleStatus.LOW_ENERGY, 0xFFFF5555, ModuleStatus.INACTIVE, 0xFF8A8A8A);
        for (ModuleStatus status : ModuleStatus.values()) {
            assertEquals(borders.get(status), HudModel.moduleBorder(status), "the border of " + status);
            assertEquals(status == ModuleStatus.ON ? 1.0F : 0.5F, HudModel.moduleAlpha(status),
                    "the icon of " + status);
        }
    }

    /** Percentuale e riempimento di una cella di quella capacita' con quella carica. */
    private static void assertCharge(int capacity, int stored, int percent, int fillWidth) {
        HudModel model = model(HudLevel.FULL, withCell(capacity, stored), NORMAL, 0, 0);
        assertEquals(percent, model.percent(), "percent of " + stored + "/" + capacity);
        assertEquals(fillWidth, model.fillWidth(), "fill of " + stored + "/" + capacity);
    }

    /** Il modello con gli indicatori di quello stato dell'energia, se c'e', e nessun modulo acceso o in ordine. */
    private static HudModel model(HudLevel level, FrameState state, Optional<EnergyState> energy, int spareCells,
            long ticksInState) {
        return HudModel.of(level, state, energy.map(e -> indicators(e, Set.of(), Set.of())), spareCells, ticksInState);
    }

    /** I riquadri dei moduli di chi indossa la tuta in quello stato, con il livello che ne viene. */
    private static Map<ModuleType, ModuleStatus> modules(FrameState state, FrameIndicators server) {
        return HudModel.of(HudLevel.of(true, Optional.of(state)), state, Optional.of(server), 0, 0).modules();
    }

    /** Gli indicatori che manderebbe il server, con quei moduli accesi e quelli in ordine. */
    private static FrameIndicators indicators(EnergyState energy, Set<ModuleType> enabled,
            Set<ModuleType> operational) {
        return new FrameIndicators(energy == EnergyState.NORMAL, false, energy, enabled, operational);
    }

    /** Un modello con la percentuale e il riempimento dati, per i controlli del costruttore. */
    private static HudModel charge(int percent, int fillWidth) {
        return new HudModel(HudLevel.FULL, Map.of(), true, percent, fillWidth, HudModel.GREEN, false, false, 0,
                Map.of());
    }

    private static Piece piece(PieceSlot slot, int durability) {
        return new Piece(slot, Tier.SCRAP, SCRAP_MAX, durability);
    }

    /** Uno stato con la config predefinita e una cella, senza pezzi. */
    private static FrameState withCell(int capacity, int stored) {
        FrameState state = new FrameState(ExoframesConfig.defaults());
        state.insertCell(new EnergyCell(capacity, stored));
        return state;
    }
}
