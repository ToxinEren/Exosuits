#!/usr/bin/env python3
"""Scrive il segnaposto del telaio pesante: geometria, atlante e maschera luminosa (design exoframe pesante §4.5).

Finche' la grafica del pesante non entra nel gioco, il pesante si disegna con questo segnaposto: scatole a tinte
piatte, non la sua grafica, con le misure del design, cosi' grandezza, ritaglio e culling sono gia' quelli veri (design
exoframe pesante §4.5). Il proprietario ha detto si' alle anteprime il 18 dicembre 2026 (design exoframe pesante
§3.12): la grafica vera arriva con la 4p-3 e sostituisce gli stessi tre file (design exoframe pesante §6.3):

    geo/exoframe_heavy.geo.json                   geometria Bedrock 1.12.0, geometry.exoframe_heavy: le 86 ossa
                                                  della mod, ogni osso con le scatole del suo ingombro, tolti i vuoti
                                                  (l'abitacolo, la finestra, il tunnel della cella), con la mano e
                                                  l'avambraccio del pacchetto nel braccio, e rientrate di 0,05 px le
                                                  facce di p2 che starebbero sullo stesso piano di un altro osso
    textures/entity/exoframe_heavy.png            atlante 1024x1024: quattro campioni di colore e la faccia della
                                                  cella, il resto trasparente
    textures/entity/exoframe_heavy_glowmask.png   maschera luminosa: accesa solo la faccia della cella

Uso, dalla radice del repository (serve numpy, versione in tools/art/requirements.txt):
    python3 -I tools/art/heavy_placeholder.py               rigenera i tre file in
                                                            src/main/resources/assets/redstone_exoframes/
    python3 -I tools/art/heavy_placeholder.py --out <dir>   li scrive in <dir>/geo e <dir>/textures/entity

Non legge nessun file: le ossa vengono dalle regole dei nomi della mod, le misure dalle tabelle qui sotto. Stesso
input, stessi byte (JSON e PNG scritti da exo.py). tools/check_art.sh lo rigenera in una cartella temporanea e
confronta i tre file con quelli committati.
"""
import argparse
import os
import re
import sys

import numpy as np

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)

from exo import FACES, TOP_BONES, dumps_json, mirror_name, write_png, write_text  # noqa: E402

DEFAULT_OUT = os.path.join(HERE, '..', '..', 'src', 'main', 'resources', 'assets', 'redstone_exoframes')
GEO = os.path.join('geo', 'exoframe_heavy.geo.json')
TEXTURE = os.path.join('textures', 'entity', 'exoframe_heavy.png')
GLOWMASK = os.path.join('textures', 'entity', 'exoframe_heavy_glowmask.png')

ATLAS_SIZE = 1024

# --- ossa --------------------------------------------------------------------------------------------------
# Le ossa della mod, come nella geometria del telaio di oggi: per ogni osso di primo livello (exo.TOP_BONES, senza
# cubi) l'osso del telaio, poi i pezzi stato per stato e zona per zona, poi la decalcomania della parte se c'e'; ogni
# figlio ha il perno del padre e nessuna rotazione.
STATES = 4
ZONES = ('p1', 'p2', 'n')
# il pezzo di ogni parte (il nome dopo "armor"), se non ha lo stesso nome della parte
PIECES = {'Head': 'Helmet', 'Body': 'Torso'}
DECALS = {'Body': 'pieceTorso_decal', 'LeftArm': 'pieceLeftArm_decal'}

# --- misure ------------------------------------------------------------------------------------------------
# Gli ingombri di design exoframe pesante §4.5, in pixel del modello e coordinate del file (y in alto, il fronte a -z,
# il lato destro a x negativa): osso -> (minimo, massimo). Una riga di un pezzo (_s*_) vale per i quattro stati; il
# lato sinistro e' lo specchio in x del destro, tranne pieceLeftArm_decal, che ha il suo; None: l'osso non ha cubi.
# Ogni osso ha le scatole del suo ingombro, tolti i vuoti, e cosi' ne tocca tutti e sei i lati, salvo le facce di
# COPLANAR_FACES e il davanti della zona n del braccio, che sta tutta sotto il gomito (FOREARM_FRONTS, sotto).
ENVELOPES = {
    'frameHead': ((-1.25, 23.5, -2), (1.25, 26.75, 0.25)),
    'frameBody': ((-5.25, 13.5, -4), (5.25, 26, 4.75)),
    'frameRightArm': ((-9.5, 10.75, -3.625), (-3.547, 23.5, 2.75)),
    'frameRightLeg': ((-6.25, 0, -3.5), (-0.75, 15, 2)),
    'pieceHelmet_s*_p1': ((-1.75, 24.25, -3), (1.75, 28, 1)),
    'pieceHelmet_s*_p2': ((-1.5, 24.25, -2.5), (1.5, 27.75, 0.5)),
    'pieceHelmet_s*_n': ((-1.5, 25.25, -2.25), (1.5, 26, -2)),
    'pieceTorso_s*_p1': ((-4.5, 13, -5), (4.5, 24, 4.25)),
    'pieceTorso_s*_p2': ((-6.75, 15, -5), (6.75, 25.311, 4.75)),
    'pieceTorso_s*_n': ((-2, 24, -3), (2, 24.25, 1.25)),
    'pieceRightArm_s*_p1': ((-8.5, 14.25, -2.5), (-4.75, 23.25, 2.5)),
    'pieceRightArm_s*_p2': ((-9.5, 12.75, -2.25), (-5, 20, 2.25)),
    'pieceRightArm_s*_n': ((-9.5, 14.75, -2.75), (-7, 15.5, -1.75)),
    'pieceRightLeg_s*_p1': ((-5.5, 1.25, -3.25), (-1, 15, 2.25)),
    'pieceRightLeg_s*_p2': ((-5.25, 0, -5), (-1.25, 9.862, 3.75)),
    'pieceRightLeg_s*_n': None,
    'pieceTorso_decal': ((-2.5, 20.25, -5.25), (-0.5, 22.25, -5)),
    'pieceLeftArm_decal': ((8, 20.25, -1.5), (8.25, 22.5, 0.75)),
}

# Le facce di p2 che starebbero sullo stesso piano di quelle di un altro osso disegnato insieme rientrano di
# COPLANAR_INSET px nel loro ingombro (design exoframe pesante §4.5): senza, nel client vero le due facce si contendono
# la profondita' e si vedono a strisce. I bordi esterni del modello restano gli stessi, perche' l'altro osso li tocca.
# Riga degli ingombri -> lati che rientrano, verso l'interno della scatola; a sinistra lo specchio in x (vedi boxes()).
COPLANAR_INSET = 0.05
COPLANAR_FACES = {
    'pieceTorso_s*_p2': ('z min', 'z max'),  # il davanti (z -5) con p1, il dietro (z 4,75) con frameBody
    'pieceRightArm_s*_p2': ('x min',),       # il fianco esterno (x -9,5) con frameRightArm
    'pieceRightLeg_s*_p2': ('y min',),       # la suola (y 0) con frameRightLeg
}

# Le ossa in cui il tunnel della cella e' vuoto (vedi tunnel()): il telaio del busto e le zone p1 e p2 del torso.
TUNNEL_BONES = ('frameBody', 'pieceTorso_s*_p1', 'pieceTorso_s*_p2')

# L'abitacolo, vuoto in ogni osso: ci sta il pilota (design exoframe pesante §3.1, §4.5).
COCKPIT = ((-2.75, 15.75, -1.5), (2.75, 23, 1.5))
# La finestra davanti all'abitacolo, vuota nel telaio del busto: senza torso il pilota si vede da li' (design exoframe
# pesante §3.2). I pezzi del torso non la tolgono e la chiudono davanti.
WINDOW = ((-2.25, 16.5, -4), (2.25, 22.5, -1.5))

# Il braccio destro sotto il gomito (design exoframe pesante §4.5): la mano fino al polso e l'avambraccio fino al
# gomito, non piu' largo di quello vero, cosi' verso la barra degli oggetti il braccio in prima persona non e' piu'
# grosso (verso destra lo resta, 249 pixel contro 231, perche' le scatole dei pezzi sono piene); sopra il gomito il
# braccio del telaio e i pezzi stanno nei loro ingombri. Il braccio sinistro e' lo specchio (vedi boxes()).
WRIST_Y = 14
ELBOW_Y = 17.75
INF = float('inf')
# La mano nel telaio del braccio: i 12 cubi della mano del pacchetto, dritti, cosi' il palmo, le dita e l'impugnatura
# cadono dove cadono nella geometria vera. Per ogni colonna di dita la punta e la base, poi il pollice in due cubi, il
# palmo e il polso. Nei pezzi del braccio la mano e' un vuoto (vedi voids()).
FINGERS = ((-8.5, -8), (-7.75, -7.25), (-7, -6.5), (-6.25, -5.75))
HAND = tuple(box for x0, x1 in FINGERS
             for box in (((x0, 10.75, -1.25), (x1, 11.75, 0.5)), ((x0, 11.75, -1.5), (x1, 12.5, 0.25)))) + (
    ((-6.5, 11.25, -2), (-6, 11.75, -1.5)),      # il pollice
    ((-6.5, 11.75, -2.25), (-6, 13.25, -1.5)),
    ((-8.5, 12.5, -1.5), (-5.75, 13.75, 1.25)),  # il palmo
    ((-8.5, 13.75, -1.75), (-6, WRIST_Y, 1.75)),  # il polso
)
# L'avambraccio del telaio, dal polso al gomito.
FRAME_FOREARM = ((-8.25, WRIST_Y, -1.5), (-6.25, ELBOW_Y, 1.5))
# Lo spazio dei pezzi del braccio sotto il gomito: in x e in z non piu' larghi dell'avambraccio vero, e davanti non
# oltre z -2. Con l'ingombro intero, in prima persona a K 1,3 le facce davanti dei pezzi dell'avambraccio entravano nel
# rettangolo della barra degli oggetti: una scatola del segnaposto che ci entra si stringe, e K resta (design exoframe
# pesante §10.4). Cosi' il bordo del braccio armato verso la barra e' quello del telaio nudo, il pollice.
PIECE_FOREARM = ((-9.5, -INF, -2), (-5.75, ELBOW_Y, 2))
# La faccia davanti di ogni zona dei pezzi sotto il gomito. Le zone vi si scalano nell'ordine del pacchetto, n davanti,
# poi p1, poi p2, cosi' due zone non hanno mai la faccia davanti sullo stesso piano dove si coprono (design exoframe
# pesante §4.5): n sul davanti dello spazio dei pezzi, spessa MIN_THICKNESS fino al suo dietro (z -1,75); p1
# COPLANAR_INSET dietro n; p2 a z -1,75, dove sotto il polso le sue lastre davanti al palmo e accanto al pollice restano
# spesse MIN_THICKNESS. Fra -2 e -1,75 quelle davanti al polso, che finisce a z -1,75, sarebbero piu' sottili; a -1,75
# non ci sono piu'.
FOREARM_FRONTS = {
    'pieceRightArm_s*_n': PIECE_FOREARM[0][2],
    'pieceRightArm_s*_p1': PIECE_FOREARM[0][2] + COPLANAR_INSET,
    'pieceRightArm_s*_p2': -1.75,
}
# Le facce di p2 dell'avambraccio che starebbero sullo stesso piano di quelle di un altro osso e le coprirebbero in
# parte rientrano di COPLANAR_INSET, come quelle di COPLANAR_FACES (design exoframe pesante §4.5). Dal polso al gomito
# il fianco interno (x -5,75) e il gradino del gomito (y 17,75), sul piano di quelli di p1 e del telaio del braccio:
# li' p2 sta fino a x -5,8, e sopra il gomito comincia a y 17,8 (vedi arm()). Sotto il gomito il dietro (z 2), sul
# piano di quello di p1 e, sotto il polso, di quello del telaio della gamba: rientra a z 1,95 in ogni scatola che resta
# spessa almeno MIN_THICKNESS (vedi inset_back()). Resta a z 2 solo la lastra dietro il polso, spessa 0,25 px, e li'
# sul piano del dietro del telaio della gamba restano 0,0625 px² per braccio (x -6,25..-6, y 13,75..14). Sotto il
# polso il fianco interno non ha un'altra faccia sul suo piano (p1 comincia a y 14,25, il palmo gli sta accanto) e
# resta a x -5,75.
COPLANAR_FOREARM = 'pieceRightArm_s*_p2'

# La cella: un cubo di frameBody in fondo al tunnel, con la faccia sud (dietro, +z) dipinta del rosso della lampada e
# accesa nella maschera, perche' lo strato delle luci del pesante abbia qualcosa da accendere (design exoframe pesante
# §4.4, §4.5). La faccia, 3,5 x 1,5 px, prende 14x6 texel: 4 per pixel, come la grafica vera nell'atlante 1024.
CELL = ((-1.75, 17.5, 2.75), (1.75, 19, 3))
CELL_FACE_UV = (357, 25)
CELL_FACE_SIZE = (14, 6)
CELL_RGB = (0xC8, 0x1E, 0x14)

# Nessun pezzo di scatola piu' sottile dello spessore piu' piccolo degli ingombri.
MIN_THICKNESS = 0.25
EPS = 1e-9

# --- colori ------------------------------------------------------------------------------------------------
# Campioni piatti di 8x8 texel nell'angolo dell'atlante: ogni faccia di un cubo prende quello del suo osso.
SWATCH_SIZE = 8
SWATCHES = {
    'frame': ((0, 0), (0x6E, 0x6E, 0x6E)),   # grigio medio, le ossa del telaio
    'light': ((8, 0), (0xB4, 0xB4, 0xB4)),   # grigio chiaro, le zone p1 e p2 dei pezzi
    'dark': ((16, 0), (0x3C, 0x3C, 0x3C)),   # grigio scuro, le zone n
    'decal': ((24, 0), None),                # trasparente, le due decalcomanie
}


def child_bones(part):
    """Le ossa figlie di una parte, nell'ordine della geometria della mod."""
    piece = PIECES.get(part, part)
    names = ['frame' + part]
    names += [f'piece{piece}_s{state}_{zone}' for state in range(STATES) for zone in ZONES]
    if part in DECALS:
        names.append(DECALS[part])
    return names


def row(name):
    """La riga degli ingombri di un osso: i quattro stati di un pezzo ne hanno una sola."""
    return re.sub(r'_s[0-3]_', '_s*_', name)


def swatch(name):
    """Il campione di colore delle facce di un osso."""
    if name.startswith('frame'):
        return 'frame'
    if name.endswith('_decal'):
        return 'decal'
    return 'dark' if name.endswith('_n') else 'light'


def tunnel(envelope):
    """Il tunnel della cella dentro un ingombro (design exoframe pesante §4.4, §4.5): x +-1,75, y 17,5..19, da z 2,75
    alla faccia dietro dell'ingombro, cosi' la cella si vede da dietro."""
    return (-1.75, 17.5, 2.75), (1.75, 19, envelope[1][2])


def mirror(box):
    """Lo specchio in x di una scatola (minimo, massimo)."""
    (x0, y0, z0), (x1, y1, z1) = box
    return (-x1, y0, z0), (-x0, y1, z1)


def inset(box, sides):
    """La scatola con i lati dati ('z min', 'x max'...) rientrati di COPLANAR_INSET px verso il suo interno."""
    lo, hi = list(box[0]), list(box[1])
    for side in sides:
        axis = 'xyz'.index(side[0])
        if side.endswith('min'):
            lo[axis] += COPLANAR_INSET
        else:
            hi[axis] -= COPLANAR_INSET
    return tuple(lo), tuple(hi)


def subtract(box, hole):
    """Le parti di `box` fuori da `hole`, scatole allineate agli assi: si taglia prima in x, poi in y, poi in z, e le
    parti escono in quest'ordine, quella dal lato del minimo per prima. Una scatola senza interno in comune con `hole`
    resta intera."""
    lo, hi = list(box[0]), list(box[1])
    if any(hole[0][axis] >= hi[axis] or hole[1][axis] <= lo[axis] for axis in range(3)):
        return [box]
    parts = []
    for axis in range(3):
        if hole[0][axis] > lo[axis]:
            below_hi = list(hi)
            below_hi[axis] = hole[0][axis]
            parts.append((tuple(lo), tuple(below_hi)))
            lo[axis] = hole[0][axis]
        if hole[1][axis] < hi[axis]:
            above_lo = list(lo)
            above_lo[axis] = hole[1][axis]
            parts.append((tuple(above_lo), tuple(hi)))
            hi[axis] = hole[1][axis]
    return parts


def clip(box, lo, hi):
    """La parte di `box` dentro la scatola (lo, hi), o None se non ha interno."""
    a = tuple(max(v, w) for v, w in zip(box[0], lo))
    b = tuple(min(v, w) for v, w in zip(box[1], hi))
    return (a, b) if all(h - l > EPS for l, h in zip(a, b)) else None


def arm(key, box):
    """Le scatole di un osso destro dal suo ingombro gia' rientrato: per il braccio, sopra il gomito l'ingombro e sotto
    le zone del design (design exoframe pesante §4.5): nel telaio l'avambraccio e la mano, in un pezzo l'ingombro dentro
    PIECE_FOREARM, con la faccia davanti della sua zona (FOREARM_FRONTS, design exoframe pesante §10.4), fino al polso e
    dal polso al gomito, con il fianco interno e il gradino del gomito di COPLANAR_FOREARM rientrati dal polso in su (il
    dietro lo rientra inset_back()). Ogni altro osso resta una scatola."""
    if key == 'frameRightArm':
        return [clip(box, (-INF, ELBOW_Y, -INF), (INF, INF, INF)), FRAME_FOREARM, *HAND]
    if not key.startswith('pieceRightArm_'):
        return [box]
    (x0, _, _), (x1, _, z1) = PIECE_FOREARM
    z0 = FOREARM_FRONTS[key]
    d = COPLANAR_INSET if key == COPLANAR_FOREARM else 0
    zones = (clip(box, (x0, -INF, z0), (x1, WRIST_Y, z1)),
             clip(box, (x0, WRIST_Y, z0), (x1 - d, ELBOW_Y + d, z1)),
             clip(box, (-INF, ELBOW_Y + d, -INF), (INF, INF, INF)))
    return [zone for zone in zones if zone is not None]


def inset_back(box):
    """Una scatola di COPLANAR_FOREARM con la faccia dietro rientrata di COPLANAR_INSET, se sta sul dietro dello spazio
    dei pezzi (z 2) e se resta spessa almeno MIN_THICKNESS, la soglia del controllo di boxes(); altrimenti com'e'."""
    (x0, y0, z0), (x1, y1, z1) = box
    if abs(z1 - PIECE_FOREARM[1][2]) < EPS and z1 - COPLANAR_INSET - z0 >= MIN_THICKNESS - EPS:
        return (x0, y0, z0), (x1, y1, z1 - COPLANAR_INSET)
    return box


def voids(key, envelope):
    """I vuoti di un osso destro, nell'ordine in cui si tolgono: l'abitacolo, da ogni osso; la finestra, dal telaio del
    busto; il tunnel della cella, dalle ossa di TUNNEL_BONES; la mano, dai pezzi del braccio. L'abitacolo si toglie
    prima del tunnel, cosi' p1 e p2 del torso hanno un cubo intero davanti all'abitacolo, che chiude la finestra."""
    holes = [COCKPIT]
    if key == 'frameBody':
        holes.append(WINDOW)
    if key in TUNNEL_BONES:
        holes.append(tunnel(envelope))
    if key.startswith('pieceRightArm_'):
        holes += HAND
    return holes


def boxes(name):
    """Le scatole di un osso figlio, nell'ordine del file: il suo ingombro, con le facce di COPLANAR_FACES rientrate e
    il braccio nelle sue zone (arm()), meno i vuoti (voids()), in COPLANAR_FOREARM con il dietro rientrato sotto il
    gomito (inset_back()), e nel telaio del busto la cella; a sinistra lo specchio delle scatole dell'osso destro."""
    key = row(name)
    if key not in ENVELOPES:
        if 'Left' not in name:
            raise ValueError(f'osso {name}: nessun ingombro')
        return [mirror(box) for box in boxes(mirror_name(name))]
    envelope = ENVELOPES[key]
    if envelope is None:
        return []
    out = arm(key, inset(envelope, COPLANAR_FACES.get(key, ())))
    for hole in voids(key, envelope):
        out = [part for box in out for part in subtract(box, hole)]
    if key == COPLANAR_FOREARM:
        out = [inset_back(box) for box in out]
    if key == 'frameBody':
        out.append(CELL)
    for lo, hi in out:
        if min(h - l for l, h in zip(lo, hi)) < MIN_THICKNESS - EPS:
            raise ValueError(f'osso {name}: scatola {lo} -> {hi} piu\' sottile di {MIN_THICKNESS} px')
    return out


def cube(name, box):
    """Un cubo del file: origine, misure e, per ogni faccia, il campione del suo osso; la faccia dietro della cella ha
    il suo rettangolo."""
    lo, hi = box
    uv = SWATCHES[swatch(name)][0]
    faces = {face: {'uv': list(uv), 'uv_size': [SWATCH_SIZE, SWATCH_SIZE]} for face in FACES}
    if name == 'frameBody' and box == CELL:
        faces['south'] = {'uv': list(CELL_FACE_UV), 'uv_size': list(CELL_FACE_SIZE)}
    return {'origin': list(lo), 'size': [h - l for l, h in zip(lo, hi)], 'uv': faces}


def geometry():
    """La geometria del segnaposto, nella forma di exo.Model.to_geo."""
    bones = []
    for top, pivot in TOP_BONES:
        bones.append({'name': top, 'pivot': list(pivot)})
        for name in child_bones(top[len('armor'):]):
            bones.append({'name': name, 'parent': top, 'pivot': list(pivot),
                          'cubes': [cube(name, box) for box in boxes(name)]})
    return {
        'format_version': '1.12.0',
        'minecraft:geometry': [{
            'description': {
                'identifier': 'geometry.exoframe_heavy',
                'texture_width': ATLAS_SIZE,
                'texture_height': ATLAS_SIZE,
                'visible_bounds_width': 4,
                'visible_bounds_height': 6,
                'visible_bounds_offset': [0, 3, 0],
            },
            'bones': bones,
        }],
    }


def textures():
    """L'atlante (i campioni e la faccia della cella, il resto trasparente) e la maschera (la sola faccia della cella,
    con i colori dell'atlante e opaca)."""
    atlas = np.zeros((ATLAS_SIZE, ATLAS_SIZE, 4), dtype=np.uint8)
    for (u, v), rgb in SWATCHES.values():
        if rgb is not None:
            atlas[v:v + SWATCH_SIZE, u:u + SWATCH_SIZE] = (*rgb, 255)
    (u, v), (w, h) = CELL_FACE_UV, CELL_FACE_SIZE
    atlas[v:v + h, u:u + w] = (*CELL_RGB, 255)
    mask = np.zeros_like(atlas)
    mask[v:v + h, u:u + w] = atlas[v:v + h, u:u + w]
    return atlas, mask


def main():
    ap = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    ap.add_argument('--out', default=DEFAULT_OUT, help='cartella delle risorse della mod (assets/redstone_exoframes)')
    args = ap.parse_args()

    # tutto calcolato prima di scrivere: un errore non lascia file a meta'
    geo = geometry()
    atlas, mask = textures()
    out = os.path.normpath(args.out)
    write_text(os.path.join(out, GEO), dumps_json(geo))
    write_png(os.path.join(out, TEXTURE), atlas)
    write_png(os.path.join(out, GLOWMASK), mask)
    bones = geo['minecraft:geometry'][0]['bones']
    print(f'{len(bones)} ossa, {sum(len(bone.get("cubes", ())) for bone in bones)} cubi')


if __name__ == '__main__':
    main()
