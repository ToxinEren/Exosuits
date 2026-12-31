package com.toxineren.exoframes.core.frame;

import java.util.Map;
import java.util.Objects;

/**
 * Da quanti tick qualcuno e' entrato in un telaio (design M4 §23.3), contati sul suo contatore dei tick, che con il
 * gioco in pausa sta fermo. Il conto comincia al tick dopo quello in cui lo si viene a sapere: il primo che fa dentro
 * il telaio.
 * <p>
 * Quando due chiavi sono la stessa lo decide la mappa, che da' chi crea il conto. Per i giocatori ne serve una che li
 * confronta per identita': chi rinasce e' un oggetto nuovo con lo stesso id e il contatore da zero, e non deve
 * ereditare l'inizio di prima.
 */
public final class EntryClock<K> {
    /** Per ciascuno, il valore del suo contatore a cui il conto e' a zero. */
    private final Map<K, Integer> starts;

    public EntryClock(Map<K, Integer> starts) {
        this.starts = Objects.requireNonNull(starts, "starts");
    }

    /** {@code who} entra adesso, con il suo contatore a {@code tickCount}: il conto comincia, o ricomincia. */
    public void start(K who, int tickCount) {
        starts.put(who, tickCount + 1);
    }

    /**
     * I tick passati dall'inizio per {@code who}, con il suo contatore a {@code tickCount} e la frazione del tick in
     * corso: mai sotto 0, nemmeno prima dell'inizio, e {@link Float#POSITIVE_INFINITY} se non e' mai entrato.
     */
    public float since(K who, int tickCount, float partialTick) {
        Integer start = starts.get(who);
        return start == null ? Float.POSITIVE_INFINITY : Math.max(0f, tickCount - start + partialTick);
    }
}
