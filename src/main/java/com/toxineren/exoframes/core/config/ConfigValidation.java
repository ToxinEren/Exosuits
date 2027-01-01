package com.toxineren.exoframes.core.config;

import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.armor.Tier;
import com.toxineren.exoframes.core.module.ModuleType;
import com.toxineren.exoframes.core.station.BuildCost;
import com.toxineren.exoframes.core.station.BuildCosts;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Valida una {@link ExoframesConfig} e ne produce una copia normalizzata, senza modificare l'input.
 * Per ogni correzione aggiunge un messaggio a {@code problems}:
 *
 * <ul>
 *   <li>sezioni o mappe nulle, voci mancanti o nulle: ripristinate al default;</li>
 *   <li>soglie, frazioni e moltiplicatori in [0, 1]: fuori intervallo vengono clampati (NaN → default);</li>
 *   <li>consumi (energy.*PerSecond, energy.jumpCost) e costi dei moduli: se negativi tornano al default; 0 e'
 *       ammesso (un modpack puo' azzerare un consumo, es. quello da fermo);</li>
 *   <li>capacita' della cella, durabilita' massima dei livelli, RE per redstone del caricatore: devono essere
 *       &gt; 0 (con 0 la cella, il pezzo o il caricatore non avrebbero senso), altrimenti tornano al default;
 *       lo stesso vale per i moltiplicatori di protezione dei livelli, i tre moltiplicatori del telaio pesante
 *       (heavy.*) e la durata massima del jetpack;</li>
 *   <li>tempi, slot e conteggi: se negativi tornano al default (0 e' ammesso dove ha senso);</li>
 *   <li>quote dei pezzi: ogni quota non finita o negativa torna al default; se la somma e' finita e &gt; 0 ma
 *       diversa da 1 vengono normalizzate a somma 1; se la somma e' 0 o non finita (overflow a +inf con quote
 *       enormi) tornano tutte al default.</li>
 *   <li>limiti superiori: un valore oltre il limite torna al default (un valore uguale al limite resta);
 *       capacita' della cella &lt;= {@link #MAX_CELL_CAPACITY}; consumi (energy.idlePerSecond, walkPerSecond,
 *       sprintPerSecond, jumpCost), RE al secondo del caricatore (energy.chargerRePerSecond, che deve anche essere
 *       &gt; 0: con 0 il caricatore non caricherebbe) e costi dei moduli &lt;= {@link #MAX_RATE}; RE per redstone
 *       del caricatore &lt;= {@link #MAX_RE_PER_REDSTONE}; secondi di attesa del cambio cella e dell'uscita
 *       (energy.cellSwapSeconds, frame.exitHoldSeconds) &lt;= {@link #MAX_HOLD_SECONDS}; moltiplicatore di consumo
 *       con il torso rotto, moltiplicatori di protezione dei livelli e i tre moltiplicatori del telaio pesante
 *       (design exoframe pesante §12.4) &lt;= {@link #MAX_MULTIPLIER}.</li>
 *   <li>distanza a cui la stazione trova un telaio (station.reachBlocks): fra {@link #MIN_REACH_BLOCKS} e
 *       {@link #MAX_REACH_BLOCKS}, estremi compresi; fuori, NaN o infinito torna al default.</li>
 *   <li>materiale che ripara i pezzi Rottame alla stazione (station.repairMaterialScrap): l'id di un oggetto nella
 *       forma spazio:percorso di tools/gen_data.py, al piu' {@link #MAX_ITEM_ID_LENGTH} caratteri; nullo, fuori
 *       forma o piu' lungo torna al default. Che l'oggetto esista lo controlla il server al suo avvio (design M4
 *       §19.4, scelta 10).</li>
 *   <li>parte della durata massima che un'unita' di materiale ripara alla stazione (station.repairUnitFraction):
 *       sopra 0 e al piu' 1; a differenza delle frazioni in [0, 1] qui sopra non si porta al limite: 0, un valore
 *       negativo o oltre 1, NaN o infinito torna al default.</li>
 *   <li>tinte per ogni regione che cambia, nella verniciatura e nei preset (station.paintDyesPerRegion,
 *       station.presetDyesPerRegion): fra 0, gratis per tutti, e {@link #MAX_DYES_PER_REGION}, estremi compresi; fuori
 *       tornano al default (design M4 §21.6).</li>
 *   <li>costi di cio' che si costruisce alla stazione (station.buildCosts): una voce che manca vale il costo della
 *       mod, senza messaggi. Una che c'e' ha al piu' {@link BuildCost#MAX_LINES} materiali diversi, ognuno con un id
 *       nella forma di station.repairMaterialScrap e da 1 a {@link BuildCost#MAX_COUNT} oggetti; nessun materiale vuol
 *       dire gratis. Con un difetto qualunque si toglie intera, cioe' vale il costo della mod, con un messaggio solo;
 *       una che la mod non conosce si salta, con il suo messaggio (design moduli §6).</li>
 * </ul>
 *
 * <p>I limiti superiori tengono i conti della parte 3c lontani dal trabocco: con questi tetti i prodotti che il
 * codice calcola (secondi di attesa in tick, capacita' e cariche sommate) restano sotto {@code Integer.MAX_VALUE}, e
 * quelli che possono superarlo (i millesimi di RE di un tick, con i moltiplicatori al massimo) si calcolano in
 * {@code long}. Un file scritto a mano con un numero enorme non arriva mai a quei conti.
 *
 * <p>I messaggi sono in inglese (finiscono nei log dei server) e iniziano con il percorso del campo.
 */
public final class ConfigValidation {

    private static final double SHARE_TOLERANCE = 1e-9;

    /**
     * La forma dell'id di un oggetto, {@code spazio:percorso}: la stessa espressione di {@code tools/gen_data.py}, che
     * la usa per gli id dei dati che scrive.
     */
    private static final Pattern ITEM_ID = Pattern.compile("[a-z0-9_.-]+:[a-z0-9_./-]+");

    /** Capacita' massima della cella, in RE. */
    public static final int MAX_CELL_CAPACITY = 1_000_000;
    /** Consumo al secondo, costo di un salto o di un modulo, RE al secondo del caricatore: valore massimo. */
    public static final int MAX_RATE = 100_000;
    /** RE massimi per una polvere di redstone nel caricatore. */
    public static final int MAX_RE_PER_REDSTONE = 1_000_000;
    /** Secondi massimi di attesa per il cambio cella e per l'uscita dal telaio. */
    public static final int MAX_HOLD_SECONDS = 30;
    /** Moltiplicatore massimo (consumo con il torso rotto, protezione dei livelli, i tre del telaio pesante). */
    public static final double MAX_MULTIPLIER = 10.0;
    /** Distanza minima, in blocchi, a cui la stazione trova un telaio. */
    public static final double MIN_REACH_BLOCKS = 0.5;
    /** Distanza massima, in blocchi, a cui la stazione trova un telaio. */
    public static final double MAX_REACH_BLOCKS = 8.0;
    /** Tinte massime per una regione che cambia, nella verniciatura e nei preset della stazione. */
    public static final int MAX_DYES_PER_REGION = 64;
    /**
     * Caratteri massimi dell'id di un oggetto nella config ({@code station.repairMaterialScrap} e i materiali di
     * {@code station.buildCosts}): la chiave di traduzione che il gioco ne fa ({@code item.} o {@code block.} davanti,
     * un punto al posto dei due punti) ne ha al piu' 100, il tetto di un testo in una risposta della stazione (design
     * M4 §19.3).
     */
    public static final int MAX_ITEM_ID_LENGTH = 94;
    /** Com'e' l'id di un oggetto che va bene ({@link #isItemId}), per i messaggi. */
    private static final String ITEM_ID_RULE = "must be namespace:path, at most " + MAX_ITEM_ID_LENGTH
            + " characters";

    /** Esito: elenco delle correzioni (vuoto se la config era valida) e la config normalizzata (nuova istanza). */
    public record ValidationResult(List<String> problems, ExoframesConfig normalized) {
        public ValidationResult {
            problems = List.copyOf(problems);
        }
    }

    private ConfigValidation() {}

    public static ValidationResult validate(ExoframesConfig input) {
        List<String> problems = new ArrayList<>();
        ExoframesConfig defaults = ExoframesConfig.defaults();
        ExoframesConfig out = new ExoframesConfig();
        if (input == null) {
            problems.add("config: missing, using defaults");
            return new ValidationResult(problems, out);
        }
        Ctx c = new Ctx(problems);

        if (present(input.energy, "energy", c)) {
            ExoframesConfig.Energy in = input.energy;
            ExoframesConfig.Energy d = defaults.energy;
            ExoframesConfig.Energy o = out.energy;
            o.cellCapacity = c.positive("energy.cellCapacity", in.cellCapacity, d.cellCapacity, MAX_CELL_CAPACITY);
            // Consumi: 0 ammesso. cellCapacity, chargerRePerRedstone e chargerRePerSecond restano > 0 (0 non ha
            // senso).
            o.idlePerSecond = c.nonNegative("energy.idlePerSecond", in.idlePerSecond, d.idlePerSecond, MAX_RATE);
            o.walkPerSecond = c.nonNegative("energy.walkPerSecond", in.walkPerSecond, d.walkPerSecond, MAX_RATE);
            o.sprintPerSecond =
                    c.nonNegative("energy.sprintPerSecond", in.sprintPerSecond, d.sprintPerSecond, MAX_RATE);
            o.jumpCost = c.nonNegative("energy.jumpCost", in.jumpCost, d.jumpCost, MAX_RATE);
            o.lowThreshold = c.unit("energy.lowThreshold", in.lowThreshold, d.lowThreshold);
            o.emptySpeedMultiplier = c.unit("energy.emptySpeedMultiplier", in.emptySpeedMultiplier, d.emptySpeedMultiplier);
            o.emptyProtectionMultiplier =
                    c.unit("energy.emptyProtectionMultiplier", in.emptyProtectionMultiplier, d.emptyProtectionMultiplier);
            o.chargerRePerRedstone = c.positive("energy.chargerRePerRedstone", in.chargerRePerRedstone,
                    d.chargerRePerRedstone, MAX_RE_PER_REDSTONE);
            o.chargerRePerSecond =
                    c.positive("energy.chargerRePerSecond", in.chargerRePerSecond, d.chargerRePerSecond, MAX_RATE);
            o.cellSwapSeconds =
                    c.nonNegative("energy.cellSwapSeconds", in.cellSwapSeconds, d.cellSwapSeconds, MAX_HOLD_SECONDS);
        }

        if (present(input.damage, "damage", c)) {
            ExoframesConfig.Damage in = input.damage;
            ExoframesConfig.Damage d = defaults.damage;
            ExoframesConfig.Damage o = out.damage;
            o.primaryShare = c.unit("damage.primaryShare", in.primaryShare, d.primaryShare);
            o.repairKitFraction = c.unit("damage.repairKitFraction", in.repairKitFraction, d.repairKitFraction);
            o.brokenTorsoConsumptionMultiplier = c.atLeastOne(
                    "damage.brokenTorsoConsumptionMultiplier", in.brokenTorsoConsumptionMultiplier,
                    d.brokenTorsoConsumptionMultiplier, MAX_MULTIPLIER);
            o.brokenLegSpeedPenalty = c.unit("damage.brokenLegSpeedPenalty", in.brokenLegSpeedPenalty, d.brokenLegSpeedPenalty);
        }

        if (present(input.pieces, "pieces", c)) {
            validateShares(input.pieces.shares, out.pieces.shares, c);
            if (presentMap(input.pieces.baseModuleSlots, "pieces.baseModuleSlots", c)) {
                for (PieceSlot slot : PieceSlot.values()) {
                    int def = defaults.pieces.baseModuleSlots.get(slot);
                    out.pieces.baseModuleSlots.put(slot,
                            c.nonNegative("pieces.baseModuleSlots." + slot, input.pieces.baseModuleSlots.get(slot), def));
                }
            }
        }

        if (present(input.tiers, "tiers", c)) {
            if (presentMap(input.tiers.maxDurability, "tiers.maxDurability", c)) {
                for (Tier tier : Tier.values()) {
                    int def = defaults.tiers.maxDurability.get(tier);
                    // > 0: un pezzo con durabilita' massima 0 nascerebbe rotto.
                    out.tiers.maxDurability.put(tier,
                            c.positive("tiers.maxDurability." + tier, input.tiers.maxDurability.get(tier), def));
                }
            }
            if (presentMap(input.tiers.protectionMultiplier, "tiers.protectionMultiplier", c)) {
                for (Tier tier : Tier.values()) {
                    double def = defaults.tiers.protectionMultiplier.get(tier);
                    out.tiers.protectionMultiplier.put(tier, c.positive("tiers.protectionMultiplier." + tier,
                            input.tiers.protectionMultiplier.get(tier), def, MAX_MULTIPLIER));
                }
            }
        }

        if (present(input.modules, "modules", c)) {
            ExoframesConfig.Modules in = input.modules;
            ExoframesConfig.Modules d = defaults.modules;
            ExoframesConfig.Modules o = out.modules;
            validateCosts("modules.costPerSecond", in.costPerSecond, d.costPerSecond, o.costPerSecond, c);
            validateCosts("modules.costPerUse", in.costPerUse, d.costPerUse, o.costPerUse, c);
            o.jetpackMaxSeconds = c.positive("modules.jetpackMaxSeconds", in.jetpackMaxSeconds, d.jetpackMaxSeconds);
            o.shockwaveMinFallBlocks =
                    c.nonNegative("modules.shockwaveMinFallBlocks", in.shockwaveMinFallBlocks, d.shockwaveMinFallBlocks);
            o.servosSpeedBonus = c.unit("modules.servosSpeedBonus", in.servosSpeedBonus, d.servosSpeedBonus);
            o.bladeBonusDamage = c.nonNegative("modules.bladeBonusDamage", in.bladeBonusDamage, d.bladeBonusDamage);
        }

        if (present(input.frame, "frame", c)) {
            ExoframesConfig.Frame in = input.frame;
            ExoframesConfig.Frame d = defaults.frame;
            ExoframesConfig.Frame o = out.frame;
            o.baseSpeedPenalty = c.unit("frame.baseSpeedPenalty", in.baseSpeedPenalty, d.baseSpeedPenalty);
            o.knockbackResistance = c.unit("frame.knockbackResistance", in.knockbackResistance, d.knockbackResistance);
            o.exitHoldSeconds =
                    c.nonNegative("frame.exitHoldSeconds", in.exitHoldSeconds, d.exitHoldSeconds, MAX_HOLD_SECONDS);
        }

        if (present(input.world, "world", c)) {
            out.world.ruinedVillage = input.world.ruinedVillage;
            out.world.buriedLab = input.world.buriedLab;
            out.world.armoredIllager = input.world.armoredIllager;
            out.world.chestLoot = input.world.chestLoot;
        }

        if (present(input.server, "server", c)) {
            out.server.ownerOnlyFrames = input.server.ownerOnlyFrames;
        }

        if (present(input.station, "station", c)) {
            ExoframesConfig.Station in = input.station;
            ExoframesConfig.Station d = defaults.station;
            ExoframesConfig.Station o = out.station;
            o.reachBlocks = c.between("station.reachBlocks", in.reachBlocks, d.reachBlocks, MIN_REACH_BLOCKS,
                    MAX_REACH_BLOCKS);
            o.repairMaterialScrap = c.itemId("station.repairMaterialScrap", in.repairMaterialScrap,
                    d.repairMaterialScrap);
            o.repairUnitFraction =
                    c.positive("station.repairUnitFraction", in.repairUnitFraction, d.repairUnitFraction, 1.0);
            o.paintDyesPerRegion = c.nonNegative("station.paintDyesPerRegion", in.paintDyesPerRegion,
                    d.paintDyesPerRegion, MAX_DYES_PER_REGION);
            o.presetDyesPerRegion = c.nonNegative("station.presetDyesPerRegion", in.presetDyesPerRegion,
                    d.presetDyesPerRegion, MAX_DYES_PER_REGION);
            validateBuildCosts("station.buildCosts", in.buildCosts, o.buildCosts, c);
        }

        if (present(input.heavy, "heavy", c)) {
            ExoframesConfig.Heavy in = input.heavy;
            ExoframesConfig.Heavy d = defaults.heavy;
            ExoframesConfig.Heavy o = out.heavy;
            o.protectionMultiplier = c.positive("heavy.protectionMultiplier", in.protectionMultiplier,
                    d.protectionMultiplier, MAX_MULTIPLIER);
            o.consumptionMultiplier = c.positive("heavy.consumptionMultiplier", in.consumptionMultiplier,
                    d.consumptionMultiplier, MAX_MULTIPLIER);
            o.speedPenaltyMultiplier = c.positive("heavy.speedPenaltyMultiplier", in.speedPenaltyMultiplier,
                    d.speedPenaltyMultiplier, MAX_MULTIPLIER);
        }

        return new ValidationResult(problems, out);
    }

    /** {@code out} parte gia' dai default: viene sovrascritta solo se le quote in ingresso sono utilizzabili. */
    private static void validateShares(Map<PieceSlot, Double> in, EnumMap<PieceSlot, Double> out, Ctx c) {
        if (!presentMap(in, "pieces.shares", c)) {
            return;
        }
        EnumMap<PieceSlot, Double> shares = new EnumMap<>(PieceSlot.class);
        double sum = 0.0;
        for (PieceSlot slot : PieceSlot.values()) {
            Double v = in.get(slot);
            double def = slot.protectionShare();
            double share;
            if (v == null) {
                c.problems.add("pieces.shares." + slot + ": missing, using default " + def);
                share = def;
            } else if (!Double.isFinite(v) || v < 0.0) {
                c.problems.add("pieces.shares." + slot + ": " + v
                        + " is invalid (must be finite and >= 0), using default " + def);
                share = def;
            } else {
                share = v;
            }
            shares.put(slot, share);
            sum += share;
        }
        if (!Double.isFinite(sum) || sum <= 0.0) {
            // Somma 0 (tutte nulle) o +inf (quote enormi in overflow): normalizzare darebbe quote nulle.
            c.problems.add("pieces.shares: sum is " + sum + " (must be finite and > 0), restoring default shares");
            return; // out contiene gia' i default
        }
        if (Math.abs(sum - 1.0) > SHARE_TOLERANCE) {
            c.problems.add("pieces.shares: sum is " + sum + " instead of 1, shares normalized to sum 1");
            for (PieceSlot slot : PieceSlot.values()) {
                shares.put(slot, shares.get(slot) / sum);
            }
        }
        out.putAll(shares);
    }

    /**
     * I moduli presenti nei default devono avere un costo &gt;= 0 (0 ammesso: modulo gratuito) e &lt;=
     * {@link #MAX_RATE}; le voci in piu'
     * (moduli senza quel tipo di costo) vengono scartate con un messaggio. {@code out} parte gia' dai default.
     */
    private static void validateCosts(String name, Map<ModuleType, Integer> in, Map<ModuleType, Integer> defaults,
            EnumMap<ModuleType, Integer> out, Ctx c) {
        if (!presentMap(in, name, c)) {
            return;
        }
        for (ModuleType type : ModuleType.values()) {
            Integer def = defaults.get(type);
            Integer v = in.get(type);
            if (def != null) {
                out.put(type, c.nonNegative(name + "." + type, v, def, MAX_RATE));
            } else if (v != null && v != 0) {
                c.problems.add(name + "." + type + ": this module has no such cost, value " + v + " ignored");
            }
        }
    }

    /**
     * I costi di cio' che si costruisce alla stazione (design moduli §6): in {@code out}, che nasce vuota, passano
     * copiate le voci che la mod conosce ({@link BuildCosts#keys()}) e che vanno bene per intero, anche senza materiali
     * (gratis). Una voce che manca da {@code out} vale il costo della mod.
     */
    private static void validateBuildCosts(String name, Map<String, List<ExoframesConfig.CostLine>> in,
            Map<String, List<ExoframesConfig.CostLine>> out, Ctx c) {
        if (!presentMap(in, name, c)) {
            return;
        }
        in.forEach((key, lines) -> {
            if (!BuildCosts.keys().contains(key)) {
                c.problems.add(name + "." + key + ": unknown entry, ignored");
                return;
            }
            Optional<String> problem = costProblem(lines);
            if (problem.isPresent()) {
                c.problems.add(name + "." + key + ": " + problem.get() + ", using the mod's own cost");
                return;
            }
            out.put(key, lines.stream().map(line -> new ExoframesConfig.CostLine(line.item, line.count)).toList());
        });
    }

    /** Che cosa non va nei materiali di una voce, il primo difetto che si trova; vuoto se va bene. */
    private static Optional<String> costProblem(List<ExoframesConfig.CostLine> lines) {
        if (lines == null) {
            return Optional.of("missing");
        }
        if (lines.size() > BuildCost.MAX_LINES) {
            return Optional.of(lines.size() + " materials are too many (must be at most " + BuildCost.MAX_LINES + ")");
        }
        Set<String> items = new HashSet<>();
        for (ExoframesConfig.CostLine line : lines) {
            if (line == null || line.item == null) { // una virgola di troppo in fondo alla lista da' un materiale null
                return Optional.of("a material has no item");
            }
            if (!isItemId(line.item)) {
                return Optional.of(line.item + " is invalid (" + ITEM_ID_RULE + ")");
            }
            if (!items.add(line.item)) {
                return Optional.of(line.item + " is listed twice");
            }
            if (line.count < 1 || line.count > BuildCost.MAX_COUNT) {
                return Optional.of("count " + line.count + " of " + line.item + " is invalid (must be between 1 and "
                        + BuildCost.MAX_COUNT + ")");
            }
        }
        return Optional.empty();
    }

    /**
     * Vero se il testo ha la forma dell'id di un oggetto: {@link #ITEM_ID} per intero e al piu'
     * {@link #MAX_ITEM_ID_LENGTH} caratteri. Che l'oggetto esista non lo puo' dire il core.
     */
    private static boolean isItemId(String v) {
        return v.length() <= MAX_ITEM_ID_LENGTH && ITEM_ID.matcher(v).matches();
    }

    private static boolean present(Object section, String name, Ctx c) {
        if (section == null) {
            c.problems.add(name + ": section missing, using defaults");
            return false;
        }
        return true;
    }

    private static boolean presentMap(Map<?, ?> map, String name, Ctx c) {
        if (map == null) {
            c.problems.add(name + ": missing, using defaults");
            return false;
        }
        return true;
    }

    /** Raccoglie i messaggi; ogni metodo restituisce il valore corretto. */
    private record Ctx(List<String> problems) {

        int positive(String name, Integer v, int def) {
            if (v == null) {
                problems.add(name + ": missing, using default " + def);
                return def;
            }
            if (v <= 0) {
                problems.add(name + ": " + v + " is invalid (must be > 0), using default " + def);
                return def;
            }
            return v;
        }

        /** Come {@link #positive(String, Integer, int)}, e oltre {@code max} torna al default. */
        int positive(String name, Integer v, int def, int max) {
            int value = positive(name, v, def);
            return atMost(name, value, def, max);
        }

        int nonNegative(String name, Integer v, int def) {
            if (v == null) {
                problems.add(name + ": missing, using default " + def);
                return def;
            }
            if (v < 0) {
                problems.add(name + ": " + v + " is invalid (must be >= 0), using default " + def);
                return def;
            }
            return v;
        }

        /** Come {@link #nonNegative(String, Integer, int)}, e oltre {@code max} torna al default. */
        int nonNegative(String name, Integer v, int def, int max) {
            int value = nonNegative(name, v, def);
            return atMost(name, value, def, max);
        }

        double positive(String name, Double v, double def) {
            if (v == null) {
                problems.add(name + ": missing, using default " + def);
                return def;
            }
            if (!Double.isFinite(v) || v <= 0.0) {
                problems.add(name + ": " + v + " is invalid (must be > 0), using default " + def);
                return def;
            }
            return v;
        }

        /** Come {@link #positive(String, Double, double)}, e oltre {@code max} torna al default. */
        double positive(String name, Double v, double def, double max) {
            double value = positive(name, v, def);
            return atMost(name, value, def, max);
        }

        /** Valore in [0, 1]: fuori intervallo viene clampato, NaN torna al default. */
        double unit(String name, double v, double def) {
            if (Double.isNaN(v)) {
                problems.add(name + ": NaN is invalid, using default " + def);
                return def;
            }
            if (v < 0.0 || v > 1.0) {
                double clamped = Math.max(0.0, Math.min(1.0, v));
                problems.add(name + ": " + v + " is outside [0, 1], clamped to " + clamped);
                return clamped;
            }
            return v;
        }

        /** Moltiplicatore che non puo' ridurre: sotto 1 viene portato a 1, NaN/infinito torna al default. */
        double atLeastOne(String name, double v, double def) {
            if (!Double.isFinite(v)) {
                problems.add(name + ": " + v + " is invalid, using default " + def);
                return def;
            }
            if (v < 1.0) {
                problems.add(name + ": " + v + " is below 1, clamped to 1.0");
                return 1.0;
            }
            return v;
        }

        /** Come {@link #atLeastOne(String, double, double)}, e oltre {@code max} torna al default. */
        double atLeastOne(String name, double v, double def, double max) {
            double value = atLeastOne(name, v, def);
            return atMost(name, value, def, max);
        }

        /** Valore in [{@code min}, {@code max}], estremi compresi: fuori, NaN o infinito torna al default. */
        double between(String name, double v, double def, double min, double max) {
            if (!Double.isFinite(v) || v < min || v > max) {
                problems.add(name + ": " + v + " is invalid (must be between " + min + " and " + max
                        + "), using default " + def);
                return def;
            }
            return v;
        }

        /** L'id di un oggetto ({@link #isItemId}): assente o fuori forma torna al default. */
        String itemId(String name, String v, String def) {
            if (v == null) {
                problems.add(name + ": missing, using default " + def);
                return def;
            }
            if (!isItemId(v)) {
                problems.add(name + ": " + v + " is invalid (" + ITEM_ID_RULE + "), using default " + def);
                return def;
            }
            return v;
        }

        /**
         * Il valore gia' corretto dai controlli inferiori, o il default se supera {@code max}. Il default non supera
         * mai il limite, quindi un valore tornato al default per un altro motivo passa senza un secondo messaggio.
         */
        int atMost(String name, int v, int def, int max) {
            if (v > max) {
                problems.add(name + ": " + v + " is invalid (must be <= " + max + "), using default " + def);
                return def;
            }
            return v;
        }

        /** Come {@link #atMost(String, int, int, int)} per i valori decimali. */
        double atMost(String name, double v, double def, double max) {
            if (v > max) {
                problems.add(name + ": " + v + " is invalid (must be <= " + max + "), using default " + def);
                return def;
            }
            return v;
        }
    }
}
