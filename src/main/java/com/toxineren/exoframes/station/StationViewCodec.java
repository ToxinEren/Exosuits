package com.toxineren.exoframes.station;

import com.toxineren.exoframes.compat.PacketCodec;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.armor.Tier;
import com.toxineren.exoframes.core.frame.FrameBuild;
import com.toxineren.exoframes.core.module.ModuleType;
import com.toxineren.exoframes.core.module.MountedModule;
import com.toxineren.exoframes.core.station.BuildOffers;
import com.toxineren.exoframes.core.station.ColorPreset;
import com.toxineren.exoframes.core.station.Colors;
import com.toxineren.exoframes.core.station.DyePalette;
import com.toxineren.exoframes.core.station.StationView;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.network.FriendlyByteBuf;

/**
 * Il codec della vista del telaio ({@link StationView}, design M4 §5.5), per i dati extra dell'apertura
 * ({@link StationOpening}) e per il pacchetto {@code station_view} ({@link StationViewPacket}). Usa solo interi
 * variabili, interi, booleani, byte e stringhe (l'id del livello, l'id del materiale e i testi della risposta), uguali
 * sui quattro buffer (su Fabric 1.21.1 un {@code FriendlyByteBuf} semplice, su NeoForge un
 * {@code RegistryFriendlyByteBuf}); niente NBT ne' codec degli stack. La vista piu' grande che il server possa scrivere
 * (sei pezzi con l'id di livello piu' lungo, gli interi variabili di 5 byte e tutti e dieci i moduli, l'id del
 * materiale di {@link StationView#MAX_TEXT} caratteri, la risposta piu' lunga, cioe' la chiave e due argomenti di
 * {@link StationView#MAX_TEXT} caratteri, la vernice piu' lunga, 230 byte: sedici conti di 5 byte, i due costi al
 * massimo della config e tre preset con le sei coppie; e dodici conti di 5 byte, quanti materiali diversi possono
 * volere le tre cose che si costruiscono) occupa 999 byte, sotto il kilobyte (design moduli §7.4), contro il limite di
 * 32 600 byte dei dati extra di Forge e NeoForge.
 * <p>
 * Formato, nell'ordine:
 * <ol>
 * <li>un byte con un bit per slot montato: il bit {@code i} e' lo slot {@code PieceSlot.values()[i]};</li>
 * <li>per ogni slot montato, nell'ordine di {@link PieceSlot}: {@code writeUtf} dell'id del livello
 * ({@link Tier#id()}), {@code writeVarInt} della durata e della durata massima, {@code writeInt} del colore primario e
 * del secondario ({@code -1} se non dipinto), {@code writeVarInt} dei punti di un'unita' di materiale (design M4
 * §19.4), un byte con i posti per i moduli, un byte con quanti moduli ha e un byte per modulo, nell'ordine di
 * montaggio: il tipo, nell'ordine di {@link ModuleType}, e il bit 7 acceso se li' funziona (design moduli §7.4);</li>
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
 * leggono;</li>
 * <li>la vernice (design M4 §21.7), sempre: {@code writeVarInt} dei sedici conti, nell'ordine di {@link DyePalette}, e
 * dei due costi, di una tinta e di un preset; un byte di bandierine: bit 0, 1 e 2 accesi se il preset 1, 2 e 3 non e'
 * vuoto, bit 3 la sola lettura; per ogni preset non vuoto un byte con un bit per slot che ha una coppia, come quello
 * degli slot montati, e per ognuno, nell'ordine di {@link PieceSlot}, {@code writeInt} del colore primario e del
 * secondario ({@code -1} quello del livello). Senza vernice ({@link StationView.PaintInfo#NONE}) sono 19 byte a
 * zero;</li>
 * <li>i materiali con cui si costruisce (design moduli §7.4): un byte con quanti sono e {@code writeVarInt} di quanti
 * oggetti ne ha il giocatore, nell'ordine di {@link BuildOffers#materials()}. Quali sono e quanti ne servono lo dice il
 * listino, che viaggia una volta sola con l'apertura.</li>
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

    /** Nel byte di un modulo, il bit che dice se li' funziona: sopra i tipi, che sono dieci. */
    private static final int MODULE_WORKS = 1 << 7;

    /** La sola lettura fra le bandierine della vernice: il bit dopo quelli dei tre preset. */
    private static final int PRESETS_READ_ONLY = 1 << StationView.PaintInfo.PRESETS;

    private StationViewCodec() {
    }

    @Override
    public void write(FriendlyByteBuf buf, StationView view) {
        buf.writeByte(slotBits(view.pieces().keySet()));
        for (PieceSlot slot : PieceSlot.values()) {
            StationView.PieceInfo piece = view.pieces().get(slot);
            if (piece != null) {
                buf.writeUtf(piece.tier().id());
                buf.writeVarInt(piece.durability());
                buf.writeVarInt(piece.maxDurability());
                buf.writeInt(piece.primary());
                buf.writeInt(piece.secondary());
                buf.writeVarInt(piece.unitPoints());
                buf.writeByte(piece.places());
                buf.writeByte(piece.modules().size());
                for (MountedModule module : piece.modules()) {
                    buf.writeByte(module.type().ordinal() | flag(module.works(), MODULE_WORKS));
                }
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
        writePaint(buf, view.paint());
        buf.writeByte(view.owned().size());
        for (int count : view.owned()) {
            buf.writeVarInt(count);
        }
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
                int places = buf.readUnsignedByte();
                pieces.put(slot, new StationView.PieceInfo(tier, durability, maxDurability, primary, secondary,
                        unitPoints, places, readModules(buf)));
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
        StationView.PaintInfo paint = readPaint(buf);
        List<Integer> owned = new ArrayList<>();
        int materials = buf.readUnsignedByte();
        for (int i = 0; i < materials; i++) {
            owned.add(buf.readVarInt());
        }
        return new StationView(pieces, cell, (flags & UNLOCKED) != 0, (flags & REINFORCED) != 0,
                (flags & CAN_TOGGLE_LOCK) != 0, (flags & OWNER_ONLY) != 0, selection, (flags & HAS_STOWED) != 0,
                (flags & FREE) != 0, materialId, materialCount, reply,
                (flags & BUILD_HEAVY) != 0 ? FrameBuild.HEAVY : FrameBuild.STANDARD, paint, owned);
    }

    private static List<MountedModule> readModules(FriendlyByteBuf buf) {
        List<MountedModule> modules = new ArrayList<>();
        int count = buf.readUnsignedByte();
        for (int i = 0; i < count; i++) {
            int module = buf.readUnsignedByte();
            modules.add(new MountedModule(ModuleType.values()[module & ~MODULE_WORKS], (module & MODULE_WORKS) != 0));
        }
        return modules;
    }

    private static void writePaint(FriendlyByteBuf buf, StationView.PaintInfo paint) {
        for (int count : paint.dyes()) {
            buf.writeVarInt(count);
        }
        buf.writeVarInt(paint.dyesPerRegion());
        buf.writeVarInt(paint.presetDyesPerRegion());
        int flags = flag(paint.presetsReadOnly(), PRESETS_READ_ONLY);
        for (int preset = 0; preset < StationView.PaintInfo.PRESETS; preset++) {
            flags |= flag(!paint.presets().get(preset).slots().isEmpty(), 1 << preset);
        }
        buf.writeByte(flags);
        for (ColorPreset preset : paint.presets()) {
            if (!preset.slots().isEmpty()) {
                buf.writeByte(slotBits(preset.slots().keySet()));
                // le coppie di un preset sono nell'ordine di PieceSlot
                for (Colors colours : preset.slots().values()) {
                    buf.writeInt(colours.primary());
                    buf.writeInt(colours.secondary());
                }
            }
        }
    }

    private static StationView.PaintInfo readPaint(FriendlyByteBuf buf) {
        List<Integer> dyes = new ArrayList<>();
        for (int dye = 0; dye < DyePalette.DYES; dye++) {
            dyes.add(buf.readVarInt());
        }
        int dyesPerRegion = buf.readVarInt();
        int presetDyesPerRegion = buf.readVarInt();
        int flags = buf.readUnsignedByte();
        List<ColorPreset> presets = new ArrayList<>();
        for (int preset = 0; preset < StationView.PaintInfo.PRESETS; preset++) {
            presets.add((flags & (1 << preset)) != 0 ? readPreset(buf) : ColorPreset.EMPTY);
        }
        return new StationView.PaintInfo(dyes, dyesPerRegion, presetDyesPerRegion, presets,
                (flags & PRESETS_READ_ONLY) != 0);
    }

    private static ColorPreset readPreset(FriendlyByteBuf buf) {
        int paired = buf.readUnsignedByte();
        Map<PieceSlot, Colors> slots = new EnumMap<>(PieceSlot.class);
        for (PieceSlot slot : PieceSlot.values()) {
            if ((paired & (1 << slot.ordinal())) != 0) {
                int primary = buf.readInt();
                slots.put(slot, new Colors(primary, buf.readInt()));
            }
        }
        return new ColorPreset(slots);
    }

    /** I bit di quegli slot: il bit {@code i} e' lo slot {@code PieceSlot.values()[i]}. */
    private static int slotBits(Set<PieceSlot> slots) {
        int bits = 0;
        for (PieceSlot slot : slots) {
            bits |= 1 << slot.ordinal();
        }
        return bits;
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
