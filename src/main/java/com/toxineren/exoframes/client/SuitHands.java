package com.toxineren.exoframes.client;

import com.toxineren.exoframes.frame.SuitMotion;
import dev.architectury.event.events.client.ClientTickEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.world.InteractionHand;

/**
 * Le mani in prima persona (design M4 §23.3): scendono entrando in un telaio e mentre il cambio della cella conta, e
 * poi risalgono. Non e' un disegno nuovo ma il gesto con cui il gioco cambia l'oggetto in mano
 * ({@link ItemInHandRenderer#itemUsed}), chiesto per le due mani alla fine di ogni tick in cui devono stare giu': la
 * mano scende in un tick, e quando non lo si chiede piu' il gioco la rialza in tre. Scende anche cio' che si tiene. Si
 * colpisce e si usa come prima, e per chi guarda non cambia nulla.
 * <p>
 * Entrando, la tuta arriva nello stesso istante dell'annuncio ({@link SuitMotion}), e il suo braccio comparirebbe di
 * colpo al posto della mano: finche' la mano non e' giu' {@link FirstPersonArm} lascia disegnare quella del gioco
 * ({@link #gameHand}). Scende la mano, sale il braccio della tuta.
 * <p>
 * Nessun conto suo: quello dell'ingresso va con i tick del giocatore ({@link SuitMotion#sinceEntry}), che in pausa
 * stanno fermi, mentre l'evento di fine tick del client gira anche in pausa. Solo client.
 */
public final class SuitHands {
    /** Per quanti tick dall'ingresso le mani stanno giu', compreso il primo, in cui scendono. */
    private static final float ENTRY_TICKS = 5f;

    /** Quanti tick impiega la mano a scendere: il gioco la porta giu' nel tick dopo quello in cui glielo si chiede. */
    private static final float FALL_TICKS = 1f;

    private SuitHands() {
    }

    /**
     * Registra l'evento del client. Una volta, da {@link RedstoneExoframesClient#init()}, dopo
     * {@link CellSwapKey#register()}: nello stesso tick legge il conto che il tasto ha appena fatto.
     */
    public static void register() {
        ClientTickEvent.CLIENT_POST.register(SuitHands::tick);
    }

    /**
     * Vero se le mani devono stare giu': nei primi cinque tick di un ingresso, con {@code sinceEntry} tick passati
     * (infinito per chi non e' entrato), o finche' il cambio della cella mostra la percentuale. Java puro.
     */
    static boolean down(float sinceEntry, boolean counting) {
        return counting || sinceEntry < ENTRY_TICKS;
    }

    /**
     * Vero finche', entrando, si vede ancora la mano del gioco: il primo tick, quello in cui scende. Java puro.
     */
    static boolean gameHand(float sinceEntry) {
        return sinceEntry < FALL_TICKS;
    }

    private static void tick(Minecraft minecraft) {
        LocalPlayer player = minecraft.player;
        if (player != null && down(SuitMotion.sinceEntry(player, 0f), CellSwapKey.counting())) {
            ItemInHandRenderer hands = minecraft.gameRenderer.itemInHandRenderer;
            hands.itemUsed(InteractionHand.MAIN_HAND);
            hands.itemUsed(InteractionHand.OFF_HAND);
        }
    }
}
