#!/usr/bin/env bash
# uso: testa-finale.sh <sha su cui la verifica finale e' verde>: alla testa del ramo i controlli leggeri, e la prova che
# dopo quella verifica sono cambiati solo testi, scatti, grafo e le sequenze del client (che girano fuori dalla build)
set -uo pipefail
cd /home/user/exosuits; mkdir -p @BLOCCO@/verifica
V=$(git rev-parse "$1") ko=0
passo() { if "$@" > @BLOCCO@/verifica/ultimo.txt 2>&1; then echo "OK $*"; else echo "KO $*"; tail -5 @BLOCCO@/verifica/ultimo.txt; ko=1; fi; }
echo "HEAD $(git rev-parse HEAD), verifica finale su ${V:0:7}, $(date -u '+%F %H:%M:%S') UTC"
[ -z "$(git status --porcelain)" ] && echo "OK albero pulito" || { echo "KO albero sporco"; ko=1; }
[ "$(git rev-parse HEAD)" = "$(git ls-remote origin "refs/heads/$(git branch --show-current)" | cut -f1)" ] && echo "OK il server ha la stessa testa" || { echo "KO server diverso"; ko=1; }
altri=$(git diff --name-only "$V" HEAD -- . ':(exclude)docs' ':(exclude)README.md' ':(exclude)graphify-out' ':(exclude)tools/client')
[ -z "$altri" ] && echo "OK fuori da docs, README, grafo e tools/client nulla e' cambiato" || { echo "KO cambiati anche:"; echo "$altri"; ko=1; }
echo "in tools/client: $(git diff --stat "$V" HEAD -- tools/client | tail -1)"
passo bash tools/check_sources.sh; passo bash tools/check_data.sh; passo bash tools/check_jars.sh
passo nice -n 19 bash tools/check_art.sh
passo python3 -I tools/art/names.py --selftest; passo python3 -I tools/client/suit_reference.py --selftest; passo python3 -I tools/client/film.py --selftest
passo bash tools/client/client_shot.sh --selftest; passo bash tools/client/measure_lib.sh --selftest; passo bash tools/client/arm_measure.sh --selftest
for s in tools/client/*.sh; do bash -n "$s" || { echo "KO sintassi $s"; ko=1; }; done
passo git diff --check "$(git merge-base origin/main HEAD)" HEAD
n=$(git log --format=%H origin/main..HEAD | while read -r c; do git cat-file commit "$c" | grep -q 'BEGIN SSH SIGNATURE' || echo "$c"; done | wc -l)
[ "$n" = 0 ] && echo "OK tutti i commit firmati ($(git rev-list --count origin/main..HEAD))" || { echo "KO $n commit senza firma"; ko=1; }
git merge-base --is-ancestor origin/main HEAD && echo "OK avanti veloce possibile da ${main:=$(git rev-parse --short origin/main)}" || { echo "KO main non e' un antenato"; ko=1; }
[ "$ko" = 0 ] && echo "TUTTO A POSTO" || echo "QUALCOSA NON VA"
exit "$ko"
