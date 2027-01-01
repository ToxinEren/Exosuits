package com.toxineren.exoframes.compat;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Supplier;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/**
 * Pacchetti di rete tipizzati, indipendenti dalla versione: ogni canale ha un id, un tipo di messaggio e un
 * {@link PacketCodec}.
 * <p>
 * {@link #registerS2C} e {@link #registerC2S} vanno chiamati nell'init comune, su entrambi i lati: l'implementazione
 * decide da se' cosa registrare sul lato in cui gira (vedi i singoli metodi). Ogni id si registra una sola volta.
 * <p>
 * Thread: i gestori sono sempre eseguiti sul thread di gioco del lato che riceve (client per S2C, server per C2S),
 * mai sul thread di rete, quindi possono toccare il mondo direttamente. Le eccezioni lanciate da un gestore sono
 * registrate nel log dall'esecutore del thread di gioco della piattaforma e non si propagano a chi ha inviato il
 * pacchetto.
 */
public interface Net {
    /**
     * Registra un canale server -> client. Sul client registra il ricevitore; su un server dedicato registra solo il
     * tipo del pacchetto (dove la versione lo richiede, cioe' su 1.21.1, per poterlo inviare), perche' li' il
     * gestore lato client non deve esistere e una doppia registrazione dello stesso tipo fallirebbe.
     */
    <T> void registerS2C(ResourceLocation id, Class<T> type, PacketCodec<T> codec, BiConsumer<T, ClientContext> handler);

    /**
     * Registra un canale client -> server. La registrazione avviene su entrambi i lati: al client serve per poter
     * inviare, il gestore viene eseguito solo sul server, con il giocatore che ha inviato il pacchetto.
     */
    <T> void registerC2S(ResourceLocation id, Class<T> type, PacketCodec<T> codec, BiConsumer<T, ServerPlayer> handler);

    /**
     * Invia al giocatore un messaggio su un canale S2C registrato. Su NeoForge 1.21.1, se il client del giocatore non
     * ha negoziato il canale (un client senza la mod che ha superato la negoziazione), l'invio si salta in silenzio;
     * sugli altri target il pacchetto si invia sempre e un client senza il canale lo ignora.
     *
     * @throws IllegalStateException se l'id non e' registrato, o e' registrato per la direzione opposta (C2S)
     * @throws IllegalArgumentException se il messaggio non e' del tipo registrato per l'id
     */
    <T> void sendToPlayer(ServerPlayer player, ResourceLocation id, T msg);

    /**
     * Invia al giocatore, in un pacco solo ({@code ClientboundBundlePacket}, con cui il gioco manda un'entita' nuova),
     * un messaggio su un canale S2C registrato e, dietro, dei pacchetti del gioco, in quest'ordine. Il client gestisce
     * tutto il pacco in una volta, e fra l'uno e l'altro non disegna nessun fotogramma (design M4 §23.12). Il gestore
     * del messaggio non conti sull'ordine: su Fabric gira dopo i pacchetti che lo seguono, sempre prima del fotogramma.
     * Dove {@link #sendToPlayer} salterebbe l'invio, perche' il client non ha il canale, partono solo i pacchetti del
     * gioco.
     *
     * @throws IllegalStateException se l'id non e' registrato, o e' registrato per la direzione opposta (C2S)
     * @throws IllegalArgumentException se il messaggio non e' del tipo registrato per l'id
     */
    <T> void sendBundled(ServerPlayer player, ResourceLocation id, T msg, List<Packet<ClientGamePacketListener>> then);

    /**
     * Invia al server un messaggio su un canale C2S registrato (solo dal client).
     *
     * @throws IllegalStateException se l'id non e' registrato, o e' registrato per la direzione opposta (S2C)
     * @throws IllegalArgumentException se il messaggio non e' del tipo registrato per l'id
     */
    <T> void sendToServer(ResourceLocation id, T msg);

    /**
     * Il contesto di un pacchetto ricevuto sul client: il giocatore locale, ottenuto pigramente (il gestore gira gia'
     * sul thread del client, quindi il fornitore si puo' chiamare li').
     */
    record ClientContext(Supplier<Player> player) {
    }
}
