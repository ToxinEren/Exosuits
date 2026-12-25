package com.toxineren.exoframes.compat.impl;

import com.toxineren.exoframes.RedstoneExoframes;
import com.toxineren.exoframes.compat.NbtKeys;
import com.toxineren.exoframes.core.station.ColorPreset;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.SharedConstants;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.DimensionDataStorage;
//? if >=1.21 {
import net.minecraft.core.HolderLookup;
//?}

/**
 * I preset di colori di tutti i giocatori del mondo (design M4 §21.5), salvati nel DimensionDataStorage dell'overworld
 * con nome {@link #NAME} (file {@code data/redstone_exoframes_presets.dat}, accanto a quello del registro dei telai).
 * Il formato del tag, con le regole di tolleranza, sta in {@link PresetTags}; qui restano i preset in memoria, il file,
 * il recupero, la sola lettura e il salvataggio.
 * <p>
 * Ha la forma di {@link FrameStateSavedData} e lo stesso scrittore ({@link RegistryFile}), con tre differenze, perche'
 * tiene colori e non oggetti. Lo salva solo il gioco: un arresto brusco puo' perdere gli ultimi preset salvati, mai
 * tinte ne' oggetti. Un file che il gioco legge ma che non e' un file di preset vale come uno che non si legge, quindi
 * vale la copia precedente ({@link #orRecovered}). E quando nulla si legge si riparte da vuoto, se cosi' non si perde
 * altro ({@link #start}). Dopo un recupero il primo salvataggio rimette il file, e l'ERROR che lo dice esce una volta
 * sola.
 */
final class PresetSavedData extends SavedData {
    static final String NAME = "redstone_exoframes_presets";
    /** Versione dello schema che questo codice sa leggere e scrive. */
    static final int CURRENT_SCHEMA = 1;

    /** Che cosa si usa quando ne' il gioco ne' la mod leggono il file ({@link #start}). */
    enum Start {
        /** I preset della copia precedente. */
        COPY,
        /** Preset vuoti, in cui si puo' salvare. */
        EMPTY,
        /** Preset vuoti in sola lettura fino al riavvio: nulla si scrive. */
        READ_ONLY
    }

    /**
     * I tre preset di ogni giocatore che ne ha salvati. Mappa e liste sono immutabili, e un preset salvato le
     * sostituisce intere: la vista della stazione confronta i preset per uguaglianza (design M4 §5.14).
     */
    private Map<UUID, List<ColorPreset>> players = Map.of();
    /** Cio' che nel file non era la voce di un giocatore, sotto la sua chiave: si riscrive identico. */
    private final Map<String, Tag> unread = new HashMap<>();
    /**
     * Il tag che {@link #write} da' quando il dato e' in sola lettura per il suo file, altrimenti null: quello letto,
     * se viene da una versione piu' recente della mod; il solo marcatore {@link FrameStateSavedData#UNREADABLE_SCHEMA}
     * se il file non si e' potuto leggere, cosi' chi rilegge quel tag ha di nuovo un dato in sola lettura.
     */
    private CompoundTag readOnlyTag;
    /**
     * Quanti rifiuti dei preset sono aperti ({@code GameTests.refusePresets}, solo per i test): finche' e' sopra zero
     * il dato e' in sola lettura ({@link #readOnly}), senza log. I preset restano in memoria, e {@link #write} da'
     * quelli: non c'e' un tag da tenere.
     */
    int refusals;
    /**
     * Vero se il dato non viene da un file di preset, e i file non sono ancora stati guardati: e' nato vuoto dalla
     * factory, o da un tag che non e' di preset ({@link #orRecovered}).
     */
    private boolean notRead;
    /** Vero dopo l'ERROR per una scrittura fallita, fino alla prossima scrittura riuscita. */
    private boolean writeFailureLogged;

    /** Il dato del mondo del server, creato vuoto se non esiste ancora: {@link #get(DimensionDataStorage, Path)}. */
    static PresetSavedData get(MinecraftServer server) {
        return get(server.overworld().getDataStorage(), FrameStateSavedData.dataFolder(server));
    }

    /**
     * Il dato di {@code storage}, che tiene i suoi file in {@code folder}: lo legge il gioco con la factory della mod.
     * Se il gioco non ha letto il file (lo dice solo nel log e fa nascere il dato vuoto), o se cio' che ha letto non e'
     * un file di preset, la prima richiesta guarda i file e mette in {@code storage} il dato da usare
     * ({@link #orRecovered}). Il server apre cosi' il suo dato; i test ne aprono altri su cartelle temporanee.
     */
    static PresetSavedData get(DimensionDataStorage storage, Path folder) {
        Supplier<PresetSavedData> fresh = () -> {
            PresetSavedData data = new PresetSavedData();
            data.notRead = true;
            return data;
        };
        Function<CompoundTag, PresetSavedData> loader = PresetSavedData::load;
        //? if >=1.21 {
        PresetSavedData data = storage.computeIfAbsent(
                new SavedData.Factory<>(fresh, (tag, provider) -> loader.apply(tag), null), NAME);
        //?} else {
        /*PresetSavedData data = storage.computeIfAbsent(loader, fresh, NAME);*/
        //?}
        PresetSavedData used = data.orRecovered(folder);
        if (used != data) {
            storage.set(NAME, used);
        }
        return used;
    }

    /**
     * Il dato del tag sotto {@code data}. Con uno schema piu' recente o non numerico tiene il tag letto ed e' in sola
     * lettura, con un ERROR; un tag che non e' di preset da' un dato vuoto da passare a {@link #orRecovered}. Non
     * lancia mai: un'eccezione varrebbe come un file rovinato per tutti i giocatori.
     */
    static PresetSavedData load(CompoundTag tag) {
        PresetSavedData data = new PresetSavedData();
        switch (PresetTags.contentOf(tag)) {
            case PRESETS -> {
                Map<UUID, List<ColorPreset>> read = new HashMap<>();
                PresetTags.read(tag, read, data.unread);
                data.players = Map.copyOf(read);
            }
            case NEWER -> {
                data.readOnlyTag = tag.copy();
                RedstoneExoframes.LOGGER.error("Color presets saved with schema {} (known: {}): read-only this "
                        + "session, the file is not written",
                        SchemaIds.safeId(String.valueOf(tag.get(NbtKeys.SCHEMA))), CURRENT_SCHEMA);
            }
            case OTHER -> data.notRead = true;
        }
        return data;
    }

    /**
     * Questo dato, se viene da un file di preset; altrimenti quello che danno i file in {@code folder}
     * ({@link #afterUnreadFile}).
     */
    PresetSavedData orRecovered(Path folder) {
        return notRead ? afterUnreadFile(folder.resolve(NAME + ".dat")) : this;
    }

    /**
     * Il dato da usare quando il gioco non ha letto {@code file}, o non ci ha trovato dei preset. Prima la mod legge da
     * se' lo stesso file: il gioco puo' non averlo letto per una ragione che non sta nel file (un altro processo che lo
     * teneva aperto, un errore nel percorso di lettura di un loader); se si legge si usa com'e', con un WARN, e nulla
     * si sposta. Altrimenti {@link RegistryFile#recover} guarda la copia precedente e mette da parte il file rovinato,
     * e che cosa si usa lo dice {@link #start}. Il dato della copia, e quello che riparte da vuoto, sono da salvare: il
     * primo salvataggio del gioco rimette il file. Ogni caso diverso dal mondo nuovo scrive un ERROR.
     */
    static PresetSavedData afterUnreadFile(Path file) {
        PresetSavedData itself = readItself(file);
        if (itself != null) {
            RedstoneExoframes.LOGGER.warn("The game could not read the color preset file {}, but the mod read it "
                    + "itself: using it as it is", file);
            return itself;
        }
        RegistryFile.Recovery recovery = RegistryFile.recover(file);
        if (recovery.kind() == RegistryFile.Kind.NEW) {
            return new PresetSavedData();
        }
        Path previous = RegistryFile.oldCopy(file);
        return switch (start(recovery)) {
            case COPY -> {
                if (recovery.missing()) {
                    RedstoneExoframes.LOGGER.error("Color preset file {} is missing: using the previous copy {}. "
                            + "Presets saved after that copy are lost", file, previous);
                } else {
                    RedstoneExoframes.LOGGER.error("Color preset file {} could not be read: using the previous copy "
                            + "{}; the unreadable file is kept as {}. Presets saved after that copy are lost", file,
                            previous, recovery.keptAs());
                }
                PresetSavedData fromCopy = load(recovery.root().getCompound("data"));
                fromCopy.setDirty();
                yield fromCopy;
            }
            case EMPTY -> {
                if (recovery.missing()) {
                    RedstoneExoframes.LOGGER.error("Color preset file {} is missing and its previous copy {} could "
                            + "not be read: all color presets start empty", file, previous);
                } else {
                    RedstoneExoframes.LOGGER.error("Color preset file {} could not be read, nor its previous copy {}: "
                            + "all color presets start empty; the unreadable file is kept as {}", file, previous,
                            recovery.keptAs());
                }
                PresetSavedData empty = new PresetSavedData();
                empty.setDirty();
                yield empty;
            }
            case READ_ONLY -> {
                if (recovery.previousReadable()) {
                    RedstoneExoframes.LOGGER.error("Color preset file {} could not be read and could not be moved "
                            + "aside; its previous copy {} is good and is left as it is: color presets are read-only "
                            + "this session", file, previous);
                } else {
                    RedstoneExoframes.LOGGER.error("Color preset file {} could not be read, nor its previous copy {}, "
                            + "and it could not be kept aside: color presets are read-only this session", file,
                            previous);
                }
                PresetSavedData readOnly = new PresetSavedData();
                readOnly.readOnlyTag = new CompoundTag();
                readOnly.readOnlyTag.putString(NbtKeys.SCHEMA, FrameStateSavedData.UNREADABLE_SCHEMA);
                yield readOnly;
            }
        };
    }

    /**
     * Che cosa si usa quando il file non si legge e il mondo non e' nuovo: i cinque casi di design M4 §21.5, punto 7,
     * decisi solo qui.
     * <ul>
     * <li>Il file rovinato e' ancora al suo posto accanto a una copia precedente che si legge: sola lettura. Un
     * salvataggio copierebbe il file rovinato sopra la copia ({@link RegistryFile#write}), l'unica buona rimasta; che
     * il file rovinato sia stato copiato da parte non cambia nulla.</li>
     * <li>La copia precedente e' buona, e il file mancava o e' stato spostato: la copia.</li>
     * <li>Nessuna copia buona, e il file mancava o e' al sicuro da parte: preset vuoti, in cui si puo' salvare. Una
     * copia che si legge ma non e' un file di preset non e' buona.</li>
     * <li>Nessuna copia buona, e il file rovinato non si e' potuto mettere da parte: sola lettura, perche' cio' che ne
     * resta sta solo li'.</li>
     * </ul>
     */
    static Start start(RegistryFile.Recovery recovery) {
        if (recovery.kind() == RegistryFile.Kind.UNREADABLE && recovery.previousReadable()) {
            return Start.READ_ONLY;
        }
        if (recovery.kind() == RegistryFile.Kind.PREVIOUS
                && PresetTags.contentOf(recovery.root().getCompound("data")) != PresetTags.Content.OTHER) {
            return Start.COPY;
        }
        return recovery.missing() || recovery.keptAs() != null ? Start.EMPTY : Start.READ_ONLY;
    }

    /** Il dato del file letto dalla mod da se'; null se manca, non si legge o non e' un file di preset. */
    private static PresetSavedData readItself(Path file) {
        if (!Files.exists(file)) {
            return null;
        }
        try {
            PresetSavedData data = load(RegistryFile.read(file).getCompound("data"));
            return data.notRead ? null : data;
        } catch (IOException | RuntimeException e) {
            return null;
        }
    }

    /** I tre preset del giocatore, vuoti quelli che non ha salvato, tutti in sola lettura. */
    List<ColorPreset> presets(UUID player) {
        Objects.requireNonNull(player, "player must not be null");
        return readOnly() ? PresetTags.NONE : players.getOrDefault(player, PresetTags.NONE);
    }

    /**
     * Mette {@code colours} al posto del preset {@code preset} (0-2) del giocatore e, se cambia qualcosa, segna il dato
     * da salvare. Una voce non letta sotto la chiave del giocatore se ne va con il suo primo preset salvato.
     *
     * @return false in sola lettura, e nulla cambia
     * @throws IndexOutOfBoundsException se {@code preset} non e' 0, 1 o 2
     */
    boolean savePreset(UUID player, int preset, ColorPreset colours) {
        Objects.requireNonNull(colours, "colours must not be null");
        Objects.checkIndex(preset, PresetTags.NONE.size());
        List<ColorPreset> before = presets(player);
        if (readOnly()) {
            return false;
        }
        if (before.get(preset).equals(colours)) {
            return true;
        }
        List<ColorPreset> after = new ArrayList<>(before);
        after.set(preset, colours);
        Map<UUID, List<ColorPreset>> changed = new HashMap<>(players);
        changed.put(player, List.copyOf(after));
        players = Map.copyOf(changed);
        unread.remove(player.toString());
        setDirty();
        return true;
    }

    /**
     * Vero se questa versione della mod non deve cambiare ne' riscrivere il dato: il file viene da una versione piu'
     * recente, o e' rovinato e riscriverlo perderebbe cio' che ne resta ({@link #start}). Vero anche finche' un test
     * tiene aperto un rifiuto ({@link #refusals}).
     */
    boolean readOnly() {
        return readOnlyTag != null || refusals > 0;
    }

    /** In sola lettura il dato non risulta mai da salvare: questa versione non riscrive il file. */
    @Override
    public boolean isDirty() {
        return !readOnly() && super.isDirty();
    }

    //? if >=1.21 {
    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
        return write(tag);
    }

    @Override
    public void save(File file, HolderLookup.Provider provider) {
        saveFile(file.toPath());
    }
    //?} else {
    /*@Override
    public CompoundTag save(CompoundTag tag) {
        return write(tag);
    }

    @Override
    public void save(File file) {
        saveFile(file.toPath());
    }*/
    //?}

    /**
     * Il salvataggio del gioco ({@code DimensionDataStorage.save}): se il dato e' da salvare lo scrive nel formato del
     * gioco, la versione dei dati e il tag sotto {@code data} ({@link #saveTo}).
     */
    void saveFile(Path file) {
        if (!isDirty()) {
            return;
        }
        saveTo(file, fileRoot(SharedConstants.getCurrentVersion().getDataVersion().getVersion()),
                NbtIo::writeCompressed);
    }

    /** Il tag radice del file: {@link #write} sotto {@code data} e la versione dei dati, come lo scrive il gioco. */
    CompoundTag fileRoot(int dataVersion) {
        CompoundTag root = new CompoundTag();
        root.put("data", write(new CompoundTag()));
        return NbtUtils.addDataVersion(root, dataVersion);
    }

    /**
     * Scrive {@code root} in {@code file} con {@link RegistryFile#write} (file temporaneo, copia precedente,
     * spostamento atomico). Se fallisce il dato resta da salvare, il salvataggio dopo riprova, e un solo ERROR lo dice
     * fino alla prossima scrittura riuscita. Non lancia.
     *
     * @return true se il file e' stato scritto
     */
    boolean saveTo(Path file, CompoundTag root, RegistryFile.TagWriter writer) {
        try {
            RegistryFile.write(file, root, writer);
        } catch (IOException | RuntimeException e) {
            if (!writeFailureLogged) {
                writeFailureLogged = true;
                RedstoneExoframes.LOGGER.error("Could not save the color presets to {}: the previous file is kept, "
                        + "and the next save tries again", file, e);
            }
            return false;
        }
        writeFailureLogged = false;
        setDirty(false);
        return true;
    }

    /**
     * Scrive lo schema e i preset ({@link PresetTags#write}), o il tag da tenere se c'e' ({@link #readOnlyTag}), senza
     * lanciare. Guarda il tag e non {@link #readOnly}: con il solo rifiuto di un test non c'e' nulla da tenere.
     */
    CompoundTag write(CompoundTag tag) {
        if (readOnlyTag != null) {
            for (String key : readOnlyTag.getAllKeys()) {
                tag.put(key, readOnlyTag.get(key).copy());
            }
            return tag;
        }
        PresetTags.write(players, unread, tag);
        return tag;
    }
}
