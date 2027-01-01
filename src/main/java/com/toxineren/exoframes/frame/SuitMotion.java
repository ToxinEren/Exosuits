package com.toxineren.exoframes.frame;

import com.google.common.collect.MapMaker;
import com.mojang.datafixers.util.Pair;
import com.toxineren.exoframes.RedstoneExoframes;
import com.toxineren.exoframes.compat.Compat;
import com.toxineren.exoframes.core.frame.EntryClock;
import com.toxineren.exoframes.core.frame.FrameBuild;
import com.toxineren.exoframes.core.frame.SuitOpening;
import com.toxineren.exoframes.entity.ExoframeEntity;
import java.util.List;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.network.protocol.game.ClientboundSetEquipmentPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Il primo istante dentro e fuori dal telaio (design M4 §23.3): cio' che il server manda da se', nello stesso tick,
 * perche' telaio e tuta si diano il cambio senza un attimo vuoto ne' uno doppio, per chi entra, esce o muore e per chi
 * guarda. Prima arriva cio' che compare, poi sparisce cio' che c'era: uscendo e morendo l'ordine lo tiene
 * {@link FrameEntry}, entrando sta tutto in un pacco solo ({@link #announce}, §23.12). Li' dentro un annuncio
 * ({@link SuitMotionPacket}) dice ai client chi e' entrato e dove, e il gestore ({@link #accept}) lo mette al posto del
 * telaio, dritto e fermo: da solo il gioco lo farebbe scivolare fin li', girato com'era prima. Da quel momento si
 * contano i tick, e con loro la tuta gli si apre e gli si richiude addosso ({@link #opening}, §23.4).
 * <p>
 * Dei pacchetti del gioco la mod manda da se' solo quello degli slot e, entrando, quello del telaio che sparisce, mai
 * uno che sposta qualcuno: il gioco manda le posizioni come differenze dall'ultima, e con una nostra in mezzo il client
 * e il server le conterebbero da due posti diversi. Codice comune, senza classi del client: il mondo e il giocatore
 * locale il gestore li riceve.
 */
public final class SuitMotion {
    /**
     * Fin dove arriva l'annuncio, in blocchi dal telaio, solo in orizzontale: la distanza a cui un client vede un
     * telaio ({@code content/ModEntities}, 10 chunk), contata come la conta il gioco.
     */
    public static final double RANGE = 160.0;

    /**
     * Fin dove l'annuncio sposta il giocatore locale, in blocchi dal posto che dice. Chi ha cliccato un telaio ci
     * arriva con la mano: se e' piu' lontano il server lo ha gia' mandato altrove, e vale il posto che gli ha dato il
     * gioco. Succede su Fabric, quando il client e' rimasto fermo per qualche tick: l'annuncio passa dopo cio' che e'
     * arrivato con lui, su 1.21.1 anche dopo un cambio di dimensione, e li' il posto del telaio sarebbe un punto
     * qualunque dell'altro mondo, magari nel vuoto.
     */
    private static final double LOCAL_RANGE = 16.0;

    /**
     * Da quando ciascun giocatore e' entrato, sul client che ha avuto l'annuncio. Chiavi deboli e confrontate per
     * identita' ({@code MapMaker.weakKeys}), come in {@link SuitSize}: chi rinasce ha lo stesso id ma e' un oggetto
     * nuovo, e non e' entrato in nessun telaio.
     */
    private static final EntryClock<Player> ENTRIES = new EntryClock<>(new MapMaker().weakKeys().makeMap());

    private SuitMotion() {
    }

    /**
     * Registra il canale dell'annuncio nell'init comune, sui due lati; il gestore gira solo sul client, e senza un
     * giocatore locale non fa nulla. Una volta, da {@link RedstoneExoframes#init()}.
     */
    public static void register() {
        Compat.net().registerS2C(SuitMotionPacket.ID, SuitMotionPacket.class, SuitMotionPacket.CODEC, (msg, ctx) -> {
            Player local = ctx.player().get();
            if (local != null) {
                accept(msg, local.level(), local);
            }
        });
    }

    /**
     * L'ingresso del giocatore, gia' vestito, in quel telaio, che sta in {@code feet} con quello yaw: a ogni giocatore
     * del suo livello entro {@link #RANGE}, lui compreso, un pacco solo (design M4 §23.12) con l'annuncio, i quattro
     * slot ({@link #armor}) e il telaio che sparisce. In tre invii il client potrebbe disegnare un fotogramma fra l'uno
     * e l'altro, con il giocatore in piedi nel telaio ancora chiuso. Chi chiama sposta il giocatore solo dopo: la sua
     * posizione il gioco gliela manda a parte, e arrivando prima farebbe vedere la stessa cosa a lui. Dopo toglie anche
     * il telaio: il gioco lo ridice a chi lo vedeva, che non lo ha piu', e non succede nulla.
     */
    static void announce(ServerPlayer player, Vec3 feet, float yaw, ExoframeEntity frame) {
        SuitMotionPacket announcement = new SuitMotionPacket(player.getId(), feet.x, feet.y, feet.z, yaw);
        List<Packet<ClientGamePacketListener>> change = List.of(armor(player),
                new ClientboundRemoveEntitiesPacket(frame.getId()));
        near(player.serverLevel(), feet)
                .forEach(near -> Compat.net().sendBundled(near, SuitMotionPacket.ID, announcement, change));
    }

    /**
     * Manda un messaggio su un canale S2C registrato a ogni giocatore del livello entro {@link #RANGE} da quel punto,
     * cioe' a chi puo' vedere la tuta che sta li'.
     */
    static <T> void sendNear(ServerLevel level, Vec3 spot, ResourceLocation id, T message) {
        near(level, spot).forEach(near -> Compat.net().sendToPlayer(near, id, message));
    }

    /** I giocatori del livello entro {@link #RANGE} da quel punto, solo in orizzontale. */
    private static List<ServerPlayer> near(ServerLevel level, Vec3 spot) {
        return level.players().stream()
                .filter(player -> player.position().subtract(spot).horizontalDistanceSqr() <= RANGE * RANGE).toList();
    }

    /**
     * Manda adesso i quattro slot dell'armatura del giocatore ({@link #armor}) a lui e a chi lo vede, quando esce e
     * quando muore. L'invio si chiede al livello del giocatore, che sa chi lo vede: il punto dove resta il telaio di un
     * morto puo' stare in un altro livello.
     */
    static void sendArmor(ServerPlayer player) {
        player.serverLevel().getChunkSource().broadcastAndSend(player, armor(player));
    }

    /**
     * I quattro slot dell'armatura del giocatore, com'e' vestito in questo momento: testa, petto, gambe e piedi, con
     * copie degli stack, anche quelli vuoti. Gli slot cambiano in silenzio ({@link Placeholders#setArmorSlot}) e da
     * solo il gioco li manderebbe al tick dopo; li rimanda comunque, uguali, e non succede nulla.
     */
    private static ClientboundSetEquipmentPacket armor(ServerPlayer player) {
        List<Pair<EquipmentSlot, ItemStack>> slots = Placeholders.ARMOR_SLOTS.stream()
                .map(slot -> Pair.of(slot, player.getItemBySlot(slot).copy())).toList();
        return new ClientboundSetEquipmentPacket(player.getId(), slots);
    }

    /**
     * Il gestore dell'annuncio, sul client: chi e' entrato sta subito al posto del telaio, dritto e fermo. Scende da
     * cio' che cavalca (il gioco lo dice al client solo al tick dopo); corpo e testa vanno allo yaw dell'annuncio e le
     * gambe si fermano, adesso e nel tick prima, perche' il disegno sta fra i due; una testa che stava girando altrove
     * finisce li' in un passo; e il conto dall'ingresso comincia ({@link #sinceEntry}).
     * <p>
     * Chi nuotava, o andava a carponi, e' subito in piedi (design M4 §23.8): al posto del telaio in piedi ci si sta, e
     * con la tuta non si nuota ({@link SuitMovement}), quindi e' cio' che il server dira' comunque al tick dopo. Sono
     * due cose: la posa, che al tick dopo distenderebbe di nuovo il corpo e a chi guarda abbassa la tuta di un blocco,
     * e quanto il corpo e' gia' disteso ({@link SwimPose}), che da solo cala in mezzo secondo.
     * <p>
     * Al posto dell'annuncio ci va anche il giocatore locale: la sua posizione il gioco gliela manda subito dopo il
     * pacco, uguale (§23.12), e fino ad allora la tuta si vedrebbe dove lui ha cliccato. Se pero' ne e' piu' lontano di
     * {@link #LOCAL_RANGE} resta dov'e' e guarda dove guardava, come gli ha detto il gioco, e per il resto l'annuncio
     * vale anche per lui. Gli altri ci vanno da qualunque distanza: uno scivolamento di un passo, che finisce li',
     * sostituisce quello in corso. Nulla di tutto questo guarda gli slot o il telaio che sparisce, gli altri due del
     * pacco: su Fabric il gestore gira dopo di loro ({@code Net.sendBundled}).
     * <p>
     * Non si fida e non lancia: un valore non finito, un'entita' che il client non conosce o che non e' un giocatore
     * non fanno nulla.
     *
     * @param local il giocatore locale, o null
     * @return true se l'annuncio valeva
     */
    public static boolean accept(SuitMotionPacket message, Level level, Player local) {
        if (!message.finite() || !(level.getEntity(message.entityId()) instanceof Player player)) {
            return false;
        }
        float yaw = message.yaw();
        player.stopRiding();
        if (player != local
                || player.distanceToSqr(message.x(), message.y(), message.z()) <= LOCAL_RANGE * LOCAL_RANGE) {
            player.moveTo(message.x(), message.y(), message.z(), yaw, player.getXRot());
        }
        if (player != local) {
            Compat.entityMotion().slideTo(player, player.position(), yaw, player.getXRot(), 1);
        }
        player.setYBodyRot(yaw);
        player.yBodyRotO = yaw;
        player.setYHeadRot(yaw);
        player.yHeadRotO = yaw;
        player.lerpHeadTo(yaw, 1);
        player.walkAnimation.setSpeed(0f);
        player.walkAnimation.update(0f, 1f); // porta a zero anche la velocita' del tick prima
        if (player.getPose() == Pose.SWIMMING) {
            player.setPose(Pose.STANDING);
        }
        if (player instanceof SwimPose swimmer) { // sul client ogni giocatore
            swimmer.exoframes$straighten();
        }
        ENTRIES.start(player, player.tickCount);
        return true;
    }

    /**
     * Da quanti tick il giocatore e' entrato nel telaio, con la frazione del tick in corso
     * ({@link EntryClock#since}): infinito se questo client non ne ha avuto l'annuncio.
     */
    public static float sinceEntry(Player player, float partialTick) {
        return ENTRIES.since(player, player.tickCount, partialTick);
    }

    /**
     * Quanto e' aperta la tuta di quella corporatura addosso al giocatore, con la frazione del tick in corso (design M4
     * §23.4): quanto dice il comando di prova ({@link DebugOpening}), se la sta tenendo aperta, altrimenti quanto dice
     * il tempo dall'ingresso. Chi non ne ha avuto l'annuncio la vede chiusa. Si legge una volta per disegno.
     */
    public static SuitOpening.Pose opening(Player player, FrameBuild build, float partialTick) {
        return DebugOpening.pose(player, build, partialTick)
                .orElseGet(() -> SuitOpening.at(build, sinceEntry(player, partialTick)));
    }

    /**
     * Vero finche' la tuta di quella corporatura addosso al giocatore puo' essere aperta ({@link #opening}), in un
     * istante qualunque del tick in corso: per il riquadro di scarto ({@link SuitSize#cullingBox}).
     */
    static boolean mayBeOpen(Player player, FrameBuild build) {
        return sinceEntry(player, 0f) < SuitOpening.TICKS || DebugOpening.pose(player, build, 0f).isPresent();
    }

    /**
     * L'ingresso da capo, senza muovere nessuno: il conto ricomincia, e con lui la tuta che si apre, le mani e il colpo
     * di chiusura. E' {@code /exoframe debug opening play} sulla propria tuta ({@link DebugOpening}).
     */
    static void replay(Player player) {
        ENTRIES.start(player, player.tickCount);
    }
}
