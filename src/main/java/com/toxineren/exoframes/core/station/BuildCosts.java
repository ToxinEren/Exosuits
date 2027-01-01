package com.toxineren.exoframes.core.station;

import com.toxineren.exoframes.core.module.ModuleType;
import com.toxineren.exoframes.core.station.BuildCost.Line;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * I costi della mod per cio' che si costruisce alla stazione (design moduli §6), ognuno sotto la chiave che ha anche in
 * {@code station.buildCosts}. Una voce che nella config manca, o che non va, vale il costo di qui: cosi' un costo
 * corretto in una versione nuova arriva anche a chi ha gia' il file, che la mod non riscrive.
 */
public final class BuildCosts {
    /** I costi della mod, nell'ordine in cui si elencano. */
    private static final Map<String, BuildCost> STANDARD = Collections.unmodifiableMap(standardCosts());

    private BuildCosts() {
    }

    /**
     * La chiave di un modulo: {@code module_} e il suo id, lo stesso nome del suo oggetto. Ogni tipo ne ha una, anche
     * quelli che non si costruiscono: il loro costo non c'e' ({@link #standard}).
     *
     * @throws NullPointerException se il tipo e' null
     */
    public static String keyOf(ModuleType type) {
        return "module_" + Objects.requireNonNull(type, "type must not be null").id();
    }

    /** Il costo della mod per quella chiave; vuoto se non e' una di {@link #keys()}. */
    public static Optional<BuildCost> standard(String key) {
        return Optional.ofNullable(STANDARD.get(key));
    }

    /** Le chiavi di cio' che si costruisce, nell'ordine in cui si elencano; un insieme non modificabile. */
    public static Set<String> keys() {
        return STANDARD.keySet();
    }

    private static Map<String, BuildCost> standardCosts() {
        Map<String, BuildCost> costs = new LinkedHashMap<>();
        costs.put(keyOf(ModuleType.SERVOS), new BuildCost(List.of(
                new Line("minecraft:iron_ingot", 4),
                new Line("minecraft:copper_ingot", 4),
                new Line("minecraft:piston", 2),
                new Line("minecraft:redstone", 4))));
        costs.put(keyOf(ModuleType.NIGHT_VISION), new BuildCost(List.of(
                new Line("minecraft:iron_ingot", 6),
                new Line("minecraft:copper_ingot", 4),
                new Line("minecraft:spyglass", 1),
                new Line("minecraft:glowstone_dust", 4))));
        costs.put(keyOf(ModuleType.HYDRAULIC_BLADE), new BuildCost(List.of(
                new Line("minecraft:iron_ingot", 12),
                new Line("minecraft:copper_ingot", 4),
                new Line("minecraft:piston", 2),
                new Line("minecraft:diamond", 3))));
        return costs;
    }
}
