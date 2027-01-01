package com.toxineren.exoframes.compat;

import com.toxineren.exoframes.core.station.ColorPreset;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBundlePacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

/**
 * Aggancio dei test in gioco (GameTest vanilla) al loader: l'unico punto con le differenze di registrazione tra
 * Fabric, Forge e NeoForge e di creazione del giocatore finto tra 1.20.1 e 1.21.1.
 */
public interface GameTests {
    /**
     * Registra la classe di test presso il framework GameTest, solo se e' attivo il server di test; altrimenti non fa
     * nulla, cosi' in produzione i test non esistono (neanche per il comando {@code /test}). Su Forge e NeoForge
     * aggiunge un ascoltatore di {@code RegisterGameTestsEvent} se e' impostata {@code forge/neoforge.gameTestServer};
     * su Fabric chiama {@code GameTestRegistry.register} se e' impostata {@code fabric-api.gametest} (nessun
     * entrypoint {@code fabric-gametest}: il modulo di Fabric lo registrerebbe a ogni avvio).
     */
    void register(Class<?> testClass);

    /**
     * Crea un giocatore finto connesso nel livello del test, con una connessione dotata di canale (su Forge 1.20.1
     * il giocatore finto vanilla non ha canale e fa fallire l'ingresso nel mondo). Come quello vanilla dice sempre di
     * essere in creativa ({@code isCreative()}), ma solo quello: le sue capacita' seguono la modalita' di gioco del
     * mondo dei test (su 1.20.1-forge non la creativa), quindi un test che vuole la creativa o la sopravvivenza la
     * imposta da se'. A differenza di quello vanilla {@code isSpectator()} segue la sua modalita' di gioco, cosi'
     * {@code setGameMode(GameType.SPECTATOR)} ne fa uno spettatore. Il giocatore resta
     * nella lista dei giocatori del server per il resto dell'esecuzione: i test non devono contare i giocatori ne'
     * scorrere la lista aspettandosi di trovarci solo i propri.
     */
    ServerPlayer mockServerPlayer(GameTestHelper helper);

    /**
     * Un giocatore finto operatore: come quello di {@link #mockServerPlayer} (connesso nel livello del test, con le
     * capacita' della modalita' di gioco, spettatore secondo la modalita', con i messaggi di sistema ricordati da
     * {@link #messagesTo}), ma con il livello di permesso 2, quindi {@code hasPermissions(2)} vero, senza toccare la
     * lista degli operatori del server. A differenza di quello di {@link #mockServerPlayer}, {@code isCreative()} segue
     * la sua modalita' di gioco come per un giocatore vero: vero solo in {@code GameType.CREATIVE}, cosi' un operatore
     * in sopravvivenza non passa le regole degli operatori in creativa (come {@code FramePermissions.canUse}). Il test
     * imposta la modalita' di gioco e lo sposta nella sua struttura. Esiste solo per i test.
     */
    ServerPlayer operatorPlayer(GameTestHelper helper);

    /**
     * Il giocatore finto di {@link #mockServerPlayer} in sopravvivenza e con la protezione d'ingresso finita: lo crea,
     * lo mette in {@code GameType.SURVIVAL} (capacita' {@code instabuild}, {@code invulnerable} e {@code mayfly} false;
     * {@code isCreative()} resta vero come per ogni giocatore finto di {@link #mockServerPlayer}) e chiama 60 volte
     * {@code player.tick()}, perche' {@code ServerPlayer.spawnInvulnerableTime} nasce a 60 e prima di zero i colpi non
     * contano. {@code tick()} non muove il giocatore, non manda eventi di Architectury e non cambia {@code tickCount},
     * ma scala anche {@code invulnerableTime}: per questo si chiama solo qui, prima del primo colpo. Come il giocatore
     * finto ricorda i messaggi di sistema ({@link #messagesTo}). Nasce vicino al punto di rinascita del mondo: il test
     * lo sposta nella sua struttura. Esiste solo per i test.
     */
    ServerPlayer survivalPlayer(GameTestHelper helper);

    /**
     * I messaggi di sistema (chat e barra delle azioni) arrivati a un giocatore finto di {@link #mockServerPlayer} o di
     * {@link #operatorPlayer}, in ordine, dalla sua creazione; vuota per un altro giocatore. Esiste solo per i test.
     */
    List<Component> messagesTo(ServerPlayer player);

    /**
     * I pacchetti mandati a un giocatore finto di {@link #mockServerPlayer} o di {@link #operatorPlayer}, in una lista
     * sola e nell'ordine di partenza, dalla sua creazione o dall'ultimo {@link #forgetPackets}; vuota per un altro
     * giocatore (design M4 §23.7). Solo quelli che {@link Kind} nomina: del gioco uno per uno, anche quando partono in
     * un pacco solo; della mod al punto di invio ({@link Net#sendToPlayer}, {@link Net#sendBundled}), anche quelli che
     * poi il loader non spedisce (su NeoForge 1.21.1 il giocatore finto non ha il canale). Chi e' partito insieme lo
     * dice {@link Sent#bundle}. Esiste solo per i test.
     */
    List<Sent> packetsTo(ServerPlayer player);

    /**
     * Dimentica i pacchetti di {@link #packetsTo} mandati finora a un giocatore finto: un test lo chiama subito prima
     * di cio' che prova, e poi legge solo quello. Per un altro giocatore non fa nulla. Esiste solo per i test.
     */
    void forgetPackets(ServerPlayer player);

    /**
     * Conferma i chunk arrivati, come fa da se' il client di un giocatore vero: su 1.21.1 il gioco non manda a un
     * giocatore le entita' di un chunk che non gli ha ancora spedito, e dopo il primo gruppo di chunk aspetta questa
     * conferma, che un giocatore finto non manda mai; su 1.20.1 il gioco non aspetta nulla, e qui non succede nulla. I
     * chunk attorno a un giocatore appena spostato partono alla fine del tick dopo: chi lo sposta e conferma aspetta
     * due tick prima di contare su cio' che vede. Esiste solo per i test.
     */
    void acknowledgeChunks(ServerPlayer player);

    /**
     * Lo scivolamento che un giocatore finto di {@link #mockServerPlayer} o di {@link #operatorPlayer} ha ancora da
     * fare, del corpo e della testa: quello che hanno chiesto l'ultimo {@link EntityMotion#slideTo} e l'ultimo
     * {@code LivingEntity.lerpHeadTo}. Nel gioco lo percorre il client di chi guarda, tick dopo tick; un giocatore
     * finto non lo percorre mai, quindi qui si legge com'e' stato chiesto. {@link IllegalArgumentException} per un
     * altro giocatore: i campi sono protetti, e li legge il giocatore finto, che e' una sottoclasse. Esiste solo per i
     * test.
     */
    Slide slideOf(ServerPlayer player);

    /**
     * Scrive {@code root} cosi' com'e', senza validarlo, come tag radice {@link NbtKeys#ROOT} dello stack, nello stesso
     * punto in cui lo legge {@link ItemDataAccess} (tag dello stack su 1.20.1, custom_data su 1.21.1); su uno stack
     * vuoto non fa nulla. Esiste solo per i test: simula dati scritti da altre mod, da {@code /give} o da versioni
     * vecchie, che il codice della mod non scriverebbe mai.
     */
    void writeRawItemData(ItemStack stack, CompoundTag root);

    /**
     * Aggiunge {@code entry} cosi' com'e', senza validarla, in coda all'armatura stivata del telaio piazzato con
     * questa identita' (vedi {@link FrameStateAccess#stow}) e segna il dato come da salvare. Esiste solo per i test:
     * simula voci scritte da una versione vecchia del gioco o rovinate, che il codice della mod non scriverebbe mai.
     *
     * @return false se il telaio non e' piazzato o se il dato salvato e' in sola lettura
     */
    boolean addRawStowed(MinecraftServer server, UUID frameId, CompoundTag entry);

    /**
     * Le voci stivate rimaste nei telai tolti dal registro con questa identita' (copie, nell'ordine), come le conserva
     * il dato salvato (vedi {@link FrameStateAccess#removePlaced}); vuota se non ce ne sono. Esiste solo per i test.
     */
    List<CompoundTag> orphanedStowed(MinecraftServer server, UUID frameId);

    /**
     * Toglie dal registro del server i gruppi di voci orfane del telaio con questa identita' (vedi
     * {@link #orphanedStowed}) e dice quanti ne ha tolti. Esiste solo per i test, che cosi' non lasciano voci orfane nel
     * dato condiviso: nel gioco nessuno toglie mai quelle voci.
     */
    int forgetOrphaned(MinecraftServer server, UUID frameId);

    /**
     * Salva il registro dei telai del server come il gioco salva i dati dell'overworld (a ogni salvataggio automatico:
     * {@code DimensionDataStorage.save}) e da' il percorso del suo file. E' il salvataggio di tutto l'archivio
     * dell'overworld: scrive anche il file dei preset di colori ({@link PresetAccess}), nella stessa cartella, se ce
     * n'e' di nuovi. Esiste solo per i test.
     */
    Path saveRegistry(MinecraftServer server);

    /**
     * La cartella dei dati salvati dell'overworld in cui il server tiene il file del registro, come la usa il registro
     * a ogni richiesta (non ricalcolata: lo stesso oggetto a ogni chiamata per lo stesso server); ci sta anche il file
     * dei preset di colori. Solo per i test.
     */
    Path registryFolder(MinecraftServer server);

    /** Il registro del server come lo scriverebbe adesso il salvataggio (il tag sotto {@code data}). Solo per i test. */
    CompoundTag registryContents(MinecraftServer server);

    /**
     * Legge il registro dalla cartella dei dati {@code dataFolder} come il server legge il suo all'avvio: un
     * {@code DimensionDataStorage} nuovo su quella cartella e la factory della mod, con il ripiego sulla copia
     * precedente se il file non si legge. Da' il registro letto come lo scriverebbe il salvataggio, o vuoto se e'
     * rimasto in sola lettura (nulla si e' potuto leggere, o il file non e' un registro). Non tocca il registro del
     * server. Torna quando il loader non usa piu' la cartella (NeoForge 1.21.1, dopo un file letto, ci pulisce i file
     * temporanei dal suo lavoratore di I/O, e qui lo si aspetta): chi chiama puo' cancellarla subito. Esiste solo per i
     * test.
     */
    Optional<CompoundTag> readRegistry(MinecraftServer server, Path dataFolder);

    /**
     * Vero se il registro del server ha un cambio strutturale (un telaio piazzato, indossato, lasciato, armatura
     * stivata...) non ancora scritto sul disco. Esiste solo per i test.
     */
    boolean registryChangeUnsaved(MinecraftServer server);

    /**
     * Fa rifiutare al registro del server le modifiche dei telai piazzati finche' il rifiuto resta aperto:
     * {@code FrameStateAccess.updatePlaced} da' falso per ogni telaio senza cambiare nulla e senza scrivere nel log,
     * come quando il registro e' in sola lettura. Il registro non diventa in sola lettura: il resto delle operazioni,
     * il salvataggio e gli ERROR della sola lettura non cambiano. Esiste solo per i test, che provano cosi' che chi
     * scrive con {@code updatePlaced} non prende e non da' nulla quando la scrittura non riesce; gli aiuti dei test per
     * il registro lavorano su copie in cartelle temporanee e non toccano il registro vivo. I test girano insieme sullo
     * stesso registro: il rifiuto si apre e si chiude nello stesso corpo sincrono di un test, con un
     * try-with-resources, cosi' nessun altro test lo vede. Piu' rifiuti aperti insieme si sommano.
     */
    Refusal refusePlacedUpdates(MinecraftServer server);

    /**
     * Mette in sola lettura i preset di colori del server finche' il rifiuto resta aperto
     * ({@link PresetAccess#readOnly}): sono vuoti per tutti, e {@link PresetAccess#save} da' falso senza cambiare
     * nulla, come con un file che questa versione non deve riscrivere (design M4 §21.5, punto 9), ma senza scrivere nel
     * log. Chiuso il rifiuto, i preset di prima ci sono ancora. Esiste solo per i test, che provano cosi' la stazione
     * con i preset in sola lettura: {@link #readPresets} lavora su cartelle temporanee e non tocca quelli del server.
     * Come {@link #refusePlacedUpdates} si apre e si chiude nello stesso corpo sincrono di un test, con un
     * try-with-resources, cosi' nessun altro test lo vede. Piu' rifiuti aperti insieme si sommano.
     */
    Refusal refusePresets(MinecraftServer server);

    /**
     * Quante volte {@code FrameStateAccess.syncTo} e' stato chiamato per questo giocatore da quando e' entrato nel
     * server, anche quando il loader non ha spedito il pacchetto (su NeoForge 1.21.1 il giocatore finto non ha il
     * canale). Esiste solo per i test.
     */
    int syncCount(ServerPlayer player);

    /**
     * Gli id di registro degli attributi del giocatore che il gioco deve ancora mandare (al proprietario e a chi lo
     * guarda), letti dalla mappa degli attributi con il metodo della versione; poi svuota l'insieme del gioco, quindi
     * due letture di fila danno la seconda vuota. Esiste solo per i test: prova che un'applicazione senza cambi non fa
     * reinviare nulla.
     */
    Set<ResourceLocation> attributesToSync(ServerPlayer player);

    /**
     * Vero se il gradino della tuta e' un modificatore di attributo ({@code frame_step} su {@code generic.step_height},
     * 1.21.1), falso se e' il campo del passo del solo giocatore locale (1.20.1). Esiste solo per i test.
     */
    boolean stepIsAttribute();

    /**
     * L'importo del modificatore {@code redstone_exoframes:<id>} su qualunque attributo del giocatore, vuoto se non c'e'
     * su nessuno. Esiste solo per i test.
     */
    OptionalDouble frameModifier(ServerPlayer player, String id);

    /**
     * Fa rinascere il giocatore come la rinascita dopo la morte o il ritorno dall'End ({@code keepEverything}): crea un
     * oggetto giocatore nuovo, con i soli valori base degli attributi, e lo restituisce. L'oggetto nuovo e' un
     * {@code ServerPlayer} del gioco, non il giocatore finto: non ricorda i messaggi e {@code isCreative()} segue la
     * modalita' di gioco. Esiste solo per i test.
     */
    ServerPlayer respawn(ServerPlayer player, boolean keepEverything);

    /**
     * True se almeno uno dei controlli che i portali fanno su un'entita' prima di portarla via la accetta, come li fa
     * la versione del gioco: su 1.20.1 {@code canChangeDimensions()} (portali del Nether e dell'End) e
     * {@code TheEndGatewayBlockEntity.canEntityTeleport} (passaggio dell'End); su 1.21.1 {@code canUsePortal(false)}
     * (i tre blocchi portale) e {@code canChangeDimensions(livello dell'entita', destination)} (il viaggio). Non sposta
     * nulla e non carica l'altra dimensione. Esiste solo per i test.
     */
    boolean portalsAccept(Entity entity, ServerLevel destination);

    /**
     * Il tag della block entity in quel punto come lo scrive il salvataggio del chunk ({@code saveWithFullMetadata},
     * con i registri del livello su 1.21.1): i dati della block entity con {@code id}, {@code x}, {@code y} e
     * {@code z}. {@link IllegalStateException} se li' non c'e' una block entity. Esiste solo per i test.
     */
    CompoundTag saveBlockEntity(ServerLevel level, BlockPos pos);

    /**
     * Crea una block entity nuova da {@code saved} come fa il caricamento del chunk ({@code BlockEntity.loadStatic} con
     * lo stato del blocco in quel punto, e i registri del livello su 1.21.1), la mette nel livello al posto di quella
     * che c'e' ({@code Level.setBlockEntity}, che segna la vecchia come rimossa) e la restituisce.
     * {@link IllegalStateException} se da {@code saved} non nasce una block entity (id sconosciuto, o un tipo che non
     * vale per quel blocco). Esiste solo per i test.
     */
    BlockEntity loadBlockEntity(ServerLevel level, BlockPos pos, CompoundTag saved);

    /**
     * Il risultato (una copia) della ricetta con quella chiave nel gestore delle ricette del server, come lo mostra il
     * libro delle ricette ({@code Recipe.getResultItem} con i registri del server); vuoto se il server non ha una
     * ricetta con quella chiave. Esiste solo per i test.
     */
    Optional<ItemStack> recipeResult(MinecraftServer server, ResourceLocation id);

    /**
     * Cio' che il banco da lavoro darebbe per quella griglia: la prima ricetta di tipo {@code RecipeType.CRAFTING} del
     * livello che corrisponde, assemblata; {@link ItemStack#EMPTY} se nessuna corrisponde. {@code grid} ha
     * {@code width * height} stack, per righe, vuoti dove la casella e' vuota ({@link IllegalArgumentException} se il
     * numero non torna); gli stack della griglia non vengono cambiati. Esiste solo per i test.
     */
    ItemStack craft(ServerLevel level, int width, int height, List<ItemStack> grid);

    /** Vero se il server ha caricato un avanzamento con quell'id. Esiste solo per i test. */
    boolean hasAdvancement(MinecraftServer server, ResourceLocation id);

    /**
     * Il colore che il gioco da' alla tinta con quell'indice di {@code DyeColor} (0-15), come intero RGB a 24 bit:
     * quello con cui il gioco tinge cio' che si colora con quella tinta, che la tavolozza della stazione deve avere
     * uguale (design M4 §21.3, punto 1). Esiste solo per i test.
     */
    int gameDyeColour(int dye);

    /**
     * Comincia a contare gli eventi di gioco {@code EQUIP} che arrivano entro 16 blocchi da {@code center}, finche' il
     * contatore non si chiude. {@code LivingEntity.onEquipItem} emette quell'evento nello stesso ramo in cui suona
     * l'equipaggiamento: zero eventi dopo un cambio degli slot armatura vuol dire nessun suono. Esiste solo per i test.
     */
    EquipEventCounter countEquipEvents(ServerLevel level, BlockPos center);

    /**
     * I tre preset di colori del giocatore nel file della cartella dei dati {@code dataFolder}, il gemello di
     * {@link #readRegistry}: un {@code DimensionDataStorage} nuovo su quella cartella e la factory della mod, con cio'
     * che la mod usa quando il file non si legge (design M4 §21.5, punto 7); vuoto se sono rimasti in sola lettura. Poi
     * salva quell'archivio, come fa il gioco al suo primo salvataggio: un file sano, o in sola lettura, resta com'e';
     * al posto di uno rovinato ce n'e' uno nuovo, che una seconda lettura trova sano. Per questo {@code dataFolder} e'
     * sempre una cartella temporanea, mai quella del mondo; come per {@link #readRegistry} chi chiama puo' cancellarla
     * subito. Non tocca i preset del server ({@link PresetAccess}). Esiste solo per i test.
     */
    Optional<List<ColorPreset>> readPresets(MinecraftServer server, Path dataFolder, UUID player);

    /**
     * Il rifiuto di {@link #refusePlacedUpdates} o di {@link #refusePresets}; {@link #close} lo toglie, una volta sola
     * anche se ripetuto.
     */
    interface Refusal extends AutoCloseable {
        @Override
        void close();
    }

    /** Quali pacchetti annota {@link #packetsTo}. */
    enum Kind {
        /** Un'entita' compare ({@code ClientboundAddEntityPacket}). */
        ADD_ENTITY,
        /** Un'entita' sparisce ({@code ClientboundRemoveEntitiesPacket}: una voce per ogni entita' che toglie). */
        REMOVE_ENTITY,
        /** Che cosa un'entita' indossa e tiene in mano ({@code ClientboundSetEquipmentPacket}). */
        EQUIPMENT,
        /** Il server sposta il giocatore a cui scrive ({@code ClientboundPlayerPositionPacket}). */
        POSITION,
        /** Un messaggio della mod ({@link Net#sendToPlayer}, {@link Net#sendBundled}). */
        MOD
    }

    /**
     * Un pacchetto di {@link #packetsTo}.
     *
     * @param kind che pacchetto e'
     * @param entityId l'entita' di cui parla; per {@link Kind#POSITION} il giocatore a cui va; per {@link Kind#MOD} -1:
     * l'entita', se c'e', sta nel messaggio
     * @param detail per {@link Kind#EQUIPMENT} una {@code Map<EquipmentSlot, ItemStack>} con gli slot mandati, copie di
     * quel momento; per {@link Kind#MOD} il messaggio; altrimenti null
     * @param gameTime il tempo del mondo all'invio: uguale in due pacchetti dello stesso tick
     * @param bundle il pacco in cui e' partito, lo stesso oggetto per tutti quelli che ci stanno dentro: il client li
     * gestisce insieme, e fra l'uno e l'altro non disegna nulla; null se e' partito da solo
     */
    record Sent(Kind kind, int entityId, Object detail, long gameTime, ClientboundBundlePacket bundle) {
    }

    /**
     * Uno scivolamento di {@link #slideOf}.
     *
     * @param steps in quanti tick il corpo arriva; 0 se e' fermo
     * @param target dove arriva
     * @param headSteps in quanti tick la testa arriva; 0 se e' ferma
     * @param headYaw lo yaw a cui arriva la testa
     */
    record Slide(int steps, Vec3 target, int headSteps, float headYaw) {
    }

    /** Il contatore di {@link #countEquipEvents}; {@link #close} smette di ascoltare. */
    interface EquipEventCounter extends AutoCloseable {
        /** Gli eventi {@code EQUIP} arrivati dall'apertura. */
        int count();

        @Override
        void close();
    }
}
