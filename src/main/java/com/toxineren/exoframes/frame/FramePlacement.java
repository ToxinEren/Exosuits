package com.toxineren.exoframes.frame;

import com.toxineren.exoframes.RedstoneExoframes;
import com.toxineren.exoframes.compat.Compat;
import com.toxineren.exoframes.compat.PlacedFrame;
import com.toxineren.exoframes.compat.SuitSummary;
import com.toxineren.exoframes.content.ModEntities;
import com.toxineren.exoframes.core.frame.FrameBuild;
import com.toxineren.exoframes.core.frame.FrameState;
import com.toxineren.exoframes.entity.ExoframeEntity;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Piazzamento di un telaio nel mondo (design, par. 4.5 e 5.4): prima il record nel registro, poi l'entita' che ne e' la
 * vista, con lo stesso UUID. Solo sul server, sul thread di gioco. Chi piazza su richiesta di un giocatore (l'oggetto,
 * il comando di debug) passa prima il punto da {@link #groundBelow}: un telaio nasce appoggiato al suolo.
 */
public final class FramePlacement {
    /**
     * Da quanti blocchi sotto un riquadro il gioco comincia a cercare le entita' che lo toccano
     * ({@code EntitySectionStorage.forEachAccessibleNonEmptySection}, su 1.20.1 e 1.21.1).
     */
    private static final double GAME_SEARCH_DEPTH = 4.0;

    /**
     * Di quanto {@link #framesTouching} allarga in basso il riquadro cercato: l'altezza in piedi del telaio piu' alto,
     * 4,95 con il pesante, meno {@link #GAME_SEARCH_DEPTH}, cioe' 0,95; mai meno di zero.
     */
    private static final double EXTRA_SEARCH_DEPTH = Math.max(0.0, Arrays.stream(FrameBuild.values())
            .mapToDouble(FrameBuild::standingHeight).max().orElseThrow() - GAME_SEARCH_DEPTH);

    private FramePlacement() {
    }

    /**
     * Piazza un telaio con lo stato dato (che da qui appartiene al registro) con i piedi in {@code feet} e
     * l'orientamento {@code yaw} in gradi; non cerca il suolo. Rifiuta, senza creare nulla, se il riquadro in piedi
     * della corporatura dello stato ({@code SuitSize.standingBox(state.build(), feet)}: 0,8 x 2,97 il telaio di oggi,
     * 0,8 x 4,95 il pesante, design exoframe pesante §3.3) li' urta blocchi ({@code level.noCollision}) o il riquadro
     * di un altro telaio (due telai nello stesso punto non si distinguerebbero con un clic), se il punto sta fuori dal
     * bordo del mondo ({@link #insideBorder}: li' il gioco non lascia cliccare il telaio) e se il dato salvato e' in
     * sola lettura. Giocatori e creature nel riquadro non contano. Un piazzamento riuscito suona
     * {@link FrameSounds.Sound#PLACE} nel punto (design §12.13); {@link #spawnView} da solo non suona, perche' lo
     * usano anche l'uscita e il riallineamento.
     *
     * @return l'entita' del telaio piazzato, o vuoto se rifiutato
     */
    public static Optional<ExoframeEntity> place(ServerLevel level, FrameState state, Vec3 feet, float yaw) {
        Objects.requireNonNull(level, "level must not be null");
        Objects.requireNonNull(state, "state must not be null");
        Objects.requireNonNull(feet, "feet must not be null");
        AABB box = SuitSize.standingBox(state.build(), feet);
        if (!insideBorder(level, feet) || !level.noCollision(box) || !framesTouching(level, box).isEmpty()) {
            return Optional.empty();
        }
        UUID frameId = Compat.frameState().place(level, state, feet, yaw);
        if (frameId == null) {
            return Optional.empty(); // dato in sola lettura: nessun record, quindi nessuna entita'
        }
        PlacedFrame frame = Compat.frameState().placed(level.getServer(), frameId)
                .orElseThrow(() -> new IllegalStateException("placed frame " + frameId + " not found after place"));
        ExoframeEntity entity = spawnView(level, frame);
        FrameSounds.play(level, feet, FrameSounds.Sound.PLACE);
        return Optional.of(entity);
    }

    /**
     * I telai con un'entita' il cui riquadro interseca {@code box} (toccarsi su una faccia non conta), anche quelli che
     * la ricerca del gioco non vede (design exoframe pesante §12.12). Il gioco tiene ogni entita' nella sezione, alta
     * 16 blocchi, dei suoi piedi, e per un riquadro guarda solo dalla sezione che sta quattro blocchi sotto di lui in
     * su: un pesante, alto 4,95, puo' toccare il riquadro con i piedi ancora piu' in basso, in una sezione che il gioco
     * non guarda, e un telaio, o il passo fuori di un giocatore, finirebbe dentro la sua testa. Percio' il riquadro
     * cercato si allarga in basso di {@link #EXTRA_SEARCH_DEPTH}, e dei telai trovati restano solo quelli che
     * intersecano il riquadro di partenza. La usano {@link #place}, {@link FrameEntry#exit} e il suo passo fuori.
     */
    static List<ExoframeEntity> framesTouching(ServerLevel level, AABB box) {
        return level.getEntitiesOfClass(ExoframeEntity.class, box.expandTowards(0.0, -EXTRA_SEARCH_DEPTH, 0.0),
                frame -> frame.getBoundingBox().intersects(box));
    }

    /**
     * Vero se un telaio con i piedi in {@code feet} sta dentro il bordo del mondo del livello: il blocco dei piedi,
     * quello che il gioco guarda prima di lasciar cliccare un'entita' ({@code ServerGamePacketListenerImpl
     * .handleInteract} confronta il bordo con {@code blockPosition()}, su 1.20.1 e 1.21.1).
     */
    public static boolean insideBorder(ServerLevel level, Vec3 feet) {
        return level.getWorldBorder().isWithinBounds(BlockPos.containing(feet));
    }

    /**
     * Il primo appoggio sotto {@code from}: la posizione dei piedi a cui arriva il riquadro della tuta in piedi
     * lasciato cadere dritto da {@code from} finche' non posa su una forma di collisione di un blocco (lastre,
     * tappeti e staccionate con la loro forma vera; i fluidi non sono suolo, quindi si arriva sul fondo di un lago);
     * {@code from} stesso se ci posa gia'. Mai piu' in alto di {@code from}, mai di lato. Le forme che il riquadro
     * urta gia' in {@code from} non fanno da suolo (come nel movimento vanilla): il riquadro le attraversa e si
     * appoggia al suolo sotto di loro.
     *
     * @return vuoto se il riquadro arriva al fondo del mondo senza appoggiarsi (anche in colonne senza chunk caricati)
     */
    public static Optional<Vec3> groundBelow(ServerLevel level, Vec3 from) {
        Objects.requireNonNull(level, "level must not be null");
        Objects.requireNonNull(from, "from must not be null");
        double depth = from.y - level.getMinBuildHeight();
        if (depth <= 0) {
            return Optional.empty();
        }
        AABB box = SuitSize.standingBox(from);
        Iterable<VoxelShape> below = level.getBlockCollisions(null, box.expandTowards(0, -depth, 0));
        double drop = Shapes.collide(Direction.Axis.Y, box, below, -depth);
        if (drop <= -depth) {
            return Optional.empty();
        }
        return Optional.of(new Vec3(from.x, from.y + drop, from.z));
    }

    /**
     * Crea e aggiunge al livello l'entita' di un record piazzato che esiste gia': del tipo della corporatura del record
     * ({@link ModEntities#type}, design exoframe pesante §2.2), con il suo UUID, nel suo punto, con il suo orientamento
     * e con il riassunto del suo stato, giusta fin dal primo pacchetto ai client.
     *
     * @throws IllegalArgumentException se il record e' piazzato in un'altra dimensione
     */
    public static ExoframeEntity spawnView(ServerLevel level, PlacedFrame frame) {
        Objects.requireNonNull(level, "level must not be null");
        Objects.requireNonNull(frame, "frame must not be null");
        if (!frame.dimension().equals(level.dimension())) {
            throw new IllegalArgumentException("frame " + frame.frameId() + " is placed in " + frame.dimension()
                    + ", not in " + level.dimension());
        }
        ExoframeEntity entity = new ExoframeEntity(ModEntities.type(frame.state().build()).get(), level);
        entity.setUUID(frame.frameId());
        Vec3 spot = frame.position();
        entity.moveTo(spot.x, spot.y, spot.z, frame.yaw(), 0f);
        entity.setSummary(SuitSummary.of(frame.state(), RedstoneExoframes.rules()));
        level.addFreshEntity(entity);
        return entity;
    }

    /**
     * Rifa' il riassunto visivo dell'entita' di un telaio piazzato dallo stato del suo record, dopo un cambio (le mani,
     * la stazione): se il record e' piazzato e il livello ha la sua entita' ({@code getEntity} con l'identita' del
     * telaio). Altrimenti non fa nulla: un'entita' che non e' caricata prende il riassunto dal record quando si rilegge
     * dal disco, prima di ogni tick (design exoframe pesante §12.14), e una che manca la ricrea il riallineamento con
     * il riassunto del record ({@link #spawnView}).
     */
    public static void refreshView(ServerLevel level, UUID frameId) {
        Objects.requireNonNull(level, "level must not be null");
        Objects.requireNonNull(frameId, "frameId must not be null");
        Optional<PlacedFrame> frame = Compat.frameState().placed(level.getServer(), frameId);
        if (frame.isPresent() && level.getEntity(frameId) instanceof ExoframeEntity entity) {
            entity.setSummary(SuitSummary.of(frame.get().state(), RedstoneExoframes.rules()));
        }
    }

    /**
     * Vero se il chunk di {@code at} ha le entita' caricate ed e' un chunk pieno, senza caricare ne' generare nulla:
     * solo allora {@code getEntity} vede le entita' del chunk, e un'entita' che c'e' non sembra mancare. Lo chiedono
     * l'uscita dal telaio (l'entita' nasce subito solo qui; altrove basta il record, e l'entita' la crea il
     * riallineamento quando il chunk si carica) e il riallineamento stesso.
     */
    static boolean entitiesLoadedAt(ServerLevel level, Vec3 at) {
        ChunkPos chunk = new ChunkPos(BlockPos.containing(at));
        return level.areEntitiesLoaded(chunk.toLong()) && level.getChunkSource().hasChunk(chunk.x, chunk.z);
    }
}
