#!/usr/bin/env bash
# Controllo della grafica generata (dalla radice del repository): bash tools/check_art.sh
# Esegue le prove negative dei controlli (tools/art/selftest.py), poi cerca in tools/ e nelle tre cartelle delle
# risorse i nomi che li' non devono stare, di terzi, di persone, di modelli e fornitori di IA (tools/art/names.py, prima
# la sua prova e poi la ricerca; design exoframe pesante §14.6). Poi rigenera geometria, atlante, maschera luminosa e
# animazioni in una cartella temporanea e li confronta con i file committati in
# src/main/resources/assets/redstone_exoframes: byte per byte i JSON; per le PNG (atlante e maschera) blocchi, IHDR e
# pixel decompressi (tools/art/compare_png.py), perche' i byte compressi dipendono dalla build di zlib. Poi rigenera
# allo stesso modo il segnaposto del telaio pesante (tools/art/heavy_placeholder.py, design exoframe pesante §4.5:
# geometria, atlante e maschera luminosa) e lo confronta come i file di build.py. Poi genera la grafica vera dello
# stesso telaio (tools/art/heavy.py), che non e' ancora nel gioco, ne mostra le impronte e vuole quelle della grafica
# approvata, scritte accanto al comando (design exoframe pesante §14.6). Poi rigenera allo stesso modo la
# stazione di manutenzione nella direzione scelta dal proprietario (tools/art/station.py
# --direction officina: i modelli delle due meta', le texture e l'icona) e la confronta con i file committati, JSON
# byte per byte e PNG con compare_png.py; ogni modello o texture della stazione committato deve essere uno di quelli
# generati. Poi rigenera allo stesso modo le tre texture dell'interfaccia nello stile A (tools/art/gui.py --kit: la
# schermata della stazione, i disegni dell'HUD e la vignetta del casco, parte 4d) e l'icona del kit di riparazione, e
# le confronta con quelle committate con compare_png.py; ogni texture di textures/gui committata deve essere una di
# quelle generate; e rigenera la mappa dei loro disegni con i rettangoli che lo sfondo cuoce (tools/art/gui_map.json,
# per GuiMapTest, fuori dalle risorse e quindi dai jar) e la confronta byte per byte con quella committata. Infine
# rigenera le texture placeholder (tools/gen_placeholders.py --out) e confronta ognuna con quella committata sotto
# src/main.
# Servono python3 e numpy (tools/art/requirements.txt).
set -eu

cd "$(dirname "$0")/.."

assets=src/main/resources/assets/redstone_exoframes
files=(geo/exoframe.geo.json textures/entity/exoframe.png textures/entity/exoframe_glowmask.png
       animations/exoframe.animation.json)

tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT

# prove negative dei controlli del generatore (lavorano in memoria, non scrivono nel repository)
if ! python3 tools/art/selftest.py >"$tmp/selftest.log" 2>&1; then
    cat "$tmp/selftest.log" >&2
    echo "FAIL: tools/art/selftest.py: un difetto iniettato non e' stato segnalato" >&2
    exit 1
fi

# nessun nome dell'elenco di tools/art/names.py nei generatori, negli altri strumenti e nelle risorse (design exoframe
# pesante §14.6). Lo cerca uno script e non un grep perche' i registri della CI sono pubblici: stampa solo file e riga,
# mai il testo; e una cartella che manca, o un file che non si legge, non passano per puliti
if ! python3 -I tools/art/names.py --selftest || ! python3 -I tools/art/names.py \
        tools src/main/resources src/main/resources-mc1.20.1 src/main/resources-mc1.21.1; then
    echo "FAIL: un nome dell'elenco (file e riga sopra), o il controllo non ha potuto leggere" >&2; exit 1
fi

if ! python3 tools/art/build.py --out "$tmp" >"$tmp/build.log" 2>&1; then
    cat "$tmp/build.log" >&2
    echo "FAIL: tools/art/build.py non e' riuscito" >&2
    exit 1
fi

fail=0
for f in "${files[@]}"; do
    if [ ! -f "$assets/$f" ]; then
        echo "FAIL: manca $assets/$f (rigenerare con python3 tools/art/build.py)" >&2
        fail=1
    elif [ "${f##*.}" = png ]; then
        # PNG: blocchi, IHDR e pixel decompressi, non i byte compressi (dipendono dalla build di zlib)
        if ! python3 tools/art/compare_png.py "$tmp/$f" "$assets/$f"; then
            echo "FAIL: $assets/$f diverso da quello generato (rigenerare con python3 tools/art/build.py)" >&2
            fail=1
        fi
    elif ! cmp -s "$tmp/$f" "$assets/$f"; then
        echo "FAIL: $assets/$f diverso da quello generato (rigenerare con python3 tools/art/build.py)" >&2
        fail=1
    fi
done

# segnaposto del telaio pesante (design exoframe pesante §4.5), fino alla sua grafica: tools/art/heavy_placeholder.py
# scrive gli stessi percorsi relativi agli asset del mod, in una sottocartella sua, e i tre file si confrontano come
# quelli di build.py
heavy_files=(geo/exoframe_heavy.geo.json textures/entity/exoframe_heavy.png textures/entity/exoframe_heavy_glowmask.png)
heavy_regen="python3 -I tools/art/heavy_placeholder.py"
if ! python3 -I tools/art/heavy_placeholder.py --out "$tmp/heavy" >"$tmp/heavy.log" 2>&1; then
    cat "$tmp/heavy.log" >&2
    echo "FAIL: tools/art/heavy_placeholder.py non e' riuscito" >&2
    exit 1
fi
for f in "${heavy_files[@]}"; do
    if [ ! -f "$assets/$f" ]; then
        echo "FAIL: manca $assets/$f (rigenerare con $heavy_regen)" >&2
        fail=1
    elif [ "${f##*.}" = png ]; then
        if ! python3 tools/art/compare_png.py "$tmp/heavy/$f" "$assets/$f"; then
            echo "FAIL: $assets/$f diverso da quello generato (rigenerare con $heavy_regen)" >&2
            fail=1
        fi
    elif ! cmp -s "$tmp/heavy/$f" "$assets/$f"; then
        echo "FAIL: $assets/$f diverso da quello generato (rigenerare con $heavy_regen)" >&2
        fail=1
    fi
done

# grafica vera del telaio pesante (tools/art/heavy.py), non ancora nel gioco: le impronte dei pixel e delle ossa sono
# quelle della grafica approvata. Se non tornano si cerca la causa, non si riscrivono (design exoframe pesante §14.3).
# Si mostrano sempre, non solo quando sono sbagliate, perche' anche il registro della CI dica che cosa e' uscito li'
heavy_prints='atlante 3f9fa27f174102e5
maschera 6de9c9050a11c682
ossa 084f9a230016c2fd'
if ! printed=$(python3 -I tools/art/heavy.py --out "$tmp/heavy-art"); then
    echo "FAIL: tools/art/heavy.py non e' riuscito" >&2
    exit 1
fi
echo "$printed"
if [ "$printed" != "$heavy_prints" ]; then
    echo "FAIL: tools/art/heavy.py non da' la grafica approvata: le impronte sono quelle sopra, invece di" >&2
    echo "$heavy_prints" >&2
    fail=1
fi

# stazione di manutenzione (parte 4d): la direzione A, Officina, scelta dal proprietario il 27 novembre 2026;
# tools/art/station.py scrive gli stessi percorsi relativi agli asset del mod, in una sottocartella sua
station_direction=officina
station_regen="python3 tools/art/station.py --direction $station_direction --out $assets"
if ! python3 tools/art/station.py --direction "$station_direction" --out "$tmp/station" >"$tmp/station.log" 2>&1; then
    cat "$tmp/station.log" >&2
    echo "FAIL: tools/art/station.py non e' riuscito" >&2
    exit 1
fi
count=0
while IFS= read -r -d '' g; do
    rel=${g#"$tmp/station/"}
    count=$((count + 1))
    if [ ! -f "$assets/$rel" ]; then
        echo "FAIL: manca $assets/$rel (rigenerare con $station_regen)" >&2
        fail=1
    elif [ "${rel##*.}" = png ]; then
        if ! python3 tools/art/compare_png.py "$g" "$assets/$rel"; then
            echo "FAIL: $assets/$rel diverso da quello generato (rigenerare con $station_regen)" >&2
            fail=1
        fi
    elif ! cmp -s "$g" "$assets/$rel"; then
        echo "FAIL: $assets/$rel diverso da quello generato (rigenerare con $station_regen)" >&2
        fail=1
    fi
done < <(find "$tmp/station" -type f -print0)
if [ "$count" -eq 0 ]; then
    echo "FAIL: tools/art/station.py non ha scritto nessun file" >&2
    fail=1
fi
# il generatore e' l'unico a scrivere modelli, texture e icona della stazione: nessun file della stazione fuori da
# quelli che ha scritto (il blockstate e il modello dell'oggetto, scritti a mano, stanno in altre cartelle)
for g in "$assets"/models/block/station*.json "$assets"/textures/block/station*.png \
        "$assets"/textures/item/station*.png; do
    [ -e "$g" ] || continue
    if [ ! -f "$tmp/station/${g#"$assets/"}" ]; then
        echo "FAIL: $g non viene da tools/art/station.py (la direzione $station_direction non lo scrive): va tolto" >&2
        fail=1
    fi
done

# schermata della stazione, disegni dell'HUD e vignetta del casco (parte 4d), nello stile A approvato dal proprietario
# il 27 novembre 2026, e l'icona del kit di riparazione (textures/item/repair_kit.png, design M4 §5.8), che con --kit
# il generatore scrive e qui si confronta come le altre: tools/art/gui.py scrive gli stessi percorsi relativi agli
# asset del mod, in una sottocartella sua
gui_map=tools/art/gui_map.json
gui_regen="python3 tools/art/gui.py --out $assets --kit --map-json $gui_map"
if ! python3 tools/art/gui.py --out "$tmp/gui" --kit --map-json "$tmp/gui_map.json" >"$tmp/gui.log" 2>&1; then
    cat "$tmp/gui.log" >&2
    echo "FAIL: tools/art/gui.py non e' riuscito" >&2
    exit 1
fi
count=0
while IFS= read -r -d '' g; do
    rel=${g#"$tmp/gui/"}
    count=$((count + 1))
    if [ ! -f "$assets/$rel" ]; then
        echo "FAIL: manca $assets/$rel (rigenerare con $gui_regen)" >&2
        fail=1
    elif ! python3 tools/art/compare_png.py "$g" "$assets/$rel"; then
        echo "FAIL: $assets/$rel diverso da quello generato (rigenerare con $gui_regen)" >&2
        fail=1
    fi
done < <(find "$tmp/gui" -type f -print0)
if [ "$count" -eq 0 ]; then
    echo "FAIL: tools/art/gui.py non ha scritto nessun file" >&2
    fail=1
fi
# il generatore e' l'unico a scrivere le texture dell'interfaccia: in textures/gui nessun file fuori da quelli che
# ha scritto
for g in "$assets"/textures/gui/*; do
    [ -e "$g" ] || continue
    if [ ! -f "$tmp/gui/${g#"$assets/"}" ]; then
        echo "FAIL: $g non viene da tools/art/gui.py: va tolto" >&2
        fail=1
    fi
done
# la mappa per i test, byte per byte come gli altri JSON generati
if [ ! -f "$gui_map" ]; then
    echo "FAIL: manca $gui_map (rigenerare con $gui_regen)" >&2
    fail=1
elif ! cmp -s "$tmp/gui_map.json" "$gui_map"; then
    echo "FAIL: $gui_map diverso da quello generato (rigenerare con $gui_regen)" >&2
    fail=1
fi

# texture placeholder (oggetti, facce del blocco caricatore, icona del mod, layer armatura trasparenti di 1.20.1):
# stessi percorsi relativi a src/main
if ! python3 -I tools/gen_placeholders.py --out "$tmp/placeholders" >"$tmp/placeholders.log" 2>&1; then
    cat "$tmp/placeholders.log" >&2
    echo "FAIL: tools/gen_placeholders.py non e' riuscito" >&2
    exit 1
fi
count=0
while IFS= read -r -d '' g; do
    rel=${g#"$tmp/placeholders/"}
    count=$((count + 1))
    if [ ! -f "src/main/$rel" ]; then
        echo "FAIL: manca src/main/$rel (rigenerare con python3 -I tools/gen_placeholders.py)" >&2
        fail=1
    elif ! python3 tools/art/compare_png.py "$g" "src/main/$rel"; then
        echo "FAIL: src/main/$rel diverso da quello generato (python3 -I tools/gen_placeholders.py)" >&2
        fail=1
    fi
done < <(find "$tmp/placeholders" -type f -name '*.png' -print0)
if [ "$count" -eq 0 ]; then
    echo "FAIL: tools/gen_placeholders.py --out non ha scritto nessuna texture" >&2
    fail=1
fi
[ "$fail" -eq 0 ] || exit 1
echo "OK art"
