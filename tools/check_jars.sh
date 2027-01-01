#!/usr/bin/env bash
# Controlli sui jar finali (dalla radice del repository): bash tools/check_jars.sh
set -eu

cd "$(dirname "$0")/.."

fail=0
err() { echo "FAIL: $1: $2" >&2; fail=1; }

command -v python3 >/dev/null 2>&1 || { echo "FAIL: python3 non trovato: serve per leggere i metadati e per il controllo di privacy" >&2; exit 1; }
# tomllib (per leggere neoforge.mods.toml) c'e' da Python 3.11: con uno piu' vecchio il controllo (e2) del jar NeoForge
# fallirebbe con un messaggio che non dice la causa.
if ! python3 -c 'import sys; sys.exit(0 if sys.version_info >= (3, 11) else 1)'; then
    pyver=$(python3 -c 'import platform; print(platform.python_version())')
    echo "FAIL: python3 $pyver troppo vecchio: serve Python 3.11 o piu' recente (tomllib)" >&2
    exit 1
fi

shopt -s nullglob
dir=${1:-build/libs/all}
jars=("$dir"/*.jar)

# L'insieme dei jar deve essere esattamente quello atteso.
expected=(
    redstone-exoframes-fabric-0.1.0+mc1.20.1.jar
    redstone-exoframes-fabric-0.1.0+mc1.21.1.jar
    redstone-exoframes-forge-0.1.0+mc1.20.1.jar
    redstone-exoframes-neoforge-0.1.0+mc1.21.1.jar
)
for e in "${expected[@]}"; do
    [ -f "$dir/$e" ] || err "$e" "jar atteso mancante in $dir"
done
for jar in "${jars[@]}"; do
    n=$(basename "$jar")
    found=0
    for e in "${expected[@]}"; do [ "$n" = "$e" ] && found=1; done
    [ "$found" -eq 1 ] || err "$n" "jar inatteso in $dir"
done
[ "$fail" -eq 0 ] || exit 1

for jar in "${jars[@]}"; do
    name=$(basename "$jar")
    case "$name" in
        *-fabric-*) loader=fabric ;;
        *-neoforge-*) loader=neoforge ;;
        *-forge-*) loader=forge ;;
        *) err "$name" "loader non riconoscibile dal nome"; continue ;;
    esac
    case "$name" in
        *+mc1.20.1.jar) mc=1.20.1; pack=15 ;;
        *+mc1.21.1.jar) mc=1.21.1; pack=34 ;;
        *) err "$name" "versione Minecraft non riconoscibile dal nome"; continue ;;
    esac

    listing=$(unzip -Z1 "$jar")

    # (a) un solo file di metadati, quello del loader del nome.
    case "$loader" in
        fabric) meta=fabric.mod.json ;;
        forge) meta=META-INF/mods.toml ;;
        neoforge) meta=META-INF/neoforge.mods.toml ;;
    esac
    for f in fabric.mod.json META-INF/mods.toml META-INF/neoforge.mods.toml; do
        if [ "$f" = "$meta" ]; then
            echo "$listing" | grep -qx "$f" || err "$name" "manca $f"
        else
            ! echo "$listing" | grep -qx "$f" || err "$name" "file di metadati estraneo $f"
        fi
    done

    # (b) pack_format.
    if ! unzip -p "$jar" pack.mcmeta 2>/dev/null | tr -d '[:space:]' | grep -q "\"pack_format\":$pack[,}]"; then
        err "$name" "pack_format diverso da $pack"
    fi

    # (c) intervallo Minecraft.
    case "$loader-$mc" in
        fabric-1.20.1) want='"minecraft": ">=1.20.1 <1.21"' ;;
        fabric-1.21.1) want='"minecraft": ">=1.21 <1.22"' ;;
        forge-1.20.1) want='versionRange="[1.20.1,1.21)"' ;;
        neoforge-1.21.1) want='versionRange="[1.21.1,1.22)"' ;;
        *) err "$name" "combinazione loader/mc inattesa $loader-$mc"; continue ;;
    esac
    if ! unzip -p "$jar" "$meta" 2>/dev/null | grep -qF "$want"; then
        err "$name" "intervallo Minecraft atteso $want assente in $meta"
    fi

    # (d) classe principale.
    echo "$listing" | grep -qx 'com/toxineren/exoframes/RedstoneExoframes.class' \
        || err "$name" "manca com/toxineren/exoframes/RedstoneExoframes.class"

    # (d2) le classi d'ingresso dichiarate nei metadati sono nel jar (anche l'entrypoint client di Fabric,
    #      che un avvio del server dedicato non carica mai).
    case "$loader" in
        fabric)
            entries=$(unzip -p "$jar" fabric.mod.json | python3 -c 'import json, sys
for value in json.load(sys.stdin).get("entrypoints", {}).values():
    for item in (value if isinstance(value, list) else [value]):
        print(item if isinstance(item, str) else item.get("value", ""))' 2>/dev/null) \
                || { err "$name" "fabric.mod.json assente o non leggibile"; entries=""; } ;;
        forge) entries=com.toxineren.exoframes.platform.RedstoneExoframesForge ;;
        neoforge) entries=com.toxineren.exoframes.platform.RedstoneExoframesNeoForge ;;
    esac
    [ -n "$entries" ] || err "$name" "nessuna classe d'ingresso dichiarata"
    for cls in $entries; do
        echo "$listing" | grep -qx "$(echo "$cls" | tr . /).class" \
            || err "$name" "classe d'ingresso $cls dichiarata nei metadati ma assente dal jar"
    done

    # (e) nessun refmap: con questa Loom il processore di annotazioni dei mixin e' spento e remapJar riscrive i nomi
    #     direttamente nelle annotazioni dei mixin (vedi (e2)), quindi nessun loader ne richiede uno.
    refmaps=$(echo "$listing" | grep -E '\.refmap\.json$' || true)
    [ -z "$refmaps" ] || err "$name" "refmap presente: $refmaps"

    # (e2) mixin: la configurazione e' alla radice, e' quella della versione (compatibilityLevel), richiesta, con
    #      defaultRequire 1, senza refmap; la sezione mixins (comune ai due lati) elenca esattamente, in qualunque
    #      ordine, la grandezza reale della versione del jar (PlayerSize120Mixin o PlayerSize121Mixin), PlayerSuitMixin
    #      (usura e acqua, design par. 12.2; il colpo della lama idraulica, design moduli §11: Player.attack e la sua
    #      chiamata a setLastHurtMob) e, solo su 1.20.1, il raggio del pennello (BrushReach120Mixin, design exoframe
    #      pesante §14.15); la classe della grandezza dell'altra versione e, su 1.21.1, quella del pennello non
    #      sono nel jar (le esclude build.gradle.kts); la sezione server e' vuota, la sezione client elenca esattamente
    #      le sei classi ammesse (CLIENT qui sotto, in qualunque ordine), l'ultima la telecamera della versione del jar
    #      (CameraDistance120Mixin o CameraDistance121Mixin), e quella dell'altra versione non e' nel jar (la esclude
    #      build.gradle.kts anche lei); ogni classe elencata e' nel jar con i nomi nello spazio del loader
    #      (intermediary su Fabric, SRG su Forge, Mojang su NeoForge), riconosciuti dai nomi Mojang dei bersagli; la
    #      grandezza, il culling, PlayerSuitMixin, lo scatto, la visuale (AbstractClientPlayerFovMixin), la telecamera
    #      (Camera.setup e la sua chiamata a getMaxZoom) e il pennello (BrushItem.calculateHitResult e la sua chiamata a
    #      ProjectileUtil.getHitResultOnViewVector) portano esattamente i nomi attesi dei loro bersagli per loader
    #      e versione, e cosi' il braccio in prima persona (PlayerRendererMixin) quelli dei suoi due bersagli,
    #      renderHand e PlayerModel.setupAnim; quello del culling porta anche i nomi dei due campi con cui il gioco
    #      distende chi nuota, LivingEntity.swimAmount e swimAmountO (design M4 §23.8), i soli del gioco che un mixin
    #      tocca: con un nome sbagliato il client di produzione si fermerebbe all'avvio, e quello di sviluppo, che gira
    #      con i nomi Mojang, no; i metadati del loader la dichiarano (fabric.mod.json "mixins", MixinConfigs nel
    #      manifest su Forge, [[mixins]] in neoforge.mods.toml).
    mixins=redstone_exoframes.mixins.json
    case "$mc" in
        1.20.1) level=JAVA_17; size_mixin=PlayerSize120Mixin; other_size_mixin=PlayerSize121Mixin
            camera_mixin=client.CameraDistance120Mixin; other_camera_mixin=client.CameraDistance121Mixin ;;
        *) level=JAVA_21; size_mixin=PlayerSize121Mixin; other_size_mixin=PlayerSize120Mixin
            camera_mixin=client.CameraDistance121Mixin; other_camera_mixin=client.CameraDistance120Mixin ;;
    esac
    case "$loader" in
        fabric) names=intermediary ;;
        forge) names=srg ;;
        neoforge) names=mojang ;;
    esac
    if ! echo "$listing" | grep -qx "$mixins"; then
        err "$name" "manca $mixins alla radice"
    else
        problems=$(python3 - "$jar" "$mixins" "$level" "$names" "$size_mixin" "$other_size_mixin" \
            "$camera_mixin" "$other_camera_mixin" "$loader" "$mc" <<'PY'
import json, re, sys, zipfile
(jar, cfg_name, level, names, size_mixin, other_size_mixin,
 camera_mixin, other_camera_mixin, loader, mc) = sys.argv[1:]
# Nomi esatti dei bersagli della grandezza reale, del culling, degli agganci comuni su Player, dello scatto, della
# visuale (getFieldOfViewModifier), della telecamera (Camera.setup e getMaxZoom), del pennello (calculateHitResult e
# getHitResultOnViewVector) e del braccio in prima persona (renderHand e PlayerModel.setupAnim) nel jar, per loader e
# versione (dopo remapJar). Del mixin del culling anche i due campi del nuoto, che non hanno la parentesi.
CULLING = "client.LivingEntityCullingMixin"
RENDERER = "client.PlayerRendererMixin"
SPRINT = "client.LocalPlayerSprintMixin"  # uguale al nome nel json: "mixin not in common + client" confronta quelli
FOV = "client.AbstractClientPlayerFovMixin"
# Il raggio del pennello: solo su 1.20.1, dove e' lungo 5,0; su 1.21.1 segue gli attributi della portata.
BRUSH = "BrushReach120Mixin"
# Le classi della sezione comune ai due lati, per la versione del jar.
COMMON = sorted([size_mixin, "PlayerSuitMixin"] + ([BRUSH] if mc == "1.20.1" else []))
# Le sole classi ammesse nella sezione client (lato client soltanto: un server dedicato non le carica). La telecamera
# e' quella della versione del jar, come la grandezza reale nella sezione comune.
CLIENT = sorted(["client.ItemInHandLayerMixin", CULLING, RENDERER, SPRINT, FOV, camera_mixin])
TARGETS = {
    ("neoforge", "1.21.1"): {"PlayerSize121Mixin": [b"getDefaultDimensions("],
                             CULLING: [b"getBoundingBoxForCulling(", b"swimAmount", b"swimAmountO"],
                             "PlayerSuitMixin": [b"hurtArmor(", b"isAffectedByFluids(", b"isPushedByFluid(",
                                                 b"updateSwimming(", b"attack(", b"setLastHurtMob("],
                             SPRINT: [b"hasEnoughFoodToStartSprinting("], FOV: [b"getFieldOfViewModifier("],
                             camera_mixin: [b"setup(", b"getMaxZoom("],
                             RENDERER: [b"renderHand(", b"setupAnim("]},
    ("forge", "1.20.1"): {"PlayerSize120Mixin": [b"m_6972_(", b"m_6431_("],
                          CULLING: [b"m_6921_(", b"f_20931_", b"f_20932_"],
                          "PlayerSuitMixin": [b"m_6472_(", b"m_6129_(", b"m_6063_(", b"m_5844_(", b"m_5706_(",
                                              b"m_21335_("],
                          SPRINT: [b"m_255269_("], FOV: [b"m_108565_("],
                          camera_mixin: [b"m_90575_(", b"m_90566_("],
                          BRUSH: [b"m_280200_(", b"m_278180_("],
                          RENDERER: [b"m_117775_(", b"m_6973_("]},
    ("fabric", "1.20.1"): {"PlayerSize120Mixin": [b"method_18377(", b"method_18394("],
                           CULLING: [b"method_5830(", b"field_6243", b"field_6264"],
                           "PlayerSuitMixin": [b"method_6105(", b"method_29920(", b"method_5675(", b"method_5790(",
                                               b"method_7324(", b"method_6114("],
                           SPRINT: [b"method_46743("], FOV: [b"method_3118("],
                           camera_mixin: [b"method_19321(", b"method_19318("],
                           BRUSH: [b"method_49999(", b"method_49998("],
                           RENDERER: [b"method_23205(", b"method_17087("]},
    ("fabric", "1.21.1"): {"PlayerSize121Mixin": [b"method_55694("],
                           CULLING: [b"method_5830(", b"field_6243", b"field_6264"],
                           "PlayerSuitMixin": [b"method_6105(", b"method_29920(", b"method_5675(", b"method_5790(",
                                               b"method_7324(", b"method_6114("],
                           SPRINT: [b"method_46743("], FOV: [b"method_3118("],
                           camera_mixin: [b"method_19321(", b"method_19318("],
                           RENDERER: [b"method_23205(", b"method_17087("]},
}
# Nomi Mojang dei bersagli dei mixin: nel jar restano solo su NeoForge, altrove li sostituisce remapJar. I marcatori
# che finiscono con "(" li fa scattare solo la stringa dell'annotazione (nome e descrittore attaccati), non i nomi dei
# gestori o dei metodi chiamati.
MOJANG = (b"setModelProperties", b"renderArmWithItem", b"getDimensions(", b"getStandingEyeHeight(",
          b"getDefaultDimensions(", b"getBoundingBoxForCulling(", b"hurtArmor(", b"isAffectedByFluids(",
          b"isPushedByFluid(", b"updateSwimming(", b"hasEnoughFoodToStartSprinting(", b"renderHand(",
          b"setupAnim(", b"getFieldOfViewModifier(", b"setup(", b"getMaxZoom(", b"calculateHitResult(",
          b"getHitResultOnViewVector(", b"swimAmount", b"attack(", b"setLastHurtMob(")
with zipfile.ZipFile(jar) as z:
    files = set(z.namelist())
    try:
        cfg = json.loads(z.read(cfg_name))
    except ValueError as e:
        print(f"{cfg_name} non e' JSON valido: {e}")
        sys.exit()
    if cfg.get("required") is not True:
        print(f"{cfg_name}: required deve essere true")
    if cfg.get("injectors", {}).get("defaultRequire") != 1:
        print(f"{cfg_name}: injectors.defaultRequire deve essere 1")
    if cfg.get("compatibilityLevel") != level:
        print(f"{cfg_name}: compatibilityLevel {cfg.get('compatibilityLevel')} invece di {level}")
    common = cfg.get("mixins") or []
    if sorted(common) != COMMON:
        print(f"{cfg_name}: sezione mixins {sorted(common)} invece di {COMMON} (la grandezza reale della versione, gli "
              f"agganci comuni su Player e, solo su 1.20.1, il raggio del pennello)")
    if cfg.get("server"):
        print(f"{cfg_name}: sezione server non vuota")
    if "refmap" in cfg:
        print(f"{cfg_name}: dichiara il refmap {cfg['refmap']}, che nessun loader richiede (vedi (e))")
    client = cfg.get("client") or []
    if sorted(client) != CLIENT:
        print(f"{cfg_name}: sezione client {sorted(client)} invece di {CLIENT}")
    package = cfg.get("package", "")
    others = [(other_size_mixin, "della grandezza"), (other_camera_mixin, "della telecamera")]
    if mc != "1.20.1":
        others.append((BRUSH, "del pennello"))
    for other_mixin, what in others:
        other = (package + "." + other_mixin).replace(".", "/") + ".class"
        if other in files:
            print(f"{other}: mixin {what} dell'altra versione nel jar (va escluso in build.gradle.kts)")
    targets = TARGETS.get((loader, mc))
    if targets is None:
        print(f"nessun nome atteso dei bersagli per {loader} {mc}")
        targets = {}
    for mixin, expected_names in targets.items():
        path = (package + "." + mixin).replace(".", "/") + ".class"
        if mixin not in common + client:
            continue  # segnalato dal confronto delle due sezioni, qui sopra
        if path not in files:
            continue  # segnalato dal controllo delle classi elencate, qui sotto
        data = z.read(path)
        for expected_name in expected_names:
            if expected_name not in data:
                print(f"{path}: manca il nome del bersaglio {expected_name.decode()} atteso su {loader} {mc}")
    for mixin in common + client:
        path = (package + "." + mixin).replace(".", "/") + ".class"
        if path not in files:
            print(f"classe {path} elencata in {cfg_name} ma assente dal jar")
            continue
        data = z.read(path)
        mojang = any(marker in data for marker in MOJANG)
        if names == "mojang" and not mojang:
            print(f"{path}: nomi Mojang attesi nelle annotazioni (NeoForge 1.21.1 gira con i nomi Mojang)")
        if names != "mojang" and mojang:
            print(f"{path}: nomi Mojang nelle annotazioni, non rimappati in {names}")
        if names == "intermediary" and not re.search(rb"method_\d+", data):
            print(f"{path}: nessun nome intermediary (method_N) nelle annotazioni")
        if names == "srg" and not re.search(rb"m_\d+_", data):
            print(f"{path}: nessun nome SRG (m_N_) nelle annotazioni")
PY
) || problems="controllo della configurazione dei mixin non eseguito"
        [ -z "$problems" ] || while IFS= read -r p; do err "$name" "$p"; done <<< "$problems"
    fi
    case "$loader" in
        fabric)
            unzip -p "$jar" fabric.mod.json 2>/dev/null | python3 -c 'import json, sys
sys.exit(0 if sys.argv[1] in json.load(sys.stdin).get("mixins", []) else 1)' "$mixins" \
                || err "$name" "fabric.mod.json non dichiara $mixins in \"mixins\"" ;;
        forge)
            unzip -p "$jar" META-INF/MANIFEST.MF 2>/dev/null | tr -d '\r' | grep -E '^MixinConfigs: ' | grep -qw "$mixins" \
                || err "$name" "il manifest non dichiara $mixins in MixinConfigs" ;;
        neoforge)
            unzip -p "$jar" META-INF/neoforge.mods.toml 2>/dev/null | python3 -c 'import sys, tomllib
sys.exit(0 if any(m.get("config") == sys.argv[1] for m in tomllib.load(sys.stdin.buffer).get("mixins", [])) else 1)' "$mixins" \
                || err "$name" "neoforge.mods.toml non dichiara $mixins in [[mixins]]" ;;
    esac

    # (e3) mixin solo di Fabric (design exoframe pesante §3.4, §10.2 e §14.15): la seconda configurazione,
    #      redstone_exoframes.fabric.mixins.json, che (e2) non guarda. Nei due jar Fabric e' alla radice, elencata in
    #      "mixins" di fabric.mod.json, richiesta, con defaultRequire 1, il compatibilityLevel della versione, senza
    #      refmap, e il suo package e' la radice dei mixin, com.toxineren.exoframes.mixin, come nella configurazione
    #      comune. Su 1.20.1 la sezione mixins (comune ai due lati) e' esattamente ["fabric.ItemReachMixin"], il raggio
    #      degli oggetti che ne rifanno uno loro, la sezione client ["client.fabric.GameRendererReachMixin"], la mira,
    #      e la sezione server e' vuota; nelle cartelle mixin/fabric/ e mixin/client/fabric/ del jar c'e' esattamente
    #      la classe elencata, con il bersaglio nei nomi intermediary (per gli oggetti Lnet/minecraft/class_1792; e
    #      method_7872, per la mira Lnet/minecraft/class_757; e method_3190(F)V) e senza i nomi Mojang
    #      (getPlayerPOVHitResult e net/minecraft/world/item/Item, pick(F)V e
    #      net/minecraft/client/renderer/GameRenderer); su 1.21.1, dove la mira e quegli oggetti leggono gli attributi
    #      della portata, tutte le sezioni sono vuote e le due cartelle non hanno classi. Nei jar Forge e NeoForge, che
    #      leggono solo la configurazione comune, ne' questa configurazione ne' classi in quelle cartelle (le esclude
    #      build.gradle.kts), e il manifest, mods.toml e neoforge.mods.toml non la nominano.
    fabric_mixins=redstone_exoframes.fabric.mixins.json
    problems=$(python3 - "$jar" "$fabric_mixins" "$loader" "$mc" "$level" <<'PY'
import json, sys, zipfile
jar, cfg_name, loader, mc, level = sys.argv[1:]
PACKAGE = "com.toxineren.exoframes.mixin"
# Le due classi di 1.20.1-fabric, per sezione della configurazione: il nome nel json, il bersaglio, i suoi nomi
# intermediary (dopo remapJar) e quelli Mojang (prima).
ONLY_FABRIC = {
    "mixins": ("fabric.ItemReachMixin", "Item.getPlayerPOVHitResult",
               (b"Lnet/minecraft/class_1792;", b"method_7872("),
               (b"getPlayerPOVHitResult(", b"net/minecraft/world/item/Item")),
    "client": ("client.fabric.GameRendererReachMixin", "GameRenderer.pick",
               (b"Lnet/minecraft/class_757;", b"method_3190(F)V"),
               (b"pick(F)V", b"net/minecraft/client/renderer/GameRenderer")),
}
def path_of(mixin):
    return (PACKAGE + "." + mixin).replace(".", "/") + ".class"
def folder_of(mixin):
    return path_of(mixin).rsplit("/", 1)[0] + "/"
FOLDERS = tuple(folder_of(mixin) for mixin, *_ in ONLY_FABRIC.values())
with zipfile.ZipFile(jar) as z:
    files = {n for n in z.namelist() if not n.endswith("/")}
    classes = sorted(n for n in files if n.startswith(FOLDERS) and n.endswith(".class"))
    if loader != "fabric":
        if cfg_name in files:
            print(f"{cfg_name} in un jar {loader}: la legge solo Fabric (va esclusa in build.gradle.kts)")
        if classes:
            print(f"classi dei mixin solo di Fabric in un jar {loader}: {', '.join(classes)} "
                  f"(vanno escluse in build.gradle.kts)")
        for meta in ("META-INF/MANIFEST.MF", "META-INF/mods.toml", "META-INF/neoforge.mods.toml"):
            if meta not in files:
                continue
            text = z.read(meta).decode("utf-8", "replace").replace("\r\n", "\n")
            if meta.endswith(".MF"):
                text = text.replace("\n ", "")  # il manifest spezza le righe a 72 byte: si riuniscono
            if cfg_name in text:
                print(f"{meta} nomina {cfg_name}, che legge solo Fabric")
        sys.exit()
    if cfg_name not in files:
        print(f"manca {cfg_name} alla radice")
    else:
        try:
            cfg = json.loads(z.read(cfg_name))
        except ValueError as e:
            cfg = None
            print(f"{cfg_name} non e' JSON valido: {e}")
        if cfg is not None:
            if cfg.get("required") is not True:
                print(f"{cfg_name}: required deve essere true")
            if cfg.get("injectors", {}).get("defaultRequire") != 1:
                print(f"{cfg_name}: injectors.defaultRequire deve essere 1")
            if cfg.get("compatibilityLevel") != level:
                print(f"{cfg_name}: compatibilityLevel {cfg.get('compatibilityLevel')} invece di {level}")
            if "refmap" in cfg:
                print(f"{cfg_name}: dichiara il refmap {cfg['refmap']}, che nessun loader richiede (vedi (e))")
            if cfg.get("package") != PACKAGE:
                print(f"{cfg_name}: package {cfg.get('package')} invece di {PACKAGE}")
            wanted = {"mixins": [], "client": [], "server": []}
            if mc == "1.20.1":
                wanted.update({section: [mixin] for section, (mixin, *_) in ONLY_FABRIC.items()})
            for section, want in wanted.items():
                got = cfg.get(section)
                if (got if got is not None else []) != want:
                    print(f"{cfg_name}: sezione {section} {got} invece di {want}")
    try:
        declared = json.loads(z.read("fabric.mod.json")).get("mixins", [])
    except (KeyError, ValueError):
        declared = []
    if not isinstance(declared, list) or cfg_name not in declared:
        print(f"fabric.mod.json non dichiara {cfg_name} in \"mixins\"")
    if mc != "1.20.1":
        if classes:
            print(f"classi dei mixin solo di Fabric in un jar Fabric {mc}: {', '.join(classes)} "
                  f"(stanno solo nel jar di 1.20.1-fabric)")
        sys.exit()
    for section, (mixin, target, intermediary, mojang) in ONLY_FABRIC.items():
        path, folder = path_of(mixin), folder_of(mixin)
        extra = [c for c in classes if c.startswith(folder) and c != path]
        if extra:
            print(f"classi in piu' in {folder}: {', '.join(extra)} (ci va solo {path.rsplit('/', 1)[1]})")
        if path not in files:
            print(f"manca {path}, il mixin della sezione {section} di {cfg_name}")
            continue
        data = z.read(path)
        for marker in intermediary:
            if marker not in data:
                print(f"{path}: manca il nome intermediary {marker.decode()} del bersaglio {target}")
        for marker in mojang:
            if marker in data:
                print(f"{path}: nome Mojang {marker.decode()} nelle annotazioni, non rimappato in intermediary")
PY
) || problems="controllo della configurazione dei mixin solo di Fabric non eseguito"
    [ -z "$problems" ] || while IFS= read -r p; do err "$name" "$p"; done <<< "$problems"

    # (f) icona del mod alla radice del jar (referenziata da icon/logoFile).
    echo "$listing" | grep -qx 'icon.png' || err "$name" "manca icon.png alla radice"

    # (f2) texture trasparenti del layer armatura vanilla per il materiale "redstone_exoframes_frame": servono solo
    #      su 1.20.1, dove vanilla le disegna sempre; su 1.21.1 il materiale non ha layer e non devono esserci. Il
    #      vecchio nome generico "frame" non deve tornare.
    for t in assets/minecraft/textures/models/armor/redstone_exoframes_frame_layer_1.png \
            assets/minecraft/textures/models/armor/redstone_exoframes_frame_layer_2.png; do
        if [ "$mc" = 1.20.1 ]; then
            echo "$listing" | grep -qx "$t" || err "$name" "manca $t (texture trasparente del materiale frame su 1.20.1)"
        else
            ! echo "$listing" | grep -qx "$t" || err "$name" "$t presente in un jar $mc (serve solo su 1.20.1)"
        fi
    done
    ! echo "$listing" | grep -qE '^assets/minecraft/textures/models/armor/frame_layer_[12]\.png$' \
        || err "$name" "texture con il vecchio nome generico frame_layer_*.png (il materiale e' redstone_exoframes_frame)"

    # (f3) dati per versione (design par. 12.12): le cartelle dei dati hanno nomi diversi sulle due versioni (al
    #      plurale su 1.20.1, al singolare su 1.21.1) e una cartella con il nome dell'altra versione il gioco la
    #      ignora in silenzio: la ricetta o il bottino che contiene non esiste, senza una riga nel log. Quindi nessun
    #      percorso nelle cartelle dell'altra versione, sui cinque tipi (ricette, avanzamenti, tabelle di bottino, tag
    #      dei blocchi, tag degli oggetti: questi ultimi oggi non li scrive nessuno), in qualunque spazio dei nomi; e
    #      presenti, nelle cartelle della versione del jar, le dieci ricette, i loro dieci sblocchi, le tabelle di
    #      bottino del caricatore e della stazione e il tag minecraft:mineable/pickaxe che scrive tools/gen_data.py.
    #      Le due strutture vuote dei test (data/redstone_exoframes/structure/empty.nbt e structures/empty.nbt) non
    #      sono fra i cinque tipi e restano ammesse in tutti i jar.
    case "$mc" in
        1.20.1) other_dirs='recipe|advancement|loot_table|tags/block|tags/item'
                recipes=recipes; advancements=advancements; loot_tables=loot_tables; block_tags=tags/blocks ;;
        *) other_dirs='recipes|advancements|loot_tables|tags/blocks|tags/items'
           recipes=recipe; advancements=advancement; loot_tables=loot_table; block_tags=tags/block ;;
    esac
    wrong=$(echo "$listing" | grep -E "^data/[^/]+/($other_dirs)/" || true)
    [ -z "$wrong" ] || while IFS= read -r p; do
        err "$name" "cartella di dati di un'altra versione: $p"
    done <<< "$wrong"
    data=data/redstone_exoframes
    for entry in exoframe:equipment heavy_exoframe:equipment scrap_helmet:equipment scrap_torso:equipment \
            scrap_arm:equipment scrap_leg:equipment redstone_cell:redstone charger:redstone station:misc \
            repair_kit:equipment; do
        object=${entry%%:*}
        category=${entry##*:}
        for f in "$data/$recipes/$object.json" "$data/$advancements/recipes/$category/$object.json"; do
            echo "$listing" | grep -qxF "$f" || err "$name" "manca $f"
        done
    done
    for f in "$data/$loot_tables/blocks/charger.json" "$data/$loot_tables/blocks/station.json" \
            "data/minecraft/$block_tags/mineable/pickaxe.json"; do
        echo "$listing" | grep -qxF "$f" || err "$name" "manca $f"
    done
done

# (g) nessun dato personale nei jar da pubblicare: percorsi locali, e-mail, metadati di immagini e suoni.
python3 tools/check_jar_privacy.py "${jars[@]}" || fail=1

[ "$fail" -eq 0 ] || exit 1
echo "OK jars"
