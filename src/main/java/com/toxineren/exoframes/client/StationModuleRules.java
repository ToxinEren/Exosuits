package com.toxineren.exoframes.client;

import com.toxineren.exoframes.client.StationLayout.Cursor;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.module.ModuleType;
import com.toxineren.exoframes.core.module.MountedModule;
import com.toxineren.exoframes.core.station.BuildCost;
import com.toxineren.exoframes.core.station.BuildCosts;
import com.toxineren.exoframes.core.station.BuildOffers;
import com.toxineren.exoframes.core.station.BuildPlan;
import com.toxineren.exoframes.core.station.StationAction;
import com.toxineren.exoframes.core.station.StationAction.Kind;
import com.toxineren.exoframes.core.station.StationView;
import com.toxineren.exoframes.core.station.StationView.PieceInfo;
import com.toxineren.exoframes.station.StationTexts;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.function.Predicate;

/**
 * Le regole dei moduli nella schermata della stazione (design moduli §7.1), in Java puro e senza disegno: dalla vista
 * del telaio i posti della striscia, che modulo c'e' in ognuno, perche' non va e che numero manda il clic; dalla vista
 * e dal listino quando "Craft" e' acceso e la sua pagina si vede, le righe della pagina, quali materiali bastano e che
 * numero manda "Build".
 * <p>
 * Il client non valuta mai le regole con la sua config (design moduli §5.4). I posti, i moduli e se funzionano li dice
 * la vista; i costi il listino dell'apertura ({@link BuildOffers}), che non cambia finche' la stazione resta aperta,
 * quindi le regole nascono con lui; se cio' che il giocatore ha basta lo dice {@link BuildPlan}, la regola con cui il
 * server fa pagare. Se non paga lo dice la vista ({@link StationView#free}), come per la riparazione e la vernice.
 * <p>
 * La pagina aperta ({@code open}) e' quella dell'ultimo clic su "Craft", che la schermata tiene; quella che si vede e'
 * {@link #pageOpen}. Un pezzo senza nulla da costruire la nasconde e non la dimentica, la cella e "All" la chiudono
 * ({@link #keepsPage}).
 */
final class StationModuleRules {
    /** I moduli che si costruiscono, ognuno con il suo costo, nell'ordine del listino. */
    private final Map<ModuleType, BuildCost> costs = new LinkedHashMap<>();
    /** I materiali di tutto il listino, nell'ordine dei conti della vista ({@link StationView#owned}). */
    private final List<String> materials;

    /**
     * Le regole con il listino della stazione aperta. Una voce che non e' un modulo non c'entra, e nemmeno un modulo
     * senza un oggetto: il server non lo costruirebbe.
     *
     * @param hasItem vero per un tipo di modulo che ha un oggetto
     */
    StationModuleRules(BuildOffers offers, Predicate<ModuleType> hasItem) {
        offers.offers().forEach((key, cost) -> {
            for (ModuleType type : ModuleType.values()) {
                if (BuildCosts.keyOf(type).equals(key) && hasItem.test(type)) {
                    costs.put(type, cost);
                }
            }
        });
        materials = offers.materials();
    }

    /**
     * Quanti posti mostra la striscia: quelli del pezzo scelto, o uno per modulo se ne ha di piu' (design moduli §5.1:
     * uno oltre i posti resta montato, e si deve poter togliere), al piu' {@link StationLayout#MODULE_SLOTS}. Nessuno
     * senza un pezzo da mostrare: uno slot vuoto, la cella, "All".
     */
    static int places(StationView view) {
        return piece(view).map(piece -> Math.min(StationLayout.MODULE_SLOTS,
                Math.max(piece.places(), piece.modules().size()))).orElse(0);
    }

    /** Il modulo in quel posto della striscia, nell'ordine di montaggio; vuoto in uno libero o che non c'e'. */
    static Optional<MountedModule> module(StationView view, int place) {
        return piece(view).map(PieceInfo::modules).filter(modules -> place < modules.size())
                .map(modules -> modules.get(place));
    }

    /**
     * Perche' il modulo in quel posto e' montato e spento, la chiave della prima ragione che fa al caso: il pezzo e'
     * rotto, il modulo sta oltre i posti (design moduli §5.1), o gli manca la coppia sull'altra gamba (§5.3). Vuota se
     * funziona, in un posto libero, e quando gli manca solo l'energia: quella e' di tutto il telaio, non del modulo.
     */
    static Optional<String> offReason(StationView view, int place) {
        Optional<ModuleType> off = module(view, place).filter(module -> !module.works()).map(MountedModule::type);
        if (off.isEmpty()) {
            return Optional.empty();
        }
        PieceInfo piece = piece(view).orElseThrow();
        if (piece.durability() == 0) {
            return Optional.of(StationTexts.MODULE_PIECE_BROKEN);
        }
        if (place >= piece.places()) {
            return Optional.of(StationTexts.MODULE_NO_PLACE);
        }
        boolean alone = off.get().requiresBothLegs() && !(inPlace(view, PieceSlot.LEFT_LEG, off.get())
                && inPlace(view, PieceSlot.RIGHT_LEG, off.get()));
        return alone ? Optional.of(StationTexts.MODULE_NEEDS_PAIR) : Optional.empty();
    }

    /**
     * La riga del suggerimento di quel posto sotto il nome del modulo, che mette chi disegna: la chiave di
     * {@link #offReason}, o come si toglie. Vuota in un posto libero, che non ha un suggerimento.
     */
    static Optional<String> placeTip(StationView view, int place) {
        return module(view, place).map(module -> offReason(view, place).orElse(StationTexts.MODULE_TAKE_OFF));
    }

    /**
     * Il numero che manda il clic su un posto della striscia (design moduli §7.1): con un modulo sul cursore lo monta
     * sul pezzo scelto (103 + slot), anche da un posto pieno, e se non ci sta risponde il server; a mano vuota toglie
     * il modulo di quel posto (81 + tipo: per tipo, perche' la lista puo' essere cambiata). Vuoto con altro sul
     * cursore, a mano vuota su un posto libero e dove il pezzo scelto non ha un posto.
     */
    static OptionalInt placeButton(StationView view, int place, Cursor cursor) {
        if (place >= places(view)) {
            return OptionalInt.empty();
        }
        return switch (cursor) {
            case MODULE -> OptionalInt.of(StationAction.button(Kind.MOUNT_MODULE, view.selection()));
            case EMPTY -> module(view, place).map(module -> OptionalInt.of(StationAction.button(Kind.UNMOUNT_MODULE,
                    module.type().ordinal()))).orElse(OptionalInt.empty());
            case FITTING_PIECE, CELL, OTHER -> OptionalInt.empty();
        };
    }

    /** Falso con la cella o "All" scelti, che chiudono la pagina: un altro pezzo la lascia com'e'. */
    static boolean keepsPage(StationView view) {
        return chosen(view).isPresent();
    }

    /**
     * Le righe della pagina: i moduli che si costruiscono per il pezzo scelto, montato o no, nell'ordine del listino.
     * Nessuna con la cella e con "All".
     */
    List<ModuleType> rows(StationView view) {
        return chosen(view).map(slot -> costs.keySet().stream().filter(type -> type.family().accepts(slot)).toList())
                .orElse(List.of());
    }

    /** Il modulo di quella riga della pagina; vuoto sotto l'ultima. */
    Optional<ModuleType> row(StationView view, int row) {
        List<ModuleType> rows = rows(view);
        return row < rows.size() ? Optional.of(rows.get(row)) : Optional.empty();
    }

    /** Vero se "Craft" e' acceso: la pagina ha almeno una riga. Vuota non si apre, e lo dice il pulsante spento. */
    boolean craftOn(StationView view) {
        return !rows(view).isEmpty();
    }

    /** Vero se la pagina si vede: aperta, e con almeno una riga. */
    boolean pageOpen(StationView view, boolean open) {
        return open && craftOn(view);
    }

    /** Se la pagina e' aperta dopo un clic su "Craft": acceso la apre o la chiude, spento la lascia com'e'. */
    boolean craftClicked(StationView view, boolean open) {
        return craftOn(view) != open;
    }

    /** Il costo di un modulo di {@link #rows}. */
    BuildCost cost(ModuleType type) {
        return costs.get(type);
    }

    /** Quanti oggetti di quel materiale ha il giocatore, contati dal server dove li paga; 0 se la vista non lo dice. */
    int owned(StationView view, String material) {
        int index = materials.indexOf(material);
        return index >= 0 && index < view.owned().size() ? view.owned().get(index) : 0;
    }

    /** Vero se quel materiale basta, o se il giocatore non paga: altrimenti ha il velo e il suo numero e' rosso. */
    boolean enough(StationView view, BuildCost.Line line) {
        return view.free() || owned(view, line.item()) >= line.count();
    }

    /**
     * Il primo materiale che non basta per quel modulo, con quanti ne vuole il costo in tutto: quello che direbbe la
     * risposta del server ({@link BuildPlan#missing}). Vuoto se bastano tutti, e se il giocatore non paga.
     */
    Optional<BuildCost.Line> missing(StationView view, ModuleType type) {
        return view.free() ? Optional.empty() : BuildPlan.missing(cost(type), material -> owned(view, material));
    }

    /**
     * Perche' costruire quel modulo non costa nulla, la chiave di cio' che la riga dei costi scrive sotto il suo nome:
     * su questro server e' gratis, o il giocatore non paga. Vuota se si paga.
     */
    Optional<String> freeKey(StationView view, ModuleType type) {
        if (cost(type).lines().isEmpty()) {
            return Optional.of(StationTexts.NO_COST);
        }
        return view.free() ? Optional.of(StationTexts.FREE) : Optional.empty();
    }

    /**
     * Il numero che manda "Build" di quella riga, 49 + il tipo del modulo, se i materiali bastano o se il giocatore non
     * paga; vuoto altrimenti, e dove non c'e' una riga: il pulsante e' spento e il clic non manda nulla.
     */
    OptionalInt buildButton(StationView view, int row) {
        return row(view, row).filter(type -> missing(view, type).isEmpty())
                .map(type -> OptionalInt.of(StationAction.button(Kind.BUILD_MODULE, type.ordinal())))
                .orElse(OptionalInt.empty());
    }

    /** Lo slot scelto, con il suo pezzo o vuoto; nessuno con la cella o "All". */
    private static Optional<PieceSlot> chosen(StationView view) {
        return view.selection() < StationView.SELECT_CELL ? Optional.of(PieceSlot.values()[view.selection()])
                : Optional.empty();
    }

    /** Il pezzo montato nello slot scelto. */
    private static Optional<PieceInfo> piece(StationView view) {
        return chosen(view).map(view.pieces()::get);
    }

    /** Vero se quel pezzo c'e', e' intero e ha il modulo entro i suoi posti: la regola della coppia, dalla vista. */
    private static boolean inPlace(StationView view, PieceSlot slot, ModuleType type) {
        PieceInfo piece = view.pieces().get(slot);
        return piece != null && piece.durability() > 0 && piece.modules().stream().limit(piece.places())
                .anyMatch(module -> module.type() == type);
    }
}
