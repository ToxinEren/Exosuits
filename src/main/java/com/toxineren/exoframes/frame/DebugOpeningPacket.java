package com.toxineren.exoframes.frame;

import com.toxineren.exoframes.compat.Ids;
import com.toxineren.exoframes.compat.PacketCodec;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

/**
 * Pacchetto S2C di {@code /exoframe debug opening} (design M4 §23.4): di chi e' la tuta, un giocatore o un telaio
 * piazzato, e che cosa fa. {@code value} da 0 a 100 la ferma aperta a quella percentuale, {@link #PLAY} la fa aprire e
 * richiudere una volta, {@link #OFF} toglie la prova. Lo manda {@link DebugOpening#send}, e sul client lo applica
 * {@link DebugOpening#accept}. Il codec non filtra nulla: un valore che non vuol dire niente lo scarta {@code accept}
 * ({@link #valid}).
 * <p>
 * Formato: due interi a lunghezza variabile, nell'ordine dei campi.
 */
public record DebugOpeningPacket(int entityId, int value) {
    /** L'id del canale. */
    public static final ResourceLocation ID = Ids.of("debug_opening");

    /** La tuta si apre e si richiude una volta, e la prova finisce da se'. */
    public static final int PLAY = 101;
    /** Nessuna prova. */
    public static final int OFF = 102;

    /** Il codec: due {@code VarInt}, nell'ordine dei campi. */
    static final PacketCodec<DebugOpeningPacket> CODEC = new PacketCodec<>() {
        @Override
        public void write(FriendlyByteBuf buf, DebugOpeningPacket msg) {
            buf.writeVarInt(msg.entityId());
            buf.writeVarInt(msg.value());
        }

        @Override
        public DebugOpeningPacket read(FriendlyByteBuf buf) {
            int entityId = buf.readVarInt();
            int value = buf.readVarInt();
            return new DebugOpeningPacket(entityId, value);
        }
    };

    /** Vero se {@code value} e' una percentuale, {@link #PLAY} o {@link #OFF}. */
    boolean valid() {
        return value >= 0 && value <= OFF;
    }
}
