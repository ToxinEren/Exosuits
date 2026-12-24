package com.toxineren.exoframes.station;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.toxineren.exoframes.core.armor.Appearance;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.armor.Tier;
import com.toxineren.exoframes.core.frame.FrameBuild;
import com.toxineren.exoframes.core.station.StationView;
import io.netty.buffer.Unpooled;
import io.netty.handler.codec.DecoderException;
import java.util.EnumMap;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import org.junit.jupiter.api.Test;

/**
 * Andata e ritorno della vista del telaio (design M4 §5.5 e §5.13) con {@link StationViewCodec}, da sola, nel pacchetto
 * {@code station_view} ({@link StationViewPacket}) e nei dati extra dell'apertura ({@link StationOpening}): si rilegge
 * uguale e il buffer resta vuoto, anche con la risposta dell'ultimo pulsante e i suoi due tipi di argomento (design M4
 * §19.3) e con i dati della riparazione (design M4 §19.4: i punti di un'unita' per pezzo, l'id del materiale e il suo
 * conto). La vista piu' lunga che il server puo' scrivere resta entro i 650 byte di design M4 §19.3, sotto il
 * kilobyte, e chi scrive e chi legge hanno lo stesso tetto per i testi della risposta e per l'id del materiale. I byte
 * della vista del telaio di oggi restano quelli di prima della corporatura, e la vista del pesante ne differisce nel
 * solo bit 6 delle bandierine (design exoframe pesante §2.4).
 */
class StationViewCodecTest {
    /** La chiave della risposta di "Ripara" senza materiale, con i suoi due argomenti (design M4 §19.3). */
    private static final String MISSING = "message.redstone_exoframes.station.missing";

    /** L'id del materiale predefinito del Rottame (design M4 §5.8). */
    private static final String IRON = "minecraft:iron_ingot";

    /**
     * I byte di {@link #fullView()} scritti dal codec prima che la vista avesse la corporatura, in esadecimale: la
     * vista del telaio di oggi resta identica, byte per byte (design exoframe pesante §2.4). Una riga per voce del
     * formato di {@link StationViewCodec}, nell'ordine: gli slot montati, i sei pezzi, la cella, le bandierine, la
     * scelta, il materiale con il suo conto e, su due righe, la risposta.
     */
    private static final String TODAYS_FULL_VIEW = "3f"
            + "0573637261703cb401003a6ea5ffffffff2d"
            + "0a696e647573747269616ce802e8020000000000ffffff00"
            + "0761726d6f72656400880400ffffff0000000000"
            + "096e657468657269746589058a05ffffffffffffffff00"
            + "0970726f746f7479706501a006000000000000000000"
            + "0573637261707fb40100123456ffffffff2d"
            + "01fc39904e"
            + "3f"
            + "07"
            + "146d696e6563726166743a69726f6e5f696e676f7406"
            + "01032a6d6573736167652e72656473746f6e655f65786f6672616d65732e73746174696f6e2e6d697373696e67"
            + "0200013101196974656d2e6d696e6563726166742e69726f6e5f696e676f74";

    /**
     * I sei pezzi con durate diverse e i colori ai due estremi e non dipinti, con i punti di un'unita' (45 per i due
     * Rottame, 0 per gli altri livelli), la cella, tutto vero, la scelta 7, il materiale con il suo conto e una
     * risposta con un argomento semplice e uno da tradurre.
     */
    private static StationView fullView() {
        Map<PieceSlot, StationView.PieceInfo> pieces = new EnumMap<>(PieceSlot.class);
        pieces.put(PieceSlot.HELMET, new StationView.PieceInfo(Tier.SCRAP, 60, 180, 0x3A6EA5, Appearance.UNPAINTED,
                45));
        pieces.put(PieceSlot.TORSO, new StationView.PieceInfo(Tier.INDUSTRIAL, 360, 360, 0, 0xFFFFFF));
        pieces.put(PieceSlot.LEFT_ARM, new StationView.PieceInfo(Tier.ARMORED, 0, 520, 0xFFFFFF, 0));
        pieces.put(PieceSlot.RIGHT_ARM, new StationView.PieceInfo(Tier.NETHERITE, 649, 650, Appearance.UNPAINTED,
                Appearance.UNPAINTED));
        pieces.put(PieceSlot.LEFT_LEG, new StationView.PieceInfo(Tier.PROTOTYPE, 1, 800, 0, 0));
        pieces.put(PieceSlot.RIGHT_LEG, new StationView.PieceInfo(Tier.SCRAP, 127, 180, 0x123456,
                Appearance.UNPAINTED, 45));
        return new StationView(pieces, Optional.of(new StationView.CellInfo(7_420, 10_000)), true, true, true, true,
                StationView.SELECT_ALL, true, true, IRON, 6, Optional.of(new StationView.Reply(3, MISSING,
                        List.of(StationView.ReplyArg.plain("1"),
                                StationView.ReplyArg.translatable("item.minecraft.iron_ingot")))));
    }

    private static StationView roundTrip(StationView view) {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        StationViewCodec.INSTANCE.write(buf, view);
        StationView read = StationViewCodec.INSTANCE.read(buf);
        assertEquals(0, buf.readableBytes(), "bytes left after reading the view");
        return read;
    }

    /** La stessa vista, del telaio della corporatura data. */
    private static StationView withBuild(StationView v, FrameBuild build) {
        return new StationView(v.pieces(), v.cell(), v.unlocked(), v.reinforced(), v.canToggleLock(), v.ownerOnly(),
                v.selection(), v.hasStowed(), v.free(), v.materialId(), v.materialCount(), v.reply(), build);
    }

    /** I byte che il codec scrive per la vista. */
    private static byte[] written(StationView view) {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        StationViewCodec.INSTANCE.write(buf, view);
        byte[] bytes = new byte[buf.readableBytes()];
        buf.readBytes(bytes);
        return bytes;
    }

    @Test
    void roundTripsAFullViewAndTheOpening() {
        StationView view = fullView();
        assertEquals(6, view.pieces().size());
        assertEquals(view, roundTrip(view));
        assertEquals(TODAYS_FULL_VIEW, HexFormat.of().formatHex(written(view)), "the bytes of the full view");
        for (PieceSlot missing : PieceSlot.values()) {
            // un bit spento per volta nel byte degli slot: ogni pezzo torna nel suo slot
            Map<PieceSlot, StationView.PieceInfo> five = new EnumMap<>(view.pieces());
            five.remove(missing);
            StationView partial = new StationView(five, view.cell(), true, true, true, true, StationView.SELECT_ALL,
                    true, true);
            assertEquals(partial, roundTrip(partial), "the full view without " + missing);
        }

        StationViewPacket packet = new StationViewPacket(42, view);
        FriendlyByteBuf packetBuf = new FriendlyByteBuf(Unpooled.buffer());
        StationViewPacket.CODEC.write(packetBuf, packet);
        assertEquals(packet, StationViewPacket.CODEC.read(packetBuf));
        assertEquals(0, packetBuf.readableBytes(), "bytes left after reading the packet");

        StationOpening opening = new StationOpening(new BlockPos(1, -60, 2),
                UUID.fromString("6c1f2a8e-93b4-4d57-a0e2-1b9f3c7d5e40"), view);
        FriendlyByteBuf openingBuf = new FriendlyByteBuf(Unpooled.buffer());
        opening.write(openingBuf);
        assertEquals(opening, StationOpening.read(openingBuf));
        assertEquals(0, openingBuf.readableBytes(), "bytes left after reading the opening");
    }

    @Test
    void roundTripsABareFrameWithoutCell() {
        StationView bare = new StationView(Map.of(), Optional.empty(), false, false, false, false, 0, false, false);
        StationView read = roundTrip(bare);
        assertEquals(bare, read);
        assertTrue(read.pieces().isEmpty() && read.cell().isEmpty(), "pieces or a cell out of nothing: " + read);
        assertArrayEquals(new byte[7], written(bare), "the bytes of the bare view");
        // una bandierina accesa per volta: ognuna torna nel suo campo
        for (int flag = 0; flag < 6; flag++) {
            StationView one = new StationView(Map.of(), Optional.empty(), flag == 0, flag == 1, flag == 2, flag == 3,
                    0, flag == 4, flag == 5);
            assertEquals(one, roundTrip(one), "the bare frame with only flag " + flag);
        }
    }

    /**
     * La corporatura sta nel bit 6 delle bandierine, che prima era libero (design exoframe pesante §2.4): la vista nuda
     * e quella piena del pesante sono lunghe quanto quelle del telaio di oggi e ne differiscono in un byte solo, di
     * quel bit; rilette, ridanno ciascuna la sua corporatura.
     */
    @Test
    void heavyBuildIsFlagBitSix() {
        StationView bare = new StationView(Map.of(), Optional.empty(), false, false, false, false, 0, false, false);
        for (StationView standard : List.of(bare, fullView())) {
            StationView heavy = withBuild(standard, FrameBuild.HEAVY);
            byte[] today = written(standard);
            byte[] bytes = written(heavy);
            assertEquals(today.length, bytes.length, "the length of the heavy view");
            int differing = 0;
            for (int i = 0; i < today.length; i++) {
                if (today[i] != bytes[i]) {
                    differing++;
                    assertEquals(0x40, today[i] ^ bytes[i], "the difference in byte " + i);
                }
            }
            assertEquals(1, differing, "how many bytes differ");
            assertEquals(standard, roundTrip(standard));
            assertEquals(FrameBuild.STANDARD, roundTrip(standard).build());
            assertEquals(heavy, roundTrip(heavy));
            assertEquals(FrameBuild.HEAVY, roundTrip(heavy).build());
        }
        // in una vista nuda le bandierine sono il terzo byte, dopo gli slot e la cella: il bit sta li', non altrove
        assertEquals(0x40, written(withBuild(bare, FrameBuild.HEAVY))[2], "the flags of the bare heavy view");
    }

    @Test
    void largestViewStaysWithinItsBudget() {
        Map<PieceSlot, StationView.PieceInfo> pieces = new EnumMap<>(PieceSlot.class);
        for (PieceSlot slot : PieceSlot.values()) {
            // l'id di livello piu' lungo e gli interi variabili piu' lunghi: la vista piu' grande che si possa scrivere
            pieces.put(slot, new StationView.PieceInfo(Tier.INDUSTRIAL, Integer.MAX_VALUE, Integer.MAX_VALUE,
                    0xFFFFFF, 0xFFFFFF, Integer.MAX_VALUE));
        }
        // l'id del materiale al tetto e il conto piu' grande; la risposta piu' lunga: il numero piu' grande, la chiave
        // e i due argomenti al tetto
        String hundred = "k".repeat(StationView.MAX_TEXT);
        StationView largest = new StationView(pieces,
                Optional.of(new StationView.CellInfo(Integer.MAX_VALUE, Integer.MAX_VALUE)), true, true, true, true,
                StationView.SELECT_ALL, true, true, hundred, Integer.MAX_VALUE, Optional.of(new StationView.Reply(
                        Integer.MAX_VALUE, hundred, List.of(StationView.ReplyArg.plain(hundred),
                                StationView.ReplyArg.translatable(hundred)))));
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        StationViewCodec.INSTANCE.write(buf, largest);
        int size = buf.readableBytes();
        assertTrue(size <= 650, "the largest view takes " + size + " bytes, over the 650 of design M4 §19.3");
        assertEquals(636, size, "the largest view, as the Javadoc of StationViewCodec counts it");
        assertEquals(largest, StationViewCodec.INSTANCE.read(buf));
        StationView largestHeavy = withBuild(largest, FrameBuild.HEAVY);
        assertEquals(636, written(largestHeavy).length, "the largest view of a heavy frame");
        assertEquals(largestHeavy, roundTrip(largestHeavy));
        FriendlyByteBuf full = new FriendlyByteBuf(Unpooled.buffer());
        StationViewCodec.INSTANCE.write(full, fullView());
        assertTrue(full.readableBytes() < 1_024, "the full view takes " + full.readableBytes() + " bytes");
    }

    @Test
    void roundTripsTheRepairFields() {
        Map<PieceSlot, StationView.PieceInfo> pieces = new EnumMap<>(PieceSlot.class);
        pieces.put(PieceSlot.HELMET, new StationView.PieceInfo(Tier.SCRAP, 0, 180, Appearance.UNPAINTED,
                Appearance.UNPAINTED, 45));
        pieces.put(PieceSlot.LEFT_ARM, new StationView.PieceInfo(Tier.INDUSTRIAL, 100, 240, Appearance.UNPAINTED,
                Appearance.UNPAINTED, 0));
        pieces.put(PieceSlot.RIGHT_LEG, new StationView.PieceInfo(Tier.SCRAP, 1, Integer.MAX_VALUE, 0, 0,
                Integer.MAX_VALUE));
        // l'id piu' lungo che la config ammette, 94 caratteri
        String id = "a_mod:" + "p".repeat(88);
        assertEquals(94, id.length());
        Optional<StationView.Reply> reply = Optional.of(new StationView.Reply(2, MISSING, List.of(
                StationView.ReplyArg.plain("1"), StationView.ReplyArg.translatable("item." + id.replace(':', '.')))));
        for (int count : new int[] {0, Integer.MAX_VALUE}) {
            StationView view = new StationView(pieces, Optional.empty(), false, false, false, false,
                    StationView.SELECT_ALL, false, false, id, count, Optional.empty());
            StationView read = roundTrip(view);
            assertEquals(view, read, "the view with the count " + count);
            assertEquals(List.of(45, 0, Integer.MAX_VALUE), read.pieces().values().stream()
                    .map(StationView.PieceInfo::unitPoints).toList(), "the unit points read back");
            assertEquals(id, read.materialId());
            assertEquals(count, read.materialCount());
            StationView answered = view.withReply(reply);
            assertEquals(answered, roundTrip(answered), "the view with the count " + count + " and a reply");
        }

        // un id di 101 caratteri scritto a mano, senza tetto, dopo i primi quattro byte di un telaio nudo (gli slot, la
        // cella, le bandierine e la scelta): chi legge lo rifiuta prima del record
        FriendlyByteBuf plain = new FriendlyByteBuf(Unpooled.buffer());
        StationViewCodec.INSTANCE.write(plain, new StationView(Map.of(), Optional.empty(), false, false, false, false,
                0, false, false));
        FriendlyByteBuf forged = new FriendlyByteBuf(Unpooled.buffer());
        forged.writeBytes(plain, 4);
        forged.writeUtf("k".repeat(StationView.MAX_TEXT + 1));
        forged.writeVarInt(0);
        forged.writeBoolean(false);
        assertThrows(DecoderException.class, () -> StationViewCodec.INSTANCE.read(forged));
    }

    @Test
    void roundTripsAReplyOfBothArgumentKinds() {
        StationView bare = new StationView(Map.of(), Optional.empty(), false, false, false, false, 0, false, false);
        StationView slotTaken = bare.withReply(Optional.of(new StationView.Reply(1,
                "message.redstone_exoframes.slot_taken", List.of())));
        assertEquals(slotTaken, roundTrip(slotTaken));
        StationView missing = bare.withReply(Optional.of(new StationView.Reply(7, MISSING, List.of(
                StationView.ReplyArg.plain("1"), StationView.ReplyArg.translatable("item.minecraft.iron_ingot")))));
        StationView read = roundTrip(missing);
        assertEquals(missing, read);
        assertEquals(List.of(false, true), read.reply().orElseThrow().args().stream()
                .map(StationView.ReplyArg::translatable).toList(), "the kinds of the two arguments");
        StationView none = roundTrip(bare);
        assertEquals(bare, none);
        assertEquals(Optional.empty(), none.reply());
    }

    @Test
    void replyTextsShareOneCapForWriterAndReader() {
        // un oggetto blocco con l'id piu' lungo che la config ammette, 94 caratteri: la sua chiave ne ha 100
        String id = "a_mod:" + "p".repeat(88);
        assertEquals(94, id.length());
        String blockKey = "block." + id.replace(':', '.');
        assertEquals(StationView.MAX_TEXT, blockKey.length());
        StationView view = new StationView(Map.of(), Optional.empty(), false, false, false, false, 0, false, false,
                "", 0, Optional.of(new StationView.Reply(1, MISSING, List.of(StationView.ReplyArg.plain("1"),
                        StationView.ReplyArg.translatable(blockKey)))));
        assertEquals(view, roundTrip(view));

        // una chiave di 101 caratteri scritta a mano, senza tetto, al posto della risposta: chi legge la rifiuta prima
        // del record
        FriendlyByteBuf plain = new FriendlyByteBuf(Unpooled.buffer());
        StationViewCodec.INSTANCE.write(plain, view.withReply(Optional.empty()));
        FriendlyByteBuf forged = new FriendlyByteBuf(Unpooled.buffer());
        forged.writeBytes(plain, plain.readableBytes() - 1);
        forged.writeBoolean(true);
        forged.writeVarInt(1);
        forged.writeUtf("k".repeat(StationView.MAX_TEXT + 1));
        forged.writeByte(0);
        assertThrows(DecoderException.class, () -> StationViewCodec.INSTANCE.read(forged));
    }
}
