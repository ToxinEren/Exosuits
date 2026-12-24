package com.toxineren.exoframes.client;

import com.toxineren.exoframes.RedstoneExoframes;
import com.toxineren.exoframes.compat.Compat;
import com.toxineren.exoframes.core.frame.FrameBuild;
import com.toxineren.exoframes.frame.SuitSize;
import java.util.Optional;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * La visuale di chi indossa una tuta (design exoframe pesante §12.7): il punto d'ingresso del mixin di
 * {@code AbstractClientPlayer}, uguale sulle quattro varianti. Il gioco stringe la visuale di chi e' lento, e nel
 * pesante la lentezza della tuta non deve contare.
 * <p>
 * Il gioco moltiplica il suo valore per (velocita' / velocita' di cammino + 1) / 2: qui quel passo si rifa' senza il
 * modificatore di velocita' della tuta ({@code frame_speed}, che il client riceve con gli attributi e che legge
 * {@code FrameAttributes}). Tutto il resto conta come prima: la corsa e il volo allargano la visuale, una pozione di
 * lentezza e l'arco la stringono, e l'opzione "FOV Effects" vale come sempre. La velocita' vera non cambia.
 * <p>
 * Quale corporatura stringe e' un dato, {@link BuildLook#slownessNarrowsView()}: si' nel telaio di oggi, no nel
 * pesante. Senza torso la lentezza rimasta della tuta si toglie comunque: a chi esce arrivano prima gli slot e poi,
 * fino a due tick dopo, gli attributi, e contarla in quell'intervallo farebbe scattare la visuale e tornare indietro.
 * <p>
 * La scelta e il conto sono funzioni pure del pacchetto, provate senza il gioco. Il punto d'ingresso, chiamato a ogni
 * tick, non lancia: una {@code RuntimeException} va nel log una volta per avvio del client, e resta il valore del
 * gioco.
 */
public final class SuitFov {
    /** Vero dopo la prima eccezione: le altre non vanno nel log. */
    private static boolean failureLogged;

    private SuitFov() {
    }

    /**
     * Subito dopo il passo della velocita' del gioco, prima dell'arco, del cannocchiale, dell'opzione e dell'evento dei
     * loader.
     *
     * @param player il giocatore di cui il gioco calcola la visuale
     * @param modifier il valore del gioco dopo il passo della velocita'
     * @return {@link #forBuild} con la corporatura del torso che il giocatore indossa e le velocita' del giocatore
     */
    public static float onSpeedApplied(AbstractClientPlayer player, float modifier) {
        try {
            return forBuild(SuitSize.build(player), modifier, player.getAttributeValue(Attributes.MOVEMENT_SPEED),
                    player.getAbilities().getWalkingSpeed(), Compat.attributes().speedChange(player));
        } catch (RuntimeException e) {
            logFailureOnce(e);
            return modifier;
        }
    }

    /**
     * Il valore del gioco se la corporatura c'e' e la sua lentezza stringe la visuale
     * ({@link BuildLook#slownessNarrowsView()}); altrimenti, anche senza torso, {@link #withoutSuit}, che spiega gli
     * altri quattro numeri.
     *
     * @param build la corporatura del torso che il giocatore indossa, o vuota
     */
    static float forBuild(Optional<FrameBuild> build, float modifier, double speed, double walkingSpeed,
            double suitChange) {
        if (build.isPresent() && BuildLook.of(build.get()).slownessNarrowsView()) {
            return modifier;
        }
        return withoutSuit(modifier, speed, walkingSpeed, suitChange);
    }

    /**
     * Il valore del gioco con il passo della velocita' rifatto senza la tuta: moltiplicato per
     * (s / (1 + a) / w + 1) / (s / w + 1), con la velocita' s, quella di cammino w e il modificatore della tuta a, che
     * dentro s conta come un fattore 1 + a. Resta il valore del gioco se a e' 0, se w e' 0 (il gioco allora rimette 1
     * da solo) o se 1 + a non e' positivo.
     *
     * @param modifier il valore del gioco dopo il passo della velocita'
     * @param speed la velocita' del giocatore, con tutti i suoi modificatori
     * @param walkingSpeed la velocita' di cammino delle abilita' del giocatore
     * @param suitChange l'importo del modificatore di velocita' della tuta, per esempio -0,45
     */
    static float withoutSuit(float modifier, double speed, double walkingSpeed, double suitChange) {
        double suitFactor = 1.0 + suitChange;
        if (suitChange == 0.0 || walkingSpeed == 0.0 || suitFactor <= 0.0) {
            return modifier;
        }
        return (float) (modifier * (speed / suitFactor / walkingSpeed + 1.0) / (speed / walkingSpeed + 1.0));
    }

    /** Scrive l'errore nel log se e' il primo dall'avvio del client. */
    private static void logFailureOnce(RuntimeException e) {
        if (!failureLogged) {
            failureLogged = true;
            RedstoneExoframes.LOGGER.error("Suit view failed, the game's field of view stays: {}", e.toString(), e);
        }
    }
}
