#!/usr/bin/env bash
# uso: fai-finale-pacchetti.sh <base (main)> <head>: i pacchetti per i lettori dell'ultima revisione, in onda/. Ogni file
# cambiato deve stare in almeno un pacchetto: quelli che restano fuori si stampano alla fine.
set -euo pipefail
W="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd /home/user/exosuits
B=$(git rev-parse "$1") H=$(git rev-parse "$2")
J=src/main/java/com/toxineren/exoframes T=src/test/java/com/toxineren/exoframes
visti=$(mktemp)
fa() { # nome, poi i percorsi
  local f="$W/onda/$1.diff"; shift
  { echo "# $B..$H"; git log --format='%h %s' "$B..$H" -- "$@"; echo; git diff --stat "$B" "$H" -- "$@"; echo; git diff -U10 "$B" "$H" -- "$@"; } > "$f"
  git diff --name-only "$B" "$H" -- "$@" >> "$visti"
  echo "$(wc -c < "$f") byte, $(git diff --name-only "$B" "$H" -- "$@" | wc -l) file: $f"
}
fa server "$J/core" "$T/core" "$J/station" "$T/station" "$J/frame" "$J/config" "$T/config" "$J/gametest/PaintGameTests.java" "$J/gametest/GameTestKit.java" "$J/gametest/StationGameTests.java" "$J/gametest/RepairGameTests.java" "$J/gametest/StationMenuGameTests.java" "$T/configfile" "$J/compat/Ids.java" "$J/compat/GameTests.java" "$J/compat/impl/GameTestsImpl.java" ':(glob)**/StationViewCodec*.java' src/main/resources/assets/redstone_exoframes/lang docs/compat.md
fa preset "$J/compat" "$T/compat" "$J/gametest/PresetGameTests.java" "$J/station/StationPaint.java" "$J/RedstoneExoframes.java" tools/log_allowlist.txt docs/compat.md
fa schermata "$J/client" "$T/client" "$T/art" "$J/station/StationTexts.java" "$J/content" src/main/resources/assets docs/compat.md ':(exclude)*.png'
fa strumenti tools ':(exclude)*.png'
echo "fuori dai pacchetti:"; git diff --name-only "$B" "$H" -- . ':(exclude)docs' ':(exclude)graphify-out' | grep -vxFf "$visti" || echo "  nulla"
rm -f "$visti"
