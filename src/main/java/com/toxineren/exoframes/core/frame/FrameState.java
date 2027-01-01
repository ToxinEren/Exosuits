package com.toxineren.exoframes.core.frame;

import com.toxineren.exoframes.core.armor.Appearance;
import com.toxineren.exoframes.core.armor.Piece;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.config.ExoframesConfig;
import com.toxineren.exoframes.core.energy.EnergyCell;
import com.toxineren.exoframes.core.module.ModuleInstaller;
import com.toxineren.exoframes.core.module.ModuleType;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/**
 * Stato mutabile di un telaio: cella, pezzi montati, moduli installati per slot, toggle accesi,
 * rinforzo e proprietario. Gli effetti si calcolano con {@link FrameRules}.
 *
 * <p>La corporatura ({@link FrameBuild}) nasce con lo stato e non cambia mai (design exoframe pesante §2.2): nessun
 * metodo la scrive, e montare o smontare pezzi e cella non la tocca.
 *
 * <p>I moduli appartengono al pezzo montato nel loro slot: smontare o sostituire il pezzo toglie dal telaio
 * i moduli di quello slot (e i loro toggle accesi). Per riportarli sull'oggetto del pezzo, il livello di
 * piattaforma chiama {@link #takeModules(PieceSlot)} prima di {@link #unmount(PieceSlot)}.
 *
 * <p>Il riporto frazionario del danno ({@link #damageCarryMilli()}) e' per slot e appartiene al pezzo montato:
 * smontarlo o sostituirlo lo azzera. Lo stesso vale per l'aspetto dello slot ({@link #appearance(PieceSlot)}):
 * montare o smontare un pezzo lo riporta a {@link Appearance#DEFAULT}.
 */
public final class FrameState {

    private final ExoframesConfig cfg;
    private final FrameBuild build;
    private final ModuleInstaller installer;
    private final Map<PieceSlot, Piece> pieces = new EnumMap<>(PieceSlot.class);
    private final Map<PieceSlot, List<ModuleType>> modules = new EnumMap<>(PieceSlot.class);
    private final Set<ModuleType> activeToggles = EnumSet.noneOf(ModuleType.class);
    private final Map<PieceSlot, Integer> damageCarryMilli = new EnumMap<>(PieceSlot.class);
    private final Map<PieceSlot, Appearance> appearances = new EnumMap<>(PieceSlot.class);
    private EnergyCell cell;
    private boolean reinforced;
    private UUID owner;
    private boolean unlocked;

    /** Uno stato del telaio di oggi: {@link #FrameState(ExoframesConfig, FrameBuild)} con {@code STANDARD}. */
    public FrameState(ExoframesConfig cfg) {
        this(cfg, FrameBuild.STANDARD);
    }

    /**
     * Uno stato della corporatura data, che resta la sua per sempre. La config viene conservata per riferimento:
     * l'installazione dei moduli legge {@code pieces.baseModuleSlots}; gli effetti si calcolano con {@link FrameRules}.
     */
    public FrameState(ExoframesConfig cfg, FrameBuild build) {
        this.cfg = Objects.requireNonNull(cfg, "cfg");
        this.build = Objects.requireNonNull(build, "build");
        this.installer = new ModuleInstaller(cfg.pieces);
    }

    /** La corporatura del telaio, fissata quando lo stato e' nato (design exoframe pesante §2.2). */
    public FrameBuild build() {
        return build;
    }

    /** Cella inserita, oppure null. */
    public EnergyCell cell() {
        return cell;
    }

    /** Inserisce la cella sostituendo quella eventualmente presente. */
    public void insertCell(EnergyCell c) {
        this.cell = Objects.requireNonNull(c, "cell");
    }

    /** Toglie la cella e la restituisce (null se non c'era). */
    public EnergyCell removeCell() {
        EnergyCell removed = cell;
        cell = null;
        return removed;
    }

    /** Vista in sola lettura dei pezzi montati. */
    public Map<PieceSlot, Piece> pieces() {
        return Collections.unmodifiableMap(pieces);
    }

    /**
     * Monta il pezzo nel suo slot, sostituendo quello eventualmente presente; lo slot riparte senza moduli
     * (quelli del pezzo sostituito vanno ripresi prima con {@link #takeModules(PieceSlot)}), con il riporto
     * del danno azzerato e con l'aspetto {@link Appearance#DEFAULT}.
     */
    public void mount(Piece p) {
        Objects.requireNonNull(p, "piece");
        takeModules(p.slot());
        damageCarryMilli.remove(p.slot());
        appearances.remove(p.slot());
        pieces.put(p.slot(), p);
    }

    /**
     * Smonta il pezzo dallo slot e lo restituisce (null se lo slot era vuoto). Toglie anche i moduli dello
     * slot e i loro toggle (chi deve conservarli li riprende prima con {@link #takeModules(PieceSlot)}) e azzera
     * il riporto del danno dello slot, il cui aspetto torna {@link Appearance#DEFAULT}.
     */
    public Piece unmount(PieceSlot s) {
        takeModules(Objects.requireNonNull(s, "slot"));
        damageCarryMilli.remove(s);
        appearances.remove(s);
        return pieces.remove(s);
    }

    /**
     * Toglie e restituisce i moduli installati nello slot (lista vuota se nessuno), spegnendo i loro toggle.
     * Il pezzo resta montato.
     */
    public List<ModuleType> takeModules(PieceSlot slot) {
        List<ModuleType> removed = modules.remove(Objects.requireNonNull(slot, "slot"));
        if (removed == null) {
            return List.of();
        }
        removed.forEach(activeToggles::remove);
        return List.copyOf(removed);
    }

    /** Vista in sola lettura dei moduli installati per slot. */
    public Map<PieceSlot, List<ModuleType>> modules() {
        Map<PieceSlot, List<ModuleType>> view = new EnumMap<>(PieceSlot.class);
        modules.forEach((slot, list) -> view.put(slot, Collections.unmodifiableList(list)));
        return Collections.unmodifiableMap(view);
    }

    /**
     * Dice se il modulo ci va, sul pezzo montato nello slot: lo stesso motivo che darebbe {@link #installModule}, senza
     * scrivere nulla (design moduli §7.3). Lo decide {@link ModuleInstaller#canInstall}, con i moduli che lo slot ha
     * gia' e con il rinforzo del telaio.
     *
     * @throws IllegalStateException se nello slot non c'e' un pezzo montato
     */
    public ModuleInstaller.Reason canInstallModule(PieceSlot slot, ModuleType module) {
        Objects.requireNonNull(module, "module");
        Piece piece = pieces.get(Objects.requireNonNull(slot, "slot"));
        if (piece == null) {
            throw new IllegalStateException("no piece mounted in " + slot);
        }
        return installer.canInstall(piece, modules.getOrDefault(slot, List.of()), module, reinforced);
    }

    /**
     * Installa il modulo sul pezzo montato nello slot, dopo quelli che ci sono gia', se {@link #canInstallModule} lo
     * consente; restituisce il motivo (OK se installato). Un rifiuto non cambia nulla.
     *
     * @throws IllegalStateException se nello slot non c'e' un pezzo montato
     */
    public ModuleInstaller.Reason installModule(PieceSlot slot, ModuleType module) {
        ModuleInstaller.Reason reason = canInstallModule(slot, module);
        if (reason == ModuleInstaller.Reason.OK) {
            modules.computeIfAbsent(slot, k -> new ArrayList<>()).add(module);
        }
        return reason;
    }

    /**
     * Toglie dallo slot quel modulo solo: gli altri restano, nel loro ordine, e il pezzo resta montato (design moduli
     * §7.3). Se sul telaio non ne resta un altro dello stesso tipo, il suo toggle si spegne.
     *
     * @return false, senza cambiare nulla, se nello slot quel modulo non c'e'
     */
    public boolean uninstallModule(PieceSlot slot, ModuleType module) {
        Objects.requireNonNull(module, "module");
        List<ModuleType> installed = modules.get(Objects.requireNonNull(slot, "slot"));
        if (installed == null || !installed.remove(module)) {
            return false;
        }
        if (installed.isEmpty()) {
            modules.remove(slot);
        }
        if (modules.values().stream().noneMatch(others -> others.contains(module))) {
            activeToggles.remove(module);
        }
        return true;
    }

    /**
     * Sostituisce i moduli dello slot con quelli dati, nell'ordine dato, senza i controlli di
     * {@link #canInstallModule}: serve a ripristinare moduli gia' montati, letti dal registro, arrivati dal server o
     * tenuti nell'oggetto del pezzo. Sono oggetti pagati: uno che oggi non si potrebbe montare, perche' la config ha
     * meno posti o il telaio non e' rinforzato, resta, e lo tengono spento le regole (design moduli §5.1, §5.2). I
     * moduli tolti dallo slot spengono i loro toggle, come in {@link #takeModules(PieceSlot)}. Se la richiesta viene
     * rifiutata lo stato non cambia.
     *
     * @throws IllegalStateException se nello slot non c'e' un pezzo montato
     * @throws IllegalArgumentException se la lista contiene null o lo stesso modulo piu' volte
     */
    public void restoreModules(PieceSlot slot, List<ModuleType> modules) {
        Objects.requireNonNull(modules, "modules");
        if (!pieces.containsKey(Objects.requireNonNull(slot, "slot"))) {
            throw new IllegalStateException("no piece mounted in " + slot);
        }
        Set<ModuleType> seen = EnumSet.noneOf(ModuleType.class);
        for (ModuleType module : modules) {
            if (module == null) {
                throw new IllegalArgumentException("null module for " + slot);
            }
            if (!seen.add(module)) {
                throw new IllegalArgumentException("duplicate module " + module.id() + " for " + slot);
            }
        }
        takeModules(slot);
        if (!modules.isEmpty()) {
            this.modules.put(slot, new ArrayList<>(modules));
        }
    }

    /**
     * Mappa mutabile del riporto frazionario del danno per slot, in millesimi di punto (uno slot assente vale 0):
     * da passare a {@link com.toxineren.exoframes.core.armor.DamageRouter#route(
     * com.toxineren.exoframes.core.armor.DamageKind, int, Map, Map)}, che la aggiorna. Ogni valore sta in
     * [0, 999]: la frazione di punto di usura non ancora applicata al pezzo.
     */
    public Map<PieceSlot, Integer> damageCarryMilli() {
        return damageCarryMilli;
    }

    /** Aspetto del pezzo montato nello slot; {@link Appearance#DEFAULT} se non impostato o se lo slot e' vuoto. */
    public Appearance appearance(PieceSlot slot) {
        return appearances.getOrDefault(Objects.requireNonNull(slot, "slot"), Appearance.DEFAULT);
    }

    /**
     * Imposta l'aspetto del pezzo montato nello slot; vale finche' il pezzo resta montato.
     *
     * @throws IllegalStateException se nello slot non c'e' un pezzo montato
     */
    public void setAppearance(PieceSlot slot, Appearance appearance) {
        Objects.requireNonNull(appearance, "appearance");
        if (!pieces.containsKey(Objects.requireNonNull(slot, "slot"))) {
            throw new IllegalStateException("no piece mounted in " + slot);
        }
        if (appearance.equals(Appearance.DEFAULT)) {
            appearances.remove(slot);
        } else {
            appearances.put(slot, appearance);
        }
    }

    /** Insieme mutabile dei moduli toggle accesi dal giocatore. */
    public Set<ModuleType> activeToggles() {
        return activeToggles;
    }

    public boolean reinforced() {
        return reinforced;
    }

    public void setReinforced(boolean reinforced) {
        this.reinforced = reinforced;
    }

    /** Proprietario del telaio, oppure null finche' non viene assegnato. */
    public UUID owner() {
        return owner;
    }

    public void setOwner(UUID owner) {
        this.owner = owner;
    }

    /** True se il proprietario ha sbloccato il telaio per chiunque. */
    public boolean unlocked() {
        return unlocked;
    }

    public void setUnlocked(boolean unlocked) {
        this.unlocked = unlocked;
    }
}
