package com.toxineren.exoframes.station;

import com.toxineren.exoframes.RedstoneExoframes;
import com.toxineren.exoframes.core.station.StationView;
import dev.architectury.event.events.common.LifecycleEvent;
import java.util.Objects;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/**
 * Il materiale che ripara i pezzi Rottame alla stazione (design M4 §19.4, scelta 10): l'oggetto dell'id
 * {@code station.repairMaterialScrap} della config, risolto sul server. Un id che non si puo' usare vale il lingotto
 * di ferro, con un WARN ({@link #resolve}).
 * <p>
 * Si risolve all'avvio del server, con l'evento {@code LifecycleEvent.SERVER_STARTING} di Architectury
 * ({@link #register()}), e non in {@link RedstoneExoframes#init()}: li' su Forge e NeoForge gli oggetti delle altre mod
 * non sono ancora registrati (su Fabric dipende dall'ordine degli entrypoint), e l'id di un oggetto di un'altra mod
 * sembrerebbe sconosciuto. L'evento arriva alla fine dell'avvio, dopo il caricamento dei mondi, ma prima del primo
 * tick e di ogni giocatore, quindi prima di ogni uso nel gioco. Dove l'evento non arriva (il server dei test in mondo
 * di Fabric: li' Architectury lo manda solo dall'avvio di {@code DedicatedServer} e di {@code IntegratedServer}) il
 * materiale lo risolve il primo uso, con un WARN che lo dice, e lo tiene per le volte dopo.
 * <p>
 * Il materiale risolto sta in un campo statico, come la config, e si legge solo con {@link #scrap(MinecraftServer)},
 * che vuole il server: cosi' il codice del client non lo legge per sbaglio. Su un client collegato a un server
 * dedicato il campo del client non e' quello del server: e' vuoto, e un primo uso lo risolverebbe con la config del
 * client, oppure e' quello che vi ha lasciato il server integrato di un mondo in giocatore singolo aperto prima nella
 * stessa sessione.
 * <p>
 * Il nome del materiale nella risposta della stazione che dice che manca ({@link #nameArg}) e' la chiave che il client
 * traduce, o l'id dove la chiave non sta in una risposta (design M4 §19.3).
 */
public final class RepairMaterial {
    /** L'id del materiale predefinito, che vale anche per ogni id che non si puo' usare: il lingotto di ferro. */
    public static final String DEFAULT_ID = "minecraft:iron_ingot";

    /** Il materiale risolto, dall'avvio del server o dal primo uso; {@code null} finche' nessuno l'ha risolto. */
    private static volatile Item resolved;

    private RepairMaterial() {
    }

    /**
     * Registra il gancio d'avvio del server, nell'init comune, sui due lati (gira dove gira un server, anche quello
     * integrato): a ogni avvio risolve il materiale dall'id della config e lo tiene. Una volta, da
     * {@link RedstoneExoframes#init()}.
     */
    public static void register() {
        LifecycleEvent.SERVER_STARTING.register(server -> resolved = fromConfig());
    }

    /**
     * L'oggetto dell'id dato, senza toccare il materiale risolto. Un id che non si legge (anche {@code null}), che il
     * registro degli oggetti non ha, o {@code minecraft:air} (passa la forma e il registro, ma una pila vuota e' aria,
     * e non si pagherebbe mai) da' il WARN {@code station.repairMaterialScrap: <id> is not an item that can be paid
     * with, using minecraft:iron_ingot} e il lingotto di ferro.
     */
    public static Item resolve(String id) {
        ResourceLocation location = id == null ? null : ResourceLocation.tryParse(id);
        if (location != null && BuiltInRegistries.ITEM.containsKey(location)) {
            Item item = BuiltInRegistries.ITEM.get(location);
            if (item != Items.AIR) {
                return item;
            }
        }
        RedstoneExoframes.LOGGER.warn("station.repairMaterialScrap: {} is not an item that can be paid with, using {}",
                id, DEFAULT_ID);
        return Items.IRON_INGOT;
    }

    /**
     * Il materiale che ripara i pezzi Rottame: quello che il gancio d'avvio ha risolto. Se l'evento d'avvio non e'
     * arrivato, lo risolve adesso dalla config, con il WARN {@code Repair material resolved on first use: the server
     * start event did not arrive}, e lo tiene: le volte dopo non lo risolve e non scrive piu' nulla.
     *
     * @throws NullPointerException se {@code server} e' {@code null}
     */
    public static Item scrap(MinecraftServer server) {
        Objects.requireNonNull(server, "server");
        Item item = resolved;
        if (item == null) {
            RedstoneExoframes.LOGGER.warn(
                    "Repair material resolved on first use: the server start event did not arrive");
            item = fromConfig();
            resolved = item;
        }
        return item;
    }

    /**
     * Il nome dell'oggetto come argomento di una risposta della stazione (design M4 §19.3): la chiave di
     * {@code getDescriptionId()}, che il client traduce nella sua lingua, se sta in una risposta
     * ({@link StationView#fits}); altrimenti (un'altra mod puo' ridefinirla piu' lunga di 100 caratteri o non ASCII)
     * l'id dell'oggetto, come testo semplice. L'id di un materiale risolto ci sta sempre: la convalida della config lo
     * vuole di al piu' 94 caratteri, e il ripiego e' il lingotto di ferro.
     *
     * @throws NullPointerException se l'oggetto e' null
     * @throws IllegalArgumentException se non ci stanno ne' la chiave ne' l'id
     */
    public static StationView.ReplyArg nameArg(Item item) {
        Objects.requireNonNull(item, "item must not be null");
        String key = item.getDescriptionId();
        return StationView.fits(key) ? StationView.ReplyArg.translatable(key)
                : StationView.ReplyArg.plain(BuiltInRegistries.ITEM.getKey(item).toString());
    }

    /** Il materiale dell'id della config in uso ({@link #resolve}). */
    private static Item fromConfig() {
        return resolve(RedstoneExoframes.config().station.repairMaterialScrap);
    }
}
