package com.toxineren.exoframes.core.module;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.toxineren.exoframes.core.armor.Piece;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.armor.Tier;
import com.toxineren.exoframes.core.config.ExoframesConfig;
import com.toxineren.exoframes.core.frame.FrameState;
import java.util.List;
import org.junit.jupiter.api.Test;

class ModuleInstallerTest {

    private final ExoframesConfig.Pieces pieces = ExoframesConfig.defaults().pieces;
    private final ModuleInstaller installer = new ModuleInstaller(pieces);

    private static Piece piece(PieceSlot slot, Tier tier) {
        return new Piece(slot, tier, 100, 100);
    }

    @Test
    void helmetModuleOnTorsoIsWrongPiece() {
        assertEquals(ModuleInstaller.Reason.WRONG_PIECE,
                installer.canInstall(piece(PieceSlot.TORSO, Tier.SCRAP), List.of(), ModuleType.NIGHT_VISION, false));
    }

    @Test
    void scrapHelmetHasOneSlot() {
        Piece helmet = piece(PieceSlot.HELMET, Tier.SCRAP);
        assertEquals(1, ModuleSlots.capacity(PieceSlot.HELMET, Tier.SCRAP, false, pieces));
        assertEquals(ModuleInstaller.Reason.OK,
                installer.canInstall(helmet, List.of(), ModuleType.NIGHT_VISION, false));
        assertEquals(ModuleInstaller.Reason.NO_FREE_SLOT,
                installer.canInstall(helmet, List.of(ModuleType.NIGHT_VISION), ModuleType.SCANNER, false));
    }

    @Test
    void prototypeHelmetHasFourSlots() {
        Piece helmet = piece(PieceSlot.HELMET, Tier.PROTOTYPE);
        assertEquals(4, ModuleSlots.capacity(PieceSlot.HELMET, Tier.PROTOTYPE, false, pieces));
        List<ModuleType> three = List.of(ModuleType.NIGHT_VISION, ModuleType.SCANNER, ModuleType.REBREATHER);
        assertEquals(ModuleInstaller.Reason.OK,
                installer.canInstall(helmet, three, ModuleType.SCULK_DETECTOR, false));
    }

    @Test
    void drillOnIndustrialArmIsTierTooLow() {
        assertEquals(ModuleInstaller.Reason.TIER_TOO_LOW,
                installer.canInstall(piece(PieceSlot.LEFT_ARM, Tier.INDUSTRIAL), List.of(), ModuleType.DRILL, false));
        assertEquals(ModuleInstaller.Reason.OK,
                installer.canInstall(piece(PieceSlot.LEFT_ARM, Tier.ARMORED), List.of(), ModuleType.DRILL, false));
    }

    @Test
    void sameModuleTwiceIsDuplicate() {
        Piece helmet = piece(PieceSlot.HELMET, Tier.PROTOTYPE);
        assertEquals(ModuleInstaller.Reason.DUPLICATE,
                installer.canInstall(helmet, List.of(ModuleType.SCANNER), ModuleType.SCANNER, false));
    }

    @Test
    void armFamilyAcceptsBothArms() {
        assertEquals(ModuleInstaller.Reason.OK,
                installer.canInstall(piece(PieceSlot.LEFT_ARM, Tier.SCRAP), List.of(), ModuleType.HYDRAULIC_BLADE,
                        false));
        assertEquals(ModuleInstaller.Reason.OK,
                installer.canInstall(piece(PieceSlot.RIGHT_ARM, Tier.SCRAP), List.of(), ModuleType.HYDRAULIC_BLADE,
                        false));
        assertEquals(ModuleInstaller.Reason.WRONG_PIECE,
                installer.canInstall(piece(PieceSlot.LEFT_LEG, Tier.SCRAP), List.of(), ModuleType.HYDRAULIC_BLADE,
                        false));
    }

    @Test
    void capacityFollowsConfig() {
        ExoframesConfig cfg = ExoframesConfig.defaults();
        cfg.pieces.baseModuleSlots.put(PieceSlot.HELMET, 2);
        assertEquals(2, ModuleSlots.capacity(PieceSlot.HELMET, Tier.SCRAP, false, cfg.pieces));
        assertEquals(5, ModuleSlots.capacity(PieceSlot.HELMET, Tier.PROTOTYPE, false, cfg.pieces));

        Piece helmet = piece(PieceSlot.HELMET, Tier.SCRAP);
        List<ModuleType> one = List.of(ModuleType.NIGHT_VISION);
        // Con i default (1 slot) il secondo modulo non entra; con baseModuleSlots.HELMET = 2 si'.
        assertEquals(ModuleInstaller.Reason.NO_FREE_SLOT,
                installer.canInstall(helmet, one, ModuleType.SCANNER, false));
        assertEquals(ModuleInstaller.Reason.OK,
                new ModuleInstaller(cfg.pieces).canInstall(helmet, one, ModuleType.SCANNER, false));

        // FrameState costruisce l'installatore dalla sua config.
        FrameState s = new FrameState(cfg);
        s.mount(Piece.fresh(PieceSlot.HELMET, Tier.SCRAP, cfg.tiers));
        assertEquals(ModuleInstaller.Reason.OK, s.installModule(PieceSlot.HELMET, ModuleType.NIGHT_VISION));
        assertEquals(ModuleInstaller.Reason.OK, s.installModule(PieceSlot.HELMET, ModuleType.SCANNER));
        assertEquals(ModuleInstaller.Reason.NO_FREE_SLOT, s.installModule(PieceSlot.HELMET, ModuleType.REBREATHER));

        // Con 0 slot base un torso Rottame non accetta moduli.
        cfg.pieces.baseModuleSlots.put(PieceSlot.TORSO, 0);
        Piece torso = piece(PieceSlot.TORSO, Tier.SCRAP);
        assertEquals(ModuleInstaller.Reason.NO_FREE_SLOT,
                new ModuleInstaller(cfg.pieces).canInstall(torso, List.of(), ModuleType.JETPACK, false));
    }

    /**
     * Un telaio rinforzato ha un posto in piu' su ogni pezzo (design moduli §5.1, §14), oltre a quelli di base e del
     * livello: una gamba Rottame da 1 a 2, il torso da 2 a 3. L'installatore lo conta, e {@link FrameState} gli passa
     * il suo rinforzo: il secondo modulo di una gamba Rottame entra solo nel telaio rinforzato.
     */
    @Test
    void reinforcedFrameAddsOnePlacePerPiece() {
        assertEquals(1, ModuleSlots.capacity(PieceSlot.LEFT_LEG, Tier.SCRAP, false, pieces));
        assertEquals(2, ModuleSlots.capacity(PieceSlot.LEFT_LEG, Tier.SCRAP, true, pieces));
        assertEquals(2, ModuleSlots.capacity(PieceSlot.TORSO, Tier.SCRAP, false, pieces));
        assertEquals(3, ModuleSlots.capacity(PieceSlot.TORSO, Tier.SCRAP, true, pieces));
        for (PieceSlot slot : PieceSlot.values()) {
            for (Tier tier : Tier.values()) {
                assertEquals(ModuleSlots.capacity(slot, tier, false, pieces) + 1,
                        ModuleSlots.capacity(slot, tier, true, pieces), slot + " " + tier);
            }
        }

        Piece leg = piece(PieceSlot.LEFT_LEG, Tier.SCRAP);
        List<ModuleType> servos = List.of(ModuleType.SERVOS);
        assertEquals(ModuleInstaller.Reason.NO_FREE_SLOT,
                installer.canInstall(leg, servos, ModuleType.SHOCKWAVE, false));
        assertEquals(ModuleInstaller.Reason.OK, installer.canInstall(leg, servos, ModuleType.SHOCKWAVE, true));

        FrameState s = new FrameState(ExoframesConfig.defaults());
        s.mount(leg);
        assertEquals(ModuleInstaller.Reason.OK, s.installModule(PieceSlot.LEFT_LEG, ModuleType.SERVOS));
        assertEquals(ModuleInstaller.Reason.NO_FREE_SLOT, s.installModule(PieceSlot.LEFT_LEG, ModuleType.SHOCKWAVE));
        s.setReinforced(true);
        assertEquals(ModuleInstaller.Reason.OK, s.installModule(PieceSlot.LEFT_LEG, ModuleType.SHOCKWAVE));
        // il secondo va dopo il primo: l'ordine di montaggio decide chi resta senza posto
        assertEquals(List.of(ModuleType.SERVOS, ModuleType.SHOCKWAVE), s.modules().get(PieceSlot.LEFT_LEG));
    }
}
