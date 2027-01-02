package com.toxineren.exoframes.client;

import com.toxineren.exoframes.RedstoneExoframes;
import com.toxineren.exoframes.compat.Compat;
import com.toxineren.exoframes.compat.FrameStateAccess;
import com.toxineren.exoframes.core.module.ModuleType;
import dev.architectury.event.events.client.ClientPlayerEvent;
import dev.architectury.event.events.client.ClientTickEvent;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

/**
 * Il visore notturno di chi indossa la tuta (design moduli §10): finche' il server dice che e' acceso
 * ({@code clientIndicators}), il giocatore locale ha addosso un effetto di visione notturna nostro, infinito, senza
 * icona ne' particelle, e al buio ci pensa il gioco, come con una pozione. Esiste solo su questo client: il server non
 * ne sa nulla, non si salva e gli altri non lo vedono.
 * <p>
 * <b>Una pozione vera vince.</b> Il suo effetto arriva dal server e prende il posto del nostro; finche' c'e' non si
 * tocca, e quando finisce, o la toglie il latte, alla fine del tick il nostro torna. Si toglie solo l'istanza messa da
 * qui, riconosciuta per identita'.
 * <p>
 * <b>Come si spegne.</b> Con N, uscendo dalla tuta, morendo o da spettatore la vista va via subito. Se e' la tuta a
 * spegnerlo, perche' l'energia scende sotto il 10 % o l'elmo si rompe, al posto dell'istanza infinita ne resta una di
 * {@value #TAIL_TICKS} tick, che il gioco fa sfarfallare da se': il buio di colpo in una grotta e' brusco. I due casi
 * li distingue cio' che il giocatore vuole ({@code FrameState.activeToggles}), che ne' l'energia ne' l'usura cambiano.
 * Sul client un effetto scaduto non se ne va da solo: la coda finita si toglie qui.
 * <p>
 * <b>Dopo un portale o una rinascita</b> il gioco crea un giocatore nuovo, senza effetti: se il visore e' acceso la
 * vista torna alla fine di quel tick, e una coda a meta' se ne va con il giocatore di prima.
 * <p>
 * <b>I suoni</b> (§8) sono quelli del cannocchiale, e li sente solo chi lo porta: quando il server lo accende o lo
 * spegne, anche sotto una pozione, e all'inizio della coda. Chi entra, esce, muore o torna nel gioco con il visore
 * acceso non li sente.
 * <p>
 * Le due decisioni, {@link #next} e {@link #switched}, sono Java puro. Una {@code RuntimeException} non chiude il
 * gioco: quel tick non cambia nulla, con un ERROR una volta per sessione (si azzera all'uscita dal mondo). Solo client.
 */
final class NightVisor {
    /** Quanto dura la coda, in tick: tre secondi. */
    static final int TAIL_TICKS = 60;

    /** La visione notturna che il giocatore ha addosso. */
    enum Sight {
        /** Nessuna. */
        NONE,
        /** Di qualcun altro: una pozione, un comando. */
        FOREIGN,
        /** La nostra, infinita. */
        STEADY,
        /** La nostra coda, che sta finendo. */
        TAIL,
        /** La nostra coda, finita. */
        SPENT
    }

    /** Che cosa farne: nulla, mettere la nostra infinita, mettere la coda, togliere la nostra. */
    enum Step { KEEP, LIGHT, FADE, CLEAR }

    /** L'ultima istanza messa da qui. Solo sul thread del client, come gli altri due. */
    private static MobEffectInstance ours;

    /** Se il visore era acceso alla fine del tick prima; vuoto se il giocatore non indossava un telaio. */
    private static Optional<Boolean> litBefore = Optional.empty();

    /** Vero dopo il primo ERROR della sessione. */
    private static boolean failureLogged;

    private NightVisor() {
    }

    /** Registra gli eventi del client. Una volta, da {@link RedstoneExoframesClient#init()}. */
    static void register() {
        ClientTickEvent.CLIENT_POST.register(NightVisor::tick);
        ClientPlayerEvent.CLIENT_PLAYER_QUIT.register(player -> {
            litBefore = Optional.empty();
            failureLogged = false;
        });
    }

    /**
     * Che cosa fare della vista che il giocatore ha addosso. Java puro.
     *
     * @param lit se il visore gli da' la vista adesso
     * @param wanted se il giocatore lo tiene acceso, anche quando la tuta non ce la fa
     */
    static Step next(Sight sight, boolean lit, boolean wanted) {
        return switch (sight) {
            case FOREIGN -> Step.KEEP;
            case NONE -> lit ? Step.LIGHT : Step.KEEP;
            case STEADY -> lit ? Step.KEEP : wanted ? Step.FADE : Step.CLEAR;
            case TAIL -> lit ? Step.LIGHT : wanted ? Step.KEEP : Step.CLEAR;
            case SPENT -> lit ? Step.LIGHT : Step.CLEAR;
        };
    }

    /**
     * Vero se il visore si e' acceso o spento addosso a chi lo porta, e quindi si sente: falso se alla fine del tick
     * prima, o di questo, il giocatore non indossava un telaio. Java puro.
     */
    static boolean switched(Optional<Boolean> before, Optional<Boolean> now) {
        return before.isPresent() && now.isPresent() && !before.equals(now);
    }

    private static void tick(Minecraft minecraft) {
        LocalPlayer player = minecraft.player;
        if (player == null) {
            return;
        }
        try {
            FrameStateAccess frames = Compat.frameState();
            Optional<Boolean> lit = frames.clientIndicators(player)
                    .map(indicators -> indicators.enabledModules().contains(ModuleType.NIGHT_VISION));
            boolean wanted = frames.clientView(player)
                    .map(state -> state.activeToggles().contains(ModuleType.NIGHT_VISION)).orElse(false);
            boolean spectator = player.isSpectator();
            switch (next(sight(player), !spectator && lit.orElse(false), !spectator && wanted)) {
                case KEEP -> { }
                case LIGHT -> put(player, MobEffectInstance.INFINITE_DURATION);
                case FADE -> put(player, TAIL_TICKS);
                case CLEAR -> player.removeEffectNoUpdate(MobEffects.NIGHT_VISION);
            }
            if (switched(litBefore, lit)) {
                player.playSound(lit.get() ? SoundEvents.SPYGLASS_USE : SoundEvents.SPYGLASS_STOP_USING, 1.0F, 1.0F);
            }
            litBefore = lit;
        } catch (RuntimeException e) {
            if (!failureLogged) {
                failureLogged = true;
                RedstoneExoframes.LOGGER.error("Suit night visor failed with {}; the view stays as it is (logged once "
                        + "per session)", e.getClass().getName(), e);
            }
        }
    }

    /** La visione notturna addosso al giocatore, e se e' la nostra. */
    private static Sight sight(LocalPlayer player) {
        MobEffectInstance effect = player.getEffect(MobEffects.NIGHT_VISION);
        if (effect == null) {
            return Sight.NONE;
        }
        if (effect != ours) {
            return Sight.FOREIGN;
        }
        if (effect.isInfiniteDuration()) {
            return Sight.STEADY;
        }
        return effect.getDuration() > 0 ? Sight.TAIL : Sight.SPENT;
    }

    /** Mette la nostra vista, senza icona ne' particelle, come il gioco mette un effetto arrivato dal server. */
    private static void put(LocalPlayer player, int ticks) {
        ours = new MobEffectInstance(MobEffects.NIGHT_VISION, ticks, 0, false, false, false);
        player.forceAddEffect(ours, null);
    }
}
