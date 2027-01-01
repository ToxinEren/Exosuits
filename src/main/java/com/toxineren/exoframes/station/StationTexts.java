package com.toxineren.exoframes.station;

import com.toxineren.exoframes.RedstoneExoframes;
import java.util.List;

/**
 * Le chiavi dei testi della stazione di manutenzione che il codice tiene in costanti (design M4 §5.16): quelle della
 * schermata e quelle delle risposte dei pulsanti, che la schermata scrive nella riga dei costi (design M4 §19.3).
 * Stanno nel codice comune perche' il test in mondo dei testi le cerchi nel file di lingua ({@link #KEYS}) senza
 * nominare il codice del client.
 */
public final class StationTexts {
    private static final String GUI = "gui." + RedstoneExoframes.MOD_ID + ".";

    /** Il nome della cella, nell'intestazione e nel suggerimento. */
    public static final String CELL = GUI + "station.cell";
    /** L'intestazione della scelta di tutti i pezzi. */
    public static final String ALL_PIECES = GUI + "station.all_pieces";
    /**
     * Il suggerimento di un posto senza pezzo (o senza cella), con il suo nome: "Torso: vuoto". E' anche la risposta a
     * un modulo che andrebbe su quel pezzo, che non c'e' (design moduli §7.1).
     */
    public static final String EMPTY_SLOT = GUI + "station.empty_slot";
    /** La durata e la durata massima nell'intestazione: "81 / 180". */
    public static final String DURABILITY = GUI + "station.durability";
    /** Il suggerimento dell'anteprima. */
    public static final String ROTATE = GUI + "station.rotate";
    /** L'etichetta del pulsante che sceglie tutti i pezzi montati. */
    public static final String ALL = GUI + "station.all";
    /** "Vuoto", sotto il nome di un posto vuoto scelto, nell'intestazione. */
    public static final String EMPTY = GUI + "station.empty";
    /** Il suggerimento della freccia che smonta la scelta. */
    public static final String UNMOUNT = GUI + "station.unmount";
    /** La riga di un telaio che custodisce un'armatura, nella riga del titolo. */
    public static final String HOLDS_ARMOR = GUI + "station.holds_armor";
    /** Il suggerimento della riga dell'armatura custodita: come la si ritira. */
    public static final String HOLDS_ARMOR_HOW = GUI + "station.holds_armor_how";
    /** La prima riga del suggerimento del lucchetto chiuso: il telaio e' bloccato. */
    public static final String LOCKED = GUI + "station.locked";
    /** La prima riga del suggerimento del lucchetto aperto: il telaio e' sbloccato. */
    public static final String UNLOCKED = GUI + "station.unlocked";
    /** La riga del suggerimento del lucchetto per chi non puo' bloccare o sbloccare il telaio. */
    public static final String OWNER_ONLY = GUI + "station.owner_only";
    /** La riga del suggerimento del lucchetto quando la regola {@code server.ownerOnlyFrames} del server e' spenta. */
    public static final String EVERYONE = GUI + "station.everyone";
    /** Il suggerimento dello scudo del telaio rinforzato. */
    public static final String REINFORCED = GUI + "station.reinforced";
    /** L'etichetta del pulsante che ripara la scelta di un'unita' di materiale (design M4 §5.3 e §5.8). */
    public static final String REPAIR = GUI + "station.repair";
    /**
     * L'etichetta del pulsante che ripara la scelta fin dove si arriva, con le unita' che costa: "Max: 3" (design M4
     * §5.3, §5.8 e §21.4, punto 10).
     */
    public static final String REPAIR_ALL = GUI + "station.repair_all";
    /**
     * Il suggerimento di "Ripara" e di "Tutto" accesi con un pezzo scelto: i punti che il pezzo riceve davvero e il
     * costo, "+45 points" e {@link #AMOUNT} o {@link #FREE} (design M4 §5.3 e §19.4, scelta 13).
     */
    public static final String REPAIR_TIP = GUI + "station.repair_tip";
    /**
     * La prima riga del suggerimento di "Ripara" e di "Tutto" accesi con tutti i pezzi scelti: i pezzi che ricevono
     * almeno un'unita', su quelli riparabili sotto il massimo (design M4 §19.4, scelta 6).
     */
    public static final String REPAIR_REACH = GUI + "station.repair_reach";
    /**
     * Un numero davanti a un nome, con il segno per in mezzo, che sta solo nel file di lingua (design M4 §21.8): il
     * costo nel suggerimento di "Ripara" e di "Tutto" con un pezzo scelto, e una tinta in quello di "applica".
     */
    public static final String AMOUNT = GUI + "station.amount";
    /** La seconda riga del suggerimento con tutti i pezzi scelti: le unita' e il nome del materiale. */
    public static final String COST = GUI + "station.cost";
    /** La seconda riga del suggerimento del riquadro del materiale: quante unita' ne ha il giocatore. */
    public static final String HAVE = GUI + "station.have";
    /** Al posto del costo e del conto, quando il giocatore non paga (design M4 §19.4, scelta 8). */
    public static final String FREE = GUI + "station.free";
    /**
     * Il suggerimento di "Ripara" e di "Tutto" spenti perche' il giocatore non ha materiale, con il numero, "1", e il
     * nome del materiale (design M4 §19.4, scelta 4); la risposta del server con lo stesso testo e' {@link #MISSING}.
     */
    public static final String MISSING_TIP = GUI + "station.missing";
    /** L'etichetta del pulsante della regione primaria (design M4 §21.4, punto 1). */
    public static final String PRIMARY = GUI + "station.primary";
    /** L'etichetta del pulsante della regione secondaria. */
    public static final String SECONDARY = GUI + "station.secondary";
    /** Il suggerimento del pulsante della regione secondaria spento: su quel telaio le gambe non ce l'hanno. */
    public static final String NO_SECONDARY = GUI + "station.no_secondary";
    /** Il nome del predefinito, che riporta al colore del livello, nella riga dei costi (design M4 §21.4, punto 8). */
    public static final String TIER_COLOUR = GUI + "station.tier_colour";
    /** Che cosa costa un clic, nella riga dei costi: le unita' che usa e quante ne ha il giocatore. */
    public static final String COST_HAVE = GUI + "station.cost_have";
    /** Al posto del costo, quando il clic cambia i colori e non vuole nessuna tinta. */
    public static final String NO_COST = GUI + "station.no_cost";
    /** Al posto del costo, quando il clic non cambierebbe nulla. */
    public static final String NO_CHANGE = GUI + "station.no_change";
    /** Che cosa costa un preset, nella riga dei costi: le tinte che vuole, sommate (design M4 §21.4, punto 8). */
    public static final String DYES = GUI + "station.dyes";
    /** Lo stesso, quando le tinte non bastano: quante ne vuole e quante ne mancano in tutto. */
    public static final String DYES_LACK = GUI + "station.dyes_lack";
    /** Il nome di un preset, con il suo numero da 1 a 3, nella riga dei costi. */
    public static final String PRESET = GUI + "station.preset";
    /** L'etichetta sopra le tre righe dei preset (design M4 §21.4, punto 5). */
    public static final String PRESETS = GUI + "station.presets";
    /** Al posto dei colori, nella riga di un preset vuoto. */
    public static final String PRESET_EMPTY = GUI + "station.preset_empty";
    /** Il titolo del suggerimento di "applica", con il numero del preset (design M4 §21.4, punto 6). */
    public static final String PRESET_APPLY = GUI + "station.preset_apply";
    /** Il suggerimento di "applica" spento perche' quel preset e' vuoto. */
    public static final String PRESET_NONE = GUI + "station.preset_none";
    /** Il suggerimento di "salva", con il numero del preset. */
    public static final String PRESET_SAVE = GUI + "station.preset_save";
    /** La seconda riga del suggerimento di "salva" su un preset pieno: i colori di prima si perdono. */
    public static final String PRESET_REPLACES = GUI + "station.preset_replaces";
    /** Il suggerimento di "salva" spento perche' il telaio non ha pezzi. */
    public static final String NOTHING_TO_SAVE = GUI + "station.nothing_to_save";
    /** Il suggerimento di "applica" e di "salva" quando i preset del server sono in sola lettura. */
    public static final String PRESETS_READ_ONLY = GUI + "station.presets_read_only";
    /** L'etichetta del pulsante che apre e chiude la pagina dove si costruisce (design moduli §7.1). */
    public static final String CRAFT = GUI + "station.craft";
    /** L'etichetta del pulsante che costruisce il modulo della sua riga. */
    public static final String BUILD = GUI + "station.build";
    /**
     * Il suggerimento di un modulo montato, sotto il suo nome, quando non va perche' non ha la sua coppia sull'altra
     * gamba (design moduli §5.3 e §7.1).
     */
    public static final String MODULE_NEEDS_PAIR = GUI + "station.module_needs_pair";
    /** Lo stesso, quando il modulo e' montato oltre i posti del pezzo (design moduli §5.1). */
    public static final String MODULE_NO_PLACE = GUI + "station.module_no_place";
    /** Lo stesso, quando il pezzo e' rotto. */
    public static final String MODULE_PIECE_BROKEN = GUI + "station.module_piece_broken";
    /** Il suggerimento di un modulo montato che non ha una di quelle ragioni: come si toglie. */
    public static final String MODULE_TAKE_OFF = GUI + "station.module_take_off";
    /** Il nome di una condizione: la chiave continua con il nome della condizione in minuscolo. */
    public static final String CONDITION_PREFIX = GUI + "condition.";
    /**
     * La risposta quando il registro rifiuta il cambio di un'azione della stazione (design §5.6 e M4 §19.3): nulla e'
     * stato preso e nulla dato.
     */
    public static final String FAILED = "message." + RedstoneExoframes.MOD_ID + ".station.failed";
    /**
     * La risposta del lucchetto che sblocca il telaio (design M4 §19.3): una chiave sua, perche' il testo del comando
     * {@code /exoframe unlock} non sta nelle due righe della risposta.
     */
    public static final String UNLOCK_DONE = "message." + RedstoneExoframes.MOD_ID + ".station.unlock.done";
    /** La risposta del lucchetto che blocca il telaio (design M4 §19.3), con una chiave sua come lo sblocco. */
    public static final String LOCK_DONE = "message." + RedstoneExoframes.MOD_ID + ".station.lock.done";
    /**
     * La risposta di "Ripara" e di "Tutto" con il pezzo scelto al massimo (design M4 §19.3 e §19.4, scelta 4): nulla
     * e' cambiato e nulla si e' pagato.
     */
    public static final String NOT_NEEDED = "message." + RedstoneExoframes.MOD_ID + ".station.not_needed";
    /**
     * La risposta di "Ripara" e di "Tutto" con tutti i pezzi scelti e ogni pezzo riparabile al massimo (design M4
     * §19.3).
     */
    public static final String NONE_NEEDED = "message." + RedstoneExoframes.MOD_ID + ".station.none_needed";
    /**
     * La risposta quando manca cio' che si paga, con due argomenti, un numero come testo e un nome: di "Ripara" e di
     * "Tutto" senza neanche un'unita' di materiale (design M4 §19.3 e §19.4, scelta 4) "1" e il nome del materiale
     * ({@link RepairMaterial#nameArg}); della vernice senza abbastanza tinte (design M4 §21.3, punto 7) quante ne vuole
     * tutto il clic e il nome della prima che manca ({@link DyeStacks#nameArg}); di cio' che si costruisce (design
     * moduli §7.3) quanti ne vuole il costo e il nome del primo materiale che non basta. La stessa frase sta nella riga
     * dei costi con il mouse su "Build" spento (§7.1).
     */
    public static final String MISSING = "message." + RedstoneExoframes.MOD_ID + ".station.missing";
    /**
     * La risposta di "applica" quando il preset porterebbe una regione a un colore che nessuna tinta fa (design M4
     * §21.8), per esempio quello di un telaio dipinto con un comando: nulla e' cambiato e nulla si e' pagato. E' anche
     * il suggerimento di "applica" spento per la stessa ragione (design M4 §21.4, punto 6).
     */
    public static final String NOT_A_DYE = "message." + RedstoneExoframes.MOD_ID + ".station.not_a_dye";
    /**
     * La risposta a un modulo sul pezzo sbagliato (design moduli §7.1): dove va. La chiave continua con il nome della
     * famiglia del modulo in minuscolo ({@code ModuleFamily}).
     */
    public static final String GOES_ON_PREFIX = "message." + RedstoneExoframes.MOD_ID + ".station.goes_on.";
    /** La risposta a un modulo su un pezzo che ha tutti i posti occupati (design moduli §7.1). */
    public static final String NO_MODULE_SLOT = "message." + RedstoneExoframes.MOD_ID + ".station.no_module_slot";
    /** La risposta a un modulo che quel pezzo ha gia' (design moduli §7.1). */
    public static final String MODULE_FITTED = "message." + RedstoneExoframes.MOD_ID + ".station.module_fitted";
    /**
     * La risposta a un modulo che vuole un pezzo di un livello piu' alto (design moduli §7.1), con il nome di quel
     * livello come argomento.
     */
    public static final String TIER_TOO_LOW = "message." + RedstoneExoframes.MOD_ID + ".station.tier_too_low";

    /**
     * Tutte le chiavi qui sopra, con i quattro nomi delle condizioni e le quattro famiglie dei moduli al posto dei
     * loro prefissi.
     */
    public static final List<String> KEYS = List.of(CELL, ALL_PIECES, EMPTY_SLOT, DURABILITY, ROTATE, ALL, EMPTY,
            UNMOUNT, HOLDS_ARMOR, HOLDS_ARMOR_HOW, LOCKED, UNLOCKED, OWNER_ONLY, EVERYONE, REINFORCED, REPAIR,
            REPAIR_ALL, REPAIR_TIP, REPAIR_REACH, COST, HAVE, FREE, MISSING_TIP, PRIMARY, SECONDARY, NO_SECONDARY,
            TIER_COLOUR, COST_HAVE, NO_COST, NO_CHANGE, AMOUNT, DYES, DYES_LACK, PRESET, PRESETS, PRESET_EMPTY,
            PRESET_APPLY, PRESET_NONE, PRESET_SAVE, PRESET_REPLACES, NOTHING_TO_SAVE, PRESETS_READ_ONLY,
            CRAFT, BUILD, MODULE_NEEDS_PAIR, MODULE_NO_PLACE, MODULE_PIECE_BROKEN, MODULE_TAKE_OFF,
            CONDITION_PREFIX + "intact", CONDITION_PREFIX + "damaged", CONDITION_PREFIX + "critical",
            CONDITION_PREFIX + "broken", FAILED, UNLOCK_DONE, LOCK_DONE, NOT_NEEDED, NONE_NEEDED, MISSING, NOT_A_DYE,
            GOES_ON_PREFIX + "helmet", GOES_ON_PREFIX + "torso", GOES_ON_PREFIX + "arm", GOES_ON_PREFIX + "legs",
            NO_MODULE_SLOT, MODULE_FITTED, TIER_TOO_LOW);

    private StationTexts() {
    }
}
