package com.toxineren.exoframes.frame;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import org.junit.jupiter.api.Test;

/** Il pacchetto {@code debug_opening}: andata e ritorno, e i valori che chi lo riceve scarta (design M4 §23.4). */
class DebugOpeningPacketTest {

    /** Il codec non filtra nulla: anche un valore che non vuol dire niente arriva com'e', e lo scarta {@code valid}. */
    @Test
    void roundTrip() {
        for (int value : new int[] {0, 50, 100, DebugOpeningPacket.PLAY, DebugOpeningPacket.OFF, 103, -1}) {
            DebugOpeningPacket packet = new DebugOpeningPacket(70_000 + value, value);
            FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
            DebugOpeningPacket.CODEC.write(buf, packet);
            assertEquals(packet, DebugOpeningPacket.CODEC.read(buf));
            assertEquals(0, buf.readableBytes());
        }
    }

    /** Valgono le percentuali, {@code PLAY} e {@code OFF}, cioe' da 0 a 102; prima e dopo niente. */
    @Test
    void outOfRangeIsNotValid() {
        for (int value = 0; value <= 102; value++) {
            assertTrue(new DebugOpeningPacket(7, value).valid(), "value " + value);
        }
        for (int value : new int[] {-1, 103, Integer.MIN_VALUE, Integer.MAX_VALUE}) {
            assertFalse(new DebugOpeningPacket(7, value).valid(), "value " + value);
        }
    }
}
