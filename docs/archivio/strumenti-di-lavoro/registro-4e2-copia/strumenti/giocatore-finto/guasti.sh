#!/usr/bin/env bash
# uso: guasti.sh <variante> <guasto[+guasto]>...   Da lanciare dietro posto.sh. Ogni guasto sul codice nuovo, i test in mondo, e poi via.
S=@BLOCCO@; T=$S/m4e2/t9; R=$T/rosso; N=$S/m4e2/cloni/pacco; v=$1; shift
export EXO_ACCEPT_EULA=true
for g in "$@"; do
  rm -rf "$R/src"; cp -a "$N/src" "$R/src"
  python3 -I $T/guasto.py "$R" ${g//+/ } || exit 2
  (cd "$R" && bash tools/run_gametests.sh "$v") > "$T/uscite/guasto-$g-$v.txt" 2>&1; echo "== $g: uscita $?"
  grep -E "failed!|was sent|expected|GameTestAssert|required tests" "$T/uscite/guasto-$g-$v.txt" | cut -c1-600 | sort -u | head -12
done
rm -rf "$R/src"; cp -a "$N/src" "$R/src"
