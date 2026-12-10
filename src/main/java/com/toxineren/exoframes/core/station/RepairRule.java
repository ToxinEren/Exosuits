package com.toxineren.exoframes.core.station;

import com.toxineren.exoframes.core.armor.Piece;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.armor.Tier;
import com.toxineren.exoframes.core.frame.FrameState;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Le regole della riparazione (design M4 §5.8 e §19.2), in Java puro e uguali sui due lati: il server le applica ai
 * pulsanti "Ripara" e "Tutto" della stazione e al kit, e la schermata ne fa stati, etichette e suggerimenti dei suoi
 * widget dai dati della vista ({@link StationView#repairNeeds}), senza la propria config.
 * <ul>
 * <li><b>Un'unita'</b> di materiale vale {@code max(1, round(massimo * frazione))} punti e mai piu' del massimo
 * ({@link #unitPoints(int, double)}): l'arrotondamento all'intero piu' vicino, non il troncamento dell'incudine (a
 * 650 punti 163 contro 162, design M4 §19.2, punto 1), e almeno un punto, cosi' nulla si paga per niente (design M4
 * §19.4, scelta 7).</li>
 * <li><b>Alla stazione si ripara</b> solo un pezzo di un livello che ha un materiale ({@link #hasMaterial}: in M4 il
 * solo Rottame); per gli altri un'unita' vale 0 punti, e "Ripara" e "Tutto" li saltano (scelta 11). Il kit ripara
 * ogni livello ({@link #kitPoints}).</li>
 * <li><b>I bisogni della scelta</b> ({@link #needs}): il pezzo dello slot scelto, se e' montato; nessuno per la cella;
 * ogni pezzo montato con "Tutti", nell'ordine di {@link PieceSlot}. {@link #check} dice se un pulsante puo' agire:
 * nulla da riparare, tutto al massimo, niente materiale, oppure pronto (scelte 4 e 5).</li>
 * <li><b>"Ripara"</b> ({@link #one}) da' un'unita' a ogni bisogno riparabile sotto il massimo, <b>"Tutto"</b>
 * ({@link #all}) le unita' che lo portano al massimo, per eccesso: tutti e due nell'ordine dei bisogni finche' il
 * materiale basta, e nessun pezzo riceve piu' punti di quelli che gli mancano.</li>
 * <li><b>Il pezzo messo peggio</b>, quello del kit ({@link #worst}): la durata relativa piu' bassa, a prodotti
 * incrociati in {@code long} (design M4 §19.2, punto 4).</li>
 * </ul>
 * I conti sono in {@code long}: "Tutto" con "Tutti" su sei pezzi da {@code Integer.MAX_VALUE} non trabocca, e i
 * punti di un pezzo stanno in un {@code int} perche' non passano mai quelli che gli mancano (scelta 7).
 */
public final class RepairRule {
    /**
     * Un pezzo montato visto dalle regole: lo slot, la durata, la durata massima e i punti che un'unita' di materiale
     * gli da' alla stazione (0 se li' non si ripara).
     *
     * @throws NullPointerException se lo slot e' null
     * @throws IllegalArgumentException se la durata massima non e' positiva, o la durata o i punti di un'unita' non
     *                                  stanno fra 0 e la durata massima
     */
    public record Need(PieceSlot slot, int durability, int maxDurability, int unitPoints) {
        public Need {
            Objects.requireNonNull(slot, "slot must not be null");
            checkPiece(durability, maxDurability, unitPoints);
        }
    }

    /**
     * Il piano di un pulsante: i punti che riceve ogni slot (solo gli slot che ricevono qualcosa, nell'ordine di
     * {@link PieceSlot}, in una mappa non modificabile), le unita' di materiale che costa, quanti pezzi raggiunge
     * (quelli che ricevono almeno un'unita') e quanti bisogni riparabili sono sotto il massimo.
     *
     * @throws NullPointerException se la mappa, una sua chiave o un suo valore sono null
     * @throws IllegalArgumentException se i punti di uno slot non sono positivi, o un conto e' negativo
     */
    public record Plan(Map<PieceSlot, Integer> points, long units, int reached, int belowMax) {
        public Plan {
            Objects.requireNonNull(points, "points must not be null");
            Map<PieceSlot, Integer> copy = new EnumMap<>(PieceSlot.class);
            points.forEach((slot, given) -> {
                Objects.requireNonNull(slot, "piece slot must not be null");
                Objects.requireNonNull(given, "points of " + slot + " must not be null");
                if (given <= 0) {
                    throw new IllegalArgumentException("points of " + slot + " must be > 0: " + given);
                }
                copy.put(slot, given);
            });
            points = Collections.unmodifiableMap(copy);
            if (units < 0 || reached < 0 || belowMax < 0) {
                throw new IllegalArgumentException("units, reached and belowMax must be >= 0: " + units + ", "
                        + reached + ", " + belowMax);
            }
        }
    }

    /** Che cosa dice {@link #check} dei bisogni di una scelta, nell'ordine in cui si guarda. */
    public enum Check {
        /**
         * Nessun bisogno riparabile: la cella o uno slot vuoto scelti, un pezzo senza materiale, "Tutti" senza pezzi
         * riparabili.
         */
        NO_TARGET,
        /** Ogni bisogno riparabile e' al massimo. */
        FULL,
        /** Qualcosa da riparare, ma nessuna unita' di materiale. */
        NO_MATERIAL,
        /** Qualcosa da riparare e almeno un'unita' di materiale. */
        READY
    }

    private RepairRule() {
    }

    /**
     * Vero se i pezzi del livello si riparano alla stazione, cioe' se il livello ha un materiale nella config: in M4
     * solo il Rottame, con {@code station.repairMaterialScrap} (design M4 §19.4, scelta 11).
     *
     * @throws NullPointerException se il livello e' null
     */
    public static boolean hasMaterial(Tier tier) {
        return Objects.requireNonNull(tier, "tier must not be null") == Tier.SCRAP;
    }

    /**
     * I punti di un'unita' su un pezzo con la durata massima data: {@code max(1, round(maxDurability * fraction))}, in
     * {@code long} e mai oltre il massimo. La stazione usa {@code station.repairUnitFraction}, il kit
     * {@code damage.repairKitFraction}, che a 0 ripara comunque un punto (design M4 §19.4, scelta 7).
     *
     * @throws IllegalArgumentException se la durata massima non e' positiva, o la frazione non sta in [0, 1] (NaN
     *                                  compreso)
     */
    public static int unitPoints(int maxDurability, double fraction) {
        if (maxDurability <= 0) {
            throw new IllegalArgumentException("maxDurability must be > 0: " + maxDurability);
        }
        checkFraction(fraction);
        long points = Math.round(maxDurability * fraction);
        return (int) Math.min(Math.max(1L, points), maxDurability);
    }

    /**
     * I punti di un'unita' di materiale sul pezzo alla stazione: quelli di {@link #unitPoints(int, double)} sulla sua
     * durata massima se il suo livello ha un materiale ({@link #hasMaterial}), altrimenti 0, cioe' non riparabile li'.
     *
     * @throws NullPointerException se il pezzo e' null
     * @throws IllegalArgumentException se la frazione non sta in [0, 1] (NaN compreso)
     */
    public static int unitPoints(Piece piece, double fraction) {
        Objects.requireNonNull(piece, "piece must not be null");
        checkFraction(fraction);
        return hasMaterial(piece.tier()) ? unitPoints(piece.maxDurability(), fraction) : 0;
    }

    /**
     * Le unita' che portano un pezzo al massimo, per eccesso: l'ultima puo' andare oltre e costa intera, come
     * all'incudine (design M4 §5.8). 0 per un pezzo al massimo o che la stazione non ripara ({@code unitPoints} 0).
     *
     * @throws IllegalArgumentException se la durata massima non e' positiva, o la durata o i punti di un'unita' non
     *                                  stanno fra 0 e la durata massima
     */
    public static long unitsToFull(int durability, int maxDurability, int unitPoints) {
        checkPiece(durability, maxDurability, unitPoints);
        if (unitPoints == 0) {
            return 0;
        }
        long missing = (long) maxDurability - durability;
        return (missing + unitPoints - 1) / unitPoints;
    }

    /**
     * I bisogni dei pezzi montati nello stato, per slot, nell'ordine di {@link PieceSlot}, in una mappa non
     * modificabile: la durata, la durata massima e i punti di un'unita' alla stazione con la frazione data
     * ({@link #unitPoints(Piece, double)}). E' cio' che il server da' a {@link #needs}; lo stato si legge adesso.
     *
     * @throws NullPointerException se lo stato e' null
     * @throws IllegalArgumentException se la frazione non sta in [0, 1] (NaN compreso)
     */
    public static Map<PieceSlot, Need> mounted(FrameState state, double fraction) {
        Objects.requireNonNull(state, "state must not be null");
        checkFraction(fraction);
        Map<PieceSlot, Need> mounted = new EnumMap<>(PieceSlot.class);
        state.pieces().forEach((slot, piece) -> mounted.put(slot, new Need(slot, piece.durability(),
                piece.maxDurability(), unitPoints(piece, fraction))));
        return Collections.unmodifiableMap(mounted);
    }

    /**
     * I bisogni della scelta (design M4 §19.4, scelta 5), presi dai pezzi montati: per uno slot (0-5) il suo pezzo,
     * se e' montato; per la cella ({@link StationView#SELECT_CELL}) nessuno; per "Tutti"
     * ({@link StationView#SELECT_ALL}) ogni pezzo montato, nell'ordine di {@link PieceSlot}. I bisogni che la stazione
     * non ripara (0 punti di un'unita') restano nella lista: le regole li saltano.
     *
     * @throws NullPointerException se la mappa e' null
     * @throws IllegalArgumentException se la scelta non sta fra 0 e {@link StationView#SELECT_ALL}
     */
    public static List<Need> needs(int selection, Map<PieceSlot, Need> mounted) {
        Objects.requireNonNull(mounted, "mounted must not be null");
        if (selection < 0 || selection > StationView.SELECT_ALL) {
            throw new IllegalArgumentException("selection must be in [0, " + StationView.SELECT_ALL + "]: "
                    + selection);
        }
        if (selection == StationView.SELECT_CELL) {
            return List.of();
        }
        if (selection != StationView.SELECT_ALL) {
            Need need = mounted.get(PieceSlot.values()[selection]);
            return need == null ? List.of() : List.of(need);
        }
        List<Need> all = new ArrayList<>();
        for (PieceSlot slot : PieceSlot.values()) {
            Need need = mounted.get(slot);
            if (need != null) {
                all.add(need);
            }
        }
        return List.copyOf(all);
    }

    /**
     * Se "Ripara" e "Tutto" possono agire sui bisogni con {@code available} unita' di materiale (in creativa
     * {@code Long.MAX_VALUE}), guardato in quest'ordine (design M4 §19.4, scelte 4 e 5): {@link Check#NO_TARGET} se
     * nessun bisogno e' riparabile; {@link Check#FULL} se ogni bisogno riparabile e' al massimo;
     * {@link Check#NO_MATERIAL} se non c'e' materiale; altrimenti {@link Check#READY}.
     *
     * @throws NullPointerException se la lista o un suo bisogno sono null
     * @throws IllegalArgumentException se {@code available} e' negativo
     */
    public static Check check(List<Need> needs, long available) {
        Objects.requireNonNull(needs, "needs must not be null");
        checkAvailable(available);
        boolean repairable = false;
        boolean belowMax = false;
        for (Need need : needs) {
            if (need.unitPoints() > 0) {
                repairable = true;
                belowMax |= need.durability() < need.maxDurability();
            }
        }
        if (!repairable) {
            return Check.NO_TARGET;
        }
        if (!belowMax) {
            return Check.FULL;
        }
        return available == 0 ? Check.NO_MATERIAL : Check.READY;
    }

    /**
     * Il piano di "Ripara" (il pulsante 24, design M4 §5.8): un'unita' a ogni bisogno riparabile sotto il massimo,
     * nell'ordine dei bisogni, finche' bastano le {@code available} unita'; un pezzo riceve i punti di un'unita', ma
     * mai piu' di quelli che gli mancano. I bisogni sono quelli di {@link #needs}, uno per slot.
     *
     * @throws NullPointerException se la lista o un suo bisogno sono null
     * @throws IllegalArgumentException se {@code available} e' negativo
     */
    public static Plan one(List<Need> needs, long available) {
        return plan(needs, available, false);
    }

    /**
     * Il piano di "Tutto" (il pulsante 25, design M4 §5.8): a ogni bisogno riparabile sotto il massimo, nell'ordine dei
     * bisogni, le unita' che lo portano al massimo ({@link #unitsToFull}, per eccesso), finche' bastano le
     * {@code available} unita'; il pezzo a cui ne restano meno prende quelle che restano. Un pezzo riceve
     * {@code min(unita' * punti di un'unita', punti che mancano)}. I bisogni sono quelli di {@link #needs}, uno per
     * slot.
     *
     * @throws NullPointerException se la lista o un suo bisogno sono null
     * @throws IllegalArgumentException se {@code available} e' negativo
     */
    public static Plan all(List<Need> needs, long available) {
        return plan(needs, available, true);
    }

    /**
     * Il pezzo messo peggio, quello che ripara il kit (design M4 §5.8 e §19.2, punto 4): fra i pezzi sotto il massimo
     * la durata relativa piu' bassa, confrontata a prodotti incrociati in {@code long} ({@code a/A < b/B} se
     * {@code a * B < b * A}: in virgola mobile due quote vicine a {@code Integer.MAX_VALUE} sarebbero lo stesso
     * numero), a parita' il primo nell'ordine di {@link PieceSlot}; cosi' un pezzo rotto vince su ogni pezzo che non
     * lo e'. Vuoto se nessun pezzo e' sotto il massimo.
     *
     * @throws NullPointerException se la mappa e' null
     */
    public static Optional<PieceSlot> worst(Map<PieceSlot, Piece> pieces) {
        Objects.requireNonNull(pieces, "pieces must not be null");
        PieceSlot worst = null;
        Piece worstPiece = null;
        for (PieceSlot slot : PieceSlot.values()) {
            Piece piece = pieces.get(slot);
            if (piece != null && piece.durability() < piece.maxDurability()
                    && (worstPiece == null || lowerShare(piece, worstPiece))) {
                worst = slot;
                worstPiece = piece;
            }
        }
        return Optional.ofNullable(worst);
    }

    /**
     * I punti che il kit da' al pezzo (design M4 §5.8): quelli di un'unita' sulla sua durata massima con la frazione
     * del kit ({@link #unitPoints(int, double)}, per ogni livello: il kit non ha un materiale per livello, design M4
     * §19.4, scelta 11), ma mai piu' di quelli che gli mancano; 0 per un pezzo al massimo.
     *
     * @throws NullPointerException se il pezzo e' null
     * @throws IllegalArgumentException se la frazione non sta in [0, 1] (NaN compreso)
     */
    public static int kitPoints(Piece piece, double fraction) {
        Objects.requireNonNull(piece, "piece must not be null");
        return Math.min(unitPoints(piece.maxDurability(), fraction), piece.maxDurability() - piece.durability());
    }

    /** Il piano di {@link #one} ({@code toFull} falso: un'unita' a pezzo) o di {@link #all} (fino al massimo). */
    private static Plan plan(List<Need> needs, long available, boolean toFull) {
        Objects.requireNonNull(needs, "needs must not be null");
        checkAvailable(available);
        Map<PieceSlot, Integer> points = new EnumMap<>(PieceSlot.class);
        long units = 0;
        int belowMax = 0;
        for (Need need : needs) {
            if (need.unitPoints() == 0 || need.durability() == need.maxDurability()) {
                continue;
            }
            belowMax++;
            long wanted = toFull ? unitsToFull(need.durability(), need.maxDurability(), need.unitPoints()) : 1;
            long given = Math.min(wanted, available - units);
            if (given > 0) {
                long missing = (long) need.maxDurability() - need.durability();
                points.put(need.slot(), (int) Math.min(given * need.unitPoints(), missing));
                units += given;
            }
        }
        return new Plan(points, units, points.size(), belowMax);
    }

    /** Vero se la durata relativa di {@code a} e' minore di quella di {@code b}, a prodotti incrociati in long. */
    private static boolean lowerShare(Piece a, Piece b) {
        return (long) a.durability() * b.maxDurability() < (long) b.durability() * a.maxDurability();
    }

    private static void checkPiece(int durability, int maxDurability, int unitPoints) {
        if (maxDurability <= 0) {
            throw new IllegalArgumentException("maxDurability must be > 0: " + maxDurability);
        }
        if (durability < 0 || durability > maxDurability) {
            throw new IllegalArgumentException("durability must be in [0, " + maxDurability + "]: " + durability);
        }
        if (unitPoints < 0 || unitPoints > maxDurability) {
            throw new IllegalArgumentException("unitPoints must be in [0, " + maxDurability + "]: " + unitPoints);
        }
    }

    private static void checkFraction(double fraction) {
        if (!(fraction >= 0.0 && fraction <= 1.0)) {
            throw new IllegalArgumentException("fraction must be in [0, 1]: " + fraction);
        }
    }

    private static void checkAvailable(long available) {
        if (available < 0) {
            throw new IllegalArgumentException("available must be >= 0: " + available);
        }
    }
}
