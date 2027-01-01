package com.toxineren.exoframes.compat.impl;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.toxineren.exoframes.compat.FrameIndicators;
import com.toxineren.exoframes.core.armor.Piece;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.armor.Tier;
import com.toxineren.exoframes.core.config.ExoframesConfig;
import com.toxineren.exoframes.core.energy.EnergyCell;
import com.toxineren.exoframes.core.energy.EnergyState;
import com.toxineren.exoframes.core.frame.FrameRules;
import com.toxineren.exoframes.core.frame.FrameState;
import com.toxineren.exoframes.core.module.ModuleType;
import io.netty.buffer.Unpooled;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import org.junit.jupiter.api.Test;

/** Andata e ritorno del pacchetto {@code frame_state_sync}: stato e indicatori insieme, o nessuno dei due. */
class FrameStateSyncPacketTest {

    private static final UUID PLAYER = UUID.fromString("00000000-0000-0000-0000-000000000001");

    private static FrameState state() {
        FrameState state = new FrameState(ExoframesConfig.defaults());
        state.insertCell(new EnergyCell(10_000, 999));
        return state;
    }

    @Test
    void roundTripsStateAndIndicators() {
        FrameState state = state();
        CompoundTag tag = FrameStateCodec.write(state);
        assertEquals(new FrameIndicators(false, false, EnergyState.LOW, Set.of(), Set.of()),
                FrameIndicators.of(new FrameRules(ExoframesConfig.defaults()).evaluate(state))); // 999 < 10 %
        for (FrameIndicators sent : List.of(
                new FrameIndicators(true, false, EnergyState.NORMAL, Set.of(), Set.of()),
                new FrameIndicators(false, false, EnergyState.LOW, Set.of(), Set.of()),
                new FrameIndicators(false, true, EnergyState.EMPTY, Set.of(), Set.of()))) {
            assertRoundTrip(tag, sent);
        }
    }

    /** Il pacchetto con quel tag e quegli indicatori si rilegge uguale, e non avanza un byte; i byte scritti. */
    private static byte[] assertRoundTrip(CompoundTag tag, FrameIndicators sent) {
        FrameStateSyncPacket packet = new FrameStateSyncPacket(PLAYER, Optional.of(tag), Optional.of(sent));
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        FrameStateSyncPacket.CODEC.write(buf, packet);
        byte[] written = new byte[buf.readableBytes()];
        buf.getBytes(buf.readerIndex(), written);
        assertEquals(packet, FrameStateSyncPacket.CODEC.read(buf));
        assertEquals(0, buf.readableBytes());
        return written;
    }

    /**
     * I moduli accesi e quelli in ordine viaggiano con gli altri indicatori (design moduli §5.4, §5.5): vengono dagli
     * effetti calcolati dal server, e tornano uguali anche vuoti, pieni e diversi fra loro. Sul filo sono gli ultimi
     * quattro byte, due short di bit nell'ordine di {@link ModuleType}: prima quelli accesi, poi quelli in ordine.
     */
    @Test
    void carriesEnabledAndOperationalModules() {
        ExoframesConfig cfg = ExoframesConfig.defaults();
        FrameState state = new FrameState(cfg);
        state.insertCell(EnergyCell.full(cfg.energy.cellCapacity));
        for (PieceSlot slot : PieceSlot.values()) {
            state.mount(Piece.fresh(slot, Tier.SCRAP, cfg.tiers));
        }
        state.restoreModules(PieceSlot.HELMET, List.of(ModuleType.NIGHT_VISION));
        state.restoreModules(PieceSlot.LEFT_ARM, List.of(ModuleType.HYDRAULIC_BLADE));
        state.restoreModules(PieceSlot.LEFT_LEG, List.of(ModuleType.SERVOS));
        state.restoreModules(PieceSlot.RIGHT_LEG, List.of(ModuleType.SERVOS));
        FrameIndicators fitted = FrameIndicators.of(new FrameRules(cfg).evaluate(state));
        assertEquals(Set.of(ModuleType.SERVOS), fitted.enabledModules());
        assertEquals(Set.of(ModuleType.NIGHT_VISION, ModuleType.HYDRAULIC_BLADE, ModuleType.SERVOS),
                fitted.operationalModules());

        CompoundTag tag = FrameStateCodec.write(state);
        byte[] written = assertRoundTrip(tag, fitted);
        // SERVOS e' il bit 9; NIGHT_VISION il 2, HYDRAULIC_BLADE il 5
        assertArrayEquals(new byte[] {0x02, 0x00, 0x02, 0x24},
                Arrays.copyOfRange(written, written.length - 4, written.length));
        Set<ModuleType> all = EnumSet.allOf(ModuleType.class);
        for (Set<ModuleType> enabled : List.of(Set.<ModuleType>of(), Set.of(ModuleType.JETPACK), all)) {
            for (Set<ModuleType> operational : List.of(Set.<ModuleType>of(), Set.of(ModuleType.SERVOS), all)) {
                assertRoundTrip(tag, new FrameIndicators(true, false, EnergyState.NORMAL, enabled, operational));
            }
        }
    }

    @Test
    void absentStateCarriesNoIndicators() {
        FrameStateSyncPacket packet = new FrameStateSyncPacket(PLAYER, Optional.empty(), Optional.empty());
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        FrameStateSyncPacket.CODEC.write(buf, packet);
        assertEquals(17, buf.readableBytes()); // 16 dell'UUID, 1 del flag: nessun indicatore sul filo
        assertEquals(packet, FrameStateSyncPacket.CODEC.read(buf));
        assertEquals(0, buf.readableBytes());
    }

    @Test
    void mismatchedOptionalsAreRefused() {
        CompoundTag tag = FrameStateCodec.write(state());
        assertThrows(IllegalArgumentException.class,
                () -> new FrameStateSyncPacket(PLAYER, Optional.of(tag), Optional.empty()));
        assertThrows(IllegalArgumentException.class, () -> new FrameStateSyncPacket(PLAYER, Optional.empty(),
                Optional.of(new FrameIndicators(true, false, EnergyState.NORMAL, Set.of(), Set.of()))));
    }
}
