package com.toxineren.exoframes.client;

import com.toxineren.exoframes.client.StationTarget.Widget;
import com.toxineren.exoframes.compat.client.SuitView;
import com.toxineren.exoframes.core.armor.Appearance;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.armor.Tier;
import com.toxineren.exoframes.core.station.DyePalette;
import com.toxineren.exoframes.core.station.PaintPlan;
import com.toxineren.exoframes.core.station.PaintRegion;
import com.toxineren.exoframes.core.station.PaintRegions;
import com.toxineren.exoframes.core.station.RepairRule;
import com.toxineren.exoframes.core.station.StationAction;
import com.toxineren.exoframes.core.station.StationAction.Kind;
import com.toxineren.exoframes.core.station.StationView;
import com.toxineren.exoframes.core.station.StationView.ReplyArg;
import com.toxineren.exoframes.station.StationTexts;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;

/**
 * Le regole della vernice nella schermata della stazione (design M4 §21.4), in Java puro e senza disegno: dalla vista
 * del telaio, dalla regione scelta e dal bersaglio sotto il puntatore dicono quale regione si usa, che numero manda il
 * clic, quali tinte hanno il velo, com'e' la tuta con il colore in prova, che cosa scrivono le righe dei costi e i
 * suggerimenti.
 * <p>
 * Che cosa cambia un clic, quanto costa e se si puo' non si decide qui: lo dice {@link PaintPlan} sui dati della vista,
 * con la stessa regola del server, e da quel piano solo escono il numero, il velo, i costi e la prova ({@link #plan}).
 * Cio' che si vede prima di pagare e' cio' che si compra. Se il giocatore non paga lo dice la vista
 * ({@link StationView#free}), come per la riparazione.
 * <p>
 * La regione scelta ({@code chosen}) e' quella dell'ultimo clic sui due pulsanti, che la schermata tiene; quella che si
 * usa e' {@link #region}. Con la cella, uno slot vuoto o "All" senza pezzi non c'e' nulla da dipingere: regioni,
 * tavolozza e predefinito sono spenti anche in creativa, senza prova, costo o suggerimento (design M4 §21.4, punto 4).
 */
final class StationPaintRules {
    /** Il piano di un widget che non dipinge: non cambia nulla e non costa nulla. */
    private static final PaintPlan NO_PLAN = new PaintPlan(Map.of(), List.of(), false);

    /**
     * Una riga di testo della schermata: la chiave, i suoi argomenti e se si scrive in rosso perche' manca qualcosa
     * ({@link StationLayout#TEXT_MISSING}).
     */
    record Line(String key, List<ReplyArg> args, boolean missing) {
    }

    private StationPaintRules() {
    }

    /**
     * Vero se la scelta del telaio ha almeno un pezzo da dipingere: non con la cella, uno slot vuoto o "All" senza
     * pezzi. Senza, nessuna tinta e nemmeno il predefinito si accendono sotto il mouse, perche' il loro clic non fa
     * nulla (design M4 §21.4, punto 4, e §21.11).
     */
    static boolean paintable(StationView view) {
        return !selected(view).isEmpty();
    }

    /**
     * La regione che si mostra e si dipinge: quella scelta, o il primario se la scelta del telaio non ha il secondario
     * (una gamba del telaio di oggi). La regione scelta non cambia: torna a usarsi con il primo pezzo che ce l'ha
     * (design M4 §21.4, punto 1).
     */
    static PaintRegion region(StationView view, PaintRegion chosen) {
        return regionOn(view, chosen) ? chosen : PaintRegion.PRIMARY;
    }

    /** Vero se il pulsante di quella regione e' acceso: almeno un pezzo della scelta ha quella regione. */
    static boolean regionOn(StationView view, PaintRegion region) {
        return selected(view).stream().anyMatch(slot -> region == PaintRegion.PRIMARY
                || PaintRegions.hasSecondary(view.build(), slot));
    }

    /**
     * Il piano del clic su quel bersaglio, nella regione che si usa: per una tinta il suo colore, per il predefinito il
     * colore del livello. Per ogni altro widget un piano che non cambia nulla.
     */
    static PaintPlan plan(StationView view, PaintRegion chosen, StationTarget target) {
        return switch (target.widget()) {
            case DYE -> paint(view, chosen, DyePalette.rgb(target.index()));
            case TIER_COLOUR -> paint(view, chosen, Appearance.UNPAINTED);
            default -> NO_PLAN;
        };
    }

    /**
     * Il numero che manda il clic su una tinta (32 + tinta, o 64 + tinta sul secondario) o sul predefinito (48, o 80),
     * se il piano si puo' fare; vuoto se non cambia nulla e se le tinte non bastano: il clic non manda nulla. Vuoto per
     * ogni altro widget: una regione cambia solo la schermata, e i numeri degli altri li dice {@link StationLayout}.
     */
    static OptionalInt button(StationView view, PaintRegion chosen, StationTarget target) {
        if (check(view, plan(view, chosen, target)) != PaintPlan.Check.READY) {
            return OptionalInt.empty();
        }
        boolean primary = region(view, chosen) == PaintRegion.PRIMARY;
        return switch (target.widget()) {
            case DYE -> OptionalInt.of(StationAction.button(primary ? Kind.PAINT_PRIMARY : Kind.PAINT_SECONDARY,
                    target.index()));
            case TIER_COLOUR -> OptionalInt.of(StationAction.button(primary ? Kind.PRIMARY_TIER_COLOUR
                    : Kind.SECONDARY_TIER_COLOUR, 0));
            default -> OptionalInt.empty();
        };
    }

    /**
     * Vero se la tinta ha il velo ({@link StationLayout#TINTA_SPENTA}): le tinte del giocatore non bastano per tutto il
     * clic, o non c'e' nulla da dipingere. In creativa e con il costo a 0 una tinta non manca mai, e una gia' su tutte
     * le regioni scelte resta accesa (design M4 §21.4, punto 2).
     */
    static boolean veiled(StationView view, PaintRegion chosen, int dye) {
        return !paintable(view)
                || check(view, plan(view, chosen, new StationTarget(Widget.DYE, dye))) == PaintPlan.Check.MISSING;
    }

    /**
     * La tuta con il colore in prova (design M4 §21.4, punto 7): una copia di quella dell'anteprima, {@code suit}, con
     * la sua corporatura e le sue luci, in cui cambiano solo i colori dei pezzi che cambia il piano. {@code view} e' la
     * vista da cui viene la tuta: da' il livello di un pezzo che torna al suo colore.
     */
    static SuitView trial(SuitView suit, StationView view, PaintPlan plan) {
        Map<PieceSlot, SuitView.PieceView> pieces = new EnumMap<>(PieceSlot.class);
        pieces.putAll(suit.pieces());
        plan.after().forEach((slot, colours) -> {
            Tier tier = view.pieces().get(slot).tier();
            pieces.put(slot, new SuitView.PieceView(suit.pieces().get(slot).state(),
                    StationLayout.colour(colours.primary(), tier, TierPalette::primary),
                    StationLayout.colour(colours.secondary(), tier, TierPalette::secondary)));
        });
        return new SuitView(pieces, suit.build(), suit.lit());
    }

    /**
     * Le due righe dei costi per una tinta o per il predefinito (design M4 §21.4, punto 8): il nome e, sotto, che cosa
     * costa il clic. Vale la prima che fa al caso: nulla da cambiare; nessuna tinta da pagare; gratis in creativa;
     * quante ne vuole e quante ne ha il giocatore, in rosso se non bastano. Nessuna riga senza nulla da dipingere e per
     * ogni altro widget; quella di "Ripara" e di "Tutto" e' {@link #repairCost}.
     */
    static List<Line> costLines(StationView view, PaintRegion chosen, StationTarget target) {
        if (!paintable(view)) {
            return List.of();
        }
        return switch (target.widget()) {
            case DYE -> List.of(line(DyePalette.nameKey(target.index())), paintCost(view, plan(view, chosen, target)));
            case TIER_COLOUR -> List.of(line(StationTexts.TIER_COLOUR), paintCost(view, plan(view, chosen, target)));
            default -> List.of();
        };
    }

    /**
     * La seconda riga dei costi di "Ripara" e di "Tutto" (design M4 §21.4, punto 8), sotto il nome del materiale, che
     * mette chi disegna: gratis in creativa, altrimenti le unita' che il clic userebbe, mai piu' di quelle che ci sono,
     * e quante ne ha il giocatore; senza materiale una, in rosso. Vuota se la scelta non ha nulla da riparare, e per
     * ogni altro widget.
     */
    static Optional<Line> repairCost(StationView view, StationTarget target) {
        return switch (target.widget()) {
            case REPAIR -> repairCost(view, StationLayout.repairPlan(view));
            case REPAIR_ALL -> repairCost(view, StationLayout.repairAllPlan(view));
            default -> Optional.empty();
        };
    }

    /**
     * Le righe del suggerimento: per "Secondary" spento, che le gambe di quel telaio non hanno il secondario. Nessuna
     * per le regioni accese o senza nulla da dipingere, ne' per la tavolozza e il predefinito: coprirebbe la tuta che
     * cambia colore (design M4 §21.4, punti 1, 4 e 9). La regione scelta non conta: un pulsante e' spento per i pezzi
     * scelti. Le righe dei widget di prima le fanno i loro pannelli.
     */
    static List<Line> tooltip(StationView view, PaintRegion chosen, StationTarget target) {
        boolean off = target.widget() == Widget.REGION && paintable(view)
                && !regionOn(view, PaintRegion.values()[target.index()]);
        return off ? List.of(line(StationTexts.NO_SECONDARY)) : List.of();
    }

    /** Il colore che il predefinito mostra per quella regione, RGB senza alfa: quello di {@link #shownTier}. */
    static int tierColour(StationView view, PaintRegion region) {
        Tier tier = shownTier(view);
        return switch (region) {
            case PRIMARY -> TierPalette.primary(tier);
            case SECONDARY -> TierPalette.secondary(tier);
        };
    }

    /**
     * Il livello che il predefinito mostra (design M4 §21.4, punto 3): quello del pezzo scelto; con "All" quello del
     * primo pezzo montato, nell'ordine di {@link PieceSlot}; il Rottame se la scelta non ha pezzi. E' una regola a se'
     * perche' oggi tutti i livelli hanno gli stessi due colori, e dal colore non si vedrebbe quale ha preso.
     */
    static Tier shownTier(StationView view) {
        return selected(view).stream().findFirst().map(slot -> view.pieces().get(slot).tier()).orElse(Tier.SCRAP);
    }

    /** Gli slot della scelta con un pezzo, nell'ordine di {@link PieceSlot}: quelli che una tinta puo' dipingere. */
    private static List<PieceSlot> selected(StationView view) {
        return PaintPlan.covered(view.pieces().keySet(), view.selection());
    }

    /** Il piano di quel colore nella regione che si usa, con i dati della vista. */
    private static PaintPlan paint(StationView view, PaintRegion chosen, int colour) {
        return PaintPlan.paint(view.build(), view.colours(), view.selection(), region(view, chosen), colour,
                view.paint().dyesPerRegion());
    }

    /** Se il piano si puo' fare, con le tinte del giocatore o senza pagare. */
    private static PaintPlan.Check check(StationView view, PaintPlan plan) {
        return plan.check(view.paint().dyes(), view.free());
    }

    /** Che cosa costa il piano di un solo colore, che ha al piu' una voce. */
    private static Line paintCost(StationView view, PaintPlan plan) {
        PaintPlan.Check check = check(view, plan);
        if (check == PaintPlan.Check.NOTHING) {
            return line(StationTexts.NO_CHANGE);
        }
        if (plan.costs().isEmpty()) {
            return line(StationTexts.NO_COST);
        }
        if (view.free()) {
            return line(StationTexts.FREE);
        }
        PaintPlan.Cost cost = plan.costs().get(0);
        return costHave(cost.units(), view.paint().dyes().get(cost.dye()), check == PaintPlan.Check.MISSING);
    }

    private static Optional<Line> repairCost(StationView view, RepairRule.Plan plan) {
        if (plan.belowMax() == 0) {
            return Optional.empty();
        }
        if (view.free()) {
            return Optional.of(line(StationTexts.FREE));
        }
        // senza materiale il piano non usa nulla: si dice che ne serve almeno una
        boolean missing = plan.units() == 0;
        return Optional.of(costHave(missing ? 1 : plan.units(), view.materialCount(), missing));
    }

    /** "Cost: 6, you have 3". */
    private static Line costHave(long units, int have, boolean missing) {
        return new Line(StationTexts.COST_HAVE, List.of(ReplyArg.plain(Long.toString(units)),
                ReplyArg.plain(Integer.toString(have))), missing);
    }

    private static Line line(String key) {
        return new Line(key, List.of(), false);
    }
}
