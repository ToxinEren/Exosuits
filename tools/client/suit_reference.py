#!/usr/bin/env python3
"""Le tute disegnate dai file del repository, contro uno scatto del client vero (design exoframe pesante §14.9).

Legge la geometria, l'atlante e la maschera luminosa del repository, disegna le tute nella posa di un telaio piazzato,
chiuse o aperte, con la camera e la luce del gioco, e dice quanti pixel dello scatto non tornano. Conta, non giudica,
come arm_measure.sh.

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
      Disegna una tuta piccola, scritta in una cartella temporanea: colori noti in punti calcolati a mano, chiusa e
      aperta, i pezzi che mancano, un guasto alla volta, le tolleranze, le luci e gli errori.

Una <tuta> si scrive <heavy|standard>:X,Y,Z:IMBARDATA:<bare|armed[-<pezzo>]...>:<stato 0-3>:<on|off>[:<apertura>
[:<moduli>]]: il pesante o il telaio di oggi, i piedi, dove guarda, senza pezzi o con tutti tranne quelli nominati, lo
stato visivo dei pezzi, le luci accese o spente, quanto e' aperta, i moduli montati. X,Y,Z sono i piedi, per la tuta e
per chi guarda, come nel /tp delle sequenze; chi guarda sta in piedi e non nel pesante. Con --rect si contano i soli
pixel del rettangolo; il riquadro resta nelle coordinate dello scatto intero, ed e' 0x0+0+0 se e' vuoto.

Un pezzo nominato manca: armed-helmet e' un telaio senza elmo, armed-torso-left_arm senza torso ne' braccio sinistro. I
nomi sono helmet, torso, right_arm, left_arm, right_leg e left_leg. L'apertura va da 0, chiusa come senza il campo, a
100, tutta aperta attorno a chi entra (design M4 §23.4): di quanto si muovono l'elmo e le braccia lo dice
tools/art/designs/suit_opening.json, letto a ogni avvio.

I moduli (design moduli §15) si scrivono uno dopo l'altro con un + in mezzo: jetpack, night_vision, blade_right,
blade_left, e servos e shockwave, che vanno sulle due gambe. Ognuno vuole montato il suo pezzo, e si disegna a riposo:
lama dentro, nessuna fiamma. Da solo funziona, con le spie accese; con -off in fondo non funziona, e sono spente. Il
visore sta dentro l'elmo e si vede solo acceso, che si scrive night_vision-lit: spento e' come se non ci fosse.

Due colori sono uguali se nessun canale dista piu' del 4 % del fondo scala, la soglia di arm_measure.sh. Un pixel e'
sbagliato se il suo colore nello scatto non e' quello di nessuno dei nove pixel li' attorno nel riferimento, o il
contrario: il gioco arrotonda i bordi inclinati a modo suo. La stessa tolleranza vale per fuori e mancanti.

Che cosa non vede: un errore nei file della grafica o nei numeri dell'apertura, perche' li legge (la grafica la provano
i test e tools/check_art.sh); una tuta indossata, che si muove; cio' che sta davanti alle tute, perche' le disegna
davanti a tutto; quale di due facce sullo stesso piano disegna il gioco, che dipende dall'ordine in cui GeckoLib tiene
le ossa: qui vince la prima del file.

Gli scatti sono quelli di client_shot.sh, 960x540, con EXO_SHOT_PLAIN_VIEW=true: l'ombra delle tute per terra il
riferimento non la disegna. Uscite: 0 con una riga su stdout; 1 un riferimento che non si scrive o una prova del
selftest non riuscita; 2 uso sbagliato, uno scatto, un file della grafica o quello dell'apertura che non si legge o non
torna, ImageMagick (convert) o numpy che mancano. Ogni errore stampa su stderr una riga "ERRORE: ...".
"""
import copy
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
SUIT_FORM = ('<heavy|standard>:X,Y,Z:IMBARDATA:<bare|armed[-<pezzo>]...>:<stato 0-3>:<on|off>[:<apertura 0-100>'
             '[:<modulo>[-off|-lit][+<modulo>...]]], con '
             "<pezzo> helmet, torso, right_arm, left_arm, right_leg o left_leg, ognuno al piu' una volta, e <modulo> "
             "jetpack, night_vision (il solo che puo' avere -lit), blade_right, blade_left, servos o shockwave, ognuno "
             "al piu' una volta e con il suo pezzo montato")

ASSETS = os.path.normpath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'src', 'main',
                                       'resources', 'assets', 'redstone_exoframes'))
FILES = {'heavy': 'exoframe_heavy', 'standard': 'exoframe'}
MODULE_FILES = {'heavy': 'exoframe_heavy_modules', 'standard': 'exoframe_modules'}
OPENING = os.path.normpath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'art', 'designs',
                                        'suit_opening.json'))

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

# I nomi delle ossa di compat/SuitBones, e le dita e il pollice del pesante, figli del telaio del loro braccio (design
# exoframe pesante §16). Quelle del telaio si vedono sempre, quelle di un pezzo solo nel suo stato, le decalcomanie mai
# (compat/client/SuitBoneRules).
BONE = re.compile(r'(?:armor|frame)(?:Head|Body|RightArm|LeftArm|RightLeg|LeftLeg)'
                  r'|frame(?:Right|Left)Arm_(?:fingers|thumb)'
                  r'|piece(?:Helmet|Torso|RightArm|LeftArm|RightLeg|LeftLeg)_'
                  r'(?:s(?P<state>[0-3])_(?P<region>p1|p2|n)|(?P<decal>decal))')
ALWAYS = -1
# I sei pezzi: i nomi di core/armor/PieceSlot, che usa chi descrive una tuta, e come compaiono in quelli delle ossa.
PIECES = {'helmet': 'Helmet', 'torso': 'Torso', 'right_arm': 'RightArm', 'left_arm': 'LeftArm',
          'right_leg': 'RightLeg', 'left_leg': 'LeftLeg'}

# I moduli, come li scrive chi descrive una tuta: come cominciano le loro ossa (compat/ModuleBones) e i pezzi che
# vogliono montati.
MODULES = {'jetpack': (('moduleJetpack',), ('Torso',)), 'night_vision': (('moduleNightVision',), ('Helmet',)),
           'blade_right': (('moduleBladeRight',), ('RightArm',)), 'blade_left': (('moduleBladeLeft',), ('LeftArm',)),
           'servos': (('moduleServos',), ('RightLeg', 'LeftLeg')),
           'shockwave': (('moduleShockwave',), ('RightLeg', 'LeftLeg'))}
MODULE_BONE = re.compile(r'module(?:Jetpack(?:_flame(?:Right|Left))?|NightVision(?:_visor)?|Blade(?:Right|Left)'
                         r'(?:_edge2?)?|Shockwave(?:Right|Left)(?:_ram)?|Servos(?:Right|Left)(?:_wheel)?)')
FLAME, VISOR = '_flame', '_visor'  # le parti che a riposo non si vedono, e quella che si vede solo a visore acceso
# compat/client/ModuleBoneRules: quanto resta del colore di un modulo, per lo stato del suo pezzo
WEAR = {'standard': (1.0, 0.77, 0.56, 0.31), 'heavy': (1.0, 0.8, 0.59, 0.45)}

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

    FILES = FILES

    def __init__(self, assets, build):
        name = self.FILES[build]
        path = os.path.join(assets, 'geo', f'{name}.geo.json')
        try:
            with open(path, encoding='utf-8') as source:
                geometry = json.load(source)['minecraft:geometry'][0]
            size = geometry['description']['texture_width'], geometry['description']['texture_height']
            bones = {bone['name']: bone for bone in geometry['bones']}
            faces = [face for bone in geometry['bones'] for face in self.faces(bone, bones, f"la geometria '{path}'")]
        except (OSError, ValueError, LookupError, TypeError, AttributeError) as error:
            raise Failure(f"la geometria '{path}' non si legge: {error}") from None
        if not faces:
            raise Failure(f"la geometria '{path}' non ha cubi")
        # il nome dell'osso e il suo perno, il vertice da cui partono i due lati, i lati, la normale, le UV (u ai capi
        # del primo, v a quelli del secondo), la tinta e lo stato in cui l'osso si vede
        (self.bone, self.hinge, self.corner, self.across, self.down, self.normal, self.uv, self.tint,
         self.state) = map(np.array, zip(*faces))
        texture = os.path.join(assets, 'textures', 'entity', name)
        self.atlas = read_image(f'{texture}.png', "l'atlante", size)
        self.mask = read_image(f'{texture}_glowmask.png', 'la maschera', size)

    @staticmethod
    def faces(bone, bones, where):
        """Le facce di un osso della geometria; bones sono tutte le sue, per nome. Un figlio del telaio ha il perno di
        suo padre: quando la tuta si apre gira con lui."""
        inside = bone.get('parent', '').startswith('frame')
        return bone_faces(bone, where, top=bones[bone['parent']] if inside else None)

    def faces_of(self, bones):
        """Quali facce sono di un osso il cui nome comincia con uno di quelli di bones, una tupla anche vuota."""
        return np.array([name.startswith(bones) for name in self.bone])

    def look(self, suit):
        """Come si vede la tuta: le facce che si vedono, e per ogni faccia la tinta, quella delle sue luci, se sono
        accese e se hanno il colore pieno, senza ombreggiatura."""
        shown = (self.state == ALWAYS) | (self.faces_of(suit.pieces) & (self.state == suit.state))
        everywhere = np.ones(len(self.bone), bool)
        return shown, self.tint, self.tint, everywhere & suit.lit, everywhere & False


class Modules(Model):
    """I moduli di una corporatura, a riposo (design moduli §15.5)."""

    FILES = MODULE_FILES

    @staticmethod
    def faces(bone, bones, where):
        """Le facce di un osso dei moduli, con il perno e lo spostamento di quello di primo livello che lo porta: quando
        la tuta si apre si muove con il suo pezzo, che ha lo stesso perno."""
        if not BONE.fullmatch(bone['name']) and not MODULE_BONE.fullmatch(bone['name']):
            raise Failure(f"{where}: l'osso {bone['name']} non e' uno dei moduli")
        top = bone
        while 'parent' in top:
            top = bones[top['parent']]
        return bone_faces({**bone, 'name': 'frameBody'}, where, name=bone['name'], top=top)

    def look(self, suit):
        """I moduli montati, senza le fiamme, e il visore solo se e' acceso; il colore di un modulo si scurisce con il
        suo pezzo, quello delle sue luci no."""
        part = np.array([name.partition('_')[1] + name.partition('_')[2] for name in self.bone])
        visor = part == VISOR
        shown, lit = (np.zeros(len(self.bone), bool) for _ in range(2))
        for module, state in suit.modules.items():
            faces = self.faces_of(MODULES[module][0])
            shown |= faces & (~visor | (state == 'lit'))
            lit |= faces & (state != 'off')
        level = round(WEAR[suit.build][suit.state] * 255) / 255
        white = np.ones_like(self.tint)
        return shown & ~np.char.startswith(part, FLAME), white * level, white, lit, visor


def bone_faces(bone, where, name=None, top=None):
    """Le facce che un osso disegna, nell'ordine dei campi di Model; nessuna per una decalcomania. Il nome e l'osso di
    primo livello sono i suoi e quello del suo padre, se non si danno."""
    kind = BONE.fullmatch(bone['name'])
    if not kind:
        raise Failure(f"{where}: l'osso {bone['name']} non e' uno della mod")
    name = name or bone['name']
    known(bone, ('name', 'parent', 'pivot', 'cubes'), f"{where}: l'osso {name}")
    if kind['decal']:
        return
    tint = [(TINTS.get(kind['region'], WHITE) >> shift & 255) / 255 for shift in (16, 8, 0)]
    # nessun osso e' girato, quindi di padre in figlio passa solo lo spostamento
    top = top or {'name': bone.get('parent'), 'pivot': bone.get('pivot', (0, 0, 0))}
    pose = (LEGS.get(top['name'], 0.0), LIFT, 0.0)
    hinge = np.array(top['pivot'], float) * (-1, 1, 1) + pose
    for cube in bone.get('cubes', ()):
        known(cube, ('origin', 'size', 'uv', 'pivot', 'rotation'), f"{where}: un cubo di {name}")
        size = np.array(cube['size'], float)
        low = np.array(cube['origin'], float) * (-1, 1, 1) - (size[0], 0, 0)
        pivot = np.array(cube.get('pivot', (0, 0, 0)), float) * (-1, 1, 1)
        x, y, z = cube.get('rotation', (0, 0, 0))
        turn = rotation(2, z) @ rotation(1, -y) @ rotation(0, -x)
        for face, patch in cube['uv'].items():
            known(patch, ('uv', 'uv_size'), f"{where}: una faccia di {name}")
            normal, start, across, down = FACES[face]
            (u, v), (width, height) = patch['uv'], patch['uv_size']
            yield (name, hinge, turn @ (low + size * start - pivot) + pivot + pose, turn @ (size * across),
                   turn @ (size * down), turn @ normal, (u + width, u, v, v + height), tint,
                   int(kind['state'] or ALWAYS))


def known(item, keys, what):
    """Rifiuta cio' che qui non si sa disegnare, invece di disegnarlo sbagliato."""
    for key in item:
        if key not in keys:
            raise Failure(f"{what} ha '{key}', che questo riferimento non sa disegnare")


# --- l'apertura --------------------------------------------------------------------------------------------
# La tuta che si apre attorno a chi e' entrato (design M4 §23.4): l'elmo sale o va indietro, le braccia vanno in fuori
# e girano. Quanto e quando lo dice il file OPENING, con i numeri approvati dal proprietario e nessun altro: tempi in
# tick, spostamenti in pixel del modello, angoli in gradi. Un canale che una corporatura non ha resta fermo.

CHANNELS = ('helmet_up', 'helmet_back', 'arms_out', 'arms_turned')


def read_opening(path):
    """I numeri dell'apertura. Cio' che manca, che qui non si conosce o che non torna si rifiuta, come in una geometria:
    un pezzo lasciato fermo farebbe sembrare sbagliato uno scatto giusto."""
    where = f"l'apertura '{path}'"
    try:
        with open(path, encoding='utf-8') as source:
            numbers = json.load(source)
        shaped(numbers, {'ticks': 0.0, 'fully_open': 0.0, **dict.fromkeys(FILES, {})}, where)
        ticks = numbers['ticks']
        if not 0 < numbers['fully_open'] <= ticks:
            raise Failure(f"{where}: 'fully_open' non sta fra 0 e {ticks}")
        for build in FILES:
            parts, what = numbers[build], f'{where}, {build}'
            shaped(parts, {**dict.fromkeys(CHANNELS, {}), 'helmet_hinge': [0.0, 0.0], 'whole_arms': False}, what,
                   optional=CHANNELS if 'helmet_back' in parts else (*CHANNELS, 'helmet_hinge'))
            for name in CHANNELS:
                if name in parts:
                    channel = parts[name]
                    shaped(channel, {'amount': 0.0, 'open': [0.0, 0.0], 'close': [0.0, 0.0], 'snap': False},
                           f'{what}, {name}')
                    (start, top), (leave, end) = channel['open'], channel['close']
                    if not 0 <= start < top <= leave < end <= ticks:
                        raise Failure(f"{what}, {name}: le corse {channel['open']} e {channel['close']} non stanno in "
                                      f'fila fra 0 e {ticks}')
    except (OSError, ValueError, TypeError) as error:
        raise Failure(f"{where} non si legge: {error}") from None
    return numbers


def shaped(item, samples, what, optional=()):
    """Vuole in item le voci di samples, ognuna fatta come il suo esempio, e nessun'altra; quelle di optional possono
    mancare."""
    known(item, samples, what)
    for key, sample in samples.items():
        if key not in item:
            if key not in optional:
                raise Failure(f"{what} non ha '{key}'")
        elif not alike(item[key], sample):
            raise Failure(f"{what}: '{key}' non puo' essere {json.dumps(item[key])}")


def alike(value, sample):
    """Se un valore e' fatto come l'esempio: 0.0 sta per un numero qualunque, e una lista ne vuole altrettanti."""
    if isinstance(sample, float):
        return type(value) in (int, float) and math.isfinite(value)
    if isinstance(sample, list):
        return isinstance(value, list) and len(value) == len(sample) and all(map(alike, value, sample))
    return isinstance(value, type(sample))


def stroke(channel, tick):
    """Di quanto un canale e' lontano dal riposo a un tick: la corsa che apre parte e arriva piano, quella che chiude
    fa lo stesso oppure, con snap, accelera fino in fondo."""
    def done(start, end):
        return min(max((tick - start) / (end - start), 0), 1)

    def smooth(part):
        return part * part * (3 - 2 * part)

    closing = done(*channel['close'])
    return (channel['amount'] * smooth(done(*channel['open']))
            * (1 - (closing * closing if channel['snap'] else smooth(closing))))


def opened(model, numbers, suit):
    """Il modello con la tuta aperta di quanto dice suit: 0 e' chiusa, 100 il tick fully_open. Chiusa e' il modello
    com'e'; aperta una copia, perche' il modello e' di tutte le tute di quella corporatura. Un modulo si muove con il
    suo pezzo.

    Le facce che si muovono girano attorno al loro perno, normale compresa, e poi si spostano. LIFT, che e' della tuta
    intera e viene dopo, sta gia' nei vertici e nei perni, ed e' lo stesso.
    """
    if not suit.opening:
        return model
    build, tick = numbers[suit.build], numbers['fully_open'] * suit.opening / 100
    up, back, out, turned = (stroke(build[name], tick) if name in build else 0.0 for name in CHANNELS)
    helmet, hinge = model.faces_of(('pieceHelmet_', 'moduleNightVision')), model.hinge.copy()
    if 'helmet_hinge' in build:
        y, z = build['helmet_hinge']
        hinge[helmet] = 0.0, y + LIFT, z
    moves = [(helmet, rotation(0, back), (0.0, up, 0.0))]
    for side, away in (('RightArm', 1), ('LeftArm', -1)):
        arm = (f'piece{side}_', f'moduleBlade{side.removesuffix("Arm")}')
        if build['whole_arms']:
            arm += (f'frame{side}',)
        moves.append((model.faces_of(arm), rotation(2, away * turned), (away * out, 0.0, 0.0)))
    posed = copy.copy(model)
    posed.corner, posed.across, posed.down, posed.normal = (
        field.copy() for field in (model.corner, model.across, model.down, model.normal))
    for faces, turn, shift in moves:
        posed.corner[faces] = (model.corner[faces] - hinge[faces]) @ turn.T + hinge[faces] + shift
        for field in (posed.across, posed.down, posed.normal):
            field[faces] = field[faces] @ turn.T
    return posed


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
UNLIT = 0x38 / 255  # compat/impl/client/GeoSuitRenderer.UNLIT_RGB (design exoframe pesante §12.8)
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
    shown, *painted = model.look(suit)
    tint, glow, lit, full = (part[shown] for part in painted)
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
    light = np.where(glowing, np.where(lit[face], FULL_BRIGHT, UNLIT * DAYLIGHT), DAYLIGHT)
    light = light * np.where(glowing & full[face], 1, shade[face])
    colour = texel * np.where(glowing[:, None], glow[face], tint[face]) * light[:, None]
    return seen, nearest[seen], np.rint(colour), glowing


def draw_all(request, assets, opening):
    """Tutte le tute, con i loro moduli: dove ce n'e' una, il colore e se il texel e' acceso. In ogni pixel vince la
    tuta, o il modulo, piu' vicina."""
    depth, colour, lamp = np.full(H * W, np.inf), np.zeros((H * W, 3), np.int16), np.zeros(H * W, bool)
    models = {build: Model(assets, build) for build in {suit.build for suit in request.suits}}
    modules = {build: Modules(assets, build) for build in {suit.build for suit in request.suits if suit.modules}}
    numbers = read_opening(opening)
    for suit in request.suits:
        for model in (models[suit.build], *([modules[suit.build]] if suit.modules else [])):
            pixel, *drawn = draw(opened(model, numbers, suit), suit, request.camera)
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


def compare(request, assets, opening):
    """La riga di compare."""
    shot, empty = request.shots
    suit, colour, _ = draw_all(request, assets, opening)
    reference = np.where(suit[:, :, None], colour, empty)
    if request.out:
        write_image(request.out, reference)
    wrong = np.zeros((H, W), bool)
    wrong[request.rect] = (unmatched(shot, reference) | unmatched(reference, shot))[request.rect]
    return f'pixel={differ(reference, empty)[request.rect].sum()} sbagliati={wrong.sum()} riquadro={box(wrong)}'


def lights(request, assets, opening):
    """La riga di lights."""
    _, colour, lamp = draw_all(request, assets, opening)
    expected, seen = lamp & reddish(colour), reddish(request.shots[0])
    counts = (expected, seen, seen & ~around(expected), expected & ~around(seen))
    return ' '.join(f'{name}={count[request.rect].sum()}'
                    for name, count in zip(('attesi', 'luci', 'fuori', 'mancanti'), counts))


# --- argomenti ---------------------------------------------------------------------------------------------

NUMBER = r'(-?[0-9]+(?:\.[0-9]+)?)'
CAMERA = re.compile(','.join([NUMBER] * 5))
SUIT = re.compile(rf'(heavy|standard):{NUMBER},{NUMBER},{NUMBER}:{NUMBER}:(bare|armed(?:-(?:{"|".join(PIECES)}))*)'
                  r':([0-3]):(on|off)(?::(100|[1-9]?[0-9])(?::([a-z_+-]+))?)?')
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
        missing = found[6].split('-')[1:] if found else []
        if not found or len(set(missing)) < len(missing):
            raise Failure(f"tuta '{text}': si scrive {SUIT_FORM}")
        self.build = found[1]
        self.feet = [float(found[i]) for i in (2, 3, 4)]
        self.yaw = float(found[5])
        # le ossa dei pezzi montati, come cominciano
        self.pieces = tuple(f'piece{bone}_' for piece, bone in PIECES.items()
                            if found[6] != 'bare' and piece not in missing)
        self.state = int(found[7])
        self.lit = found[8] == 'on'
        self.opening = int(found[9] or 0)
        # i moduli, ognuno con quello che gli sta dopo il trattino: nulla, off o lit
        self.modules = {}
        for written in (found[10] or '').split('+') if found[10] else ():
            module, _, state = written.partition('-')
            if (module not in MODULES or module in self.modules or state not in ('', 'off', 'lit')
                    or state == 'lit' and module != 'night_vision' or written.endswith('-')
                    or not all(f'piece{piece}_' in self.pieces for piece in MODULES[module][1])):
                raise Failure(f"tuta '{text}': si scrive {SUIT_FORM}")
            self.modules[module] = state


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


def measure(words, assets=ASSETS, opening=OPENING):
    """La riga di un comando."""
    command = words[0] if words else ''
    if command == 'compare':
        return compare(Request(command, words[1:], 2, ('--camera', '--suit', '--rect', '--out')), assets, opening)
    if command == 'lights':
        return lights(Request(command, words[1:], 1, ('--camera', '--suit', '--rect')), assets, opening)
    raise Failure(f"comando sconosciuto '{command}' (compare, lights, --selftest)", usage=True)


# --- prove -------------------------------------------------------------------------------------------------

REF_MAX = 20  # i pixel sbagliati che un controllo ammette (m4p1_shots.sh): ogni guasto ne deve dare di piu'
SKY = (120, 170, 230)
RED = (214, 36, 24)  # il rosso acceso della tavolozza, 'red' in tools/art/paint.py
EYE, CELL = (0, 8), (4, 8)  # i due texel accesi della tuta piccola: u e v


def small_suit(folder, turn_x=30, turn_z=30, legs=0.0, zoom=1.0, regions=('p1', 'p2'), shift=0, glow=True, eye=RED,
               without=()):
    """Scrive in folder, come le risorse della mod, una tuta piccola: un busto, un cubo con il davanti sul suo stesso
    piano, due gambe, due aste che partono da y 6 girate una su x e una su z, due braccia piu' in alto, sotto le spalle
    vere, un elmo con un occhio davanti, un torso con una piastra bucata davanti e una cella dietro, una piastra davanti
    a ogni braccio e a ogni gamba, tutti negli stati 0 e 3, e una decalcomania che coprirebbe tutto. Gli argomenti sono
    i guasti, e without i pezzi che il file non ha. Un texel per pixel del modello; ogni cubo prende i colori da un
    quadrato di 8 texel dell'atlante, dove il rosso dice la colonna, il verde la riga e il blu il quadrato. Le due
    corporature sono uguali, ma il telaio di oggi ha 60 di blu in piu'."""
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
        'frameRightArm': ('RightArm', [cube(2, (-6, 14, -1), (2, 4, 2))]),
        'frameLeftArm': ('LeftArm', [cube(2, (4, 14, -1), (2, 4, 2))]),
        'pieceTorso_decal': ('Body', [cube(6, (-2, 4, -4), (4, 4, 1))]),
    }
    for state, tall, patch in ((0, 2, 4), (3, 1, 5)):
        cubes[f'pieceHelmet_s{state}_{regions[0]}'] = ('Head', [cube(3, (-1, 8, -1), (2, tall, 2))])
        cubes[f'pieceHelmet_s{state}_n'] = ('Head', [cube(EYE, (-0.5, 8.5, -2), (1, 1, 1))])
        cubes[f'pieceTorso_s{state}_{regions[1]}'] = ('Body', [cube(patch, (-1, 5, -2), (2, 2, 1))])
        cubes[f'pieceTorso_s{state}_n'] = ('Body', [cube(CELL, (-0.5, 5.5, 1), (1, 1, 1))])
        for side, arm, leg in (('Right', -6, -2.5), ('Left', 4, 1.5)):
            cubes[f'piece{side}Arm_s{state}_{regions[0]}'] = (f'{side}Arm', [cube(3, (arm, 14, -2), (2, 2, 1))])
            cubes[f'piece{side}Leg_s{state}_{regions[1]}'] = (f'{side}Leg', [cube(patch, (leg, 1.5, -2), (1, 1, 1))])
    pivots = {'Head': (0, 24, 0), 'Body': (0, 24, 0), 'RightArm': (-5, 22, 0), 'LeftArm': (5, 22, 0),
              'RightLeg': (-2, 12, 0), 'LeftLeg': (2, 12, 0)}
    bones = [{'name': f'armor{part}', 'pivot': pivot} for part, pivot in pivots.items()]
    missing = tuple(f'piece{piece}_' for piece in without)
    bones += [{'name': name, 'parent': f'armor{part}', 'pivot': pivots[part], 'cubes': made}
              for name, (part, made) in cubes.items() if not name.startswith(missing)]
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


LAMP, LENS, PLATE = (0, 0), (4, 0), (8, 0)  # i quadrati dell'atlante dei moduli piccoli, e i colori
GREEN, GREY = (70, 226, 96), (100, 120, 140)


def small_modules(folder, boxes):
    """Aggiunge ai file di folder, quelli di small_suit, i moduli delle due corporature: ogni osso di boxes, per nome,
    con il suo padre e una scatola, origine, misure e quadrato dell'atlante, o None per nessuna. Il quadrato LAMP ha una
    spia nel primo texel, LENS e' una lente, PLATE una piastra. Le altre ossa dei moduli non ci sono."""
    pivots = {'armorHead': (0, 24, 0), 'armorBody': (0, 24, 0), 'armorRightArm': (-5, 22, 0),
              'armorLeftArm': (5, 22, 0), 'armorRightLeg': (-2, 12, 0), 'armorLeftLeg': (2, 12, 0)}
    bones = [{'name': name, 'pivot': pivot} for name, pivot in pivots.items()]
    for name, (parent, made) in boxes.items():
        bone = {'name': name, 'parent': parent, 'pivot': (1, 2, 3)}
        if made:
            origin, (width, height, depth), (u, v) = made
            spans = {'north': (width, height), 'south': (width, height), 'east': (depth, height),
                     'west': (depth, height), 'up': (width, depth), 'down': (width, depth)}
            bone['cubes'] = [{'origin': origin, 'size': (width, height, depth),
                              'uv': {face: {'uv': [u, v], 'uv_size': list(span)} for face, span in spans.items()}}]
        bones.append(bone)
    geometry = {'minecraft:geometry': [{'description': {'texture_width': 16, 'texture_height': 16}, 'bones': bones}]}
    atlas = np.zeros((16, 16, 4))
    atlas[:, :] = (*GREY, 255)
    atlas[LAMP[1], LAMP[0]] = (*RED, 255)
    atlas[:, LENS[0]:PLATE[0]] = (*GREEN, 255)
    mask = np.where((atlas[:, :, :3] == GREY).all(axis=2, keepdims=True), 0, atlas)
    for name in MODULE_FILES.values():
        with open(os.path.join(folder, 'geo', f'{name}.geo.json'), 'w', encoding='utf-8') as out:
            json.dump(geometry, out)
        texture = os.path.join(folder, 'textures', 'entity', name)
        write_image(f'{texture}.png', atlas)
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

        def run(command, *shots, camera='0,0,-4.5,0,0', suits=(), more=(), assets=path('giusta'), opening=OPENING):
            """La riga di un comando, o il suo errore con l'uscita in fondo."""
            try:
                return measure([command, *map(path, shots), '--camera', camera, '--suit', *suits, *more], assets,
                               opening)
            except Failure as failure:
                return f'ERRORE: {failure} (uscita {failure.code})'.replace(folder + os.sep, '')

        def shoot(name, behind='sfondo.png', **scene):
            """Lo scatto che il gioco farebbe della scena: e' il riferimento, scritto da --out."""
            line = run('compare', behind, behind, more=('--out', path(name)), **scene)
            if line.startswith('ERRORE'):  # senza, resterebbe lo scatto di prima con lo stesso nome
                raise Failure(f'selftest: {name} non si disegna: {line}', code=1)

        def wrong(line):
            """La riga di compare senza i pixel della tuta."""
            return line.partition(' ')[2]

        def differing(one, other):
            """Quanti pixel di due scatti non sono uguali, nemmeno di un livello."""
            return int(np.any(read_shot(path(one)) != read_shot(path(other)), axis=2).sum())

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
                ("la lontana, poi la vicina", front, ['heavy:0,0,2:180:bare:0:on', bare], {(472, 310): (80, 80, 29)}),
                # L'apertura (design M4 §23.4), con i numeri approvati. Il telaio di oggi, tutto aperto: un suo pixel
                # e' 8,47 dello schermo a z -1 e 8,66 a z -2. L'elmo e' salito di 2, e la prima riga del suo davanti,
                # la 327 del caso di sopra, e' la 310; l'occhio, che stava fra 332,67 e 341,33, sta fra 315,36 e
                # 324,02. La piastra del braccio destro, girata di 12 gradi attorno a (5; 22) e portata 2,5 in fuori,
                # ha un angolo in (395,81; 273,47) e quello opposto in (409,15; 294,01): appena dentro ci sono i suoi
                # texel (0; 0) e (1; 1), (90, 90, 160) e (110, 110, 160), appena fuori il cielo; la sinistra e' allo
                # specchio, ma con il texel (1; 0) in fuori. Il braccio del telaio non si muove, e si vede dove la
                # piastra lo copriva, texel (0; 3), (90, 150, 140). La piastra del torso e' dov'era, texel (1; 0),
                # (110, 90, 180)
                ("il telaio di oggi, aperto", front, ['standard:0,0,0:180:armed:0:on:100'],
                 {(486, 310): (43, 29, 37), (486, 309): (59, 47, 51), (480, 320): (156, 26, 18), (480, 337): SKY,
                  (396, 274): (35, 29, 37), (395, 272): SKY, (408, 292): (43, 35, 37), (409, 294): SKY,
                  (563, 274): (43, 29, 37), (430, 291): (66, 109, 102), (480, 356): (23, 20, 44)}),
                # il pesante, tutto aperto: la cima dell'elmo va indietro, 25 gradi attorno a (y 26,5; z 1), e quello
                # della tuta piccola, che sta tutto piu' in basso, viene avanti e sale: l'occhio comincia a 197,01, e
                # dov'era c'e' il cielo. Il davanti guarda un po' in su, e la luce e' 0,9127: sull'occhio, e sul texel
                # (0; 1) dell'elmo, (90, 110, 100). Il braccio va tutto insieme, 15 gradi attorno a (5; 22) e 1 in
                # fuori: la piastra ha un angolo in (340,81; 151,33) e quello opposto in (363,92; 191,35), il telaio
                # ha il suo in (354,58; 125,87), texel (0; 0), (90, 90, 80), e non e' piu' in (416; 133). Il fianco di
                # dentro del telaio, texel (1; 2), (110, 130, 80), girato verso terra non prende piu' nessuna delle
                # due luci: 0,4 e non 0,4970
                ("il pesante, aperto", front, ['heavy:0,0,0:180:armed:0:on:100'],
                 {(480, 197): (193, 32, 22), (480, 196): SKY, (458, 237): (44, 43, 29), (480, 273): SKY,
                  (341, 152): (35, 29, 23), (340, 150): SKY, (362, 190): (43, 35, 23), (618, 152): (43, 29, 23),
                  (355, 127): (66, 66, 58), (354, 124): SKY, (416, 133): SKY, (604, 127): (80, 66, 58),
                  (380, 170): (43, 51, 31), (480, 308): (23, 20, 29)}),
                # lo stesso girato di 30 gradi verso ovest: l'apertura e' della tuta, e gira con lei. Il davanti
                # dell'occhio, con la luce a 0,8275, ha un angolo in (567,85; 200,91); il fianco di fuori del braccio
                # destro, texel (0; 1), (90, 110, 80), prende 0,7707; la piastra sinistra, con 0,6456, ha l'angolo di
                # fuori in (594,85; 170,43), texel (1; 0), (110, 90, 100)
                ("il pesante aperto, di tre quarti", front, ['heavy:0,0,0:150:armed:0:on:100'],
                 {(569, 203): (175, 29, 20), (346, 138): (68, 83, 61), (594, 172): (38, 25, 20), (596, 170): SKY}),
                # di nuovo dritto, e nudo: il braccio del telaio va anche senza la piastra, e dov'era lei si vede il suo
                # texel (1; 3), (110, 150, 80)
                ("il pesante nudo, aperto", front, ['heavy:0,0,0:180:bare:0:on:100'],
                 {(355, 127): (66, 66, 58), (362, 190): (80, 109, 58), (341, 152): SKY, (416, 133): SKY}),
                # a 50, il tick 2,5: l'elmo di oggi e' salito di 1,8519 (di 1,6667 se la corsa fosse diritta), e
                # l'occhio sta fra 316,64 e 325,30; la piastra e' gia' tutta in fuori ma girata di 1,875 gradi, e il
                # suo lato di fuori va da 404,73 in alto a 404,16 in basso
                ("il telaio di oggi, a meta'", front, ['standard:0,0,0:180:armed:0:on:50'],
                 {(480, 317): (156, 26, 18), (480, 325): (43, 35, 37), (404, 277): SKY, (404, 290): (35, 35, 37)}),
                # il pesante: l'elmo indietro di 17,09 gradi, con la luce a 0,8671 e l'occhio che comincia a 230,23,
                # sotto una riga dell'elmo; il braccio del telaio, girato di 4,746 gradi, ha l'angolo in (365,14;
                # 130,55)
                ("il pesante, a meta'", front, ['heavy:0,0,0:180:armed:0:on:50'],
                 {(480, 231): (183, 31, 21), (480, 229): (51, 33, 27), (365, 131): (66, 66, 58), (364, 131): SKY})):
            shoot('punti.png', camera=camera, suits=suits)
            image = read_shot(path('punti.png'))
            expect(f'i punti calcolati a mano, {name}', points, {at: tuple(image[at[::-1]].tolist()) for at in points})
        expect('una tuta dietro la camera', 'pixel=0 sbagliati=0 riquadro=0x0+0+0',
               run('compare', 'sfondo.png', 'sfondo.png', camera=back, suits=['heavy:0,0,9:0:armed:0:on']))

        # L'apertura, pixel per pixel. A 0 la tuta e' quella senza il campo, e a 100 resta ferma quella che non ha nulla
        # da muovere: un telaio di oggi nudo, o uno di cui il file dei numeri non dice nulla.
        closed = ('standard:-1.2,0,0:180:armed:0:on', 'heavy:1.2,0,0:180:armed:0:on')
        for name, opening in (('chiuse.png', ''), ('zero.png', ':0'), ('aperte.png', ':100')):
            shoot(name, suits=[suit + opening for suit in closed])
        expect('aperte a 0, pixel diversi da due tute chiuse', 0, differing('zero.png', 'chiuse.png'))
        expect('aperte a 100, non sono due tute chiuse', True, differing('aperte.png', 'chiuse.png') > 0)
        for name, opening in (('nudo chiuso.png', ''), ('nudo aperto.png', ':100')):
            shoot(name, suits=['standard:0,0,0:180:bare:0:on' + opening])
        expect('il telaio di oggi nudo, aperto a 100: pixel diversi da uno chiuso', 0,
               differing('nudo aperto.png', 'nudo chiuso.png'))
        with open(path('fermi.json'), 'w', encoding='utf-8') as out:
            json.dump({**read_opening(OPENING), **{build: {'whole_arms': True} for build in FILES}}, out)
        shoot('ferme.png', suits=[suit + ':100' for suit in closed], opening=path('fermi.json'))
        expect('aperte a 100 con un file senza canali, pixel diversi da due tute chiuse', 0,
               differing('ferme.png', 'chiuse.png'))
        # Le tute di una corporatura hanno un modello solo, e ognuna la sua apertura: una aperta accanto a una chiusa,
        # per corporatura, danno gli stessi pixel di quando si disegnano una per volta, sullo scatto delle altre.
        row = ('standard:-4.2,0,0:180:armed:0:on:100', 'standard:-2,0,0:180:armed:0:on',
               'heavy:0.6,0,0:180:armed:0:on', 'heavy:3.6,0,0:180:armed:0:on:100')
        write_image(path('una per volta.png'), np.full((H, W, 3), SKY))
        for suit in row:
            shoot('una per volta.png', behind='una per volta.png', suits=[suit])
        for name, suits in (("prima quella di oggi aperta", row), ('prima il pesante aperto', row[::-1])):
            shoot('insieme.png', suits=suits)
            expect(f'due aperte e due no, {name}: pixel diversi da una per volta', 0,
                   differing('insieme.png', 'una per volta.png'))
        # I vertici tutti aperti, al decimillesimo di pixel del modello: di ogni osso quello del davanti con la x piu'
        # bassa e la y piu' alta. I 16 millesimi di LIFT sono della tuta intera e vengono dopo: girati con l'elmo del
        # pesante ne sposterebbero la z di 68 decimillesimi.
        for build, corners in (
                ('standard', {'pieceHelmet_s0_p1': (-1, 12.016, -1), 'pieceHelmet_s3_n': (-0.5, 11.516, -2),
                              'pieceRightArm_s0_p1': (7.7693, 15.9392, -2),
                              'pieceRightArm_s3_p1': (7.7693, 15.9392, -2),
                              'pieceLeftArm_s0_p1': (-9.7256, 16.355, -2), 'frameRightArm': (4, 18.016, -1),
                              'frameLeftArm': (-6, 18.016, -1), 'pieceTorso_s0_p2': (-1, 7.016, -2)}),
                ('heavy', {'pieceHelmet_s0_p1': (-1, 12.4072, -7.7858), 'pieceHelmet_s3_n': (-0.5, 12.3766, -8.9034),
                           'pieceRightArm_s0_p1': (6.587, 15.9616, -2), 'pieceRightArm_s3_p1': (6.587, 15.9616, -2),
                           'pieceLeftArm_s0_p1': (-8.5188, 16.4793, -2), 'frameRightArm': (6.0694, 17.8935, -1),
                           'frameLeftArm': (-8.0012, 18.4111, -1), 'pieceTorso_s0_p2': (-1, 7.016, -2)})):
            suit = Suit(f'{build}:0,0,0:180:armed:0:on:100')
            model = opened(Model(path('giusta'), build), read_opening(OPENING), suit)
            expect(f'i vertici di {build}, tutti aperti', corners,
                   {bone: tuple(np.round(model.corner[model.bone == bone][0], 4).tolist()) for bone in corners})
        # La corsa di un pezzo, con conti che tornano esatti: 3x^2 - 2x^3 per aprirsi, e per chiudersi lo stesso oppure
        # x^2, se sbatte; ferma prima, fra l'una e l'altra e dopo.
        for name, snap, want in (('che si richiude piano', False, [0, 0, 1.25, 4, 8, 8, 6.75, 4, 1.25, 0, 0]),
                                 ('che sbatte', True, [0, 0, 1.25, 4, 8, 8, 7.5, 6, 3.5, 0, 0])):
            channel = {'amount': 8, 'open': [1, 5], 'close': [7, 11], 'snap': snap}
            expect(f'la corsa di un pezzo {name}', want,
                   [stroke(channel, tick) for tick in (0, 1, 2, 3, 5, 7, 8, 9, 10, 11, 12)])

        # I pezzi che mancano, uno alla volta e poi due in un ordine e nell'altro: la tuta disegnata dai file in cui le
        # ossa di quei pezzi non ci sono, pixel per pixel, e non la tuta intera. Il braccio del telaio resta.
        shoot('intera.png', suits=[armed])
        for number, (without, looks) in enumerate((
                (['Helmet'], ['armed-helmet']), (['Torso'], ['armed-torso']),
                (['RightArm'], ['armed-right_arm']), (['LeftArm'], ['armed-left_arm']),
                (['RightLeg'], ['armed-right_leg']), (['LeftLeg'], ['armed-left_leg']),
                (['Torso', 'LeftArm'], ['armed-torso-left_arm', 'armed-left_arm-torso']))):
            shoot('senza.png', suits=[armed], assets=small_suit(path(f'senza-{number}'), without=without))
            for look in looks:
                shoot('meno.png', suits=[armed.replace('armed', look)])
                expect(f"{look}: pixel diversi da una tuta senza quei pezzi, e se non e' quella intera", (0, True),
                       (differing('meno.png', 'senza.png'), differing('meno.png', 'intera.png') > 0))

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

        # I moduli (design moduli §15.5) davanti all'elmo del pesante: a destra il jetpack, una piastra con una spia, e
        # a sinistra il visore, una lente, tutti e due a z -3, dove un pixel del modello ne fa 17,06 dello schermo. La
        # piastra e' un quadrato da (514,1; 256,4) a (548,2; 290,5), con la spia in alto a sinistra; la lente va da
        # 411,8 a 445,9. Il davanti prende 0,7396 della luce, e la lente tutta: 252/255.
        small_modules(small_suit(path('moduli')), {
            'moduleJetpack': ('armorBody', ((2, 8, -3), (2, 2, 1), LAMP)),
            'moduleJetpack_flameLeft': ('moduleJetpack', ((-4, 4, -3), (2, 2, 1), LENS)),
            'moduleNightVision': ('armorHead', None),
            'moduleNightVision_visor': ('moduleNightVision', ((-4, 8, -3), (2, 2, 1), LENS))})
        spy, plate, lens = (520, 262), (540, 282), (430, 270)
        both, dark = 'jetpack+night_vision-lit', armed.replace(':on', ':off')
        for name, look, want in (
                ('il jetpack e il visore acceso', f'{armed}:0:{both}', {spy: (156, 26, 18), plate: (73, 87, 102),
                                                                       lens: (69, 223, 95)}),
                # lo stesso a luci della tuta spente: i moduli hanno le loro
                ('le loro luci, a quelle della tuta spente', f'{dark}:0:{both}', {spy: (156, 26, 18),
                                                                                 lens: (69, 223, 95)}),
                ('un jetpack che non funziona', f'{armed}:0:jetpack-off', {spy: (34, 6, 4), plate: (73, 87, 102)}),
                # sul pezzo rotto si scurisce la piastra, a 115/255, e non le luci
                ('su dei pezzi rotti', f"{armed.replace(':0:on', ':3:on')}:0:{both}",
                 {spy: (156, 26, 18), plate: (33, 39, 46), lens: (69, 223, 95)})):
            shoot('moduli.png', suits=[look], assets=path('moduli'))
            image = read_shot(path('moduli.png'))
            expect(f'i moduli, {name}', want, {at: tuple(image[at[::-1]].tolist()) for at in want})
        for name, state in (('spento', ''), ('che non funziona', '-off')):
            shoot('moduli.png', suits=[f'{armed}:0:night_vision{state}'], assets=path('moduli'))
            expect(f'un visore {name}: pixel diversi da una tuta senza moduli', 0,
                   differing('moduli.png', 'intera.png'))
        shoot('moduli.png', suits=[f'{armed}:0:jetpack'], assets=path('moduli'))
        flame = read_shot(path('moduli.png'))[330:345, 415:440], read_shot(path('intera.png'))[330:345, 415:440]
        expect('le fiamme non si vedono', True, np.array_equal(*flame))
        # Il modulo si apre con il suo pezzo, anche la parte che ne ha un altro perno: gli stessi vertici di prima. Le
        # gambe stanno ferme, un decimo di pixel piu' in fuori.
        small_modules(small_suit(path('moduli aperti')), {
            'moduleNightVision': ('armorHead', None),
            'moduleNightVision_visor': ('moduleNightVision', ((-0.5, 8.5, -2), (1, 1, 1), LENS)),
            'moduleBladeRight': ('armorRightArm', ((-6, 14, -2), (2, 2, 1), PLATE)),
            'moduleBladeRight_edge': ('moduleBladeRight', ((-6, 14, -2), (2, 2, 1), PLATE)),
            'moduleServosLeft': ('armorLeftLeg', None),
            'moduleServosLeft_wheel': ('moduleServosLeft', ((2, 1, -2), (1, 1, 1), PLATE))})
        for build, corners in (
                ('standard', {'moduleNightVision_visor': (-0.5, 11.516, -2),
                              'moduleBladeRight': (7.7693, 15.9392, -2), 'moduleBladeRight_edge': (7.7693, 15.9392, -2),
                              'moduleServosLeft_wheel': (-2.9, 2.016, -2)}),
                ('heavy', {'moduleNightVision_visor': (-0.5, 12.3766, -8.9034),
                           'moduleBladeRight': (6.587, 15.9616, -2), 'moduleBladeRight_edge': (6.587, 15.9616, -2),
                           'moduleServosLeft_wheel': (-2.9, 2.016, -2)})):
            suit = Suit(f'{build}:0,0,0:180:armed:0:on:100:night_vision+blade_right+servos')
            modules = Modules(path('moduli aperti'), build)
            opened_modules = opened(modules, read_opening(OPENING), suit)
            expect(f'i vertici dei moduli di {build}, tutto aperto', corners,
                   {bone: tuple(np.round(opened_modules.corner[modules.bone == bone][0], 4).tolist())
                    for bone in corners})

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
        shoot('aperto.png', suits=[armed + ':100'])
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
                ('luci spostate di due', 'due.png', armed, (), 'attesi=256 luci=256 fuori=16 mancanti=16'),
                # dell'occhio aperto si vedono il davanti, 24 colonne per 20 righe, e di sotto 6 righe da 24 e 6 da 22
                ("luci dell'elmo aperto", 'aperto.png', armed + ':100', (), 'attesi=756 luci=756 fuori=0 mancanti=0'),
                ("luci dell'elmo aperto, atteso chiuso", 'aperto.png', armed, (),
                 'attesi=256 luci=756 fuori=756 mancanti=256')):
            expect(name, want, run('lights', shot, suits=[suit], more=more))
        expect("un occhio rosso che la maschera non accende", 'attesi=0 luci=256 fuori=256 mancanti=0',
               run('lights', 'acceso.png', suits=[armed], assets=small_suit(path('spenta'), glow=False)))

        # Un osso a parte del telaio, le dita del pesante, con un perno suo: con la tuta chiusa e con quella aperta il
        # braccio si vede come quando e' un osso solo, perche' le dita vanno con lui, attorno alla spalla.
        small_suit(path('mano'))
        with open(path('mano/geo/exoframe_heavy.geo.json'), encoding='utf-8') as source:
            geometry = json.load(source)
        bones = geometry['minecraft:geometry'][0]['bones']
        arm = next(bone for bone in bones if bone['name'] == 'frameRightArm')
        bones.append({'name': 'frameRightArm_fingers', 'parent': 'frameRightArm', 'pivot': (-7, 13, 0),
                      'cubes': arm.pop('cubes')})
        with open(path('mano/geo/exoframe_heavy.geo.json'), 'w', encoding='utf-8') as out:
            json.dump(geometry, out)
        for name, suit in (('chiusa', bare), ('aperta', bare + ':100')):
            shoot('braccio.png', suits=[suit])
            shoot('dita.png', suits=[suit], assets=path('mano'))
            expect(f'le dita in un osso a parte, tuta {name}: pixel diversi', 0, differing('dita.png', 'braccio.png'))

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
                *((name, f"tuta 'heavy:0,0,0:180:{look}': si scrive {SUIT_FORM}",
                   run('compare', 'nudo.png', 'sfondo.png', suits=[f'heavy:0,0,0:180:{look}']))
                  for name, look in (("uno stato che non c'e'", 'armed:4:on'),
                                     ("un'apertura di 101", 'armed:0:on:101'),
                                     ("un'apertura di -1", 'armed:0:on:-1'),
                                     ("un'apertura che non e' un numero", 'armed:0:on:aperta'),
                                     ("un pezzo che non c'e'", 'armed-hat:0:on'),
                                     ('un pezzo tolto due volte', 'armed-helmet-torso-helmet:0:on'),
                                     ('un pezzo tolto a un telaio nudo', 'bare-helmet:0:on'),
                                     ("un modulo che non c'e'", 'armed:0:on:0:hook'),
                                     ('un modulo montato due volte', 'armed:0:on:0:servos+servos'),
                                     ('un modulo senza il suo pezzo', 'armed-left_leg:0:on:0:servos'),
                                     ('una lama accesa come un visore', 'armed:0:on:0:blade_left-lit'),
                                     ("un modulo con un trattino in piu'", 'armed:0:on:0:servos-'))),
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
        # Il file dei numeri, un guasto alla volta: si rifiuta, anche se nessuna tuta e' aperta.
        unknown = 'che questo riferimento non sa disegnare'
        for name, spoil, want in (
                ('senza la durata', lambda every: every.pop('ticks'), " non ha 'ticks'"),
                ('senza una corporatura', lambda every: every.pop('heavy'), " non ha 'heavy'"),
                ("con una corporatura in piu'", lambda every: every.update(light={}), f" ha 'light', {unknown}"),
                ("con un canale che non c'e'", lambda every: every['standard'].update(torso_out={}),
                 f", standard ha 'torso_out', {unknown}"),
                ('senza dire se il braccio va intero', lambda every: every['standard'].pop('whole_arms'),
                 ", standard non ha 'whole_arms'"),
                ('con un elmo che va indietro senza la sua cerniera', lambda every: every['heavy'].pop('helmet_hinge'),
                 ", heavy non ha 'helmet_hinge'"),
                ('con una cerniera di un numero solo', lambda every: every['heavy'].update(helmet_hinge=[26.5]),
                 ", heavy: 'helmet_hinge' non puo' essere [26.5]"),
                ('con un canale senza la sua ultima corsa', lambda every: every['heavy']['arms_out'].pop('snap'),
                 ", heavy, arms_out non ha 'snap'"),
                ('con una parola per un si o un no', lambda every: every['heavy']['arms_out'].update(snap='false'),
                 ", heavy, arms_out: 'snap' non puo' essere \"false\""),
                ('con una parola per un numero', lambda every: every['heavy']['arms_out'].update(amount='1'),
                 ", heavy, arms_out: 'amount' non puo' essere \"1\""),
                ('con una corsa al rovescio', lambda every: every['heavy']['arms_out'].update(open=[2, 0]),
                 ", heavy, arms_out: le corse [2, 0] e [9, 11] non stanno in fila fra 0 e 12"),
                ('con una corsa oltre la fine', lambda every: every['heavy']['arms_out'].update(close=[9, 13]),
                 ", heavy, arms_out: le corse [0, 2] e [9, 13] non stanno in fila fra 0 e 12"),
                ('tutta aperta dopo la fine', lambda every: every.update(fully_open=13),
                 ": 'fully_open' non sta fra 0 e 12")):
            every = read_opening(OPENING)
            spoil(every)
            with open(path('numeri.json'), 'w', encoding='utf-8') as out:
                json.dump(every, out)
            expect(f"i numeri dell'apertura {name}", f"ERRORE: l'apertura 'numeri.json'{want} (uscita 2)",
                   run('lights', 'nudo.png', suits=[armed], opening=path('numeri.json')))
        for name, file, want in (
                ('che non sono JSON', 'vuoto.png', 'Expecting value: line 1 column 1 (char 0)'),
                ('che non ci sono', 'manca.json', "[Errno 2] No such file or directory: 'manca.json'")):
            expect(f"i numeri dell'apertura {name}", f"ERRORE: l'apertura '{file}' non si legge: {want} (uscita 2)",
                   run('lights', 'nudo.png', suits=[armed], opening=path(file)))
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
