package com.toxineren.exoframes.compat;

import com.toxineren.exoframes.core.armor.Appearance;
import com.toxineren.exoframes.core.armor.Piece;
import com.toxineren.exoframes.core.armor.PieceCondition;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.armor.Tier;
import com.toxineren.exoframes.core.energy.EnergyCell;
import com.toxineren.exoframes.core.frame.FrameRules;
import com.toxineren.exoframes.core.frame.FrameState;
import com.toxineren.exoframes.core.module.ModuleType;
import com.toxineren.exoframes.core.module.MountedModule;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Riassunto solo visivo di un telaio indossato: per ogni slot con un pezzo montato, livello, stato visivo, aspetto e
 * moduli, e se le luci della tuta ({@code lit}: cella, spie, vetro della visiera, occhi del pesante) e il visore
 * notturno ({@code visorOn}) sono accesi.
 * Sta nei dati del segnaposto del torso (chiave {@link NbtKeys#VISUAL}, vedi {@link ItemDataAccess#suitSummary}),
 * cosi' la sincronizzazione vanilla degli slot armatura lo porta a ogni client che vede il giocatore; il layer di
 * rendering lo legge. Non porta durabilita' ne' la carica della cella: lo stato completo resta nel {@link FrameState}.
 * <p>
 * La mappa e' una copia non modificabile, ordinata per slot; uno slot assente e' uno slot senza pezzo.
 */
public record SuitSummary(Map<PieceSlot, PieceLook> pieces, boolean lit, boolean visorOn) {

    /** Telaio nudo, a luci accese: nessun pezzo montato. */
    public static final SuitSummary BARE = new SuitSummary(Map.of());

    public SuitSummary {
        Objects.requireNonNull(pieces, "pieces must not be null");
        Map<PieceSlot, PieceLook> copy = new EnumMap<>(PieceSlot.class);
        for (Map.Entry<PieceSlot, PieceLook> entry : pieces.entrySet()) {
            copy.put(Objects.requireNonNull(entry.getKey(), "slot must not be null"),
                    Objects.requireNonNull(entry.getValue(), "piece look must not be null"));
        }
        pieces = Collections.unmodifiableMap(copy);
    }

    /** Il riassunto dei pezzi dati, a luci accese e con il visore spento. */
    public SuitSummary(Map<PieceSlot, PieceLook> pieces) {
        this(pieces, true, false);
    }

    /**
     * Il riassunto dello stato: per ogni pezzo montato livello, condizione, aspetto e moduli dello slot; le luci sono
     * accese solo con una cella con almeno 1 RE, quindi anche sotto la soglia dell'energia bassa (design exoframe
     * pesante §12.8). Quali moduli funzionano adesso, e se il visore e' acceso, lo dicono le regole del server (design
     * moduli §15.3): {@link FrameRules#modulesOn} e {@link FrameRules#evaluate(FrameState)}.
     */
    public static SuitSummary of(FrameState state, FrameRules rules) {
        Map<PieceSlot, PieceLook> pieces = new EnumMap<>(PieceSlot.class);
        for (Map.Entry<PieceSlot, Piece> entry : state.pieces().entrySet()) {
            PieceSlot slot = entry.getKey();
            Piece piece = entry.getValue();
            pieces.put(slot, new PieceLook(piece.tier(), piece.condition(), state.appearance(slot),
                    rules.modulesOn(state, slot)));
        }
        EnergyCell cell = state.cell();
        return new SuitSummary(pieces, cell != null && !cell.isEmpty(),
                rules.evaluate(state).enabledModules().contains(ModuleType.NIGHT_VISION));
    }

    /**
     * Aspetto di un pezzo nel riassunto: livello, stato visivo, aspetto e i moduli montati sopra, nell'ordine di
     * montaggio, ciascuno con se funziona adesso; nessun componente puo' essere null.
     */
    public record PieceLook(Tier tier, PieceCondition condition, Appearance appearance, List<MountedModule> modules) {
        public PieceLook {
            Objects.requireNonNull(tier, "tier must not be null");
            Objects.requireNonNull(condition, "condition must not be null");
            Objects.requireNonNull(appearance, "appearance must not be null");
            modules = List.copyOf(modules);
        }

        /** L'aspetto di un pezzo senza moduli. */
        public PieceLook(Tier tier, PieceCondition condition, Appearance appearance) {
            this(tier, condition, appearance, List.of());
        }
    }
}
