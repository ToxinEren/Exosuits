package com.toxineren.exoframes.compat.impl;

import com.toxineren.exoframes.compat.NbtKeys;
import com.toxineren.exoframes.compat.SuitSummary;
import com.toxineren.exoframes.compat.SuitSummary.PieceLook;
import com.toxineren.exoframes.core.armor.PieceCondition;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.armor.Tier;
import com.toxineren.exoframes.core.module.MountedModule;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;

/**
 * Lettura e scrittura del riassunto visivo ({@link SuitSummary}) sotto la chiave {@link NbtKeys#VISUAL} del tag
 * radice di uno stack: {@code visual: {pieces: {<slot>: {tier, condition, color_primary?, color_secondary?,
 * decals?, modules?, idle?}}, unlit?, visor?}}. Gli id di slot, livello e moduli passano da {@link SchemaIds},
 * l'aspetto e i moduli da {@link PieceTags}. Nessuna condizione di versione.
 * <p>
 * {@link NbtKeys#UNLIT} si scrive solo a luci spente: il riassunto di un telaio acceso resta quello di prima della
 * chiave (design exoframe pesante §12.8). Allo stesso modo {@link NbtKeys#MODULES}, {@link NbtKeys#IDLE} e
 * {@link NbtKeys#VISOR} si scrivono solo se servono: un telaio senza moduli resta quello di prima di loro (design
 * moduli §15.3).
 * <p>
 * La lettura non lancia mai (i dati degli item non sono fidati): si guardano solo le voci dei sei slot noti, quindi
 * le chiavi sconosciute o in eccesso non costano nulla; una voce non compound, senza livello di tipo string o con un
 * livello sconosciuto si salta; una condizione assente, non string o sconosciuta vale {@link PieceCondition#INTACT};
 * un modulo sconosciuto si salta; le luci sono accese se {@link NbtKeys#UNLIT} manca, e' falsa o non e' un numero, e
 * il visore e' spento se {@link NbtKeys#VISOR} manca o non e' vera.
 */
final class SuitSummaryTags {
    private SuitSummaryTags() {
    }

    /**
     * Il riassunto nel tag radice; vuoto se {@link NbtKeys#VISUAL} manca o non e' un compound. Un {@code visual}
     * senza {@link NbtKeys#PIECES} compound vale il telaio nudo.
     */
    static Optional<SuitSummary> read(CompoundTag root) {
        if (!root.contains(NbtKeys.VISUAL, Tag.TAG_COMPOUND)) {
            return Optional.empty();
        }
        CompoundTag visual = root.getCompound(NbtKeys.VISUAL);
        CompoundTag pieces = visual.getCompound(NbtKeys.PIECES);
        Map<PieceSlot, PieceLook> looks = new EnumMap<>(PieceSlot.class);
        for (PieceSlot slot : PieceSlot.values()) {
            String key = SchemaIds.slotId(slot);
            if (!pieces.contains(key, Tag.TAG_COMPOUND)) {
                continue;
            }
            CompoundTag entry = pieces.getCompound(key);
            if (!entry.contains(NbtKeys.TIER, Tag.TAG_STRING)) {
                continue;
            }
            Tier tier = SchemaIds.tierById(entry.getString(NbtKeys.TIER));
            if (tier != null) {
                looks.put(slot, new PieceLook(tier, readCondition(entry), PieceTags.readAppearance(entry),
                        readModules(entry)));
            }
        }
        return Optional.of(new SuitSummary(looks, !visual.getBoolean(NbtKeys.UNLIT),
                visual.getBoolean(NbtKeys.VISOR)));
    }

    /** I moduli noti del pezzo, nell'ordine della lista; quelli nominati da {@link NbtKeys#IDLE} non funzionano. */
    private static List<MountedModule> readModules(CompoundTag entry) {
        ListTag idle = entry.getList(NbtKeys.IDLE, Tag.TAG_STRING);
        return PieceTags.readModules(entry).stream()
                .map(module -> new MountedModule(module, !idle.contains(StringTag.valueOf(module.id()))))
                .toList();
    }

    /** Scrive il riassunto nel tag radice, sostituendo quello presente; le altre chiavi della radice restano. */
    static void write(CompoundTag root, SuitSummary summary) {
        CompoundTag pieces = new CompoundTag();
        for (Map.Entry<PieceSlot, PieceLook> entry : summary.pieces().entrySet()) {
            PieceLook look = entry.getValue();
            CompoundTag tag = new CompoundTag();
            tag.putString(NbtKeys.TIER, look.tier().id());
            tag.putString(NbtKeys.CONDITION, conditionId(look.condition()));
            PieceTags.writeAppearance(tag, look.appearance());
            writeModules(tag, NbtKeys.MODULES, look.modules().stream());
            writeModules(tag, NbtKeys.IDLE, look.modules().stream().filter(module -> !module.works()));
            pieces.put(SchemaIds.slotId(entry.getKey()), tag);
        }
        CompoundTag visual = new CompoundTag();
        visual.put(NbtKeys.PIECES, pieces);
        if (!summary.lit()) {
            visual.putBoolean(NbtKeys.UNLIT, true);
        }
        if (summary.visorOn()) {
            visual.putBoolean(NbtKeys.VISOR, true);
        }
        root.put(NbtKeys.VISUAL, visual);
    }

    /** La lista degli id di quei moduli sotto la chiave, se ce n'e' almeno uno. */
    private static void writeModules(CompoundTag tag, String key, Stream<MountedModule> modules) {
        ListTag ids = new ListTag();
        modules.forEach(module -> ids.add(StringTag.valueOf(module.type().id())));
        if (!ids.isEmpty()) {
            tag.put(key, ids);
        }
    }

    /** L'id di una condizione nello schema: il nome dell'enum in minuscolo. */
    private static String conditionId(PieceCondition condition) {
        return condition.name().toLowerCase(Locale.ROOT);
    }

    /** La condizione della voce; {@link PieceCondition#INTACT} se assente, non string o sconosciuta (con avviso). */
    private static PieceCondition readCondition(CompoundTag entry) {
        if (!entry.contains(NbtKeys.CONDITION, Tag.TAG_STRING)) {
            return PieceCondition.INTACT;
        }
        String id = entry.getString(NbtKeys.CONDITION);
        for (PieceCondition condition : PieceCondition.values()) {
            if (conditionId(condition).equals(id)) {
                return condition;
            }
        }
        SchemaIds.warnUnknown("piece condition", id);
        return PieceCondition.INTACT;
    }
}
