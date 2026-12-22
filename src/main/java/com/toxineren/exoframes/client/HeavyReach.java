package com.toxineren.exoframes.client;

import com.toxineren.exoframes.RedstoneExoframes;
import com.toxineren.exoframes.core.frame.FrameBuild;
import com.toxineren.exoframes.frame.SuitSize;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * La mira di chi indossa il pesante su Fabric 1.20.1 (design exoframe pesante §3.4, §10.2): i punti d'ingresso del
 * mixin di {@code GameRenderer.pick} di quella variante, dove la portata non ha attributi e il server rifiuta in
 * silenzio i blocchi oltre due sue regole (per rompere e per usare il centro del blocco entro 6 dagli occhi, per usare
 * un oggetto su un blocco anche a meno di 8 dai piedi). Ogni aggancio del mixin e' una sola chiamata a uno di questi
 * metodi, che decidono. Il codice sta nei quattro jar, ma lo chiamano solo gli agganci di Fabric 1.20.1: sulle altre
 * tre varianti la mira legge gli attributi della portata, che mette {@code FrameAttributes}.
 * <p>
 * Le tre regole, per il giocatore locale che indossa il pesante ({@link SuitSize#build} uguale a
 * {@link FrameBuild#HEAVY}):
 * <ul>
 * <li>la mira sui blocchi arriva a {@link FrameBuild#blockReach()} del pesante, 5,75;</li>
 * <li>quella sulle entita' a {@link FrameBuild#entityReach()} del pesante, 4,5 (il gioco confronta il quadrato); sulle
 * entita' nessuno scarto: il server di Fabric 1.20.1 vuole il riquadro del bersaglio a meno di 6 dagli occhi della
 * sua posa, e nella stessa posa ci sta tutto cio' che il client mira;</li>
 * <li>un blocco mirato si scarta, come se la mira non l'avesse preso, se il suo centro sta oltre
 * {@link #DISCARD_EYES} da uno dei tre punti degli occhi (quelli in piedi, piedi + 4,455, e quelli accovacciati,
 * piedi + 3,4925, qualunque sia la posa del client, e quelli che il client ha in quel momento, per esempio 1,10 a
 * carponi) oppure a {@link #DISCARD_FEET} o piu' dai piedi: cosi' il client non mira cio' che il server rifiuterebbe,
 * nemmeno quando il server vede un cambio di posa prima del client, tranne nel tick o due in cui il server e' gia' a
 * carponi e il client ancora in piedi (design exoframe pesante §10.2).</li>
 * </ul>
 * In creativa ({@code getAbilities().instabuild}) la mira resta quella del gioco (5 sui blocchi, 6 sulle entita') e
 * restano solo gli scarti; con il telaio di oggi e senza telaio nulla cambia.
 * <p>
 * Le regole sono funzioni pure del pacchetto, provate senza il gioco; i punti d'ingresso leggono il giocatore locale e
 * il colpo della mira. Chiamati a ogni fotogramma, non lanciano: una {@code RuntimeException} va nel log una volta per
 * avvio del client, e il punto d'ingresso da' il valore del gioco e non scarta nulla.
 */
public final class HeavyReach {
    /**
     * Oltre questa distanza da uno dei tre punti degli occhi il centro di un blocco si scarta: 0,05 sotto i 6 del
     * server, che misura dalla sua posa (design exoframe pesante §3.4).
     */
    static final double DISCARD_EYES = 5.95;

    /** A questa distanza dai piedi, o piu', il centro di un blocco si scarta: il server vuole meno di 8. */
    static final double DISCARD_FEET = 8.0;

    /** Vero dopo la prima eccezione: le altre non vanno nel log. */
    private static boolean failureLogged;

    private HeavyReach() {
    }

    /**
     * La portata sui blocchi con cui il gioco mira: il primo double locale di {@code GameRenderer.pick}, che viene da
     * {@code MultiPlayerGameMode.getPickRange()}.
     *
     * @param vanilla la portata del gioco
     * @return la portata con cui mirare: {@link #blockRange} per il giocatore locale
     */
    public static double onBlockRange(double vanilla) {
        try {
            LocalPlayer player = Minecraft.getInstance().player;
            return player == null ? vanilla
                    : blockRange(wearsHeavy(player), player.getAbilities().instabuild, vanilla);
        } catch (RuntimeException e) {
            logFailureOnce(e);
            return vanilla;
        }
    }

    /**
     * Il quadrato della portata sulle entita': la costante 9,0 di {@code GameRenderer.pick}, che il gioco usa solo
     * fuori dalla creativa.
     *
     * @param vanilla il quadrato della portata del gioco
     * @return il quadrato con cui confrontare i colpi sulle entita': {@link #entityRangeSqr} per il giocatore locale
     */
    public static double onEntityRangeSqr(double vanilla) {
        try {
            LocalPlayer player = Minecraft.getInstance().player;
            return player == null ? vanilla
                    : entityRangeSqr(wearsHeavy(player), player.getAbilities().instabuild, vanilla);
        } catch (RuntimeException e) {
            logFailureOnce(e);
            return vanilla;
        }
    }

    /**
     * In coda a {@code GameRenderer.pick}, con il colpo della mira ({@code Minecraft.hitResult}) gia' deciso: un colpo
     * su un blocco che {@link #discards} scarta, per la corporatura che il giocatore locale indossa, i suoi piedi e i
     * suoi occhi di quel momento, diventa un mancato con la stessa posizione, la stessa faccia e lo stesso blocco
     * ({@code BlockHitResult.miss}), come quelli che il gioco da' oltre la portata. Anche in creativa.
     */
    public static void onPicked() {
        try {
            Minecraft minecraft = Minecraft.getInstance();
            LocalPlayer player = minecraft.player;
            if (player != null && minecraft.hitResult instanceof BlockHitResult hit
                    && hit.getType() == HitResult.Type.BLOCK) {
                BlockPos pos = hit.getBlockPos();
                if (discards(SuitSize.build(player).orElse(FrameBuild.STANDARD), player.getX(), player.getY(),
                        player.getZ(), pos.getX(), pos.getY(), pos.getZ(), player.getEyeHeight())) {
                    minecraft.hitResult = BlockHitResult.miss(hit.getLocation(), hit.getDirection(), pos);
                }
            }
        } catch (RuntimeException e) {
            logFailureOnce(e);
        }
    }

    /**
     * La portata sui blocchi con cui mirare: quella del pesante per chi lo indossa fuori dalla creativa, altrimenti
     * quella del gioco.
     */
    static double blockRange(boolean heavy, boolean creative, double vanilla) {
        return heavy && !creative ? FrameBuild.HEAVY.blockReach() : vanilla;
    }

    /**
     * Il quadrato della portata sulle entita': quello della portata del pesante per chi lo indossa fuori dalla
     * creativa, altrimenti quello del gioco.
     */
    static double entityRangeSqr(boolean heavy, boolean creative, double vanilla) {
        double reach = FrameBuild.HEAVY.entityReach();
        return heavy && !creative ? reach * reach : vanilla;
    }

    /**
     * Vero se il blocco va scartato: solo per il pesante, se il centro del blocco sta oltre {@link #DISCARD_EYES} dagli
     * occhi in piedi o accovacciati della corporatura o da quelli dati, oppure a {@link #DISCARD_FEET} o piu' dai
     * piedi.
     *
     * @param build la corporatura che il giocatore indossa ({@link FrameBuild#STANDARD} anche senza telaio)
     * @param eyeHeight l'altezza degli occhi che il client ha in quel momento, dai piedi
     */
    static boolean discards(FrameBuild build, double feetX, double feetY, double feetZ, int blockX, int blockY,
            int blockZ, double eyeHeight) {
        if (build != FrameBuild.HEAVY) {
            return false;
        }
        double dx = blockX + 0.5 - feetX;
        double dy = blockY + 0.5 - feetY;
        double dz = blockZ + 0.5 - feetZ;
        double horizontalSqr = dx * dx + dz * dz;
        return horizontalSqr + dy * dy >= DISCARD_FEET * DISCARD_FEET
                || beyondEyes(horizontalSqr, dy - build.standingEyeHeight())
                || beyondEyes(horizontalSqr, dy - build.crouchingEyeHeight())
                || beyondEyes(horizontalSqr, dy - eyeHeight);
    }

    /** Vero se il centro del blocco sta oltre {@link #DISCARD_EYES} da un punto degli occhi. */
    private static boolean beyondEyes(double horizontalSqr, double dyFromEyes) {
        return horizontalSqr + dyFromEyes * dyFromEyes > DISCARD_EYES * DISCARD_EYES;
    }

    /** Vero se il giocatore indossa il pesante, letto dal segnaposto del torso. */
    private static boolean wearsHeavy(LocalPlayer player) {
        return SuitSize.build(player).orElse(null) == FrameBuild.HEAVY;
    }

    /** Scrive l'errore nel log se e' il primo dall'avvio del client. */
    private static void logFailureOnce(RuntimeException e) {
        if (!failureLogged) {
            failureLogged = true;
            RedstoneExoframes.LOGGER.error("Heavy reach failed, the game's reach stays: {}", e.toString(), e);
        }
    }
}
