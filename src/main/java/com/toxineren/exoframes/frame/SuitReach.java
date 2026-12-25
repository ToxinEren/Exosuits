package com.toxineren.exoframes.frame;

import com.toxineren.exoframes.RedstoneExoframes;
import com.toxineren.exoframes.core.frame.FrameBuild;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/**
 * La portata sui blocchi di chi indossa il pesante, dove il gioco ha un numero fisso e non gli attributi della portata
 * (design exoframe pesante §3.4, §14.15): una regola sola per tutti i raggi di 1.20.1 che ne hanno bisogno.
 * <ul>
 * <li>La mira del client su Fabric 1.20.1, che ci passa da {@code client/HeavyReach}.</li>
 * <li>Il raggio che secchi, barche, ninfee, bottiglie e gli altri oggetti che non usano il blocco mirato rifanno dagli
 * occhi, su Fabric 1.20.1 ({@code mixin/fabric/ItemReachMixin}).</li>
 * <li>Il raggio del pennello, su Fabric e su Forge 1.20.1 ({@code mixin/BrushReach120Mixin}).</li>
 * </ul>
 * Altrove quei raggi seguono gli attributi della portata, che mette {@code compat/FrameAttributes}.
 * <p>
 * Codice comune ai due lati: il raggio di un oggetto lo fanno il client e il server, ciascuno il suo, e devono avere lo
 * stesso numero; la corporatura la leggono tutti e due dal segnaposto del torso ({@link SuitSize#build}). La regola e'
 * una funzione pura del pacchetto, provata senza il gioco. Il punto d'ingresso non lancia: una {@code RuntimeException}
 * va nel log una volta per avvio, e vale il numero del gioco.
 */
public final class SuitReach {
    /** Vero dopo la prima eccezione: le altre non vanno nel log. Atomico: chiamano il client e il server integrato. */
    private static final AtomicBoolean FAILURE_LOGGED = new AtomicBoolean();

    private SuitReach() {
    }

    /**
     * La portata sui blocchi con cui tirare il raggio di chi guarda o usa un oggetto.
     *
     * @param entity chi guarda, o {@code null}
     * @param vanilla il numero del gioco, in blocchi dagli occhi
     * @return per un giocatore la regola di {@link #blockRange(boolean, boolean, double)}; per ogni altra entita', e
     *         senza entita', il numero del gioco
     */
    public static double blockRange(Entity entity, double vanilla) {
        try {
            if (entity instanceof Player player) {
                boolean heavy = SuitSize.build(player).orElse(null) == FrameBuild.HEAVY;
                return blockRange(heavy, player.getAbilities().instabuild, vanilla);
            }
        } catch (RuntimeException e) {
            logFailureOnce(e);
        }
        return vanilla;
    }

    /**
     * La regola: la portata sui blocchi del pesante, {@link FrameBuild#blockReach()}, per chi lo indossa fuori dalla
     * creativa, altrimenti il numero del gioco.
     */
    static double blockRange(boolean heavy, boolean creative, double vanilla) {
        return heavy && !creative ? FrameBuild.HEAVY.blockReach() : vanilla;
    }

    /** Scrive l'errore nel log se e' il primo dall'avvio. */
    private static void logFailureOnce(RuntimeException e) {
        if (FAILURE_LOGGED.compareAndSet(false, true)) {
            RedstoneExoframes.LOGGER.error("Suit reach failed, the game's range stays: {}", e.toString(), e);
        }
    }
}
