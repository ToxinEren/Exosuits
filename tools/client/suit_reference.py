#!/usr/bin/env python3
"""Le tute disegnate dai file del repository, contro uno scatto del client vero (design exoframe pesante §14.9).

Legge la geometria, l'atlante e la maschera luminosa del repository, disegna le tute nella posa di un telaio piazzato,
con la camera e la luce del gioco, e dice quanti pixel dello scatto non tornano. Conta, non giudica, come
arm_measure.sh.

  python3 -I tools/client/suit_reference.py compare <scatto> <sfondo> --camera X,Y,Z,IMBARDATA,INCLINAZIONE
          --suit <tuta>... [--rect LxA+X+Y] [--out <png>]
      pixel=<N> sbagliati=<N> riquadro=<LxA+X+Y>
      Il riferimento sono le tute disegnate sopra lo sfondo, lo scatto della stessa vista senza tute, all'aperto e di
      giorno. pixel sono i suoi pixel diversi dallo sfondo, cioe' quelli che arm_measure.sh differenza conterebbe in
      uno scatto giusto; poi i pixel sbagliati e il riquadro che li contiene. --out scrive il riferimento, da guardare
      accanto allo scatto quando un controllo cade.
  python3 -I tools/client/suit_reference.py lights <scatto> --camera X,Y,Z,IMBARDATA,INCLINAZIONE
          --suit <tuta>... [--rect LxA+X+Y]
      attesi=<N> luci=<N> fuori=<N> mancanti=<N>
      Le luci: i pixel del riferimento presi da un texel acceso che la misura luci di arm_measure.sh vedrebbe, quelli
      che vede nello scatto, quelli visti lontano da un pixel atteso, quelli attesi e non visti. Vale anche al buio,
      dove le luci accese hanno i colori del giorno.
  python3 -I tools/client/suit_reference.py --selftest
      OK suit_reference: N casi
      Disegna una tuta piccola, scritta in una cartella temporanea: colori noti in punti calcolati a mano, un guasto
      alla volta, le tolleranze, le luci e gli errori.

Una <tuta> si scrive <heavy|standard>:X,Y,Z:IMBARDATA:<bare|armed>:<stato 0-3>:<on|off>: il pesante o il telaio di
oggi, i piedi, dove guarda, senza pezzi o con tutti, lo stato visivo dei pezzi, le luci accese o spente. X,Y,Z sono i
piedi, per la tuta e per chi guarda, come nel /tp delle sequenze; chi guarda sta in piedi e non nel pesante. Con --rect
si contano i soli pixel del rettangolo; il riquadro resta nelle coordinate dello scatto intero, ed e' 0x0+0+0 se e'
vuoto.

Due colori sono uguali se nessun canale dista piu' del 4 % del fondo scala, la soglia di arm_measure.sh. Un pixel e'
sbagliato se il suo colore nello scatto non e' quello di nessuno dei nove pixel li' attorno nel riferimento, o il
contrario: il gioco arrotonda i bordi inclinati a modo suo. La stessa tolleranza vale per fuori e mancanti.

Che cosa non vede: un errore nei file della grafica, perche' li legge (li provano i test e tools/check_art.sh); una
tuta indossata, che si muove; cio' che sta davanti alle tute, perche' le disegna davanti a tutto; quale di due facce
sullo stesso piano disegna il gioco, che dipende dall'ordine in cui GeckoLib tiene le ossa: qui vince la prima del file.

Gli scatti sono quelli di client_shot.sh, 960x540, con EXO_SHOT_PLAIN_VIEW=true: l'ombra delle tute per terra il
riferimento non la disegna. Uscite: 0 con una riga su stdout; 1 un riferimento che non si scrive o una prova del
selftest non riuscita; 2 uso sbagliato, uno scatto o un file della grafica che non si legge, ImageMagick (convert) o
numpy che mancano. Ogni errore stampa su stderr una riga "ERRORE: ...".
"""
import json
import math
import os
import re
import shutil
import subprocess
import sys
import tempfile

try:
    import numpy as np
except ImportError:
    print("ERRORE: manca numpy: python3 -m pip install -r tools/art/requirements.txt (python3 -I non vede i pacchetti "
          "messi con --user)", file=sys.stderr)
    sys.exit(2)

USAGE = """\
Uso: python3 -I tools/client/suit_reference.py compare <scatto> <sfondo> --camera X,Y,Z,IMBARDATA,INCLINAZIONE
         --suit <tuta>... [--rect LxA+X+Y] [--out <png>]
     python3 -I tools/client/suit_reference.py lights <scatto> --camera X,Y,Z,IMBARDATA,INCLINAZIONE
         --suit <tuta>... [--rect LxA+X+Y]
     python3 -I tools/client/suit_reference.py --selftest"""
SUIT_FORM = '<heavy|standard>:X,Y,Z:IMBARDATA:<bare|armed>:<stato 0-3>:<on|off>'

ASSETS = os.path.normpath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'src', 'main',
                                       'resources', 'assets', 'redstone_exoframes'))
FILES = {'heavy': 'exoframe_heavy', 'standard': 'exoframe'}

W, H = 960, 540
DIFF = 0.04  # la soglia di arm_measure.sh su un canale


class Failure(Exception):
    """Un errore da dire su stderr, con la sua uscita."""

    def __init__(self, message, code=2, usage=False):
        super().__init__(message)
        self.code = code
        self.usage = usage


# --- immagini ----------------------------------------------------------------------------------------------

def convert(*words, data=None):
    """ImageMagick, con un filo solo: su immagini cosi' piccole dividere il lavoro costa piu' del lavoro."""
    return subprocess.run(['convert', *words], input=data, capture_output=True, check=False,
                          env={**os.environ, 'MAGICK_THREAD_LIMIT': '1'})


def read_image(path, what, size):
    """I pixel RGBA di un'immagine, che dev'essere grande size."""
    # la grandezza su una riga, poi i pixel
    done = convert(path, '-depth', '8', '-format', '%wx%h\n', '-write', 'info:', 'rgba:-')
    found, _, data = done.stdout.partition(b'\n')
    found = found.decode('ascii', 'replace')
    if done.returncode or not data:
        raise Failure(f"{what} '{path}' non si legge come immagine")
    if found != f'{size[0]}x{size[1]}' or len(data) != size[0] * size[1] * 4:
        raise Failure(f"{what} '{path}' e' {found}, non {size[0]}x{size[1]}")
    return np.frombuffer(data, np.uint8).reshape(size[1], size[0], 4)


def read_shot(path):
    """I colori di uno scatto, in interi con il segno: si sottraggono."""
    return read_image(path, 'lo scatto', (W, H))[:, :, :3].astype(np.int16)


def write_image(path, pixels):
    """Scrive in PNG una tabella di pixel RGB o RGBA."""
    height, width, channels = pixels.shape
    done = convert('-size', f'{width}x{height}', '-depth', '8', 'rgb:-' if channels == 3 else 'rgba:-', f'png:{path}',
                   data=pixels.astype(np.uint8).tobytes())
    if done.returncode:
        raise Failure(f"l'immagine '{path}' non si scrive", code=1)


# --- la tuta -----------------------------------------------------------------------------------------------
# Le misure del gioco, ognuna con il posto da cui viene; "gioco base" e' il codice di Minecraft, uguale nelle due
# versioni. Le lunghezze sono in pixel del modello, sedici per blocco a scala 1, e la x e' quella di GeckoLib, che
# nega quella del file: il lato destro della tuta sta a x positiva, il davanti a z negativa.

SCALES = {'heavy': 3.0, 'standard': 1.65}  # client/BuildLook: HEAVY e STANDARD (frame/SuitSize.HEIGHT_SCALE)
PLAYER_SCALE = 0.9375  # client/SuitPreview.PLAYER_MODEL_SCALE, che nel gioco base e' del modello del giocatore
LIFT = 0.016  # client/SuitDraw.FEET_Y: la tuta cresce attorno a 1,501 blocchi, e i piedi del modello stanno a 1,5
LEGS = {'armorRightLeg': -0.1, 'armorLeftLeg': 0.1}  # gioco base, HumanoidModel: le gambe a 1,9 dal centro, non a 2
TINTS = {'p1': 0x8A6F52, 'p2': 0x4A4F55}  # client/TierPalette: SCRAP_PRIMARY e SCRAP_SECONDARY
WHITE = 0xFFFFFF  # compat/client/SuitBoneRules.WHITE: un osso senza tinta

# I nomi delle ossa di compat/SuitBones. Quelle del telaio si vedono sempre, quelle di un pezzo solo nel suo stato, le
# decalcomanie mai (compat/client/SuitBoneRules).
BONE = re.compile(r'(?:armor|frame)(?:Head|Body|RightArm|LeftArm|RightLeg|LeftLeg)'
                  r'|piece(?:Helmet|Torso|RightArm|LeftArm|RightLeg|LeftLeg)_'
                  r'(?:s(?P<state>[0-3])_(?P<region>p1|p2|n)|(?P<decal>decal))')
ALWAYS = -1

# Le facce di un cubo come le costruisce GeckoLib (tools/art/preview/geo.js, che ne ha la stessa matematica): la
# normale, il vertice da cui partono le UV (0 il lato basso del cubo e 1 quello alto, asse per asse) e i versi dei due
# lati. Lungo il primo u va da u + larghezza a u, lungo il secondo v va da v a v + altezza.
FACES = {
    'west': ((-1, 0, 0), (0, 1, 1), (0, 0, -1), (0, -1, 0)),
    'east': ((1, 0, 0), (1, 1, 0), (0, 0, 1), (0, -1, 0)),
    'north': ((0, 0, -1), (0, 1, 0), (1, 0, 0), (0, -1, 0)),
    'south': ((0, 0, 1), (1, 1, 1), (-1, 0, 0), (0, -1, 0)),
    'up': ((0, 1, 0), (0, 1, 1), (1, 0, 0), (0, 0, -1)),
    'down': ((0, -1, 0), (0, 0, 0), (1, 0, 0), (0, 0, 1)),
}


def rotation(axis, degrees):
    """La rotazione attorno a un asse: 0 x, 1 y, 2 z."""
    turn = np.eye(3)
    a, b = (axis + 1) % 3, (axis + 2) % 3
    turn[a, a] = turn[b, b] = math.cos(math.radians(degrees))
    turn[b, a] = math.sin(math.radians(degrees))
    turn[a, b] = -turn[b, a]
    return turn


class Model:
    """Le facce di una corporatura in posa, una riga per faccia, con l'atlante e la maschera."""

    def __init__(self, assets, build):
        path = os.path.join(assets, 'geo', f'{FILES[build]}.geo.json')
        try:
            with open(path, encoding='utf-8') as source:
                geometry = json.load(source)['minecraft:geometry'][0]
            size = geometry['description']['texture_width'], geometry['description']['texture_height']
            faces = [face for bone in geometry['bones'] for face in bone_faces(bone, f"la geometria '{path}'")]
        except (OSError, ValueError, LookupError, TypeError, AttributeError) as error:
            raise Failure(f"la geometria '{path}' non si legge: {error}") from None
        if not faces:
            raise Failure(f"la geometria '{path}' non ha cubi")
        # il vertice da cui partono i due lati, i lati, la normale, le UV (u ai capi del primo, v a quelli del
        # secondo), la tinta e lo stato in cui l'osso si vede
        self.corner, self.across, self.down, self.normal, self.uv, self.tint, self.state = map(np.array, zip(*faces))
        texture = os.path.join(assets, 'textures', 'entity', FILES[build])
        self.atlas = read_image(f'{texture}.png', "l'atlante", size)
        self.mask = read_image(f'{texture}_glowmask.png', 'la maschera', size)


def bone_faces(bone, where):
    """Le facce che un osso disegna, nell'ordine dei campi di Model; nessuna per una decalcomania."""
    kind = BONE.fullmatch(bone['name'])
    if not kind:
        raise Failure(f"{where}: l'osso {bone['name']} non e' uno della mod")
    known(bone, ('name', 'parent', 'pivot', 'cubes'), f"{where}: l'osso {bone['name']}")
    if kind['decal']:
        return
    tint = [(TINTS.get(kind['region'], WHITE) >> shift & 255) / 255 for shift in (16, 8, 0)]
    # nessun osso e' girato, quindi di padre in figlio passa solo lo spostamento
    pose = (LEGS.get(bone.get('parent'), 0.0), LIFT, 0.0)
    for cube in bone.get('cubes', ()):
        known(cube, ('origin', 'size', 'uv', 'pivot', 'rotation'), f"{where}: un cubo di {bone['name']}")
        size = np.array(cube['size'], float)
        low = np.array(cube['origin'], float) * (-1, 1, 1) - (size[0], 0, 0)
        pivot = np.array(cube.get('pivot', (0, 0, 0)), float) * (-1, 1, 1)
        x, y, z = cube.get('rotation', (0, 0, 0))
        turn = rotation(2, z) @ rotation(1, -y) @ rotation(0, -x)
        for name, patch in cube['uv'].items():
            known(patch, ('uv', 'uv_size'), f"{where}: una faccia di {bone['name']}")
            normal, start, across, down = FACES[name]
            (u, v), (width, height) = patch['uv'], patch['uv_size']
            yield (turn @ (low + size * start - pivot) + pivot + pose, turn @ (size * across), turn @ (size * down),
                   turn @ normal, (u + width, u, v, v + height), tint, int(kind['state'] or ALWAYS))


def known(item, keys, what):
    """Rifiuta cio' che qui non si sa disegnare, invece di disegnarlo sbagliato."""
    for key in item:
        if key not in keys:
            raise Failure(f"{what} ha '{key}', che questo riferimento non sa disegnare")


# --- il disegno --------------------------------------------------------------------------------------------

EYE_HEIGHT = 1.62  # gioco base: gli occhi del giocatore in piedi, in blocchi dai piedi
FOCAL = H / 2 / math.tan(math.radians(70 / 2))  # il campo visivo 70 di client_shot.sh, "fov:0.0"
NEAR = 0.05  # gioco base: piu' vicino non si disegna
CUTOUT = 26  # gioco base, shader delle entita': un texel con l'alfa sotto 0,1 (25,5 su 255) si scarta
# gioco base, Lighting e shaders/include/light.glsl: due luci dall'alto, davanti e dietro, sopra una di fondo
AMBIENT, DIFFUSE = 0.4, 0.6
SUNS = [np.array(sun) / np.linalg.norm(sun) for sun in ((0.2, 1.0, -0.7), (-0.2, 1.0, 0.7))]
# gioco base, LightTexture: la luce del posto, di giorno all'aperto, e la luce piena della passata delle luci accese
DAYLIGHT, FULL_BRIGHT = 251 / 255, 252 / 255
UNLIT = 0x38 / 255  # compat/impl/client/SuitRendererImpl, GlowLayer.UNLIT_COLOR (design exoframe pesante §12.8)
TIE = 1e-6  # due facce sullo stesso piano, in blocchi: la z del gioco e' molto meno fine
BATCH = 1 << 18  # quanti raggi per volta, per la memoria


def dot(a, b):
    """Il prodotto scalare, riga per riga."""
    return np.einsum('ij,ij->i', a, b)


def draw(model, suit, camera):
    """Una tuta sola: i pixel dello schermo che occupa, contati riga dopo riga, e di ognuno la distanza, il colore e se
    il texel e' acceso.

    Un raggio per il centro di ogni pixel, come la scheda video. Le facce si vedono dai due lati, e vince la piu' vicina
    fra quelle che li' hanno un texel da disegnare. L'ordine in cui il gioco le disegna conta solo fra due sullo stesso
    piano, e qui non c'e': vince la prima del file, che almeno e' sempre la stessa.
    """
    shown = (model.state == ALWAYS) | (suit.armed & (model.state == suit.state))
    turn = rotation(1, 180 - suit.yaw).T
    view = SCALES[suit.build] * PLAYER_SCALE / 16 * turn @ camera.axes.T
    corner = model.corner[shown] @ view + np.subtract(suit.feet, camera.eye) @ camera.axes.T
    across, down, uv = model.across[shown] @ view, model.down[shown] @ view, model.uv[shown]

    # il rettangolo dello schermo di ogni faccia: tutto lo schermo se una faccia passa dietro la camera, nulla se ci sta
    # per intero o se non ha area
    corners = corner[:, None] + np.stack([np.zeros_like(across), across, down, across + down], axis=1)
    away = corners[:, :, 2]
    normal = np.cross(across, down)
    area = dot(normal, normal)
    with np.errstate(divide='ignore', invalid='ignore'):
        screen = np.stack([W / 2 + FOCAL * corners[:, :, 0] / away, H / 2 - FOCAL * corners[:, :, 1] / away], axis=2)
        # quanto si avanza lungo ognuno dei due lati, da 0 a 1, spostandosi nello spazio
        along, below = np.cross(down, normal) / area[:, None], np.cross(normal, across) / area[:, None]
    low, high = np.ceil(screen.min(axis=1) - 0.5), np.floor(screen.max(axis=1) + 0.5)
    behind = away.min(axis=1) < NEAR
    low[behind], high[behind] = (0, 0), (W, H)
    low, high = (np.clip(edge, 0, (W, H)).astype(int) for edge in (low, high))
    span = np.maximum(high - low, 0)
    span[(away.max(axis=1) < NEAR) | (area == 0)] = 0

    count = span[:, 0] * span[:, 1]
    ends, total = np.cumsum(count), count.sum()
    plane, along_corner, below_corner = dot(normal, corner), dot(along, corner), dot(below, corner)
    hits = []
    for first in range(0, max(total, 1), BATCH):
        ray = np.arange(first, min(first + BATCH, total))
        face = np.searchsorted(ends, ray, side='right')
        row, column = np.divmod(ray - ends[face] + count[face], span[face, 0])
        x, y = low[face, 0] + column, low[face, 1] + row
        toward = np.stack([(x + 0.5 - W / 2) / FOCAL, (H / 2 - y - 0.5) / FOCAL, np.ones(len(ray))], axis=1)
        with np.errstate(divide='ignore', invalid='ignore'):
            z = plane[face] / dot(normal[face], toward)
            a = z * dot(along[face], toward) - along_corner[face]
            b = z * dot(below[face], toward) - below_corner[face]
            hit = (z >= NEAR) & (a >= 0) & (a < 1) & (b >= 0) & (b < 1)
        face, z, a, b, pixel = face[hit], z[hit], a[hit], b[hit], y[hit] * W + x[hit]
        u0, u1, v0, v1 = uv[face].T
        u = np.clip(np.floor(u0 + a * (u1 - u0)), np.minimum(u0, u1), np.maximum(u0, u1) - 1).astype(int)
        v = np.clip(np.floor(v0 + b * (v1 - v0)), np.minimum(v0, v1), np.maximum(v0, v1) - 1).astype(int)
        drawn = model.atlas[v, u, 3] >= CUTOUT
        hits.append([part[drawn] for part in (pixel, z, face, u, v)])
    pixel, z, face, u, v = (np.concatenate(part) for part in zip(*hits))

    # le facce sono nell'ordine del file, e di un pixel scritto piu' volte resta l'ultima: si scrivono al rovescio
    nearest = np.full(H * W, np.inf)
    np.minimum.at(nearest, pixel, z)
    winners = np.flatnonzero(z <= nearest[pixel] + TIE)[::-1]
    winner = np.full(H * W, -1)
    winner[pixel[winners]] = winners
    seen = np.flatnonzero(winner >= 0)
    face, u, v = (part[winner[seen]] for part in (face, u, v))

    facing = model.normal[shown] @ turn
    shade = np.minimum(1, AMBIENT + DIFFUSE * sum(np.maximum(0, facing @ sun) for sun in SUNS))
    glowing = model.mask[v, u, 3] >= CUTOUT
    texel = np.where(glowing[:, None], model.mask[v, u, :3], model.atlas[v, u, :3])
    light = np.where(glowing, FULL_BRIGHT if suit.lit else UNLIT * DAYLIGHT, DAYLIGHT)
    return seen, nearest[seen], np.rint(texel * model.tint[shown][face] * (shade[face] * light)[:, None]), glowing


def draw_all(request, assets):
    """Tutte le tute: dove ce n'e' una, il colore e se il texel e' acceso. In ogni pixel vince la tuta piu' vicina."""
    depth, colour, lamp = np.full(H * W, np.inf), np.zeros((H * W, 3), np.int16), np.zeros(H * W, bool)
    models = {build: Model(assets, build) for build in {suit.build for suit in request.suits}}
    for suit in request.suits:
        pixel, *drawn = draw(models[suit.build], suit, request.camera)
        nearer = drawn[0] < depth[pixel]
        for whole, part in zip((depth, colour, lamp), drawn):
            whole[pixel[nearer]] = part[nearer]
    return np.isfinite(depth).reshape(H, W), colour.reshape(H, W, 3), lamp.reshape(H, W)


# --- misure ------------------------------------------------------------------------------------------------

def differ(one, other):
    """Dove due colori non sono uguali, con la soglia di arm_measure.sh."""
    red, green, blue = np.moveaxis(np.abs(one - other), -1, 0)
    return np.maximum(np.maximum(red, green), blue) > DIFF * 255


def unmatched(image, other):
    """I pixel di image senza un colore uguale fra i nove pixel di other li' attorno."""
    alone = differ(image, other)
    y, x = np.nonzero(alone)
    framed = np.pad(other, ((1, 1), (1, 1), (0, 0)), mode='edge')
    for dy in range(3):
        for dx in range(3):
            alone[y, x] &= differ(image[y, x], framed[y + dy, x + dx])
    return alone


def reddish(image):
    """I pixel che la misura luci di arm_measure.sh conta."""
    red, green, blue = np.moveaxis(image, -1, 0)
    return (red > 0.2 * 255) & (green < 0.45 * red) & (blue < 0.45 * red)


def around(mask):
    """La maschera allargata ai nove pixel attorno a ognuno dei suoi."""
    framed = np.pad(mask, 1)
    return np.any([framed[dy:dy + H, dx:dx + W] for dy in range(3) for dx in range(3)], axis=0)


def box(mask):
    """Il riquadro LxA+X+Y che contiene i pixel della maschera."""
    y, x = np.nonzero(mask)
    if not len(y):
        return '0x0+0+0'
    return f'{x.max() - x.min() + 1}x{y.max() - y.min() + 1}+{x.min()}+{y.min()}'


def compare(request, assets):
    """La riga di compare."""
    shot, empty = request.shots
    suit, colour, _ = draw_all(request, assets)
    reference = np.where(suit[:, :, None], colour, empty)
    if request.out:
        write_image(request.out, reference)
    wrong = np.zeros((H, W), bool)
    wrong[request.rect] = (unmatched(shot, reference) | unmatched(reference, shot))[request.rect]
    return f'pixel={differ(reference, empty)[request.rect].sum()} sbagliati={wrong.sum()} riquadro={box(wrong)}'


def lights(request, assets):
    """La riga di lights."""
    _, colour, lamp = draw_all(request, assets)
    expected, seen = lamp & reddish(colour), reddish(request.shots[0])
    counts = (expected, seen, seen & ~around(expected), expected & ~around(seen))
    return ' '.join(f'{name}={count[request.rect].sum()}'
                    for name, count in zip(('attesi', 'luci', 'fuori', 'mancanti'), counts))


# --- argomenti ---------------------------------------------------------------------------------------------

NUMBER = r'(-?[0-9]+(?:\.[0-9]+)?)'
CAMERA = re.compile(','.join([NUMBER] * 5))
SUIT = re.compile(rf'(heavy|standard):{NUMBER},{NUMBER},{NUMBER}:{NUMBER}:(bare|armed):([0-3]):(on|off)')
RECT = re.compile(r'([0-9]+)x([0-9]+)\+([0-9]+)\+([0-9]+)')


class Camera:
    """Chi guarda: dove ha gli occhi e i suoi tre assi."""

    def __init__(self, text):
        found = CAMERA.fullmatch(text)
        if not found:
            raise Failure(f"camera '{text}': si scrive X,Y,Z,IMBARDATA,INCLINAZIONE (per esempio 0.5,-60,-8.5,0,0)")
        x, y, z, yaw, pitch = (float(number) for number in found.groups())
        self.eye = (x, y + EYE_HEIGHT, z)
        # la destra, l'alto e l'avanti di chi guarda, una riga ciascuno
        yaw, pitch = math.radians(yaw), math.radians(pitch)
        ahead = (-math.sin(yaw) * math.cos(pitch), -math.sin(pitch), math.cos(yaw) * math.cos(pitch))
        right = (-math.cos(yaw), 0, -math.sin(yaw))
        self.axes = np.array([right, np.cross(right, ahead), ahead])


class Suit:
    """Una tuta nella scena."""

    def __init__(self, text):
        found = SUIT.fullmatch(text)
        if not found:
            raise Failure(f"tuta '{text}': si scrive {SUIT_FORM}")
        self.build = found[1]
        self.feet = [float(found[i]) for i in (2, 3, 4)]
        self.yaw = float(found[5])
        self.armed = found[6] == 'armed'
        self.state = int(found[7])
        self.lit = found[8] == 'on'


def read_rect(text):
    """Il rettangolo LxA+X+Y come due fette, di righe e di colonne; dev'essere dentro lo scatto."""
    found = RECT.fullmatch(text)
    if not found:
        raise Failure(f"rettangolo '{text}': si scrive LxA+X+Y (per esempio 60x60+450+240)")
    width, height, x, y = (int(number) for number in found.groups())
    if not width or not height or x + width > W or y + height > H:
        raise Failure(f"rettangolo '{text}' vuoto o fuori dallo scatto {W}x{H}")
    return slice(y, y + height), slice(x, x + width)


class Request:
    """Gli argomenti di un comando: gli scatti, poi le opzioni.

    Si leggono a mano: per argparse una camera dalla x negativa (-1.5,-57,26.5,0,0) e' un'opzione.
    """

    def __init__(self, command, words, shots, options):
        given = {'': []}
        name = ''
        for word in words:
            if word.startswith('--'):
                name = word
                if name not in options:
                    raise Failure(f"{command} non ha l'opzione '{name}'", usage=True)
                given.setdefault(name, [])
            else:
                given[name].append(word)
        if len(given['']) != shots:
            raise Failure(f"{command} vuole {'uno scatto' if shots == 1 else 'lo scatto e lo sfondo'}, poi le opzioni",
                          usage=True)
        for name, values in given.items():
            if name and (not values or len(values) > 1 and name != '--suit'):
                raise Failure(f"{name} vuole {'almeno una tuta' if name == '--suit' else 'un valore'}", usage=True)
        if '--camera' not in given or '--suit' not in given:
            raise Failure(f"{command} vuole --camera e --suit", usage=True)
        self.camera = Camera(given['--camera'][0])
        self.suits = [Suit(text) for text in given['--suit']]
        self.rect = read_rect(given['--rect'][0]) if '--rect' in given else (slice(None), slice(None))
        self.out = given.get('--out', [None])[0]
        self.shots = [read_shot(path) for path in given['']]


def measure(words, assets=ASSETS):
    """La riga di un comando."""
    command = words[0] if words else ''
    if command == 'compare':
        return compare(Request(command, words[1:], 2, ('--camera', '--suit', '--rect', '--out')), assets)
    if command == 'lights':
        return lights(Request(command, words[1:], 1, ('--camera', '--suit', '--rect')), assets)
    raise Failure(f"comando sconosciuto '{command}' (compare, lights, --selftest)", usage=True)


# --- prove -------------------------------------------------------------------------------------------------

REF_MAX = 20  # i pixel sbagliati che un controllo ammette (m4p1_shots.sh): ogni guasto ne deve dare di piu'
SKY = (120, 170, 230)
RED = (214, 36, 24)  # il rosso acceso della tavolozza, 'red' in tools/art/paint.py
EYE, CELL = (0, 8), (4, 8)  # i due texel accesi della tuta piccola: u e v


def small_suit(folder, turn_x=30, turn_z=30, legs=0.0, zoom=1.0, regions=('p1', 'p2'), shift=0, glow=True, eye=RED):
    """Scrive in folder, come le risorse della mod, una tuta piccola: un busto, un cubo con il davanti sul suo stesso
    piano, due gambe, due aste che partono da y 6 girate una su x e una su z, un elmo con un occhio davanti e un torso
    con una piastra bucata davanti e una cella dietro, negli stati 0 e 3, e una decalcomania che coprirebbe tutto. Gli
    argomenti sono i guasti. Un texel per pixel del modello; ogni cubo prende i colori da un quadrato di 8 texel
    dell'atlante, dove il rosso dice la colonna, il verde la riga e il blu il quadrato. Le due corporature sono uguali,
    ma il telaio di oggi ha 60 di blu in piu'."""
    def cube(patch, origin, size, turn=None, mirror=False):
        u, v = patch if isinstance(patch, tuple) else (8 * patch, 0)
        width, height, depth = size
        spans = {'north': (width, height), 'south': (width, height), 'east': (depth, height), 'west': (depth, height),
                 'up': (width, depth), 'down': (width, depth)}
        made = {'origin': [zoom * at for at in origin], 'size': [zoom * side for side in size],
                'uv': {face: {'uv': [u + across, v], 'uv_size': [-across, down]} if mirror else
                       {'uv': [u, v], 'uv_size': [across, down]} for face, (across, down) in spans.items()}}
        if turn:
            made['pivot'] = [zoom * at for at in (origin[0] + width / 2, origin[1], origin[2] + depth / 2)]
            made['rotation'] = turn
        return made

    cubes = {
        'frameBody': ('Body', [cube(0, (-2, 4, -1), (4, 4, 2)),
                               cube(7, (-2, 4, -1), (1, 1, 2)),
                               cube(1, (2, 6, -0.5), (1, 4, 1), turn=(0, 0, turn_z)),
                               cube(1, (-3, 6, -0.5), (1, 4, 1), turn=(turn_x, 0, 0))]),
        'frameRightLeg': ('RightLeg', [cube(2, (-3 - legs, 0, -1), (2, 4, 2))]),
        'frameLeftLeg': ('LeftLeg', [cube(2, (1 + legs, 0, -1), (2, 4, 2), mirror=True)]),
        'pieceTorso_decal': ('Body', [cube(6, (-2, 4, -4), (4, 4, 1))]),
    }
    for state, tall, patch in ((0, 2, 4), (3, 1, 5)):
        cubes[f'pieceHelmet_s{state}_{regions[0]}'] = ('Head', [cube(3, (-1, 8, -1), (2, tall, 2))])
        cubes[f'pieceHelmet_s{state}_n'] = ('Head', [cube(EYE, (-0.5, 8.5, -2), (1, 1, 1))])
        cubes[f'pieceTorso_s{state}_{regions[1]}'] = ('Body', [cube(patch, (-1, 5, -2), (2, 2, 1))])
        cubes[f'pieceTorso_s{state}_n'] = ('Body', [cube(CELL, (-0.5, 5.5, 1), (1, 1, 1))])
    bones = [{'name': f'armor{part}', 'pivot': [0, 0, 0]} for part in ('Head', 'Body', 'RightLeg', 'LeftLeg')]
    bones += [{'name': name, 'parent': f'armor{part}', 'pivot': [0, 0, 0], 'cubes': made}
              for name, (part, made) in cubes.items()]
    geometry = {'minecraft:geometry': [{'description': {'texture_width': 64, 'texture_height': 16}, 'bones': bones}]}

    v, u = np.mgrid[0:16, 0:64]
    atlas = np.stack([90 + 20 * (u % 8), 90 + 20 * (v % 8), 40 + 20 * (u // 8), 255 * (v < 8)], axis=2)
    atlas[1, 32:34, 3] = 26, 25  # nella seconda riga della piastra un texel si vede appena, uno no
    mask = np.zeros_like(atlas)
    for (at_u, at_v), colour in ((EYE, eye), (CELL, RED)):
        atlas[at_v, at_u] = (*colour, 255)
        if glow:
            mask[at_v, at_u] = atlas[at_v, at_u]
    os.makedirs(os.path.join(folder, 'geo'))
    os.makedirs(os.path.join(folder, 'textures', 'entity'))
    for build, blue in (('heavy', 0), ('standard', 60)):
        with open(os.path.join(folder, 'geo', f'{FILES[build]}.geo.json'), 'w', encoding='utf-8') as out:
            json.dump(geometry, out)
        texture = os.path.join(folder, 'textures', 'entity', FILES[build])
        write_image(f'{texture}.png', np.roll(atlas, shift, axis=1) + (0, 0, blue, 0))
        write_image(f'{texture}_glowmask.png', mask)
    return folder


def selftest():
    """Le prove; la riga di OK, o Failure con quante non tornano."""
    cases, failed = 0, 0

    def expect(name, want, got):
        nonlocal cases, failed
        cases += 1
        if got != want:
            failed += 1
            print(f'selftest: {name}\n  atteso:  {want}\n  trovato: {got}', file=sys.stderr)

    with tempfile.TemporaryDirectory(prefix='suit_reference.') as folder:
        def path(name):
            return os.path.join(folder, name)

        def run(command, *shots, camera='0,0,-4.5,0,0', suits=(), more=(), assets=path('giusta')):
            """La riga di un comando, o il suo errore con l'uscita in fondo."""
            try:
                return measure([command, *map(path, shots), '--camera', camera, '--suit', *suits, *more], assets)
            except Failure as failure:
                return f'ERRORE: {failure} (uscita {failure.code})'.replace(folder + os.sep, '')

        def shoot(name, **scene):
            """Lo scatto che il gioco farebbe della scena: e' il riferimento, scritto da --out."""
            run('compare', 'sfondo.png', 'sfondo.png', more=('--out', path(name)), **scene)

        def wrong(line):
            """La riga di compare senza i pixel della tuta."""
            return line.partition(' ')[2]

        small_suit(path('giusta'))
        write_image(path('sfondo.png'), np.full((H, W, 3), SKY))

        # Punti calcolati a mano. Un pixel del modello del pesante e' 3 * 0,9375 / 16 = 0,17578 blocchi, che a 4,5 dalla
        # camera ne fanno 385,6 * 0,17578 / 4,5 = 15,06 dello schermo; sul davanti delle scatole (z -1) sono 15,67, su
        # quello della piastra e dell'occhio (z -2) 16,34. Chi guarda ha gli occhi a 1,62 blocchi, cioe' a y 9,2 del
        # modello: il punto (x; y) cade in (480 + 15,67 x; 270 + 15,67 (9,2 - y)). La luce e' 0,7396 sul davanti e sul
        # dietro, 0,4970 sui fianchi e 1 di sopra, per 251/255 del posto; le luci accese per 252/255, le spente per
        # 56/255 * 251/255.
        front, back = '0,0,-4.5,0,0', '0,0,4.5,180,0'
        bare, armed, broken = (f'heavy:0,0,0:180:{look}' for look in ('bare:0:on', 'armed:0:on', 'armed:3:off'))
        for name, camera, suits, points in (
                # il texel (1; 2) del busto, (110, 130, 40), e il (0; 3), (90, 150, 40), dove un altro cubo ha il suo
                # davanti sullo stesso piano; appena sopra il davanti, che comincia a 288,81, il texel (1; 1) della
                # faccia di sopra, (110, 110, 40); il (0; 1) della gamba sinistra, (90, 110, 80), che ha le UV a
                # specchio; il fianco interno della gamba destra, largo un pixel, e lo sfondo accanto: con la gamba a 2
                # pixel dal centro, e non a 1,9, sarebbe sfondo anche lui; le due aste a 1,5 pixel dalla base, texel
                # (0; 2), (90, 130, 60): +30 gradi su z la piega in fuori, e al rovescio li' c'e' lo sfondo; +30 su x
                # la piega in avanti, con il davanti che guarda in giu' (luce 0,4515), e al rovescio la luce sarebbe
                # 0,9365
                ("davanti, nudo", front, [bare], {(472, 328): (80, 95, 29), (456, 343): (66, 109, 29),
                                                  (472, 288): (108, 108, 39), (517, 375): (66, 80, 58),
                                                  (466, 375): (54, 54, 39), (467, 375): SKY,
                                                  (530, 299): (66, 95, 44), (440, 303): (40, 58, 27)}),
                # il texel (1; 0) dell'elmo, (110, 90, 100) tinto di primario, sulla sua prima riga, a 257,46: con i
                # piedi 0,016 pixel piu' in basso comincerebbe a 257,71, e li' ci sarebbe lo sfondo; della piastra del
                # torso, tinta di secondario e che la decalcomania coprirebbe, il (1; 0), (110, 90, 120), il (0; 1),
                # (90, 110, 120), quasi trasparente, e il (1; 1), un buco da cui si vede il (2; 2) del busto, (130, 130,
                # 40); l'occhio acceso
                ("davanti, armato", front, [armed], {(491, 257): (43, 29, 23), (491, 256): SKY,
                                                     (488, 314): (23, 20, 29), (471, 330): (19, 25, 29),
                                                     (488, 330): (95, 95, 29), (480, 273): (156, 26, 18)}),
                # nello stato 3 l'elmo e' alto la meta', e a luci spente l'occhio e' scuro
                ("davanti, rotto e spento", front, [broken], {(491, 261): SKY, (480, 273): (34, 6, 4)}),
                # la cella accesa, e a destra il texel (1; 1) della gamba destra, (110, 110, 80)
                ("da dietro, armato", back, [armed], {(480, 322): (156, 26, 18), (517, 375): (80, 80, 58)}),
                # girato di 90 gradi guarda a ovest, alla destra di chi guarda, e mostra il suo fianco destro: il texel
                # (1; 1) della gamba, a 3,99 blocchi, dove un pixel del modello ne fa 16,99
                ("di fianco", front, ['heavy:0,0,0:90:bare:0:on'], {(488, 383): (80, 80, 58)}),
                # girato di 30 gradi verso ovest, il texel (1; 2) del busto: la luce, 0,6456, non e' la stessa dai due
                # lati, e dall'altro sarebbe 0,7426
                ("di tre quarti", front, ['heavy:0,0,0:150:bare:0:on'], {(481, 328): (70, 83, 25)}),
                # da ovest verso est, imbardata -90, si vede il fianco sinistro, e il davanti sta a sinistra
                ("da ovest", '-4.5,0,0,-90,0', [bare], {(471, 383): (54, 54, 39)}),
                # guardando in giu' di 10 gradi il texel (1; 2) del busto sale da 328 a 260
                ("dall'alto", '0,0,-4.5,0,10', [bare], {(472, 260): (80, 95, 29)}),
                # il telaio di oggi, a scala 1,65 e con i suoi colori, accanto a un pesante: il davanti dell'elmo, texel
                # (1; 0), (110, 90, 160) tinto, comincia a 327,07 (a 1,68 comincerebbe a 325,55), e sulla riga prima
                # c'e' la faccia di sopra, texel (1; 1), (110, 110, 160)
                ("il telaio di oggi", front, ['heavy:3,0,3:180:bare:0:on', 'standard:0,0,0:180:armed:0:on'],
                 {(486, 327): (43, 29, 37), (486, 326): (59, 47, 51)}),
                # chi guarda sta dentro l'elmo, a 1 dai fianchi, e ne vede uno, texel (1; 0): non l'altro, che lo stesso
                # raggio incontra alle spalle nella riga sotto
                ("dentro l'elmo", '0,0,0,0,0', [armed], {(955, 80): (29, 19, 16)}),
                # due tute una dietro l'altra, nei due ordini: vince la vicina, texel (1; 1) = (110, 110, 40); della
                # lontana li' c'e' il (1; 2)
                ("la vicina, poi la lontana", front, [bare, 'heavy:0,0,2:180:bare:0:on'], {(472, 310): (80, 80, 29)}),
                ("la lontana, poi la vicina", front, ['heavy:0,0,2:180:bare:0:on', bare], {(472, 310): (80, 80, 29)})):
            shoot('punti.png', camera=camera, suits=suits)
            image = read_shot(path('punti.png'))
            expect(f'i punti calcolati a mano, {name}', points, {at: tuple(image[at[::-1]].tolist()) for at in points})
        expect('una tuta dietro la camera', 'pixel=0 sbagliati=0 riquadro=0x0+0+0',
               run('compare', 'sfondo.png', 'sfondo.png', camera=back, suits=['heavy:0,0,9:0:armed:0:on']))

        # La scena giusta contro se' stessa, poi un guasto alla volta nello scatto: i file o la tuta sbagliati. Due
        # tute: una accesa vista da davanti e una rotta e spenta vista da dietro.
        pair = ('heavy:-1.2,0,0:180:armed:0:on', 'heavy:1.2,0,0:0:armed:3:off')
        shoot('giusto.png', suits=pair)
        expect("la scena giusta contro se' stessa", 'sbagliati=0 riquadro=0x0+0+0',
               wrong(run('compare', 'giusto.png', 'sfondo.png', suits=pair)))
        for number, (name, files, suits) in enumerate((
                ('angoli dei cubi con il segno opposto', {'turn_x': -30, 'turn_z': -30}, pair),
                ("solo l'angolo su z opposto", {'turn_z': -30}, pair),
                ('gambe a 2 pixel dal centro e non a 1,9', {'legs': 0.1}, pair),
                ('atlante spostato di un texel', {'shift': 1}, pair),
                ('primario e secondario scambiati', {'regions': ('p2', 'p1')}, pair),
                ('nessuna passata delle luci', {'glow': False}, pair),
                ('luci spente non scurite', {}, (pair[0], pair[1].replace('off', 'on'))),
                ('scala 2,95 e non 3', {'zoom': 2.95 / 3}, pair),
                ('stato 3 disegnato come stato 0', {}, (pair[0], pair[1].replace(':3:', ':0:'))),
                ('occhi di un altro colore', {'eye': (200, 230, 255)}, pair))):
            shoot('guasto.png', suits=suits,
                  assets=small_suit(path(f'guasto-{number}'), **files) if files else path('giusta'))
            count = int(re.search('sbagliati=([0-9]+)', run('compare', 'guasto.png', 'sfondo.png', suits=pair))[1])
            expect(name, f'piu\' di {REF_MAX} pixel sbagliati', f'piu\' di {REF_MAX} pixel sbagliati'
                   if count > REF_MAX else f'{count} pixel sbagliati')

        # Le tolleranze e il rettangolo, su scatti ritoccati a mano: una riga alta 20 pixel nel cielo, un blocco sul
        # busto, che nello schermo va da 449 a 511 e da 289 a 351.
        def paint(source, name, rect, colour):
            image = read_shot(path(source))
            image[read_rect(rect)] = colour
            write_image(path(name), image)

        shoot('nudo.png', suits=[bare])
        paint('sfondo.png', 'riga-sfondo.png', '1x20+100+100', (120, 170, 219))
        for name, column, blue, want in (
                ('un colore a 10 livelli di distanza e\' uguale', 100, 220, 'sbagliati=0 riquadro=0x0+0+0'),
                ('a 11 livelli e\' un altro colore', 100, 219, 'sbagliati=20 riquadro=1x20+100+100')):
            paint('nudo.png', 'riga.png', f'1x20+{column}+100', (120, 170, blue))
            expect(name, want, wrong(run('compare', 'riga.png', 'sfondo.png', suits=[bare])))
        expect('una riga che manca nello scatto', 'sbagliati=20 riquadro=1x20+100+100',
               wrong(run('compare', 'nudo.png', 'riga-sfondo.png', suits=[bare])))
        for name, column, want in (('una riga spostata di un pixel', 101, 'sbagliati=0 riquadro=0x0+0+0'),
                                   ('una riga spostata di due', 102, 'sbagliati=40 riquadro=3x20+100+100')):
            paint('nudo.png', 'riga.png', f'1x20+{column}+100', (120, 170, 219))
            expect(name, want, wrong(run('compare', 'riga.png', 'riga-sfondo.png', suits=[bare])))
        paint('nudo.png', 'blocco.png', '30x20+465+310', (255, 0, 255))
        expect('un blocco dentro il busto', 'sbagliati=600 riquadro=30x20+465+310',
               wrong(run('compare', 'blocco.png', 'sfondo.png', suits=[bare])))
        for name, shot, want in (('il blocco in un rettangolo', 'blocco.png', 'sbagliati=50 riquadro=10x5+465+310'),
                                 ('lo scatto senza la tuta', 'sfondo.png', 'sbagliati=200 riquadro=20x10+455+305')):
            expect(name, f'pixel=200 {want}',
                   run('compare', shot, 'sfondo.png', suits=[bare], more=('--rect', '20x10+455+305')))

        # Le luci: da davanti si vede solo l'occhio, un quadrato di 16 pixel per lato, da (472; 265) a (487; 280).
        shoot('acceso.png', suits=[armed])
        shoot('spento.png', suits=[armed.replace('on', 'off')])
        # rossi per la misura luci i primi due, uno scuro; non il rosso quasi nero, l'arancio e il magenta
        write_image(path('macchie.png'), read_shot(path('acceso.png')))
        for x, colour in ((100, RED), (200, (90, 10, 10)),
                          (300, (45, 5, 5)), (400, (200, 120, 30)), (500, (200, 0, 200))):
            paint('macchie.png', 'macchie.png', f'10x5+{x}+100', colour)
        for name, shift in (('uno.png', 1), ('due.png', 2)):
            write_image(path(name), np.roll(read_shot(path('acceso.png')), shift, axis=1))
        for name, shot, suit, more, want in (
                ('luci accese', 'acceso.png', armed, (), 'attesi=256 luci=256 fuori=0 mancanti=0'),
                ('luci accese, mezzo occhio', 'acceso.png', armed, ('--rect', '8x16+472+265'),
                 'attesi=128 luci=128 fuori=0 mancanti=0'),
                ('luci che mancano', 'spento.png', armed, (), 'attesi=256 luci=0 fuori=0 mancanti=256'),
                ('luci che non dovrebbero esserci', 'acceso.png', armed.replace('on', 'off'), (),
                 'attesi=0 luci=256 fuori=256 mancanti=0'),
                ('macchie rosse altrove', 'macchie.png', armed, (), 'attesi=256 luci=356 fuori=100 mancanti=0'),
                ('luci spostate di un pixel', 'uno.png', armed, (), 'attesi=256 luci=256 fuori=0 mancanti=0'),
                ('luci spostate di due', 'due.png', armed, (), 'attesi=256 luci=256 fuori=16 mancanti=16')):
            expect(name, want, run('lights', shot, suits=[suit], more=more))
        expect("un occhio rosso che la maschera non accende", 'attesi=0 luci=256 fuori=256 mancanti=0',
               run('lights', 'acceso.png', suits=[armed], assets=small_suit(path('spenta'), glow=False)))

        # Gli errori: uscita 2 e che cosa non va.
        write_image(path('piccolo.png'), np.zeros((54, 96, 3)))
        with open(path('vuoto.png'), 'w', encoding='utf-8'):
            pass
        small_suit(path('storta'))
        with open(path('storta/geo/exoframe_heavy.geo.json'), encoding='utf-8') as source:
            text = source.read()
        with open(path('storta/geo/exoframe_heavy.geo.json'), 'w', encoding='utf-8') as out:
            out.write(text.replace('"size"', '"inflate": 0.5, "size"', 1))
        for name, want, got in (
                ('uno scatto illeggibile', "lo scatto 'vuoto.png' non si legge come immagine",
                 run('compare', 'vuoto.png', 'sfondo.png', suits=[bare])),
                ('uno scatto di un\'altra grandezza', "lo scatto 'piccolo.png' e' 96x54, non 960x540",
                 run('lights', 'piccolo.png', suits=[bare])),
                ('una camera senza inclinazione',
                 "camera '1,2,3,4': si scrive X,Y,Z,IMBARDATA,INCLINAZIONE (per esempio 0.5,-60,-8.5,0,0)",
                 run('compare', 'nudo.png', 'sfondo.png', camera='1,2,3,4', suits=[bare])),
                ('uno stato che non c\'e\'', f"tuta 'heavy:0,0,0:180:armed:4:on': si scrive {SUIT_FORM}",
                 run('compare', 'nudo.png', 'sfondo.png', suits=['heavy:0,0,0:180:armed:4:on'])),
                ('un rettangolo fuori dallo scatto', "rettangolo '20x20+950+0' vuoto o fuori dallo scatto 960x540",
                 run('compare', 'nudo.png', 'sfondo.png', suits=[bare], more=('--rect', '20x20+950+0'))),
                ('nessuna tuta', '--suit vuole almeno una tuta', run('compare', 'nudo.png', 'sfondo.png')),
                ('un solo scatto', 'compare vuole lo scatto e lo sfondo, poi le opzioni',
                 run('compare', 'nudo.png', suits=[bare])),
                ('una geometria che non sa disegnare',
                 "la geometria 'storta/geo/exoframe_heavy.geo.json': un cubo di frameBody ha 'inflate', che questo "
                 'riferimento non sa disegnare',
                 run('compare', 'nudo.png', 'sfondo.png', suits=[bare], assets=path('storta')))):
            expect(name, f'ERRORE: {want} (uscita 2)', got)
        expect('un riferimento che non si scrive', "ERRORE: l'immagine 'manca/x.png' non si scrive (uscita 1)",
               run('compare', 'nudo.png', 'sfondo.png', suits=[bare], more=('--out', path('manca/x.png'))))

    if failed:
        raise Failure(f'selftest: {failed} casi su {cases} diversi dagli attesi', code=1)
    return f'OK suit_reference: {cases} casi'


def main():
    if not shutil.which('convert'):
        print('ERRORE: manca il programma convert (ImageMagick 6)', file=sys.stderr)
        return 2
    try:
        print(selftest() if sys.argv[1:] == ['--selftest'] else measure(sys.argv[1:]))
    except Failure as failure:
        if failure.usage:
            print(USAGE, file=sys.stderr)
        print(f'ERRORE: {failure}', file=sys.stderr)
        return failure.code
    return 0


if __name__ == '__main__':
    sys.exit(main())
