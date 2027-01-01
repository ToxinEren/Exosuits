package com.toxineren.exoframes.station;

import com.toxineren.exoframes.RedstoneExoframes;
import com.toxineren.exoframes.compat.Compat;
import com.toxineren.exoframes.compat.PlacedFrame;
import com.toxineren.exoframes.core.armor.Appearance;
import com.toxineren.exoframes.core.station.DyePalette;
import com.toxineren.exoframes.core.station.PaintRegion;
import com.toxineren.exoframes.core.station.RepairRule;
import com.toxineren.exoframes.core.station.StationAction;
import com.toxineren.exoframes.core.station.StationView;
import com.toxineren.exoframes.frame.FrameFitting;
import com.toxineren.exoframes.frame.FrameInteractions;
import com.toxineren.exoframes.frame.FramePermissions;
import com.toxineren.exoframes.frame.FramePlacement;
import com.toxineren.exoframes.frame.FrameSounds;
import com.toxineren.exoframes.frame.Payment;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * I pulsanti della stazione di manutenzione sul server (design M4 §5.6-§5.11): il gestore di
 * {@link StationMenu#clickMenuButton}. Il gioco base ha gia' scartato i pulsanti di un menu che non e' quello aperto,
 * quelli degli spettatori e quelli di un menu che non vale piu' ({@link StationMenu#stillValid}); i pacchetti dello
 * stesso giocatore arrivano e si eseguono in ordine sul thread del server. Montare e smontare passano da
 * {@link FrameFitting}, la regola delle mani; il lucchetto dalla regola di {@code /exoframe lock|unlock}
 * ({@link FramePermissions#canToggleLock}); "Ripara" e "Tutto" dalle regole della riparazione ({@link RepairRule}),
 * pagando con {@link Payment}; la vernice e i preset di colori da {@link StationPaint}; i moduli, costruiti, montati e
 * tolti, da {@link StationModules} (design moduli §7.3). I pulsanti non scrivono sulla barra delle azioni: le loro
 * risposte stanno nel menu e viaggiano con la vista (design M4 §19.3), e la schermata le scrive nella riga dei costi.
 * Hanno una risposta solo lo slot occupato ({@link FrameInteractions#SLOT_TAKEN}), il lucchetto che sblocca o blocca
 * ({@link StationTexts#UNLOCK_DONE}, {@link StationTexts#LOCK_DONE}), "Ripara" e "Tutto" quando non servono
 * ({@link StationTexts#NOT_NEEDED}, {@link StationTexts#NONE_NEEDED}), il materiale o le tinte che mancano, anche per
 * costruire ({@link StationTexts#MISSING}), un preset con un colore che nessuna tinta fa
 * ({@link StationTexts#NOT_A_DYE}), un modulo che su quel pezzo non va ({@link StationModules#mount}) e il registro che
 * rifiuta la scrittura ({@link StationTexts#FAILED}); le scelte, gli altri rifiuti e i cambi riusciti di montaggio,
 * smontaggio, riparazione, vernice, preset e moduli no.
 */
public final class StationActions {
    /** L'esito di un pulsante. */
    public enum Outcome {
        /** Nulla: un numero fuori dalla tabella, o un giocatore morto. */
        IGNORED,
        /** La scelta e' cambiata. */
        SELECTED,
        /** Un'azione che scrive in un tick in cui il menu ne ha gia' fatta una: ignorata. */
        THROTTLED,
        /**
         * Nulla da fare: il telaio non c'e' piu', il giocatore non lo puo' usare, l'azione non va. Nulla e' cambiato.
         */
        REFUSED,
        /**
         * Il registro ha rifiutato la scrittura: nulla e' cambiato, nulla preso e nulla dato, e il giocatore lo sa
         * dalla risposta.
         */
        FAILED,
        /**
         * Il telaio e' cambiato (un pezzo, un modulo, la cella, le durate, i colori o il lucchetto), il preset di
         * colori e' salvato, o il modulo e' costruito.
         */
        DONE
    }

    private StationActions() {
    }

    /**
     * Il pulsante {@code button} del giocatore sul menu, nell'ordine dei controlli di design §5.6:
     * <ol>
     * <li>il numero deve essere nella tabella ({@link StationAction#decode}) e il giocatore vivo, altrimenti
     * {@link Outcome#IGNORED}, senza log;</li>
     * <li>una scelta (0-7) cambia la scelta del menu e da' {@link Outcome#SELECTED}: la scelta e' libera, non usa il
     * turno di scrittura, e una scelta svuotata nel frattempo resta;</li>
     * <li>al piu' un'azione che scrive per tick del server per menu: le altre dello stesso tick danno
     * {@link Outcome#THROTTLED};</li>
     * <li>il record del telaio deve esserci ancora e il giocatore lo deve poter usare ({@link FramePermissions#canUse},
     * riletto a ogni azione), altrimenti {@link Outcome#REFUSED};</li>
     * <li>montare (dal cursore) o smontare con {@link FrameFitting}, che fa i controlli dell'azione, un solo
     * {@code updatePlaced} e, solo se e' riuscito, consegna, consuma, rifa' il riassunto e suona; lo slot occupato da'
     * {@link Outcome#REFUSED} con la risposta {@link FrameInteractions#SLOT_TAKEN}. Oppure il lucchetto
     * ({@link #toggleLock}). Oppure "Ripara" (24) e "Tutto" (25) sulla scelta del menu ({@link #repair}; design M4
     * §5.8 e §19.4, scelte 4, 5, 11 e 14): i bisogni della scelta con le regole di {@link RepairRule}; nulla di
     * riparabile scelto (la cella, uno slot vuoto, un pezzo di un livello senza materiale, "Tutti" senza pezzi
     * riparabili) da' {@link Outcome#REFUSED} senza risposta; ogni pezzo riparabile scelto al massimo da'
     * {@link Outcome#REFUSED} con la risposta {@link StationTexts#NOT_NEEDED}, o {@link StationTexts#NONE_NEEDED} con
     * "Tutti"; senza neanche un'unita' del materiale del Rottame nella barra, nell'inventario e nella seconda mano (mai
     * il cursore; in creativa non si paga) {@link Outcome#REFUSED} con la risposta {@link StationTexts#MISSING}; poi il
     * piano, un'unita' a ogni pezzo o fino al massimo, nell'ordine degli slot finche' il materiale basta, un solo
     * {@code updatePlaced} con i punti di ogni pezzo e, solo se e' riuscito, il materiale preso, il riassunto rifatto e
     * un suono, senza risposta. Oppure la vernice sulla scelta del menu ({@link StationPaint#paint}; design M4 §5.9 e
     * §21.3, punto 7), il primario (32-47) o il secondario (64-79) con una tinta, o al colore del livello (48 e 80):
     * nulla da cambiare da' {@link Outcome#REFUSED} senza risposta; senza tinte per tutto il clic
     * {@link Outcome#REFUSED} con la risposta {@link StationTexts#MISSING}; poi un solo {@code updatePlaced} e, solo se
     * e' riuscito, le tinte prese, il riassunto rifatto e un suono, senza risposta. Oppure un preset di colori del
     * giocatore (design M4 §5.10 e §21.5): applicarlo (96-98) e' la stessa vernice con i colori del preset
     * ({@link StationPaint#applyPreset}), e uno con un colore che nessuna tinta fa da' {@link Outcome#REFUSED} con la
     * risposta {@link StationTexts#NOT_A_DYE}; salvarlo (100-102; {@link StationPaint#savePreset}) non tocca il telaio
     * e non costa nulla, e senza pezzi o in sola lettura da' {@link Outcome#REFUSED} senza risposta. Oppure un modulo
     * (design moduli §7.2 e §7.3): costruirlo (49-58; {@link StationModules#build}), che paga e consegna senza toccare
     * il telaio; montare quello del cursore sul pezzo dello slot (103-108; {@link StationModules#mount}), con una
     * risposta se li' non va; toglierlo dal pezzo scelto, per tipo (81-90; {@link StationModules#unmount}). Se il
     * registro rifiuta la scrittura, la risposta {@link StationTexts#FAILED} e {@link Outcome#FAILED}.</li>
     * </ol>
     * Una risposta la mette il menu ({@code StationMenu.reply}), con un numero nuovo, e parte con la vista dopo
     * (design M4 §19.3).
     */
    public static Outcome press(StationMenu menu, ServerPlayer player, int button) {
        Objects.requireNonNull(menu, "menu must not be null");
        Objects.requireNonNull(player, "player must not be null");
        Optional<StationAction> decoded = StationAction.decode(button);
        if (decoded.isEmpty() || !player.isAlive()) {
            return Outcome.IGNORED;
        }
        StationAction action = decoded.get();
        if (!action.writes()) {
            menu.select(button);
            return Outcome.SELECTED;
        }
        MinecraftServer server = player.getServer();
        if (!menu.takeWriteTurn(server.getTickCount())) {
            return Outcome.THROTTLED;
        }
        Optional<PlacedFrame> placed = Compat.frameState().placed(server, menu.frameId());
        if (placed.isEmpty() || !FramePermissions.canUse(player, placed.get().state())) {
            return Outcome.REFUSED;
        }
        PlacedFrame frame = placed.get();
        Outcome outcome = switch (action.kind()) {
            case MOUNT_PIECE -> outcome(menu, FrameFitting.mountPiece(player, frame, menu.getCarried(),
                    action.slot()));
            case MOUNT_CELL -> outcome(menu, FrameFitting.insertCell(player, frame, menu.getCarried()));
            case UNMOUNT_PIECE -> outcome(menu, FrameFitting.unmountPiece(player, frame, action.slot()));
            case UNMOUNT_CELL -> outcome(menu, FrameFitting.removeCell(player, frame));
            case REPAIR_ONE -> repair(menu, player, frame, false);
            case REPAIR_ALL -> repair(menu, player, frame, true);
            case TOGGLE_LOCK -> toggleLock(menu, player, frame);
            case PAINT_PRIMARY -> StationPaint.paint(menu, player, frame, PaintRegion.PRIMARY,
                    DyePalette.rgb(action.arg()));
            case PRIMARY_TIER_COLOUR -> StationPaint.paint(menu, player, frame, PaintRegion.PRIMARY,
                    Appearance.UNPAINTED);
            case PAINT_SECONDARY -> StationPaint.paint(menu, player, frame, PaintRegion.SECONDARY,
                    DyePalette.rgb(action.arg()));
            case SECONDARY_TIER_COLOUR -> StationPaint.paint(menu, player, frame, PaintRegion.SECONDARY,
                    Appearance.UNPAINTED);
            case APPLY_PRESET -> StationPaint.applyPreset(menu, player, frame, action.arg());
            case SAVE_PRESET -> StationPaint.savePreset(player, frame, action.arg());
            case BUILD_MODULE -> StationModules.build(menu, player, frame, action.module());
            case MOUNT_MODULE -> StationModules.mount(menu, player, frame, action.slot());
            case UNMOUNT_MODULE -> StationModules.unmount(menu, player, frame, action.module());
            case SELECT_PIECE, SELECT_CELL, SELECT_ALL -> throw new IllegalStateException("a selection is not a write: "
                    + action);
        };
        if (outcome == Outcome.FAILED) {
            menu.reply(StationTexts.FAILED);
        }
        return outcome;
    }

    /**
     * "Ripara" ({@code toFull} falso, il pulsante 24) o "Tutto" ({@code toFull} vero, il 25) sulla scelta del menu
     * (design M4 §5.8 e §19.4, scelte 4, 5, 11 e 14), con le regole di {@link RepairRule} sullo stato appena letto dal
     * registro e la frazione {@code station.repairUnitFraction} della config del server, nell'ordine:
     * <ol>
     * <li>i bisogni della scelta ({@link RepairRule#needs}): nessuno riparabile ({@link RepairRule.Check#NO_TARGET})
     * da' {@link Outcome#REFUSED} senza risposta;</li>
     * <li>ogni bisogno riparabile al massimo ({@link RepairRule.Check#FULL}): la risposta
     * {@link StationTexts#NOT_NEEDED}, o {@link StationTexts#NONE_NEEDED} con tutti i pezzi scelti, e
     * {@link Outcome#REFUSED};</li>
     * <li>le unita' del materiale del Rottame ({@link RepairMaterial#scrap}, lo stesso oggetto con qualunque nome o
     * dato) che il giocatore ha, contate da {@link Payment#count} come le paga (barra, inventario, seconda mano; mai il
     * cursore); in creativa, la capacita' {@code instabuild}, senza limite e senza pagare. Nessuna
     * ({@link RepairRule.Check#NO_MATERIAL}): la risposta {@link StationTexts#MISSING} con "1" e il nome del materiale
     * ({@link RepairMaterial#nameArg}), e {@link Outcome#REFUSED};</li>
     * <li>il piano ({@link RepairRule#one} o {@link RepairRule#all}) e un solo {@code updatePlaced} che da' a ogni pezzo
     * del piano i suoi punti ({@code Piece.repair}); se il registro lo rifiuta, {@link Outcome#FAILED}, e nulla si
     * paga;</li>
     * <li>solo se e' riuscito: fuori dalla creativa il materiale preso con {@link Payment#take}, le unita' del piano;
     * il riassunto dell'entita' rifatto ({@link FramePlacement#refreshView}); un solo suono
     * {@link FrameSounds.Sound#REPAIR} nel punto del telaio, anche quando i pezzi riparati sono piu' d'uno;
     * {@link Outcome#DONE}, senza risposta.</li>
     * </ol>
     * Lo stato si rilegge dal registro a ogni pulsante ({@link #press}): un secondo menu sullo stesso telaio nello
     * stesso tick vede i pezzi gia' riparati, e paga solo cio' che ripara davvero.
     */
    private static Outcome repair(StationMenu menu, ServerPlayer player, PlacedFrame frame, boolean toFull) {
        double fraction = RedstoneExoframes.config().station.repairUnitFraction;
        List<RepairRule.Need> needs = RepairRule.needs(menu.selection(),
                RepairRule.mounted(frame.state(), fraction));
        Item material = RepairMaterial.scrap(player.getServer());
        Predicate<ItemStack> isMaterial = stack -> stack.is(material);
        boolean free = player.getAbilities().instabuild;
        long available = free ? Long.MAX_VALUE : Payment.count(player, isMaterial);
        switch (RepairRule.check(needs, available)) {
            case NO_TARGET -> {
                return Outcome.REFUSED;
            }
            case FULL -> {
                menu.reply(menu.selection() == StationView.SELECT_ALL ? StationTexts.NONE_NEEDED
                        : StationTexts.NOT_NEEDED);
                return Outcome.REFUSED;
            }
            case NO_MATERIAL -> {
                menu.reply(StationTexts.MISSING, StationView.ReplyArg.plain("1"), RepairMaterial.nameArg(material));
                return Outcome.REFUSED;
            }
            case READY -> {
            }
        }
        RepairRule.Plan plan = toFull ? RepairRule.all(needs, available) : RepairRule.one(needs, available);
        // Il piano nasce dallo stato appena letto, sullo stesso thread: ogni suo slot ha ancora il suo pezzo.
        if (!Compat.frameState().updatePlaced(player.getServer(), frame.frameId(),
                s -> plan.points().forEach((slot, points) -> s.pieces().get(slot).repair(points)))) {
            return Outcome.FAILED;
        }
        if (!free) {
            Payment.take(player, isMaterial, Math.toIntExact(plan.units()));
        }
        FramePlacement.refreshView(player.serverLevel(), frame.frameId());
        FrameSounds.play(player.serverLevel(), frame.position(), FrameSounds.Sound.REPAIR);
        return Outcome.DONE;
    }

    /**
     * Il lucchetto (design §5.11 e §5.17): sblocca il telaio bloccato e blocca quello sbloccato. Lo puo' fare chi ha
     * il permesso di {@code /exoframe lock|unlock} ({@link FramePermissions#canToggleLock}, il proprietario o un
     * operatore), altrimenti {@link Outcome#REFUSED}, senza risposta; poi un solo {@code updatePlaced} e, solo se e'
     * riuscito, la risposta della stazione ({@link StationTexts#UNLOCK_DONE} o {@link StationTexts#LOCK_DONE}, design
     * M4 §19.3: i testi del comando non stanno nelle due righe della risposta) e il suono
     * {@link FrameSounds.Sound#UNLOCK} o {@link FrameSounds.Sound#LOCK} nel punto del telaio. Se il registro rifiuta la
     * scrittura, {@link Outcome#FAILED}. Un altro giocatore con la schermata aperta sullo stesso telaio, che bloccato
     * non puo' piu' usarlo, la vede chiudersi al tick dopo ({@link StationMenu#stillValid}).
     */
    private static Outcome toggleLock(StationMenu menu, ServerPlayer player, PlacedFrame frame) {
        if (!FramePermissions.canToggleLock(player, frame.state())) {
            return Outcome.REFUSED;
        }
        boolean unlock = !frame.state().unlocked();
        if (!Compat.frameState().updatePlaced(player.getServer(), frame.frameId(), s -> s.setUnlocked(unlock))) {
            return Outcome.FAILED;
        }
        menu.reply(unlock ? StationTexts.UNLOCK_DONE : StationTexts.LOCK_DONE);
        FrameSounds.play(player.serverLevel(), frame.position(),
                unlock ? FrameSounds.Sound.UNLOCK : FrameSounds.Sound.LOCK);
        return Outcome.DONE;
    }

    /**
     * L'esito del risultato di {@link FrameFitting}: lo stesso nome, e lo slot occupato e' un {@link Outcome#REFUSED}
     * con la risposta {@link FrameInteractions#SLOT_TAKEN} (design M4 §19.3).
     */
    static Outcome outcome(StationMenu menu, FrameFitting.Result result) {
        return switch (result) {
            case DONE -> Outcome.DONE;
            case REFUSED -> Outcome.REFUSED;
            case SLOT_TAKEN -> {
                menu.reply(FrameInteractions.SLOT_TAKEN);
                yield Outcome.REFUSED;
            }
            case FAILED -> Outcome.FAILED;
        };
    }
}
