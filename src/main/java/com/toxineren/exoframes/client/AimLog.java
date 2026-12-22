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
 * La mira del giocatore locale nel log del client: una riga INFO {@code Aim pose=<posa> rot=<yaw>,<pitch> hit=<colpo>}
 * a ogni tick del client in cui cambia. La legge il controllo della mira di {@code tools/client/m4p1_shots.sh}, perche'
 * l'esito letto sul server da solo non distingue un blocco non mirato da uno mirato e rifiutato (design exoframe
 * pesante §10.2). Solo con la proprieta' di sviluppo {@code -Dredstone_exoframes.aim_log=true}, che
 * {@code tools/client/client_shot.sh} da' al client con {@code EXO_SHOT_AIM_LOG=true}: senza, nessun ascoltatore e
 * nessuna riga.
 * <p>
 * Il colpo e' quello della mira del gioco ({@code Minecraft.hitResult}), letto dal suo tipo: {@code BLOCK x,y,z},
 * {@code ENTITY <id del tipo>}, {@code MISS} per ogni altro tipo e senza colpo. Il tipo, non la classe: gli scarti della
 * mira del pesante su Fabric 1.20.1 e il filtro della portata di 1.21.1 danno un {@code BlockHitResult} di tipo
 * {@code MISS}. La posa e' {@code Pose.name()}, la rotazione quella del giocatore, in gradi, con quattro decimali.
 * <p>
 * Chiamata a ogni tick, non lancia, perche' un errore di questa riga non deve fermare il client: una
 * {@code RuntimeException} va nel log una volta per avvio del client, e il tick dopo riprova.
 */
public final class AimLog {
    /** La proprieta' di sistema che accende la riga. */
    static final String PROPERTY = "redstone_exoframes.aim_log";

    /** L'ultima riga scritta: la riga si scrive solo quando cambia. Solo sul thread del client. */
    private static String last;

    /** Vero dopo la prima eccezione: le altre non vanno nel log. */
    private static boolean failureLogged;

    private AimLog() {
    }

    /**
     * Aggancia la riga al tick del client, solo con la proprieta' {@link #PROPERTY}. Una volta, da
     * {@link RedstoneExoframesClient#init()}.
     */
    static void register() {
        if (Boolean.getBoolean(PROPERTY)) {
            ClientTickEvent.CLIENT_POST.register(AimLog::tick);
        }
    }

    /**
     * La riga del log, con il punto decimale qualunque sia la lingua della macchina.
     *
     * @param pose la posa, {@code Pose.name()}
     * @param yaw l'imbardata, in gradi
     * @param pitch l'inclinazione, in gradi (positiva verso il basso)
     * @param hit il colpo: {@code BLOCK x,y,z}, {@code ENTITY <id del tipo>} o {@code MISS}
     */
    static String line(String pose, float yaw, float pitch, String hit) {
        return String.format(Locale.ROOT, "Aim pose=%s rot=%.4f,%.4f hit=%s", pose, yaw, pitch, hit);
    }

    /** A ogni tick del client: la riga di adesso, se e' diversa dall'ultima scritta. */
    private static void tick(Minecraft minecraft) {
        try {
            LocalPlayer player = minecraft.player;
            if (player == null) {
                last = null; // rientrati nel mondo, la prima riga si scrive comunque
                return;
            }
            String line = line(player.getPose().name(), player.getYRot(), player.getXRot(), hit(minecraft.hitResult));
            if (!line.equals(last)) {
                last = line;
                RedstoneExoframes.LOGGER.info("{}", line);
            }
        } catch (RuntimeException e) {
            if (!failureLogged) {
                failureLogged = true;
                RedstoneExoframes.LOGGER.error("Aim log failed: {}", e.toString(), e);
            }
        }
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
