package com.toxineren.exoframes.client;

import com.toxineren.exoframes.core.station.DyePalette;
import com.toxineren.exoframes.core.station.PaintRegion;
import com.toxineren.exoframes.core.station.StationView.PaintInfo;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;

/**
 * Che cosa c'e' in un punto della schermata della stazione (design M4 §21.7), in Java puro: il widget che prende il
 * clic li' e, dove ce ne sono piu' d'uno uguali, quale. Serve al clic, al widget disegnato premuto o sotto il mouse, al
 * colore in prova e alla riga dei costi: guardano tutti lo stesso bersaglio.
 *
 * @param index per {@link Widget#PLACE} il posto (0-5 i pezzi nell'ordine di {@code PieceSlot},
 *              {@link StationLayout#CELL_PLACE} la cella), per {@link Widget#REGION} il posto in {@link PaintRegion},
 *              per {@link Widget#DYE} la tinta di {@link DyePalette}, per {@link Widget#APPLY} e {@link Widget#SAVE}
 *              il preset, da 0; 0 per i widget che sono uno solo
 * @throws NullPointerException se il widget e' null
 */
record StationTarget(Widget widget, int index) {
    /** I widget della schermata che prendono il clic. */
    enum Widget {
        /** Un posto del pannello del telaio: un pezzo o la cella. */
        PLACE,
        /** Il pulsante "Tutti". */
        ALL,
        /** La freccia che smonta la scelta. */
        UNMOUNT,
        /** Il pulsante "Ripara", che ripara la scelta di un'unita' di materiale. */
        REPAIR,
        /** Il pulsante "Tutto", che ripara la scelta fin dove si arriva. */
        REPAIR_ALL,
        /** Il lucchetto, che blocca o sblocca il telaio. */
        LOCK,
        /** Un pulsante delle regioni: quale regione dipingono le tinte e il predefinito. */
        REGION,
        /** Una tinta della tavolozza, che dipinge la scelta. */
        DYE,
        /** Il predefinito, che riporta la scelta al colore del livello. */
        TIER_COLOUR,
        /** "Applica" di un preset, che da' i suoi colori ai pezzi del telaio. */
        APPLY,
        /** "Salva" di un preset, che ci mette i colori del telaio. */
        SAVE
    }

    StationTarget {
        Objects.requireNonNull(widget, "widget must not be null");
    }

    /**
     * Il bersaglio nel punto (x, y), relativo all'angolo della schermata; vuoto dove nessun widget prende il clic. Le
     * tinte e il predefinito si prendono in tutta la loro zona ({@link StationLayout#dyeZone},
     * {@link StationLayout#TIER_COLOUR_ZONE}): si toccano, cosi' passando da una all'altra c'e' sempre un bersaglio
     * (design M4 §21.4, punti 2 e 3).
     */
    static Optional<StationTarget> at(double x, double y) {
        OptionalInt place = StationLayout.placeAt(x, y);
        if (place.isPresent()) {
            return Optional.of(new StationTarget(Widget.PLACE, place.getAsInt()));
        }
        if (StationLayout.ALL_BUTTON.contains(x, y)) {
            return Optional.of(new StationTarget(Widget.ALL, 0));
        }
        if (StationLayout.UNMOUNT.contains(x, y)) {
            return Optional.of(new StationTarget(Widget.UNMOUNT, 0));
        }
        if (StationLayout.REPAIR.contains(x, y)) {
            return Optional.of(new StationTarget(Widget.REPAIR, 0));
        }
        if (StationLayout.REPAIR_ALL.contains(x, y)) {
            return Optional.of(new StationTarget(Widget.REPAIR_ALL, 0));
        }
        if (StationLayout.LOCK.contains(x, y)) {
            return Optional.of(new StationTarget(Widget.LOCK, 0));
        }
        if (StationLayout.REGION_PRIMARY.contains(x, y)) {
            return Optional.of(new StationTarget(Widget.REGION, PaintRegion.PRIMARY.ordinal()));
        }
        if (StationLayout.REGION_SECONDARY.contains(x, y)) {
            return Optional.of(new StationTarget(Widget.REGION, PaintRegion.SECONDARY.ordinal()));
        }
        for (int dye = 0; dye < DyePalette.DYES; dye++) {
            if (StationLayout.dyeZone(dye).contains(x, y)) {
                return Optional.of(new StationTarget(Widget.DYE, dye));
            }
        }
        if (StationLayout.TIER_COLOUR_ZONE.contains(x, y)) {
            return Optional.of(new StationTarget(Widget.TIER_COLOUR, 0));
        }
        for (int preset = 0; preset < PaintInfo.PRESETS; preset++) {
            if (StationLayout.presetApply(preset).contains(x, y)) {
                return Optional.of(new StationTarget(Widget.APPLY, preset));
            }
            if (StationLayout.presetSave(preset).contains(x, y)) {
                return Optional.of(new StationTarget(Widget.SAVE, preset));
            }
        }
        return Optional.empty();
    }
}
