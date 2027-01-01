"""L'ombra dipinta nelle facce, piu' scura dove un texel e' chiuso dai cubi vicini, e il tono delle zone tinte."""
import math

import numpy as np

from heavy_design.materials import gray_rgb
from heavy_design.shapes import FACE_AXES, rotation_matrix
from heavy_design.surfaces import EPS, before, side

REACH = 1.0             # la lunghezza dei raggi, cioe' fin dove un cubo fa ombra, in pixel di modello
MARGIN = 0.02           # un raggio parte da poco sopra la faccia, e finisce comunque a REACH dal texel
# Quanto scurisce una faccia tutta chiusa, nelle zone tinte e in quelle a colori veri.
STRENGTH_GRAY, STRENGTH_COLORED = 0.45, 0.38
# Per ogni faccia l'asse lungo cui vanno le colonne dei texel e quello lungo cui vanno le righe, e se la prima sta
# dalla parte alta dell'asse. Assi dei cubi, con la x di segno opposto a quella del file.
TEXEL_AXES = {
    'north': ((0, True), (1, True)), 'south': ((0, False), (1, True)),
    'east': ((2, True), (1, True)), 'west': ((2, False), (1, True)),
    'up': ((0, True), (2, True)), 'down': ((0, True), (2, False)),
}
# Per ogni zona tinta, i grigi a cui si portano i percentili 10, 50 e 90 dei suoi texel. Il gioco li moltiplica per il
# colore scelto: piu' sono chiari, piu' il colore si vede com'e'.
TONE = {'p1': (106, 170, 228), 'p2': (112, 180, 238)}


def neighbors(model, cube):
    """I cubi che possono fare ombra a questo: quelli della sua parte. Al telaio solo il telaio, perche' i pezzi non
    ci sono sempre. A un cubo aggiunto da una toppa (Cube.patch) solo quelli del suo stesso osso, perche' un osso a
    parte si muove e l'ombra dipinta resterebbe dov'era; a tutti gli altri i cubi di prima delle toppe
    (surfaces.before), cosi' la loro ombra resta quella approvata."""
    around = [c for c in model.cubes if c.bone == cube.bone] if cube.patch else before(model)
    return [c for c in around if c.group == cube.group and c is not cube
            and (c.zone == 'frame' if cube.zone == 'frame' else c.zone != 'decal')]


def texel_points(cube, face, h, w):
    """I centri dei texel di una faccia, riga per riga, prima della rotazione del cubo."""
    axis, sign = FACE_AXES[face]
    points = np.zeros((h, w, 3))
    points[..., axis] = side(cube, axis, sign)
    (across, from_right), (down, from_top) = TEXEL_AXES[face]
    for k, n, reverse, shape in ((across, w, from_right, (1, w)), (down, h, from_top, (h, 1))):
        t = (np.arange(n) + 0.5) / n
        if reverse:
            t = 1 - t
        points[..., k] = (cube.lo[k] + t * (cube.hi[k] - cube.lo[k])).reshape(shape)
    return points.reshape(-1, 3)


def turn(vectors, matrix):
    """Un vettore, o uno per riga, girato da una matrice. I prodotti sono scritti uno per uno: quello di matrici di
    numpy arrotonda l'ultima cifra in un modo che dipende dal processore, e un raggio che sfiora uno spigolo
    prenderebbe il cubo su una macchina e lo mancherebbe su un'altra."""
    x, y, z = vectors[..., 0], vectors[..., 1], vectors[..., 2]
    return np.stack([row[0] * x + row[1] * y + row[2] * z for row in matrix], axis=-1)


def rays(face):
    """Nove direzioni lunghe 1: la normale della faccia e otto inclinate attorno."""
    axis, sign = FACE_AXES[face]
    normal, u, v = np.zeros(3), np.zeros(3), np.zeros(3)
    normal[axis], u[TEXEL_AXES[face][0][0]], v[TEXEL_AXES[face][1][0]] = sign, 1, 1
    out = [normal]
    for s, t in ((1, 0), (-1, 0), (0, 1), (0, -1), (0.7, 0.7), (0.7, -0.7), (-0.7, 0.7), (-0.7, -0.7)):
        out.append((normal + s * u + t * v) / math.sqrt(1 + s * s + t * t))
    return out


def boxes(cubes):
    """I vertici minimi e quelli massimi, uno per riga, dei cubi prima della loro rotazione."""
    return np.array([c.lo for c in cubes]).reshape(-1, 3), np.array([c.hi for c in cubes]).reshape(-1, 3)


def within_reach(points, lo, hi):
    """Delle scatole dritte lo..hi, quelle che un raggio partito dai punti puo' incontrare: lungo nessun asse distano
    dai punti piu' di REACH."""
    gap = np.maximum(lo - points.max(axis=0), points.min(axis=0) - hi)
    close = (gap <= REACH + EPS).all(axis=1)
    return lo[close], hi[close]


def blocked(points, ray, lo, hi):
    """Per ogni punto, se il raggio che ne parte incontra entro REACH una delle scatole dritte lo..hi."""
    still = np.abs(ray) <= 1e-9         # gli assi lungo cui il raggio non si sposta
    with np.errstate(divide='ignore', invalid='ignore'):
        inverse = np.where(still, np.inf, 1.0 / ray)
        t1 = (lo[None] - points[:, None]) * inverse
        t2 = (hi[None] - points[:, None]) * inverse
    enter, leave = np.minimum(t1, t2), np.maximum(t1, t2)
    if still.any():
        between = (points[:, None] > lo[None]) & (points[:, None] < hi[None])
        enter = np.where(still, np.where(between, -np.inf, np.inf), enter)
        leave = np.where(still, np.where(between, np.inf, -np.inf), leave)
    enter, leave = enter.max(axis=2), leave.min(axis=2)
    return ((leave >= np.maximum(enter, 0.0)) & (enter <= REACH - MARGIN)).any(axis=1)


def occlusion(model, cube, face, h, w):
    """Per ogni texel di una faccia la parte dei raggi fermati dai cubi vicini, da 0 a 1."""
    points, directions = texel_points(cube, face, h, w), rays(face)
    if cube.rotation:
        matrix, pivot = rotation_matrix(cube.rotation), np.array(cube.pivot)
        points = turn(points - pivot, matrix) + pivot
        directions = [turn(ray, matrix) for ray in directions]
    others = neighbors(model, cube)
    lo, hi = within_reach(points, *boxes([c for c in others if not c.rotation]))
    turned = []
    for c in others:
        if c.rotation:
            # nello spazio di un cubo ruotato prima della sua rotazione, dove e' una scatola dritta
            back, pivot = rotation_matrix(c.rotation).T, np.array(c.pivot)
            box = within_reach(turn(points - pivot, back) + pivot, *boxes([c]))
            if len(box[0]):
                turned.append((back, pivot, box))
    count = np.zeros(h * w)
    for ray in directions:
        start = points + ray * MARGIN
        hit = blocked(start, ray, lo, hi)
        for back, pivot, box in turned:
            hit |= blocked(turn(start - pivot, back) + pivot, turn(ray, back), *box)
        count += hit
    return (count / len(directions)).reshape(h, w)


def shade(a, model, cube, face, gray):
    """Scurisce i colori `a` di una faccia secondo occlusion(); la meta' sulle fette di una pila, dove il salto fra
    una e l'altra si vedrebbe."""
    strength = (STRENGTH_GRAY if gray else STRENGTH_COLORED) * (0.5 if cube.stack else 1.0)
    a *= (1 - strength * occlusion(model, cube, face, *a.shape[:2]))[..., None]


def tone(tex, zone):
    """Porta i grigi delle zone tinte ai valori di TONE: due tratti dritti fra i percentili 10 e 90, e fuori una curva
    che non arriva mai al nero ne' al bianco."""
    for name, (low, middle, high) in TONE.items():
        spot = zone == name
        if not spot.any():
            continue
        v = tex[spot, :3].mean(axis=1)
        q10, q50, q90 = np.percentile(v, [10, 50, 90])
        out = np.where(v < q50, middle + (v - q50) * (middle - low) / max(1e-6, q50 - q10),
                       middle + (v - q50) * (high - middle) / max(1e-6, q90 - q50))
        room = 255.0 - high
        out = np.where(out > high, high + room * np.tanh((out - high) / room), out)
        out = np.where(out < low, low * np.exp((out - low) / low), out)
        tex[spot, :3] = gray_rgb(out)
