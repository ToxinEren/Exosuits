package com.toxineren.exoframes.frame;

import com.toxineren.exoframes.RedstoneExoframes;
import com.toxineren.exoframes.compat.Compat;
import com.toxineren.exoframes.compat.FrameStateAccess;
import com.toxineren.exoframes.core.frame.FrameRules;
import com.toxineren.exoframes.core.frame.FrameState;
import com.toxineren.exoframes.core.module.ModuleType;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

/**
 * La lama idraulica quando un colpo va a segno (design moduli §11): il colpo si paga e la lama si sente. Il danno in
 * piu' non passa di qui: e' un modificatore dell'attributo del danno ({@code compat/FrameAttributes}), che il tick
 * dell'energia tiene finche' la lama si puo' usare, cosi' carica, critici, striscio e armi funzionano come sempre.
 * <p>
 * <b>Quando.</b> {@link #landed} lo chiama il mixin comune di {@code Player} ({@code mixin/PlayerSuitMixin}), nel
 * punto di {@code Player.attack} in cui il gioco segna chi e' stato colpito: ci arriva solo se il bersaglio ha preso il
 * colpo. Non ci arrivano, e non costano, i colpi a vuoto, quelli parati da uno scudo e quelli su chi e' invulnerabile,
 * in creativa o nella finestra di invulnerabilita' del colpo prima. Un colpo di striscio ci arriva una volta sola,
 * quanti che siano i colpiti.
 * <p>
 * <b>Quanto.</b> Il costo a uso del modulo con il moltiplicatore dei consumi ({@link FrameRules#use}): 10 RE, 30 nel
 * pesante, una volta anche con due lame; in creativa ({@code instabuild}) nulla. Si scrive con {@code mutate}, come il
 * consumo del tick, e al client arriva con il tick dell'energia ({@link SuitTick#markDirty}). Il colpo che porta la
 * cella sotto il 10 % si paga, e il modificatore resta fino al tick dopo: al piu' un altro colpo, gratis.
 * <p>
 * Gira dentro l'attacco del gioco e non lancia: una {@code RuntimeException} va nel log una volta per avvio.
 */
public final class HydraulicBlade {
    /** Vero dopo la prima eccezione: le altre non vanno nel log. */
    private static final AtomicBoolean FAILURE_LOGGED = new AtomicBoolean();

    private HydraulicBlade() {
    }

    /**
     * Un colpo di {@code attacker} e' andato a segno su {@code target}: se la lama conta in quel colpo, lo paga e la fa
     * sentire a tutti quelli vicini ({@link FrameSounds.Sound#BLADE}). Conta se si puo' usare
     * ({@link FrameRules#canActivate}) e se il giocatore ha gia' fatto un tick nel telaio, cioe' se il modificatore del
     * danno e' su di lui. Non ce l'ha chi e' appena entrato, e non ce l'ha il giocatore finto con cui una macchina di
     * un'altra mod colpisce a nome del suo padrone: ha lo stesso UUID, e qui troverebbe il telaio del padrone.
     */
    public static void landed(ServerPlayer attacker, Entity target) {
        try {
            FrameStateAccess frames = Compat.frameState();
            FrameRules rules = RedstoneExoframes.rules();
            Optional<FrameState> worn = frames.get(attacker);
            if (worn.isEmpty() || !SuitTick.hasRecord(attacker)
                    || !rules.canActivate(worn.get(), ModuleType.HYDRAULIC_BLADE)) {
                return;
            }
            if (!attacker.getAbilities().instabuild) {
                frames.mutate(attacker, state -> rules.use(state, ModuleType.HYDRAULIC_BLADE));
                SuitTick.markDirty(attacker);
            }
            FrameSounds.play(attacker.serverLevel(), attacker.position(), FrameSounds.Sound.BLADE);
        } catch (RuntimeException e) {
            if (FAILURE_LOGGED.compareAndSet(false, true)) {
                RedstoneExoframes.LOGGER.error("Hydraulic blade failed for {}", attacker.getScoreboardName(), e);
            }
        }
    }
}
