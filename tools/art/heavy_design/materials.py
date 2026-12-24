"""I materiali del pesante e la base di ogni faccia: colore, sfumatura, rumore, bordi. Sopra ci vanno i dettagli
(details.py) e l'ombra (shade.py)."""
from dataclasses import dataclass

import numpy as np

from heavy_design.atlas import HALF
from heavy_design.shapes import SIDES


@dataclass(frozen=True)
class Material:
    """Le misure sono livelli di colore (0-255) da aggiungere; dove c'e' 0 il passo si salta, tranne il rumore, che si
    estrae sempre (base_face)."""
    base: object            # il colore; per un grigio un numero solo
    fade: float             # sulle facce verticali: tanto in piu' in cima e tanto in meno in fondo
    noise: float            # rumore, uno scarto per texel
    light: float            # il bordo chiaro, in alto e a sinistra
    dark: float             # il bordo scuro, in basso e a destra (negativo)
    mottle: float = 0       # macchie morbide, piu' larghe di un texel
    speck: float = 0        # la parte di texel con un puntino, e quanto cambia
    speck_value: float = 0
    round: float = 0        # quanto le facce grandi scuriscono verso i lati
    gloss: float = 0        # una striscia chiara verticale a sinistra
    brick: float = 0        # una grana a mattoncini
    outline: float = 0      # un contorno scuro di un texel, con i bordi chiaro e scuro subito dentro


# Le zone p1 e p2 dei pezzi: grigi, che il gioco tinge moltiplicandoli per il colore scelto.
GRAY = {
    'plate': Material(154, fade=12, noise=3.5, light=40, dark=-36, mottle=0.8, speck=0.03, speck_value=-12, round=22,
                      gloss=20, brick=4.5, outline=-30),
    'trim': Material(146, fade=10, noise=3.5, light=36, dark=-34, mottle=0.8, speck=0.03, speck_value=-11, round=18,
                     gloss=16, brick=4, outline=-28),
    # le lastre a 45 gradi dell'elmo: come trim ma senza bordi, cosi' non si stacca dalle facce accanto
    'trim_smooth': Material(146, fade=10, noise=3.5, light=0, dark=0, mottle=0.8, speck=0.03, speck_value=-11, round=18,
                            gloss=16, brick=4),
    # i tappi ai capi di quelle lastre: facce di 3 texel per lato al massimo, dove ogni altro passo darebbe puntini
    # isolati
    'trim_corner': Material(146, fade=0, noise=2.5, light=0, dark=0),
}
# Il telaio e la zona n dei pezzi: colori veri, che il gioco non tinge.
COLORED = {
    'f_dark': Material((80, 82, 86), fade=6, noise=1.5, light=32, dark=-26, mottle=2, round=10),
    'f_steel': Material((132, 129, 123), fade=8, noise=1.8, light=50, dark=-44, mottle=2.5, round=12, gloss=22),
    'f_joint': Material((58, 59, 63), fade=4, noise=1.2, light=26, dark=-16, mottle=1.5, round=6),
    'f_brass': Material((186, 146, 68), fade=6, noise=2.5, light=40, dark=-34, mottle=2, round=8, gloss=18),
    'f_orange': Material((206, 118, 46), fade=6, noise=6, light=36, dark=-40, mottle=3, round=6, brick=5),
    'chrome': Material((200, 202, 205), fade=0, noise=2.5, light=0, dark=0),
    'cell': Material((58, 60, 64), fade=0, noise=3, light=18, dark=-14),
    'n_dark': Material((54, 56, 60), fade=4, noise=3, light=22, dark=-16),
    'eye': Material((0, 0, 0), fade=0, noise=0, light=0, dark=0),       # il colore glielo da' paint.py (EYE_RGB)
}
# il profilo di uno stelo cromato, da un lato all'altro
CHROME = (0.55, 0.78, 1.0, 1.08, 0.86, 0.62)


def gray_rgb(values):
    """Il grigio delle zone che il gioco tinge: il blu sta due livelli sotto."""
    return np.stack([values, values, np.maximum(0.0, values - 2.0)], axis=-1)


def mottling(rng, h, w):
    """Macchie morbide: rumore su un reticolo di 3 texel, interpolato."""
    gh, gw = h // 3 + 2, w // 3 + 2
    g = rng.normal(0, 1, (gh, gw))
    ys, xs = np.linspace(0, gh - 1.001, h), np.linspace(0, gw - 1.001, w)
    y0, x0 = ys.astype(int), xs.astype(int)
    fy, fx = (ys - y0)[:, None], (xs - x0)[None, :]
    return g[y0][:, x0] * (1 - fy) * (1 - fx) + g[y0 + 1][:, x0] * fy * (1 - fx) + \
        g[y0][:, x0 + 1] * (1 - fy) * fx + g[y0 + 1][:, x0 + 1] * fy * fx


def base_face(cube, face, h, w, rng):
    """La base di una faccia di h x w texel, come numeri con la virgola non limitati a 0-255. Le estrazioni da rng
    sono parte del disegno: numero e ordine non dipendono dai colori, e nemmeno un rumore di ampiezza 0 si salta."""
    gray = cube.material in GRAY
    m = GRAY[cube.material] if gray else COLORED[cube.material]
    vertical = face in SIDES
    a = np.ones((h, w, 3)) * (gray_rgb(m.base) if gray else m.base)
    if vertical and cube.stack:
        # di una pila di fette conta la quota del texel nella pila, non nella faccia
        middle, half = cube.stack
        ys = cube.hi[1] - (np.arange(h) + 0.5) / h * (cube.hi[1] - cube.lo[1])
        t = np.clip((ys - middle) / half, -1.25, 1.25)
        a += (m.fade * 2.2 * t - m.round * 0.7 * t * t)[:, None, None]
    elif vertical and h > 2:
        a += np.linspace(m.fade, -m.fade, h)[:, None, None]
    a += rng.normal(0, m.noise, (h, w, 1))
    if m.mottle:
        a += (mottling(rng, h, w) * m.mottle)[..., None]
    if m.speck:
        a[rng.random((h, w)) < m.speck] += m.speck_value
    if m.round and h >= 5 and w >= 5:
        yy, xx = np.mgrid[0:h, 0:w]
        nx = (xx - (w - 1) / 2) / ((w - 1) / 2)
        ny = (yy - (h - 1) / 2) / ((h - 1) / 2)
        if vertical:
            a += (-m.round * 0.9 * np.abs(nx) ** 2.2 - (0 if cube.stack else m.round * 0.45 * ny))[..., None]
        else:
            a += (-m.round * 0.55 * (nx ** 2 + ny ** 2))[..., None]
    if m.gloss and vertical and w >= 6 and h >= 4:
        band = np.exp(-((np.arange(w) - (w - 1) * 0.3) / 1.1) ** 2)
        a += (m.gloss * band[None, :] * np.linspace(1.0, 0.35, h)[:, None])[..., None]
    if m.brick:
        # file alte mezzo pixel di modello, mattoni lunghi uno, sfalsati di mezzo una fila si' e una no
        rr, cc = np.mgrid[0:h, 0:w]
        row = rr // HALF
        brick = (cc + row % 2 * HALF) // (2 * HALF)
        values = np.clip(rng.normal(0, 1, (row.max() + 1, brick.max() + 1)), -1.6, 1.6)
        a += (values[row, brick] * m.brick)[..., None]
    edges(a, m, vertical, cube.stack)
    return a


def edges(a, m, vertical, stack):
    """I bordi di una faccia. Con il contorno i bordi chiaro e scuro stanno un texel piu' dentro. Le fette di una pila
    non hanno ne' contorno ne' bordi in cima e in fondo: si vedrebbe dove finisce una e comincia l'altra."""
    h, w = a.shape[:2]
    if m.outline and not stack and h >= 3 and w >= 3:
        a[1, 1:w - 1] += m.light
        a[1:h - 1, 1] += m.light * 0.5
        a[h - 2, 1:w - 1] += m.dark * 0.6
        a[1:h - 1, w - 2] += m.dark * 0.4
        a[0, :] += m.outline
        a[-1, :] += m.outline * 1.2
        a[:, 0] += m.outline
        a[:, -1] += m.outline * 1.1
    elif stack:
        if vertical and w >= 3:
            a[:, 0] += m.light * 0.3
            a[:, -1] += m.dark * 0.4
        elif not vertical and h >= 3 and w >= 3:
            a[0, :] += m.light * 0.25
            a[-1, :] += m.dark * 0.25
    elif h >= 3 and w >= 3:
        a[0, :] += m.light
        a[:, 0] += m.light * 0.35
        a[-1, :] += m.dark
        a[:, -1] += m.dark * 0.45
    elif h >= 2 and w >= 2:
        a[0, :] += m.light * 0.5
        a[-1, :] += m.dark * 0.5


def chrome(a, face):
    """Le strisce di uno stelo cromato, lungo il suo lato lungo; i capi restano in ombra."""
    h, w = a.shape[:2]
    if face in SIDES and h >= w:
        a *= profile(w)[None, :, None]
        a[0, :] *= 0.8
        a[-1, :] *= 0.8
    elif w > h:
        a *= profile(h)[:, None, None]
    else:
        a *= 0.8


def profile(n):
    return np.interp(np.linspace(0, len(CHROME) - 1, n), np.arange(len(CHROME)), CHROME)
