package com.toxineren.exoframes.core.station;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Il listino di una stazione (design moduli §7.4): cio' che si costruisce su questo server, ogni cosa sotto la sua
 * chiave ({@link BuildCosts}) con il suo costo, nell'ordine in cui si elenca. Il server lo manda una volta sola, a chi
 * apre la stazione, e il menu lo tiene finche' resta aperto: cio' che la schermata mostra e' cio' che si paga, e il
 * client non legge mai i costi dalla propria config (§5.4).
 * <p>
 * Nella vista, che riparte a ogni cambio, viaggiano solo i conti di cio' che il giocatore possiede
 * ({@link StationView#owned()}), uno per materiale nell'ordine di {@link #materials()}.
 *
 * @throws NullPointerException se la mappa, una sua chiave o un suo costo sono null
 */
public record BuildOffers(Map<String, BuildCost> offers) {
    public BuildOffers {
        Map<String, BuildCost> copy = new LinkedHashMap<>();
        Objects.requireNonNull(offers, "offers must not be null").forEach((key, cost) -> copy.put(
                Objects.requireNonNull(key, "key must not be null"),
                Objects.requireNonNull(cost, "cost must not be null")));
        offers = Collections.unmodifiableMap(copy);
    }

    /** Gli id dei materiali di tutte le voci, ognuno una volta sola, nell'ordine in cui compaiono. */
    public List<String> materials() {
        return offers.values().stream().flatMap(cost -> cost.lines().stream()).map(BuildCost.Line::item).distinct()
                .toList();
    }
}
