#!/usr/bin/env bash
# uso: scatti-riferimento.sh <cartella di corse-finali.sh> <checkout in cui scrivere>: prende i trentadue scatti di
# riferimento della stazione (1.20.1-forge e 1.21.1-neoforge), li pulisce dei metadati, controlla che i pixel siano
# quelli della corsa e che nel PNG non resti testo o data. Non committa nulla.
set -euo pipefail
F=$(cd "$1" && pwd) C=$(cd "$2" && pwd)
# <cartella di arrivo>:<corsa>:<scatti>
righe=(
  "m4a:m4a:stazione-aperta scelta-torso smontato rinforzato"
  "m4a:colori:stazione-colori-suoi"
  "m4b:m4a:risposta risposta-lucchetto"
  "m4b:m4b:rotto riparato tutto tinta-prova dipinto preset-salvato dipinto-nel-mondo"
  "m4p2:m4p2:anteprima-0 anteprima-90"
)
fatti=0 guai=0
for v in 1.20.1-forge 1.21.1-neoforge; do
  for r in "${righe[@]}"; do
    IFS=: read -r a s nomi <<<"$r"
    in="$C/docs/test-in-gioco/$a-screenshot"; da="$F/$s-$v"
    grep -qE " $s $v esce 0, " "$F/diario.txt" || { echo "KO $s $v: nessuna corsa riuscita"; guai=1; continue; }
    for n in $nomi; do
      b="$in/$v-$n.png"
      [ -f "$da/$n.png" ] || { echo "KO manca $da/$n.png"; guai=1; continue; }
      convert "$da/$n.png" -strip -define png:exclude-chunks=date,time "$b"
      d=$(compare -metric AE "$da/$n.png" "$b" null: 2>&1 || true)
      [ "${d%% *}" = 0 ] || { echo "KO $b: $d pixel diversi dalla corsa"; guai=1; }
      python3 -I - "$b" <<'PY' || guai=1
import struct, sys
b = open(sys.argv[1], 'rb').read(); i = 8; k = []
while i < len(b):
    n, t = struct.unpack('>I4s', b[i:i + 8]); k.append(t.decode()); i += 12 + n
male = [t for t in k if t in ('tEXt', 'zTXt', 'iTXt', 'tIME', 'eXIf')]
if male:
    print('KO', sys.argv[1], 'ha ancora', male); sys.exit(1)
PY
      fatti=$((fatti + 1))
    done
  done
done
echo "$fatti scatti scritti (attesi 32)"
[ "$guai" = 0 ] && [ "$fatti" = 32 ] && echo "OK scatti" || { echo "FAIL scatti"; exit 1; }
