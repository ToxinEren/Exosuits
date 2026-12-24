package com.toxineren.exoframes.client;

import com.toxineren.exoframes.RedstoneExoframes;
import com.toxineren.exoframes.core.frame.FrameBuild;
import com.toxineren.exoframes.frame.SuitSize;
import java.util.Optional;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/**
 * La telecamera in terza persona di chi indossa una tuta (design exoframe pesante §14.8): il punto d'ingresso dei due
 * mixin di {@code Camera}, uno per versione del gioco. Nel pesante la telecamera sta piu' lontana, una volta e mezza la
 * distanza che il gioco chiede: 6 blocchi invece di 4, davanti e dietro.
 * <p>
 * Il gioco chiede una distanza e poi la accorcia contro i blocchi: qui si cambia quella chiesta, quindi i raggi
 * lavorano sulla distanza nuova. Si moltiplica e non si fissa, cosi' vale su cio' che chiedono il gioco (su 1.21.1 la
 * distanza segue l'attributo della scala), l'evento di NeoForge e un'altra mod.
 * <p>
 * Decide l'entita' che la telecamera segue, non chi sta alla tastiera: uno spettatore che guarda un compagno nel
 * pesante ha la distanza del pesante; chi guarda un mob, anche con il pesante addosso, quella del gioco. Quanto si
 * allontana e' un dato della corporatura, {@link BuildLook#cameraFactor()}: 1 nel telaio di oggi.
 * <p>
 * Il conto e' una funzione pura del pacchetto, provata senza il gioco. Il punto d'ingresso, chiamato a ogni fotogramma
 * in terza persona, non lancia: una {@code RuntimeException} va nel log una volta per avvio del client, e resta la
 * distanza del gioco.
 */
public final class SuitCamera {
    /** Vero dopo la prima eccezione: le altre non vanno nel log. */
    private static boolean failureLogged;

    private SuitCamera() {
    }

    /**
     * La distanza che il gioco chiede, subito prima dei raggi che la accorciano contro i blocchi.
     *
     * @param entity l'entita' che la telecamera segue
     * @param distance la distanza del gioco, in blocchi
     * @return {@link #forBuild} con la corporatura del torso che l'entita' indossa, se e' un giocatore; altrimenti la
     *         distanza del gioco. {@link AimLog} la scrive nel log, con la proprieta' di sviluppo
     */
    public static double onDistance(Entity entity, double distance) {
        double result = distance;
        try {
            if (entity instanceof Player player) {
                result = forBuild(SuitSize.build(player), distance);
            }
        } catch (RuntimeException e) {
            logFailureOnce(e);
        }
        AimLog.cameraDistance(result);
        return result;
    }

    /**
     * La distanza del gioco per {@link BuildLook#cameraFactor()} della corporatura; senza torso, quella del gioco.
     *
     * @param build la corporatura del torso che il giocatore indossa, o vuota
     * @param distance la distanza del gioco, in blocchi
     */
    static double forBuild(Optional<FrameBuild> build, double distance) {
        return build.isPresent() ? distance * BuildLook.of(build.get()).cameraFactor() : distance;
    }

    /** Scrive l'errore nel log se e' il primo dall'avvio del client. */
    private static void logFailureOnce(RuntimeException e) {
        if (!failureLogged) {
            failureLogged = true;
            RedstoneExoframes.LOGGER.error("Suit camera failed, the game's distance stays: {}", e.toString(), e);
        }
    }
}
