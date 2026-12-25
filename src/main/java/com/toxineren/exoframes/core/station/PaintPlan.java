package com.toxineren.exoframes.core.station;

import com.toxineren.exoframes.core.armor.Appearance;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.frame.FrameBuild;
import com.toxineren.exoframes.core.frame.FrameState;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;

/**
 * Il piano di un clic su una tinta, sul colore del livello o su un preset (design M4 §21.3), in Java puro e uguale sui
 * due lati: il server lo applica e lo fa pagare, la schermata ne fa il velo delle tinte, la riga dei costi e il colore
 * in prova. Cio' che si vede prima di pagare e' cio' che si compra.
 * <ul>
 * <li><b>Che cosa cambia</b> ({@code after}): i colori nuovi dei soli slot che cambiano, nell'ordine di
 * {@link PieceSlot}. Si guardano il pezzo scelto, o tutti quelli montati con "All", nella regione data
 * ({@link #paint}); di un preset gli slot che hanno una coppia e un pezzo, nelle due regioni ({@link #preset}). Una
 * regione che quella corporatura non ha ({@link PaintRegions}) o che ha gia' quel colore non cambia e non costa.</li>
 * <li><b>Quanto costa</b> ({@code costs}): {@code dyesPerRegion} tinte del colore d'arrivo per ogni regione che cambia,
 * una voce per tinta, nell'ordine di {@link DyePalette}; con 0 nessuna voce. Tornare al colore del livello e'
 * gratis.</li>
 * <li><b>Un colore che nessuna tinta fa</b> ({@code notADye}), in una regione che cambierebbe, non si puo' pagare,
 * nemmeno se le tinte costano 0.</li>
 * <li><b>Tutto o niente</b> ({@link #check}): se le tinte non bastano per tutto il clic nulla cambia. Di quella che
 * manca si dice quante ne vuole tutto il clic ({@link #firstMissing}).</li>
 * </ul>
 *
 * @throws NullPointerException se la mappa, la lista o un loro elemento sono null
 * @throws IllegalArgumentException se i costi non sono nell'ordine della tavolozza, uno per tinta
 */
public record PaintPlan(Map<PieceSlot, Colors> after, List<Cost> costs, boolean notADye) {
    /**
     * Le tinte di un colore che il clic vuole in tutto: l'indice in {@link DyePalette} e quante.
     *
     * @throws IllegalArgumentException se l'indice non sta fra 0 e 15, o le tinte non sono almeno una
     */
    public record Cost(int dye, int units) {
        public Cost {
            if (dye < 0 || dye >= DyePalette.DYES) {
                throw new IllegalArgumentException("dye must be in [0, " + (DyePalette.DYES - 1) + "]: " + dye);
            }
            if (units <= 0) {
                throw new IllegalArgumentException("units must be > 0: " + units);
            }
        }
    }

    /** Che cosa dice {@link #check} del piano, nell'ordine in cui si guarda. */
    public enum Check {
        /**
         * Nessuna regione cambia: il colore c'e' gia', la cella o uno slot vuoto scelti, "All" senza pezzi, il
         * secondario di una gamba che non ce l'ha, un preset vuoto.
         */
        NOTHING,
        /** Una regione prenderebbe un colore che nessuna tinta fa: il clic si rifiuta tutto. */
        NOT_A_DYE,
        /** Le tinte non bastano per tutto il clic: quale manca lo dice {@link #firstMissing}. */
        MISSING,
        /** Qualcosa cambia, e si paga o e' gratis. */
        READY
    }

    public PaintPlan {
        after = Colors.copyOf(Objects.requireNonNull(after, "after must not be null"));
        costs = List.copyOf(Objects.requireNonNull(costs, "costs must not be null"));
        for (int i = 1; i < costs.size(); i++) {
            if (costs.get(i).dye() <= costs.get(i - 1).dye()) {
                throw new IllegalArgumentException("costs must follow the palette, one for each dye: " + costs);
            }
        }
    }

    /**
     * I colori dei pezzi montati nello stato, nell'ordine di {@link PieceSlot}, in una mappa non modificabile: cio' che
     * il server da' a {@link #paint} e a {@link #preset}, e i colori che un preset salva. Lo stato si legge adesso.
     *
     * @throws NullPointerException se lo stato e' null
     */
    public static Map<PieceSlot, Colors> mounted(FrameState state) {
        Objects.requireNonNull(state, "state must not be null");
        Map<PieceSlot, Colors> mounted = new EnumMap<>(PieceSlot.class);
        for (PieceSlot slot : state.pieces().keySet()) {
            mounted.put(slot, Colors.of(state.appearance(slot)));
        }
        return Collections.unmodifiableMap(mounted);
    }

    /**
     * Gli slot montati che quella scelta copre, nell'ordine di {@link PieceSlot}: il pezzo scelto (0-5), se e' montato;
     * tutti con {@link StationView#SELECT_ALL}; nessuno con la cella ({@link StationView#SELECT_CELL}). Sono i pezzi
     * che dipinge {@link #paint}, e quelli per cui la schermata accende la vernice.
     *
     * @throws NullPointerException se l'insieme e' null
     * @throws IllegalArgumentException se la scelta non sta fra 0 e {@link StationView#SELECT_ALL}
     */
    public static List<PieceSlot> covered(Set<PieceSlot> mounted, int selection) {
        Objects.requireNonNull(mounted, "mounted must not be null");
        if (selection < 0 || selection > StationView.SELECT_ALL) {
            throw new IllegalArgumentException("selection must be in [0, " + StationView.SELECT_ALL + "]: "
                    + selection);
        }
        return Arrays.stream(PieceSlot.values()).filter(mounted::contains)
                .filter(slot -> selection == StationView.SELECT_ALL || selection == StationView.selectionOf(slot))
                .toList();
    }

    /**
     * Il piano di un clic su una tinta, o sul colore del livello ({@link Appearance#UNPAINTED}): quel colore nella
     * regione data dei pezzi che la scelta copre ({@link #covered}).
     *
     * @throws NullPointerException se la corporatura, la mappa o la regione sono null
     * @throws IllegalArgumentException se la scelta non sta fra 0 e {@link StationView#SELECT_ALL}, il colore non e' un
     *                                  RGB ne' {@link Appearance#UNPAINTED}, o {@code dyesPerRegion} e' negativo
     * @throws ArithmeticException se le tinte di un colore non stanno in un {@code int}
     */
    public static PaintPlan paint(FrameBuild build, Map<PieceSlot, Colors> mounted, int selection, PaintRegion region,
            int colour, int dyesPerRegion) {
        Objects.requireNonNull(mounted, "mounted must not be null");
        Objects.requireNonNull(region, "region must not be null");
        List<PieceSlot> covered = covered(mounted.keySet(), selection);
        Colors.checkColor("paint", colour);
        Map<PieceSlot, Colors> wanted = new EnumMap<>(PieceSlot.class);
        for (PieceSlot slot : covered) {
            wanted.put(slot, mounted.get(slot).with(region, colour));
        }
        return towards(build, mounted, wanted, dyesPerRegion);
    }

    /**
     * Il piano di "applica" su un preset (design M4 §5.10): per ogni slot che ha una coppia e un pezzo montato, i due
     * colori della coppia, nelle regioni che quella corporatura ha.
     *
     * @throws NullPointerException se la corporatura, la mappa o il preset sono null
     * @throws IllegalArgumentException se {@code dyesPerRegion} e' negativo
     * @throws ArithmeticException se le tinte di un colore non stanno in un {@code int}
     */
    public static PaintPlan preset(FrameBuild build, Map<PieceSlot, Colors> mounted, ColorPreset preset,
            int dyesPerRegion) {
        Objects.requireNonNull(mounted, "mounted must not be null");
        Objects.requireNonNull(preset, "preset must not be null");
        return towards(build, mounted, preset.slots(), dyesPerRegion);
    }

    /**
     * Se il clic si puo' fare con le tinte date, una per indice di {@link DyePalette}, guardato in quest'ordine:
     * {@link Check#NOTHING} se nulla cambia; {@link Check#READY} se e' tutto gratis ({@code free}, la creativa);
     * {@link Check#NOT_A_DYE} se un colore non lo fa nessuna tinta; {@link Check#MISSING} se una tinta non basta;
     * altrimenti {@link Check#READY}.
     *
     * @throws NullPointerException se la lista o un suo conto sono null
     * @throws IllegalArgumentException se i conti non sono sedici, o uno e' negativo
     */
    public Check check(List<Integer> have, boolean free) {
        // per prima, anche dove non serve: conti sbagliati si rifiutano sempre
        boolean missing = firstMissing(have).isPresent();
        if (after.isEmpty()) {
            return Check.NOTHING;
        }
        if (free) {
            return Check.READY;
        }
        if (notADye) {
            return Check.NOT_A_DYE;
        }
        return missing ? Check.MISSING : Check.READY;
    }

    /**
     * La prima tinta che non basta, nell'ordine della tavolozza, con il totale che il clic ne vuole: non quante ne
     * mancano. Vuoto se bastano tutte. Non guarda la creativa: quello lo fa {@link #check}.
     *
     * @throws NullPointerException se la lista o un suo conto sono null
     * @throws IllegalArgumentException se i conti non sono sedici, o uno e' negativo
     */
    public Optional<Cost> firstMissing(List<Integer> have) {
        if (have.size() != DyePalette.DYES) {
            throw new IllegalArgumentException("have must hold " + DyePalette.DYES + " counts: " + have.size());
        }
        for (int count : have) {
            if (count < 0) {
                throw new IllegalArgumentException("counts must be >= 0: " + have);
            }
        }
        return costs.stream().filter(cost -> have.get(cost.dye()) < cost.units()).findFirst();
    }

    /**
     * Il piano che porta i pezzi montati ai colori voluti, per gli slot che stanno nelle due mappe. Quali regioni
     * cambiano e quante tinte vogliono si decide solo qui.
     */
    private static PaintPlan towards(FrameBuild build, Map<PieceSlot, Colors> mounted, Map<PieceSlot, Colors> wanted,
            int dyesPerRegion) {
        Objects.requireNonNull(build, "build must not be null");
        if (dyesPerRegion < 0) {
            throw new IllegalArgumentException("dyesPerRegion must be >= 0: " + dyesPerRegion);
        }
        Map<PieceSlot, Colors> after = new EnumMap<>(PieceSlot.class);
        int[] regionsByDye = new int[DyePalette.DYES];
        boolean notADye = false;
        for (PieceSlot slot : PieceSlot.values()) {
            Colors before = mounted.get(slot);
            Colors target = wanted.get(slot);
            if (before == null || target == null) {
                continue;
            }
            Colors changed = before;
            for (PaintRegion region : PaintRegion.values()) {
                int colour = target.get(region);
                boolean present = region == PaintRegion.PRIMARY || PaintRegions.hasSecondary(build, slot);
                if (!present || colour == before.get(region)) {
                    continue;
                }
                changed = changed.with(region, colour);
                if (colour != Appearance.UNPAINTED) {
                    OptionalInt dye = DyePalette.byRgb(colour);
                    if (dye.isPresent()) {
                        regionsByDye[dye.getAsInt()]++;
                    } else {
                        notADye = true;
                    }
                }
            }
            if (!changed.equals(before)) {
                after.put(slot, changed);
            }
        }
        List<Cost> costs = new ArrayList<>();
        for (int dye = 0; dye < DyePalette.DYES; dye++) {
            int units = Math.multiplyExact(regionsByDye[dye], dyesPerRegion);
            if (units > 0) {
                costs.add(new Cost(dye, units));
            }
        }
        return new PaintPlan(after, costs, notADye);
    }
}
