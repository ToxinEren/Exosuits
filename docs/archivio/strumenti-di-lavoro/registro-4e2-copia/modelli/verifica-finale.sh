#!/usr/bin/env bash
# uso: verifica.sh <checkout> <cartella dei log> <JUnit attesi> <in mondo attesi>: la verifica di chi coordina sulla testa
# di un checkout, tutta in un log. Lavoro pesante: si lancia con posto.sh. Uscita 1 se qualcosa non e' a posto.
set -uo pipefail
cd "$1" || exit 9
O=$2 J=$3 M=$4; mkdir -p "$O"
export EXO_ACCEPT_EULA=true
ko=0
echo "HEAD $(git rev-parse HEAD), $(date -u '+%F %H:%M:%S') UTC; albero: $(git status --short | wc -l) file cambiati"
V="1.20.1-forge 1.20.1-fabric 1.21.1-fabric 1.21.1-neoforge"
T=""; for v in $V; do T="$T :$v:build :$v:collectJar"; done
t=$SECONDS; ./gradlew --console=plain $T >"$O/build.log" 2>&1; e=$?; echo "build e collectJar escono $e in $((SECONDS - t)) s"; [ $e = 0 ] || ko=1
for v in $V; do python3 -I - "$v" "$J" <<'PY' || ko=1
import glob, sys, xml.etree.ElementTree as ET
v = sys.argv[1]; t = f = 0
for p in glob.glob(f"versions/{v}/build/test-results/test/*.xml"):
    r = ET.parse(p).getroot(); t += int(r.get("tests", 0)); f += sum(int(r.get(k, 0)) for k in ("failures", "errors", "skipped"))
print(f"JUnit {v}: {t} test, {f} falliti, in errore o saltati"); sys.exit(f != 0 or t != int(sys.argv[2]))
PY
done
while read -r c; do
    t=$SECONDS; out=$($c 2>&1); e=$?
    echo "$c -> esce $e in $((SECONDS - t)) s | $(echo "$out" | tail -1)"; [ $e = 0 ] || ko=1
done <<'L'
bash tools/check_sources.sh
bash tools/check_jars.sh
bash tools/check_data.sh
bash tools/check_art.sh
bash tools/client/arm_measure.sh --selftest
bash tools/client/client_shot.sh --selftest
bash tools/client/measure_lib.sh --selftest
python3 -I tools/client/suit_reference.py --selftest
python3 -I tools/client/film.py --selftest
L
t=$SECONDS; bash tools/run_gametests.sh >"$O/gametest.log" 2>&1; e=$?; echo "run_gametests esce $e in $((SECONDS - t)) s"; [ $e = 0 ] || ko=1
grep -E '^(OK|KO)' "$O/gametest.log"
[ "$(grep -cE "^OK .*$M test obbligatori passati, nessun avviso fuori elenco" "$O/gametest.log")" = 4 ] || ko=1
echo "log_allowlist rispetto a main: $(git diff --stat origin/main..HEAD -- tools/log_allowlist.txt | wc -l) righe"
echo "mixin cambiati rispetto a main:"; git diff --name-only origin/main..HEAD -- '*mixin*' '*.mixins.json'
sha256sum versions/*/build/libs/*mc1.2*.jar | grep -v sources | awk '{print substr($1,1,16), $2}'
echo "albero alla fine: $(git status --short | wc -l) file cambiati; $(date -u '+%H:%M:%S') UTC"
[ "$ko" = 0 ] && echo "VERIFICA A POSTO" || echo "VERIFICA NON A POSTO"
exit "$ko"
