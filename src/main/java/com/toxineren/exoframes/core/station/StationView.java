package com.toxineren.exoframes.core.station;

import com.toxineren.exoframes.core.armor.Appearance;
import com.toxineren.exoframes.core.armor.Piece;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.armor.Tier;
import com.toxineren.exoframes.core.energy.EnergyCell;
import com.toxineren.exoframes.core.frame.FrameBuild;
import com.toxineren.exoframes.core.frame.FrameState;
import com.toxineren.exoframes.core.module.ModuleType;
import com.toxineren.exoframes.core.module.MountedModule;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.ToIntFunction;

/**
 * La vista di un telaio piazzato per chi lo guarda dalla stazione di manutenzione (design M4 §5.5): solo cio' che la
 * schermata mostra, fatta sul server dallo stato del record e mandata al client nei dati extra dell'apertura e, quando
 * cambia, con il pacchetto {@code station_view}. Il client non valuta regole con la propria config: anche
 * {@code ownerOnly} e {@code free} arrivano gia' decisi dal server.
 * <p>
 * Per ogni slot montato il livello, la durata, la durata massima, i due colori del pezzo, che restano
 * {@link Appearance#UNPAINTED} se il pezzo non e' dipinto (il colore del livello lo mette il client), i punti che
 * un'unita' di materiale gli da' alla stazione (0 se li' non si ripara), i posti per i moduli e i moduli montati, con
 * quali funzionano li' (design moduli §7.4); la cella, se c'e' (carica e capacita'); se il
 * telaio e' sbloccato ({@code unlocked}) e rinforzato ({@code reinforced}); se il giocatore puo' cambiarne il blocco
 * ({@code canToggleLock}, la regola di {@code /exoframe lock|unlock}); se la regola {@code server.ownerOnlyFrames} e'
 * accesa ({@code ownerOnly}); la scelta del menu ({@code selection}: 0-5 lo slot nell'ordine di {@link PieceSlot},
 * {@link #SELECT_CELL} la cella, {@link #SELECT_ALL} tutti i pezzi); se il telaio custodisce un'armatura
 * ({@code hasStowed}, solo il si' o il no, mai che cosa); se il giocatore non paga ({@code free}, la capacita'
 * {@code instabuild}); l'id del materiale che ripara il Rottame, risolto dal server ({@code materialId}, vuoto in una
 * vista senza dati della riparazione), e quante unita' ne ha il giocatore ({@code materialCount}), contate dal server
 * come le paga, seconda mano compresa (design M4 §19.2, punto 2, e §19.4, scelte 9 e 11); l'ultima risposta di un
 * pulsante della stazione ({@code reply}, design M4 §19.3), che il menu del server tiene e la schermata scrive nella
 * riga dei costi; la corporatura del telaio ({@code build}, design exoframe pesante §2.4), che decide il modello e la
 * grandezza dell'anteprima e quali regioni ha un pezzo ({@link PaintRegions}); i dati della vernice ({@code paint},
 * design M4 §21.7): le tinte del giocatore, contate come il materiale, quante ne vuole una regione e i suoi tre preset;
 * quanti oggetti ha il giocatore di ogni materiale con cui si costruisce ({@code owned}, design moduli §7.4), contati
 * allo stesso modo, nell'ordine di {@link BuildOffers#materials()}. Quali materiali servono lo dice il listino, che
 * arriva una volta sola, con l'apertura.
 * Con i punti, il materiale e il conto la schermata fa stati, etichette e suggerimenti dei widget della riparazione con
 * le regole di {@link RepairRule}, le stesse del server; la corporatura, i colori dei pezzi ({@link #colours}) e la
 * vernice sono cio' che {@link PaintPlan} vuole per dire che cosa cambia un clic e quanto costa; con il listino e i
 * conti {@link BuildPlan} dice che cosa manca per costruire. Non ci sono il proprietario, i toggle, i riporti del danno
 * ne' l'armatura stivata.
 * <p>
 * Il record e' immutabile: il costruttore copia la mappa dei pezzi in una mappa non modificabile, quindi una vista
 * fatta non cambia se cambia lo stato da cui e' nata. Due viste con lo stesso contenuto sono uguali
 * ({@code equals}), e il server rimanda la vista solo quando non e' uguale all'ultima mandata: il numero della risposta
 * rende diversa la vista anche quando la risposta dice la stessa cosa della precedente, che quindi riparte.
 *
 * @throws NullPointerException se la mappa, una sua chiave o un suo valore, la cella, l'id del materiale, la risposta,
 *                              la corporatura, la vernice, i conti dei materiali o uno di loro sono null
 * @throws IllegalArgumentException se la scelta non sta fra 0 e {@link #SELECT_ALL}, l'id del materiale non sta in
 *                                  una risposta ({@link #fits}) o un conto e' negativo
 */
public record StationView(Map<PieceSlot, PieceInfo> pieces, Optional<CellInfo> cell, boolean unlocked,
        boolean reinforced, boolean canToggleLock, boolean ownerOnly, int selection, boolean hasStowed,
        boolean free, String materialId, int materialCount, Optional<Reply> reply, FrameBuild build,
        PaintInfo paint, List<Integer> owned) {
    /** La scelta della cella, dopo i sei slot. */
    public static final int SELECT_CELL = 6;
    /** La scelta di tutti i pezzi, l'ultima. */
    public static final int SELECT_ALL = 7;
    /**
     * Il tetto dei testi di una risposta, la chiave e ogni argomento, in caratteri ASCII stampabili (design M4
     * §19.3): lo stesso per chi scrive e per chi legge il codec.
     */
    public static final int MAX_TEXT = 100;
    /** Gli argomenti di una risposta, al piu' (design M4 §19.3). */
    public static final int MAX_ARGS = 2;

    public StationView {
        Objects.requireNonNull(pieces, "pieces must not be null");
        Objects.requireNonNull(cell, "cell must not be null");
        Objects.requireNonNull(materialId, "materialId must not be null");
        Objects.requireNonNull(reply, "reply must not be null");
        Objects.requireNonNull(build, "build must not be null");
        Objects.requireNonNull(paint, "paint must not be null");
        owned = List.copyOf(Objects.requireNonNull(owned, "owned must not be null"));
        Map<PieceSlot, PieceInfo> copy = new EnumMap<>(PieceSlot.class);
        pieces.forEach((slot, info) -> copy.put(Objects.requireNonNull(slot, "piece slot must not be null"),
                Objects.requireNonNull(info, "piece info must not be null")));
        pieces = Collections.unmodifiableMap(copy);
        if (selection < 0 || selection > SELECT_ALL) {
            throw new IllegalArgumentException("selection must be in [0, " + SELECT_ALL + "]: " + selection);
        }
        if (!fits(materialId)) {
            throw new IllegalArgumentException("materialId must be at most " + MAX_TEXT
                    + " printable ASCII characters: " + materialId);
        }
        if (materialCount < 0) {
            throw new IllegalArgumentException("materialCount must be >= 0: " + materialCount);
        }
        for (int count : owned) {
            if (count < 0) {
                throw new IllegalArgumentException("owned counts must be >= 0: " + owned);
            }
        }
    }

    /**
     * La vista senza dati della vernice ({@link PaintInfo#NONE}) e senza conti dei materiali: la forma delle viste che
     * non ne portano.
     *
     * @throws NullPointerException se la mappa, una sua chiave o un suo valore, la cella, l'id del materiale, la
     *                              risposta o la corporatura sono null
     * @throws IllegalArgumentException se la scelta non sta fra 0 e {@link #SELECT_ALL}, l'id del materiale non sta in
     *                                  una risposta ({@link #fits}) o il conto e' negativo
     */
    public StationView(Map<PieceSlot, PieceInfo> pieces, Optional<CellInfo> cell, boolean unlocked,
            boolean reinforced, boolean canToggleLock, boolean ownerOnly, int selection, boolean hasStowed,
            boolean free, String materialId, int materialCount, Optional<Reply> reply, FrameBuild build) {
        this(pieces, cell, unlocked, reinforced, canToggleLock, ownerOnly, selection, hasStowed, free, materialId,
                materialCount, reply, build, PaintInfo.NONE, List.of());
    }

    /**
     * La vista di un telaio di oggi ({@link FrameBuild#STANDARD}) senza dati della vernice: la forma delle viste che
     * non dicono la corporatura.
     *
     * @throws NullPointerException se la mappa, una sua chiave o un suo valore, la cella, l'id del materiale o la
     *                              risposta sono null
     * @throws IllegalArgumentException se la scelta non sta fra 0 e {@link #SELECT_ALL}, l'id del materiale non sta in
     *                                  una risposta ({@link #fits}) o il conto e' negativo
     */
    public StationView(Map<PieceSlot, PieceInfo> pieces, Optional<CellInfo> cell, boolean unlocked,
            boolean reinforced, boolean canToggleLock, boolean ownerOnly, int selection, boolean hasStowed,
            boolean free, String materialId, int materialCount, Optional<Reply> reply) {
        this(pieces, cell, unlocked, reinforced, canToggleLock, ownerOnly, selection, hasStowed, free, materialId,
                materialCount, reply, FrameBuild.STANDARD);
    }

    /**
     * La vista di un telaio di oggi senza dati della riparazione (l'id del materiale vuoto e il conto a 0), senza
     * risposta e senza dati della vernice: la forma corta delle viste che non ne portano.
     *
     * @throws NullPointerException se la mappa, una sua chiave o un suo valore, o la cella sono null
     * @throws IllegalArgumentException se la scelta non sta fra 0 e {@link #SELECT_ALL}
     */
    public StationView(Map<PieceSlot, PieceInfo> pieces, Optional<CellInfo> cell, boolean unlocked,
            boolean reinforced, boolean canToggleLock, boolean ownerOnly, int selection, boolean hasStowed,
            boolean free) {
        this(pieces, cell, unlocked, reinforced, canToggleLock, ownerOnly, selection, hasStowed, free, "", 0,
                Optional.empty());
    }

    /**
     * Vero se il testo puo' stare in una risposta (design M4 §19.3): non null, al piu' {@link #MAX_TEXT} caratteri,
     * ognuno ASCII stampabile (da 0x20 a 0x7E), cosi' i caratteri sono i byte che il codec scrive.
     */
    public static boolean fits(String text) {
        if (text == null || text.length() > MAX_TEXT) {
            return false;
        }
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c < 0x20 || c > 0x7E) {
                return false;
            }
        }
        return true;
    }

    /**
     * Un argomento di una risposta (design M4 §19.3): un testo semplice (un numero) o una chiave che il client traduce
     * (il nome di un oggetto): il server non ha le traduzioni della lingua del client.
     *
     * @throws NullPointerException se il testo e' null
     * @throws IllegalArgumentException se il testo non sta in una risposta ({@link #fits})
     */
    public record ReplyArg(String text, boolean translatable) {
        public ReplyArg {
            Objects.requireNonNull(text, "reply argument must not be null");
            if (!fits(text)) {
                throw new IllegalArgumentException("reply argument must be at most " + MAX_TEXT
                        + " printable ASCII characters: " + text);
            }
        }

        /** Un testo che il client scrive com'e'. */
        public static ReplyArg plain(String text) {
            return new ReplyArg(text, false);
        }

        /** Una chiave che il client traduce nella sua lingua. */
        public static ReplyArg translatable(String key) {
            return new ReplyArg(key, true);
        }
    }

    /**
     * La risposta di un pulsante della stazione (design M4 §19.3): il numero, da 1, che il menu del server fa salire a
     * ogni risposta, cosi' una risposta uguale alla precedente fa ripartire la vista; la chiave del testo e al piu'
     * {@link #MAX_ARGS} argomenti, copiati in una lista non modificabile.
     *
     * @throws NullPointerException se la chiave, la lista o un suo argomento sono null
     * @throws IllegalArgumentException se il numero e' minore di 1, la chiave e' vuota o non sta in una risposta
     *                                  ({@link #fits}), o gli argomenti sono piu' di {@link #MAX_ARGS}
     */
    public record Reply(int serial, String key, List<ReplyArg> args) {
        public Reply {
            if (serial < 1) {
                throw new IllegalArgumentException("reply serial must be >= 1: " + serial);
            }
            Objects.requireNonNull(key, "reply key must not be null");
            if (key.isEmpty() || !fits(key)) {
                throw new IllegalArgumentException("reply key must be 1 to " + MAX_TEXT
                        + " printable ASCII characters: " + key);
            }
            Objects.requireNonNull(args, "reply arguments must not be null");
            if (args.size() > MAX_ARGS) {
                throw new IllegalArgumentException("a reply has at most " + MAX_ARGS + " arguments: " + args);
            }
            args = List.copyOf(args);
        }
    }

    /**
     * Un pezzo montato: livello, durata (fra 0 e {@code maxDurability}), durata massima (positiva), i due colori, RGB
     * in [0, 0xFFFFFF] oppure {@link Appearance#UNPAINTED}, i punti che un'unita' di materiale gli da' alla stazione
     * (fra 0 e {@code maxDurability}; 0 se li' non si ripara, design M4 §19.4, scelta 11), i posti per i moduli (fra 0
     * e {@link #MAX_PLACES}) e i moduli montati, nell'ordine di montaggio, ognuno con se li' funziona adesso (design
     * moduli §7.4). I moduli possono essere piu' dei posti: quelli oltre sono montati e spenti (§5.1).
     *
     * @throws NullPointerException se il livello, la lista dei moduli o un suo elemento sono null
     * @throws IllegalArgumentException se un valore non e' coerente
     */
    public record PieceInfo(Tier tier, int durability, int maxDurability, int primary, int secondary,
            int unitPoints, int places, List<MountedModule> modules) {
        /** I posti che un pezzo puo' riempire, al piu': uno per tipo, perche' non tiene due moduli uguali. */
        public static final int MAX_PLACES = ModuleType.values().length;

        public PieceInfo {
            Objects.requireNonNull(tier, "tier must not be null");
            if (maxDurability <= 0) {
                throw new IllegalArgumentException("maxDurability must be > 0: " + maxDurability);
            }
            if (durability < 0 || durability > maxDurability) {
                throw new IllegalArgumentException("durability must be in [0, " + maxDurability + "]: " + durability);
            }
            Colors.checkColor("primary", primary);
            Colors.checkColor("secondary", secondary);
            if (unitPoints < 0 || unitPoints > maxDurability) {
                throw new IllegalArgumentException("unitPoints must be in [0, " + maxDurability + "]: " + unitPoints);
            }
            if (places < 0 || places > MAX_PLACES) {
                throw new IllegalArgumentException("places must be in [0, " + MAX_PLACES + "]: " + places);
            }
            modules = List.copyOf(Objects.requireNonNull(modules, "modules must not be null"));
        }

        /**
         * Il pezzo senza posti ne' moduli: la forma delle viste che non ne portano.
         *
         * @throws NullPointerException se il livello e' null
         * @throws IllegalArgumentException se un valore non e' coerente
         */
        public PieceInfo(Tier tier, int durability, int maxDurability, int primary, int secondary, int unitPoints) {
            this(tier, durability, maxDurability, primary, secondary, unitPoints, 0, List.of());
        }

        /**
         * Il pezzo senza punti di un'unita' (0): la forma corta delle viste senza dati della riparazione.
         *
         * @throws NullPointerException se il livello e' null
         * @throws IllegalArgumentException se un valore non e' coerente
         */
        public PieceInfo(Tier tier, int durability, int maxDurability, int primary, int secondary) {
            this(tier, durability, maxDurability, primary, secondary, 0);
        }
    }

    /**
     * La cella del telaio: la carica (non negativa) e la capacita' (positiva), in RE.
     *
     * @throws IllegalArgumentException se un valore non e' coerente
     */
    public record CellInfo(int stored, int capacity) {
        public CellInfo {
            if (stored < 0) {
                throw new IllegalArgumentException("stored must be >= 0: " + stored);
            }
            if (capacity <= 0) {
                throw new IllegalArgumentException("capacity must be > 0: " + capacity);
            }
        }
    }

    /**
     * I dati della vernice del giocatore che guarda (design M4 §21.7): quante tinte di ogni colore ha ({@code dyes},
     * una per indice di {@link DyePalette}), contate dal server dove le paga; quante ne vuole una regione che cambia,
     * dipinta con una tinta ({@code dyesPerRegion}) o con un preset ({@code presetDyesPerRegion}), dalla config del
     * server; i suoi preset nell'ordine dei loro numeri ({@code presets}), e se sono in sola lettura
     * ({@code presetsReadOnly}, design M4 §21.5, punto 9). Le due liste sono copie non modificabili, e mai un array: il
     * server confronta la vista con {@code equals} a ogni tick.
     *
     * @throws NullPointerException se una lista o un suo elemento sono null
     * @throws IllegalArgumentException se i conti non sono sedici, i preset non sono {@link #PRESETS}, o un conto o un
     *                                  costo e' negativo
     */
    public record PaintInfo(List<Integer> dyes, int dyesPerRegion, int presetDyesPerRegion, List<ColorPreset> presets,
            boolean presetsReadOnly) {
        /** Quanti preset ha un giocatore (design M4 §5.10). */
        public static final int PRESETS = 3;
        /** Nessuna vernice: nessuna tinta, costi a 0 e i preset vuoti, non in sola lettura. */
        public static final PaintInfo NONE = new PaintInfo(Collections.nCopies(DyePalette.DYES, 0), 0, 0,
                Collections.nCopies(PRESETS, ColorPreset.EMPTY), false);

        public PaintInfo {
            dyes = List.copyOf(Objects.requireNonNull(dyes, "dyes must not be null"));
            presets = List.copyOf(Objects.requireNonNull(presets, "presets must not be null"));
            if (dyes.size() != DyePalette.DYES) {
                throw new IllegalArgumentException("dyes must hold " + DyePalette.DYES + " counts: " + dyes.size());
            }
            for (int count : dyes) {
                if (count < 0) {
                    throw new IllegalArgumentException("dye counts must be >= 0: " + dyes);
                }
            }
            if (dyesPerRegion < 0) {
                throw new IllegalArgumentException("dyesPerRegion must be >= 0: " + dyesPerRegion);
            }
            if (presetDyesPerRegion < 0) {
                throw new IllegalArgumentException("presetDyesPerRegion must be >= 0: " + presetDyesPerRegion);
            }
            if (presets.size() != PRESETS) {
                throw new IllegalArgumentException("there must be " + PRESETS + " presets: " + presets.size());
            }
        }
    }

    /**
     * La vista dello stato dato senza dati della riparazione (i punti di un'unita' a 0, l'id del materiale vuoto e il
     * conto a 0) e senza posti ne' moduli, con le bandierine e la scelta che decide chi chiama, senza risposta: la
     * forma corta di {@link #of(FrameState, boolean, boolean, int, boolean, boolean, ToIntFunction, ToIntFunction,
     * Function, String, int)}.
     *
     * @throws IllegalArgumentException se la scelta non sta fra 0 e {@link #SELECT_ALL}
     */
    public static StationView of(FrameState state, boolean canToggleLock, boolean ownerOnly, int selection,
            boolean hasStowed, boolean free) {
        return of(state, canToggleLock, ownerOnly, selection, hasStowed, free, piece -> 0, piece -> 0,
                slot -> List.of(), "", 0);
    }

    /**
     * La vista dello stato dato, con le bandierine e la scelta che decide chi chiama (il server), senza risposta (la
     * mette {@link #withReply}), vernice (la mette {@link #withPaint}) ne' conti dei materiali (li mette
     * {@link #withOwned}), e con i dati della riparazione (design M4 §19.4): per ogni pezzo i punti di un'unita' di
     * materiale che da' {@code unitPoints} (sul server {@code RepairRule.unitPoints} con la frazione della sua config),
     * l'id del materiale e quante unita' ne ha il giocatore. I posti e i moduli di ogni pezzo li danno {@code places}
     * e {@code modules} (sul server {@code ModuleSlots.capacity} e {@code FrameRules.modulesOn}, con la sua config:
     * design moduli §5.4); i posti si fermano fra 0 e {@link PieceInfo#MAX_PLACES}, perche' la config non ha un tetto.
     * La corporatura e' quella dello stato ({@link FrameState#build()}). Lo stato si legge adesso: i suoi cambi
     * successivi non toccano la vista.
     *
     * @throws NullPointerException se lo stato, una funzione, una lista di moduli o l'id sono null
     * @throws IllegalArgumentException se la scelta non sta fra 0 e {@link #SELECT_ALL}, i punti di un pezzo non stanno
     *                                  fra 0 e la sua durata massima, l'id non sta in una risposta ({@link #fits}) o
     *                                  il conto e' negativo
     */
    public static StationView of(FrameState state, boolean canToggleLock, boolean ownerOnly, int selection,
            boolean hasStowed, boolean free, ToIntFunction<Piece> unitPoints, ToIntFunction<Piece> places,
            Function<PieceSlot, List<MountedModule>> modules, String materialId, int materialCount) {
        Objects.requireNonNull(state, "state must not be null");
        Objects.requireNonNull(unitPoints, "unitPoints must not be null");
        Objects.requireNonNull(places, "places must not be null");
        Objects.requireNonNull(modules, "modules must not be null");
        Map<PieceSlot, PieceInfo> pieces = new EnumMap<>(PieceSlot.class);
        for (Map.Entry<PieceSlot, Piece> entry : state.pieces().entrySet()) {
            Piece piece = entry.getValue();
            Appearance look = state.appearance(entry.getKey());
            pieces.put(entry.getKey(), new PieceInfo(piece.tier(), piece.durability(), piece.maxDurability(),
                    look.primary(), look.secondary(), unitPoints.applyAsInt(piece),
                    Math.max(0, Math.min(places.applyAsInt(piece), PieceInfo.MAX_PLACES)),
                    modules.apply(entry.getKey())));
        }
        EnergyCell cell = state.cell();
        Optional<CellInfo> cellInfo = cell == null ? Optional.empty()
                : Optional.of(new CellInfo(cell.stored(), cell.capacity()));
        return new StationView(pieces, cellInfo, state.unlocked(), state.reinforced(), canToggleLock, ownerOnly,
                selection, hasStowed, free, materialId, materialCount, Optional.empty(), state.build());
    }

    /**
     * La stessa vista con un'altra scelta: la predizione del client quando sceglie (design §5.6; la chiama
     * {@code StationMenu.select}). La risposta resta, cosi' la predizione non la perde ne' la rimostra (design M4
     * §19.3), e restano i dati della riparazione, quelli della vernice, i conti dei materiali e la corporatura, cosi'
     * al clic l'anteprima resta lo stesso telaio (design exoframe pesante §12.11). Questa vista non cambia.
     *
     * @throws IllegalArgumentException se la scelta non sta fra 0 e {@link #SELECT_ALL}
     */
    public StationView withSelection(int selection) {
        return new StationView(pieces, cell, unlocked, reinforced, canToggleLock, ownerOnly, selection, hasStowed,
                free, materialId, materialCount, reply, build, paint, owned);
    }

    /**
     * La stessa vista con la risposta data, o senza ({@code Optional.empty()}): la mette il server, con l'ultima
     * risposta del menu (design M4 §19.3), in ogni vista che manda. Il resto non cambia, corporatura compresa (design
     * exoframe pesante §12.11), e nemmeno questa vista.
     *
     * @throws NullPointerException se la risposta e' null
     */
    public StationView withReply(Optional<Reply> reply) {
        return new StationView(pieces, cell, unlocked, reinforced, canToggleLock, ownerOnly, selection, hasStowed,
                free, materialId, materialCount, reply, build, paint, owned);
    }

    /**
     * La stessa vista con i dati della vernice dati: li mette il server, per il giocatore del menu, in ogni vista che
     * manda (design M4 §21.7). Il resto non cambia, e nemmeno questa vista.
     *
     * @throws NullPointerException se i dati sono null
     */
    public StationView withPaint(PaintInfo paint) {
        return new StationView(pieces, cell, unlocked, reinforced, canToggleLock, ownerOnly, selection, hasStowed,
                free, materialId, materialCount, reply, build, paint, owned);
    }

    /**
     * La stessa vista con quei conti dei materiali, uno per ogni materiale del listino e nello stesso ordine
     * ({@link BuildOffers#materials()}): li mette il server, per il giocatore del menu, in ogni vista che manda (design
     * moduli §7.4). Il resto non cambia, e nemmeno questa vista.
     *
     * @throws NullPointerException se la lista o un suo elemento sono null
     * @throws IllegalArgumentException se un conto e' negativo
     */
    public StationView withOwned(List<Integer> owned) {
        return new StationView(pieces, cell, unlocked, reinforced, canToggleLock, ownerOnly, selection, hasStowed,
                free, materialId, materialCount, reply, build, paint, owned);
    }

    /**
     * I due colori di ogni pezzo montato, nell'ordine di {@link PieceSlot}, in una mappa non modificabile: cio' che la
     * schermata da' a {@link PaintPlan}, gli stessi che il server legge dal record con {@link PaintPlan#mounted}.
     */
    public Map<PieceSlot, Colors> colours() {
        Map<PieceSlot, Colors> colours = new EnumMap<>(PieceSlot.class);
        pieces.forEach((slot, piece) -> colours.put(slot, new Colors(piece.primary(), piece.secondary())));
        return Collections.unmodifiableMap(colours);
    }

    /**
     * I bisogni della riparazione per la scelta di questa vista ({@link RepairRule#needs}), fatti dai pezzi con i loro
     * punti di un'unita': cio' che la schermata da' alle regole della riparazione, le stesse del server, al posto della
     * propria config (design M4 §19.4).
     */
    public List<RepairRule.Need> repairNeeds() {
        Map<PieceSlot, RepairRule.Need> mounted = new EnumMap<>(PieceSlot.class);
        pieces.forEach((slot, info) -> mounted.put(slot, new RepairRule.Need(slot, info.durability(),
                info.maxDurability(), info.unitPoints())));
        return RepairRule.needs(selection, mounted);
    }

    /** Il numero della scelta dello slot: 0-5, nell'ordine di {@link PieceSlot} (la tabella dei pulsanti, §5.6). */
    public static int selectionOf(PieceSlot slot) {
        return Objects.requireNonNull(slot, "slot must not be null").ordinal();
    }

    /**
     * La scelta con cui la stazione si apre (design §5.5): il primo pezzo montato nell'ordine di {@link PieceSlot},
     * altrimenti l'elmo.
     */
    public static int initialSelection(FrameState state) {
        Objects.requireNonNull(state, "state must not be null");
        for (PieceSlot slot : PieceSlot.values()) {
            if (state.pieces().containsKey(slot)) {
                return selectionOf(slot);
            }
        }
        return selectionOf(PieceSlot.HELMET);
    }
}
