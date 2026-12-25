package com.toxineren.exoframes.station;

import com.toxineren.exoframes.RedstoneExoframes;
import com.toxineren.exoframes.compat.Compat;
import com.toxineren.exoframes.compat.PlacedFrame;
import com.toxineren.exoframes.core.armor.Appearance;
import com.toxineren.exoframes.core.config.ExoframesConfig;
import com.toxineren.exoframes.core.frame.FrameState;
import com.toxineren.exoframes.core.station.Colors;
import com.toxineren.exoframes.core.station.PaintPlan;
import com.toxineren.exoframes.core.station.PaintRegion;
import com.toxineren.exoframes.core.station.StationView;
import com.toxineren.exoframes.frame.FramePlacement;
import com.toxineren.exoframes.frame.FrameSounds;
import com.toxineren.exoframes.station.StationActions.Outcome;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;

/**
 * La vernice alla stazione, sul server (design M4 §21): cio' che la vista ne porta al client ({@link #info}) e i
 * pulsanti che dipingono ({@link #paint}). Che cosa cambia, quanto costa e se si puo' fare lo decide solo
 * {@link PaintPlan}; qui il piano si applica al telaio e si paga ({@link #carryOut}).
 */
final class StationPaint {
    private StationPaint() {
    }

    /**
     * I dati della vernice per la vista del giocatore (design M4 §21.7): le tinte che ha ({@link DyeStacks#count}) e i
     * due costi della config del server, le tinte per una regione ({@code station.paintDyesPerRegion}) e quelle per una
     * regione di un preset ({@code station.presetDyesPerRegion}). I tre preset sono vuoti e non in sola lettura: il
     * server non ne tiene ancora nessuno.
     */
    static StationView.PaintInfo info(ServerPlayer player, ExoframesConfig.Station config) {
        return new StationView.PaintInfo(DyeStacks.count(player), config.paintDyesPerRegion,
                config.presetDyesPerRegion, StationView.PaintInfo.NONE.presets(), false);
    }

    /**
     * Un clic su una tinta, o sul colore del livello ({@link Appearance#UNPAINTED}): quel colore nella regione data
     * della scelta del menu (design M4 §5.9), con {@code station.paintDyesPerRegion} tinte della config del server per
     * ogni regione che cambia. Il piano ({@link PaintPlan#paint}) nasce dallo stato appena letto dal registro, e
     * {@link #carryOut} lo esegue e dice l'esito.
     *
     * @param frame il telaio, letto dal registro nella stessa chiamata (design M4 §15)
     */
    static Outcome paint(StationMenu menu, ServerPlayer player, PlacedFrame frame, PaintRegion region, int colour) {
        FrameState state = frame.state();
        return carryOut(menu, player, frame, PaintPlan.paint(state.build(), PaintPlan.mounted(state), menu.selection(),
                region, colour, RedstoneExoframes.config().station.paintDyesPerRegion));
    }

    /**
     * Esegue il piano sul telaio e lo fa pagare, nell'ordine di design M4 §21.3, punto 7. Le tinte del giocatore si
     * contano come si pagano ({@link DyeStacks#count}); in creativa, la capacita' {@code instabuild}, non si paga.
     * <ol>
     * <li>Nulla da cambiare ({@link PaintPlan.Check#NOTHING}): {@link Outcome#REFUSED}, senza risposta.</li>
     * <li>Un colore che nessuna tinta fa ({@link PaintPlan.Check#NOT_A_DYE}): {@link IllegalStateException}, perche'
     * oggi non puo' succedere. I pulsanti della vernice chiedono solo una delle sedici tinte o il colore del livello,
     * che non e' una tinta ma e' gratis; un altro colore lo puo' portare solo un preset, e il rifiuto con la sua
     * risposta ({@code not_a_dye}, design M4 §21.8) arriva con i preset.</li>
     * <li>Tinte che mancano ({@link PaintPlan.Check#MISSING}): {@link Outcome#REFUSED}, con la risposta
     * {@link StationTexts#MISSING}: il nome della prima che non basta, nell'ordine della tavolozza, e quante ne vuole
     * tutto il clic, non quante ne mancano ({@link PaintPlan#firstMissing}).</li>
     * <li>Un solo {@code updatePlaced} con i colori nuovi di ogni pezzo che cambia; le decalcomanie restano
     * ({@link Colors#over}). Se il registro lo rifiuta, {@link Outcome#FAILED}, e nulla si paga.</li>
     * <li>Solo se e' riuscito: fuori dalla creativa si prendono le tinte, una voce del costo alla volta
     * ({@link DyeStacks#take}); si rifa' il riassunto dell'entita' ({@link FramePlacement#refreshView}), da cui tutti
     * vedono i colori nuovi; un solo suono {@link FrameSounds.Sound#PAINT} nel punto del telaio, anche quando i pezzi
     * dipinti sono piu' d'uno; {@link Outcome#DONE}, senza risposta.</li>
     * </ol>
     * Il telaio si rilegge dal registro a ogni pulsante ({@link StationActions#press}): un secondo menu sullo stesso
     * telaio nello stesso tick vede i colori gia' cambiati, e paga solo cio' che cambia davvero.
     */
    private static Outcome carryOut(StationMenu menu, ServerPlayer player, PlacedFrame frame, PaintPlan plan) {
        boolean free = player.getAbilities().instabuild;
        List<Integer> have = DyeStacks.count(player);
        switch (plan.check(have, free)) {
            case NOTHING -> {
                return Outcome.REFUSED;
            }
            case NOT_A_DYE -> throw new IllegalStateException("a paint button asked for a color no dye makes: " + plan);
            case MISSING -> {
                PaintPlan.Cost missing = plan.firstMissing(have).orElseThrow();
                menu.reply(StationTexts.MISSING, StationView.ReplyArg.plain(Integer.toString(missing.units())),
                        DyeStacks.nameArg(missing.dye()));
                return Outcome.REFUSED;
            }
            case READY -> {
            }
        }
        // Il piano nasce dallo stato appena letto, sullo stesso thread: ogni suo slot ha ancora il suo pezzo.
        if (!Compat.frameState().updatePlaced(player.getServer(), frame.frameId(), s -> plan.after().forEach(
                (slot, colours) -> s.setAppearance(slot, colours.over(s.appearance(slot)))))) {
            return Outcome.FAILED;
        }
        if (!free) {
            plan.costs().forEach(cost -> DyeStacks.take(player, cost));
        }
        FramePlacement.refreshView(player.serverLevel(), frame.frameId());
        FrameSounds.play(player.serverLevel(), frame.position(), FrameSounds.Sound.PAINT);
        return Outcome.DONE;
    }
}
