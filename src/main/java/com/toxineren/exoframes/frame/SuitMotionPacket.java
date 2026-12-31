package com.toxineren.exoframes.frame;

import com.toxineren.exoframes.compat.Ids;
import com.toxineren.exoframes.compat.PacketCodec;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

/**
 * Pacchetto S2C con l'annuncio di un ingresso (design M4 §23.3): l'entita' del giocatore appena entrato, e il posto e
 * lo yaw del telaio che ha preso. Lo manda {@link SuitMotion#announce}, e sul client lo applica
 * {@link SuitMotion#accept}. Il codec non filtra nulla: un valore non finito lo scarta {@code accept}
 * ({@link #finite}).
 * <p>
 * Formato: un intero a lunghezza variabile, tre {@code double} e un {@code float}, nell'ordine dei campi.
 */
public record SuitMotionPacket(int entityId, double x, double y, double z, float yaw) {
    /** L'id del canale. */
    public static final ResourceLocation ID = Ids.of("suit_motion");

    /** Il codec: un {@code VarInt}, tre {@code double} e un {@code float}, nell'ordine dei campi. */
    static final PacketCodec<SuitMotionPacket> CODEC = new PacketCodec<>() {
        @Override
        public void write(FriendlyByteBuf buf, SuitMotionPacket msg) {
            buf.writeVarInt(msg.entityId());
            buf.writeDouble(msg.x());
            buf.writeDouble(msg.y());
            buf.writeDouble(msg.z());
            buf.writeFloat(msg.yaw());
        }

        @Override
        public SuitMotionPacket read(FriendlyByteBuf buf) {
            int entityId = buf.readVarInt();
            double x = buf.readDouble();
            double y = buf.readDouble();
            double z = buf.readDouble();
            float yaw = buf.readFloat();
            return new SuitMotionPacket(entityId, x, y, z, yaw);
        }
    };

    /** Vero se il posto e lo yaw sono numeri finiti. */
    boolean finite() {
        return Double.isFinite(x) && Double.isFinite(y) && Double.isFinite(z) && Float.isFinite(yaw);
    }
}
