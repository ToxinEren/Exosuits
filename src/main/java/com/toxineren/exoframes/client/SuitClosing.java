package com.toxineren.exoframes.client;

import com.google.common.collect.MapMaker;
import com.toxineren.exoframes.compat.client.SuitView;
import com.toxineren.exoframes.core.frame.SuitOpening;
import com.toxineren.exoframes.frame.SuitMotion;
import dev.architectury.event.events.client.ClientTickEvent;
import java.util.Map;
import java.util.OptionalInt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;

/**
 * Il colpo della tuta che si richiude addosso a chi e' entrato (design M4 §23.4): cade quando si chiude l'ultimo pezzo
 * che si muove ({@link SuitOpening#closesAt}), e una tuta che non si muove non lo fa. Lo suona ogni client da se', per
 * tutti i giocatori che vede, nel posto di ciascuno: il momento in cui la tuta gli si chiude sullo schermo lo sa solo
 * lui, e dal server l'ingresso ha gia' il suo suono ({@code frame/FrameSounds}).
 * <p>
 * Nessun conto suo: a fine tick guarda quello dell'ingresso ({@link SuitMotion#sinceEntry}), e suona se fra il tick
 * prima e questo ha passato quel momento. In pausa l'evento di fine tick gira e il conto no, quindi il colpo non si
 * ripete. Chi compare con la tuta gia' addosso non ha avuto l'annuncio: il suo conto e' infinito, e non suona. Chi
 * muore o si toglie la tuta prima che si chiuda non ce l'ha piu' addosso, e non suona nemmeno lui. Solo client.
 */
public final class SuitClosing {
    private static final float VOLUME = 0.6f;
    private static final float PITCH = 1.2f;

    /**
     * Il conto dell'ingresso di ciascun giocatore alla fine del tick prima. Chiavi deboli e confrontate per identita'
     * ({@code MapMaker.weakKeys}), come in {@link SuitMotion}: chi rinasce o torna in vista e' un oggetto nuovo.
     */
    private static final Map<Player, Float> LAST = new MapMaker().weakKeys().makeMap();

    private SuitClosing() {
    }

    /** Registra l'evento del client. Una volta, da {@link RedstoneExoframesClient#init()}. */
    public static void register() {
        ClientTickEvent.CLIENT_POST.register(SuitClosing::tick);
    }

    /**
     * Vero se una tuta che si chiude a {@code closesAt} tick dall'ingresso si e' chiusa adesso, con il conto passato da
     * {@code before} a {@code now}, anche saltando dei tick. Falso con un conto infinito: {@code now} di chi non e'
     * entrato in nessun telaio, {@code before} di chi si vede per la prima volta, che puo' essere entrato da un pezzo.
     * Java puro.
     */
    static boolean closes(float before, float now, OptionalInt closesAt) {
        return closesAt.isPresent() && Float.isFinite(now) && before < closesAt.getAsInt()
                && now >= closesAt.getAsInt();
    }

    /**
     * Vero se il colpo di un giocatore cade in questo tick, con il conto a {@code now}. {@code last} e' il conto che
     * aveva alla fine del tick prima, null se il giro lo vede adesso per la prima volta, e allora vale infinito;
     * {@code closesAt} il tick in cui si chiude la sua tuta, vuoto se non ne ha una o se non si muove. Java puro.
     */
    static boolean sounds(Float last, float now, OptionalInt closesAt) {
        return closes(last == null ? Float.POSITIVE_INFINITY : last, now, closesAt);
    }

    private static void tick(Minecraft minecraft) {
        ClientLevel level = minecraft.level;
        if (level == null) {
            return;
        }
        for (Player player : level.players()) {
            float now = SuitMotion.sinceEntry(player, 0f);
            SuitView view = SuitLayer.suitView(player); // non lancia; null: senza tuta
            OptionalInt closesAt = view == null ? OptionalInt.empty()
                    : SuitOpening.closesAt(view.build(), view.pieces().keySet());
            if (sounds(LAST.put(player, now), now, closesAt)) {
                level.playLocalSound(player.getX(), player.getY(), player.getZ(), SoundEvents.NETHERITE_BLOCK_PLACE,
                        SoundSource.PLAYERS, VOLUME, PITCH, false);
            }
        }
    }
}
