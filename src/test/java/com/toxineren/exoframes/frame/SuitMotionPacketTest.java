package com.toxineren.exoframes.frame;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.netty.buffer.Unpooled;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import org.junit.jupiter.api.Test;

/** Il pacchetto {@code suit_motion}: andata e ritorno, e i valori che chi lo riceve scarta (design M4 §23.3). */
class SuitMotionPacketTest {

    /** Il codec non filtra nulla: anche un valore non finito arriva com'e', e lo scarta {@code finite}. */
    @Test
    void roundTrip() {
        for (SuitMotionPacket packet : List.of(new SuitMotionPacket(7, 0.5, -60.0, 0.5, 180f),
                new SuitMotionPacket(Integer.MAX_VALUE, -29_999_983.7, 319.0625, 1.0e-9, -179.9f),
                new SuitMotionPacket(300, Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY,
                        Float.NaN))) {
            FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
            SuitMotionPacket.CODEC.write(buf, packet);
            assertEquals(packet, SuitMotionPacket.CODEC.read(buf));
            assertEquals(0, buf.readableBytes());
        }
    }

    @Test
    void nonFiniteIsNotFinite() {
        assertTrue(new SuitMotionPacket(7, 0.5, -60.0, 0.5, 180f).finite());
        for (float bad : new float[] {Float.NaN, Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY}) {
            assertFalse(new SuitMotionPacket(7, bad, -60.0, 0.5, 180f).finite(), "x " + bad);
            assertFalse(new SuitMotionPacket(7, 0.5, bad, 0.5, 180f).finite(), "y " + bad);
            assertFalse(new SuitMotionPacket(7, 0.5, -60.0, bad, 180f).finite(), "z " + bad);
            assertFalse(new SuitMotionPacket(7, 0.5, -60.0, 0.5, bad).finite(), "yaw " + bad);
        }
    }
}
