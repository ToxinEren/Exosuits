package com.toxineren.exoframes.station;

import com.toxineren.exoframes.compat.PacketCodec;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.armor.Tier;
import com.toxineren.exoframes.core.frame.FrameBuild;
import com.toxineren.exoframes.core.station.StationView;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.network.FriendlyByteBuf;

/**
 * Il codec della vista del telaio ({@link StationView}, design M4 §5.5), per i dati extra dell'apertura
 * ({@link StationOpening}) e per il pacchetto {@code station_view} ({@link StationViewPacket}). Usa solo interi
 * variabili, interi, booleani, byte e stringhe (l'id del livello, l'id del materiale e i testi della risposta), uguali
 * sui quattro buffer (su Fabric 1.21.1 un {@code FriendlyByteBuf} semplice, su NeoForge un
 * {@code RegistryFriendlyByteBuf}); niente NBT ne' codec degli stack. La vista piu' grande che si possa scrivere (sei
 * pezzi con l'id di livello piu' lungo e gli interi variabili di 5 byte, l'id del materiale di
 * {@link StationView#MAX_TEXT} caratteri e la risposta piu' lunga: la chiave e due argomenti di
 * {@link StationView#MAX_TEXT} caratteri) occupa 636 byte, sotto i 650 di design M4 §19.3 e sotto il kilobyte, contro
 * il limite di 32 600 byte dei dati extra di Forge e NeoForge.
 * <p>
 * Formato, nell'ordine:
 * <ol>
 * <li>un byte con un bit per slot montato: il bit {@code i} e' lo slot {@code PieceSlot.values()[i]};</li>
 * <li>per ogni slot montato, nell'ordine di {@link PieceSlot}: {@code writeUtf} dell'id del livello
 * ({@link Tier#id()}), {@code writeVarInt} della durata e della durata massima, {@code writeInt} del colore primario e
 * del secondario ({@code -1} se non dipinto), {@code writeVarInt} dei punti di un'unita' di materiale (design M4
 * §19.4);</li>
 * <li>{@code writeBoolean} della cella e, se c'e', {@code writeVarInt} della carica e della capacita';</li>
 * <li>un byte di bandierine: bit 0 {@code unlocked}, 1 {@code reinforced}, 2 {@code canToggleLock}, 3
 * {@code ownerOnly}, 4 {@code hasStowed}, 5 {@code free}, 6 la corporatura, spento per il telaio di oggi e acceso per
 * il pesante (design exoframe pesante §2.4: un bit libero, quindi la vista resta lunga uguale e quella del telaio di
 * oggi identica byte per byte);</li>
 * <li>un byte con la scelta;</li>
 * <li>{@code writeUtf} dell'id del materiale, con il tetto {@link StationView#MAX_TEXT}, lo stesso quando si legge, e
 * {@code writeVarInt} di quante unita' ne ha il giocatore (design M4 §19.4);</li>
 * <li>{@code writeBoolean} della risposta (design M4 §19.3) e, se c'e', {@code writeVarInt} del numero,
 * {@code writeUtf} della chiave, un byte con quanti argomenti e, per argomento, {@code writeBoolean} di "da
 * tradurre" e {@code writeUtf} del testo; i testi con il tetto {@link StationView#MAX_TEXT}, lo stesso quando si
 * leggono.</li>
 * </ol>
 * La lettura rifa' i record con i loro costruttori: un livello sconosciuto, un testo oltre il tetto o un valore
 * incoerente lanciano, perche' la vista la scrive solo il server della stessa versione.
 */
public final class StationViewCodec implements PacketCodec<StationView> {
    /** L'unica istanza: il codec non ha stato. */
    public static final StationViewCodec INSTANCE = new StationViewCodec();

    private static final int UNLOCKED = 1;
    private static final int REINFORCED = 1 << 1;
    private static final int CAN_TOGGLE_LOCK = 1 << 2;
    private static final int OWNER_ONLY = 1 << 3;
    private static final int HAS_STOWED = 1 << 4;
    private static final int FREE = 1 << 5;
    private static final int BUILD_HEAVY = 1 << 6;

    private StationViewCodec() {
    }

    @Override
    public void write(FriendlyByteBuf buf, StationView view) {
        int mounted = 0;
        for (PieceSlot slot : view.pieces().keySet()) {
            mounted |= 1 << slot.ordinal();
        }
        buf.writeByte(mounted);
        for (PieceSlot slot : PieceSlot.values()) {
            StationView.PieceInfo piece = view.pieces().get(slot);
            if (piece != null) {
                buf.writeUtf(piece.tier().id());
                buf.writeVarInt(piece.durability());
                buf.writeVarInt(piece.maxDurability());
                buf.writeInt(piece.primary());
                buf.writeInt(piece.secondary());
                buf.writeVarInt(piece.unitPoints());
            }
        }
        buf.writeBoolean(view.cell().isPresent());
        view.cell().ifPresent(cell -> {
            buf.writeVarInt(cell.stored());
            buf.writeVarInt(cell.capacity());
        });
        buf.writeByte(flag(view.unlocked(), UNLOCKED) | flag(view.reinforced(), REINFORCED)
                | flag(view.canToggleLock(), CAN_TOGGLE_LOCK) | flag(view.ownerOnly(), OWNER_ONLY)
                | flag(view.hasStowed(), HAS_STOWED) | flag(view.free(), FREE) | buildFlag(view.build()));
        buf.writeByte(view.selection());
        buf.writeUtf(view.materialId(), StationView.MAX_TEXT);
        buf.writeVarInt(view.materialCount());
        buf.writeBoolean(view.reply().isPresent());
        view.reply().ifPresent(reply -> {
            buf.writeVarInt(reply.serial());
            buf.writeUtf(reply.key(), StationView.MAX_TEXT);
            buf.writeByte(reply.args().size());
            for (StationView.ReplyArg arg : reply.args()) {
                buf.writeBoolean(arg.translatable());
                buf.writeUtf(arg.text(), StationView.MAX_TEXT);
            }
        });
    }

    @Override
    public StationView read(FriendlyByteBuf buf) {
        int mounted = buf.readUnsignedByte();
        Map<PieceSlot, StationView.PieceInfo> pieces = new EnumMap<>(PieceSlot.class);
        for (PieceSlot slot : PieceSlot.values()) {
            if ((mounted & (1 << slot.ordinal())) != 0) {
                Tier tier = Tier.byId(buf.readUtf());
                int durability = buf.readVarInt();
                int maxDurability = buf.readVarInt();
                int primary = buf.readInt();
                int secondary = buf.readInt();
                int unitPoints = buf.readVarInt();
                pieces.put(slot, new StationView.PieceInfo(tier, durability, maxDurability, primary, secondary,
                        unitPoints));
            }
        }
        Optional<StationView.CellInfo> cell = Optional.empty();
        if (buf.readBoolean()) {
            int stored = buf.readVarInt();
            cell = Optional.of(new StationView.CellInfo(stored, buf.readVarInt()));
        }
        int flags = buf.readUnsignedByte();
        int selection = buf.readUnsignedByte();
        String materialId = buf.readUtf(StationView.MAX_TEXT);
        int materialCount = buf.readVarInt();
        Optional<StationView.Reply> reply = Optional.empty();
        if (buf.readBoolean()) {
            int serial = buf.readVarInt();
            String key = buf.readUtf(StationView.MAX_TEXT);
            int count = buf.readUnsignedByte();
            List<StationView.ReplyArg> args = new ArrayList<>();
            for (int i = 0; i < count; i++) {
                boolean translatable = buf.readBoolean();
                args.add(new StationView.ReplyArg(buf.readUtf(StationView.MAX_TEXT), translatable));
            }
            reply = Optional.of(new StationView.Reply(serial, key, args));
        }
        return new StationView(pieces, cell, (flags & UNLOCKED) != 0, (flags & REINFORCED) != 0,
                (flags & CAN_TOGGLE_LOCK) != 0, (flags & OWNER_ONLY) != 0, selection, (flags & HAS_STOWED) != 0,
                (flags & FREE) != 0, materialId, materialCount, reply,
                (flags & BUILD_HEAVY) != 0 ? FrameBuild.HEAVY : FrameBuild.STANDARD);
    }

    private static int flag(boolean value, int bit) {
        return value ? bit : 0;
    }

    /** I bit della corporatura fra le bandierine: nessuno per il telaio di oggi (design exoframe pesante §2.4). */
    private static int buildFlag(FrameBuild build) {
        return switch (build) {
            case STANDARD -> 0;
            case HEAVY -> BUILD_HEAVY;
        };
    }
}
