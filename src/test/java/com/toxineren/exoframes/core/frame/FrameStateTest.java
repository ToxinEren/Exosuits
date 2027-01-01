package com.toxineren.exoframes.core.frame;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.toxineren.exoframes.core.armor.Piece;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.armor.Tier;
import com.toxineren.exoframes.core.config.ExoframesConfig;
import com.toxineren.exoframes.core.energy.EnergyCell;
import com.toxineren.exoframes.core.module.ModuleInstaller;
import com.toxineren.exoframes.core.module.ModuleType;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

/**
 * I moduli di {@link FrameState}: il ripristino grezzo, senza i controlli dell'installatore, toglierne uno solo e
 * chiedere se uno ci va senza scrivere (design moduli §7.3); e la corporatura, fissata quando lo stato nasce (design
 * exoframe pesante §2.2).
 */
class FrameStateTest {

    private final ExoframesConfig cfg = ExoframesConfig.defaults();

    private FrameState withScrapTorso() {
        FrameState state = new FrameState(cfg);
        state.mount(Piece.fresh(PieceSlot.TORSO, Tier.SCRAP, cfg.tiers));
        return state;
    }

    @Test
    void restoreModulesSkipsInstallerChecks() {
        FrameState state = withScrapTorso();
        assertEquals(ModuleInstaller.Reason.TIER_TOO_LOW,
                state.installModule(PieceSlot.TORSO, ModuleType.ENERGY_SHIELD));
        assertEquals(ModuleInstaller.Reason.OK, state.installModule(PieceSlot.TORSO, ModuleType.JETPACK));
        state.activeToggles().add(ModuleType.JETPACK);

        state.restoreModules(PieceSlot.TORSO, List.of(ModuleType.ENERGY_SHIELD));

        assertEquals(List.of(ModuleType.ENERGY_SHIELD), state.modules().get(PieceSlot.TORSO));
        // i moduli sostituiti lasciano lo slot insieme ai loro toggle
        assertFalse(state.activeToggles().contains(ModuleType.JETPACK));
    }

    @Test
    void restoreModulesNeedsAPiece() {
        FrameState state = new FrameState(cfg);
        assertThrows(IllegalStateException.class,
                () -> state.restoreModules(PieceSlot.TORSO, List.of(ModuleType.JETPACK)));
        assertFalse(state.modules().containsKey(PieceSlot.TORSO));
    }

    @Test
    void restoreModulesRejectsDuplicates() {
        FrameState state = withScrapTorso();
        state.installModule(PieceSlot.TORSO, ModuleType.JETPACK);
        assertThrows(IllegalArgumentException.class, () -> state.restoreModules(PieceSlot.TORSO,
                List.of(ModuleType.ENERGY_SHIELD, ModuleType.ENERGY_SHIELD)));
        assertThrows(IllegalArgumentException.class,
                () -> state.restoreModules(PieceSlot.TORSO, Arrays.asList(ModuleType.ENERGY_SHIELD, null)));
        // un rifiuto lascia lo slot com'era
        assertEquals(List.of(ModuleType.JETPACK), state.modules().get(PieceSlot.TORSO));
    }

    /**
     * Togliere un modulo ne toglie uno solo, dallo slot dato, e lascia gli altri nel loro ordine e il pezzo al suo
     * posto (design moduli §7.3). Il toggle si spegne con l'ultimo modulo del suo tipo, non prima: qui un secondo
     * visore sta su un braccio, dove l'installatore non lo metterebbe ma i dati di un oggetto si'. Togliere cio' che
     * non c'e' da' falso e non cambia nulla.
     */
    @Test
    void uninstallTakesOneModuleAndItsToggle() {
        FrameState state = new FrameState(cfg);
        state.mount(Piece.fresh(PieceSlot.HELMET, Tier.SCRAP, cfg.tiers));
        state.mount(Piece.fresh(PieceSlot.LEFT_ARM, Tier.SCRAP, cfg.tiers));
        state.restoreModules(PieceSlot.HELMET,
                List.of(ModuleType.SCANNER, ModuleType.NIGHT_VISION, ModuleType.REBREATHER));
        state.restoreModules(PieceSlot.LEFT_ARM, List.of(ModuleType.NIGHT_VISION));
        state.activeToggles().add(ModuleType.NIGHT_VISION);
        state.activeToggles().add(ModuleType.SCANNER);

        assertFalse(state.uninstallModule(PieceSlot.HELMET, ModuleType.JETPACK), "a module that is not there");
        assertFalse(state.uninstallModule(PieceSlot.TORSO, ModuleType.NIGHT_VISION), "a slot without a piece");
        assertEquals(List.of(ModuleType.SCANNER, ModuleType.NIGHT_VISION, ModuleType.REBREATHER),
                state.modules().get(PieceSlot.HELMET));

        assertTrue(state.uninstallModule(PieceSlot.HELMET, ModuleType.NIGHT_VISION));
        assertEquals(List.of(ModuleType.SCANNER, ModuleType.REBREATHER), state.modules().get(PieceSlot.HELMET));
        assertEquals(Set.of(ModuleType.NIGHT_VISION, ModuleType.SCANNER), state.activeToggles(),
                "the night visor of the arm is still mounted");
        assertFalse(state.uninstallModule(PieceSlot.HELMET, ModuleType.NIGHT_VISION), "taken off twice");

        assertTrue(state.uninstallModule(PieceSlot.LEFT_ARM, ModuleType.NIGHT_VISION));
        assertEquals(Set.of(ModuleType.SCANNER), state.activeToggles(), "the last night visor is gone");
        assertEquals(Map.of(PieceSlot.HELMET, List.of(ModuleType.SCANNER, ModuleType.REBREATHER)), state.modules());
        assertEquals(Set.of(PieceSlot.HELMET, PieceSlot.LEFT_ARM), state.pieces().keySet());
    }

    /**
     * Chiedere se un modulo ci va da' lo stesso motivo che darebbe montarlo, e non scrive nulla (design moduli §7.3):
     * per ogni tipo su ogni pezzo, anche dove non c'e' ancora una lista di moduli, e tutti i motivi escono almeno una
     * volta. Nemmeno un montaggio rifiutato scrive. Senza un pezzo nello slot i due metodi lanciano allo stesso modo.
     */
    @Test
    void canInstallSaysWithoutWriting() {
        Set<ModuleInstaller.Reason> seen = EnumSet.noneOf(ModuleInstaller.Reason.class);
        for (boolean reinforced : new boolean[] {false, true}) {
            Map<PieceSlot, List<ModuleType>> before = halfFitted(reinforced).modules();
            assertFalse(before.containsKey(PieceSlot.RIGHT_LEG), "premise: the right leg has no list yet");
            for (PieceSlot slot : halfFitted(reinforced).pieces().keySet()) {
                for (ModuleType module : ModuleType.values()) {
                    String what = module.id() + " in " + slot + ", reinforced " + reinforced;
                    FrameState asked = halfFitted(reinforced);
                    FrameState written = halfFitted(reinforced);
                    ModuleInstaller.Reason reason = written.installModule(slot, module);
                    assertEquals(reason, asked.canInstallModule(slot, module), what);
                    assertEquals(before, asked.modules(), what + ": asking changed the modules");
                    if (reason != ModuleInstaller.Reason.OK) {
                        assertEquals(before, written.modules(), what + ": a refusal changed the modules");
                    }
                    seen.add(reason);
                }
            }
        }
        assertEquals(EnumSet.allOf(ModuleInstaller.Reason.class), seen, "reasons never met");

        FrameState bare = new FrameState(cfg);
        assertThrows(IllegalStateException.class, () -> bare.installModule(PieceSlot.TORSO, ModuleType.JETPACK));
        assertThrows(IllegalStateException.class, () -> bare.canInstallModule(PieceSlot.TORSO, ModuleType.JETPACK));
    }

    /**
     * Uno stato con elmo Industriale, torso e gambe Rottame: il visore nell'elmo, che ha un altro posto, i servomotori
     * nella gamba sinistra, che non ne ha piu' se il telaio non e' rinforzato; torso e gamba destra senza moduli.
     */
    private FrameState halfFitted(boolean reinforced) {
        FrameState state = withScrapTorso();
        state.mount(Piece.fresh(PieceSlot.HELMET, Tier.INDUSTRIAL, cfg.tiers));
        state.mount(Piece.fresh(PieceSlot.LEFT_LEG, Tier.SCRAP, cfg.tiers));
        state.mount(Piece.fresh(PieceSlot.RIGHT_LEG, Tier.SCRAP, cfg.tiers));
        state.setReinforced(reinforced);
        assertEquals(ModuleInstaller.Reason.OK, state.installModule(PieceSlot.HELMET, ModuleType.NIGHT_VISION));
        assertEquals(ModuleInstaller.Reason.OK, state.installModule(PieceSlot.LEFT_LEG, ModuleType.SERVOS));
        return state;
    }

    @Test
    void buildIsFixedAtBirth() {
        assertEquals(FrameBuild.STANDARD, new FrameState(cfg).build());
        FrameState heavy = new FrameState(cfg, FrameBuild.HEAVY);
        assertEquals(FrameBuild.HEAVY, heavy.build());
        heavy.mount(Piece.fresh(PieceSlot.TORSO, Tier.SCRAP, cfg.tiers));
        heavy.insertCell(new EnergyCell(cfg.energy.cellCapacity, cfg.energy.cellCapacity));
        assertEquals(FrameBuild.HEAVY, heavy.build(), "build changed by mounting a piece and a cell");
        heavy.unmount(PieceSlot.TORSO);
        heavy.removeCell();
        assertEquals(FrameBuild.HEAVY, heavy.build(), "build changed by unmounting the piece and the cell");
        assertThrows(NullPointerException.class, () -> new FrameState(cfg, null));
    }
}
