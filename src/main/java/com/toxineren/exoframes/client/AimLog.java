package com.toxineren.exoframes.client;

import com.toxineren.exoframes.RedstoneExoframes;
import dev.architectury.event.events.client.ClientTickEvent;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * La mira, la posizione, la visuale e la telecamera del giocatore locale nel log del client: quattro righe INFO, le
 * prime tre ciascuna a ogni tick del client in cui cambia, la quarta a ogni fotogramma in terza persona in cui cambia.
 * Le leggono i controlli di {@code tools/client/m4p1_shots.sh}:
 * <ul>
 * <li>{@code Aim pose=<posa> rot=<yaw>,<pitch> hit=<colpo>}, perche' l'esito letto sul server da solo non distingue un
 * blocco non mirato da uno mirato e rifiutato (design exoframe pesante §10.2);</li>
 * <li>{@code Move pose=<posa> pos=<x>,<y>,<z>}, perche' un client che in movimento urta con un riquadro diverso da
 * quello del server torna indietro in silenzio, senza una riga nel log del server (design exoframe pesante §6.2,
 * §11);</li>
 * <li>{@code View fov=<valore>}, quanto il gioco allarga o stringe la visuale scelta dal giocatore
 * ({@code getFieldOfViewModifier}, 1 quando non la cambia), perche' nel pesante la lentezza della tuta non la deve
 * stringere e nel telaio di oggi si' (design exoframe pesante §6.2, §12.7);</li>
 * <li>{@code Camera dist=<valore>}, la distanza della telecamera in terza persona, in blocchi, prima che il gioco la
 * accorci contro i blocchi, perche' nel pesante deve essere una volta e mezza quella del gioco e nel telaio di oggi
 * quella del gioco (design exoframe pesante §14.8). La scrive {@link SuitCamera#onDistance}, cioe' l'aggancio quando il
 * gioco lo chiama: una riga che manca vuol dire che l'aggancio non c'e'.</li>
 * </ul>
 * Solo con la proprieta' di sviluppo {@code -Dredstone_exoframes.aim_log=true}, che {@code tools/client/client_shot.sh}
 * da' al client con {@code EXO_SHOT_AIM_LOG=true}: senza, nessun ascoltatore e nessuna riga.
 * <p>
 * Il colpo e' quello della mira del gioco ({@code Minecraft.hitResult}), letto dal suo tipo: {@code BLOCK x,y,z},
 * {@code ENTITY <id del tipo>}, {@code MISS} per ogni altro tipo e senza colpo. Il tipo, non la classe: gli scarti della
 * mira del pesante su Fabric 1.20.1 e il filtro della portata di 1.21.1 danno un {@code BlockHitResult} di tipo
 * {@code MISS}. La posa e' {@code Pose.name()}, la rotazione quella del giocatore, in gradi, con quattro decimali; la
 * posizione e' quella dei piedi a fine tick, con quattro decimali anche lei, come il valore della visuale e la distanza
 * della telecamera.
 * <p>
 * Chiamata a ogni tick, non lancia, perche' un errore di queste righe non deve fermare il client: una
 * {@code RuntimeException} va nel log una volta per avvio del client, e il tick dopo riprova. La riga {@code Camera}
 * non legge nulla del gioco: scrive il numero che riceve.
 */
public final class AimLog {
    /** La proprieta' di sistema che accende le quattro righe. */
    static final String PROPERTY = "redstone_exoframes.aim_log";

    /** Vero con la proprieta' {@link #PROPERTY}, che si legge una volta sola, all'avvio del client. */
    private static final boolean ENABLED = Boolean.getBoolean(PROPERTY);

    /** L'ultima riga {@code Aim} scritta: la riga si scrive solo quando cambia. Solo sul thread del client. */
    private static String lastAim;

    /** L'ultima riga {@code Move} scritta, con la stessa regola. */
    private static String lastMove;

    /** L'ultima riga {@code View} scritta, con la stessa regola. */
    private static String lastView;

    /** L'ultima riga {@code Camera} scritta, con la stessa regola. */
    private static String lastCamera;

    /** Vero dopo la prima eccezione: le altre non vanno nel log. */
    private static boolean failureLogged;

    private AimLog() {
    }

    /**
     * Aggancia le prime tre righe al tick del client, solo con la proprieta' {@link #PROPERTY}. Una volta, da
     * {@link RedstoneExoframesClient#init()}.
     */
    static void register() {
        if (ENABLED) {
            ClientTickEvent.CLIENT_POST.register(AimLog::tick);
        }
    }

    /**
     * La riga {@code Camera}, la quarta, se e' diversa dall'ultima scritta; solo con la proprieta' {@link #PROPERTY}.
     *
     * @param distance la distanza della telecamera in terza persona, in blocchi, com'e' dopo {@link SuitCamera}
     */
    static void cameraDistance(double distance) {
        if (ENABLED) {
            lastCamera = write(camera(distance), lastCamera);
        }
    }

    /**
     * La riga {@code Aim}, con il punto decimale qualunque sia la lingua della macchina.
     *
     * @param pose la posa, {@code Pose.name()}
     * @param yaw l'imbardata, in gradi
     * @param pitch l'inclinazione, in gradi (positiva verso il basso)
     * @param hit il colpo: {@code BLOCK x,y,z}, {@code ENTITY <id del tipo>} o {@code MISS}
     */
    static String line(String pose, float yaw, float pitch, String hit) {
        return String.format(Locale.ROOT, "Aim pose=%s rot=%.4f,%.4f hit=%s", pose, yaw, pitch, hit);
    }

    /**
     * La riga {@code Move}, con il punto decimale qualunque sia la lingua della macchina.
     *
     * @param pose la posa, {@code Pose.name()}
     * @param x la x dei piedi
     * @param y la y dei piedi
     * @param z la z dei piedi
     */
    static String move(String pose, double x, double y, double z) {
        return String.format(Locale.ROOT, "Move pose=%s pos=%.4f,%.4f,%.4f", pose, x, y, z);
    }

    /**
     * La riga {@code View}, con il punto decimale qualunque sia la lingua della macchina.
     *
     * @param modifier quanto il gioco allarga (oltre 1) o stringe (sotto 1) la visuale scelta dal giocatore
     */
    static String view(float modifier) {
        return String.format(Locale.ROOT, "View fov=%.4f", modifier);
    }

    /**
     * La riga {@code Camera}, con il punto decimale qualunque sia la lingua della macchina.
     *
     * @param distance la distanza della telecamera in terza persona, in blocchi
     */
    static String camera(double distance) {
        return String.format(Locale.ROOT, "Camera dist=%.4f", distance);
    }

    /** A ogni tick del client: le prime tre righe di adesso, ciascuna se e' diversa dall'ultima scritta. */
    private static void tick(Minecraft minecraft) {
        try {
            LocalPlayer player = minecraft.player;
            if (player == null) {
                lastAim = null; // rientrati nel mondo, la prima riga di ciascuna si scrive comunque
                lastMove = null;
                lastView = null;
                lastCamera = null;
                return;
            }
            String pose = player.getPose().name();
            lastAim = write(line(pose, player.getYRot(), player.getXRot(), hit(minecraft.hitResult)), lastAim);
            lastMove = write(move(pose, player.getX(), player.getY(), player.getZ()), lastMove);
            lastView = write(view(player.getFieldOfViewModifier()), lastView);
        } catch (RuntimeException e) {
            if (!failureLogged) {
                failureLogged = true;
                RedstoneExoframes.LOGGER.error("Aim log failed: {}", e.toString(), e);
            }
        }
    }

    /** Scrive la riga nel log se e' diversa dall'ultima; restituisce la riga, che da ora e' l'ultima. */
    private static String write(String line, String last) {
        if (!line.equals(last)) {
            RedstoneExoframes.LOGGER.info("{}", line);
        }
        return line;
    }

    /** Il colpo della mira, dal suo tipo. */
    private static String hit(HitResult hitResult) {
        if (hitResult != null && hitResult.getType() == HitResult.Type.BLOCK
                && hitResult instanceof BlockHitResult block) {
            BlockPos pos = block.getBlockPos();
            return "BLOCK " + pos.getX() + "," + pos.getY() + "," + pos.getZ();
        }
        if (hitResult != null && hitResult.getType() == HitResult.Type.ENTITY
                && hitResult instanceof EntityHitResult entity) {
            return "ENTITY " + BuiltInRegistries.ENTITY_TYPE.getKey(entity.getEntity().getType());
        }
        return "MISS";
    }
}
