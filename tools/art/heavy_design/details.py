"""I dettagli dipinti sulla base di una faccia: giunzioni, fori, bulloni, griglie, dischi, spie.

Un cubo li chiede per parola, faccia per faccia (shapes.Cube.details), e si dipingono nell'ordine in cui li elenca. Le
righe si contano dall'alto e le colonne da sinistra, in texel; un foro o un bullone e' largo HALF, se il dettaglio non
dice un'altra misura. Nessun dettaglio estrae numeri casuali.
"""
import math

import numpy as np

from heavy_design.atlas import DENSITY, HALF
from heavy_design.materials import COLORED

LAMP_RGB = (230, 50, 30)
DETAILS = {}


def detail(word):
    """Segna la funzione che dipinge il dettaglio `word`: riceve un Canvas e gli argomenti che seguono la parola."""
    def register(fn):
        DETAILS[word] = fn
        return fn
    return register


def draw(a, glow, cube, face, gray):
    """Dipinge i dettagli di una faccia sui suoi colori `a` e segna in `glow` i texel che accendono. Un dettaglio che
    non riesce ferma tutto con un ValueError che dice quale, dove e perche'."""
    canvas = Canvas(a, glow, gray)
    where = f'sulla faccia {face} di {cube.group} "{cube.name}"'
    for word, *args in cube.details.get(face, ()):
        if word not in DETAILS:
            raise ValueError(f'dettaglio sconosciuto "{word}" {where}')
        try:
            DETAILS[word](canvas, *args)
        except (IndexError, ValueError, TypeError) as e:
            size = f'{canvas.w}x{canvas.h} texel'
            # alcuni dettagli dipingono righe e colonne precise, che una faccia di un texel non ha; su una piu' grande,
            # o con un altro errore, sbaglia il dettaglio o chi lo chiede
            if isinstance(e, IndexError) and min(canvas.w, canvas.h) == 1:
                raise ValueError(f'dettaglio "{word}" {where}: in {size} non ci sta') from e
            raise ValueError(f'dettaglio "{word}" {where}, di {size}: {type(e).__name__}: {e}') from e


class Canvas:
    """Una faccia mentre si dipinge, con i segni che i dettagli hanno in comune. Quello che esce dalla faccia si
    taglia."""

    def __init__(self, a, glow, gray):
        self.a, self.glow = a, glow
        self.h, self.w = a.shape[:2]
        self.seam = -70 if gray else -45            # quanto scurisce una giunzione
        self.dark = 22 if gray else (22, 22, 24)    # il fondo di un foro o di una fessura

    def seam_h(self, r, c0=0, c1=None, k=1.0):
        """Una giunzione orizzontale: una riga scura con una chiara sotto, da c0 a c1 escluso."""
        if 0 <= r < self.h:
            self.a[r, c0:c1] += self.seam * k
        if 0 <= r + 1 < self.h:
            self.a[r + 1, c0:c1] += 26 * k

    def seam_v(self, c, r0=0, r1=None, k=1.0):
        """Una giunzione verticale: una colonna scura con una chiara a destra, da r0 a r1 escluso."""
        if 0 <= c < self.w:
            self.a[r0:r1, c] += self.seam * k
        if 0 <= c + 1 < self.w:
            self.a[r0:r1, c + 1] += 26 * 0.6 * k

    def square(self, r, c, size):
        """Le righe e le colonne del quadrato con l'angolo in alto a sinistra in (r, c); None se e' tutto fuori."""
        r0, r1, c0, c1 = max(0, r), min(self.h, r + size), max(0, c), min(self.w, c + size)
        return (r0, r1, c0, c1) if r1 > r0 and c1 > c0 else None

    def hole(self, r, c, size=HALF):
        """Un foro, con la luce sul labbro di sotto."""
        spot = self.square(r, c, size)
        if spot:
            r0, r1, c0, c1 = spot
            self.a[r0:r1, c0:c1] = self.dark
            if r1 < self.h:
                self.a[r1, c0:c1] += 40

    def bolt(self, r, c, size=HALF):
        """Una testa di bullone, con l'ombra sotto e a destra."""
        spot = self.square(r, c, size)
        if spot:
            r0, r1, c0, c1 = spot
            self.a[r0:r1, c0:c1] += 55
            if r1 < self.h:
                self.a[r1, c0:c1] -= 35
            if c1 < self.w:
                self.a[r0:r1, c1] -= 25

    def holes(self, rows, cols, size=HALF):
        """Fori in griglia, larghi al massimo `size`: rimpiccioliscono finche' resta un texel libero fra l'uno e
        l'altro e lungo i bordi."""
        size = max(1, min(size, (self.h - 1 - rows) // rows, (self.w - 1 - cols) // cols))
        for r in np.linspace(1, self.h - 1 - size, rows) if rows > 1 else [(self.h - size) // 2]:
            for c in np.linspace(1, self.w - 1 - size, cols) if cols > 1 else [(self.w - size) // 2]:
                self.hole(int(round(r)), int(round(c)), size)

    def offsets(self):
        """Per ogni texel, quanto sta sotto e quanto a destra del centro della faccia."""
        yy, xx = np.mgrid[0:self.h, 0:self.w]
        return yy - (self.h - 1) / 2, xx - (self.w - 1) / 2

    def radius(self):
        return np.hypot(*self.offsets())


# --- giunzioni e pannelli ----------------------------------------------------------------------------------
@detail('groove')
def groove(p):
    p.seam_h(p.h // 2)


@detail('two_grooves')
def two_grooves(p):
    p.seam_h(p.h // 3)
    p.seam_h(2 * p.h // 3)


@detail('four_grooves')
def four_grooves(p):
    for k in range(1, 5):
        p.seam_h(int(round(k * p.h / 5)) - 1, 1, p.w - 1, 0.9)


@detail('ribs')
def ribs(p):
    for c in range(2, p.w - 2, HALF + 2):
        p.seam_v(c, 1, p.h - 1, 0.7)


@detail('fine_ribs')
def fine_ribs(p):
    for c in range(HALF, p.w - 1, 2 * HALF):
        p.seam_v(c, 1, p.h - 1, 0.5)


@detail('diagonal')
def diagonal(p):
    """Una giunzione obliqua, dall'angolo in basso a sinistra a quello in alto a destra."""
    for c in range(p.w):
        p.seam_h(int(round((p.h - 2) * (1 - c / max(1, p.w - 1)))), c, c + 1, 0.8)


@detail('two_arcs')
def two_arcs(p):
    """Due giunzioni ad arco, piu' basse al centro."""
    middle = (p.w - 1) / 2
    for top, k in ((0.15, 0.9), (0.55, 0.65)):
        for c in range(p.w):
            t = (c - middle) / max(1, middle)
            p.seam_h(int(round(p.h * top + p.h * 0.3 * (1 - t * t))), c, c + 1, k)


@detail('panel')
def panel(p):
    """Un riquadro con un bullone in ogni angolo; niente su una faccia troppo piccola."""
    if p.h < 2 * HALF + 4 or p.w < 2 * HALF + 4:
        return
    top, bottom, left, right = HALF, p.h - HALF - 2, HALF, p.w - HALF - 2
    p.seam_h(top, left, right + 2, 0.6)
    p.seam_h(bottom, left, right + 2, 0.6)
    p.seam_v(left, top, bottom + 1, 0.6)
    p.seam_v(right, top, bottom + 1, 0.6)
    for r in (top + 2, bottom - 2):
        for c in (left + 2, right - 2):
            p.bolt(r, c, 1)


@detail('back_panels')
def back_panels(p):
    """Una giunzione a V, due file verticali di forellini sotto la sua punta e una giunzione lungo ogni lato."""
    middle = (p.w - 1) / 2
    for c in range(p.w):
        t = abs(c - middle) / max(1.0, middle)
        p.seam_h(int(round(p.h * (0.15 + 0.55 * (1 - t)))), c, c + 1, 0.8)
    for c in (int(round(middle - HALF)), int(round(middle + 1))):
        for r in range(int(p.h * 0.7), p.h - 2, HALF + 1):
            p.hole(r, c, 1)
    for c in (HALF + 1, p.w - HALF - 2):
        p.seam_v(c, 1, p.h - 1, 0.5)


@detail('side_panels')
def side_panels(p):
    """Una giunzione al centro, con due bulloni in alto e due in basso ai suoi lati."""
    p.seam_v(p.w // 2, 1, p.h - 1, 0.6)
    for r in (HALF + 1, p.h - HALF - 2):
        p.bolt(r, p.w // 2 - HALF - 1, 1)
        p.bolt(r, p.w // 2 + HALF + 1, 1)


@detail('chest')
def chest(p):
    """Una giunzione lungo il bordo destro e una fila di bulloni in basso."""
    p.seam_v(p.w - 2, 1, p.h - 1, 0.5)
    for c in range(2, p.w - 2, 2 * HALF + 1):
        p.bolt(p.h - HALF - 1, c, 1)


@detail('thigh')
def thigh(p):
    """Una giunzione al centro che finisce sopra un foro."""
    p.seam_v(p.w // 2, 1, p.h - 2 * HALF - 2, 0.6)
    p.hole(p.h - 2 * HALF - 2, (p.w - HALF) // 2)


@detail('knee')
def knee(p):
    """Una luce in alto e giunzioni sugli altri tre lati."""
    p.a[1, 1:p.w - 1] += 30
    p.seam_v(1, 1, p.h - 1, 0.5)
    p.seam_v(p.w - 3, 1, p.h - 1, 0.5)
    p.seam_h(p.h - 3, 1, p.w - 1, 0.5)


@detail('shin')
def shin(p):
    """Una fascia piu' chiara in alto, due giunzioni verticali sotto e un foro in basso."""
    top = max(2, p.h // 3)
    p.seam_h(top, 1, p.w - 1, 0.9)
    p.a[1:top, 1:p.w - 1] += 10
    for c in (p.w // 4, p.w - 1 - p.w // 4):
        p.seam_v(c, top + 2, p.h - 2, 0.45)
    p.hole(p.h - 2 * HALF - 1, (p.w - HALF) // 2)


@detail('calf')
def calf(p):
    """Un'apertura scura nel terzo di mezzo, in alto, con giunzioni orizzontali sotto."""
    left, right = p.w // 3, p.w - p.w // 3
    p.a[1:p.h // 3, left:right] = p.dark
    for r in range(p.h // 3 + 2, p.h - 2, HALF + 1):
        p.seam_h(r, left, right, 0.7)


@detail('frame_plate')
def frame_plate(p):
    """Un pannello scuro in una cornice d'acciaio, con un bullone in ogni angolo se ci stanno tutti e quattro."""
    a, h, w = p.a, p.h, p.w
    b = 1 if min(h, w) < 2 * HALF + 3 else HALF     # lo spessore della cornice
    if h < 2 * b + 1 or w < 2 * b + 1:
        return
    border = np.ones((h, w), bool)
    border[b:h - b, b:w - b] = False
    steel = np.array(COLORED['f_steel'].base, float)
    a[border] = steel + (a[border] - a[border].mean(0)) * 0.6       # tiene la grana e le ombre della faccia
    a[:b, b:w - b] += 14
    a[h - b:, b:w - b] += -12
    a[b:h - b, w - b:] += -8
    a[b:h - b, b:w - b] += -9
    inner_h, inner_w = h - 2 * b, w - 2 * b
    if inner_h >= 3 and inner_w >= 3:
        a[b, b:w - b] += -7
        a[h - b - 1, b:w - b] += -3
        a[b + 1:h - b - 1, b] += -3
        a[b + 1:h - b - 1, w - b - 1] += -1
    if inner_h >= 6 and inner_w >= 6:
        for r in (b + 1, h - b - 2):
            for c in (b + 1, w - b - 2):
                p.bolt(r, c, 1)


# --- fori, fessure e bulloni -------------------------------------------------------------------------------
@detail('hole_grid')
def hole_grid(p, rows, cols):
    p.holes(rows, cols)


@detail('nozzle')
def nozzle(p):
    p.a[:] = (34, 34, 37)
    p.holes(2, 2, size=1)


@detail('slots')
def slots(p):
    """Fessure orizzontali alte mezzo pixel di modello, con la luce sul labbro di sotto."""
    for r in range(2, p.h - 2, HALF + 2):
        p.a[r:r + HALF, 2:p.w - 2] = p.dark
        if r + HALF < p.h - 1:
            p.a[r + HALF, 2:p.w - 2] += 36


@detail('louver')
def louver(p, count):
    """Fino a `count` fessure alte un texel, ognuna con la sua lamella chiara sotto, in un fondo appena piu' scuro."""
    count = min(count, max(1, (p.h - 1) // 2))
    top = max(1, (p.h - 2 * count) // 2)
    p.a[1:p.h - 1, 1:p.w - 1] += -14
    for r in range(top, top + 2 * count, 2):
        p.a[r, HALF:p.w - HALF] = p.dark
        if r + 1 < p.h - 1:
            p.a[r + 1, HALF:p.w - HALF] += 34


@detail('slit')
def slit(p, top, bottom, side):
    """Una fessura fra due altezze (frazioni della faccia), nel 60% di destra se `side` e' positivo, se no di
    sinistra."""
    r0 = int(round(p.h * top))
    r1 = max(r0 + 1, int(round(p.h * bottom)))
    c0, c1 = (int(p.w * 0.4), p.w) if side > 0 else (0, p.w - int(p.w * 0.4))
    p.a[r0:r1, c0:c1] = p.dark
    if r1 < p.h:
        p.a[r1, c0:c1] += 30


@detail('rail')
def rail(p):
    """Una scanalatura verticale al centro, con un bullone in cima e uno in fondo."""
    c = p.w // 2
    p.a[1:p.h - 1, c] = p.dark
    if c + 1 < p.w:
        p.a[1:p.h - 1, c + 1] += 24
    for r in (1, p.h - 3):
        p.bolt(r, max(0, c - 1), 1)


@detail('center_bolt')
def center_bolt(p):
    p.bolt((p.h - HALF) // 2, (p.w - HALF) // 2, min(HALF, max(1, min(p.h, p.w) - 2)))


@detail('bolt_column')
def bolt_column(p):
    for r in range(HALF, p.h - HALF, 2 * HALF + 1):
        p.bolt(r, (p.w - HALF) // 2, min(HALF, p.w))


@detail('rivets_on_top')
def rivets_on_top(p):
    for c in range(1, p.w - 1, 2 * HALF + 1):
        p.bolt(0, c, 1)


@detail('rivet_row')
def rivet_row(p):
    """Una fila di rivetti poco sopra la meta'."""
    for c in range(HALF + 1, p.w - HALF - 1, 3 * HALF):
        p.bolt(max(0, p.h // 2 - HALF - 1), c, 1)


# --- forme tonde -------------------------------------------------------------------------------------------
@detail('disc')
def disc(p, diameter, style=None):
    """Un disco di diametro dato, in pixel di modello. Con 'ring' resta il colore della faccia solo nella corona di
    fuori, larga un quinto del raggio."""
    edge, d = diameter * DENSITY / 2, p.radius()
    if style == 'ring':
        p.a[(d > edge) | (d < edge * 0.8)] = (46, 46, 50)
    else:
        p.a[d > edge] += -46
    p.a[(d > edge - 1.0) & (d <= edge)] += 26
    if style != 'ring':
        p.a[np.abs(d - edge * 0.62) < 0.55] += -40
        p.a[d < edge * 0.32] += 18


@detail('two_rings')
def two_rings(p):
    edge, d = min(p.h, p.w) / 2 - 0.6, p.radius()
    for r in (edge, edge * 0.55):
        p.a[np.abs(d - r) < 0.55] += p.seam * 0.9
    p.a[d < edge * 0.3] += 30


@detail('lens')
def lens(p):
    p.a[:] = (30, 32, 36)
    p.a[np.abs(p.radius() - (min(p.h, p.w) / 2 - 0.6)) < 0.55] += 60


@detail('brass_hub')
def brass_hub(p, diameter):
    edge, d = diameter * DENSITY / 2, p.radius()
    p.a[d <= edge] = (176, 138, 64)
    p.a[(d > edge - 1.0) & (d <= edge)] += -30
    p.a[d < edge * 0.35] = p.dark


@detail('fan')
def fan(p):
    """Una ventola: un bordo, quattro pale appena curve e il mozzo."""
    dy, dx = p.offsets()
    d, angle = np.hypot(dy, dx), np.arctan2(dy, dx)
    edge = min(p.h, p.w) / 2 - 0.5
    p.a[d > edge] += -20
    p.a[np.abs(d - edge) < 0.6] += p.seam
    p.a[(d < edge - 1) & (d > edge * 0.3) & (((angle + d * 0.15) * 4 / math.pi) % 2 < 0.8)] += -55
    p.a[d <= edge * 0.3] += 35


@detail('portholes')
def portholes(p):
    """Due cerchietti a meta' altezza."""
    yy, xx = np.mgrid[0:p.h, 0:p.w]
    for middle in (p.w // 2 - 2 * HALF - 1, p.w // 2 + 2 * HALF):
        d = np.hypot(yy - p.h // 2, xx - middle)
        p.a[d < 1.0] += -30
        p.a[(d >= 1.0) & (d < 1.8)] += 30


# --- luci e ombre su tutta la faccia -----------------------------------------------------------------------
@detail('shift_tone')
def shift_tone(p, amount):
    p.a += amount


@detail('bulge')
def bulge(p):
    """Un riflesso morbido in alto a sinistra."""
    yy, xx = np.mgrid[0:p.h, 0:p.w]
    p.a += (22 * np.exp(-(((xx - p.w * 0.35) / (p.w * 0.35)) ** 2
                          + ((yy - p.h * 0.3) / (p.h * 0.4)) ** 2)))[..., None]


@detail('crest')
def crest(p):
    """Un riflesso orizzontale sopra la meta' e i due lati in ombra."""
    p.a += -12
    r = max(1, int(round(p.h * 0.4)))
    if p.h >= 4:
        p.a[r, 1:p.w - 1] += 46
        p.a[r + 1, 1:p.w - 1] += 22
    if p.w >= 4:
        p.a[:, [0, p.w - 1]] += -30
        p.a[:, [1, p.w - 2]] += -12


@detail('bands')
def bands(p):
    for r in range(1, p.h - 1, 2 * HALF):
        p.a[r] += -30


@detail('knuckles')
def knuckles(p):
    """Righe chiare, ognuna con la sua ombra sotto."""
    for r in range(1, p.h - 1, HALF + 1):
        p.a[r, 1:p.w - 1] += 28
        p.a[r + 1, 1:p.w - 1] += -20


@detail('finger_joint')
def finger_joint(p):
    if p.h >= 3:
        p.a[p.h // 2] += -38


# --- luci accese -------------------------------------------------------------------------------------------
@detail('lamp')
def lamp(p, down, across):
    """Una spia in un quadrato scuro, a una frazione dell'altezza e della larghezza."""
    r, c = int(round(down * (p.h - HALF))), int(round(across * (p.w - HALF)))
    p.a[max(0, r - 1):r + HALF + 1, max(0, c - 1):c + HALF + 1] = p.dark
    p.a[r:r + HALF, c:c + HALF] = LAMP_RGB
    p.glow[r:r + HALF, c:c + HALF] = True


@detail('sensor')
def sensor(p):
    """Una fascia scura a meta' altezza, con una spia di un texel a ogni capo."""
    r = p.h // 2
    p.a[r - 1:r + 1, 1:p.w - 1] = (30, 30, 34)
    for c in (1, p.w - 2):
        p.a[r - 1, c] = LAMP_RGB
        p.glow[r - 1, c] = True
