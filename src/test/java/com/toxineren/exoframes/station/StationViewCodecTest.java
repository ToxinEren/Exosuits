package com.toxineren.exoframes.station;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.toxineren.exoframes.core.armor.Appearance;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.armor.Tier;
import com.toxineren.exoframes.core.config.ConfigValidation;
import com.toxineren.exoframes.core.frame.FrameBuild;
import com.toxineren.exoframes.core.station.ColorPreset;
import com.toxineren.exoframes.core.station.Colors;
import com.toxineren.exoframes.core.station.DyePalette;
import com.toxineren.exoframes.core.station.StationView;
import io.netty.buffer.Unpooled;
import io.netty.handler.codec.DecoderException;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import org.junit.jupiter.api.Test;

/**
 * Andata e ritorno della vista del telaio (design M4 §5.5 e §5.13) con {@link StationViewCodec}, da sola, nel pacchetto
 * {@code station_view} ({@link StationViewPacket}) e nei dati extra dell'apertura ({@link StationOpening}): si rilegge
 * uguale e il buffer resta vuoto, anche con la risposta dell'ultimo pulsante e i suoi due tipi di argomento (design M4
 * §19.3), con i dati della riparazione (design M4 §19.4: i punti di un'unita' per pezzo, l'id del materiale e il suo
 * conto) e con quelli della vernice (design M4 §21.7: le tinte, i costi e i preset). La vista piu' lunga che il server
 * puo' scrivere resta di 866 byte, sotto il kilobyte, e chi scrive e chi legge hanno lo stesso tetto per i testi della
 * risposta e per l'id del materiale. I byte della vista del telaio di oggi restano quelli di prima della corporatura,
 * con quelli della vernice in coda, e la vista del pesante ne differisce nel solo bit 6 delle bandierine (design
 * exoframe pesante §2.4).
 */
class StationViewCodecTest {
    /** La chiave della risposta di "Ripara" senza materiale, con i suoi due argomenti (design M4 §19.3). */
    private static final String MISSING = "message.redstone_exoframes.station.missing";

    /** L'id del materiale predefinito del Rottame (design M4 §5.8). */
    private static final String IRON = "minecraft:iron_ingot";

    /**
     * I byte di {@link #fullView()} scritti dal codec prima che la vista avesse la corporatura e la vernice, in
     * esadecimale: la vista del telaio di oggi resta identica, byte per byte (design exoframe pesante §2.4), e la
     * vernice sta in coda ({@link #NO_PAINT}). Una riga per voce del formato di {@link StationViewCodec}, nell'ordine:
     * gli slot montati, i sei pezzi, la cella, le bandierine, la scelta, il materiale con il suo conto e, su due righe,
     * la risposta.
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
     * La coda di una vista senza vernice ({@link StationView.PaintInfo#NONE}, design M4 §21.7): sedici conti, due costi
     * e il byte delle bandierine, tutti a zero.
     */
    private static final String NO_PAINT = "00".repeat(19);

    /**
     * La vernice delle prove: sedici conti tutti diversi, da uno a cinque byte, due costi diversi e tre preset pieni,
     * ognuno con i suoi dodici colori diversi.
     */
    private static final StationView.PaintInfo PAINT = new StationView.PaintInfo(
            List.of(0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 127, 128, 300, 2_368, 16_384, Integer.MAX_VALUE), 1, 64,
            List.of(fullPreset(0x10), fullPreset(0x3A6E00), fullPreset(0xFFFFF0)), false);

    /**
     * I byte di {@link #PAINT}, scritti a mano dal formato di design M4 §21.7: i sedici conti, i due costi, le
     * bandierine (i tre preset ci sono) e, per ogni preset, il byte degli slot e una riga ogni due coppie.
     */
    private static final String PAINT_BYTES = "00010203040506070809" + "7f" + "8001" + "ac02" + "c012" + "808001"
            + "ffffffff07"
            + "0140"
            + "07"
            + "3f"
            + "0000001000000011" + "0000001200000013"
            + "0000001400000015" + "0000001600000017"
            + "0000001800000019" + "0000001a0000001b"
            + "3f"
            + "003a6e00003a6e01" + "003a6e02003a6e03"
            + "003a6e04003a6e05" + "003a6e06003a6e07"
            + "003a6e08003a6e09" + "003a6e0a003a6e0b"
            + "3f"
            + "00fffff000fffff1" + "00fffff200fffff3"
            + "00fffff400fffff5" + "00fffff600fffff7"
            + "00fffff800fffff9" + "00fffffa00fffffb";

    /** Un preset con le sei coppie: dodici colori di fila da quello dato, primario e secondario di uno slot vicini. */
    private static ColorPreset fullPreset(int first) {
        Map<PieceSlot, Colors> slots = new EnumMap<>(PieceSlot.class);
        for (PieceSlot slot : PieceSlot.values()) {
            slots.put(slot, new Colors(first + 2 * slot.ordinal(), first + 2 * slot.ordinal() + 1));
        }
        return new ColorPreset(slots);
    }

    /** Un telaio nudo, senza cella, con tutto spento e senza vernice: i suoi byte sono tutti zero. */
    private static StationView bareView() {
        return new StationView(Map.of(), Optional.empty(), false, false, false, false, 0, false, false);
    }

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
                v.selection(), v.hasStowed(), v.free(), v.materialId(), v.materialCount(), v.reply(), build,
                v.paint());
    }

    /** I byte che il codec scrive per la vista. */
    private static byte[] written(StationView view) {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        StationViewCodec.INSTANCE.write(buf, view);
        byte[] bytes = new byte[buf.readableBytes()];
        buf.readBytes(bytes);
        return bytes;
    }

    /** I byte che il codec scrive per la vista, in esadecimale. */
    private static String hex(StationView view) {
        return HexFormat.of().formatHex(written(view));
    }

    /** Le due viste sono lunghe uguali e i loro byte differiscono in uno solo, e li' nel solo bit dato. */
    private static void assertOnlyThatBitDiffers(int bit, StationView off, StationView on) {
        byte[] before = written(off);
        byte[] after = written(on);
        assertEquals(before.length, after.length, "the length of the view with the bit on");
        int differing = 0;
        for (int i = 0; i < before.length; i++) {
            if (before[i] != after[i]) {
                differing++;
                assertEquals(1 << bit, before[i] ^ after[i], "the difference in byte " + i);
            }
        }
        assertEquals(1, differing, "how many bytes differ");
    }

    @Test
    void roundTripsAFullViewAndTheOpening() {
        StationView plain = fullView();
        assertEquals(6, plain.pieces().size());
        assertEquals(plain, roundTrip(plain));
        assertEquals(TODAYS_FULL_VIEW + NO_PAINT, hex(plain), "the bytes of the full view");
        StationView view = plain.withPaint(PAINT);
        assertEquals(view, roundTrip(view));
        assertEquals(TODAYS_FULL_VIEW + PAINT_BYTES, hex(view), "the bytes of the full view with its paint");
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
        StationView bare = bareView();
        StationView read = roundTrip(bare);
        assertEquals(bare, read);
        assertTrue(read.pieces().isEmpty() && read.cell().isEmpty(), "pieces or a cell out of nothing: " + read);
        assertEquals(StationView.PaintInfo.NONE, read.paint(), "dyes or presets out of nothing");
        assertArrayEquals(new byte[7 + 19], written(bare), "the bytes of the bare view, with no paint at the end");
        // una bandierina accesa per volta: ognuna torna nel suo campo
        for (int flag = 0; flag < 6; flag++) {
            StationView one = new StationView(Map.of(), Optional.empty(), flag == 0, flag == 1, flag == 2, flag == 3,
                    0, flag == 4, flag == 5);
            assertEquals(one, roundTrip(one), "the bare frame with only flag " + flag);
        }
    }

    /**
     * La corporatura sta nel bit 6 delle bandierine, che prima era libero (design exoframe pesante §2.4): la vista nuda
     * e quella piena del pesante, senza vernice e con la vernice, sono lunghe quanto quelle del telaio di oggi e ne
     * differiscono in un byte solo, di quel bit; rilette, ridanno ciascuna la sua corporatura.
     */
    @Test
    void heavyBuildIsFlagBitSix() {
        StationView bare = bareView();
        for (StationView standard : List.of(bare, fullView(), fullView().withPaint(PAINT))) {
            StationView heavy = withBuild(standard, FrameBuild.HEAVY);
            assertOnlyThatBitDiffers(6, standard, heavy);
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
        StationView unpainted = new StationView(pieces,
                Optional.of(new StationView.CellInfo(Integer.MAX_VALUE, Integer.MAX_VALUE)), true, true, true, true,
                StationView.SELECT_ALL, true, true, hundred, Integer.MAX_VALUE, Optional.of(new StationView.Reply(
                        Integer.MAX_VALUE, hundred, List.of(StationView.ReplyArg.plain(hundred),
                                StationView.ReplyArg.translatable(hundred)))));
        // i sedici conti piu' grandi, i due costi al massimo della config e i tre preset pieni
        StationView largest = unpainted.withPaint(new StationView.PaintInfo(
                Collections.nCopies(DyePalette.DYES, Integer.MAX_VALUE), ConfigValidation.MAX_DYES_PER_REGION,
                ConfigValidation.MAX_DYES_PER_REGION, PAINT.presets(), true));
        int size = written(largest).length;
        assertEquals(866, size, "the largest view, as the Javadoc of StationViewCodec counts it");
        assertTrue(size < 1_024, "the largest view takes " + size + " bytes, over the kilobyte of design M4 §5.5");
        assertEquals(largest, roundTrip(largest));
        StationView largestHeavy = withBuild(largest, FrameBuild.HEAVY);
        assertEquals(866, written(largestHeavy).length, "the largest view of a heavy frame");
        assertEquals(largestHeavy, roundTrip(largestHeavy));
        assertEquals(636 + 19, written(unpainted).length, "the same view without paint: as before, and its 19 zeros");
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
                    StationView.SELECT_ALL, false, false, id, count, Optional.empty()).withPaint(PAINT);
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
        // cella, le bandierine e la scelta) e prima degli altri (il conto, la risposta e la vernice): chi legge lo
        // rifiuta prima del record
        FriendlyByteBuf plain = new FriendlyByteBuf(Unpooled.buffer());
        StationViewCodec.INSTANCE.write(plain, bareView());
        FriendlyByteBuf forged = new FriendlyByteBuf(Unpooled.buffer());
        forged.writeBytes(plain, 4);
        forged.writeUtf("k".repeat(StationView.MAX_TEXT + 1));
        assertEquals("", plain.readUtf(), "the id the forged one takes the place of");
        forged.writeBytes(plain);
        assertThrows(DecoderException.class, () -> StationViewCodec.INSTANCE.read(forged));
    }

    @Test
    void roundTripsAReplyOfBothArgumentKinds() {
        // con la vernice, che nel buffer viene subito dopo la risposta
        StationView bare = bareView().withPaint(PAINT);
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

        // una chiave di 101 caratteri scritta a mano, senza tetto, al posto della risposta, che sta prima dei 19 byte
        // della vernice: chi legge la rifiuta prima del record
        FriendlyByteBuf plain = new FriendlyByteBuf(Unpooled.buffer());
        StationViewCodec.INSTANCE.write(plain, view.withReply(Optional.empty()));
        FriendlyByteBuf forged = new FriendlyByteBuf(Unpooled.buffer());
        forged.writeBytes(plain, plain.readableBytes() - 1 - 19);
        assertFalse(plain.readBoolean(), "the byte the forged reply takes the place of");
        forged.writeBoolean(true);
        forged.writeVarInt(1);
        forged.writeUtf("k".repeat(StationView.MAX_TEXT + 1));
        forged.writeByte(0);
        forged.writeBytes(plain);
        assertThrows(DecoderException.class, () -> StationViewCodec.INSTANCE.read(forged));
    }

    /**
     * Le tinte, i due costi e i tre preset di un giocatore (design M4 §21.7), su un telaio nudo: si rileggono ognuno al
     * suo posto, e i byte sono quelli scritti a mano dal formato, in coda a quelli di prima.
     */
    @Test
    void roundTripsDyesCostsAndPresets() {
        StationView view = bareView().withPaint(PAINT);
        assertEquals("00".repeat(7) + PAINT_BYTES, hex(view), "the bytes of the bare view with its paint");
        StationView read = roundTrip(view);
        assertEquals(PAINT.dyes(), read.paint().dyes());
        assertEquals(1, read.paint().dyesPerRegion());
        assertEquals(64, read.paint().presetDyesPerRegion());
        assertEquals(PAINT.presets(), read.paint().presets());
        assertEquals(view, read);
    }

    /**
     * Le tre assenze di un preset (design M4 §21.5, punto 5) restano diverse: il preset vuoto, lo slot senza coppia,
     * che "applica" non tocca, e il colore assente, che riporta il pezzo a quello del livello.
     */
    @Test
    void threeKindsOfAbsence() {
        Colors tierColours = new Colors(Appearance.UNPAINTED, Appearance.UNPAINTED);
        ColorPreset second = new ColorPreset(Map.of(PieceSlot.HELMET, new Colors(0x3A6EA5, Appearance.UNPAINTED),
                PieceSlot.RIGHT_LEG, tierColours));
        ColorPreset third = new ColorPreset(Map.of(PieceSlot.TORSO, new Colors(Appearance.UNPAINTED, 0)));
        StationView view = bareView().withPaint(new StationView.PaintInfo(StationView.PaintInfo.NONE.dyes(), 0, 0,
                List.of(ColorPreset.EMPTY, second, third), false));
        // dopo i conti e i costi: i preset 2 e 3, l'elmo e la gamba destra con le loro coppie, il torso con la sua
        assertEquals("00".repeat(7 + 18) + "06" + "21" + "003a6ea5ffffffff" + "ffffffffffffffff"
                + "02" + "ffffffff00000000", hex(view), "the bytes of the three presets");
        List<ColorPreset> read = roundTrip(view).paint().presets();
        assertEquals(ColorPreset.EMPTY, read.get(0), "the empty preset");
        assertEquals(Set.of(PieceSlot.HELMET, PieceSlot.RIGHT_LEG), read.get(1).slots().keySet(),
                "the slots of the second preset");
        assertEquals(tierColours, read.get(1).slots().get(PieceSlot.RIGHT_LEG), "a pair of two tier colours");
        assertEquals(List.of(ColorPreset.EMPTY, second, third), read);
    }

    /**
     * La sola lettura dei preset (design M4 §21.5, punto 9) e' il bit 3 delle bandierine della vernice, l'ultimo byte
     * di una vista senza preset: quelle del telaio, lucchetto compreso, e il resto della vista non cambiano.
     */
    @Test
    void presetsReadOnlyTravels() {
        for (StationView open : List.of(bareView(), fullView(), fullView().withPaint(PAINT))) {
            StationView.PaintInfo paint = open.paint();
            StationView closed = open.withPaint(new StationView.PaintInfo(paint.dyes(), paint.dyesPerRegion(),
                    paint.presetDyesPerRegion(), paint.presets(), true));
            assertOnlyThatBitDiffers(3, open, closed);
            assertFalse(roundTrip(open).paint().presetsReadOnly(), "the presets of a view that says nothing");
            assertTrue(roundTrip(closed).paint().presetsReadOnly(), "the presets of a read-only view");
            assertEquals(closed, roundTrip(closed));
        }
        StationView closed = bareView().withPaint(new StationView.PaintInfo(StationView.PaintInfo.NONE.dyes(), 0, 0,
                StationView.PaintInfo.NONE.presets(), true));
        assertEquals("00".repeat(7 + 18) + "08", hex(closed), "the bytes of the bare view with read-only presets");
    }
}
