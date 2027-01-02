package com.toxineren.exoframes.compat.client;

import com.toxineren.exoframes.compat.SuitSummary;
import com.toxineren.exoframes.compat.SuitSummary.PieceLook;
import com.toxineren.exoframes.core.armor.Appearance;
import com.toxineren.exoframes.core.armor.PieceCondition;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.armor.Tier;
import com.toxineren.exoframes.core.frame.FrameBuild;
import com.toxineren.exoframes.core.module.MountedModule;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.ToIntFunction;

/**
 * Cio' che il {@link SuitRenderer} disegna, senza tipi di versione: per ogni slot con un pezzo montato lo stato
 * visivo e i due colori gia' risolti, la corporatura del telaio (design exoframe pesante §2.3), da cui il renderer
 * sceglie modello e numeri del disegno, se le luci sono accese ({@code lit}, design exoframe pesante §12.8), i moduli
 * montati sui pezzi e se il visore notturno e' acceso (design moduli §15.3). Uno slot assente e' uno slot senza pezzo,
 * o senza moduli; la mappa dei pezzi vuota e' il telaio nudo. Le mappe sono copie non modificabili, ordinate per slot.
 * Chi costruisce la vista senza corporatura ({@link #SuitView(Map)}, {@link #of}) ha il telaio di oggi;
 * {@link #withBuild} da' un'altra corporatura. Nessuna forma prende la corporatura senza le luci e i moduli: una copia
 * che li dimentica non compila.
 */
public record SuitView(Map<PieceSlot, PieceView> pieces, FrameBuild build, boolean lit,
        Map<PieceSlot, List<MountedModule>> modules, boolean visorOn) {

    public SuitView {
        Objects.requireNonNull(pieces, "pieces must not be null");
        Objects.requireNonNull(build, "build must not be null");
        Map<PieceSlot, PieceView> copy = new EnumMap<>(PieceSlot.class);
        for (Map.Entry<PieceSlot, PieceView> entry : pieces.entrySet()) {
            copy.put(Objects.requireNonNull(entry.getKey(), "slot must not be null"),
                    Objects.requireNonNull(entry.getValue(), "piece view must not be null"));
        }
        pieces = Collections.unmodifiableMap(copy);
        Map<PieceSlot, List<MountedModule>> mounted = new EnumMap<>(PieceSlot.class);
        modules.forEach((slot, on) -> {
            if (!on.isEmpty()) {
                mounted.put(slot, List.copyOf(on));
            }
        });
        modules = Collections.unmodifiableMap(mounted);
    }

    /**
     * La vista dei pezzi dati sul telaio di oggi ({@link FrameBuild#STANDARD}), a luci accese, senza moduli e con il
     * visore spento.
     */
    public SuitView(Map<PieceSlot, PieceView> pieces) {
        this(pieces, FrameBuild.STANDARD, true, Map.of(), false);
    }

    /** La stessa vista, con gli stessi pezzi, le stesse luci e gli stessi moduli, sul telaio della corporatura data. */
    public SuitView withBuild(FrameBuild build) {
        return new SuitView(pieces, build, lit, modules, visorOn);
    }

    /** I moduli montati sul pezzo dello slot, nell'ordine di montaggio; vuota senza pezzo o senza moduli. */
    public List<MountedModule> modules(PieceSlot slot) {
        return modules.getOrDefault(Objects.requireNonNull(slot, "slot must not be null"), List.of());
    }

    /**
     * La vista di un riassunto visivo, sul telaio di oggi: lo stato visivo e' quello della condizione
     * ({@link #visualState}); un colore {@link Appearance#UNPAINTED} prende il colore predefinito del livello del pezzo
     * dalla funzione della sua regione; le luci, i moduli dei pezzi e il visore sono quelli del riassunto. Per un'altra
     * corporatura, {@link #withBuild}.
     */
    public static SuitView of(SuitSummary summary, ToIntFunction<Tier> primaryDefault,
            ToIntFunction<Tier> secondaryDefault) {
        Map<PieceSlot, PieceView> pieces = new EnumMap<>(PieceSlot.class);
        Map<PieceSlot, List<MountedModule>> modules = new EnumMap<>(PieceSlot.class);
        for (Map.Entry<PieceSlot, PieceLook> entry : summary.pieces().entrySet()) {
            PieceLook look = entry.getValue();
            int state = visualState(look.condition());
            int primary = resolve(look.appearance().primary(), look.tier(), primaryDefault);
            int secondary = resolve(look.appearance().secondary(), look.tier(), secondaryDefault);
            pieces.put(entry.getKey(), new PieceView(state, primary, secondary));
            modules.put(entry.getKey(), look.modules());
        }
        return new SuitView(pieces, FrameBuild.STANDARD, summary.lit(), modules, summary.visorOn());
    }

    /**
     * Lo stato visivo di un pezzo nella sua condizione, quello che {@link SuitRenderer} disegna: integro 0,
     * danneggiato 1, critico 2, rotto 3. L'unica corrispondenza fra condizione e stato visivo, per il telaio nel mondo
     * ({@link #of}) e per l'anteprima della stazione.
     */
    public static int visualState(PieceCondition condition) {
        return switch (Objects.requireNonNull(condition, "condition must not be null")) {
            case INTACT -> 0;
            case DAMAGED -> 1;
            case CRITICAL -> 2;
            case BROKEN -> 3;
        };
    }

    private static int resolve(int color, Tier tier, ToIntFunction<Tier> fallback) {
        return color == Appearance.UNPAINTED ? fallback.applyAsInt(tier) : color;
    }

    /**
     * Un pezzo da disegnare: stato visivo in [0, 3] e colori RGB delle regioni primaria e secondaria. Dei colori
     * restano solo i 24 bit RGB (un eventuale canale alfa si scarta), quindi non valgono mai -1.
     */
    public record PieceView(int state, int primaryRgb, int secondaryRgb) {
        public PieceView {
            if (state < 0 || state > 3) {
                throw new IllegalArgumentException("piece state must be in [0, 3]: " + state);
            }
            primaryRgb &= 0xFFFFFF;
            secondaryRgb &= 0xFFFFFF;
        }
    }
}
