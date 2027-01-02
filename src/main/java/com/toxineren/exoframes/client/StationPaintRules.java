package com.toxineren.exoframes.client;

import com.toxineren.exoframes.client.StationTarget.Widget;
import com.toxineren.exoframes.compat.client.SuitView;
import com.toxineren.exoframes.core.armor.Appearance;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.armor.Tier;
import com.toxineren.exoframes.core.station.Colors;
import com.toxineren.exoframes.core.station.DyePalette;
import com.toxineren.exoframes.core.station.PaintPlan;
import com.toxineren.exoframes.core.station.PaintRegion;
import com.toxineren.exoframes.core.station.PaintRegions;
import com.toxineren.exoframes.core.station.RepairRule;
import com.toxineren.exoframes.core.station.StationAction;
import com.toxineren.exoframes.core.station.StationAction.Kind;
import com.toxineren.exoframes.core.station.StationView;
import com.toxineren.exoframes.core.station.StationView.PieceInfo;
import com.toxineren.exoframes.core.station.StationView.ReplyArg;
import com.toxineren.exoframes.station.StationTexts;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;

/**
 * Le regole della vernice e dei preset nella schermata della stazione (design M4 §21.4), in Java puro e senza disegno:
 * dalla vista del telaio, dalla regione scelta e dal bersaglio sotto il puntatore dicono quale regione si usa, che
 * numero manda il clic, quali tinte hanno il velo, quali colori ha la striscia di un preset, com'e' la tuta con il
 * colore in prova, che cosa scrivono le righe dei costi e i suggerimenti.
 * <p>
 * Che cosa cambia un clic, quanto costa e se si puo' non si decide qui: lo dice {@link PaintPlan} sui dati della vista,
 * con la stessa regola del server, e da quel piano solo escono il numero, il velo, i costi e la prova ({@link #plan}).
 * Cio' che si vede prima di pagare e' cio' che si compra. Se il giocatore non paga lo dice la vista
 * ({@link StationView#free}), come per la riparazione.
 * <p>
 * La regione scelta ({@code chosen}) e' quella dell'ultimo clic sui due pulsanti, che la schermata tiene; quella che si
 * usa e' {@link #region}. Con la cella, uno slot vuoto o "All" senza pezzi non c'e' nulla da dipingere: regioni,
 * tavolozza e predefinito sono spenti anche in creativa, senza prova, costo o suggerimento (design M4 §21.4, punto 4).
 * "Applica" e "salva" non guardano ne' la scelta ne' la regione: riguardano tutti i pezzi montati.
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
     * Il piano del clic su quel bersaglio: per una tinta il suo colore e per il predefinito il colore del livello, sui
     * pezzi scelti e nella regione che si usa; per "applica" i colori del suo preset, qualunque sia la scelta. Per ogni
     * altro widget, e per "applica" con i preset in sola lettura, un piano che non cambia nulla.
     */
    static PaintPlan plan(StationView view, PaintRegion chosen, StationTarget target) {
        return switch (target.widget()) {
            case DYE -> paint(view, chosen, DyePalette.rgb(target.index()));
            case TIER_COLOUR -> paint(view, chosen, Appearance.UNPAINTED);
            case APPLY -> view.paint().presetsReadOnly() ? NO_PLAN : PaintPlan.preset(view.build(), view.colours(),
                    view.paint().presets().get(target.index()), view.paint().presetDyesPerRegion());
            default -> NO_PLAN;
        };
    }

    /**
     * Il numero che manda il clic su una tinta (32 + tinta, o 64 + tinta sul secondario), sul predefinito (48, o 80) o
     * su "applica" (96 + preset), se il piano si puo' fare; vuoto se non cambia nulla, se le tinte non bastano o se un
     * colore non lo fa nessuna tinta: il clic non manda nulla. "Salva" non ha un piano: manda 100 + preset se c'e'
     * qualcosa da salvare e i preset non sono in sola lettura. Vuoto per ogni altro widget: una regione cambia solo la
     * schermata, e i numeri degli altri li dice {@link StationLayout}.
     */
    static OptionalInt button(StationView view, PaintRegion chosen, StationTarget target) {
        if (target.widget() == Widget.SAVE) {
            return saveOffReason(view).isPresent() ? OptionalInt.empty()
                    : OptionalInt.of(StationAction.button(Kind.SAVE_PRESET, target.index()));
        }
        if (check(view, plan(view, chosen, target)) != PaintPlan.Check.READY) {
            return OptionalInt.empty();
        }
        boolean primary = region(view, chosen) == PaintRegion.PRIMARY;
        return switch (target.widget()) {
            case DYE -> OptionalInt.of(StationAction.button(primary ? Kind.PAINT_PRIMARY : Kind.PAINT_SECONDARY,
                    target.index()));
            case TIER_COLOUR -> OptionalInt.of(StationAction.button(primary ? Kind.PRIMARY_TIER_COLOUR
                    : Kind.SECONDARY_TIER_COLOUR, 0));
            case APPLY -> OptionalInt.of(StationAction.button(Kind.APPLY_PRESET, target.index()));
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
     * la sua corporatura, le sue luci e i suoi moduli, in cui cambiano solo i colori dei pezzi che cambia il piano.
     * {@code view} e' la vista da cui viene la tuta: da' il livello di un pezzo che torna al suo colore.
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
        return new SuitView(pieces, suit.build(), suit.lit(), suit.modules(), suit.visorOn());
    }

    /**
     * Le due righe dei costi per una tinta, per il predefinito o per "applica" (design M4 §21.4, punto 8): il nome e,
     * sotto, che cosa costa il clic. Vale la prima che fa al caso: nulla da cambiare; nessuna tinta da pagare; gratis
     * in creativa; il conto, in rosso se le tinte non bastano: di una tinta quante ne vuole e quante ne ha il
     * giocatore, di un preset quante ne vuole e quante ne mancano in tutto. Nessuna riga per una tinta e per il
     * predefinito senza nulla da dipingere, per "applica" dove la ragione sta solo nel suggerimento, e per ogni altro
     * widget; quella di "Ripara" e di "Tutto" e' {@link #repairCost}.
     */
    static List<Line> costLines(StationView view, PaintRegion chosen, StationTarget target) {
        if (target.widget() == Widget.APPLY) {
            return applyCost(view, target.index(), plan(view, chosen, target));
        }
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
     * Le righe del suggerimento (design M4 §21.4, punti 1, 4, 6 e 9):
     * <ul>
     * <li>di "Secondary" spento, che le gambe di quel telaio non hanno il secondario; nessuna per le regioni accese o
     * senza nulla da dipingere. La regione scelta non conta: un pulsante e' spento per i pezzi scelti;</li>
     * <li>di "applica", spento per una ragione diversa dalle tinte, la prima ragione che fa al caso; altrimenti il
     * titolo e, se si paga, una riga per ogni tinta che il preset vuole, con quante, in rosso quelle che non
     * bastano;</li>
     * <li>di "salva" che cosa fa, e che i colori di prima si perdono se il preset e' pieno; spento, perche'.</li>
     * </ul>
     * Nessuna per la tavolozza e il predefinito: coprirebbe la tuta che cambia colore. Le righe degli altri widget le
     * fanno i loro pannelli.
     */
    static List<Line> tooltip(StationView view, PaintRegion chosen, StationTarget target) {
        return switch (target.widget()) {
            case REGION -> paintable(view) && !regionOn(view, PaintRegion.values()[target.index()])
                    ? List.of(line(StationTexts.NO_SECONDARY)) : List.of();
            case APPLY -> applyTooltip(view, target.index(), plan(view, chosen, target));
            case SAVE -> saveTooltip(view, target.index());
            default -> List.of();
        };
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

    /**
     * I colori delle dodici caselle di un preset, RGB senza alfa, nell'ordine di {@link StationLayout#presetBox}
     * (design M4 §21.4, punto 5): il primario e il secondario di ogni slot come sono salvati, anche il secondario di
     * una gamba, che il telaio di oggi non ha; un colore del livello e' quello di {@link #presetTier}. Vuote le due
     * caselle di uno slot che il preset non ha: applicandolo quel pezzo non si tocca. Nessuna casella per un preset
     * vuoto.
     */
    static List<OptionalInt> presetBoxes(StationView view, int preset) {
        Map<PieceSlot, Colors> saved = saved(view, preset);
        if (saved.isEmpty()) {
            return List.of();
        }
        List<OptionalInt> boxes = new ArrayList<>();
        for (PieceSlot slot : PieceSlot.values()) {
            Colors pair = saved.get(slot);
            Tier tier = presetTier(view, slot);
            boxes.add(pair == null ? OptionalInt.empty()
                    : OptionalInt.of(StationLayout.colour(pair.primary(), tier, TierPalette::primary)));
            boxes.add(pair == null ? OptionalInt.empty()
                    : OptionalInt.of(StationLayout.colour(pair.secondary(), tier, TierPalette::secondary)));
        }
        return boxes;
    }

    /**
     * Il livello che da' il colore a una casella salvata con il colore del livello: quello del pezzo montato in quello
     * slot, o il Rottame se e' vuoto. E' una regola a se' per la stessa ragione di {@link #shownTier}.
     */
    static Tier presetTier(StationView view, PieceSlot slot) {
        PieceInfo piece = view.pieces().get(slot);
        return piece == null ? Tier.SCRAP : piece.tier();
    }

    /** I colori salvati in quel preset, nessuno se e' vuoto. */
    private static Map<PieceSlot, Colors> saved(StationView view, int preset) {
        return view.paint().presets().get(preset).slots();
    }

    /**
     * Le righe dei costi di "applica" su quel preset, con il suo piano (design M4 §21.4, punto 8): nessuna su un preset
     * vuoto, in sola lettura o con un colore che nessuna tinta fa e che si dovrebbe pagare.
     */
    private static List<Line> applyCost(StationView view, int preset, PaintPlan plan) {
        if (view.paint().presetsReadOnly() || saved(view, preset).isEmpty()
                || check(view, plan) == PaintPlan.Check.NOT_A_DYE) {
            return List.of();
        }
        return List.of(presetLine(StationTexts.PRESET, preset), presetCost(view, plan));
    }

    /** Il suggerimento di "applica" su quel preset, con il suo piano (design M4 §21.4, punto 6). */
    private static List<Line> applyTooltip(StationView view, int preset, PaintPlan plan) {
        if (view.paint().presetsReadOnly()) {
            return List.of(line(StationTexts.PRESETS_READ_ONLY));
        }
        if (saved(view, preset).isEmpty()) {
            return List.of(presetLine(StationTexts.PRESET_NONE, preset));
        }
        return switch (check(view, plan)) {
            case NOTHING -> List.of(line(StationTexts.NO_CHANGE));
            case NOT_A_DYE -> List.of(line(StationTexts.NOT_A_DYE));
            case MISSING, READY -> {
                List<Line> lines = new ArrayList<>();
                lines.add(presetLine(StationTexts.PRESET_APPLY, preset));
                if (!view.free()) {
                    plan.costs().forEach(cost -> lines.add(new Line(StationTexts.AMOUNT, List.of(number(cost.units()),
                            ReplyArg.translatable(DyePalette.nameKey(cost.dye()))), lack(view, cost) > 0)));
                }
                yield lines;
            }
        };
    }

    /** Il suggerimento di "salva" su quel preset (design M4 §21.4, punto 6). */
    private static List<Line> saveTooltip(StationView view, int preset) {
        Optional<String> off = saveOffReason(view);
        if (off.isPresent()) {
            return List.of(line(off.get()));
        }
        Line title = presetLine(StationTexts.PRESET_SAVE, preset);
        return saved(view, preset).isEmpty() ? List.of(title) : List.of(title, line(StationTexts.PRESET_REPLACES));
    }

    /**
     * Perche' "salva" e' spento, la prima ragione che fa al caso: i preset in sola lettura; un telaio senza pezzi, che
     * non ha colori da salvare. Vuoto se e' acceso, anche se il preset ha gia' quei colori.
     */
    private static Optional<String> saveOffReason(StationView view) {
        if (view.paint().presetsReadOnly()) {
            return Optional.of(StationTexts.PRESETS_READ_ONLY);
        }
        return view.pieces().isEmpty() ? Optional.of(StationTexts.NOTHING_TO_SAVE) : Optional.empty();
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
        return noBill(view, plan, view.paint().dyesPerRegion()).orElseGet(() -> {
            PaintPlan.Cost cost = plan.costs().get(0);
            return costHave(cost.units(), view.paint().dyes().get(cost.dye()), lack(view, cost) > 0);
        });
    }

    /** Che cosa costa il piano di un preset: le tinte che vuole, sommate, e se non bastano quante ne mancano. */
    private static Line presetCost(StationView view, PaintPlan plan) {
        return noBill(view, plan, view.paint().presetDyesPerRegion()).orElseGet(() -> {
            long units = plan.costs().stream().mapToLong(PaintPlan.Cost::units).sum();
            long lack = plan.costs().stream().mapToLong(cost -> lack(view, cost)).sum();
            return lack == 0 ? new Line(StationTexts.DYES, List.of(number(units)), false)
                    : new Line(StationTexts.DYES_LACK, List.of(number(units), number(lack)), true);
        });
    }

    /**
     * La riga di un piano senza un conto da fare, la prima che fa al caso: nulla da cambiare; nessuna tinta da pagare,
     * perche' costano 0 o perche' il piano porta solo a colori del livello; gratis in creativa. Vuota se si paga.
     */
    private static Optional<Line> noBill(StationView view, PaintPlan plan, int dyesPerRegion) {
        if (plan.after().isEmpty()) {
            return Optional.of(line(StationTexts.NO_CHANGE));
        }
        if (dyesPerRegion == 0 || plan.costs().isEmpty() && !plan.notADye()) {
            return Optional.of(line(StationTexts.NO_COST));
        }
        return view.free() ? Optional.of(line(StationTexts.FREE)) : Optional.empty();
    }

    /** Quante tinte di quel colore mancano al giocatore per tutto il clic, 0 se bastano. */
    private static int lack(StationView view, PaintPlan.Cost cost) {
        return Math.max(0, cost.units() - view.paint().dyes().get(cost.dye()));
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
        return new Line(StationTexts.COST_HAVE, List.of(number(units), number(have)), missing);
    }

    /** Una riga con il numero di quel preset, che nei testi parte da 1. */
    private static Line presetLine(String key, int preset) {
        return new Line(key, List.of(number(preset + 1)), false);
    }

    private static ReplyArg number(long number) {
        return ReplyArg.plain(Long.toString(number));
    }

    private static Line line(String key) {
        return new Line(key, List.of(), false);
    }
}
