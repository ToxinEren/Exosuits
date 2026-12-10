package com.toxineren.exoframes.content;

import com.toxineren.exoframes.RedstoneExoframes;
import com.toxineren.exoframes.compat.Compat;
import com.toxineren.exoframes.compat.CompatItem;
import com.toxineren.exoframes.compat.PlacedFrame;
import com.toxineren.exoframes.core.armor.Piece;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.frame.FrameState;
import com.toxineren.exoframes.core.station.RepairRule;
import com.toxineren.exoframes.frame.FramePlacement;
import com.toxineren.exoframes.frame.FrameSounds;
import com.toxineren.exoframes.frame.SuitDamage;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Il kit di riparazione da campo (design M4 §5.8 e §19.4, scelte 7, 11, 12 e 13): ripara il pezzo messo peggio
 * ({@link RepairRule#worst}: la durata relativa piu' bassa, un pezzo rotto prima di ogni altro) di una parte della sua
 * durata massima, {@code damage.repairKitFraction} della config del server ({@link RepairRule#kitPoints}: almeno un
 * punto e mai piu' di quelli che mancano), di ogni livello.
 * <ul>
 * <li><b>Dove.</b> Dentro la tuta, con il clic destro in aria o su un blocco ({@link #use}, l'uso dell'oggetto del
 * gioco base), con un solo {@code changeWorn}: il riassunto del segnaposto del torso lo riscrive la guardia degli slot.
 * Su un telaio piazzato, con il clic destro sul telaio ({@link #usePlaced}, dalla voce del kit di
 * {@code FrameInteractions}, dopo il permesso di ogni azione sul telaio), con un solo {@code updatePlaced} e il
 * riassunto dell'entita' rifatto. Altrove il messaggio {@link #WHERE}; con nulla da riparare {@link #NOTHING}; e il
 * kit resta.</li>
 * <li><b>Le due mani.</b> Dentro la tuta il kit funziona dalla mano che lo tiene, e si consuma da quella. Sul telaio
 * piazzato funziona dalla mano principale e, quando la principale non vi fa nulla (un'arma, un blocco), dalla seconda;
 * con la tuta addosso il clic sul telaio piazzato ripara quello piazzato. Sul client {@link #use} riesce solo se la
 * copia dello stato del giocatore dice che indossa un telaio, come fa il clic sul telaio piazzato: cosi' lo stesso clic
 * non usa anche l'oggetto dell'altra mano (uno scudo, un cibo); senza tuta passa, e il server dice dove si usa.</li>
 * <li><b>L'attesa.</b> Dopo un uso che ripara, {@value #COOLDOWN_TICKS} tick di attesa
 * ({@code ItemCooldowns.addCooldown}, uguale sulle due versioni), anche in creativa: tenendo premuto il tasto il gioco
 * ripete l'uso ogni 4 tick, cioe' cinque kit al secondo, con messaggi che non si leggono. Il gioco base guarda l'attesa
 * prima dell'uso dell'oggetto, mai nel clic su un'entita': dentro la tuta la guarda lui, sul telaio piazzato
 * {@link #usePlaced}.</li>
 * <li><b>La creativa.</b> Con la capacita' {@code instabuild} il kit ripara e non si consuma, e lo decide questa
 * classe sulle due versioni: dopo l'uso dell'oggetto, in creativa, il gioco base di 1.20.1 rimette alla pila il
 * conteggio di prima e quello di 1.21.1 no, quindi senza questo controllo i kit sparirebbero solo su 1.21.1 (design M4
 * §19.6).</li>
 * </ul>
 * Il registro e' la verita': solo una scrittura riuscita consuma il kit, fa partire l'attesa, scrive sulla barra delle
 * azioni il messaggio {@link #DONE} con il pezzo e i punti dati davvero ("Torso: +45") e suona
 * {@link FrameSounds.Sound#KIT}, nel punto del giocatore dentro la tuta e in quello del telaio piazzato; una scrittura
 * rifiutata non consuma nulla e non dice nulla (design M4 §19.4, ultimo capoverso). L'uso e' istantaneo:
 * {@code getUseDuration}, che cambia firma fra le due versioni, non si ridefinisce (design M4 §5.8). Il suggerimento
 * non scrive numeri: il client non conosce la config del server.
 */
public final class RepairKitItem extends CompatItem {
    /** La prima riga del suggerimento: che cosa ripara. */
    public static final String TOOLTIP_WHAT = "tooltip." + RedstoneExoframes.MOD_ID + ".repair_kit.what";
    /** La seconda riga del suggerimento: dove si usa. */
    public static final String TOOLTIP_WHERE = "tooltip." + RedstoneExoframes.MOD_ID + ".repair_kit.where";
    /** Il messaggio di un uso che ripara, con il nome del pezzo e i punti dati: "Torso: +45". */
    public static final String DONE = "message." + RedstoneExoframes.MOD_ID + ".repair_kit.done";
    /** Il messaggio di un uso con nessun pezzo sotto il massimo. */
    public static final String NOTHING = "message." + RedstoneExoframes.MOD_ID + ".repair_kit.nothing";
    /** Il messaggio di un uso fuori dalla tuta e da un telaio piazzato. */
    public static final String WHERE = "message." + RedstoneExoframes.MOD_ID + ".repair_kit.where";

    /** Tutte le chiavi dei testi del kit, che il file di lingua deve avere: le due righe e i tre messaggi. */
    public static final List<String> TEXT_KEYS = List.of(TOOLTIP_WHAT, TOOLTIP_WHERE, DONE, NOTHING, WHERE);

    /** I tick di attesa dopo un uso che ripara (design M4 §19.4, scelta 13). */
    public static final int COOLDOWN_TICKS = 20;

    public RepairKitItem(Item.Properties properties) {
        super(properties);
    }

    /**
     * L'uso dentro la tuta, dalla mano che tiene il kit. Sul client non tocca nulla: riesce se la copia dello stato
     * del giocatore dice che indossa un telaio, altrimenti passa. Sul server, in quest'ordine: senza un telaio
     * indossato il messaggio {@link #WHERE} e passa; senza un pezzo sotto il massimo il messaggio {@link #NOTHING} e
     * passa; altrimenti un solo {@code changeWorn} da' al pezzo messo peggio i punti del kit, e se il registro lo
     * rifiuta passa in silenzio. Solo dopo una scrittura riuscita il kit si consuma (salvo {@code instabuild}), parte
     * l'attesa, arriva il messaggio {@link #DONE} e suona {@link FrameSounds.Sound#KIT} nel punto del giocatore.
     * L'attesa la guarda il gioco base prima di questo metodo.
     */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide()) {
            return Compat.frameState().get(player).isPresent() ? InteractionResultHolder.success(stack)
                    : InteractionResultHolder.pass(stack);
        }
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResultHolder.pass(stack);
        }
        Optional<FrameState> worn = Compat.frameState().get(serverPlayer);
        if (worn.isEmpty()) {
            tell(serverPlayer, Component.translatable(WHERE));
            return InteractionResultHolder.pass(stack);
        }
        Map<PieceSlot, Piece> pieces = worn.get().pieces();
        Optional<PieceSlot> worst = RepairRule.worst(pieces);
        if (worst.isEmpty()) {
            tell(serverPlayer, Component.translatable(NOTHING));
            return InteractionResultHolder.pass(stack);
        }
        PieceSlot slot = worst.get();
        int points = RepairRule.kitPoints(pieces.get(slot), fraction());
        // lo stato appena letto, sullo stesso thread: lo slot ha ancora il suo pezzo
        if (!Compat.frameState().changeWorn(serverPlayer, s -> s.pieces().get(slot).repair(points))) {
            return InteractionResultHolder.pass(stack);
        }
        repaired(serverPlayer, stack, slot, points);
        FrameSounds.play(serverPlayer.serverLevel(), serverPlayer.position(), FrameSounds.Sound.KIT);
        return InteractionResultHolder.sidedSuccess(stack, false);
    }

    /**
     * Il kit della mano sul telaio piazzato, sul server: lo chiama la voce del kit di {@code FrameInteractions}, che ha
     * gia' letto il record nella stessa chiamata e controllato il permesso del giocatore ({@code canUse}). In
     * quest'ordine: una mano senza kit passa; durante l'attesa il clic si consuma e non fa nulla (il gioco base non la
     * guarda nel clic su un'entita'); senza un pezzo sotto il massimo il messaggio {@link #NOTHING}; altrimenti un solo
     * {@code updatePlaced} da' al pezzo messo peggio i punti del kit, e se il registro lo rifiuta il clic si consuma in
     * silenzio. Solo dopo una scrittura riuscita il kit si consuma (salvo {@code instabuild}), parte l'attesa, arriva
     * il messaggio {@link #DONE}, si rifa' il riassunto dell'entita' ({@link FramePlacement#refreshView}) e suona
     * {@link FrameSounds.Sound#KIT} nel punto del telaio: {@code SUCCESS}. Ogni altro esito con il kit in mano e'
     * {@code CONSUME}, cosi' il clic non passa all'altra mano.
     *
     * @param frame il telaio, letto dal registro nella stessa chiamata
     */
    public static InteractionResult usePlaced(ServerPlayer player, PlacedFrame frame, InteractionHand hand) {
        Objects.requireNonNull(player, "player must not be null");
        Objects.requireNonNull(frame, "frame must not be null");
        Objects.requireNonNull(hand, "hand must not be null");
        ItemStack stack = player.getItemInHand(hand);
        if (!(stack.getItem() instanceof RepairKitItem kit)) {
            return InteractionResult.PASS;
        }
        if (player.getCooldowns().isOnCooldown(kit)) {
            return InteractionResult.CONSUME;
        }
        Map<PieceSlot, Piece> pieces = frame.state().pieces();
        Optional<PieceSlot> worst = RepairRule.worst(pieces);
        if (worst.isEmpty()) {
            tell(player, Component.translatable(NOTHING));
            return InteractionResult.CONSUME;
        }
        PieceSlot slot = worst.get();
        int points = RepairRule.kitPoints(pieces.get(slot), fraction());
        // il record appena letto, sullo stesso thread: lo slot ha ancora il suo pezzo
        if (!Compat.frameState().updatePlaced(player.getServer(), frame.frameId(),
                s -> s.pieces().get(slot).repair(points))) {
            return InteractionResult.CONSUME;
        }
        kit.repaired(player, stack, slot, points);
        FramePlacement.refreshView(player.serverLevel(), frame.frameId());
        FrameSounds.play(player.serverLevel(), frame.position(), FrameSounds.Sound.KIT);
        return InteractionResult.SUCCESS;
    }

    /** Due righe grigie, {@link #TOOLTIP_WHAT} e {@link #TOOLTIP_WHERE}, senza numeri. */
    @Override
    public void tooltip(ItemStack stack, List<Component> lines, boolean advanced) {
        lines.add(Component.translatable(TOOLTIP_WHAT).withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable(TOOLTIP_WHERE).withStyle(ChatFormatting.GRAY));
    }

    /**
     * Dopo una scrittura riuscita: il kit della pila si consuma (non con {@code instabuild}), parte l'attesa e arriva
     * il messaggio {@link #DONE} con il nome del pezzo e i punti dati.
     */
    private void repaired(ServerPlayer player, ItemStack stack, PieceSlot slot, int points) {
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
        tell(player, Component.translatable(DONE, SuitDamage.pieceName(slot), points));
    }

    /** La frazione della durata massima che il kit ripara, dalla config del server. */
    private static double fraction() {
        return RedstoneExoframes.config().damage.repairKitFraction;
    }

    /** Il messaggio sulla barra delle azioni del giocatore. */
    private static void tell(ServerPlayer player, Component message) {
        player.displayClientMessage(message, true);
    }
}
