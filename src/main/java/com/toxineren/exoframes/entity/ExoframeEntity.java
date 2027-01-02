package com.toxineren.exoframes.entity;

import com.toxineren.exoframes.RedstoneExoframes;
import com.toxineren.exoframes.compat.Compat;
import com.toxineren.exoframes.compat.CompatEntity;
import com.toxineren.exoframes.compat.PlacedFrame;
import com.toxineren.exoframes.compat.SuitSummary;
import com.toxineren.exoframes.content.ModEntities;
import com.toxineren.exoframes.core.frame.FrameBuild;
import com.toxineren.exoframes.frame.DebugOpening;
import com.toxineren.exoframes.frame.FrameInteractions;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Il telaio piazzato nel mondo, come lo vedono e lo cliccano i giocatori (design §4.2, §4.5, §5.4). E' solo una vista
 * del record piazzato del registro con la sua stessa identita': l'UUID dell'entita' e' il {@code frameId}, nel suo NBT
 * non c'e' nulla oltre ai dati vanilla, e ai client va solo il riassunto visivo dello stato, come {@link CompoundTag}
 * sincronizzato. Il registro e' la verita': al primo tick sul server l'entita' si confronta con il suo record (vedi
 * {@link #tick}), anche nel tipo, che e' la corporatura del record ({@link #build}): un'entita' dell'altro tipo si
 * elimina, e il riallineamento la ricrea dal record, del tipo giusto (design exoframe pesante §2.7, §6).
 * <p>
 * Immobile: nessuna gravita', e nessun movimento (il tick non la muove e {@link #move} non fa nulla, quindi nemmeno i
 * pistoni la spostano). Si clicca ({@link #isPickable}), ma non si spinge, non spinge e non blocca il movimento di
 * nessuno ({@code canBeCollidedWith} resta falso come in {@code Entity}). Non si distrugge a colpi ne' con le
 * esplosioni, e nessun portale la porta via; {@code kill()} e {@code discard()} la tolgono come al solito (il record
 * resta, e il riallineamento la ricrea, vedi {@code frame/FrameRealign}).
 */
public final class ExoframeEntity extends CompatEntity {
    /** Il riassunto visivo, scritto con {@code FrameStateAccess.writeSummaryTag}. */
    private static final EntityDataAccessor<CompoundTag> SUMMARY =
            SynchedEntityData.defineId(ExoframeEntity.class, EntityDataSerializers.COMPOUND_TAG);

    /** Vero dopo il confronto con il registro del primo tick sul server; non si salva. */
    private boolean checkedRegistry;

    /** L'ultimo tag del riassunto letto da {@link #summary()} con il riassunto che ne e' uscito; null prima. */
    private ParsedSummary parsed;

    public ExoframeEntity(EntityType<? extends ExoframeEntity> type, Level level) {
        super(type, level);
    }

    /** L'identita' del telaio: l'UUID dell'entita'. */
    public UUID frameId() {
        return getUUID();
    }

    /**
     * La corporatura del telaio, dal tipo dell'entita' ({@link ModEntities#buildOf}): arriva ai client con il pacchetto
     * di spawn, e il client la legge solo da qui (design exoframe pesante §2.2, §2.4).
     */
    public FrameBuild build() {
        return ModEntities.buildOf(getType());
    }

    /**
     * Il riassunto visivo sincronizzato; il telaio nudo se il tag non ne ha uno. Il tag si legge una volta per valore
     * sincronizzato: finche' il dato non cambia (sul client, un pacchetto con un tag nuovo; sul server,
     * {@link #setSummary} con un riassunto diverso) il risultato e' la stessa istanza, e il renderer del telaio la
     * confronta per identita' per sapere se rifare la sua vista.
     */
    public SuitSummary summary() {
        CompoundTag tag = getEntityData().get(SUMMARY);
        ParsedSummary last = parsed;
        if (last == null || last.tag() != tag) {
            last = new ParsedSummary(tag, Compat.frameState().readSummaryTag(tag).orElse(SuitSummary.BARE));
            parsed = last;
        }
        return last.summary();
    }

    /**
     * Imposta il riassunto visivo, che il gioco manda ai client che vedono l'entita', con il visore spento: su un
     * telaio piazzato tutto e' a riposo, qualunque sia l'intenzione salvata di chi lo indossa (design moduli §15.4).
     */
    public void setSummary(SuitSummary summary) {
        Objects.requireNonNull(summary, "summary must not be null");
        SuitSummary atRest = new SuitSummary(summary.pieces(), summary.lit(), false);
        getEntityData().set(SUMMARY, Compat.frameState().writeSummaryTag(atRest));
    }

    @Override
    protected void defineData(DataDefiner definer) {
        definer.define(SUMMARY, Compat.frameState().writeSummaryTag(SuitSummary.BARE));
    }

    /**
     * Il telaio nasce dritto (design M4 §23.3). Quando l'entita' compare a un client, il metodo del gioco la mette al
     * suo posto con lo yaw ancora a 0, poi le da' quello vero e lascia a 0 quello del tick prima: finche' non fa un
     * tick il gioco la disegna fra i due, girata. Qui i due sono gia' uguali. Vale per ogni telaio che compare:
     * all'uscita, alla morte, piazzato, uno che entra in vista.
     */
    @Override
    public void recreateFromPacket(ClientboundAddEntityPacket packet) {
        super.recreateFromPacket(packet);
        yRotO = getYRot();
    }

    /**
     * Al primo tick sul server (l'entita' e' gia' nel livello) si confronta con il registro: senza un record piazzato
     * con la sua identita', con il record in un'altra dimensione, o con un tipo che non e' quello della corporatura
     * del record, si elimina (il riallineamento la ricrea dove deve stare, del tipo giusto); altrimenti si porta nel
     * punto e con l'orientamento del record e ne prende il riassunto visivo, che un'entita' riletta dal disco ha gia'
     * ({@link #readAdditionalSaveData}).
     */
    @Override
    public void tick() {
        if (!checkedRegistry && level() instanceof ServerLevel serverLevel) {
            checkedRegistry = true;
            if (!alignToRecord(serverLevel)) {
                return;
            }
        }
        super.tick();
    }

    /**
     * Il confronto con il registro del primo tick; falso se l'entita' si e' eliminata: senza il record, con il record
     * in un'altra dimensione, o con un tipo che non e' quello della corporatura del record ({@link ModEntities#type}).
     * Il tipo e' la corporatura del telaio piazzato, e il riallineamento ricrea l'entita' dal record, del tipo giusto
     * (design exoframe pesante §2.7, §6): cosi' si sostituisce anche un'entita' di un jar piu' vecchio, del tipo di
     * oggi su un record del pesante.
     */
    private boolean alignToRecord(ServerLevel level) {
        Optional<PlacedFrame> placed = Compat.frameState().placed(level.getServer(), frameId());
        if (placed.isEmpty() || !placed.get().dimension().equals(level.dimension())
                || getType() != ModEntities.type(placed.get().state().build()).get()) {
            discard();
            return false;
        }
        PlacedFrame frame = placed.get();
        Vec3 spot = frame.position();
        if (!position().equals(spot) || getYRot() != frame.yaw()) {
            moveTo(spot.x, spot.y, spot.z, frame.yaw(), 0f);
        }
        setSummary(SuitSummary.of(frame.state(), RedstoneExoframes.rules()));
        return true;
    }

    /**
     * Il clic destro di un giocatore, con il punto colpito relativo ai piedi dell'entita' (cosi' lo calcola e lo manda
     * il client sulle due versioni del gioco). Sul server lo gestisce {@link FrameInteractions#onInteract}; sul client
     * si da' solo il risultato, senza toccare nulla: se consuma, il gioco non passa all'altra mano ne' all'uso
     * dell'oggetto.
     */
    @Override
    public InteractionResult interactAt(Player player, Vec3 hit, InteractionHand hand) {
        if (!level().isClientSide() && player instanceof ServerPlayer serverPlayer) {
            return FrameInteractions.onInteract(serverPlayer, this, hit, hand);
        }
        return FrameInteractions.clientResult(player, hand);
    }

    @Override
    public void move(MoverType type, Vec3 movement) {
        // immobile: la posizione la decide il registro
    }

    @Override
    public boolean isNoGravity() {
        return true;
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    /** Nessun danno, da nessuna fonte (giocatori in creativa compresi): il telaio si toglie solo dal registro. */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }

    @Override
    protected boolean ignoresExplosions() {
        return true;
    }

    /**
     * Nessun portale la porta via: la copia arrivata dall'altra parte si eliminerebbe (il record e' di qui) e il
     * riallineamento la ricreerebbe qui, a ogni giro caricando o generando l'altra parte.
     */
    @Override
    protected boolean usesPortals() {
        return false;
    }

    /**
     * Il riquadro di culling: quello dell'entita' allargato in orizzontale, per lato, del margine del telaio piazzato
     * della sua corporatura ({@link FrameBuild#placedCullingMargin()}: 1,0 per il telaio di oggi, 1,3 per il pesante),
     * per le braccia della tuta e i pezzi (design exoframe pesante §3.3); e di {@link FrameBuild#openingMargin()}
     * finche' il comando di prova lo tiene aperto, perche' da solo un telaio piazzato non si apre (design M4 §23.4).
     */
    @Override
    public AABB getBoundingBoxForCulling() {
        double margin = build().placedCullingMargin();
        if (DebugOpening.pose(this, build(), 0f).isPresent()) {
            margin += build().openingMargin();
        }
        return getBoundingBox().inflate(margin, 0.0, margin);
    }

    /**
     * Nel tag non c'e' nulla di proprio: il contenuto sta nel registro, l'identita' e' l'UUID vanilla, che qui il gioco
     * ha gia' letto. Con quella si prende subito dal record piazzato, se c'e', il riassunto visivo (design exoframe
     * pesante §12.14): il gioco puo' mandare l'entita' a un client prima del suo primo tick, che in un chunk visto da
     * lontano non arriva finche' un giocatore non si avvicina. Solo sul thread del server: le strutture creano entita'
     * anche dai thread che generano il mondo, e li' il registro non si legge.
     */
    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (level() instanceof ServerLevel serverLevel && serverLevel.getServer().isSameThread()) {
            Compat.frameState().placed(serverLevel.getServer(), frameId())
                    .ifPresent(frame -> setSummary(SuitSummary.of(frame.state(), RedstoneExoframes.rules())));
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        // nulla di proprio: il contenuto sta nel registro, l'identita' e' l'UUID vanilla
    }

    /**
     * Un tag del riassunto e il riassunto letto da quel tag. Il tag si confronta per identita': i dati sincronizzati
     * lo sostituiscono a ogni cambio e nessuno lo modifica sul posto ({@link #setSummary} ne scrive uno nuovo).
     */
    private record ParsedSummary(CompoundTag tag, SuitSummary summary) {
    }
}
