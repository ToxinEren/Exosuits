package com.toxineren.exoframes.frame;

import com.toxineren.exoframes.RedstoneExoframes;
import com.toxineren.exoframes.compat.Compat;
import com.toxineren.exoframes.compat.FrameStateAccess;
import com.toxineren.exoframes.compat.PlacedFrame;
import com.toxineren.exoframes.compat.StowedStack;
import com.toxineren.exoframes.content.CellItem;
import com.toxineren.exoframes.content.ExoframeItem;
import com.toxineren.exoframes.content.ModuleItem;
import com.toxineren.exoframes.content.PieceItem;
import com.toxineren.exoframes.content.PieceKind;
import com.toxineren.exoframes.content.RepairKitItem;
import com.toxineren.exoframes.core.armor.Piece;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.frame.ClickZones;
import com.toxineren.exoframes.core.frame.FrameState;
import com.toxineren.exoframes.core.module.ModuleType;
import com.toxineren.exoframes.entity.ExoframeEntity;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/**
 * Le mani su un telaio piazzato (design §5.4): montare pezzi e cella (o scambiare la cella, §12.10), smontarli,
 * raccogliere il telaio vuoto, ripararlo con il kit da campo (design M4 §5.8). Nessuna interfaccia grafica: decide la
 * mano principale e il punto cliccato; la seconda mano conta solo per il kit, quando la principale non fa nulla (design
 * M4 §19.4, scelta 12). Montare e smontare seguono la regola che anche la stazione di manutenzione usa,
 * {@link FrameFitting} (design M4 §5.7): qui si sceglie solo lo slot dal punto cliccato; il kit segue la sua, in
 * {@link RepairKitItem#usePlaced}. I moduli a mano non si montano: con uno in mano il clic dice che si fa alla stazione
 * (design moduli §6). Il registro e' la verita' (§4.5): ogni cambio passa da
 * {@link FrameStateAccess#updatePlaced} o {@link FrameStateAccess#removePlaced}, e cio' che lascia la mano o arriva al
 * giocatore dipende dal loro esito; tutto quello che lo stato potrebbe rifiutare si controlla prima, cosi' nessuna
 * eccezione lascia il record cambiato a meta'. Solo un cambio riuscito suona (design §12.13): montare un pezzo o la
 * cella, o scambiare la cella, {@link FrameSounds.Sound#MOUNT}, smontarli o ritirare l'armatura stivata
 * {@link FrameSounds.Sound#UNMOUNT}, ripararlo con il kit {@link FrameSounds.Sound#KIT}; un rifiuto e la raccolta del
 * telaio vuoto non suonano.
 * <p>
 * Lati e zone sono quelli del telaio ({@link ClickZones}): con yaw 0 guarda a sud (+Z) e ha la destra verso -X, come un
 * giocatore vanilla (il renderer gira il modello come {@code LivingEntityRenderer}, e il pezzo del braccio destro sta
 * sull'osso del braccio destro). Le fasce d'altezza sono quelle della sua corporatura (design exoframe pesante §12.6):
 * nel telaio di oggi gambe sotto 1,1 dai piedi, busto e braccia fino a 2,2, testa da li' in su; nel pesante gambe sotto
 * 2,1, busto e braccia fino a 4,2, testa da li' in su, e l'elmo si toglie anche dalla fascia di mezzo, dopo il busto e
 * le braccia.
 */
public final class FrameInteractions {
    /** Messaggio sulla barra delle azioni a chi non puo' toccare il telaio. */
    public static final String LOCKED = "message." + RedstoneExoframes.MOD_ID + ".locked";
    /**
     * Messaggio sulla barra delle azioni quando lo slot del pezzo e' gia' occupato; la stazione di manutenzione lo
     * mette nella sua risposta (design M4 §19.3).
     */
    public static final String SLOT_TAKEN = "message." + RedstoneExoframes.MOD_ID + ".slot_taken";
    /** Messaggio sulla barra delle azioni al clic con un modulo in mano: dove si monta (design moduli §6). */
    public static final String MODULE_AT_STATION = "message." + RedstoneExoframes.MOD_ID + ".module_at_station";

    /** Che cosa chiede la mano del clic. */
    private enum Action {
        /**
         * Nulla: un altro oggetto, la seconda mano senza il kit o con una mano principale che fa gia' qualcosa, uno
         * spettatore o un giocatore morto.
         */
        NONE,
        MOUNT_PIECE,
        /** Un modulo: a mano non si monta, e il messaggio {@link #MODULE_AT_STATION} dice dove. */
        MODULE,
        INSERT_CELL,
        /** Mano vuota, in piedi: entrare nel telaio. */
        ENTER,
        /** Mano vuota, accovacciati: smontare. */
        UNMOUNT,
        /** Il kit da campo nella mano principale, o nella seconda quando la principale non fa nulla: riparare. */
        REPAIR_KIT
    }

    private FrameInteractions() {
    }

    /**
     * Il clic destro di un giocatore sul telaio, sul server; {@code hit} e' relativo ai piedi dell'entita'. Regole, in
     * ordine: senza permesso ({@link FramePermissions#canUse}) solo il messaggio {@link #LOCKED}; il kit da campo in
     * mano ripara il pezzo messo peggio ({@link RepairKitItem#usePlaced}, design M4 §5.8), anche con la tuta addosso;
     * un pezzo in mano si monta; un modulo no, e il messaggio {@link #MODULE_AT_STATION} dice dove (design moduli §6);
     * una cella in mano si inserisce, o si scambia con quella montata (design §12.10); mano vuota in piedi: si entra
     * ({@link FrameEntry#enter}); mano vuota accovacciati: si smonta. La seconda mano agisce solo con il kit, e solo
     * quando la principale non fa nulla (un'arma, un blocco: design M4 §19.4, scelta 12): con un pezzo, un modulo, una
     * cella o la mano vuota nella principale vince la principale. La seconda mano negli altri casi, uno spettatore, un
     * giocatore morto (un pacchetto arrivato dopo la morte: cio' che si smonta finirebbe in un inventario che il gioco
     * butta), un altro oggetto in mano o un telaio senza record passano senza effetto.
     */
    public static InteractionResult onInteract(ServerPlayer player, ExoframeEntity frame, Vec3 hit,
            InteractionHand hand) {
        Objects.requireNonNull(player, "player must not be null");
        Objects.requireNonNull(frame, "frame must not be null");
        Objects.requireNonNull(hit, "hit must not be null");
        Objects.requireNonNull(hand, "hand must not be null");
        Action action = action(player, hand);
        if (action == Action.NONE) {
            return InteractionResult.PASS;
        }
        MinecraftServer server = player.getServer();
        Optional<PlacedFrame> placed = Compat.frameState().placed(server, frame.frameId());
        if (placed.isEmpty()) {
            return InteractionResult.PASS;
        }
        PlacedFrame record = placed.get();
        if (!FramePermissions.canUse(player, record.state())) {
            tell(player, LOCKED);
            return InteractionResult.CONSUME;
        }
        double right = ClickZones.rightOf(frame.getYRot(), hit.x, hit.z);
        return switch (action) {
            case REPAIR_KIT -> RepairKitItem.usePlaced(player, record, hand);
            case MOUNT_PIECE -> mountPiece(player, record, ClickZones.onRightSide(right));
            case MODULE -> {
                tell(player, MODULE_AT_STATION);
                yield InteractionResult.CONSUME;
            }
            case INSERT_CELL -> insertCell(player, record);
            case ENTER -> enter(player, frame, record);
            case UNMOUNT -> unmount(player, frame, record, hit.y, right);
            case NONE -> InteractionResult.PASS;
        };
    }

    /**
     * Il risultato del clic sul client, che non tocca nessuno stato: dice solo se il server fara' qualcosa con
     * quello che c'e' in mano, cosi' il gioco non passa all'altra mano ne' all'uso dell'oggetto. Con il kit da
     * campo e' {@code SUCCESS} anche durante la sua attesa, quando il server non fara' nulla: cosi' il client non cade
     * sull'uso dell'oggetto, ne' del kit ne' di quello dell'altra mano (design M4 §19.4, scelte 12 e 13). Il solo clic
     * d'ingresso e' {@code CONSUME}: consuma come {@code SUCCESS}, ma il gioco non muove il braccio, e la tuta non
     * compare con il braccio alzato (design M4 §23.3).
     */
    public static InteractionResult clientResult(Player player, InteractionHand hand) {
        return switch (action(player, hand)) {
            case NONE -> InteractionResult.PASS;
            case ENTER -> InteractionResult.CONSUME;
            case MOUNT_PIECE, MODULE, INSERT_CELL, UNMOUNT, REPAIR_KIT -> InteractionResult.SUCCESS;
        };
    }

    /**
     * Che cosa chiede la mano del clic: la principale secondo cio' che tiene ({@link #mainHandAction}); la seconda
     * solo il kit, quando la principale non fa nulla (design M4 §19.4, scelta 12). L'attesa del kit non conta qui: la
     * guarda {@link RepairKitItem#usePlaced}.
     */
    private static Action action(Player player, InteractionHand hand) {
        if (player.isSpectator() || !player.isAlive()) {
            return Action.NONE;
        }
        Action main = mainHandAction(player);
        if (hand == InteractionHand.MAIN_HAND) {
            return main;
        }
        return main == Action.NONE && player.getOffhandItem().getItem() instanceof RepairKitItem ? Action.REPAIR_KIT
                : Action.NONE;
    }

    /** Che cosa chiede la mano principale, da cio' che tiene. */
    private static Action mainHandAction(Player player) {
        ItemStack held = player.getMainHandItem();
        if (held.getItem() instanceof RepairKitItem) {
            return Action.REPAIR_KIT;
        }
        if (held.getItem() instanceof PieceItem) {
            return Action.MOUNT_PIECE;
        }
        if (held.getItem() instanceof ModuleItem) {
            return Action.MODULE;
        }
        if (held.getItem() instanceof CellItem) {
            return Action.INSERT_CELL;
        }
        if (held.isEmpty()) {
            return player.isShiftKeyDown() ? Action.UNMOUNT : Action.ENTER;
        }
        return Action.NONE;
    }

    /**
     * Monta il pezzo in mano nello slot del suo tipo ({@link FrameFitting#mountPiece}); braccia e gambe sul lato
     * cliccato se e' libero, altrimenti sull'altro; con tutti e due occupati lo slot del lato cliccato, e il messaggio
     * {@link #SLOT_TAKEN} dice che e' occupato ({@link #result}). Un oggetto lascia la mano (non in creativa) solo se
     * il registro ha preso il pezzo.
     */
    private static InteractionResult mountPiece(ServerPlayer player, PlacedFrame record, boolean rightSide) {
        ItemStack held = player.getMainHandItem();
        List<PieceSlot> order = clickedSideFirst(((PieceItem) held.getItem()).kind(), rightSide);
        PieceSlot slot = order.get(0);
        for (PieceSlot candidate : order) {
            if (!record.state().pieces().containsKey(candidate)) {
                slot = candidate;
                break;
            }
        }
        return result(player, FrameFitting.mountPiece(player, record, held, slot));
    }

    /** Le posizioni di un tipo di pezzo, quella del lato cliccato per prima. */
    private static List<PieceSlot> clickedSideFirst(PieceKind kind, boolean rightSide) {
        return switch (kind) {
            case ARM -> rightSide ? List.of(PieceSlot.RIGHT_ARM, PieceSlot.LEFT_ARM)
                    : List.of(PieceSlot.LEFT_ARM, PieceSlot.RIGHT_ARM);
            case LEG -> rightSide ? List.of(PieceSlot.RIGHT_LEG, PieceSlot.LEFT_LEG)
                    : List.of(PieceSlot.LEFT_LEG, PieceSlot.RIGHT_LEG);
            case HELMET, TORSO -> kind.slots();
        };
    }

    /**
     * Inserisce la cella in mano; se il telaio ne ha gia' una, le due si scambiano (design §12.10): la cella in mano si
     * consuma (non in creativa, convenzione della 3b) e la vecchia, se c'era, va al giocatore
     * ({@link FrameFitting#insertCell}).
     */
    private static InteractionResult insertCell(ServerPlayer player, PlacedFrame record) {
        return result(player, FrameFitting.insertCell(player, record, player.getMainHandItem()));
    }

    /**
     * Mano vuota, in piedi: il giocatore entra nel telaio ({@link FrameEntry#enter}). Che entri o che sia rifiutato, il
     * clic si consuma e non muove il braccio, come sul client ({@link #clientResult}): con {@code SUCCESS} il server
     * lo muoverebbe per chi guarda.
     */
    private static InteractionResult enter(ServerPlayer player, ExoframeEntity frame, PlacedFrame record) {
        FrameEntry.enter(player, frame);
        return InteractionResult.CONSUME;
    }

    /**
     * Mano vuota, accovacciati, in quest'ordine: l'armatura stivata che si legge, tutta; altrimenti il pezzo della
     * parte cliccata o, se lo slot e' vuoto, quello piu' vicino della stessa fascia; con la fascia vuota la cella;
     * senza cella, con il telaio del tutto vuoto, il telaio stesso torna oggetto, se il registro lo toglie: l'oggetto
     * di {@link ExoframeItem#pickedUp}, fatto con lo stato letto prima di toglierlo (lo sblocco, il rinforzo e, se a
     * raccoglierlo non e' il proprietario, il proprietario). Se invece restano pezzi in altre fasce, chi ha gli occhi
     * nel riquadro del telaio ({@link FrameEntry#eyesInside}, design exoframe pesante §12.14) toglie il primo: puo'
     * essere chiuso in un pozzo con un altro telaio addosso, dove la mira prende solo questo e la fascia delle gambe e'
     * troppo in basso, e finche' non lo ha raccolto non esce. Per chi sta fuori nulla.
     * <p>
     * Per la stessa ragione a chi sta dentro la mano resta vuota ({@link Handouts.Room#NOT_THE_HAND}): l'armatura, il
     * pezzo e la cella vanno negli altri posti liberi o, se non ce ne sono, a terra ai suoi piedi, da dove il gioco
     * non li raccoglie per dieci secondi, e il clic dopo smonta ancora. Solo il telaio, che e' l'ultimo, puo' finirgli
     * in mano. Per chi sta fuori la mano fa ancora da ultimo posto.
     */
    private static InteractionResult unmount(ServerPlayer player, ExoframeEntity frame, PlacedFrame record,
            double height, double right) {
        MinecraftServer server = player.getServer();
        FrameStateAccess frames = Compat.frameState();
        FrameState state = record.state();
        boolean inside = FrameEntry.eyesInside(player, state.build(), record.position());
        Handouts.Room room = inside ? Handouts.Room.NOT_THE_HAND : Handouts.Room.ANY_SLOT;
        if (record.hasStowed()) {
            List<StowedStack> stowed = frames.takeStowedOfPlaced(server, record.frameId());
            if (stowed.isEmpty()) {
                return InteractionResult.CONSUME;
            }
            for (StowedStack entry : stowed) {
                Handouts.give(player, entry.stack(), room);
            }
            play(player, frame, FrameSounds.Sound.UNMOUNT);
            return InteractionResult.SUCCESS;
        }
        for (PieceSlot slot : ClickZones.bandNearestFirst(state.build(), height, right)) {
            if (state.pieces().containsKey(slot)) {
                return result(player, FrameFitting.unmountPiece(player, record, slot, room));
            }
        }
        if (state.cell() != null) {
            return result(player, FrameFitting.removeCell(player, record, room));
        }
        if (state.pieces().isEmpty()) {
            ItemStack item = ExoframeItem.pickedUp(state, player.getUUID());
            if (!frames.removePlaced(server, record.frameId())) {
                return InteractionResult.CONSUME;
            }
            frame.discard();
            FrameLog.event(record.frameId(), "picked up", player, player.serverLevel(), record.position());
            Handouts.give(player, item);
            return InteractionResult.SUCCESS;
        }
        if (inside) {
            return result(player, FrameFitting.unmountPiece(player, record, state.pieces().keySet().iterator().next(),
                    room));
        }
        return InteractionResult.CONSUME;
    }

    /**
     * L'oggetto del pezzo montato nello slot, con la sua durabilita' e i moduli e l'aspetto dello slot; lo stato non
     * cambia (chi smonta toglie poi il pezzo dal registro, e solo dopo consegna l'oggetto).
     *
     * @throws IllegalArgumentException se lo slot e' vuoto o per il livello del pezzo non c'e' un oggetto
     */
    public static ItemStack pieceStack(FrameState state, PieceSlot slot) {
        Piece piece = state.pieces().get(slot);
        if (piece == null) {
            throw new IllegalArgumentException("no piece mounted in " + slot);
        }
        List<ModuleType> modules = List.copyOf(state.modules().getOrDefault(slot, List.of()));
        return PieceItem.fromPiece(piece, modules, state.appearance(slot));
    }

    /**
     * Il clic consumato: {@code SUCCESS} se il cambio e' riuscito, {@code CONSUME} altrimenti; con lo slot occupato,
     * prima, il messaggio {@link #SLOT_TAKEN} sulla barra delle azioni (design M4 §19.3). Ogni esito ha la sua voce,
     * cosi' un esito nuovo di {@link FrameFitting} non diventa un rifiuto in silenzio.
     */
    private static InteractionResult result(ServerPlayer player, FrameFitting.Result result) {
        return switch (result) {
            case DONE -> InteractionResult.SUCCESS;
            case REFUSED, FAILED -> InteractionResult.CONSUME;
            case SLOT_TAKEN -> {
                tell(player, SLOT_TAKEN);
                yield InteractionResult.CONSUME;
            }
        };
    }

    /** Il suono dell'armatura stivata ritirata, nel punto dell'entita' del telaio (design §12.13). */
    private static void play(ServerPlayer player, ExoframeEntity frame, FrameSounds.Sound sound) {
        FrameSounds.play(player.serverLevel(), frame.position(), sound);
    }

    /** Il messaggio con la chiave data sulla barra delle azioni del giocatore. */
    static void tell(ServerPlayer player, String key) {
        player.displayClientMessage(Component.translatable(key), true);
    }
}
