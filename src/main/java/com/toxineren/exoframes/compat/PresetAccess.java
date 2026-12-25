package com.toxineren.exoframes.compat;

import com.toxineren.exoframes.core.station.ColorPreset;
import java.util.List;
import java.util.UUID;
import net.minecraft.server.MinecraftServer;

/**
 * I tre preset di colori di ogni giocatore (design M4 §5.10 e §21.5), salvati sul server.
 * <p>
 * Un preset e' del giocatore, in quel mondo: non lo segue in un altro, e non e' ne' del telaio ne' della stazione.
 * Tutti stanno in un solo SavedData nel DimensionDataStorage dell'overworld, in un file loro
 * ({@code data/redstone_exoframes_presets.dat}), la stessa implementazione sui quattro target: una sezione nuova nel
 * registro dei telai ({@link FrameStateAccess}) la cancellerebbe in silenzio il primo salvataggio di una versione
 * della mod che non la conosce. Il file si legge alla prima richiesta e lo scrive il gioco ai suoi salvataggi: un
 * arresto brusco puo' perdere gli ultimi preset salvati, che sono colori e non oggetti (design M4 §5.14).
 * <p>
 * Le operazioni sono solo sul server, sul thread di gioco. Se il file viene da una versione piu' recente della mod, o
 * e' rovinato e scriverlo metterebbe a rischio cio' che resta da salvare (design M4 §21.5, punti 7 e 8), i preset sono
 * in sola lettura fino al riavvio: tutti vuoti, e nulla si salva; lo dice un ERROR alla lettura. Gli argomenti null
 * sono rifiutati subito con un'eccezione.
 */
public interface PresetAccess {
    /**
     * I tre preset del giocatore, sempre tre, nell'ordine; {@link ColorPreset#EMPTY} quelli che non ha salvato, e tutti
     * e tre in sola lettura ({@link #readOnly}). La lista non si modifica e non cambia dopo: un preset salvato ne fa
     * un'altra, cosi' chi confronta due letture con {@code equals} vede il cambio.
     */
    List<ColorPreset> presets(MinecraftServer server, UUID player);

    /** Vero se i preset del mondo sono in sola lettura: vuoti per tutti, e {@link #save} non cambia nulla. */
    boolean readOnly(MinecraftServer server);

    /**
     * Salva {@code colours} come preset {@code preset} (0-2) del giocatore, al posto di tutto quello che c'era;
     * {@link ColorPreset#EMPTY} lo svuota. Arriva sul disco al prossimo salvataggio del gioco.
     *
     * @return false in sola lettura, e nulla cambia
     * @throws IndexOutOfBoundsException se {@code preset} non e' 0, 1 o 2
     */
    boolean save(MinecraftServer server, UUID player, int preset, ColorPreset colours);
}
