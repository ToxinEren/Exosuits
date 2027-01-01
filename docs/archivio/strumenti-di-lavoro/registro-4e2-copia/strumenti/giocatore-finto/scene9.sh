#!/usr/bin/env bash
# uso: CLONE=<clone con guarda.patch> scene.sh <variante> <cartella> <gruppo>...   Dietro posto.sh, e senza altro che giri.
# Le scene di chi guarda: finto, singoli-oggi, singoli-pesante, due-oggi, due-pesante, propria, nuoto, dopo, passo15, barca, vestito, singhiozzo, guasti; e conta, senza film (VOLTE, di base 140).
# Chi guarda si chiama Comparsa e sta fermo, in prima persona, senza interfaccia; i telai sono dipinti. Ogni film si legge con guarda.log, che si copia nella cartella (leggi.py).
set -u
T=$(cd "$(dirname "$0")" && pwd); C=${CLONE:?il clone con guarda.patch}
v=$1; out=$2; shift 2; u=Comparsa
mkdir -p "$out"
python3 -I "$T/fai-client.py" "$C" "$out/client_shot.sh" || exit 2
F1="@tieni F1 0.2"; F5="@tieni F5 0.2"
steps=("@attendi 12" "gamerule doMobSpawning false" "$F1")
g() { steps+=("$@"); }
# via <nome del film> <secondi>: la ripresa, e poi i copioni gia' pronti
via() { g "@filma $1 $2" "@attendi 0.3" "guarda via" "@attendi $(awk -v s="$2" 'BEGIN { print s - 0.2 }')"; }
# il posto F del telaio: 0,5 -60 0,5, girato a nord; chi guarda a sei blocchi, da tre parti
declare -A da=([davanti]="0.5 -60 -5.5 0 0" [trequarti]="-3.743 -60 -3.743 -45 0" [dietro]="0.5 -60 6.5 180 0")

finto() { # passo 1: il finto si vede, con la sua pelle, e cammina dove lo si manda
  g "tp $u ${da[davanti]}" "guarda finto Primo 3.5 -60 0.5 180" "guarda finto Secondo -2.5 -60 0.5 180" "@attendi 2" "@scatto finti-fermi" "$F1" "@attendi 0.5" "@scatto finti-con-il-nome" "$F1"
  g "guarda copione Primo cammina 0.5 -1.5; cammina -0.5 2.5; corri 5.5 2.5; gira 180 0" "@attendi 0.5"
  via finto-cammina 5
  g "guarda finto Secondo -40.5 -60 -20.5 180"
}
singoli() { # corporatura: un ingresso di lato e di corsa, da tre blocchi, e l'uscita, visti da tre parti, due volte
  local b=$1 p n
  g "guarda pulisci" "guarda telaio $b 0.5 -60 0.5 180 FF00FF" "guarda finto Primo 7.5 -60 0.5 90" "guarda finto Secondo -40.5 -60 -20.5 180"
  for p in davanti trequarti dietro; do
    g "tp $u ${da[$p]}"
    for n in ${GIRI:-1 2}; do
      g "guarda finto Primo 7.5 -60 0.5 90" "guarda copione Primo corri 3.5 0.5; entra; attendi 30; esci" "@attendi 1"
      via "$b-$p-$n" 4.5
    done
  done
}
due() { # corporatura, mezzo passo fra i telai: due della stessa corporatura a cinque tick, e uno fermo in mezzo; poi due insieme
  local b=$1 h=$2 n a z s
  a=$(awk -v h="$h" 'BEGIN { print 0.5 + h }'); z=$(awk -v h="$h" 'BEGIN { print 0.5 - h }')
  g "guarda pulisci" "guarda telaio $b $a -60 0.5 180 FF00FF" "guarda telaio $b $z -60 0.5 180 0000FF" "guarda telaio $b 0.5 -60 0.5 180 FFFF00" "tp $u 0.5 -60 -7.5 0 0"
  for n in cinque-1 cinque-2 insieme-1; do
    s=4; case $n in cinque-*) s=5.403 ;; esac
    g "guarda finto Primo $(awk -v x="$a" 'BEGIN { print x + 7 }') -60 0.5 90" "guarda finto Secondo $(awk -v x="$z" -v s=$s 'BEGIN { print x - 3 - s }') -60 0.5 -90"
    g "guarda copione Primo corri $(awk -v x="$a" 'BEGIN { print x + 3 }') 0.5; entra; attendi 30; esci" "guarda copione Secondo corri $(awk -v x="$z" 'BEGIN { print x - 3 }') 0.5; entra; attendi 30; esci" "@attendi 1"
    via "due-$b-$n" 5
  done
}
propria() { # la tuta di chi guarda e quella di un altro che si aprono insieme, in terza persona: la mia, la sua, dove sta la sua
  local mia=$1 sua=$2 x=$3 n
  g "guarda pulisci" "guarda telaio $mia 0.5 -60 0.5 180 FF00FF" "guarda telaio $sua $x -60 -2 0 0000FF" "guarda finto Secondo -40.5 -60 -20.5 180" "$F5"
  for n in 1 2; do
    g "tp $u 0.5 -60 1.8 180 0" "guarda finto Primo $(awk -v x="$x" 'BEGIN { print x + 4.1 }') -60 -2 90" "guarda copione Primo quando $u 0; corri $(awk -v x="$x" 'BEGIN { print x + 3 }') -2; entra; attendi 40; esci" "@attendi 1" "guarda via"
    g "@filma propria-$mia-$sua-$n 4" "@attendi 0.3" "@click destro" "@attendi 3.8" "@tieni v 2" "@attendi 1"
  done
  g "$F5" "$F5"
}
nuoto() { # corporatura, parete: uno che entra nuotando, a tre blocchi, visto da fuori della vasca
  local b=$1 w=$2
  g "guarda pulisci" "tp $u 40.5 -60 -5.5 0 0" "fill 29 -60 -3 53 -55 4 minecraft:air" "fill 29 -60 -3 53 -55 4 minecraft:$w" "fill 30 -60 -2 52 -55 3 minecraft:air" "guarda telaio $b 40.5 -60 0.5 180 FF00FF" "fill 30 -60 -2 52 -56 3 minecraft:water"
  g "guarda finto Secondo -40.5 -60 -20.5 180" "guarda finto Primo 48.5 -58.7 0.5 90" "guarda copione Primo nuota 43.5 -58.7 0.5; entra; attendi 30; esci" "@attendi 2" "@scatto vasca-$b-$w"
  via "nuoto-$b-$w" 5
}
dopo() { # corporatura: entra e non si ferma; e uno che muore appena entrato
  local b=$1
  g "guarda pulisci" "guarda telaio $b 0.5 -60 0.5 180 FF00FF" "guarda finto Secondo -40.5 -60 -20.5 180" "guarda finto Primo 7.5 -60 0.5 90" "tp $u 6 -60 -5 50 0" "guarda copione Primo corri 3.5 0.5; entra; corri 0.5 -3.5; attendi 20; esci" "@attendi 1"
  via "dopo-$b-corre" 4
  g "guarda pulisci" "guarda telaio $b 0.5 -60 0.5 180 FF00FF" "guarda finto Primo 7.5 -60 0.5 90" "tp $u ${da[trequarti]}" "guarda copione Primo corri 3.5 0.5; entra; attendi 5; muori" "@attendi 1"
  via "dopo-$b-muore" 4
}
guasti() { # il codice di prima della 4e-1, a pezzi: qui i difetti si devono vedere, altrimenti non si vedrebbero nemmeno quelli nuovi
  local k n
  g "guarda pulisci" "guarda telaio oggi 0.5 -60 0.5 180 FF00FF" "guarda finto Secondo -40.5 -60 -20.5 180" "tp $u ${da[davanti]}"
  for k in annuncio slot tutti; do
    g "guarda guasto $k"
    for n in 1 2; do
      g "guarda finto Primo 7.5 -60 0.5 90" "guarda copione Primo corri 3.5 0.5; entra; attendi 30; esci" "@attendi 1"
      via "guasto-$k-$n" 4.5
    done
  done
  g "guarda guasto nessuno"
}
passo15() { # corporatura: il passo 15 della checklist, con i suoi posti: chi guarda di lato, a sei blocchi (otto per il pesante); lui arriva di corsa da davanti muovendo il mouse, clicca a due blocchi e mezzo, esce, rientra da fermo, muore
  local b=$1 z=$2 x=$3 n
  g "guarda pulisci" "guarda telaio $b 0.5 -60 $z 180 FF00FF" "guarda finto Secondo -40.5 -60 -20.5 180" "tp $u $x -60 $z 90 0"
  for n in 1 2 3; do
    g "guarda finto Primo 0.5 -60 $(awk -v z="$z" 'BEGIN { print z - 8 }') 0" "guarda copione Primo agita 35; corri 0.5 $(awk -v z="$z" 'BEGIN { print z - 2.5 }'); entra; attendi 30; esci" "@attendi 1"
    via "passo15-$b-corre-$n" 5
  done
  g "guarda finto Primo 0.5 -60 $(awk -v z="$z" 'BEGIN { print z - 2 }') 0" "guarda copione Primo attendi 5; entra; attendi 30; muori" "@attendi 1"
  via "passo15-$b-fermo-e-muore" 4.5
}
singhiozzo() { # il server si ferma attorno all'ingresso e poi manda piu' tick insieme, come una rete che va a singhiozzo: chi entra e poi corre via, e chi entra e sta fermo
  local n
  g "guarda finto Secondo -40.5 -60 -20.5 180" "tp $u 6 -60 -5 50 0"
  for n in corre-1 corre-2 corre-3 fermo-1 fermo-2; do
    g "guarda pulisci" "guarda telaio oggi 0.5 -60 0.5 180 FF00FF" "guarda finto Primo 7.5 -60 0.5 90"
    case $n in corre-*) g "guarda copione Primo corri 3.5 0.5; entra; corri 0.5 -3.5; attendi 30; esci" ;; *) g "guarda copione Primo corri 3.5 0.5; entra; attendi 40; esci" ;; esac
    g "@attendi 1" "@filma singhiozzo-$n 4.5" "@attendi 0.3" "guarda via" "@attendi 0.35" "@singhiozzo 0.6" "@attendi 3.4"
  done
}
barca() { # corporatura: uno che entra da una barca, a tre blocchi
  local b=$1
  g "guarda pulisci" "guarda telaio $b 0.5 -60 0.5 180 FF00FF" "guarda finto Secondo -40.5 -60 -20.5 180" "tp $u ${da[davanti]}" "guarda finto Primo 3.5 -60 0.5 90" "summon minecraft:boat 3.5 -60 0.5 {Rotation:[90f,0f]}" "@attendi 1"
  g "guarda copione Primo sali; attendi 25; entra; attendi 30; esci"
  via "barca-$b" 5
  g "kill @e[type=minecraft:boat]"
}
vestito() { # corporatura: chi entra ha un'armatura di diamante e uno scudo nell'altra mano, e la riprende uscendo
  local b=$1 p
  g "guarda pulisci" "guarda telaio $b 0.5 -60 0.5 180 FF00FF" "guarda finto Secondo -40.5 -60 -20.5 180" "guarda finto Primo 7.5 -60 0.5 90" "tp $u ${da[trequarti]}"
  for p in "head helmet" "chest chestplate" "legs leggings" "feet boots"; do g "item replace entity Primo armor.${p% *} with minecraft:diamond_${p#* }"; done
  g "item replace entity Primo weapon.offhand with minecraft:shield" "guarda copione Primo corri 3.5 0.5; entra; attendi 30; esci" "@attendi 1"
  via "vestito-$b" 5
  g "clear Primo"
}
conta() { # quanti cambi fra telaio e tuta hanno un fotogramma in mezzo: due finti che entrano ed escono di continuo, uno per corporatura, senza film. Lo conta conta.py dal registro
  g "guarda pulisci" "guarda telaio oggi 3.5 -60 0.5 180 FF00FF" "guarda telaio pesante -2.5 -60 0.5 180 0000FF" "tp $u 0.5 -60 -7.5 0 0" "guarda finto Primo 7.6 -60 0.5 90" "guarda finto Secondo -6.6 -60 0.5 -90"
  g "guarda copione Primo corri 6.5 0.5; entra; attendi 14; esci; attendi 6; corri 7.6 0.5 1.5; daccapo ${VOLTE:-140}" "guarda copione Secondo attendi 7; corri -5.5 0.5; entra; attendi 14; esci; attendi 6; corri -6.6 0.5 1.5; daccapo $((${VOLTE:-140} * 4 / 5))"
  g "@attendi 2" "guarda via" "@scatto conta" "@attendi $((${VOLTE:-140} * 145 / 100 + 4))"
}
mia() { # corporatura: entra chi guarda, visto da dietro in terza persona; una volta su tre scende da una barca
  local b=$1 n
  g "guarda pulisci" "guarda telaio $b 0.5 -60 0.5 180 FF00FF" "guarda finto Primo -40.5 -60 -20.5 180" "guarda finto Secondo -43.5 -60 -20.5 180" "$F5"
  for n in $(seq "${MIE:-6}"); do
    if [ $((n % 3)) = 0 ]; then g "tp $u 0.5 -60 3.5 180 0" "summon minecraft:boat 0.5 -60 3.5 {Rotation:[180f,0f]}" "ride $u mount @e[type=minecraft:boat,limit=1]" "@attendi 0.8"
    else g "tp $u 0.5 -60 1.8 180 0" "@attendi 0.8"; fi
    g "@click destro" "@attendi 1.2" "@tieni v 2" "@attendi 0.4"
    [ $((n % 3)) = 0 ] && g "kill @e[type=minecraft:boat]"
  done
  g "$F5" "$F5"
}
striscia() { # un ingresso nel pesante, di lato e di corsa, visto di tre quarti
  g "guarda pulisci" "guarda telaio pesante 0.5 -60 0.5 180 FF00FF" "guarda finto Primo 7.5 -60 0.5 90" "guarda finto Secondo -40.5 -60 -20.5 180" "tp $u ${da[trequarti]}"
  g "guarda copione Primo corri 3.5 0.5; entra; attendi 30; esci" "@attendi 1"
  via pesante-trequarti-1 4.5
}
for k in "$@"; do
  case $k in
    mia) mia oggi; mia pesante ;;
    striscia) striscia ;;
    finto) finto ;;
    singoli-oggi) singoli oggi ;;
    singoli-pesante) singoli pesante ;;
    due-oggi) due oggi 4 ;;
    due-pesante) due pesante 4.5 ;;
    propria) propria oggi oggi 4.5; propria pesante pesante 6; propria oggi pesante 5 ;;
    nuoto) nuoto oggi barrier; nuoto pesante barrier ;;
    dopo) dopo oggi; dopo pesante ;;
    guasti) guasti ;;
    singhiozzo) singhiozzo ;;
    barca) barca oggi; barca pesante ;;
    conta) conta ;;
    vestito) vestito oggi; vestito pesante ;;
    passo15) passo15 oggi 40.5 6.5; passo15 pesante 60.5 8.5 ;;
    *) echo "gruppo sconosciuto $k" >&2; exit 2 ;;
  esac
done
g "guarda pulisci" "tp $u 0.5 -60 -5.5 0 15" "$F1" "@attendi 2"
export EXO_ACCEPT_EULA=true EXO_SHOT_USER=$u EXO_SHOT_MAIN_HAND=right EXO_SHOT_PLAIN_VIEW=true EXO_SHOT_SETTLE=2
if [ "${SOLO_PASSI:-}" = 1 ]; then printf '%s\n' "${steps[@]}"; EXO_SHOT_STEPS_ONLY=true bash "$out/client_shot.sh" "$v" "$out" "${steps[@]}"; exit; fi
bash "$out/client_shot.sh" "$v" "$out" "${steps[@]}"
code=$?
cp "$C/versions/$v/run-shot-client/guarda.log" "$out/guarda.log" 2>/dev/null
grep -h 'GUARDA tick' "$out/gradle-server.log" > "$out/guarda-server.txt" 2>/dev/null
exit $code
