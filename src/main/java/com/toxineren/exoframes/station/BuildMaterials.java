package com.toxineren.exoframes.station;

import com.toxineren.exoframes.RedstoneExoframes;
import com.toxineren.exoframes.core.config.ExoframesConfig.CostLine;
import com.toxineren.exoframes.core.station.BuildCost;
import com.toxineren.exoframes.core.station.BuildCosts;
import dev.architectury.event.events.common.LifecycleEvent;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;

/**
 * Quanto costa su questo server cio' che si costruisce alla stazione (design moduli §6): per ogni chiave di
 * {@link BuildCosts} la voce di {@code station.buildCosts} della config, se c'e' e i suoi oggetti esistono, altrimenti
 * il costo della mod, con un WARN se la voce c'era. Che una voce sia scritta bene lo ha gia' guardato la convalida
 * della config; che i suoi oggetti esistano lo sa solo il gioco, quando tutte le mod hanno registrato i loro.
 * <p>
 * Per questo, come {@link RepairMaterial} e per le stesse ragioni, i costi si risolvono all'avvio del server, con
 * l'evento {@code LifecycleEvent.SERVER_STARTING} di Architectury ({@link #register()}), e restano quelli fino al
 * prossimo avvio. Dove l'evento non arriva (il server dei test in mondo di Fabric) li risolve il primo uso, che non lo
 * scrive nel log: lo dice gia' il WARN di {@link RepairMaterial}, che aspetta lo stesso evento.
 * <p>
 * Stanno in un campo statico, come la config, e li chiede solo il codice del server: su un client collegato a un server
 * dedicato {@link #cost} li risolverebbe con la config del client, che non e' quella che decide (design moduli §5.4).
 */
public final class BuildMaterials {
    /** I costi risolti, per chiave, dall'avvio del server o dal primo uso; {@code null} finche' nessuno l'ha fatto. */
    private static volatile Map<String, BuildCost> resolved;

    private BuildMaterials() {
    }

    /**
     * Registra il gancio d'avvio del server, nell'init comune, sui due lati (gira dove gira un server, anche quello
     * integrato): a ogni avvio risolve i costi dalla config e li tiene. Una volta, da {@link RedstoneExoframes#init()}.
     */
    public static void register() {
        LifecycleEvent.SERVER_STARTING.register(server -> resolved = fromConfig());
    }

    /**
     * Quanto costa la cosa con quella chiave: la voce della config, se va bene, altrimenti il costo della mod. Un costo
     * senza materiali vuol dire gratis; vuoto se la mod non conosce la chiave ({@link BuildCosts#keys()}).
     *
     * @throws NullPointerException se la chiave e' null
     */
    public static Optional<BuildCost> cost(String key) {
        Objects.requireNonNull(key, "key must not be null");
        Map<String, BuildCost> costs = resolved;
        if (costs == null) {
            costs = fromConfig();
            resolved = costs;
        }
        return Optional.ofNullable(costs.get(key));
    }

    /**
     * I costi di una tabella come {@code station.buildCosts} gia' convalidata, uno per ogni chiave di
     * {@link BuildCosts#keys()} e nello stesso ordine, senza toccare quelli in uso. Una voce con un oggetto che il
     * registro non ha, o con {@code minecraft:air} (passa la forma e il registro, ma una pila vuota e' aria, e non si
     * pagherebbe mai), torna intera al costo della mod, e {@code warnings} riceve {@code station.buildCosts.<key>: <id>
     * is not an item that can be paid with, using the mod's own cost}, con il primo di quegli oggetti.
     *
     * @throws NullPointerException se la tabella o chi riceve gli avvisi sono null
     */
    public static Map<String, BuildCost> resolve(Map<String, List<CostLine>> table, Consumer<String> warnings) {
        Objects.requireNonNull(table, "table must not be null");
        Objects.requireNonNull(warnings, "warnings must not be null");
        Map<String, BuildCost> costs = new LinkedHashMap<>();
        for (String key : BuildCosts.keys()) {
            costs.put(key, written(key, table.get(key), warnings)
                    .orElseGet(() -> BuildCosts.standard(key).orElseThrow()));
        }
        return Collections.unmodifiableMap(costs);
    }

    /** Il costo che la tabella ha sotto quella chiave; vuoto se non c'e', o se non si puo' pagare, con l'avviso. */
    private static Optional<BuildCost> written(String key, List<CostLine> lines, Consumer<String> warnings) {
        if (lines == null) {
            return Optional.empty();
        }
        for (CostLine line : lines) {
            if (!isPayable(line.item)) {
                warnings.accept("station.buildCosts." + key + ": " + line.item
                        + " is not an item that can be paid with, using the mod's own cost");
                return Optional.empty();
            }
        }
        return Optional.of(new BuildCost(
                lines.stream().map(line -> new BuildCost.Line(line.item, line.count)).toList()));
    }

    /** Vero se l'id e' di un oggetto con cui si puo' pagare. */
    private static boolean isPayable(String id) {
        ResourceLocation location = ResourceLocation.tryParse(id);
        return location != null && BuiltInRegistries.ITEM.containsKey(location)
                && BuiltInRegistries.ITEM.get(location) != Items.AIR;
    }

    /** I costi della config in uso, con gli avvisi nel log ({@link #resolve}). */
    private static Map<String, BuildCost> fromConfig() {
        return resolve(RedstoneExoframes.config().station.buildCosts, RedstoneExoframes.LOGGER::warn);
    }
}
