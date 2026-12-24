"""L'ombra dipinta nelle facce, piu' scura dove un texel e' chiuso dai cubi vicini, e il tono delle zone tinte."""
import numpy as np

from heavy_design.materials import gray_rgb
from heavy_design.shapes import FACE_AXES, rotation_matrix
from heavy_design.surfaces import side

REACH = 1.0             # fin dove un cubo fa ombra, in pixel di modello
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
    ci sono sempre."""
    return [c for c in model.cubes if c.group == cube.group and c is not cube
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


def rays(face):
    """Nove direzioni: la normale della faccia e otto inclinate attorno."""
    axis, sign = FACE_AXES[face]
    normal, u, v = np.zeros(3), np.zeros(3), np.zeros(3)
    normal[axis], u[TEXEL_AXES[face][0][0]], v[TEXEL_AXES[face][1][0]] = sign, 1, 1
    out = [normal]
    for s, t in ((1, 0), (-1, 0), (0, 1), (0, -1), (0.7, 0.7), (0.7, -0.7), (-0.7, 0.7), (-0.7, -0.7)):
        ray = normal + s * u + t * v
        out.append(ray / np.linalg.norm(ray))
    return out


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
    others = neighbors(model, cube)
    if not others:
        return np.zeros((h, w))
    points, directions = texel_points(cube, face, h, w), rays(face)
    if cube.rotation:
        matrix, pivot = rotation_matrix(cube.rotation), np.array(cube.pivot)
        points = (points - pivot) @ matrix.T + pivot
        directions = [matrix @ ray for ray in directions]
    straight = [c for c in others if not c.rotation]
    lo, hi = np.array([c.lo for c in straight]), np.array([c.hi for c in straight])
    turned = [(rotation_matrix(c.rotation), np.array(c.pivot), np.array([c.lo]), np.array([c.hi]))
              for c in others if c.rotation]
    count = np.zeros(h * w)
    for ray in directions:
        start = points + ray * MARGIN
        hit = blocked(start, ray, lo, hi) if straight else np.zeros(h * w, bool)
        for matrix, pivot, lo2, hi2 in turned:
            # nello spazio di un cubo ruotato prima della sua rotazione, dove e' una scatola dritta
            hit |= blocked((start - pivot) @ matrix + pivot, matrix.T @ ray, lo2, hi2)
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
