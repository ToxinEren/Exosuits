package com.toxineren.exoframes.frame;

import com.google.common.collect.MapMaker;
import com.toxineren.exoframes.RedstoneExoframes;
import com.toxineren.exoframes.compat.Compat;
import com.toxineren.exoframes.compat.FrameStateAccess;
import com.toxineren.exoframes.compat.Ids;
import com.toxineren.exoframes.compat.PacketCodec;
import com.toxineren.exoframes.core.frame.FrameState;
import com.toxineren.exoframes.core.module.Activation;
import com.toxineren.exoframes.core.module.ModuleType;
import java.util.Map;
import java.util.Optional;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/**
 * Un modulo che si accende e si spegne con un tasto (design moduli §8): oggi il visore notturno, con N. Il client
 * chiede con {@link #request}, e qui il server decide, solo dal suo registro.
 * <p>
 * Il tasto cambia cio' che il giocatore vuole, {@link FrameState#activeToggles}, che si salva con il telaio: resta
 * com'e' sotto il 10 %, con il pezzo rotto, dopo un'uscita, una morte e un riavvio. Se il modulo e' acceso davvero lo
 * dicono a ogni istante le regole ({@code FrameRules.evaluate}), quindi con una cella nuova torna da solo.
 * <p>
 * Si scrive con {@link FrameStateAccess#mutate} e poi {@link FrameStateAccess#syncTo}, mai con {@code changeWorn}: un
 * tasto non e' un cambio strutturale, che farebbe salvare tutto il registro all'uscita del giocatore. Lo stato si manda
 * da qui perche' sotto il 10 % il tasto non cambia gli effetti, e il tick dell'energia ({@link SuitTick}) non lo
 * manderebbe.
 */
public final class ModuleToggle {
    /** Messaggio sulla barra delle azioni a chi preme il tasto del visore senza averne uno montato. */
    public static final String NO_NIGHT_VISOR = "message." + RedstoneExoframes.MOD_ID + ".no_night_visor";

    /**
     * Il tick del server dell'ultima richiesta, per oggetto giocatore: chiavi deboli confrontate per identita', come i
     * record di {@link SuitTick}, quindi la voce se ne va con il giocatore.
     */
    private static final Map<ServerPlayer, Long> LAST_REQUEST = new MapMaker().weakKeys().makeMap();

    private ModuleToggle() {
    }

    /**
     * Registra il pacchetto C2S: il gestore inoltra a {@link #handle} con il tick del server e basta. Una volta,
     * nell'init comune, su entrambi i lati.
     */
    public static void registerNet() {
        Compat.net().registerC2S(Packet.ID, Packet.class, Packet.CODEC,
                (packet, player) -> handle(player, packet, player.server.getTickCount()));
    }

    /** Dal client: chiede al server di accendere il modulo se il giocatore lo tiene spento, di spegnerlo altrimenti. */
    public static void request(ModuleType module) {
        Compat.net().sendToServer(Packet.ID, new Packet(module.ordinal()));
    }

    /**
     * La richiesta del giocatore al tick {@code now} del server. In ordine:
     * <ol>
     * <li>nulla, senza dire nulla, se il giocatore non indossa un telaio nel registro, non e' vivo o e' spettatore, o
     * se quel numero non e' di un modulo che si accende e si spegne;</li>
     * <li>nulla, in silenzio, se ne ha gia' fatta una in questo tick: ogni cambio manda lo stato intero, e un client
     * manomesso non deve farne partire quanti ne vuole;</li>
     * <li>se il modulo non e' montato su nessun pezzo, per il visore, il solo che ha un tasto, il messaggio
     * {@link #NO_NIGHT_VISOR}, e basta;</li>
     * <li>il modulo passa da acceso a spento o viceversa fra quelli che il giocatore vuole, e lo stato parte.</li>
     * </ol>
     * Un modulo montato che adesso non va (pezzo rotto, oltre i posti, energia bassa) si accende e si spegne lo stesso:
     * vale da quando torna in ordine. Pubblico per i test, che lo chiamano con tempi propri.
     */
    public static void handle(ServerPlayer player, Packet packet, long now) {
        FrameStateAccess frames = Compat.frameState();
        Optional<FrameState> worn = frames.get(player);
        Optional<ModuleType> asked = packet.type();
        if (worn.isEmpty() || !player.isAlive() || player.isSpectator() || asked.isEmpty()) {
            return;
        }
        Long last = LAST_REQUEST.put(player, now);
        if (last != null && last == now) {
            return;
        }
        ModuleType module = asked.get();
        if (!fitted(worn.get(), module)) {
            if (module == ModuleType.NIGHT_VISION) {
                FrameInteractions.tell(player, NO_NIGHT_VISOR);
            }
            return;
        }
        frames.mutate(player, state -> {
            if (!state.activeToggles().remove(module)) {
                state.activeToggles().add(module);
            }
        });
        frames.syncTo(player);
    }

    /** Vero se il telaio ha quel modulo montato su un pezzo qualunque, anche se adesso non va. */
    static boolean fitted(FrameState state, ModuleType module) {
        return state.modules().values().stream().anyMatch(modules -> modules.contains(module));
    }

    /**
     * Pacchetto C2S {@code module_toggle}: il modulo da accendere o spegnere, come numero d'ordine in
     * {@link ModuleType}. Il codec non filtra nulla: un numero che non vuol dire niente lo scarta {@link #handle}.
     *
     * @param module il numero d'ordine del tipo, un intero a lunghezza variabile
     */
    public record Packet(int module) {
        /** L'id del canale. */
        public static final ResourceLocation ID = Ids.of("module_toggle");

        /** Il codec: un {@code VarInt}. */
        public static final PacketCodec<Packet> CODEC = new PacketCodec<>() {
            @Override
            public void write(FriendlyByteBuf buf, Packet msg) {
                buf.writeVarInt(msg.module());
            }

            @Override
            public Packet read(FriendlyByteBuf buf) {
                return new Packet(buf.readVarInt());
            }
        };

        /** Il modulo chiesto; vuoto se il numero non e' di nessuno, o e' di uno che non si accende e non si spegne. */
        private Optional<ModuleType> type() {
            ModuleType[] types = ModuleType.values();
            return module >= 0 && module < types.length && types[module].activation() == Activation.TOGGLE
                    ? Optional.of(types[module]) : Optional.empty();
        }
    }
}
