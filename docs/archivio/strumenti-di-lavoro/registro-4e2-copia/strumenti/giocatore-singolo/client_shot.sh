#!/usr/bin/env bash
# Scatti in terza persona dal client vero di Minecraft, senza schermo. Solo Linux (Xvfb e OpenGL software di Mesa):
# e' per la sessione cloud e per macchine simili alla CI, non per il PC Windows.
#
#   EXO_ACCEPT_EULA=true bash tools/client/client_shot.sh <variante> <cartella> ["comando" | "@passo" ...]
#
# Avvia un server dedicato locale in modalita' offline (con RCON) e il client di sviluppo della variante sotto Xvfb,
# fa entrare il giocatore, lo mette in creativa su un mondo piatto, di giorno, rivolto a sud, esegue i comandi via
# RCON (senza la barra iniziale; il giocatore si chiama come EXO_SHOT_USER, di default Exo) e salva nella cartella
# back.png (da dietro), front.png (davanti), quarter.png (da dietro a tre quarti) con l'interfaccia nascosta, piu'
# i log: gradle-server.log e gradle-client.log (uscita di Gradle e del gioco), server.log e client.log (latest.log
# delle due cartelle di esecuzione), rcon.log (comandi e risposte), xvfb.log (uscita di Xvfb), ffmpeg.log (uscita di
# ffmpeg, solo con un passo @filma), log-check.txt (avvisi ed errori del mod o dei mixin nei due log fuori da
# tools/log_allowlist.txt, vuoto se non ce ne sono: se non e' vuoto, o se tools/check_log.py non riesce e il file non
# c'e', l'esecuzione esce con 1) e redstone_exoframes-client.json (il file delle preferenze del client com'e' dopo i tre
# scatti finali, se il client ne ha uno: una sequenza lo controlla, e lo puo' ridare a un'esecuzione dopo con
# EXO_SHOT_CLIENT_PREFS) e redstone_exoframes_presets.dat (il file dei preset di colori del mondo, se il mondo ne ha
# uno, com'e' dopo il salvataggio: lo legge preset_file.py). I log li legge dopo i tre scatti e dopo aver fatto salvare
# il mondo al server (save-all flush). Prima di cominciare cancella dalla cartella solo questi file, per nome (e gli
# scatti e i film dei passi). Alla fine chiude server, client e Xvfb, anche dopo un errore o Ctrl-C.
#
# Fra i comandi possono stare passi del client, che cominciano con @ e si eseguono nello stesso ordine:
#   @click destro|sinistro [maiuscole] un clic del mouse dove punta il mirino; con maiuscole il giocatore e'
#                                      accovacciato: Maiusc sinistro (Shift_L) giu', 0,5 s perche' il server lo sappia,
#                                      il clic, 0,2 s, e il tasto torna su
#   @tieni <tasto> <secondi> [<nome> <dopo>]
#                                      tiene premuto un tasto (nome di xdotool: v, F5, space; i tasti combinati con
#                                      +, per esempio ctrl+w) per quei secondi;
#                                      con <nome> e <dopo> salva <nome>.png <dopo> secondi dopo la pressione, a tasto
#                                      ancora premuto (<dopo> minore di <secondi>)
#   @scatto <nome>                     salva <nome>.png subito, con l'interfaccia com'e' in quel momento
#   @filma <nome> <secondi>            riprende lo schermo in <nome>.mkv, senza perdita e a 60 fotogrammi al secondo,
#                                      per quei secondi, al piu' 30 (design M4 §23.7). Torna quando ci sono i primi
#                                      fotogrammi, e la ripresa va avanti in sottofondo: cio' che fanno i passi e i
#                                      comandi dopo finisce nel film, finche' dura. Una ripresa alla volta: un altro
#                                      @filma e i tre scatti finali aspettano la fine di quella in corso, e se ffmpeg
#                                      esce con un errore, ha perso un fotogramma o ne ha ripresi meno di 58 al secondo
#                                      lo script si ferma. I film li misura film.py
#   @attendi <secondi>                 aspetta
#   @punta <x> <y>                     porta il puntatore nel punto
#   @clic <x> <y> [sinistro|destro] [maiuscole]
#                                      porta il puntatore nel punto e clicca (di base con il tasto sinistro); con
#                                      maiuscole tiene premuto Maiusc sinistro (Shift_L) durante il clic
#   @trascina <x1> <y1> <x2> <y2>      porta il puntatore in (x1, y1), preme il tasto sinistro, si sposta fino a
#                                      (x2, y2) in dieci passi uguali da 0,03 s e lascia il tasto
# I secondi possono avere decimali (0.5). Le coordinate sono pixel della finestra (e degli scatti), interi da 0 a
# EXO_SHOT_W - 1 e da 0 a EXO_SHOT_H - 1: senza gestore di finestre la finestra del gioco sta nell'angolo (0, 0) dello
# schermo virtuale, che ha la sua misura. Un punto (x, y) dell'interfaccia con la scala 2 e' il punto (2x, 2y) della
# finestra. I tre passi del puntatore servono con una schermata aperta: senza, il gioco tiene il mouse e muoverlo gira
# la telecamera. Un passo sconosciuto o con argomenti sbagliati (anche un punto fuori dalla finestra) ferma lo script
# prima di avviare qualunque cosa (uscita 2); un passo che non si riesce a eseguire lo ferma con uscita 1. Dove guarda
# il giocatore e cosa tiene in mano si decide con comandi del server (tp, item replace) fra un passo e l'altro.
#
# Per provare i passi senza avviare nulla: EXO_SHOT_STEPS_ONLY=true controlla variante, cartella, passi e coordinate,
# stampa "OK passi: <N>" (N passi) ed esce con 0, prima di guardare sistema, programmi ed EULA e senza creare la
# cartella; bash tools/client/client_shot.sh --selftest lo fa su una lista di passi giusti e sbagliati, prova che senza
# ffmpeg si ferma solo chi ha un passo @filma e che un file di EXO_SHOT_SERVER_CONFIG, di EXO_SHOT_CLIENT_PREFS o di
# EXO_SHOT_PRESET_FILE che lo script toglierebbe si rifiuta, e stampa "OK passi" (uscita 0) o una riga "FAIL:" per caso
# (uscita 1).
#
# Lavora sul checkout in cui si trova, in cartelle di esecuzione proprie (versions/<variante>/run-shot-client e
# run-shot-server, ignorate da git), senza toccare run/ e run-gametest/. Il mondo del server si ricrea ogni volta: con
# EXO_SHOT_PRESET_FILE nasce con quel file dei preset gia' al suo posto, e senza nient'altro. Il file di config della
# mod (config/redstone_exoframes.json) si toglie nelle due cartelle: ogni esecuzione parte dai predefiniti, che il mod
# riscrive all'avvio. Salvo EXO_SHOT_SERVER_CONFIG: se e' impostata, il file che indica si copia nella cartella del
# server al posto di quello tolto, e il solo server parte con quei valori (il client resta ai predefiniti: cosi' si
# prova cio' che il client riceve dal server). Allo stesso modo nella cartella del client si toglie il file delle
# preferenze del client (config/redstone_exoframes-client.json): ogni esecuzione parte con l'HUD visibile e la vignetta
# accesa, salvo EXO_SHOT_CLIENT_PREFS, il cui file si copia li' al posto di quello tolto. In options.txt il tasto della
# vignetta, che la mod lascia senza tasto, e' J (key_key.redstone_exoframes.vignette), e la prima riga e' la versione
# dei dati del gioco della variante (version), senza la quale il gioco scarta tutto il file; con
# EXO_SHOT_PLAIN_VIEW=true vi si spengono anche ombre, ondeggiamento della vista ed effetti sul campo visivo (sotto).
# Una sola esecuzione per variante alla volta (lucchetto sulla cartella del server); esecuzioni su varianti diverse
# in parallelo vogliono porte diverse (EXO_SHOT_PORT).
#
# EULA: il server di prova parte solo con EXO_ACCEPT_EULA=true, che significa accettare l'EULA di Minecraft
# (https://aka.ms/MinecraftEULA) per quel server locale; lo script scrive eula=true solo nella propria cartella.
#
# Variabili d'ambiente:
#   EXO_ACCEPT_EULA   true per accettare l'EULA del server di prova (obbligatoria)
#   EXO_SHOT_PORT     porta del server, default 25601; RCON usa la porta + 10
#   EXO_SHOT_W        larghezza della finestra, default 960
#   EXO_SHOT_H        altezza della finestra, default 540
#   EXO_SHOT_STEPS_ONLY
#                     true per controllare solo variante, cartella e passi (sopra) e uscire
#   EXO_SHOT_USER     nome del giocatore offline, default Exo
#   EXO_SHOT_SETTLE   secondi di attesa dopo i comandi, prima degli scatti, default 8
#   EXO_SHOT_SERVER_CONFIG
#                     file di config della mod per il solo server (copiato in run-shot-server/config/); senza, i
#                     predefiniti. Un file che non c'e' o non si legge, o che lo script toglierebbe prima di copiarlo
#                     (quello di una corsa di prima, in run-shot-server/config/ o in run-shot-client/config/), ferma lo
#                     script prima di avviare qualunque cosa
#   EXO_SHOT_CLIENT_PREFS
#                     file delle preferenze del client (copiato in run-shot-client/config/
#                     redstone_exoframes-client.json); senza, HUD visibile e vignetta accesa. Un file che non c'e' o
#                     non si legge, o che lo script toglierebbe prima di copiarlo (quello che scrive nella cartella, o
#                     quello di una corsa di prima, in run-shot-client/config/), ferma lo script prima di avviare
#                     qualunque cosa
#   EXO_SHOT_PRESET_FILE
#                     file dei preset di colori (copiato nel mondo nuovo del server, in
#                     data/redstone_exoframes_presets.dat, prima dell'avvio); senza, il mondo nasce senza preset. Lo
#                     prepara preset_file.py (design M4 §21.9). Un file che non c'e' o non si legge, o che lo script
#                     toglierebbe prima di copiarlo (quello che scrive nella cartella, o uno del mondo della corsa di
#                     prima), ferma lo script prima di avviare qualunque cosa
#   EXO_SHOT_MAIN_HAND
#                     left o right, default right: la mano principale del giocatore (mainHand in options.txt del
#                     client); con left il gioco disegna a sinistra il braccio della prima persona. Un altro valore
#                     ferma lo script prima di avviare qualunque cosa
#   EXO_SHOT_PLAIN_VIEW
#                     true o false, default false: con true options.txt ha in piu' entityShadows:false, bobView:false
#                     e fovEffectScale:0.0, cioe' niente ombre, niente ondeggiamento della vista e niente effetti sul
#                     campo visivo (design exoframe pesante §10.1). Senza ombre un confronto con il giocatore
#                     invisibile, che non ha ombra, non vede l'ombra; senza ondeggiamento ed effetti sul campo visivo
#                     due scatti della stessa scena coincidono. Con false le opzioni sono quelle di sempre, che le
#                     sequenze di prima presuppongono. Un altro valore ferma lo script prima di avviare qualunque cosa
#   EXO_SHOT_SPAWN_ANIMALS
#                     true o false, default false: il valore di spawn-animals in server.properties. Con false il server
#                     elimina al primo tick ogni animale, anche uno evocato con summon (ServerLevel.shouldDiscardEntity),
#                     quindi una sequenza con un animale per bersaglio, il coniglio del percorso del pesante (design
#                     exoframe pesante §10.2), vuole true; allora nel mondo piatto gli animali nascono anche da soli
#                     (ogni 400 tick), e la sequenza spegne la nascita con "gamerule doMobSpawning false" e toglie quelli
#                     gia' nati. Un altro valore ferma lo script prima di avviare qualunque cosa
#   EXO_SHOT_AIM_LOG  true o false, default false: con true il client parte con la proprieta' di sviluppo
#                     redstone_exoframes.aim_log (Gradle riceve -Pexo.shot.aimlog=true, e shot.init.gradle la passa al
#                     solo client), e in client.log scrive quattro righe INFO. "Aim pose=<posa> rot=<yaw>,<pitch>
#                     hit=<BLOCK x,y,z | ENTITY <id del tipo> | MISS>" a ogni tick in cui la sua mira cambia: l'esito
#                     letto sul server da solo non distingue un blocco non mirato da uno mirato e rifiutato (design
#                     exoframe pesante §10.2). "Move pose=<posa> pos=<x>,<y>,<z>" a ogni tick in cui la sua posa o la
#                     sua posizione cambia: un client che in movimento urta con un riquadro diverso da quello del server
#                     torna indietro senza una riga nel log del server (design exoframe pesante §6.2, §11). "View
#                     fov=<valore>" a ogni tick in cui cambia quanto il gioco allarga o stringe la visuale (1.0000 se
#                     non la cambia, come con EXO_SHOT_PLAIN_VIEW=true): nel pesante la lentezza della tuta non la deve
#                     stringere, nel telaio di oggi si' (design exoframe pesante §6.2, §12.7). "Camera dist=<valore>" a
#                     ogni fotogramma in terza persona in cui cambia la distanza della telecamera, prima che il gioco la
#                     accorci contro i blocchi (4.0000 nel gioco): nel pesante e' una volta e mezza, nel telaio di oggi
#                     quella del gioco (design exoframe pesante §14.8). Un altro valore ferma lo script prima di avviare
#                     qualunque cosa
#
# Uscite: 0 scatti e mondo salvati e log puliti; 1 errore durante l'esecuzione (build, avvio, ingresso, comando
# rifiutato, passo non riuscito, film a cui mancano fotogrammi, server o client fermo prima di un passo o di uno scatto,
# scatto, mondo o giocatore che dopo gli scatti non si salva, file di EXO_SHOT_PRESET_FILE che il mondo non ha piu',
# avvisi del mod fuori elenco in log-check.txt, controllo dei log non riuscito); 2 uso o ambiente sbagliati (variante,
# passo sconosciuto o scritto male, tasto sconosciuto, programmi mancanti, ffmpeg solo se c'e' un passo @filma, EULA,
# file di EXO_SHOT_SERVER_CONFIG, di EXO_SHOT_CLIENT_PREFS o di EXO_SHOT_PRESET_FILE che manca o che lo script
# toglierebbe, EXO_SHOT_MAIN_HAND che non e' left ne' right, EXO_SHOT_PLAIN_VIEW, EXO_SHOT_SPAWN_ANIMALS o
# EXO_SHOT_AIM_LOG che non e' true ne' false, porta occupata, Xvfb che non parte o non risponde, OpenGL core 3.2
# assente); 130 Ctrl-C; 143 TERM. Ogni errore stampa su stderr una riga "ERRORE: ..." che dice cosa non e' andato.
# Istruzioni complete in tools/client/README.md.
set -u

here=@BLOCCO@/m4e2/cloni/documenti/tools/client
root=@BLOCCO@/m4e2/cloni/documenti
variants=(1.20.1-forge 1.20.1-fabric 1.21.1-fabric 1.21.1-neoforge)

# --- prova dei passi (--selftest) -----------------------------------------------------------------------------------
# Lo script richiama se stesso con EXO_SHOT_STEPS_ONLY=true, un caso alla volta, su passi giusti (uscita 0 e
# "OK passi: <N>") e sbagliati (uscita 2 e una riga ERRORE: che nomina il passo), con la finestra di 960x540 e senza
# EXO_ACCEPT_EULA, quindi senza avviare nulla anche se il controllo dei soli passi mancasse. Un caso puo' avere piu'
# passi, separati da |: quello sbagliato e' l'ultimo. Poi prova che senza ffmpeg si ferma chi ha un passo @filma, e
# solo lui; e che un file di EXO_SHOT_SERVER_CONFIG, di EXO_SHOT_CLIENT_PREFS o di EXO_SHOT_PRESET_FILE che lo script
# toglierebbe prima di copiarlo si rifiuta (uscita 2 e una riga ERRORE:) e resta dov'e'. Stampa "OK passi" (uscita 0)
# oppure una riga "FAIL:" per caso (uscita 1).
if [ "${1:-}" = --selftest ]; then
    if [ "$#" -ne 1 ]; then
        echo "ERRORE: --selftest non vuole altri argomenti" >&2
        exit 2
    fi
    tmp=$(mktemp -d) || { echo "ERRORE: cartella temporanea non creata" >&2; exit 2; }
    trap 'rm -rf "$tmp"' EXIT
    good=("@punta 0 0" "@punta 959 539" "@clic 10 20" "@clic 10 20 destro" "@clic 10 20 maiuscole"
        "@clic 10 20 sinistro maiuscole" "@trascina 1 2 3 4" "@click destro" "@click destro maiuscole"
        "@click sinistro maiuscole" "@tieni v 1" "@tieni h 1" "@tieni j 1" "@tieni t 0.2" "@tieni F5 0.2"
        "@tieni F3+t 0.3" "@tieni w 0.8" "@scatto a" "@attendi 0.5" "@filma a 2" "@filma a 2.5" "@filma a 30"
        "@filma a 2|@filma b 2|@scatto c")
    bad=("@punta 960 0" "@punta 0 540" "@punta -1 0" "@punta 1" "@punta a b" "@clic 10" "@clic 10 20 medio"
        "@clic 10 20 maiuscole destro" "@trascina 1 2 3" "@trascina 1 2 3 999" "@click maiuscole"
        "@click destro shift" "@click destro maiuscole 1" "@scatto a b" "@filma a" "@filma a zero" "@filma a 31"
        "@filma a 30.5" "@filma a 2 3" "@filma front 2" "@filma a 2|@filma a 2" "@filma a 2|@scatto a"
        "@scatto a|@filma a 2")
    failed=0
    steps_only() { # caso: i suoi passi in list, l'uscita in code, quello che stampa in got
        IFS='|' read -r -a list <<<"$1"
        got=$(env -u EXO_ACCEPT_EULA -u EXO_SHOT_W -u EXO_SHOT_H EXO_SHOT_STEPS_ONLY=true \
            bash "$0" 1.21.1-neoforge "$tmp/scatti" "${list[@]}" 2>&1)
        code=$?
    }
    for s in "${good[@]}"; do
        steps_only "$s"
        [ "$code" -eq 0 ] && [ "$got" = "OK passi: ${#list[@]}" ] && continue
        echo "FAIL: \"$s\": atteso uscita 0 e \"OK passi: ${#list[@]}\", avuto uscita $code:" \
            "$(head -n 1 <<<"$got")" >&2
        failed=1
    done
    for s in "${bad[@]}"; do
        steps_only "$s"
        [ "$code" -eq 2 ] && grep -F "ERRORE:" <<<"$got" | grep -qF "passo \"${list[-1]}\"" && continue
        echo "FAIL: \"$s\": atteso uscita 2 e una riga ERRORE: con il passo, avuto uscita $code:" \
            "$(head -n 1 <<<"$got")" >&2
        failed=1
    done
    if [ -e "$tmp/scatti" ]; then
        echo "FAIL: il controllo dei soli passi ha creato la cartella degli scatti" >&2
        failed=1
    fi
    # I file che lo script toglie: la copia dei preset nella cartella degli scatti, il mondo della corsa di prima, e il
    # file di config della mod e quello delle preferenze nelle due cartelle di esecuzione. Lo script gira in una radice
    # finta, che non ha gradlew: non parte nulla nemmeno se il rifiuto manca. Al posto dei programmi ci sono comandi
    # vuoti, perche' il rifiuto viene prima di usarli; la porta non e' quella delle corse vere, che possono essere in
    # corso.
    mkdir -p "$tmp/programmi" "$tmp/radice/tools/client"
    for s in Xvfb xdotool import identify convert glxinfo java flock; do
        echo '#!/bin/sh' >"$tmp/programmi/$s"
    done
    printf '#!/bin/sh\necho Linux\n' >"$tmp/programmi/uname"
    chmod +x "$tmp/programmi"/*
    cp "$0" "$tmp/radice/tools/client/client_shot.sh"
    # Senza ffmpeg si ferma solo chi ha un passo @filma; l'altro arriva fino all'EULA, che qui nessuno ha accettato. Nel
    # PATH, con i comandi vuoti, ci sono solo i programmi veri che servono fin li'.
    mkdir "$tmp/veri"
    for s in bash dirname awk python3; do ln -s "$(command -v "$s")" "$tmp/veri/$s"; done
    for s in "@filma a 2|programmi mancanti: ffmpeg (" "@attendi 2|EXO_ACCEPT_EULA=true"; do
        got=$(env -u EXO_ACCEPT_EULA PATH="$tmp/programmi:$tmp/veri" \
            bash "$tmp/radice/tools/client/client_shot.sh" 1.21.1-neoforge "$tmp/scatti" "${s%%|*}" 2>&1)
        code=$?
        [ "$code" -eq 2 ] && grep -qF "${s#*|}" <<<"$got" && continue
        echo "FAIL: \"${s%%|*}\" senza ffmpeg: atteso uscita 2 e \"${s#*|}\", avuto uscita $code:" \
            "$(head -n 1 <<<"$got")" >&2
        failed=1
    done
    runs=radice/versions/1.21.1-neoforge
    for s in EXO_SHOT_PRESET_FILE=scatti/redstone_exoframes_presets.dat \
        "EXO_SHOT_PRESET_FILE=$runs/run-shot-server/world/data/redstone_exoframes_presets.dat" \
        "EXO_SHOT_SERVER_CONFIG=$runs/run-shot-server/config/redstone_exoframes.json" \
        "EXO_SHOT_SERVER_CONFIG=$runs/run-shot-client/config/redstone_exoframes.json" \
        "EXO_SHOT_CLIENT_PREFS=$runs/run-shot-client/config/redstone_exoframes-client.json"; do
        name=${s%%=*} # la variabile
        file=$tmp/${s#*=}
        mkdir -p "$(dirname "$file")"
        echo contenuto >"$file"
        got=$(env PATH="$tmp/programmi:$PATH" EXO_ACCEPT_EULA=true EXO_SHOT_PORT=28601 "$name=$file" \
            bash "$tmp/radice/tools/client/client_shot.sh" 1.21.1-neoforge "$tmp/scatti" 2>&1)
        code=$?
        [ "$code" -eq 2 ] && grep -F "ERRORE: $name: $file " <<<"$got" | grep -qF "copialo altrove" \
            && [ -f "$file" ] && continue
        echo "FAIL: $s: atteso uscita 2, una riga ERRORE: che dice di copiarlo altrove e il file ancora li', avuto" \
            "uscita $code: $(head -n 1 <<<"$got"), file $([ -f "$file" ] && echo "ancora li'" || echo sparito)" >&2
        failed=1
    done
    [ "$failed" -eq 0 ] || exit 1
    echo "OK passi"
    exit 0
fi

usage() {
    echo "Uso: EXO_ACCEPT_EULA=true bash tools/client/client_shot.sh <variante> <cartella> [\"comando\" | \"@passo\" ...]" >&2
    echo "Varianti: ${variants[*]}" >&2
}
fatal() { echo "ERRORE: $*" >&2; exit 2; }

if [ "$#" -lt 2 ]; then
    usage
    exit 2
fi
variant=$1
out=$2
shift 2

known=0
for v in "${variants[@]}"; do [ "$v" = "$variant" ] && known=1; done
if [ "$known" -eq 0 ]; then
    usage
    fatal "variante sconosciuta '$variant'"
fi
# La versione dei dati del gioco della variante (world_version di version.json nel jar del client), per la riga version
# di options.txt (vedi piu' sotto).
case "$variant" in
    1.20.1-*) data_version=3465 ;;
    1.21.1-*) data_version=3955 ;;
    *) fatal "versione dei dati del gioco sconosciuta per la variante '$variant': va aggiunta qui" ;;
esac

# --- finestra -------------------------------------------------------------------------------------------------------
# Prima dei passi: le loro coordinate devono stare dentro la finestra.
width=${EXO_SHOT_W:-960}
height=${EXO_SHOT_H:-540}
for n in "$width" "$height"; do
    case "$n" in '' | *[!0-9]*) fatal "EXO_SHOT_W ed EXO_SHOT_H vogliono numeri interi" ;; esac
done

# --- passi del client ----------------------------------------------------------------------------------------------
# Tutti controllati prima di avviare qualunque cosa: un passo sbagliato non costa un avvio di server e client.
is_seconds() { [[ "$1" =~ ^[0-9]+(\.[0-9]+)?$ ]] && awk -v s="$1" 'BEGIN { exit !(s > 0) }'; }
is_name() { [[ "$1" =~ ^[A-Za-z0-9][A-Za-z0-9_-]*$ ]]; }
# Un punto della finestra: x intero da 0 a width - 1, y da 0 a height - 1 (al piu' cinque cifre, in base 10).
check_point() { # passo x y
    [[ "$2" =~ ^[0-9]{1,5}$ && "$3" =~ ^[0-9]{1,5}$ ]] && [ $((10#$2)) -lt "$width" ] && [ $((10#$3)) -lt "$height" ] \
        || fatal "passo \"$1\": punto ($2, $3) fuori dalla finestra (x intero da 0 a $((width - 1))," \
            "y intero da 0 a $((height - 1)))"
}
reserved=(back front quarter)
step_names=() # scatti e film dei passi, in ordine: un nome vale una volta sola, anche fra gli uni e gli altri
step_files=() # i loro file
step_keys=()  # tasti dei passi @tieni, da provare quando c'e' lo schermo virtuale
step_count=0  # quanti passi
films=0       # quanti di questi sono @filma
add_shot_name() { # nome passo [estensione]
    local r
    is_name "$1" || fatal "passo \"$2\": nome non valido '$1' (lettere, cifre, _ e -)"
    for r in "${reserved[@]}" "${step_names[@]}"; do
        [ "$r" = "$1" ] \
            && fatal "passo \"$2\": il nome '$1' e' gia' di un altro scatto o film (o di uno dei tre scatti finali)"
    done
    step_names+=("$1")
    step_files+=("$1.${3:-png}")
}
for c in "$@"; do
    case "$c" in @*) ;; *) continue ;; esac
    read -r -a w <<<"$c"
    case "${w[0]}" in
        @click)
            case "${w[*]:1}" in
                destro | sinistro | "destro maiuscole" | "sinistro maiuscole") ;;
                *) fatal "passo \"$c\": si scrive @click destro|sinistro [maiuscole]" ;;
            esac ;;
        @tieni)
            { [ "${#w[@]}" -eq 3 ] || [ "${#w[@]}" -eq 5 ]; } \
                || fatal "passo \"$c\": si scrive @tieni <tasto> <secondi> [<nome> <dopo>]"
            [[ "${w[1]}" =~ ^[A-Za-z0-9_+]+$ ]] || fatal "passo \"$c\": tasto non valido '${w[1]}'"
            is_seconds "${w[2]}" || fatal "passo \"$c\": secondi non validi '${w[2]}' (numero maggiore di 0)"
            if [ "${#w[@]}" -eq 5 ]; then
                add_shot_name "${w[3]}" "$c"
                is_seconds "${w[4]}" && awk -v a="${w[4]}" -v b="${w[2]}" 'BEGIN { exit !(a < b) }' \
                    || fatal "passo \"$c\": lo scatto va fatto prima di lasciare il tasto (<dopo> fra 0 e ${w[2]})"
            fi
            step_keys+=("${w[1]}") ;;
        @scatto)
            [ "${#w[@]}" -eq 2 ] || fatal "passo \"$c\": si scrive @scatto <nome>"
            add_shot_name "${w[1]}" "$c" ;;
        @filma)
            [ "${#w[@]}" -eq 3 ] && is_seconds "${w[2]}" && awk -v s="${w[2]}" 'BEGIN { exit !(s <= 30) }' \
                || fatal "passo \"$c\": si scrive @filma <nome> <secondi> (numero maggiore di 0, al piu' 30)"
            add_shot_name "${w[1]}" "$c" mkv
            films=$((films + 1)) ;;
        @attendi)
            [ "${#w[@]}" -eq 2 ] && is_seconds "${w[1]}" \
                || fatal "passo \"$c\": si scrive @attendi <secondi> (numero maggiore di 0)" ;;
        @punta)
            [ "${#w[@]}" -eq 3 ] || fatal "passo \"$c\": si scrive @punta <x> <y>"
            check_point "$c" "${w[1]}" "${w[2]}" ;;
        @clic)
            [ "${#w[@]}" -ge 3 ] && [ "${#w[@]}" -le 5 ] \
                || fatal "passo \"$c\": si scrive @clic <x> <y> [sinistro|destro] [maiuscole]"
            check_point "$c" "${w[1]}" "${w[2]}"
            case "${w[*]:3}" in
                '' | sinistro | destro | maiuscole | "sinistro maiuscole" | "destro maiuscole") ;;
                *) fatal "passo \"$c\": dopo il punto vanno sinistro o destro e poi maiuscole, in quest'ordine" ;;
            esac ;;
        @trascina)
            [ "${#w[@]}" -eq 5 ] || fatal "passo \"$c\": si scrive @trascina <x1> <y1> <x2> <y2>"
            check_point "$c" "${w[1]}" "${w[2]}"
            check_point "$c" "${w[3]}" "${w[4]}" ;;
        @giu | @su) [ "${#w[@]}" -eq 2 ] || fatal "passo \"$c\""; step_keys+=("${w[1]}") ;;
        @premi | @lascia) case "${w[*]:1}" in destro | sinistro) ;; *) fatal "passo \"$c\"" ;; esac ;;
        @muovi) [ "${#w[@]}" -eq 3 ] || fatal "passo \"$c\"" ;;
        @chat | @chatl) [ "${#w[@]}" -ge 2 ] || fatal "passo \"$c\"" ;;
        *) fatal "passo sconosciuto \"$c\" (passi: @click, @tieni, @scatto, @filma, @attendi, @punta, @clic," \
                 "@trascina; vedi tools/client/README.md)" ;;
    esac
    step_count=$((step_count + 1))
done
if [ "${EXO_SHOT_STEPS_ONLY:-}" = true ]; then
    echo "OK passi: $step_count"
    exit 0
fi

# --- ambiente -------------------------------------------------------------------------------------------------------
[ "$(uname -s)" = Linux ] || fatal "lo strumento funziona solo su Linux (Xvfb); sul PC Windows segui la checklist"

programs=(Xvfb xdotool import identify convert glxinfo python3 java flock)
[ "$films" -eq 0 ] || programs+=(ffmpeg)
missing=()
for prog in "${programs[@]}"; do
    command -v "$prog" >/dev/null 2>&1 || missing+=("$prog")
done
if [ "${#missing[@]}" -gt 0 ]; then
    fatal "programmi mancanti: ${missing[*]} (su Debian/Ubuntu: apt-get install -y xvfb xdotool imagemagick" \
          "mesa-utils libgl1-mesa-dri, piu' un JDK 21 e, per i passi @filma, ffmpeg; vedi tools/client/README.md)"
fi

if [ "${EXO_ACCEPT_EULA:-}" != true ]; then
    echo "ERRORE: il server di prova richiede di accettare l'EULA di Minecraft (https://aka.ms/MinecraftEULA)." >&2
    echo "Impostare EXO_ACCEPT_EULA=true significa accettarla per il server locale che questo script avvia:" >&2
    echo "lo script scrive allora eula=true in versions/$variant/run-shot-server/eula.txt e in nessun altro posto." >&2
    exit 2
fi

user=${EXO_SHOT_USER:-Exo}
port=${EXO_SHOT_PORT:-25601}
settle=${EXO_SHOT_SETTLE:-8}
for n in "$port" "$settle"; do
    case "$n" in '' | *[!0-9]*) fatal "EXO_SHOT_PORT ed EXO_SHOT_SETTLE vogliono numeri interi" ;; esac
done
case "$user" in '' | *[!A-Za-z0-9_]*) fatal "EXO_SHOT_USER: solo lettere, cifre e _ (nome di giocatore valido)" ;; esac
# Mano principale del giocatore: finisce in options.txt, e un valore che il gioco non conosce varrebbe "right" in
# silenzio.
main_hand=${EXO_SHOT_MAIN_HAND:-right}
case "$main_hand" in
    left | right) ;;
    *) fatal "EXO_SHOT_MAIN_HAND: si scrive left oppure right, non '$main_hand'" ;;
esac
# Vista piatta (design exoframe pesante §10.1): con true tre opzioni in piu' in options.txt; un valore scritto male non
# deve valere false in silenzio.
plain_view=${EXO_SHOT_PLAIN_VIEW:-false}
case "$plain_view" in
    true | false) ;;
    *) fatal "EXO_SHOT_PLAIN_VIEW: si scrive true oppure false, non '$plain_view'" ;;
esac
# Gli animali (spawn-animals) e la riga della mira nel log del client (design exoframe pesante §10.2): anche qui un
# valore scritto male non deve valere false in silenzio.
spawn_animals=${EXO_SHOT_SPAWN_ANIMALS:-false}
case "$spawn_animals" in
    true | false) ;;
    *) fatal "EXO_SHOT_SPAWN_ANIMALS: si scrive true oppure false, non '$spawn_animals'" ;;
esac
aim_log=${EXO_SHOT_AIM_LOG:-false}
case "$aim_log" in
    true | false) ;;
    *) fatal "EXO_SHOT_AIM_LOG: si scrive true oppure false, non '$aim_log'" ;;
esac
# Config del solo server: il percorso si rende assoluto appena letto (piu' sotto lo script copia il file da un'altra
# cartella), e un file che non c'e' ferma qui, prima di toccare la cartella degli scatti e di avviare qualunque cosa.
server_config=${EXO_SHOT_SERVER_CONFIG:-}
if [ -n "$server_config" ]; then
    case "$server_config" in /*) ;; *) server_config="$PWD/$server_config" ;; esac
    [ -f "$server_config" ] && [ -r "$server_config" ] \
        || fatal "EXO_SHOT_SERVER_CONFIG: file non trovato o non leggibile: $server_config"
fi
# Preferenze del client: come la config del server, il percorso si rende assoluto appena letto e un file che non c'e'
# ferma qui.
client_prefs=${EXO_SHOT_CLIENT_PREFS:-}
if [ -n "$client_prefs" ]; then
    case "$client_prefs" in /*) ;; *) client_prefs="$PWD/$client_prefs" ;; esac
    [ -f "$client_prefs" ] && [ -r "$client_prefs" ] \
        || fatal "EXO_SHOT_CLIENT_PREFS: file non trovato o non leggibile: $client_prefs"
fi
# File dei preset di colori del mondo: come gli altri due.
preset_file=${EXO_SHOT_PRESET_FILE:-}
if [ -n "$preset_file" ]; then
    case "$preset_file" in /*) ;; *) preset_file="$PWD/$preset_file" ;; esac
    [ -f "$preset_file" ] && [ -r "$preset_file" ] \
        || fatal "EXO_SHOT_PRESET_FILE: file non trovato o non leggibile: $preset_file"
fi
rport=$((port + 10))
# Password RCON nuova a ogni esecuzione: non si stampa, non va sulla riga di comando (rcon.py la legge dalla variabile
# d'ambiente EXO_RCON_PASSWORD) e resta solo in server.properties, nella cartella del server, con permessi 600.
rpass=$(python3 -c 'import secrets; print(secrets.token_hex(12))') || fatal "non riesco a generare la password RCON"
tag="exoshot$$"

port_busy() { python3 -c 'import socket,sys; s=socket.socket(); s.settimeout(1); sys.exit(0 if s.connect_ex(("127.0.0.1", int(sys.argv[1]))) == 0 else 1)' "$1"; }
for p in "$port" "$rport"; do
    port_busy "$p" && fatal "la porta $p e' gia' in uso (un altro server?): scegli un'altra EXO_SHOT_PORT"
done

vdir="$root/versions/$variant"
sdir="$vdir/run-shot-server"
cdir="$vdir/run-shot-client"
mkdir -p "$sdir" "$cdir" "$out" || fatal "non riesco a creare le cartelle"
out=$(cd "$out" && pwd)
# Il file di EXO_SHOT_CLIENT_PREFS non puo' essere la copia che lo script scrive nella cartella: qui sotto la toglie.
if [ -n "$client_prefs" ] && [ "$client_prefs" -ef "$out/redstone_exoframes-client.json" ]; then
    fatal "EXO_SHOT_CLIENT_PREFS: $client_prefs e' il file che lo script toglie e riscrive nella cartella degli" \
          "scatti: copialo altrove"
fi
# E nemmeno quello di EXO_SHOT_PRESET_FILE, che non puo' stare neanche nel mondo della corsa di prima: piu' sotto lo
# script lo toglie, per rifarlo da capo, e il file sparirebbe prima di essere copiato.
if [ -n "$preset_file" ]; then
    [ "$preset_file" -ef "$out/redstone_exoframes_presets.dat" ] \
        && fatal "EXO_SHOT_PRESET_FILE: $preset_file e' il file che lo script toglie e riscrive nella cartella degli" \
                 "scatti: copialo altrove"
    case "$(realpath "$preset_file")" in
        "$(realpath -m "$sdir/world")"/*)
            fatal "EXO_SHOT_PRESET_FILE: $preset_file sta nel mondo della corsa di prima, che lo script toglie e" \
                  "rifa' da capo: copialo altrove" ;;
    esac
fi
# Lo stesso per i file che una corsa di prima lascia nelle due cartelle di esecuzione, la config della mod e le
# preferenze del client: piu' sotto lo script li toglie prima di copiare quello indicato.
for f in "$sdir/config/redstone_exoframes.json" "$cdir/config/redstone_exoframes.json"; do
    [ "$server_config" -ef "$f" ] \
        && fatal "EXO_SHOT_SERVER_CONFIG: $server_config e' il file di una corsa di prima, che lo script toglie:" \
                 "copialo altrove"
done
[ "$client_prefs" -ef "$cdir/config/redstone_exoframes-client.json" ] \
    && fatal "EXO_SHOT_CLIENT_PREFS: $client_prefs e' il file di una corsa di prima, che lo script toglie: copialo" \
             "altrove"

exec 9>"$sdir/.lock"
flock -n 9 || fatal "un'altra esecuzione di client_shot.sh usa gia' la variante $variant"

# Si tolgono solo i file che lo script scrive, per nome: la cartella e' dell'utente e puo' contenere altro.
for f in back.png front.png quarter.png gradle-server.log gradle-client.log server.log client.log rcon.log xvfb.log \
        ffmpeg.log log-check.txt redstone_exoframes-client.json redstone_exoframes_presets.dat "${step_files[@]}"; do
    rm -f "$out/$f"
done

t0=$(date +%s)
log() { echo "[$(($(date +%s) - t0))s] $*"; }

# --- cartelle di esecuzione -----------------------------------------------------------------------------------------
rm -rf "$sdir/world"
# EXO_SHOT_PRESET_FILE: il server trova il file indicato in un mondo che per il resto non c'e' ancora, e che crea nuovo,
# perche' manca level.dat.
if [ -n "$preset_file" ]; then
    mkdir -p "$sdir/world/data" && cp "$preset_file" "$sdir/world/data/redstone_exoframes_presets.dat" \
        || fatal "EXO_SHOT_PRESET_FILE: non riesco a copiare $preset_file in $sdir/world/data/"
fi
# I latest.log di un'esecuzione di prima: la chiusura copia quelli che trova, e se la build non riesce il gioco non
# parte e non li riscrive.
rm -f "$sdir/logs/latest.log" "$cdir/logs/latest.log"
# Config della mod ai predefiniti: le soglie degli script (999 RE sotto il 10 %, il fattore 0,85, i 2 s del cambio
# cella) li presuppongono, e un file cambiato a mano in una di queste cartelle resterebbe da un'esecuzione all'altra.
rm -f "$sdir/config/redstone_exoframes.json" "$cdir/config/redstone_exoframes.json"
# EXO_SHOT_SERVER_CONFIG: il server, e solo lui, parte con il file indicato; la cartella del client resta senza file.
if [ -n "$server_config" ]; then
    mkdir -p "$sdir/config" && cp "$server_config" "$sdir/config/redstone_exoframes.json" \
        || fatal "EXO_SHOT_SERVER_CONFIG: non riesco a copiare $server_config in $sdir/config/"
fi
# Preferenze del client ai predefiniti (HUD visibile, vignetta accesa): il client riscrive il file a ogni cambio fatto
# con i tasti dell'HUD, e quello di un'esecuzione resterebbe per la successiva. Con EXO_SHOT_CLIENT_PREFS il client
# parte dal file indicato.
rm -f "$cdir/config/redstone_exoframes-client.json"
if [ -n "$client_prefs" ]; then
    mkdir -p "$cdir/config" && cp "$client_prefs" "$cdir/config/redstone_exoframes-client.json" \
        || fatal "EXO_SHOT_CLIENT_PREFS: non riesco a copiare $client_prefs in $cdir/config/"
fi
echo "eula=true" >"$sdir/eula.txt"
# Server e RCON ascoltano solo su 127.0.0.1 (server-ip vale per entrambi): l'account offline ha op e RCON esegue
# qualunque comando, quindi nessuno da fuori deve poterli raggiungere.
rm -f "$sdir/server.properties"
(umask 077 && cat >"$sdir/server.properties") <<EOF
server-ip=127.0.0.1
online-mode=false
enforce-secure-profile=false
level-type=minecraft\:flat
generate-structures=false
difficulty=peaceful
spawn-monsters=false
spawn-animals=$spawn_animals
spawn-npcs=false
spawn-protection=0
view-distance=4
simulation-distance=4
server-port=$port
enable-rcon=true
rcon.port=$rport
rcon.password=$rpass
broadcast-rcon-to-ops=false
motd=exo-shot
EOF
# options.txt: niente schermate di benvenuto, narratore o tutorial, nessuna pausa senza fuoco, grafica "Sofisticata"
# (graphicsMode:1; 0 sarebbe "Semplice"), distanza di rendering 4 e 30 fps per il rendering software, mouse non grezzo
# (xdotool muove il puntatore per lo scatto a tre quarti), salto automatico spento (un gradino non diventa un salto),
# la mano principale di EXO_SHOT_MAIN_HAND (il valore fra virgolette, come lo scrive il gioco), il tasto della
# vignetta della mod su J (la mod non gliene da' uno, e J e' libero nel gioco base; H, il tasto che nasconde l'HUD,
# resta al suo predefinito). La prima riga e' la versione dei dati del gioco, come la scrive il gioco stesso: senza, il
# gioco prende il file per uno di prima della 1.13 e lo passa per tutte le conversioni delle opzioni, e quella dei
# tasti (OptionsKeyLwjgl3Fix) vuole in ogni riga key_ il numero di un tasto di LWJGL 2: con key.keyboard.j lancia, e il
# gioco scarta tutto il file ("Failed to load options"; guiScale, mainHand e onboardAccessibility compresi).
cat >"$cdir/options.txt" <<EOF
version:$data_version
onboardAccessibility:false
narrator:0
tutorialStep:none
pauseOnLostFocus:false
skipMultiplayerWarning:true
joinedFirstServer:true
renderDistance:4
simulationDistance:5
maxFps:30
enableVsync:false
graphicsMode:1
renderClouds:"false"
guiScale:2
fov:0.0
soundCategory_master:0.0
rawMouseInput:false
autoJump:false
mainHand:"$main_hand"
key_key.redstone_exoframes.vignette:key.keyboard.j
EOF
# La vista piatta di EXO_SHOT_PLAIN_VIEW (design exoframe pesante §10.1), in fondo al file e scritta come la scrive il
# gioco: niente ombre delle entita' (un giocatore invisibile non ne ha), niente ondeggiamento della vista e nessun
# effetto sul campo visivo, cosi' due scatti della stessa scena coincidono.
if [ "$plain_view" = true ]; then
    printf '%s\n' entityShadows:false bobView:false fovEffectScale:0.0 >>"$cdir/options.txt"
fi

# --- chiusura -------------------------------------------------------------------------------------------------------
xpid=""
held_key=""    # il tasto che un passo @tieni, @clic o @click tiene premuto in questo momento
held_button="" # il pulsante del mouse che un passo @trascina tiene premuto in questo momento
film_pid=""    # ffmpeg, finche' riprende il film di un passo @filma
spid=""
cpid=""
# Chiusura, su ogni uscita: "stop" via RCON al server, TERM ai due processi Gradle dello script (il client di Gradle
# annulla la build nel demone, cosi' un server o un client non ancora partiti non partono piu') e alle JVM del gioco
# con il tag di questa esecuzione; dopo 30 s KILL a cio' che resta. Durante la chiusura un altro Ctrl-C non la
# interrompe: dura al massimo circa 35 s.
# shellcheck disable=SC2317 # chiamata dalla trap su EXIT
cleanup() {
    local code=$?
    trap - EXIT
    trap '' INT TERM
    # un pulsante del mouse o un tasto rimasti premuti da @trascina, @tieni, @clic o @click (scatto fallito o
    # interruzione durante la pressione) si rilasciano per primi, con lo schermo virtuale ancora vivo: il client non li
    # riceve per tutta la chiusura
    if [ -n "$held_button" ] && [ -n "$xpid" ] && kill -0 "$xpid" 2>/dev/null; then
        xdotool mouseup "$held_button" 2>/dev/null && echo "pulsante $held_button del mouse rilasciato" >&2
        held_button=""
    fi
    if [ -n "$held_key" ] && [ -n "$xpid" ] && kill -0 "$xpid" 2>/dev/null; then
        xdotool keyup "$held_key" 2>/dev/null && echo "tasto $held_key rilasciato" >&2
        held_key=""
    fi
    # la ripresa in corso si ferma ben prima di Xvfb, che le toglierebbe lo schermo: ffmpeg chiude il film com'e'
    if [ -n "$film_pid" ] && kill -TERM "$film_pid" 2>/dev/null; then
        for _ in $(seq 20); do
            kill -0 "$film_pid" 2>/dev/null || break
            sleep 0.1
        done
        kill -KILL "$film_pid" 2>/dev/null
        wait "$film_pid" 2>/dev/null
        echo "ripresa del film $film interrotta" >&2
    fi
    if [ -n "$spid" ] && kill -0 "$spid" 2>/dev/null; then
        EXO_RCON_PASSWORD="$rpass" python3 "$here/rcon.py" --no-check "$rport" stop >/dev/null 2>&1
    fi
    local pids=()
    [ -n "$spid" ] && pids+=("$spid")
    [ -n "$cpid" ] && pids+=("$cpid")
    [ "${#pids[@]}" -gt 0 ] && kill -TERM "${pids[@]}" 2>/dev/null
    pkill -TERM -f -- "-Dexo.shot.tag=$tag-client" 2>/dev/null
    running() {
        pgrep -f -- "-Dexo.shot.tag=$tag-" >/dev/null && return 0
        local p
        for p in "${pids[@]}"; do kill -0 "$p" 2>/dev/null && return 0; done
        return 1
    }
    for _ in $(seq 30); do
        running || break
        sleep 1
    done
    if running; then
        echo "client, server o Gradle non si chiudono da soli: li termino" >&2
        [ "${#pids[@]}" -gt 0 ] && kill -KILL "${pids[@]}" 2>/dev/null
        pkill -KILL -f -- "-Dexo.shot.tag=$tag-" 2>/dev/null
        sleep 2
        # Un processo del gioco partito dal demone proprio mentre il client di Gradle moriva.
        pkill -KILL -f -- "-Dexo.shot.tag=$tag-" 2>/dev/null
    fi
    [ "${#pids[@]}" -gt 0 ] && wait "${pids[@]}" 2>/dev/null
    [ -n "$xpid" ] && kill "$xpid" 2>/dev/null && wait "$xpid" 2>/dev/null
    # solo i log dei processi di questa esecuzione, non quelli rimasti da una precedente
    [ -n "$spid" ] && cp "$sdir/logs/latest.log" "$out/server.log" 2>/dev/null
    [ -n "$cpid" ] && cp "$cdir/logs/latest.log" "$out/client.log" 2>/dev/null
    exit "$code"
}
trap cleanup EXIT
trap 'echo "interrotto (Ctrl-C), chiusura in corso" >&2; exit 130' INT
trap 'echo "terminato (TERM), chiusura in corso" >&2; exit 143' TERM

fail() { log "ERRORE: $*" >&2; exit 1; }

# --- schermo virtuale -----------------------------------------------------------------------------------------------
# Il numero dello schermo lo sceglie Xvfb (-displayfd), che prende il primo libero con il proprio lucchetto: due
# esecuzioni partite nello stesso istante non finiscono sullo stesso schermo. Lo scrive sul descrittore 3, in un file
# della cartella del server, quando accetta connessioni. Con -noreset: senza, Xvfb si rigenera ogni volta che l'ultimo
# programma si scollega, e finche' il gioco non e' partito succede a ogni xdotool; una connessione che arriva mentre si
# rigenera cade ("Can't open display"). Misurato ripetendo la prova dei tasti qui sotto su un processore occupato: 299
# errori in 900 giri senza, 0 in 900 con.
dfile="$sdir/.xvfb-display"
rm -f "$dfile"
Xvfb -displayfd 3 -screen 0 "${width}x${height}x24" -nolisten tcp -noreset 3>"$dfile" >"$out/xvfb.log" 2>&1 &
xpid=$!
for _ in $(seq 20); do
    [ -s "$dfile" ] && break
    kill -0 "$xpid" 2>/dev/null || break
    sleep 0.5
done
n=$(head -n 1 "$dfile" 2>/dev/null | tr -cd '0-9')
[ -n "$n" ] && kill -0 "$xpid" 2>/dev/null || fatal "Xvfb non parte (vedi $out/xvfb.log)"
export DISPLAY=":$n"
xdotool getdisplaygeometry >/dev/null 2>&1 || fatal "lo schermo :$n di Xvfb non risponde (vedi $out/xvfb.log)"
# Lo schermo deve essere ancora quello di questa esecuzione: il suo Xvfb vivo.
kill -0 "$xpid" 2>/dev/null || fatal "Xvfb si e' fermato appena partito (vedi $out/xvfb.log)"
glx=$(glxinfo -B 2>&1)
core=$(echo "$glx" | sed -n 's/.*Max core profile version: *\([0-9]*\.[0-9]*\).*/\1/p' | head -n 1)
case "$core" in
    3.[2-9]* | [4-9].*) ;;
    *) fatal "OpenGL core 3.2 non disponibile sotto Xvfb (serve Mesa con llvmpipe, pacchetto libgl1-mesa-dri);" \
            "glxinfo dice: $(echo "$glx" | grep -m1 -E 'renderer|Error|error' || echo niente)" ;;
esac
log "schermo :$n ${width}x${height}, $(echo "$glx" | sed -n 's/.*OpenGL renderer string: *//p' | head -n 1)"
# I tasti dei passi @tieni: xdotool non fallisce con un nome sconosciuto (avvisa ed esce con 0), quindi si provano qui,
# sullo schermo ancora senza finestre, dove premerli non arriva a nessuno. Se invece fallisce non e' il tasto: e' lo
# schermo che non risponde ("Can't open display", uscita 1), e il messaggio lo dice.
for k in "${step_keys[@]}"; do
    err=$({ xdotool keydown "$k" && xdotool keyup "$k"; } 2>&1) \
        || fatal "lo schermo :$n di Xvfb non risponde alla prova del tasto '$k' ($(echo "$err" | head -n 1); vedi" \
                 "$out/xvfb.log)"
    [ -z "$err" ] || fatal "tasto sconosciuto per xdotool: '$k' ($(echo "$err" | head -n 1))"
done

gradle=(./gradlew --console=plain -I "$here/shot.init.gradle" "-Pexo.shot.tag=$tag" "-Pexo.shot.user=$user"
        "-Pexo.shot.server=127.0.0.1:$port" "-Pexo.shot.width=$width" "-Pexo.shot.height=$height")
# La riga della mira: shot.init.gradle passa la proprieta' di sviluppo al solo client.
[ "$aim_log" = true ] && gradle+=("-Pexo.shot.aimlog=true")

# Attende una riga nel log di Gradle; esce con errore se la build fallisce, il processo muore o scade il tempo.
wait_for() { # log regex secondi pid descrizione
    for _ in $(seq "$3"); do
        grep -qE "$2" "$1" 2>/dev/null && return 0
        if grep -q 'BUILD FAILED' "$1" 2>/dev/null || ! kill -0 "$4" 2>/dev/null; then
            tail -n 30 "$1" >&2
            fail "$5: Gradle o il gioco si sono fermati prima (vedi $1)"
        fi
        sleep 1
    done
    tail -n 30 "$1" >&2
    fail "$5: nessun segno dopo $3 s (vedi $1)"
}

# --- server ---------------------------------------------------------------------------------------------------------
log "avvio del server $variant sulla porta $port"
(cd "$root" && exec "${gradle[@]}" ":$variant:runServer") >"$out/gradle-server.log" 2>&1 &
spid=$!
wait_for "$out/gradle-server.log" 'RCON running' 900 "$spid" "il server non e' partito"
log "server pronto"

# --- client ---------------------------------------------------------------------------------------------------------
log "avvio del client"
(cd "$root" && exec "${gradle[@]}" ":$variant:runClient") >"$out/gradle-client.log" 2>&1 &
cpid=$!
joined=0
for _ in $(seq 900); do
    if grep -q "$user joined the game" "$out/gradle-server.log"; then joined=1; break; fi
    if grep -qE "$user lost connection|Disconnecting $user" "$out/gradle-server.log"; then
        grep -m1 -E "$user lost connection|Disconnecting $user" "$out/gradle-server.log" >&2
        fail "il giocatore e' stato respinto dal server"
    fi
    if grep -q 'BUILD FAILED' "$out/gradle-client.log" || ! kill -0 "$cpid" 2>/dev/null; then
        grep -m5 -E 'Exception|Error:|FAILED' "$out/gradle-client.log" >&2
        fail "il client si e' fermato prima di entrare nel mondo (vedi $out/gradle-client.log)"
    fi
    kill -0 "$spid" 2>/dev/null || fail "il server si e' fermato (vedi $out/gradle-server.log)"
    sleep 1
done
[ "$joined" -eq 1 ] || fail "il giocatore $user non e' entrato nel mondo entro 900 s (vedi $out/gradle-client.log)"
log "giocatore entrato"

rc() { EXO_RCON_PASSWORD="$rpass" python3 "$here/rcon.py" "$rport" "$@" >>"$out/rcon.log"; }
# Un comando dell'utente si considera riuscito solo se "execute store success" lo registra come riuscito: un errore
# dentro "execute as ... run" (per esempio un colore non valido di /exoframe) non arriva nella risposta RCON, che
# resta vuota. Gli errori di sintassi invece arrivano nella risposta e li ferma rcon.py.
checked() {
    local reply
    rc "scoreboard players set #exo exo_shot -1" "execute store success score #exo exo_shot run $1" || return 1
    reply=$(EXO_RCON_PASSWORD="$rpass" python3 "$here/rcon.py" "$rport" "scoreboard players get #exo exo_shot") \
        || return 1
    echo "$reply" >>"$out/rcon.log"
    case "$reply" in *"#exo has 1 "*) return 0 ;; esac
    return 1
}
rc "op $user" "gamemode creative $user" "time set 6000" "weather clear" "gamerule doDaylightCycle false" \
    "gamerule doWeatherCycle false" "tp $user 0.5 -60 0.5 0 15" "scoreboard objectives add exo_shot dummy" \
    || fail "preparazione del mondo: comando rifiutato (vedi $out/rcon.log)"
# Corpo allineato alla testa. /tp gira la testa ma non il corpo, e il client crea il giocatore con un orientamento
# del corpo a caso (su 1.20.1 si vede): fermo, il corpo resta indietro fino a 50 gradi rispetto alla testa e gli
# scatti "davanti" e "dietro" vengono di tre quarti. Camminando il corpo si gira nella direzione del passo: un passo
# in avanti (W per 0,8 s), poi di nuovo al punto di partenza.
sleep 5 # il client finisce di caricare il terreno attorno al giocatore
xdotool keydown w
sleep 0.8
xdotool keyup w
sleep 0.5
rc "tp $user 0.5 -60 0.5 0 15" || fail "ritorno al punto di partenza: comando rifiutato (vedi $out/rcon.log)"
# Prima di ogni scatto e di ogni passo: server e client devono essere ancora vivi e il giocatore nel mondo (mai uno
# scatto del menu principale o della schermata di disconnessione, mai un tasto mandato a nessuno). Il server per primo:
# quando si ferma fa uscire il giocatore, e il messaggio deve dire la causa.
alive() {
    kill -0 "$spid" 2>/dev/null || fail "il server si e' fermato prima di $1 (vedi $out/gradle-server.log)"
    kill -0 "$cpid" 2>/dev/null || fail "il client si e' chiuso prima di $1 (vedi $out/gradle-client.log)"
    if grep -qE "$user lost connection|$user left the game" "$out/gradle-server.log"; then
        fail "il giocatore ha lasciato il server prima di $1 (vedi $out/gradle-server.log)"
    fi
}
# Uno scatto subito, senza attese: chi vuole aspettare lo dice (sleep qui sotto, @attendi nei passi).
shot() {
    alive "lo scatto $1"
    import -window root "$out/$1.png" || fail "import non ha salvato $1.png"
    local colours
    colours=$(identify -format '%k' "$out/$1.png" 2>/dev/null || echo 0)
    [ "$colours" -ge 64 ] || fail "$1.png ha solo $colours colori: schermo vuoto o nero, non uno scatto del mondo"
    log "salvato $1.png"
}
# xdotool, con l'errore che diventa un errore del passo (xdotool avvisa ma esce con 0 su certi sbagli).
xdo() { # passo argomenti...
    local step=$1 err
    shift
    err=$(xdotool "$@" 2>&1) && [ -z "$err" ] || fail "passo \"$step\": xdotool $* non riuscito: $err"
}
now() { date +%s.%N; }
# La ripresa di un passo @filma (design M4 §23.7): ffmpeg in sottofondo, una alla volta, che scrive in film_progress a
# che punto e'. Due opzioni servono a non perdere fotogrammi: con -fpsprobesize 0 ffmpeg non ne legge tre per indovinare
# quanti sono al secondo, che lo sa gia', per poi fermarsi ad aprire il film; con -thread_queue_size 64 ne tiene in
# coda fino a un secondo, e continua a riprendere anche mentre la compressione e' indietro. Senza, quasi ogni film
# comincia con un buco dopo il terzo fotogramma (misurato). Con -draw_mouse 0 il puntatore non c'e', come negli scatti.
film_progress="$sdir/.film-progress"
film=""         # il nome del film in corso, o dell'ultimo
film_seconds="" # i suoi secondi
# L'ultimo valore scritto da ffmpeg per una voce, o 0 se non ce n'e' ancora uno.
film_value() { # voce
    local v
    v=$(sed -n "s/^$1=//p" "$film_progress" 2>/dev/null | tail -n 1)
    echo "${v:-0}"
}
# Comincia la ripresa e torna quando ci sono almeno tre fotogrammi, al piu' dopo 5 s.
start_film() { # passo nome secondi
    local running=1
    film=$2
    film_seconds=$3
    rm -f "$film_progress"
    ffmpeg -nostdin -y -hide_banner -nostats -stats_period 0.1 -progress "$film_progress" \
        -f x11grab -framerate 60 -video_size "${width}x$height" -draw_mouse 0 -fpsprobesize 0 -thread_queue_size 64 \
        -i "$DISPLAY" -t "$film_seconds" -c:v ffv1 "$out/$film.mkv" >>"$out/ffmpeg.log" 2>&1 &
    film_pid=$!
    for _ in $(seq 50); do
        # prima guarda se ffmpeg e' vivo e poi legge il conto: cosi', se e' appena finito, il conto e' l'ultimo
        kill -0 "$film_pid" 2>/dev/null || running=0
        [ "$(film_value frame)" -ge 3 ] && return 0
        [ "$running" -eq 1 ] || break
        sleep 0.1
    done
    fail "passo \"$1\": in 5 s ffmpeg non ha ripreso tre fotogrammi, o si e' fermato prima (vedi $out/ffmpeg.log)"
}
# Aspetta la fine della ripresa in corso, se ce n'e' una, e controlla che il film sia intero: l'istante che si cerca
# dura un fotogramma del gioco, e un film con dei buchi potrebbe non averlo.
end_film() {
    [ -n "$film_pid" ] || return 0
    local code frames lost
    wait "$film_pid"
    code=$?
    film_pid=""
    frames=$(film_value frame)
    lost=$(film_value drop_frames)
    [ "$code" -eq 0 ] || fail "film $film: ffmpeg e' uscito con $code (vedi $out/ffmpeg.log)"
    [ "$lost" -eq 0 ] || log "AVVISO: film $film: persi $lost fotogrammi, ripresi $frames: la macchina non sta al passo"
    awk -v n="$frames" -v s="$film_seconds" 'BEGIN { exit !(n >= 58 * s) }' \
        || log "AVVISO: film $film: $frames fotogrammi in $film_seconds s, meno di 58 al secondo: la macchina non sta al passo"
    log "salvato $film.mkv: $frames fotogrammi in $film_seconds s, nessuno perso"
}
# Un passo del client, gia' controllato all'inizio.
run_step() {
    local w t0s rest a button shifted x1 y1 x2 y2 i
    read -r -a w <<<"$1"
    alive "il passo \"$1\""
    case "${w[0]}" in
        @punta) xdo "$1" mousemove "$((10#${w[1]}))" "$((10#${w[2]}))" ;;
        @clic)
            button=1
            shifted=0
            for a in "${w[@]:3}"; do
                case "$a" in destro) button=3 ;; maiuscole) shifted=1 ;; esac
            done
            xdo "$1" mousemove "$((10#${w[1]}))" "$((10#${w[2]}))"
            if [ "$shifted" -eq 1 ]; then
                held_key=Shift_L
                xdo "$1" keydown Shift_L
            fi
            xdo "$1" click "$button"
            if [ "$shifted" -eq 1 ]; then
                xdo "$1" keyup Shift_L
                held_key=""
            fi ;;
        @trascina)
            x1=$((10#${w[1]}))
            y1=$((10#${w[2]}))
            x2=$((10#${w[3]}))
            y2=$((10#${w[4]}))
            xdo "$1" mousemove "$x1" "$y1"
            held_button=1
            xdo "$1" mousedown 1
            for i in $(seq 10); do
                xdo "$1" mousemove $((x1 + (x2 - x1) * i / 10)) $((y1 + (y2 - y1) * i / 10))
                sleep 0.03
            done
            xdo "$1" mouseup 1
            held_button="" ;;
        @click)
            button=1
            [ "${w[1]}" = destro ] && button=3
            if [ "${w[2]:-}" = maiuscole ]; then
                held_key=Shift_L
                xdo "$1" keydown Shift_L
                sleep 0.5 # il giocatore si accovaccia, e il server lo sa prima del clic
            fi
            xdo "$1" click "$button"
            if [ -n "$held_key" ]; then
                sleep 0.2
                xdo "$1" keyup Shift_L
                held_key=""
            fi ;;
        @tieni)
            t0s=$(now)
            held_key=${w[1]}
            xdo "$1" keydown "${w[1]}"
            if [ "${#w[@]}" -eq 5 ]; then
                sleep "${w[4]}"
                shot "${w[3]}"
            fi
            rest=$(awk -v d="${w[2]}" -v a="$t0s" -v b="$(now)" 'BEGIN { r = d - (b - a); print (r > 0 ? r : 0) }')
            sleep "$rest"
            xdo "$1" keyup "${w[1]}"
            held_key="" ;;
        @scatto) shot "${w[1]}" ;;
        @filma)
            end_film
            start_film "$1" "${w[1]}" "${w[2]}" ;;
        @attendi) sleep "${w[1]}" ;;
        @giu) xdo "$1" keydown "${w[1]}" ;;
        @su) xdo "$1" keyup "${w[1]}" ;;
        @premi) button=1; [ "${w[1]}" = destro ] && button=3; xdo "$1" mousedown "$button" ;;
        @lascia) button=1; [ "${w[1]}" = destro ] && button=3; xdo "$1" mouseup "$button" ;;
        @muovi) xdo "$1" mousemove_relative -- "${w[1]}" "${w[2]}" ;;
        @chat | @chatl)
            xdo "$1" key t
            sleep "$([ "${w[0]}" = @chatl ] && echo 1.2 || echo 0.35)"
            xdo "$1" type --delay 12 -- "${1#"${w[0]} "}"
            sleep 0.15
            xdo "$1" key Return
            sleep 0.35 ;;
    esac
}
for c in "$@"; do
    case "$c" in
        @*)
            run_step "$c"
            log "passo eseguito: $c" ;;
        *)
            checked "${c#/}" || log "RIFIUTATO: $c"
            log "comando eseguito: $c" ;;
    esac
done
sleep "$settle" # i chunk si costruiscono piano col rendering software, e il corpo si gira dietro la testa
end_film        # l'ultima ripresa finisce prima che la vista cambi, e prima della chiusura

# I tre scatti finali partono dalla prima persona con l'interfaccia visibile: chi con i passi lascia la telecamera in
# terza persona (F5) o l'interfaccia nascosta (F1) li cambia.
key() { xdotool key --clearmodifiers "$1"; sleep 1.5; }
key F1 # nasconde l'interfaccia
key F5
sleep 2
shot back # terza persona, da dietro
key F5
sleep 2
shot front # terza persona, davanti
# Tre quarti: /tp gira il corpo con la testa, quindi si gira solo la testa con il mouse (circa 0,15 gradi per
# pixel); il corpo la segue in ritardo di 15-50 gradi. Non e' una vista laterale vera.
key F5 # prima persona
key F5 # di nuovo da dietro
for _ in $(seq 12); do xdotool mousemove_relative -- 60 0; sleep 0.15; done
sleep 2
shot quarter

# Il file delle preferenze come l'ha lasciato il client, se c'e', accanto agli scatti: una sequenza lo controlla, e lo
# puo' ridare a un'esecuzione dopo con EXO_SHOT_CLIENT_PREFS. Il client lo riscrive nel tick del tasto, molto prima.
if [ -f "$cdir/config/redstone_exoframes-client.json" ]; then
    cp "$cdir/config/redstone_exoframes-client.json" "$out/redstone_exoframes-client.json" \
        || fail "non riesco a copiare il file delle preferenze del client in $out"
    log "copiato redstone_exoframes-client.json"
fi

# Il mondo si salva qui, con il giocatore ancora dentro, e non solo alla chiusura, che viene dopo il controllo dei log:
# cosi' lo guarda qualcuno. Il gioco risponde di si' anche quando il mod non riesce a scrivere il suo registro: lo dice
# solo una riga ERROR, che arriva nel log di Gradle 60-110 ms dopo la risposta, e il secondo d'attesa serve a lei.
checked "save-all flush" \
    || fail "dopo gli scatti il server non risponde o non riesce a salvare il mondo (risposta in $out/rcon.log, log" \
        "del server in $out/gradle-server.log)"
sleep 1
# E risponde di si' anche quando non si salva il file del giocatore: lo dice solo un WARN, che check_log.py non prende
# perche' non nomina il mod, nemmeno quando l'errore e' suo (PlayerDataStorage.save prende ogni eccezione, e scrive solo
# di quale giocatore).
if grep -q "Failed to save player data for" "$out/gradle-server.log"; then
    fail "il file del giocatore non si e' salvato: \"Failed to save player data for\" in $out/gradle-server.log"
fi
# Il file dei preset di colori del mondo, se c'e', accanto agli scatti: una sequenza lo legge con preset_file.py. Quello
# di EXO_SHOT_PRESET_FILE ci deve essere ancora.
if [ -f "$sdir/world/data/redstone_exoframes_presets.dat" ]; then
    cp "$sdir/world/data/redstone_exoframes_presets.dat" "$out/redstone_exoframes_presets.dat" \
        || fail "non riesco a copiare il file dei preset del mondo in $out"
    log "copiato redstone_exoframes_presets.dat"
elif [ -n "$preset_file" ]; then
    fail "il mondo non ha piu' il file di EXO_SHOT_PRESET_FILE, data/redstone_exoframes_presets.dat"
fi

# Log del client e del server: le righe WARN/ERROR che nominano il mod o la sua entita' (anche quelle di vanilla, come
# "UUID of added entity already exists: ExoframeEntity[...]"), gli errori di applicazione dei mixin e le tracce che
# passano dal codice del mod, fuori dall'elenco degli avvisi voluti (tools/log_allowlist.txt, ambito client, con i
# conteggi del loader della variante), vanno in log-check.txt; se non e' vuoto l'esecuzione fallisce (uscita 1),
# dopo aver salvato scatti e log. Fallisce anche se check_log.py esce con un errore senza scrivere nulla (per esempio
# ucciso): un file vuoto vorrebbe dire "log puliti", e si toglie, cosi' chi rifa' solo i controlli sulla cartella non lo
# prende per buono.
python3 -I "$root/tools/check_log.py" client --variant "$variant" "$out/gradle-client.log" "$out/gradle-server.log" \
    >"$out/log-check.txt" 2>&1
code=$?
if [ -s "$out/log-check.txt" ]; then
    fail "$(wc -l <"$out/log-check.txt") righe del mod fuori dall'elenco degli avvisi voluti: $out/log-check.txt"
elif [ "$code" -ne 0 ]; then
    rm -f "$out/log-check.txt"
    fail "tools/check_log.py e' uscito con $code senza scrivere nulla: i log non sono stati controllati"
fi
log "log: nessun avviso o errore del mod fuori dall'elenco degli avvisi voluti"
log "fatto in $(($(date +%s) - t0)) s, chiusura"
exit 0
