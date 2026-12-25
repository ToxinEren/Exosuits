package com.toxineren.exoframes.compat.impl;

import com.toxineren.exoframes.compat.NbtKeys;
import com.toxineren.exoframes.core.armor.Appearance;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.station.ColorPreset;
import com.toxineren.exoframes.core.station.Colors;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;

/**
 * Il formato dei preset di colori nel tag sotto {@code data} del loro file ({@link PresetSavedData}), design M4 §21.5,
 * punti 5, 8 e 10: la lettura in mappe e la scrittura dalle mappe, con le regole di tolleranza.
 * <p>
 * Tre assenze diverse: un colore assente e' il colore del livello, uno slot assente e' uno slot che il preset non
 * tocca, un preset assente e' vuoto. Uno slot presente senza colori e' percio' una coppia di due colori del livello, e
 * si scrive. I colori si leggono e si scrivono come quelli dei pezzi ({@link PieceTags}).
 * <p>
 * La lettura non lancia mai, qualunque tag trovi: un'eccezione varrebbe come un file rovinato per tutti i giocatori. In
 * {@link NbtKeys#PLAYERS} cio' che non e' la voce di un giocatore, una chiave che non e' un UUID come lo scrive questa
 * classe o un valore che non e' un compound, si salta e si riscrive identico. Dentro la voce di un giocatore cio' che
 * non si capisce (un preset in piu', uno slot sconosciuto, un preset o uno slot che non e' un compound) vale come
 * assente, e il salvataggio dopo lo cancella. Ogni caso ha un WARN, una volta per chiave. Percio' chi aggiunge uno slot
 * o un quarto preset alza {@link PresetSavedData#CURRENT_SCHEMA}: una versione piu' vecchia della mod apre il file in
 * sola lettura invece di perderne un pezzo.
 */
final class PresetTags {
    /** I tre preset di chi non ne ha salvato nessuno. */
    static final List<ColorPreset> NONE = List.of(ColorPreset.EMPTY, ColorPreset.EMPTY, ColorPreset.EMPTY);
    /** Le chiavi dei preset nella voce di un giocatore, nell'ordine della lista. */
    private static final List<String> PRESET_KEYS = List.of(NbtKeys.PRESET_1, NbtKeys.PRESET_2, NbtKeys.PRESET_3);

    /** Che cosa e' il tag sotto {@code data} di un file ({@link #contentOf}). */
    enum Content {
        /** Un file di preset che questa versione legge. */
        PRESETS,
        /** Un file di preset con uno schema piu' recente o non numerico: non si legge e non si riscrive. */
        NEWER,
        /** Non un file di preset, ma uno svuotato o scritto da altro: vale come un file che non si legge. */
        OTHER
    }

    private PresetTags() {
    }

    /**
     * Che cosa e' quel tag. Lo {@code schema} si guarda per primo, perche' una versione piu' recente puo' avere
     * cambiato tutto il resto; assente vale 1, se c'e' {@code players}. Lo {@code schema} da solo e' un file senza
     * preset; un tag senza l'uno ne' l'altro, o con un {@code players} che non e' un compound, non e' un file di
     * preset.
     */
    static Content contentOf(CompoundTag data) {
        boolean marked = data.contains(NbtKeys.SCHEMA);
        if (marked && (!data.contains(NbtKeys.SCHEMA, Tag.TAG_ANY_NUMERIC)
                || data.getInt(NbtKeys.SCHEMA) > PresetSavedData.CURRENT_SCHEMA)) {
            return Content.NEWER;
        }
        if (data.contains(NbtKeys.PLAYERS)) {
            return data.contains(NbtKeys.PLAYERS, Tag.TAG_COMPOUND) ? Content.PRESETS : Content.OTHER;
        }
        return marked ? Content.PRESETS : Content.OTHER;
    }

    /**
     * Legge un file di preset ({@link Content#PRESETS}): i tre preset di ogni giocatore in {@code players}, e in
     * {@code unread} cio' che non e' la voce di un giocatore, sotto la sua chiave.
     */
    static void read(CompoundTag data, Map<UUID, List<ColorPreset>> players, Map<String, Tag> unread) {
        CompoundTag section = data.getCompound(NbtKeys.PLAYERS);
        for (String key : section.getAllKeys()) {
            UUID player = playerOf(key);
            if (player == null || !section.contains(key, Tag.TAG_COMPOUND)) {
                unread.put(key, section.get(key).copy());
                String safe = SchemaIds.safeId(key);
                SchemaIds.warnOnce("color presets:" + safe, "Skipping color presets under the key {}, kept unread: {}",
                        safe, player == null ? "not a player id" : "not a compound");
                continue;
            }
            players.put(player, readPlayer(section.getCompound(key)));
        }
    }

    /**
     * Il giocatore di quella chiave, o null se non e' un UUID nella forma in cui lo scrive {@link #write}: altre forme
     * che Java accetta (con le maiuscole, o abbreviate) darebbero a due voci lo stesso giocatore.
     */
    private static UUID playerOf(String key) {
        try {
            UUID player = UUID.fromString(key);
            return player.toString().equals(key) ? player : null;
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static List<ColorPreset> readPlayer(CompoundTag entry) {
        for (String key : entry.getAllKeys()) {
            if (!PRESET_KEYS.contains(key)) {
                SchemaIds.warnUnknown("color preset", key);
            }
        }
        List<ColorPreset> presets = new ArrayList<>();
        for (String key : PRESET_KEYS) {
            warnUnlessCompound(entry, key, "color preset");
            presets.add(readPreset(entry.getCompound(key)));
        }
        return List.copyOf(presets);
    }

    private static ColorPreset readPreset(CompoundTag preset) {
        Map<PieceSlot, Colors> slots = new EnumMap<>(PieceSlot.class);
        for (String key : preset.getAllKeys()) {
            PieceSlot slot = SchemaIds.slotById(key);
            if (slot == null) {
                SchemaIds.warnUnknown("piece slot", key);
            } else if (!warnUnlessCompound(preset, key, "color preset slot")) {
                slots.put(slot, Colors.of(PieceTags.readAppearance(preset.getCompound(key))));
            }
        }
        return new ColorPreset(slots);
    }

    /** Vero, con un WARN, se la chiave (una di quelle note) c'e' ma il suo valore non e' un compound. */
    private static boolean warnUnlessCompound(CompoundTag tag, String key, String kind) {
        if (!tag.contains(key) || tag.contains(key, Tag.TAG_COMPOUND)) {
            return false;
        }
        SchemaIds.warnOnce(kind + " not a compound:" + key, "Dropping {} {} that is not a compound", kind, key);
        return true;
    }

    /**
     * Scrive in {@code data} lo {@code schema} e {@code players}: le voci saltate dalla lettura, identiche, e i preset
     * di ogni giocatore che ne ha almeno uno. Un preset vuoto non si scrive.
     */
    static void write(Map<UUID, List<ColorPreset>> players, Map<String, Tag> unread, CompoundTag data) {
        CompoundTag section = new CompoundTag();
        unread.forEach((key, value) -> section.put(key, value.copy()));
        players.forEach((player, presets) -> {
            CompoundTag entry = writePlayer(presets);
            if (!entry.isEmpty()) {
                section.put(player.toString(), entry);
            }
        });
        data.putInt(NbtKeys.SCHEMA, PresetSavedData.CURRENT_SCHEMA);
        data.put(NbtKeys.PLAYERS, section);
    }

    private static CompoundTag writePlayer(List<ColorPreset> presets) {
        CompoundTag entry = new CompoundTag();
        for (int i = 0; i < PRESET_KEYS.size(); i++) {
            ColorPreset preset = presets.get(i);
            if (preset.equals(ColorPreset.EMPTY)) {
                continue;
            }
            CompoundTag slots = new CompoundTag();
            preset.slots().forEach((slot, colours) -> {
                CompoundTag pair = new CompoundTag();
                PieceTags.writeAppearance(pair, colours.over(Appearance.DEFAULT));
                slots.put(SchemaIds.slotId(slot), pair);
            });
            entry.put(PRESET_KEYS.get(i), slots);
        }
        return entry;
    }
}
