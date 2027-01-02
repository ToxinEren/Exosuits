package com.toxineren.exoframes.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.toxineren.exoframes.RedstoneExoframes;
import com.toxineren.exoframes.compat.Compat;
import com.toxineren.exoframes.compat.FrameStateAccess;
import com.toxineren.exoframes.compat.PlacedFrame;
import com.toxineren.exoframes.compat.SuitSummary;
import com.toxineren.exoframes.compat.SuitSummary.PieceLook;
import com.toxineren.exoframes.content.CellItem;
import com.toxineren.exoframes.content.ExoframeItem;
import com.toxineren.exoframes.content.ModItems;
import com.toxineren.exoframes.content.PieceItem;
import com.toxineren.exoframes.core.armor.Appearance;
import com.toxineren.exoframes.core.armor.PieceCondition;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.armor.Tier;
import com.toxineren.exoframes.core.energy.EnergyCell;
import com.toxineren.exoframes.core.energy.EnergyState;
import com.toxineren.exoframes.core.frame.FrameBuild;
import com.toxineren.exoframes.core.frame.FrameState;
import com.toxineren.exoframes.core.module.ModuleType;
import com.toxineren.exoframes.entity.ExoframeEntity;
import com.toxineren.exoframes.frame.DebugEnergy;
import com.toxineren.exoframes.frame.DebugOpening;
import com.toxineren.exoframes.frame.DebugOpeningPacket;
import com.toxineren.exoframes.frame.DebugWear;
import com.toxineren.exoframes.frame.FrameLog;
import com.toxineren.exoframes.frame.FramePermissions;
import com.toxineren.exoframes.frame.FramePlacement;
import com.toxineren.exoframes.frame.FrameRemoval;
import com.toxineren.exoframes.frame.FrameSight;
import com.toxineren.exoframes.frame.SuitSize;
import dev.architectury.event.events.common.CommandRegistrationEvent;
import dev.architectury.registry.registries.RegistrySupplier;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Comando {@code /exoframe} (design §5.5). Si riferisce al telaio che chi lo esegue indossa oppure, se non ne indossa,
 * a quello piazzato che guarda entro {@link FrameSight#SIGHT} blocchi ({@link FrameSight#inSight}); serve un
 * giocatore, non la console (tranne per {@code debug opening}). Per tutti:
 * <ul>
 * <li>{@code /exoframe unlock} e {@code /exoframe lock}: sblocca o blocca il telaio per gli altri giocatori; solo il
 * proprietario o un operatore (livello di permesso 2), e un telaio senza proprietario solo un operatore, la regola del
 * lucchetto della stazione ({@link FramePermissions#canToggleLock(UUID, boolean, FrameState)}). Il cambio passa dal
 * registro; gia' in quello stato riesce lo stesso.</li>
 * </ul>
 * Solo per gli operatori (livello 2; senza, i rami non esistono per quella sorgente):
 * <ul>
 * <li>{@code /exoframe remove}: elimina per sempre il telaio piazzato che guarda (mai uno indossato); quello che puo'
 * diventare oggetto resta a terra ai suoi piedi, vedi {@link FrameRemoval#remove}. La conferma va anche alla console e
 * agli altri operatori, come per i comandi di amministrazione del gioco.</li>
 * </ul>
 * e i rami di debug: quello che mette addosso a chi lo esegue un telaio vero, con il suo record indossato nel
 * registro ({@link DebugWear}), e lo veste con i segnaposto:
 * <ul>
 * <li>{@code /exoframe debug wear bare}: telaio senza pezzi;</li>
 * <li>{@code /exoframe debug wear scrap [state 0..3] [primary RRGGBB] [secondary RRGGBB]}: sei pezzi
 * {@link Tier#SCRAP} nella condizione data (0 intatto, 1 danneggiato, 2 critico, 3 rotto; 0 se omessa) e con i
 * colori dati in esadecimale senza {@code #} (non dipinti se omessi);</li>
 * <li>{@code /exoframe debug wear heavy bare} e
 * {@code /exoframe debug wear heavy scrap [state 0..3] [primary RRGGBB] [secondary RRGGBB]}: gli stessi, con il
 * pesante (design exoframe pesante §6.1);</li>
 * <li>{@code /exoframe debug wear off}: elimina il telaio che il giocatore indossa, comunque ci sia entrato (anche uno
 * entrato da un telaio piazzato, con i suoi pezzi e la sua cella): l'armatura stivata gli torna, il record si toglie
 * dal registro e i segnaposto se ne vanno.</li>
 * </ul>
 * {@code bare} e {@code scrap} creano il record indossato se il giocatore non ne ha uno, altrimenti ne sostituiscono
 * pezzi e cella (quelli che c'erano si eliminano), sempre con una cella carica; l'armatura stivata non si tocca. Se il
 * giocatore indossa un telaio dell'altra corporatura, prima lo eliminano come {@code off} e poi ne creano uno nuovo
 * ({@link DebugWear#wear}): la corporatura di un record non cambia mai. Il
 * ramo {@code place} piazza un telaio nel mondo ({@link FramePlacement}) al suolo sotto i piedi di chi lo esegue, con il
 * suo orientamento e lui come proprietario (rifiutato, come l'oggetto telaio, se li' il telaio non ci sta o se il punto
 * e' fuori dal bordo del mondo):
 * <ul>
 * <li>{@code /exoframe debug place bare}: telaio vuoto;</li>
 * <li>{@code /exoframe debug place scrap}: i sei pezzi Rottame e una cella carica, fatti con gli oggetti come se li
 * montasse un giocatore;</li>
 * <li>{@code /exoframe debug place heavy bare} e {@code /exoframe debug place heavy scrap}: gli stessi, con il pesante
 * (design exoframe pesante §6.1), che sta solo dove c'e' posto per il suo riquadro (0,8 x 4,95).</li>
 * </ul>
 * Il ramo {@code energy} legge e imposta la carica della cella del telaio indossato ({@link DebugEnergy}; design
 * §12.14), per portarla a {@code LOW} o {@code EMPTY} senza aspettare:
 * <ul>
 * <li>{@code /exoframe debug energy}: scrive carica, capacita' e stato dell'energia (normale, bassa, esaurita); il
 * risultato del comando e' la carica;</li>
 * <li>{@code /exoframe debug energy <re>}: porta la carica a {@code re} RE, limitata alla capacita' della cella,
 * passando dal registro con un cambio strutturale che sincronizza subito il proprietario.</li>
 * </ul>
 * Senza telaio indossato o senza cella i due rami lo dicono e non cambiano nulla. Con il registro in sola lettura
 * nessun telaio e' indossato in questa sessione, quindi i due rami rispondono "non indossi un telaio".
 * <p>
 * Il ramo {@code reinforced} segna il telaio come rinforzato, o no (design §5.11): ogni pezzo ha un posto in piu' per i
 * moduli (design moduli §14), e la schermata della stazione lo mostra con lo scudo. Senza, nessuna prova potrebbe
 * vedere un telaio rinforzato:
 * <ul>
 * <li>{@code /exoframe debug reinforced <true|false>}: sul telaio indossato o su quello piazzato che chi lo esegue
 * guarda, come {@code unlock} e {@code lock} ma senza il controllo del proprietario; scrive il valore com'e'.</li>
 * </ul>
 * Il ramo {@code module} mette e toglie un modulo su quello stesso telaio, per provarne regole ed effetti senza la
 * stazione (design moduli §16): non prende e non da' oggetti. Il tipo e' il suo id ({@link ModuleType#id()}), il pezzo
 * il nome del suo slot in minuscolo:
 * <ul>
 * <li>{@code /exoframe debug module add <type> [piece]}: vuole solo che il pezzo ci sia e che quel modulo non ci sia
 * gia' sopra; non guarda ne' i posti ne' il livello ne' la famiglia, perche' serve anche a provare i moduli che non
 * vanno. Senza il pezzo prende il primo, nell'ordine di {@link PieceSlot}, che la famiglia del modulo accetta e che non
 * lo ha ancora;</li>
 * <li>{@code /exoframe debug module remove <type> [piece]}: senza il pezzo prende il primo che lo ha.</li>
 * </ul>
 * Il ramo {@code opening} prova la tuta che si apre attorno a chi entra (design M4 §23.4, {@link DebugOpening}), per
 * chi la vede: non tocca il registro, e nel gioco non cambia nulla. Senza, nessuno scatto dell'apertura si potrebbe
 * ripetere:
 * <ul>
 * <li>{@code /exoframe debug opening <0-100>}: la tiene aperta a quella percentuale, da 0, chiusa, a 100, tutta
 * aperta;</li>
 * <li>{@code /exoframe debug opening play}: la apre e la richiude una volta;</li>
 * <li>{@code /exoframe debug opening off}: toglie la prova.</li>
 * </ul>
 * La tuta e' quella di chi lo esegue, se ne indossa una; altrimenti il telaio piazzato piu' vicino al punto del
 * comando, entro {@link #OPENING_RANGE} blocchi, cosi' {@code execute positioned} ne sceglie uno fra tanti, anche dalla
 * console.
 */
public final class ExoframeCommand {
    private static final String COMMANDS = "commands.redstone_exoframes.";
    /** La risposta di {@code /exoframe unlock}: anche la stazione la scrive, dopo il suo lucchetto. */
    public static final String UNLOCK_DONE = COMMANDS + "unlock.done";
    /** La risposta di {@code /exoframe lock}: anche la stazione la scrive, dopo il suo lucchetto. */
    public static final String LOCK_DONE = COMMANDS + "lock.done";
    private static final String LANG = COMMANDS + "debug.";
    /** La risposta di {@code debug module add}, con il modulo e il suo slot. */
    public static final String MODULE_ADDED = LANG + "module.added";
    /** La risposta di {@code debug module remove}, con il modulo e il suo slot. */
    public static final String MODULE_REMOVED = LANG + "module.removed";
    /** L'errore di {@code debug module add} senza un pezzo su cui mettere il modulo. */
    public static final String MODULE_NO_PIECE = LANG + "module.no_piece";
    /** L'errore di {@code debug module remove} senza un pezzo che abbia quel modulo. */
    public static final String MODULE_NOT_FITTED = LANG + "module.not_fitted";
    private static final String NO_FRAME = COMMANDS + "no_frame";
    private static final String NO_FRAME_IN_SIGHT = COMMANDS + "no_frame_in_sight";
    private static final String NOT_OWNER = COMMANDS + "not_owner";
    /** Il livello di permesso degli operatori: rami {@code debug} e {@code remove}, telai altrui o senza padrone. */
    private static final int OPERATOR_LEVEL = 2;
    /** Fin dove {@code debug opening} cerca un telaio piazzato, in blocchi dal punto del comando ai suoi piedi. */
    private static final double OPENING_RANGE = 8.0;
    private static final String STATE = "state";
    private static final String PRIMARY = "primary";
    private static final String SECONDARY = "secondary";
    private static final String ENERGY = "re";
    private static final String VALUE = "value";
    private static final String PERCENT = "percent";
    private static final Pattern HEX_COLOR = Pattern.compile("[0-9A-Fa-f]{6}");
    private static final DynamicCommandExceptionType INVALID_COLOR = new DynamicCommandExceptionType(
            value -> Component.translatable(LANG + "invalid_color", value));

    private ExoframeCommand() {
    }

    /** Registra il comando presso Architectury: lo aggiunge a ogni dispatcher di comandi del server. */
    public static void register() {
        CommandRegistrationEvent.EVENT.register((dispatcher, registry, selection) -> register(dispatcher));
    }

    private static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("exoframe")
                .then(Commands.literal("unlock")
                        .executes(context -> setUnlocked(context, true)))
                .then(Commands.literal("lock")
                        .executes(context -> setUnlocked(context, false)))
                .then(Commands.literal("remove")
                        .requires(source -> source.hasPermission(OPERATOR_LEVEL))
                        .executes(ExoframeCommand::removeFrame))
                .then(Commands.literal("debug")
                        .requires(source -> source.hasPermission(OPERATOR_LEVEL))
                        .then(Commands.literal("wear")
                                .then(Commands.literal("bare")
                                        .executes(context -> wear(context, FrameBuild.STANDARD, SuitSummary.BARE,
                                                "wear.bare")))
                                .then(scrapBranch(FrameBuild.STANDARD))
                                .then(Commands.literal("heavy")
                                        .then(Commands.literal("bare")
                                                .executes(context -> wear(context, FrameBuild.HEAVY,
                                                        SuitSummary.BARE, "wear.heavy_bare")))
                                        .then(scrapBranch(FrameBuild.HEAVY)))
                                .then(Commands.literal("off")
                                        .executes(ExoframeCommand::debugRemove)))
                        .then(Commands.literal("place")
                                .then(Commands.literal("bare")
                                        .executes(context -> place(context, FrameBuild.STANDARD, false,
                                                "place.bare")))
                                .then(Commands.literal("scrap")
                                        .executes(context -> place(context, FrameBuild.STANDARD, true,
                                                "place.scrap")))
                                .then(Commands.literal("heavy")
                                        .then(Commands.literal("bare")
                                                .executes(context -> place(context, FrameBuild.HEAVY, false,
                                                        "place.heavy_bare")))
                                        .then(Commands.literal("scrap")
                                                .executes(context -> place(context, FrameBuild.HEAVY, true,
                                                        "place.heavy_scrap")))))
                        .then(Commands.literal("energy")
                                .executes(ExoframeCommand::showEnergy)
                                .then(Commands.argument(ENERGY, IntegerArgumentType.integer(0))
                                        .executes(ExoframeCommand::setEnergy)))
                        .then(Commands.literal("reinforced")
                                .then(Commands.argument(VALUE, BoolArgumentType.bool())
                                        .executes(context -> setReinforced(context,
                                                BoolArgumentType.getBool(context, VALUE)))))
                        .then(Commands.literal("module")
                                .then(moduleBranch(true))
                                .then(moduleBranch(false)))
                        .then(Commands.literal("opening")
                                .then(Commands.argument(PERCENT, IntegerArgumentType.integer(0, 100))
                                        .executes(context -> holdOpening(context,
                                                IntegerArgumentType.getInteger(context, PERCENT))))
                                .then(Commands.literal("play")
                                        .executes(context -> opening(context, DebugOpeningPacket.PLAY,
                                                Component.translatable(LANG + "opening.playing"))))
                                .then(Commands.literal("off")
                                        .executes(context -> opening(context, DebugOpeningPacket.OFF,
                                                Component.translatable(LANG + "opening.off")))))));
    }

    /**
     * {@code scrap [state] [primary] [secondary]} per la corporatura data: ogni argomento opzionale e' ammesso solo
     * dopo i precedenti.
     */
    private static LiteralArgumentBuilder<CommandSourceStack> scrapBranch(FrameBuild build) {
        return Commands.literal("scrap")
                .executes(context -> wearScrap(context, build, 0, null, null))
                .then(Commands.argument(STATE, IntegerArgumentType.integer(0, 3))
                        .executes(context -> wearScrap(context, build, state(context), null, null))
                        .then(Commands.argument(PRIMARY, StringArgumentType.word())
                                .executes(context -> wearScrap(context, build, state(context),
                                        StringArgumentType.getString(context, PRIMARY), null))
                                .then(Commands.argument(SECONDARY, StringArgumentType.word())
                                        .executes(context -> wearScrap(context, build, state(context),
                                                StringArgumentType.getString(context, PRIMARY),
                                                StringArgumentType.getString(context, SECONDARY))))));
    }

    /**
     * {@code add <type> [piece]}, o {@code remove} con gli stessi argomenti: un ramo per ogni tipo di modulo e, sotto,
     * uno per ogni slot.
     */
    private static LiteralArgumentBuilder<CommandSourceStack> moduleBranch(boolean add) {
        LiteralArgumentBuilder<CommandSourceStack> branch = Commands.literal(add ? "add" : "remove");
        for (ModuleType module : ModuleType.values()) {
            Predicate<PieceSlot> any = add ? module.family()::accepts : slot -> true;
            LiteralArgumentBuilder<CommandSourceStack> type = Commands.literal(module.id())
                    .executes(context -> changeModule(context, add, module, any));
            for (PieceSlot slot : PieceSlot.values()) {
                type.then(Commands.literal(slot.name().toLowerCase(Locale.ROOT))
                        .executes(context -> changeModule(context, add, module, slot::equals)));
            }
            branch.then(type);
        }
        return branch;
    }

    private static int state(CommandContext<CommandSourceStack> context) {
        return IntegerArgumentType.getInteger(context, STATE);
    }

    /**
     * Sei pezzi {@link Tier#SCRAP} sul telaio della corporatura data; {@code state} e' l'indice in
     * {@link PieceCondition}, gia' limitato a 0..3 dall'argomento. I colori si leggono prima di toccare l'inventario:
     * un colore malformato non cambia nulla.
     */
    private static int wearScrap(CommandContext<CommandSourceStack> context, FrameBuild build, int state,
            String primary, String secondary) throws CommandSyntaxException {
        Appearance appearance = new Appearance(parseColor(primary), parseColor(secondary), List.of());
        PieceLook look = new PieceLook(Tier.SCRAP, PieceCondition.values()[state], appearance);
        Map<PieceSlot, PieceLook> pieces = new EnumMap<>(PieceSlot.class);
        for (PieceSlot slot : PieceSlot.values()) {
            pieces.put(slot, look);
        }
        String feedback = switch (build) {
            case STANDARD -> "wear.scrap";
            case HEAVY -> "wear.heavy_scrap";
        };
        return wear(context, build, new SuitSummary(pieces), feedback);
    }

    /** Veste chi esegue con un telaio della corporatura data ({@link DebugWear#wear}) e lo dice. */
    private static int wear(CommandContext<CommandSourceStack> context, FrameBuild build, SuitSummary summary,
            String feedback) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        DebugWear.wear(player, build, summary);
        context.getSource().sendSuccess(() -> Component.translatable(LANG + feedback), false);
        return 1;
    }

    /**
     * {@code off}: con un telaio indossato lo elimina ({@link DebugWear#remove}) e lo dice; senza, toglie solo i
     * segnaposto e dice quanti. Il risultato e' il numero di segnaposto tolti.
     */
    private static int debugRemove(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        boolean wearing = Compat.frameState().wornFrameId(player).isPresent();
        int removed = DebugWear.remove(player);
        if (wearing) {
            context.getSource().sendSuccess(() -> Component.translatable(LANG + "wear.removed"), false);
        } else {
            context.getSource().sendSuccess(() -> Component.translatable(LANG + "wear.placeholders_removed",
                    removed), false);
        }
        return removed;
    }

    /**
     * {@code energy} senza argomento: scrive carica, capacita' e stato dell'energia della cella indossata; il risultato
     * e' la carica, cosi' {@code execute store result} la legge. 0 e un errore senza telaio indossato o senza cella.
     */
    private static int showEnergy(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        ServerPlayer player = source.getPlayerOrException();
        FrameStateAccess frames = Compat.frameState();
        Optional<FrameState> worn = frames.wornFrameId(player).isPresent() ? frames.get(player) : Optional.empty();
        if (worn.isEmpty()) {
            source.sendFailure(Component.translatable(LANG + "energy.not_wearing"));
            return 0;
        }
        EnergyCell cell = worn.get().cell();
        if (cell == null) {
            source.sendFailure(Component.translatable(LANG + "energy.no_cell"));
            return 0;
        }
        int stored = cell.stored();
        int capacity = cell.capacity();
        EnergyState state = RedstoneExoframes.rules().evaluate(worn.get()).energyState();
        source.sendSuccess(() -> Component.translatable(LANG + "energy.show", stored, capacity,
                Component.translatable("energy." + RedstoneExoframes.MOD_ID + "."
                        + state.name().toLowerCase(Locale.ROOT))), false);
        return stored;
    }

    /**
     * {@code energy <re>}: porta la carica della cella indossata a {@code re}, limitata alla capacita'
     * ({@link DebugEnergy#set}), e scrive la carica letta dopo. 0 e un errore senza telaio indossato o senza cella;
     * con il registro in sola lettura nessun telaio e' indossato, quindi l'errore e' quello senza telaio. 0 senza
     * messaggio se il registro rifiuta il cambio: ramo di difesa, che oggi non si raggiunge.
     */
    private static int setEnergy(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        ServerPlayer player = source.getPlayerOrException();
        switch (DebugEnergy.set(player, IntegerArgumentType.getInteger(context, ENERGY))) {
            case DONE -> {
                int stored = DebugEnergy.cell(player).map(EnergyCell::stored).orElse(0);
                source.sendSuccess(() -> Component.translatable(LANG + "energy.set", stored), false);
                return 1;
            }
            case NOT_WEARING -> {
                source.sendFailure(Component.translatable(LANG + "energy.not_wearing"));
                return 0;
            }
            case NO_CELL -> {
                source.sendFailure(Component.translatable(LANG + "energy.no_cell"));
                return 0;
            }
            case REFUSED -> {
                return 0;
            }
            default -> throw new IllegalStateException("unknown outcome");
        }
    }

    /**
     * Sblocca o blocca il telaio indossato o guardato ({@link Target}). Chi lo puo' fare lo dice
     * {@link FramePermissions#canToggleLock(UUID, boolean, FrameState)}, la stessa regola del lucchetto della stazione,
     * con il permesso della sorgente del comando ({@code source.hasPermission(2)}: con {@code execute as} da RCON vale
     * quello della sorgente, non quello del giocatore). 0 senza telaio, se chi esegue non ne e' il proprietario e non
     * e' un operatore, o se il registro rifiuta il cambio (allora non si dice nulla).
     */
    private static int setUnlocked(CommandContext<CommandSourceStack> context, boolean unlocked)
            throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        ServerPlayer player = source.getPlayerOrException();
        Optional<Target> target = Target.of(player);
        if (target.isEmpty()) {
            source.sendFailure(Component.translatable(NO_FRAME));
            return 0;
        }
        if (!FramePermissions.canToggleLock(player.getUUID(), source.hasPermission(OPERATOR_LEVEL),
                target.get().state())) {
            source.sendFailure(Component.translatable(NOT_OWNER));
            return 0;
        }
        if (!target.get().change(player, s -> s.setUnlocked(unlocked))) {
            return 0;
        }
        String feedback = unlocked ? UNLOCK_DONE : LOCK_DONE;
        source.sendSuccess(() -> Component.translatable(feedback), false);
        return 1;
    }

    /**
     * {@code debug reinforced <value>}: segna come rinforzato, o no, il telaio indossato o guardato ({@link Target}),
     * come {@link #setUnlocked} ma senza il controllo del proprietario: il ramo {@code debug} e' degli operatori.
     * Scrive il valore com'e', anche se il telaio lo ha gia'. 1 e il valore scritto; 0 e un errore senza telaio; 0
     * senza messaggio se il registro rifiuta il cambio.
     */
    private static int setReinforced(CommandContext<CommandSourceStack> context, boolean reinforced)
            throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        ServerPlayer player = source.getPlayerOrException();
        Optional<Target> target = Target.of(player);
        if (target.isEmpty()) {
            source.sendFailure(Component.translatable(NO_FRAME));
            return 0;
        }
        if (!target.get().change(player, s -> s.setReinforced(reinforced))) {
            return 0;
        }
        source.sendSuccess(() -> Component.translatable(LANG + "reinforced.done", String.valueOf(reinforced)),
                false);
        return 1;
    }

    /**
     * {@code debug module add|remove}: mette il modulo, o lo toglie, sul primo pezzo del telaio indossato o guardato
     * ({@link Target}) fra quelli che {@code wanted} ammette: per metterlo uno che non lo ha, per toglierlo uno che lo
     * ha. Come {@link #setReinforced} non guarda di chi e' il telaio. 1 e il modulo con il suo slot; 0 e un errore
     * senza telaio o senza un pezzo cosi'; 0 senza messaggio se il registro rifiuta il cambio.
     */
    private static int changeModule(CommandContext<CommandSourceStack> context, boolean add, ModuleType module,
            Predicate<PieceSlot> wanted) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        ServerPlayer player = source.getPlayerOrException();
        Optional<Target> target = Target.of(player);
        if (target.isEmpty()) {
            source.sendFailure(Component.translatable(NO_FRAME));
            return 0;
        }
        FrameState state = target.get().state();
        Optional<PieceSlot> found = state.pieces().keySet().stream()
                .filter(slot -> wanted.test(slot) && modulesIn(state, slot).contains(module) != add)
                .findFirst();
        if (found.isEmpty()) {
            source.sendFailure(Component.translatable(add ? MODULE_NO_PIECE : MODULE_NOT_FITTED));
            return 0;
        }
        PieceSlot slot = found.get();
        Consumer<FrameState> change = add ? s -> addUnchecked(s, slot, module) : s -> s.uninstallModule(slot, module);
        if (!target.get().change(player, change)) {
            return 0;
        }
        String what = module.id() + " " + slot.name().toLowerCase(Locale.ROOT);
        source.sendSuccess(() -> Component.translatable(add ? MODULE_ADDED : MODULE_REMOVED, what), false);
        return 1;
    }

    /**
     * Aggiunge il modulo in coda a quelli dello slot senza i controlli dell'installazione, come chi ripristina un pezzo
     * gia' montato ({@link FrameState#restoreModules}, che spegne i moduli dello slot: quelli accesi si riaccendono).
     */
    private static void addUnchecked(FrameState state, PieceSlot slot, ModuleType module) {
        List<ModuleType> modules = new ArrayList<>(modulesIn(state, slot));
        modules.add(module);
        Set<ModuleType> switchedOn = Set.copyOf(state.activeToggles());
        state.restoreModules(slot, modules);
        state.activeToggles().addAll(switchedOn);
    }

    private static List<ModuleType> modulesIn(FrameState state, PieceSlot slot) {
        return state.modules().getOrDefault(slot, List.of());
    }

    /** {@code debug opening <percent>}: {@link #opening}, con la percentuale nella risposta. */
    private static int holdOpening(CommandContext<CommandSourceStack> context, int percent) {
        return opening(context, percent, Component.translatable(LANG + "opening.held", percent));
    }

    /**
     * {@code debug opening}: manda {@code value} ({@link DebugOpening#send}) sulla tuta di {@link #suitToOpen}, e
     * risponde {@code answer}. 0 e un errore se non ce n'e' nessuna.
     */
    private static int opening(CommandContext<CommandSourceStack> context, int value, Component answer) {
        CommandSourceStack source = context.getSource();
        Optional<Entity> suit = suitToOpen(source);
        if (suit.isEmpty()) {
            source.sendFailure(Component.translatable(LANG + "opening.no_frame"));
            return 0;
        }
        // il livello della tuta: con "execute in" quello del comando puo' essere un altro
        DebugOpening.send((ServerLevel) suit.get().level(), suit.get(), value);
        source.sendSuccess(() -> answer, false);
        return 1;
    }

    /**
     * La tuta a cui si riferisce {@code debug opening}: chi esegue il comando, se ne indossa una, altrimenti il telaio
     * piazzato con i piedi piu' vicini al punto del comando, entro {@link #OPENING_RANGE} blocchi.
     */
    private static Optional<Entity> suitToOpen(CommandSourceStack source) {
        ServerPlayer player = source.getPlayer(); // null dalla console
        if (player != null && SuitSize.wearsSuit(player)) {
            return Optional.of(player);
        }
        Vec3 spot = source.getPosition();
        // un blocco piu' larga: la scatola trova i riquadri dei telai, e i piedi stanno sul bordo
        AABB around = new AABB(spot, spot).inflate(OPENING_RANGE + 1.0);
        return source.getLevel().getEntitiesOfClass(ExoframeEntity.class, around).stream().map(Entity.class::cast)
                .filter(frame -> frame.distanceToSqr(spot) <= OPENING_RANGE * OPENING_RANGE)
                .min(Comparator.comparingDouble(frame -> frame.distanceToSqr(spot)));
    }

    /**
     * Il telaio a cui si riferiscono {@code unlock}, {@code lock}, {@code debug reinforced} e {@code debug module}:
     * quello che chi esegue il comando indossa, altrimenti quello piazzato che guarda ({@link FrameSight#inSight}).
     *
     * @param state    lo stato vivo del telaio, da leggere: lo cambia solo {@link #change}
     * @param placedId l'identita' del telaio piazzato; vuota per quello indossato
     */
    private record Target(FrameState state, Optional<UUID> placedId) {
        /** Il telaio indossato dal giocatore, altrimenti quello piazzato che guarda; vuoto se non ce n'e'. */
        static Optional<Target> of(ServerPlayer player) {
            FrameStateAccess frames = Compat.frameState();
            Optional<FrameState> worn = frames.get(player);
            if (worn.isPresent()) {
                return Optional.of(new Target(worn.get(), Optional.empty()));
            }
            return FrameSight.inSight(player).flatMap(frame -> frames.placed(player.getServer(), frame.frameId()))
                    .map(placed -> new Target(placed.state(), Optional.of(placed.frameId())));
        }

        /**
         * Applica la modifica: con {@link FrameStateAccess#mutate} (e poi la sincronizzazione del giocatore) al telaio
         * indossato, con {@link FrameStateAccess#updatePlaced} a quello piazzato, e poi il riassunto della sua entita',
         * che altrimenti resterebbe quello di prima: i moduli si vedono (design moduli §15.3). Vero se il registro l'ha
         * applicata.
         */
        boolean change(ServerPlayer player, Consumer<FrameState> change) {
            FrameStateAccess frames = Compat.frameState();
            if (placedId.isPresent()) {
                boolean updated = frames.updatePlaced(player.getServer(), placedId.get(), change);
                FramePlacement.refreshView(player.serverLevel(), placedId.get());
                return updated;
            }
            boolean changed = frames.mutate(player, change);
            if (changed) {
                frames.syncTo(player);
            }
            return changed;
        }
    }

    /**
     * Elimina per sempre il telaio piazzato che l'operatore guarda ({@link FrameRemoval#remove}: cio' che puo'
     * diventare oggetto resta a terra ai suoi piedi). Un pezzo del cui livello non c'e' un oggetto se ne va con il
     * telaio: lo nominano il messaggio e una riga di avviso nel log. 0 senza un telaio guardato o se il registro
     * rifiuta (allora non si dice nulla).
     */
    private static int removeFrame(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        ServerPlayer player = source.getPlayerOrException();
        MinecraftServer server = player.getServer();
        FrameStateAccess frames = Compat.frameState();
        Optional<ExoframeEntity> frame = FrameSight.inSight(player);
        Optional<PlacedFrame> record = frame.flatMap(f -> frames.placed(server, f.frameId()));
        if (record.isEmpty()) {
            source.sendFailure(Component.translatable(NO_FRAME_IN_SIGHT));
            return 0;
        }
        UUID frameId = record.get().frameId();
        // i livelli servono al messaggio: si leggono prima che i pezzi lascino il record
        Map<PieceSlot, Tier> tiers = new EnumMap<>(PieceSlot.class);
        record.get().state().pieces().forEach((slot, piece) -> tiers.put(slot, piece.tier()));
        FrameRemoval.Result result = FrameRemoval.remove(player, frame.get());
        if (!result.removed()) {
            return 0;
        }
        // come i comandi di amministrazione del gioco: la conferma va anche alla console e agli altri operatori
        if (result.deleted().isEmpty()) {
            source.sendSuccess(() -> Component.translatable(COMMANDS + "remove.done"), true);
        } else {
            List<String> deleted = new ArrayList<>();
            for (PieceSlot slot : result.deleted()) {
                deleted.add(tiers.get(slot).name().toLowerCase(Locale.ROOT) + " "
                        + slot.name().toLowerCase(Locale.ROOT));
            }
            String names = String.join(", ", deleted);
            RedstoneExoframes.LOGGER.warn("Frame {} removed by {}; pieces without an item deleted with it: {}",
                    frameId, player.getScoreboardName(), names);
            source.sendSuccess(() -> Component.translatable(COMMANDS + "remove.done_deleted", names), true);
        }
        return 1;
    }

    /**
     * Piazza un telaio della corporatura data con chi esegue come proprietario al suolo sotto i suoi piedi, con il suo
     * orientamento; armato ({@code scrap}) con un pezzo Rottame per slot e una cella carica. 0 e un errore se li' il
     * telaio non ci sta ({@link FramePlacement#place} misura il riquadro della corporatura).
     */
    private static int place(CommandContext<CommandSourceStack> context, FrameBuild build, boolean scrap,
            String feedback) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        ServerLevel level = player.serverLevel();
        FrameState state = new FrameState(RedstoneExoframes.config(), build);
        state.setOwner(player.getUUID());
        if (scrap) {
            for (RegistrySupplier<PieceItem> supplier : ModItems.PIECES) {
                PieceItem item = supplier.get();
                for (PieceSlot slot : item.kind().slots()) {
                    state.mount(item.toPiece(new ItemStack(item), slot));
                }
            }
            state.insertCell(ModItems.REDSTONE_CELL.get().toCell(CellItem.charged()));
        }
        float yaw = player.getYRot();
        Optional<ExoframeEntity> placed = FramePlacement.groundBelow(level, player.position())
                .flatMap(feet -> FramePlacement.place(level, state, feet, yaw));
        if (placed.isEmpty()) {
            context.getSource().sendFailure(Component.translatable(ExoframeItem.NO_ROOM));
            return 0;
        }
        FrameLog.event(placed.get().frameId(), "placed", player, level, placed.get().position());
        context.getSource().sendSuccess(() -> Component.translatable(LANG + feedback), false);
        return 1;
    }

    /** Un colore {@code RRGGBB} in esadecimale; {@link Appearance#UNPAINTED} se {@code value} e' null. */
    private static int parseColor(String value) throws CommandSyntaxException {
        if (value == null) {
            return Appearance.UNPAINTED;
        }
        if (!HEX_COLOR.matcher(value).matches()) {
            throw INVALID_COLOR.create(value);
        }
        return Integer.parseInt(value, 16);
    }
}
