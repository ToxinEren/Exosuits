package com.toxineren.exoframes.frame;

import com.google.common.collect.MapMaker;
import com.toxineren.exoframes.RedstoneExoframes;
import com.toxineren.exoframes.compat.Compat;
import com.toxineren.exoframes.core.frame.EntryClock;
import com.toxineren.exoframes.core.frame.FrameBuild;
import com.toxineren.exoframes.core.frame.SuitOpening;
import com.toxineren.exoframes.entity.ExoframeEntity;
import java.util.Map;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * La prova di {@code /exoframe debug opening} (design M4 §23.4): una tuta indossata o un telaio piazzato che sta fermo,
 * aperto a una percentuale, o che si apre e si richiude quando lo si chiede. Senza, nessuno scatto dell'apertura si
 * potrebbe ripetere. Il server dice ai client quale tuta e che cosa fa ({@link #send}); chi riceve se lo annota
 * ({@link #accept}), e chi disegna quella tuta ci trova la posa ({@link #pose}). Una tuta indossata che si apre e si
 * richiude non e' una prova ma un ingresso da capo ({@link SuitMotion#replay}): cosi' si rivedono e si riascoltano
 * anche le mani e il colpo di chiusura. Non cambia nulla del gioco: il server non ne tiene traccia, e un client che
 * vede la tuta dopo, o che rientra nel mondo, la vede chiusa.
 * <p>
 * Codice comune, senza classi del client: il mondo il gestore lo riceve.
 */
public final class DebugOpening {
    /**
     * L'ultimo messaggio di ciascuna entita' in prova. Chiavi deboli e confrontate per identita'
     * ({@code MapMaker.weakKeys}), come in {@link SuitSize}: in giocatore singolo l'entita' del client e quella del
     * server hanno lo stesso id.
     */
    private static final Map<Entity, DebugOpeningPacket> TRIALS = new MapMaker().weakKeys().makeMap();

    /** Da quando corre la prova del telaio piazzato che ha avuto {@link DebugOpeningPacket#PLAY}. */
    private static final EntryClock<Entity> PLAYED = new EntryClock<>(new MapMaker().weakKeys().makeMap());

    private DebugOpening() {
    }

    /**
     * Registra il canale nell'init comune, sui due lati; il gestore gira solo sul client, e senza un giocatore locale
     * non fa nulla. Una volta, da {@link RedstoneExoframes#init()}.
     */
    public static void register() {
        Compat.net().registerS2C(DebugOpeningPacket.ID, DebugOpeningPacket.class, DebugOpeningPacket.CODEC,
                (msg, ctx) -> {
                    Player local = ctx.player().get();
                    if (local != null) {
                        accept(msg, local.level());
                    }
                });
    }

    /**
     * Dice che cosa fa la tuta di quell'entita', un giocatore che la indossa o un telaio piazzato, a ogni giocatore del
     * livello che puo' vederla: entro {@link SuitMotion#RANGE}, come l'annuncio di un ingresso.
     *
     * @param value una percentuale da 0 a 100, {@link DebugOpeningPacket#PLAY} o {@link DebugOpeningPacket#OFF}
     */
    public static void send(ServerLevel level, Entity target, int value) {
        SuitMotion.sendNear(level, target.position(), DebugOpeningPacket.ID,
                new DebugOpeningPacket(target.getId(), value));
    }

    /**
     * Il gestore del messaggio, sul client: la prova di quell'entita' comincia, cambia o finisce. Con
     * {@link DebugOpeningPacket#PLAY} il conto di un telaio piazzato parte dal suo tick dopo ({@link EntryClock}), come
     * quello di un ingresso; per un giocatore riparte proprio quello del suo, e la prova che c'era finisce.
     * <p>
     * Non si fida e non lancia: un valore che non vuol dire niente, un'entita' che il client non conosce o che non e'
     * ne' un giocatore ne' un telaio piazzato non fanno nulla.
     *
     * @return true se il messaggio valeva
     */
    public static boolean accept(DebugOpeningPacket message, Level level) {
        Entity entity = level.getEntity(message.entityId());
        if (!message.valid() || !(entity instanceof Player || entity instanceof ExoframeEntity)) {
            return false;
        }
        if (message.value() == DebugOpeningPacket.OFF) {
            TRIALS.remove(entity);
            return true;
        }
        if (message.value() == DebugOpeningPacket.PLAY) {
            if (entity instanceof Player player) {
                TRIALS.remove(player);
                SuitMotion.replay(player);
                return true;
            }
            PLAYED.start(entity, entity.tickCount);
        }
        TRIALS.put(entity, message);
        return true;
    }

    /**
     * La posa della prova in corso su quell'entita', con la frazione del tick in corso; vuoto se non ce n'e' nessuna, e
     * quando la corsa di {@link DebugOpeningPacket#PLAY} e' finita. Si legge una volta per disegno.
     */
    public static Optional<SuitOpening.Pose> pose(Entity entity, FrameBuild build, float partialTick) {
        DebugOpeningPacket trial = TRIALS.get(entity);
        if (trial == null) {
            return Optional.empty();
        }
        if (trial.value() != DebugOpeningPacket.PLAY) {
            return Optional.of(SuitOpening.still(build, trial.value()));
        }
        float ticks = PLAYED.since(entity, entity.tickCount, partialTick);
        return ticks < SuitOpening.TICKS ? Optional.of(SuitOpening.at(build, ticks)) : Optional.empty();
    }
}
