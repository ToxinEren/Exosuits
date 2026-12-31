#!/usr/bin/env bash
# La sequenza della parte 4e ("Animazioni") nel client vero, per ora della 4e-1, "il primo istante" (design M4 §23.3):
# due esecuzioni di client_shot.sh, una con il telaio di oggi e una con il pesante, che riprendono sei ingressi e sei
# uscite, e poi i controlli, un film alla volta, con film.py. Entrando e uscendo telaio e tuta si danno il cambio nello
# stesso istante: mai un fotogramma senza ne' l'uno ne' l'altra, mai tutti e due insieme, e chi entra e' subito al posto
# del telaio, dritto e fermo. Con il telaio di oggi, altri due film in prima persona: le mani scendono e risalgono
# entrando, e tenendo R finche' si vede la percentuale. Uno scatto dopo il clic prende un istante a caso, e un attimo
# vuoto dura al piu' un tick: per questo si filma (design M4 §23.7).
#
#   EXO_ACCEPT_EULA=true bash tools/client/m4e_shots.sh <variante> <cartella>
#
# Le esecuzioni si chiamano oggi e pesante, ciascuna nella sua sottocartella. Finestra 960x540, mano destra ed
# EXO_SHOT_PLAIN_VIEW=true, che toglie le ombre, l'ondeggiamento della vista e gli effetti sul campo visivo, anche
# quello della velocita'. Il giocatore e' in creativa, sull'erba, di giorno, con lo sguardo orizzontale e la telecamera
# alle sue spalle, salvo per le mani (passo 5); la tuta e' dipinta di magenta, che nel mondo non c'e'. Si chiama
# Comparsa, qualunque sia EXO_SHOT_USER: il gioco sceglie dal nome la pelle di un giocatore offline, e quella di Exo ha
# i capelli del rosso delle luci (vedi il commento accanto a u). I posti:
#   F             0,5 -60 0,5, il posto del telaio, che guarda a nord (imbardata 180);
#   D             0,5 -60 -0,8, davanti al telaio, a 1,3 blocchi, rivolto verso di lui (imbardata 0): da qui si entra;
#   M             0,5 -60 -2,5, a tre blocchi, rivolto verso di lui e in giu' di 15 gradi: da qui si entra in prima
#                 persona. Da D il telaio starebbe anche nel riquadro del braccio, con 45917 pixel della sua vernice;
#   la pietra     0 -60 -1, il blocco davanti al telaio, solo durante le uscite. Chi esce va davanti, dove il telaio lo
#                 nasconderebbe alla telecamera; con la pietra va a sinistra, e i due si vedono fianco a fianco.
# I passi di un'esecuzione:
#   1. ferma      "@attendi 12" (tools/client/README.md, regole degli scatti misurati); "exoframe debug wear [heavy]
#                 scrap 0 FF00FF FF00FF" in F; tre clic sinistri a vuoto raddrizzano il corpo, che il tp non gira (ogni
#                 colpo lo porta verso lo sguardo del 30 % a tick per cinque tick; per questo fra l'uno e l'altro c'e'
#                 mezzo secondo); F5 porta la telecamera alle spalle e F1 toglie l'interfaccia: la cella dell'HUD della
#                 tuta (e in sopravvivenza i cuori) e' rossa come le luci, e ne sposterebbe il centro. riferimento e' lo
#                 scatto della tuta ferma e dritta nel posto del telaio, e fermo un film di 4 s della stessa scena, piu'
#                 lungo dell'ondeggiata delle braccia (70 tick, 3,5 s)
#   2. fuori      V tenuto 2 s: il telaio dipinto resta in F ("debug place" non prende colori)
#   3. sei giri   tp in D, un secondo, @filma ingresso-<n> 3, clic destro sul telaio; poi la pietra, @filma
#                 uscita-<n> 3, V tenuto 2 s, e via la pietra. Un film finisce sempre prima del passo che cambia la
#                 scena
#   4. ritorno    F5, F5 e F1 riportano la prima persona e l'interfaccia: senza, il gioco non disegna la mano
#   5. le mani    solo con il telaio di oggi: tp in M, @filma mani-ingresso 3 e il clic destro un secondo dopo, perche'
#                 appena partita la ripresa il film vede l'ingresso in ritardo su quando lo conta il gioco; mani-riposo,
#                 lo scatto del braccio della tuta fermo. Poi la cella a 1 000 RE e una da 5 000 nello zaino, non in
#                 mano, dove il gioco disegnerebbe lei e non il braccio; quattro secondi, @filma mani-r 6 e R tenuto
#                 4 s, il doppio di quanti ne vuole il cambio. Sul server la cella dev'essere quella da 5 000
#   6. fine       tp sul prato, per i tre scatti di client_shot.sh
# F5 e F1 sono interruttori, e si premono una volta sola: un'esecuzione per corporatura.
#
# Controlli, tredici per corporatura (<c> e' oggi o pesante) e due per le mani, ognuno su un film intero, dentro <c>:
#   <c>/fermo         film.py ingresso fermo riferimento: tutti i fotogrammi "dopo", con il centro delle luci mai piu'
#                     di STILL_TOL pixel lontano dal mezzo dello schermo. Se fallisce e' sbagliato lo strumento, non la
#                     mod: un riferimento storto, o visto da un'altra parte, darebbe per buona una tuta storta come lui
#   <c>/ingresso-<n>  film.py ingresso contro riferimento, con il centro delle luci entro CENTRE_TODAY o CENTRE_HEAVY
#                     pixel: almeno un fotogramma "prima" e uno "dopo", nessuno vuoto e nessun altro. Rifiuta l'attimo
#                     senza telaio ne' tuta; la tuta che compare girata, storta, con un braccio alzato o fuori posto; un
#                     clic andato a vuoto, che non ha nessun "dopo"
#   <c>/uscita-<n>    film.py uscita, contro l'ultimo fotogramma: le stesse quattro cose. Rifiuta il telaio e la tuta
#                     insieme; il telaio che compare girato; un'uscita che non c'e' stata, che non ha nessun "prima"
#   oggi/mani-ingresso  film.py mani, ingresso, contro mani-riposo, che ha almeno REST_MIN pixel del braccio: nel primo
#                     fotogramma ce ne sono almeno un decimo, senno' lo zero non direbbe nulla; fra 100 e 200 ms
#                     dall'ingresso (200 esclusi) nemmeno uno; a 600 almeno la meta'. Rifiuta il braccio della tuta
#                     che compare di colpo, una mano che si ferma a meta', le mani che non risalgono
#   oggi/mani-r       film.py mani, percentuale, contro lo stesso scatto: nemmeno un pixel da 100 ms dopo la prima
#                     percentuale fino all'ultima, e fra 300 e 600 ms dopo almeno la meta', con R ancora giu'. Rifiuta
#                     anche le mani che restano giu' finche' lo e' il tasto
# Le classi dei fotogrammi, e che cosa guardano, stanno in testa a film.py, che accanto a ogni film scrive un .csv con
# la misura e la classe di ogni fotogramma: da li' si trova quello che non va, e si estrae per guardarlo. Il primo ha il
# numero 0:
#   ffmpeg -i <film>.mkv -vf 'select=eq(n\,<numero>)' -fps_mode passthrough -frames:v 1 fotogramma.png
#
# Non prova: una tuta giusta ma troppo in alto o in basso, perche' in verticale non si misura nulla (entrando la
# telecamera sale per qualche tick); una tuta storta di meno di 6 gradi, di 9 nel pesante [calcolo]; un pesante al
# contrario per un istante, che ha i bordi e le luci del telaio visto di fronte e vale "prima" [calcolo] (il telaio di
# oggi, che al contrario ha altri bordi, si'); il passo in avanti di chi esce, che qui va di lato; che cosa vede un
# altro giocatore; le mani nel pesante, da mancini o con un oggetto nell'altra mano. Prima della 4e-1 l'attimo vuoto e
# quello doppio duravano al piu' un fotogramma del gioco, e capitavano in meno di meta' dei casi: che non possano piu'
# esserci lo provano i test in mondo, con l'ordine dei pacchetti, e i film lo confermano.
#
# Dura circa sei minuti a cache calde (misurati 345 s su 1.21.1-neoforge: 162 s la prima esecuzione, 138 s la seconda,
# il resto i controlli), e lascia circa 1,2 GB di film.
#
# Uscita: una riga "ok <nome>: <misure>" o "KO <nome>: <misure> (atteso ...)" per controllo, tutti e ventotto valutati
# anche dopo un fallimento; l'ultima riga e' "OK <variante>: scatti in <cartella>" (uscita 0) se le due esecuzioni sono
# uscite con 0 e ogni controllo e' ok, altrimenti "FAIL <variante>: ..." su stderr (uscita 1). Se la prima esecuzione
# fallisce la seconda non parte; una ripresa a cui mancano fotogrammi la fa fallire (client_shot.sh, il passo @filma). I
# controlli girano solo se ci sono tutti i film e i tre scatti. Con M4E_SOLO_CONTROLLI=1 lo script salta le due
# esecuzioni e rifa' i controlli sui film che le cartelle hanno gia': un log-check.txt non vuoto, o che manca, in una
# delle due fa fallire anche cosi', e la riga finale e' "OK <variante>: scatti in <cartella> (esecuzione saltata, solo i
# controlli)". Uscita 2: uso sbagliato, anche una variante che non e' delle quattro, oppure numpy o ffmpeg che mancano
# (li vuole film.py), prima di ogni altra cosa. Le variabili d'ambiente sono quelle di client_shot.sh (EXO_ACCEPT_EULA
# obbligatoria); EXO_SHOT_USER, EXO_SHOT_W, EXO_SHOT_H, EXO_SHOT_MAIN_HAND, EXO_SHOT_PLAIN_VIEW, EXO_SHOT_SPAWN_ANIMALS
# ed EXO_SHOT_AIM_LOG le imposta questo script, qualunque valore abbiano nell'ambiente di chi lo chiama. Istruzioni in
# tools/client/README.md.
set -u
# La scena e' quella della config predefinita: una EXO_SHOT_SERVER_CONFIG ereditata dall'ambiente la cambierebbe.
unset EXO_SHOT_SERVER_CONFIG
# E quella delle preferenze del client predefinite.
unset EXO_SHOT_CLIENT_PREFS
# E quella di un mondo senza preset di colori: un EXO_SHOT_PRESET_FILE ereditato ce li metterebbe.
unset EXO_SHOT_PRESET_FILE

here=$(cd "$(dirname "$0")" && pwd)
measure="$here/arm_measure.sh"

if [ "$#" -ne 2 ]; then
    echo "Uso: EXO_ACCEPT_EULA=true bash tools/client/m4e_shots.sh <variante> <cartella>" >&2
    exit 2
fi
variant=$1
out=$2
SOLO=${M4E_SOLO_CONTROLLI:-}
# Lo scheletro comune delle sequenze. Una variante che non e' delle quattro esce con 2 prima di ogni altra cosa, anche
# in "solo controlli".
source "$here/measure_lib.sh" || exit 2
known_variant "$variant" || exit 2
# I controlli vogliono numpy e ffmpeg: se mancano, film.py lo dice adesso, non dopo le due esecuzioni.
{ python3 -I -c 'import numpy' && command -v ffmpeg && command -v ffprobe; } >/dev/null 2>&1 \
    || { python3 -I "$here/film.py"; exit 2; }
# Il nome del giocatore. La pelle che il gioco gli da' non ha un pixel rosso lampada; quella di Exo, di spalle davanti
# al telaio, ne metteva 2400 nel primo fotogramma di un ingresso (misurato su 1.21.1-neoforge), piu' della meta' di
# quelli della tuta: nessun fotogramma era "prima", e ognuno contava fra gli altri, con il codice giusto come con lo
# sbagliato.
u=Comparsa

# --- soglie ---------------------------------------------------------------------------------------------------------
# Quelle comuni alle due corporature stanno in film.py: 14 pixel per i bordi, che le braccia a riposo spostano di 8-10
# (misurati 10 in fermo, in un'ondeggiata intera, nelle due corporature).
# Quanti pixel il centro delle luci della schiena puo' stare lontano da quello del riferimento. Una tuta dritta lo tiene
# fermo; girata di 12 gradi, com'era prima della 4e-1, lo sposta di 20 pixel, e di 10 nel pesante, che la telecamera
# guarda da piu' lontano: la soglia e' la meta' (misurati, in fondo a ogni ingresso, 458,9 contro 478,9 e, nel pesante,
# 469,2-470,0 contro 479,0-479,8).
CENTRE_TODAY=10
CENTRE_HEAVY=5
# Il mezzo dello schermo, dove una tuta dritta vista dalle sue spalle ha il centro delle luci, e quanti pixel se ne puo'
# allontanare la tuta ferma (misurati 478,9-479,0 e, nel pesante, 479,0-479,8).
MIDDLE=479.5
STILL_TOL=3
# I pixel del braccio della tuta fermo, in mani-riposo: almeno la meta' (misurati 45442; quello del gioco ne ha 18075).
REST_MIN=22720
# Il primo passo: vedi il commento di testa.
FIRST_WAIT=12
# Quanti ingressi e quante uscite per esecuzione.
TURNS=6

# --- passi ----------------------------------------------------------------------------------------------------------
F1="@tieni F1 0.2" # toglie o rimette l'interfaccia
F5="@tieni F5 0.2" # la telecamera: prima persona, da dietro, di fronte, di nuovo prima persona
STONE="setblock 0 -60 -1 minecraft"
# La cella piu' carica di quella della tuta: dati dello stack come NBT su 1.20.1, nel componente custom_data su 1.21.1.
case "$variant" in
    1.20.1-*) cell='redstone_exoframes:redstone_cell{exoframes:{energy:5000}}' ;;
    *) cell='redstone_exoframes:redstone_cell[minecraft:custom_data={exoframes:{energy:5000}}]' ;;
esac
films=(oggi/mani-ingresso oggi/mani-r) # con la loro cartella
for b in oggi pesante; do
    films+=("$b/fermo")
    for n in $(seq "$TURNS"); do films+=("$b/ingresso-$n" "$b/uscita-$n"); done
done

# steps_of <corporatura e livello, come li vuole "debug wear">: i passi 1-4 di un'esecuzione, in steps
steps_of() {
    local n
    steps=(
        # 1. la tuta ferma e dritta nel posto del telaio
        "@attendi $FIRST_WAIT" "execute as $u run exoframe debug wear $1 0 FF00FF FF00FF" "tp $u 0.5 -60 0.5 180 0"
        "@click sinistro" "@attendi 0.5" "@click sinistro" "@attendi 0.5" "@click sinistro" "@attendi 1"
        "$F5" "$F1" "@scatto riferimento" "@filma fermo 4" "@attendi 4"
        # 2. il telaio resta li'
        "@tieni v 2" "@attendi 1"
    )
    # 3. i giri. @filma torna ai primi fotogrammi, quindi da li' al passo che cambia la scena devono passare almeno i
    # secondi del film. La pietra si toglie solo dove c'e': un setblock che non cambia nulla ferma l'esecuzione
    for n in $(seq "$TURNS"); do
        steps+=(
            "tp $u 0.5 -60 -0.8 0 0" "@attendi 1" "@filma ingresso-$n 3" "@click destro" "@attendi 3"
            "$STONE:stone" "@filma uscita-$n 3" "@tieni v 2" "@attendi 1" "$STONE:air"
        )
    done
    # 4. la prima persona e l'interfaccia
    steps+=("$F5" "$F5" "$F1")
}
# 5. le mani. Il film dell'ingresso comincia un secondo prima del clic
hands=(
    "tp $u 0.5 -60 -2.5 0 15" "@attendi 1" "@filma mani-ingresso 3" "@attendi 1" "@click destro" "@attendi 2"
    "@scatto mani-riposo"
    "execute as $u run exoframe debug energy 1000" "item replace entity $u inventory.0 with $cell" "@attendi 4"
    "@filma mani-r 6" "@tieni r 4" "@attendi 2"
    "execute store result score #cella exo_shot run execute as $u run exoframe debug energy"
    "execute if score #cella exo_shot matches 4900..5000"
)

# --- le esecuzioni --------------------------------------------------------------------------------------------------
# shoot <oggi|pesante> <corporatura e livello>: un'esecuzione, nella sua sottocartella
shoot() {
    local dir=$out/$1
    steps_of "$2"
    [ "$1" != oggi ] || steps+=("${hands[@]}")
    steps+=("tp $u 0.5 -60 -5.5 0 15" "@attendi 4") # 6. fine
    EXO_SHOT_USER=$u EXO_SHOT_W=960 EXO_SHOT_H=540 EXO_SHOT_MAIN_HAND=right EXO_SHOT_PLAIN_VIEW=true \
        EXO_SHOT_SPAWN_ANIMALS=false EXO_SHOT_AIM_LOG=false run_shots "$1" "$dir" "${steps[@]}"
}
if [ "$SOLO" != 1 ]; then
    echo "=== $variant m4e"
    fresh "$out/oggi" riferimento mani-riposo
    fresh "$out/pesante" riferimento
    for f in "${films[@]}"; do rm -f "$out/$f.mkv" "$out/$f.csv"; done
    shoot oggi scrap && shoot pesante "heavy scrap"
else
    logs_read oggi "$out/oggi"
    logs_read pesante "$out/pesante"
fi

# --- controlli sui film ---------------------------------------------------------------------------------------------
# film <argomenti di film.py>: la riga della misura, oppure, come take_measure, una parola che fa fallire il controllo.
film() { python3 -I "$here/film.py" "$@" 2>/dev/null || echo "misura-non-riuscita"; }
# whole <riga>: il film ha la scena di prima e quella di dopo, e nient'altro.
whole() {
    [ "$(val "$1" prima)" -ge 1 ] && [ "$(val "$1" dopo)" -ge 1 ] && [ "$(val "$1" vuoti)" -eq 0 ] \
        && [ "$(val "$1" altri)" -eq 0 ]
}
WHOLE="prima e dopo almeno 1, vuoti=0, altri=0"
# centred <film.csv>: da dove a dove va il centro delle luci lungo il film; vero se e' sempre entro STILL_TOL dal mezzo.
centred() {
    LC_ALL=C awk -F, -v middle="$MIDDLE" -v tol="$STILL_TOL" '
        NR == 2 { low = high = $6 + 0 }
        NR > 1 { if ($6 + 0 < low) low = $6 + 0; if ($6 + 0 > high) high = $6 + 0 }
        END { printf "centro da %.1f a %.1f\n", low, high; exit !(low >= middle - tol && high <= middle + tol) }' "$1"
}

# build_checks <oggi|pesante> <pixel del centro>: i tredici controlli di una corporatura
build_checks() {
    local dir=$out/$1 m n good=1 spread

    # fermo: la tuta ferma e' quella del riferimento, ed e' dritta; se fallisce e' sbagliato lo strumento
    m=$(film ingresso "$dir/fermo.mkv" "$dir/riferimento.png" "$2")
    spread=$(centred "$dir/fermo.csv" 2>/dev/null) && [ "$(val "$m" dopo)" -ge 1 ] \
        && [ "$(val "$m" dopo)" -eq "$(val "$m" fotogrammi)" ] && good=0
    verdict "$1/fermo" "$good" "$m, ${spread:-centro non misurato}" \
        "tutti dopo, centro entro $STILL_TOL da $MIDDLE: se non e' cosi' e' sbagliato lo strumento"

    for n in $(seq "$TURNS"); do
        m=$(film ingresso "$dir/ingresso-$n.mkv" "$dir/riferimento.png" "$2")
        whole "$m"
        verdict "$1/ingresso-$n" $? "$m" "$WHOLE"
    done
    for n in $(seq "$TURNS"); do
        m=$(film uscita "$dir/uscita-$n.mkv")
        whole "$m"
        verdict "$1/uscita-$n" $? "$m" "$WHOLE"
    done
}
# hands_check <film> <ingresso|percentuale>: il controllo delle mani in un film
hands_check() {
    local m rest
    m=$(film mani "$out/oggi/$1.mkv" "$out/oggi/mani-riposo.png" "$2")
    rest=$(val "$m" riposo)
    [ "$rest" -ge "$REST_MIN" ] && [ $((10 * $(val "$m" prima))) -ge "$rest" ] && [ "$(val "$m" giu)" -eq 0 ] \
        && [ $((2 * $(val "$m" su))) -ge "$rest" ]
    verdict "oggi/$1" $? "$m" \
        "riposo almeno $REST_MIN, prima almeno un decimo di riposo, giu=0, su almeno la meta' di riposo"
}
checks() {
    build_checks oggi "$CENTRE_TODAY"
    hands_check mani-ingresso ingresso
    hands_check mani-r percentuale
    build_checks pesante "$CENTRE_HEAVY"
}

want_shots "$out/oggi" oggi/ riferimento mani-riposo
want_shots "$out/pesante" pesante/ riferimento
for f in "${films[@]}"; do [ -f "$out/$f.mkv" ] || missing+=("$f.mkv"); done
run_checks checks $((2 * (1 + 2 * TURNS) + 2))
finish "$out"
