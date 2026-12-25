package com.toxineren.exoframes.station;

import com.toxineren.exoframes.core.config.ExoframesConfig;
import com.toxineren.exoframes.core.station.StationView;
import net.minecraft.server.level.ServerPlayer;

/**
 * La vernice alla stazione, sul server (design M4 §21): cio' che la vista ne porta al client ({@link #info}).
 */
final class StationPaint {
    private StationPaint() {
    }

    /**
     * I dati della vernice per la vista del giocatore (design M4 §21.7): le tinte che ha ({@link DyeStacks#count}) e i
     * due costi della config del server, le tinte per una regione ({@code station.paintDyesPerRegion}) e quelle per una
     * regione di un preset ({@code station.presetDyesPerRegion}). I tre preset sono vuoti e non in sola lettura: il
     * server non ne tiene ancora nessuno.
     */
    static StationView.PaintInfo info(ServerPlayer player, ExoframesConfig.Station config) {
        return new StationView.PaintInfo(DyeStacks.count(player), config.paintDyesPerRegion,
                config.presetDyesPerRegion, StationView.PaintInfo.NONE.presets(), false);
    }
}
