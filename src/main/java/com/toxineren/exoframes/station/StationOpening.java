package com.toxineren.exoframes.station;

import com.toxineren.exoframes.core.station.BuildCost;
import com.toxineren.exoframes.core.station.BuildOffers;
import com.toxineren.exoframes.core.station.StationView;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;

/**
 * Cio' che il server sa quando apre la stazione e manda al client nei dati extra dell'apertura (design §5.2 e §5.5):
 * la posizione della meta' principale della stazione, l'identita' del telaio su cui si apre, fissato all'apertura
 * per tutta la vita del menu, la vista di quel telaio per chi apre ({@link StationView}, con la scelta iniziale) e il
 * listino di cio' che si costruisce ({@link BuildOffers}, design moduli §7.4), che non cambia finche' il server e'
 * acceso e quindi viaggia solo qui. Si scrive e si rilegge con i soli metodi di {@link FriendlyByteBuf} uguali sulle
 * quattro varianti, nello stesso ordine (la vista con {@link StationViewCodec}); nessun NBT e nessun codec degli stack.
 * <p>
 * Il listino, dopo la vista: un byte con quante voci ha e, per ognuna, {@code writeUtf} della chiave, un byte con
 * quante righe ha il suo costo e, per riga, {@code writeUtf} dell'id dell'oggetto e un byte con quanti ne servono; i
 * testi con il tetto {@link StationView#MAX_TEXT}, lo stesso quando si leggono.
 *
 * @param main la posizione della meta' principale della stazione
 * @param frameId l'identita' del telaio piazzato su cui il menu si apre
 * @param view la vista del telaio per il giocatore che apre
 * @param offers cio' che si costruisce su questo server, e quanto costa
 */
public record StationOpening(BlockPos main, UUID frameId, StationView view, BuildOffers offers) {
    public StationOpening {
        main = Objects.requireNonNull(main, "main must not be null").immutable();
        Objects.requireNonNull(frameId, "frameId must not be null");
        Objects.requireNonNull(view, "view must not be null");
        Objects.requireNonNull(offers, "offers must not be null");
    }

    /** Scrive l'apertura nei dati extra: lo scrittore che {@link StationMenu#open} passa ad Architectury. */
    public void write(FriendlyByteBuf buf) {
        buf.writeBlockPos(main);
        buf.writeUUID(frameId);
        StationViewCodec.INSTANCE.write(buf, view);
        buf.writeByte(offers.offers().size());
        offers.offers().forEach((key, cost) -> {
            buf.writeUtf(key, StationView.MAX_TEXT);
            buf.writeByte(cost.lines().size());
            for (BuildCost.Line line : cost.lines()) {
                buf.writeUtf(line.item(), StationView.MAX_TEXT);
                buf.writeByte(line.count());
            }
        });
    }

    /**
     * Rilegge l'apertura scritta da {@link #write}. La chiama subito il costruttore del menu del client: su Fabric
     * 1.21.1 il buffer dei dati extra si rilascia appena quel costruttore torna.
     */
    public static StationOpening read(FriendlyByteBuf buf) {
        BlockPos main = buf.readBlockPos();
        UUID frameId = buf.readUUID();
        StationView view = StationViewCodec.INSTANCE.read(buf);
        Map<String, BuildCost> offers = new LinkedHashMap<>();
        int count = buf.readUnsignedByte();
        for (int i = 0; i < count; i++) {
            offers.put(buf.readUtf(StationView.MAX_TEXT), readCost(buf));
        }
        return new StationOpening(main, frameId, view, new BuildOffers(offers));
    }

    private static BuildCost readCost(FriendlyByteBuf buf) {
        List<BuildCost.Line> lines = new ArrayList<>();
        int count = buf.readUnsignedByte();
        for (int i = 0; i < count; i++) {
            String item = buf.readUtf(StationView.MAX_TEXT);
            lines.add(new BuildCost.Line(item, buf.readUnsignedByte()));
        }
        return new BuildCost(lines);
    }
}
