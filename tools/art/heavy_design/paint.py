"""La pittura dell'atlante: ogni faccia nel suo rettangolo, poi il tono e l'usura, e la maschera dei texel accesi.

I numeri casuali vengono da un generatore solo, usato nell'ordine dei cubi, poi delle facce, poi degli stati
dell'usura: togliere o aggiungere un'estrazione cambia tutto quello che si dipinge dopo (tools/art/README.md).
"""
import numpy as np

from exo import FACES
from heavy_design.atlas import ATLAS_SIZE
from heavy_design.details import draw
from heavy_design.materials import GRAY, base_face, chrome, gray_rgb
from heavy_design.shade import shade, tone
from heavy_design.wear import wear

SEED = 1234
# Gli occhi, accesi (design exoframe pesante §14.4); quelli che l'usura spegne hanno il colore di wear.py
# (BROKEN_EYE_RGB). Un altro rosso cambia solo i loro texel; se invece non fossero piu' accesi, i segni dell'usura
# cadrebbero altrove su tutti i pezzi.
EYE_RGB = (255, 40, 32)


def paint_cell(a, rng):
    """La faccia accesa della cella, rossa (design exoframe pesante §4.4): piu' chiara a meta' altezza, con una grana
    estratta colonna per colonna."""
    h, w = a.shape[:2]
    middle = 1 - np.abs(np.arange(h) - (h - 1) / 2) / max(1, h / 2)
    t = rng.random((w, h)).T * 0.6 + 0.4 * middle[:, None]
    a[:] = np.stack([150 + 100 * t, 18 + 62 * t, 12 + 26 * t], axis=2)


def paint_face(model, cube, face, h, w, rng):
    """I colori di una faccia, da 0 a 255 non ancora arrotondati, e i suoi texel accesi. Nelle zone tinte tutto diventa
    grigio, anche i dettagli colorati."""
    gray = cube.material in GRAY
    a = base_face(cube, face, h, w, rng)
    glow = np.zeros((h, w), bool)
    if cube.material == 'chrome':
        chrome(a, face)
    elif cube.material == 'eye':
        a[:] = EYE_RGB
        glow[:] = True
    elif cube.material == 'cell' and face == 'south':
        paint_cell(a, rng)
        glow[:] = True
    for word, *args in cube.details.get(face, ()):
        draw(a, glow, gray, word, *args)
    if cube.material not in ('eye', 'cell'):
        shade(a, model, cube, face, gray)
    a = np.clip(a, 0, 255)
    return (gray_rgb(a.mean(axis=2)) if gray else a), glow


def paint(model):
    """L'atlante e la maschera, RGBA a 8 bit. La maschera ha i texel accesi con i colori dell'atlante, il resto
    trasparente."""
    rng = np.random.default_rng(SEED)
    size = ATLAS_SIZE, ATLAS_SIZE
    tex, glow = np.zeros((*size, 4)), np.zeros(size, bool)
    zone, owner = np.zeros(size, 'U5'), np.full(size, -1)       # di chi e' ogni texel: la zona e il numero della faccia
    number = 0
    for cube in model.cubes:
        if cube.mirror_of is not None or cube.zone == 'decal':
            continue
        for face in FACES:
            if face not in cube.faces:
                continue
            u, v, w, h = cube.uv[face]
            spot = slice(v, v + h), slice(u, u + w)
            if (owner[spot] != -1).any():
                raise ValueError(f'atlante: la faccia {face} di {cube.group} "{cube.name}" ne copre un\'altra')
            tex[spot][..., :3], glow[spot] = paint_face(model, cube, face, h, w, rng)
            tex[spot][..., 3] = 255
            zone[spot], owner[spot] = cube.zone, number
            number += 1
    tone(tex, zone)
    wear(tex, glow, zone, owner, rng)
    atlas = np.round(tex).astype(np.uint8)
    return atlas, atlas * glow[..., None]
