package com.toxineren.exoframes.compat.impl;

import java.io.FilterOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.channels.Channels;
import java.nio.channels.FileChannel;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Stream;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
//? if >=1.21 {
import net.minecraft.nbt.NbtAccounter;
//?}

/**
 * Un file di dati della mod sul disco, quello del registro dei telai ({@link FrameStateSavedData}) o quello dei preset
 * di colori ({@link PresetSavedData}): come si scrive senza mai lasciare un file a meta' al posto di quello buono, e
 * che cosa si fa quando il gioco non ha potuto leggerlo. Solo file e tag: nessuna classe del gioco oltre a NBT, cosi'
 * i test JUnit la provano su cartelle temporanee.
 * <p>
 * Scrittura ({@link #write}): il tag va in un file temporaneo accanto ({@code <nome>-<numero>.tmp}, creato con i
 * permessi predefiniti dei file nuovi, 0644 con la umask usuale), che si forza sul disco; poi il file in uso, se
 * c'e', si copia accanto come copia precedente ({@code <nome>_old}, come fa il gioco per i file dei giocatori), e il
 * temporaneo prende il suo posto con uno spostamento atomico. In ogni momento il file in uso e' intero, il vecchio o il
 * nuovo. Una scrittura che fallisce prima della copia lascia il file in uso e la copia precedente come erano; una che
 * fallisce mentre rinnova la copia precedente lascia il file in uso intero, ma la copia precedente puo' mancare o
 * essere a meta'. Il temporaneo si cancella anche quando la scrittura fallisce; solo un arresto del processo durante la
 * scrittura puo' lasciarlo accanto, e nessuno lo toglie (il gioco non lo legge: si puo' cancellare a mano).
 * <p>
 * Lettura dopo un fallimento del gioco ({@link #recover}): il gioco legge il file da se' e, se non ci riesce, lo dice
 * solo nel log e da' alla mod un dato vuoto. Allora (dopo che chi chiama ha provato a leggere lo stesso file da se')
 * si guarda la copia precedente: se si legge, il file rovinato si mette da parte con un nome che dice che cos'e' e si
 * usa quella; se non si legge nemmeno quella, o il file rovinato non si puo' spostare, il file rovinato si copia da
 * parte e resta dov'e', e che cosa fare lo decide chi chiama: il registro, che tiene oggetti, resta in sola lettura,
 * cosi' nulla sovrascrive il file; i preset, che sono colori, possono ripartire da vuoto (design M4 §21.5, punto 7).
 * Chi riscrive il file deve sapere che cosa perde: {@link #write} copia il file in uso, anche rovinato, sopra la copia
 * precedente, quindi una copia buona accanto a un file rovinato che non si e' spostato non sopravvive a una scrittura
 * ({@link Recovery#previousReadable}). Un file messo da parte non si sovrascrive e non si cancella mai; una sessione
 * che ritrova lo stesso file rovinato (stesso contenuto di una copia gia' messa da parte) non ne fa un'altra copia.
 */
final class RegistryFile {
    /** Suffisso della copia precedente, accanto al file in uso. */
    static final String OLD_SUFFIX = "_old";
    /** Suffisso, seguito da data e ora, di un file che non si e' potuto leggere, messo da parte. */
    static final String UNREADABLE_SUFFIX = ".unreadable-";

    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss", Locale.ROOT);
    /** Per i nomi dei file temporanei. */
    private static final SecureRandom RANDOM = new SecureRandom();
    /** Quanti nomi provare per il file temporaneo prima di arrendersi. */
    private static final int TEMPORARY_ATTEMPTS = 100;

    private RegistryFile() {
    }

    /** Chi scrive il tag radice nel flusso; il flusso non va chiuso (lo chiude {@link #write}). */
    interface TagWriter {
        void write(CompoundTag root, OutputStream out) throws IOException;
    }

    /** Che cosa e' rimasto da leggere dopo che il gioco non ha letto il file. */
    enum Kind {
        /** Ne' il file ne' la copia precedente esistono: un mondo nuovo, il dato vuoto. */
        NEW,
        /**
         * La copia precedente si legge, e il file mancava o e' stato spostato da parte: {@link Recovery#root()} e' il
         * suo tag radice.
         */
        PREVIOUS,
        /**
         * Non c'e' un tag da usare: ne' il file ne' la copia precedente si leggono, oppure la copia si legge ma il file
         * rovinato non si e' potuto spostare. Che cosa fare lo decide chi chiama: il registro dei telai resta in sola
         * lettura, i preset guardano gli altri campi di {@link Recovery} ({@link PresetSavedData#start}).
         */
        UNREADABLE
    }

    /**
     * L'esito di {@link #recover}: il tipo; il tag radice della copia precedente (solo per {@link Kind#PREVIOUS}); dove
     * e' stato messo da parte il file che non si leggeva, spostato o copiato (null se mancava o non si e' potuto); se
     * il file mancava; se la copia precedente si legge, anche quando il tipo e' {@link Kind#UNREADABLE} perche' il
     * file rovinato non si e' potuto spostare.
     */
    record Recovery(Kind kind, CompoundTag root, Path keptAs, boolean missing, boolean previousReadable) {
        Recovery {
            Objects.requireNonNull(kind, "kind must not be null");
        }
    }

    /** La copia precedente del file: {@code <nome>_old} accanto. */
    static Path oldCopy(Path file) {
        return file.resolveSibling(file.getFileName() + OLD_SUFFIX);
    }

    /** Scrive il tag radice compresso, come il gioco scrive i dati salvati, con le garanzie della classe. */
    static void write(Path file, CompoundTag root) throws IOException {
        write(file, root, NbtIo::writeCompressed);
    }

    /** Come {@link #write(Path, CompoundTag)}, con chi scrive il tag dato (i test ne passano uno che fallisce). */
    static void write(Path file, CompoundTag root, TagWriter writer) throws IOException {
        Objects.requireNonNull(root, "root must not be null");
        Path target = file.toAbsolutePath();
        Path folder = target.getParent();
        Files.createDirectories(folder);
        Path temporary = createTemporary(folder, target.getFileName().toString());
        try {
            try (FileChannel channel = FileChannel.open(temporary, StandardOpenOption.WRITE,
                    StandardOpenOption.TRUNCATE_EXISTING)) {
                OutputStream stream = new FilterOutputStream(Channels.newOutputStream(channel)) {
                    @Override
                    public void write(byte[] bytes, int offset, int length) throws IOException {
                        out.write(bytes, offset, length);
                    }

                    @Override
                    public void close() throws IOException {
                        // chi scrive il tag chiude il suo flusso: il canale resta aperto per forzarlo sul disco
                        flush();
                    }
                };
                writer.write(root, stream);
                stream.flush();
                channel.force(true);
            }
            if (Files.exists(target)) {
                Files.copy(target, oldCopy(target), StandardCopyOption.REPLACE_EXISTING);
            }
            try {
                Files.move(temporary, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    /**
     * Crea accanto un file temporaneo vuoto con un nome nuovo, {@code <nome>-<numero>.tmp}, con
     * {@code Files.createFile} senza attributi, quindi con i permessi predefiniti dei file nuovi del processo (su POSIX
     * 0666 meno la umask), e non con {@code Files.createTempFile}, che su POSIX crea il file leggibile solo dal
     * proprietario (0600): lo spostamento atomico tiene i permessi del temporaneo, che diventano quelli del file in
     * uso.
     */
    private static Path createTemporary(Path folder, String name) throws IOException {
        for (int attempt = 1; ; attempt++) {
            Path candidate = folder.resolve(name + "-" + Long.toUnsignedString(RANDOM.nextLong()) + ".tmp");
            try {
                return Files.createFile(candidate);
            } catch (FileAlreadyExistsException e) {
                if (attempt >= TEMPORARY_ATTEMPTS) {
                    throw e;
                }
            }
        }
    }

    /** Legge il tag radice compresso del file; lancia se il file manca o non si legge. */
    static CompoundTag read(Path file) throws IOException {
        try (InputStream in = Files.newInputStream(file)) {
            //? if >=1.21 {
            return NbtIo.readCompressed(in, NbtAccounter.unlimitedHeap());
            //?} else {
            /*return NbtIo.readCompressed(in);*/
            //?}
        }
    }

    /**
     * Che cosa usare quando il gioco non ha letto il file (vedi la classe). Se il file manca e la copia precedente si
     * legge, si usa quella senza mettere da parte nulla. Se la copia precedente si legge ma il file rovinato non si puo'
     * spostare, l'esito e' {@link Kind#UNREADABLE}, con {@link Recovery#previousReadable} vero: meglio la sola lettura
     * che riscrivere sopra le prove.
     */
    static Recovery recover(Path file) {
        Path old = oldCopy(file);
        boolean exists = Files.exists(file);
        if (!exists && !Files.exists(old)) {
            return new Recovery(Kind.NEW, null, null, true, false);
        }
        CompoundTag previous = null;
        if (Files.exists(old)) {
            try {
                previous = read(old);
            } catch (IOException | RuntimeException e) {
                previous = null;
            }
        }
        if (previous != null) {
            if (!exists) {
                return new Recovery(Kind.PREVIOUS, previous, null, true, true);
            }
            Path kept = keepAside(file, true);
            if (kept != null) {
                return new Recovery(Kind.PREVIOUS, previous, kept, false, true);
            }
        }
        return new Recovery(Kind.UNREADABLE, null, exists ? keepAside(file, false) : null, !exists, previous != null);
    }

    /**
     * Mette da parte il file, spostandolo o copiandolo, sotto {@code <nome>.unreadable-<data>-<ora>} (con un numero in
     * coda se il nome e' preso): mai sopra un altro file. Per una copia, se accanto c'e' gia' un file messo da parte
     * con lo stesso contenuto, non ne fa un altro e da' quello. Null se non si e' potuto.
     */
    private static Path keepAside(Path file, boolean move) {
        if (!move) {
            Path same = keptCopyOf(file);
            if (same != null) {
                return same;
            }
        }
        String base = file.getFileName() + UNREADABLE_SUFFIX + LocalDateTime.now().format(STAMP);
        Path target = file.resolveSibling(base);
        for (int n = 2; Files.exists(target); n++) {
            target = file.resolveSibling(base + "-" + n);
        }
        try {
            if (move) {
                Files.move(file, target);
            } else {
                Files.copy(file, target);
            }
            return target;
        } catch (IOException | RuntimeException e) {
            return null;
        }
    }

    /** Un file gia' messo da parte accanto ({@code <nome>.unreadable-...}) con lo stesso contenuto del file, o null. */
    private static Path keptCopyOf(Path file) {
        String prefix = file.getFileName() + UNREADABLE_SUFFIX;
        try (Stream<Path> siblings = Files.list(file.toAbsolutePath().getParent())) {
            return siblings.filter(path -> path.getFileName().toString().startsWith(prefix))
                    .filter(path -> sameContent(file, path)).findFirst().orElse(null);
        } catch (IOException | RuntimeException e) {
            return null;
        }
    }

    private static boolean sameContent(Path a, Path b) {
        try {
            return Files.mismatch(a, b) == -1L;
        } catch (IOException | RuntimeException e) {
            return false;
        }
    }
}
