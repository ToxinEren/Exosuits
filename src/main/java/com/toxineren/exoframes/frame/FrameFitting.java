package com.toxineren.exoframes.frame;

import com.toxineren.exoframes.RedstoneExoframes;
import com.toxineren.exoframes.compat.Compat;
import com.toxineren.exoframes.compat.FrameStateAccess;
import com.toxineren.exoframes.compat.ItemDataAccess.PieceData;
import com.toxineren.exoframes.compat.PlacedFrame;
import com.toxineren.exoframes.content.CellItem;
import com.toxineren.exoframes.content.ModItems;
import com.toxineren.exoframes.content.ModuleItem;
import com.toxineren.exoframes.content.PieceItem;
import com.toxineren.exoframes.core.armor.Appearance;
import com.toxineren.exoframes.core.armor.Piece;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.energy.EnergyCell;
import com.toxineren.exoframes.core.frame.FrameState;
import com.toxineren.exoframes.core.module.ModuleInstaller;
import com.toxineren.exoframes.core.module.ModuleType;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * Montare e smontare pezzi, cella e moduli su un telaio piazzato (design M4 §5.7, e M3 §5.4 per le regole; i moduli,
 * design moduli §7.3): la regola in comune fra le mani ({@link FrameInteractions}) e la stazione di manutenzione
 * ({@code StationActions}), una regola sola con due ingressi; i moduli li monta e li toglie solo la stazione (§6). Chi
 * chiama ha gia' scelto lo slot, controllato che il giocatore possa usare il telaio ({@link FramePermissions#canUse}) e
 * letto il telaio dal registro nella stessa chiamata (design M4 §15): le guardie si fidano di quell'istantanea, quindi
 * nessuno tiene un {@link PlacedFrame} in memoria fra due chiamate. Al giocatore qui non si scrive nulla: lo slot
 * occupato ({@link Result#SLOT_TAKEN}), o perche' un modulo li' non va, lo dice chi chiama, le mani sulla barra delle
 * azioni e la stazione nella sua risposta (design M4 §19.3).
 * <p>
 * Il registro e' la verita' (design §4.5): ogni metodo controlla prima tutto cio' che lo stato potrebbe rifiutare e
 * costruisce prima l'oggetto da consegnare, poi fa un solo {@link FrameStateAccess#updatePlaced} con tutto il cambio,
 * e solo se e' riuscito consegna o consuma, rifa' il riassunto dell'entita' del telaio
 * ({@link FramePlacement#refreshView}) e suona nel punto del telaio: {@link FrameSounds.Sound#MOUNT} per montare,
 * {@link FrameSounds.Sound#UNMOUNT} per smontare. Cio' che si consegna va con {@link Handouts#give}: nell'inventario, e
 * cio' che non entra cade fermo ai piedi del giocatore. Lo stack di cui si monta un pezzo, una cella o un modulo cala
 * di uno, salvo la capacita' {@code instabuild} (la creativa: la convenzione della parte 3b); nient'altro tocca lo
 * stack.
 */
public final class FrameFitting {
    /** L'esito di un cambio. */
    public enum Result {
        /** Il registro ha preso il cambio: il giocatore ha avuto o dato cio' che doveva. */
        DONE,
        /**
         * Nulla da fare: lo slot e' vuoto, lo stack non va, il pezzo o il modulo non ha un oggetto. Nulla e' cambiato.
         */
        REFUSED,
        /**
         * Lo slot del pezzo e' occupato (nessuno scambio: si smonta prima). Nulla e' cambiato e nulla si dice: lo dice
         * chi chiama (design M4 §19.3).
         */
        SLOT_TAKEN,
        /** Il registro ha rifiutato la scrittura (in sola lettura): nulla e' cambiato, nulla preso e nulla dato. */
        FAILED
    }

    private FrameFitting() {
    }

    /**
     * Monta nello slot il pezzo dello stack: lo stack deve essere un oggetto pezzo del tipo dello slot, altrimenti
     * {@link Result#REFUSED}; con lo slot occupato {@link Result#SLOT_TAKEN} (nessuno scambio: si smonta prima).
     * Nessuno dei due dice nulla. Il pezzo viene da {@link PieceItem#toPiece}, moduli e aspetto dai dati dello stack,
     * come a mano.
     *
     * @param frame il telaio, letto dal registro nella stessa chiamata (design M4 §15)
     */
    public static Result mountPiece(ServerPlayer player, PlacedFrame frame, ItemStack stack, PieceSlot slot) {
        Objects.requireNonNull(player, "player must not be null");
        Objects.requireNonNull(frame, "frame must not be null");
        Objects.requireNonNull(stack, "stack must not be null");
        Objects.requireNonNull(slot, "slot must not be null");
        if (!(stack.getItem() instanceof PieceItem item) || !item.kind().slots().contains(slot)) {
            return Result.REFUSED;
        }
        if (frame.state().pieces().containsKey(slot)) {
            return Result.SLOT_TAKEN;
        }
        Piece piece = item.toPiece(stack, slot);
        Optional<PieceData> data = Compat.itemData().piece(stack);
        List<ModuleType> modules = data.map(PieceData::modules).orElse(List.of());
        Appearance appearance = data.map(PieceData::appearance).orElse(Appearance.DEFAULT);
        // Lo slot e' libero e i moduli letti dallo stack sono distinti e non null: mount, restoreModules e
        // setAppearance non rifiutano.
        boolean mounted = Compat.frameState().updatePlaced(player.getServer(), frame.frameId(), s -> {
            s.mount(piece);
            if (!modules.isEmpty()) {
                s.restoreModules(slot, modules);
            }
            s.setAppearance(slot, appearance);
        });
        if (!mounted) {
            return Result.FAILED;
        }
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        changed(player, frame, FrameSounds.Sound.MOUNT);
        return Result.DONE;
    }

    /**
     * Monta la cella dello stack, che deve essere un oggetto cella, altrimenti {@link Result#REFUSED}; se il telaio ne
     * ha gia' una, le due si scambiano nello stesso cambio (design M3 §12.10) e la vecchia va al giocatore, anche in
     * creativa. La capacita' e' quella della config ({@link CellItem#toCell}).
     *
     * @param frame il telaio, letto dal registro nella stessa chiamata (design M4 §15)
     */
    public static Result insertCell(ServerPlayer player, PlacedFrame frame, ItemStack stack) {
        Objects.requireNonNull(player, "player must not be null");
        Objects.requireNonNull(frame, "frame must not be null");
        Objects.requireNonNull(stack, "stack must not be null");
        if (!(stack.getItem() instanceof CellItem item)) {
            return Result.REFUSED;
        }
        EnergyCell incoming = item.toCell(stack);
        EnergyCell[] old = new EnergyCell[1];
        boolean inserted = Compat.frameState().updatePlaced(player.getServer(), frame.frameId(), s -> {
            old[0] = s.removeCell();
            s.insertCell(incoming);
        });
        if (!inserted) {
            return Result.FAILED;
        }
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        if (old[0] != null) {
            Handouts.give(player, CellItem.fromCell(old[0]));
        }
        changed(player, frame, FrameSounds.Sound.MOUNT);
        return Result.DONE;
    }

    /**
     * {@link #unmountPiece(ServerPlayer, PlacedFrame, PieceSlot, Handouts.Room)} con ogni slot libero, quello in mano
     * per ultimo: cosi' smonta la stazione.
     */
    public static Result unmountPiece(ServerPlayer player, PlacedFrame frame, PieceSlot slot) {
        return unmountPiece(player, frame, slot, Handouts.Room.ANY_SLOT);
    }

    /**
     * Smonta il pezzo dello slot e lo da' al giocatore come oggetto, con durata, moduli e aspetto dello slot
     * ({@link FrameInteractions#pieceStack}). Uno slot vuoto da' {@link Result#REFUSED}; un pezzo di un livello senza
     * oggetto resta montato, con un avviso nel log, e da' {@link Result#REFUSED}. Un modulo di un tipo senza oggetto
     * non ferma nulla: se ne va con il suo pezzo, nei dati dello stack, come gli altri (design moduli §6).
     *
     * @param frame il telaio, letto dal registro nella stessa chiamata (design M4 §15)
     * @param room gli slot liberi in cui il pezzo puo' andare
     */
    public static Result unmountPiece(ServerPlayer player, PlacedFrame frame, PieceSlot slot, Handouts.Room room) {
        Objects.requireNonNull(player, "player must not be null");
        Objects.requireNonNull(frame, "frame must not be null");
        Objects.requireNonNull(slot, "slot must not be null");
        Objects.requireNonNull(room, "room must not be null");
        FrameState state = frame.state();
        if (!state.pieces().containsKey(slot)) {
            return Result.REFUSED;
        }
        ItemStack stack;
        try {
            stack = FrameInteractions.pieceStack(state, slot);
        } catch (IllegalArgumentException e) {
            RedstoneExoframes.LOGGER.warn("Cannot unmount {} from frame {}: {}", slot, frame.frameId(),
                    e.getMessage());
            return Result.REFUSED;
        }
        if (!Compat.frameState().updatePlaced(player.getServer(), frame.frameId(), s -> s.unmount(slot))) {
            return Result.FAILED;
        }
        Handouts.give(player, stack, room);
        changed(player, frame, FrameSounds.Sound.UNMOUNT);
        return Result.DONE;
    }

    /**
     * {@link #removeCell(ServerPlayer, PlacedFrame, Handouts.Room)} con ogni slot libero, quello in mano per ultimo:
     * cosi' smonta la stazione.
     */
    public static Result removeCell(ServerPlayer player, PlacedFrame frame) {
        return removeCell(player, frame, Handouts.Room.ANY_SLOT);
    }

    /**
     * Smonta la cella e la da' al giocatore con la sua carica; senza cella {@link Result#REFUSED}.
     *
     * @param frame il telaio, letto dal registro nella stessa chiamata (design M4 §15)
     * @param room gli slot liberi in cui la cella puo' andare
     */
    public static Result removeCell(ServerPlayer player, PlacedFrame frame, Handouts.Room room) {
        Objects.requireNonNull(player, "player must not be null");
        Objects.requireNonNull(frame, "frame must not be null");
        Objects.requireNonNull(room, "room must not be null");
        EnergyCell cell = frame.state().cell();
        if (cell == null) {
            return Result.REFUSED;
        }
        ItemStack stack = CellItem.fromCell(cell);
        if (!Compat.frameState().updatePlaced(player.getServer(), frame.frameId(), FrameState::removeCell)) {
            return Result.FAILED;
        }
        Handouts.give(player, stack, room);
        changed(player, frame, FrameSounds.Sound.UNMOUNT);
        return Result.DONE;
    }

    /**
     * Monta sul pezzo dello slot un modulo dello stack, dopo quelli che ci sono gia' (design moduli §7.3). Lo stack
     * deve essere un oggetto modulo, nello slot ci deve essere un pezzo e il modulo ci deve andare
     * ({@link FrameState#canInstallModule}), altrimenti {@link Result#REFUSED}.
     *
     * @param frame il telaio, letto dal registro nella stessa chiamata (design M4 §15)
     */
    public static Result mountModule(ServerPlayer player, PlacedFrame frame, ItemStack stack, PieceSlot slot) {
        Objects.requireNonNull(player, "player must not be null");
        Objects.requireNonNull(frame, "frame must not be null");
        Objects.requireNonNull(stack, "stack must not be null");
        Objects.requireNonNull(slot, "slot must not be null");
        if (!(stack.getItem() instanceof ModuleItem item) || !frame.state().pieces().containsKey(slot)
                || frame.state().canInstallModule(slot, item.type()) != ModuleInstaller.Reason.OK) {
            return Result.REFUSED;
        }
        if (!Compat.frameState().updatePlaced(player.getServer(), frame.frameId(),
                s -> s.installModule(slot, item.type()))) {
            return Result.FAILED;
        }
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        changed(player, frame, FrameSounds.Sound.MOUNT);
        return Result.DONE;
    }

    /**
     * Toglie dal pezzo dello slot il modulo di quel tipo e lo da' al giocatore; gli altri restano, e se era l'ultimo
     * del suo tipo si spegne ({@link FrameState#uninstallModule}; design moduli §7.3). Un modulo che li' non c'e' da'
     * {@link Result#REFUSED}; uno di un tipo senza oggetto resta montato, con un avviso nel log, e da'
     * {@link Result#REFUSED}: toglierlo lo perderebbe.
     *
     * @param frame il telaio, letto dal registro nella stessa chiamata (design M4 §15)
     */
    public static Result unmountModule(ServerPlayer player, PlacedFrame frame, PieceSlot slot, ModuleType type) {
        Objects.requireNonNull(player, "player must not be null");
        Objects.requireNonNull(frame, "frame must not be null");
        Objects.requireNonNull(slot, "slot must not be null");
        Objects.requireNonNull(type, "type must not be null");
        if (!frame.state().modules().getOrDefault(slot, List.of()).contains(type)) {
            return Result.REFUSED;
        }
        Optional<ModuleItem> item = ModItems.module(type);
        if (item.isEmpty()) {
            RedstoneExoframes.LOGGER.warn("Cannot unmount {} from {} of frame {}: no item for this module", type, slot,
                    frame.frameId());
            return Result.REFUSED;
        }
        if (!Compat.frameState().updatePlaced(player.getServer(), frame.frameId(),
                s -> s.uninstallModule(slot, type))) {
            return Result.FAILED;
        }
        Handouts.give(player, new ItemStack(item.get()));
        changed(player, frame, FrameSounds.Sound.UNMOUNT);
        return Result.DONE;
    }

    /** Dopo un cambio riuscito: il riassunto dell'entita' dal record e il suono nel punto del telaio. */
    private static void changed(ServerPlayer player, PlacedFrame frame, FrameSounds.Sound sound) {
        FramePlacement.refreshView(player.serverLevel(), frame.frameId());
        FrameSounds.play(player.serverLevel(), frame.position(), sound);
    }
}
