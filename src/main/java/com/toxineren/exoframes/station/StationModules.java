package com.toxineren.exoframes.station;

import com.toxineren.exoframes.compat.PlacedFrame;
import com.toxineren.exoframes.content.ModItems;
import com.toxineren.exoframes.content.ModuleItem;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.frame.FrameState;
import com.toxineren.exoframes.core.module.ModuleInstaller;
import com.toxineren.exoframes.core.module.ModuleType;
import com.toxineren.exoframes.core.station.BuildCost;
import com.toxineren.exoframes.core.station.BuildCosts;
import com.toxineren.exoframes.core.station.BuildOffers;
import com.toxineren.exoframes.core.station.BuildPlan;
import com.toxineren.exoframes.core.station.StationView;
import com.toxineren.exoframes.frame.FrameFitting;
import com.toxineren.exoframes.frame.FrameSounds;
import com.toxineren.exoframes.frame.Handouts;
import com.toxineren.exoframes.frame.Payment;
import com.toxineren.exoframes.frame.SuitDamage;
import com.toxineren.exoframes.station.StationActions.Outcome;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * I moduli alla stazione, sul server (design moduli §7.2-§7.4): cio' che va al client, il listino di cio' che si
 * costruisce ({@link #offers}) e quanto il giocatore ha dei suoi materiali ({@link #owned}); e i pulsanti che
 * costruiscono un modulo ({@link #build}), lo montano dal cursore ({@link #mount}) e lo tolgono ({@link #unmount}).
 * Se cio' che si ha basta lo dice {@link BuildPlan}, se un modulo su un pezzo ci va lo dicono le regole del telaio
 * ({@link FrameState#canInstallModule}); la scrittura, la consegna e il suono di montare e togliere sono di
 * {@link FrameFitting}, come per i pezzi.
 */
final class StationModules {
    private StationModules() {
    }

    /**
     * Cio' che si costruisce su questo server, nell'ordine di {@link BuildCosts#keys()}, con i costi che ci valgono
     * ({@link BuildMaterials#cost}). I costi restano quelli dell'avvio del server, quindi il listino mandato con
     * l'apertura vale finche' la schermata resta aperta.
     */
    static BuildOffers offers() {
        Map<String, BuildCost> offers = new LinkedHashMap<>();
        for (String key : BuildCosts.keys()) {
            offers.put(key, BuildMaterials.cost(key).orElseThrow());
        }
        return new BuildOffers(offers);
    }

    /**
     * Quanti oggetti ha il giocatore di ogni materiale del listino, nell'ordine di {@link BuildOffers#materials()}:
     * contati in un giro solo dove si pagano, la barra, l'inventario e la seconda mano, mai il cursore, e con qualunque
     * nome o dato ({@link Payment#countBy}).
     */
    static List<Integer> owned(ServerPlayer player, BuildOffers offers) {
        List<Item> materials = offers.materials().stream().map(StationModules::item).toList();
        int[] counts = Payment.countBy(player, stack -> materials.indexOf(stack.getItem()), materials.size());
        return Arrays.stream(counts).boxed().toList();
    }

    /**
     * Costruisce un modulo per chi preme (design moduli §7.3), con il costo del listino che la schermata mostra
     * ({@link StationMenu#offers}), nell'ordine:
     * <ol>
     * <li>un tipo che non si costruisce, o che non ha un oggetto, da' {@link Outcome#REFUSED} senza risposta;</li>
     * <li>fuori dalla creativa (la capacita' {@code instabuild}) un materiale che non basta da'
     * {@link Outcome#REFUSED} con la risposta {@link StationTexts#MISSING}: il primo nell'ordine del costo, e quanti ne
     * servono in tutto ({@link BuildPlan#missing}). Nulla si prende;</li>
     * <li>altrimenti si prendono tutti ({@link Payment#take}) e il modulo va al giocatore ({@link Handouts#give}:
     * cio' che non entra cade ai suoi piedi), con un suono {@link FrameSounds.Sound#BUILD} nel punto del telaio;
     * {@link Outcome#DONE}, senza risposta.</li>
     * </ol>
     * Il telaio non si scrive: conti, prelievo e consegna sono sullo stesso giocatore, nella stessa chiamata, e fra
     * l'uno e l'altro non passa nulla.
     *
     * @param frame il telaio, letto dal registro nella stessa chiamata (design M4 §15)
     */
    static Outcome build(StationMenu menu, ServerPlayer player, PlacedFrame frame, ModuleType type) {
        BuildCost cost = menu.offers().offers().get(BuildCosts.keyOf(type));
        Optional<ModuleItem> module = ModItems.module(type);
        if (cost == null || module.isEmpty()) {
            return Outcome.REFUSED;
        }
        if (!player.getAbilities().instabuild) {
            List<String> materials = menu.offers().materials();
            List<Integer> owned = owned(player, menu.offers());
            Optional<BuildCost.Line> missing = BuildPlan.missing(cost, id -> owned.get(materials.indexOf(id)));
            if (missing.isPresent()) {
                menu.reply(StationTexts.MISSING, StationView.ReplyArg.plain(Integer.toString(missing.get().count())),
                        RepairMaterial.nameArg(item(missing.get().item())));
                return Outcome.REFUSED;
            }
            for (BuildCost.Line line : cost.lines()) {
                Item material = item(line.item());
                Payment.take(player, stack -> stack.is(material), line.count());
            }
        }
        Handouts.give(player, new ItemStack(module.get()));
        FrameSounds.play(player.serverLevel(), frame.position(), FrameSounds.Sound.BUILD);
        return Outcome.DONE;
    }

    /**
     * Monta sul pezzo dello slot un modulo del cursore ({@link FrameFitting#mountModule}). Se li' non ci va
     * {@link Outcome#REFUSED}, con una risposta che dice perche' (design moduli §7.1): dove va, se il pezzo e' quello
     * sbagliato ({@link StationTexts#GOES_ON_PREFIX}), anche quando li' un pezzo non c'e'; che il posto e' vuoto
     * ({@link StationTexts#EMPTY_SLOT}); che il pezzo e' di un livello troppo basso
     * ({@link StationTexts#TIER_TOO_LOW}), ha gia' quel modulo ({@link StationTexts#MODULE_FITTED}) o non ha posti
     * liberi ({@link StationTexts#NO_MODULE_SLOT}). Con altro sul cursore, o nulla, {@link Outcome#REFUSED} senza
     * risposta.
     *
     * @param frame il telaio, letto dal registro nella stessa chiamata (design M4 §15)
     */
    static Outcome mount(StationMenu menu, ServerPlayer player, PlacedFrame frame, PieceSlot slot) {
        ItemStack carried = menu.getCarried();
        if (!(carried.getItem() instanceof ModuleItem item)) {
            return Outcome.REFUSED;
        }
        ModuleType type = item.type();
        boolean empty = !frame.state().pieces().containsKey(slot);
        if (empty && type.family().accepts(slot)) {
            menu.reply(StationTexts.EMPTY_SLOT, nameArg(slot));
            return Outcome.REFUSED;
        }
        switch (empty ? ModuleInstaller.Reason.WRONG_PIECE : frame.state().canInstallModule(slot, type)) {
            case OK -> {
                return StationActions.outcome(menu, FrameFitting.mountModule(player, frame, carried, slot));
            }
            case WRONG_PIECE -> menu.reply(StationTexts.GOES_ON_PREFIX
                    + type.family().name().toLowerCase(Locale.ROOT));
            case TIER_TOO_LOW -> menu.reply(StationTexts.TIER_TOO_LOW,
                    StationView.ReplyArg.plain(type.minTier().id()));
            case DUPLICATE -> menu.reply(StationTexts.MODULE_FITTED);
            case NO_FREE_SLOT -> menu.reply(StationTexts.NO_MODULE_SLOT);
        }
        return Outcome.REFUSED;
    }

    /**
     * Toglie dal pezzo scelto il modulo di quel tipo ({@link FrameFitting#unmountModule}), che va al giocatore. Con la
     * cella o tutti i pezzi scelti, e con un pezzo che quel modulo non ce l'ha (un altro giocatore l'ha appena tolto),
     * {@link Outcome#REFUSED} senza risposta.
     *
     * @param frame il telaio, letto dal registro nella stessa chiamata (design M4 §15)
     */
    static Outcome unmount(StationMenu menu, ServerPlayer player, PlacedFrame frame, ModuleType type) {
        PieceSlot[] slots = PieceSlot.values();
        if (menu.selection() >= slots.length) {
            return Outcome.REFUSED;
        }
        return StationActions.outcome(menu, FrameFitting.unmountModule(player, frame, slots[menu.selection()], type));
    }

    /**
     * L'oggetto di un materiale del listino. C'e' sempre: un id che il registro non ha, o l'aria,
     * {@link BuildMaterials} non lo fa arrivare fin qui.
     */
    private static Item item(String id) {
        return BuiltInRegistries.ITEM.get(ResourceLocation.tryParse(id));
    }

    /** Il nome di un posto come argomento di una risposta: la chiave del suo nome, che il client traduce. */
    private static StationView.ReplyArg nameArg(PieceSlot slot) {
        TranslatableContents name = (TranslatableContents) SuitDamage.pieceName(slot).getContents();
        return StationView.ReplyArg.translatable(name.getKey());
    }
}
