package com.toxineren.exoframes.client;

import com.toxineren.exoframes.RedstoneExoframes;
import com.toxineren.exoframes.core.module.ModuleType;
import com.toxineren.exoframes.frame.ModuleToggle;
import dev.architectury.event.events.client.ClientPlayerEvent;
import dev.architectury.event.events.client.ClientTickEvent;
import dev.architectury.registry.client.keymappings.KeyMappingRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import org.lwjgl.glfw.GLFW;

/**
 * I tasti dei moduli (design moduli §8): per ora uno, N, che accende e spegne il visore notturno; nel gioco base N e'
 * libero. Registrato come V e R, nella categoria della mod, e letto a ogni tick del client con {@code consumeClick}:
 * una pressione, senza schermate aperte e con la tuta del giocatore locale disegnata ({@link SuitLayer#wearsSuit}),
 * manda la richiesta al server ({@link ModuleToggle#request}), che decide e, senza un visore montato, lo dice. Un clic
 * con una schermata aperta si scarta, come per i tasti dell'HUD ({@link HudKeys}). Che il visore sia acceso o spento lo
 * mostra la sua icona ({@link SuitHud}).
 * <p>
 * Una pressione vale una volta, anche se il tasto resta giu': il gioco conta come clic anche le ripetizioni di un tasto
 * tenuto, e V e R si tengono, quindi prima o poi si tiene anche N. Con le ripetizioni il visore sfarfallerebbe, e
 * resterebbe com'e' capitato. Conta il clic e non il tasto giu': chi chiude la chat con una n ancora premuta non ha
 * chiesto nulla.
 * <p>
 * Una {@code RuntimeException} non chiude il gioco: il clic si perde, con un ERROR una volta per sessione (si azzera
 * all'uscita dal mondo). Solo client.
 */
final class ModuleKeys {
    /** Il nome del tasto del visore notturno, predefinito N. */
    static final String NIGHT_VISOR = "key." + RedstoneExoframes.MOD_ID + ".night_visor";

    private static final KeyMapping NIGHT_VISOR_KEY = new KeyMapping(NIGHT_VISOR, GLFW.GLFW_KEY_N, ExitKey.CATEGORY);

    /** Vero se alla fine del tick prima il tasto era giu'. Solo sul thread del client. */
    private static boolean held;

    /** Vero dopo il primo ERROR della sessione. Solo sul thread del client. */
    private static boolean failureLogged;

    private ModuleKeys() {
    }

    /** Registra il tasto e gli eventi del client. Una volta, da {@link RedstoneExoframesClient#init()}. */
    static void register() {
        KeyMappingRegistry.register(NIGHT_VISOR_KEY);
        ClientTickEvent.CLIENT_POST.register(ModuleKeys::tick);
        ClientPlayerEvent.CLIENT_PLAYER_QUIT.register(player -> failureLogged = false);
    }

    private static void tick(Minecraft minecraft) {
        try {
            boolean clicked = false;
            while (NIGHT_VISOR_KEY.consumeClick()) {
                clicked = true;
            }
            boolean repeated = held; // era gia' giu': i clic di questo tick sono ripetizioni
            held = NIGHT_VISOR_KEY.isDown();
            LocalPlayer player = minecraft.player;
            if (clicked && !repeated && minecraft.screen == null && player != null && SuitLayer.wearsSuit(player)) {
                ModuleToggle.request(ModuleType.NIGHT_VISION);
            }
        } catch (RuntimeException e) {
            if (!failureLogged) {
                failureLogged = true;
                RedstoneExoframes.LOGGER.error("Suit module key failed with {}; the key press is ignored (logged once "
                        + "per session)", e.getClass().getName(), e);
            }
        }
    }
}
