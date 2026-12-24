"""L'usura dei pezzi: gli stati dopo lo 0 si ricavano da quello, piu' scuri e con graffi, ammaccature, crepe e
bruciature.

Un segno parte da un texel spento, a caso, e non esce mai dalla sua faccia.
"""
from dataclasses import dataclass

import numpy as np

from heavy_design.atlas import HALF, PIECE_BAND, STATES, STATE_STEP
from heavy_design.materials import gray_rgb


@dataclass(frozen=True)
class Level:
    """Quanto e' consumato uno stato."""
    dim: float              # per quanto si moltiplicano i grigi delle zone tinte; le altre scuriscono meno, il 45%
    scratches: float        # di ogni tipo di segno, la parte dei texel che copre, piu' o meno
    dents: float
    cracks: float = 0
    burns: float = 0


# stato -> quanto e' consumato: dopo quello integro, danneggiato, critico e rotto (design exoframe pesante §14.4). Con
# un livello in piu' o in meno degli stati dell'atlante il modulo non si carica.
LEVELS = dict(zip(range(1, STATES), (
    Level(dim=0.80, scratches=0.010, dents=0.010),
    Level(dim=0.60, scratches=0.016, dents=0.020, cracks=0.006, burns=0.012),
    Level(dim=0.46, scratches=0.010, dents=0.030, cracks=0.014, burns=0.030),
), strict=True))
# Gli occhi spenti dello stato rotto: il colore di una luce morta, lo stesso delle spie rotte del telaio di oggi
# (tools/art/paint.py; design exoframe pesante §14.4).
BROKEN_EYE_RGB = (48, 18, 14)


def walk(rng, owner, r, c, steps):
    """I texel di un cammino a caso da (r, c), che finisce dopo `steps` passi o dove uscirebbe dalla faccia."""
    face = owner[r, c]
    dr, dc = rng.choice([-1, 0, 1]), rng.choice([-1, 1])
    for _ in range(steps):
        if not (0 <= r < owner.shape[0] and 0 <= c < owner.shape[1]) or owner[r, c] != face:
            return
        yield r, c
        if rng.random() < 0.35:
            dr = rng.choice([-1, 0, 1])
        if rng.random() < 0.2:
            dc = rng.choice([-1, 0, 1])
        r += dr
        c += dc if dr or dc else 1


def wear(tex, glow, zone, owner, rng):
    """Riempie le fasce degli stati dopo lo 0 di `tex` e di `glow` con lo stato 0 consumato. `zone` e `owner` dicono di
    chi e' ogni texel."""
    whole = slice(*PIECE_BAND)
    zone, owner = zone[whole], owner[whole]
    tinted = np.isin(zone, ('p1', 'p2'))
    starts = np.argwhere((zone != '') & ~glow[whole])
    for state, level in LEVELS.items():
        a, lit = tex[whole].copy(), glow[whole].copy()
        a[..., :3] *= np.where(tinted, level.dim, 0.55 + 0.45 * level.dim)[..., None]
        marks(a, owner, starts, level, rng)
        a[..., :3] = np.where(tinted[..., None], gray_rgb(a[..., :3].mean(axis=2)), a[..., :3])
        if state == STATES - 1:
            # nel rotto meta' dei texel degli occhi si spegne
            rows, cols = np.nonzero(lit & (zone == 'n'))
            half = slice(len(rows) // 2)
            a[rows[half], cols[half], :3] = BROKEN_EYE_RGB
            lit[rows[half], cols[half]] = False
        band = slice(PIECE_BAND[0] + state * STATE_STEP, PIECE_BAND[1] + state * STATE_STEP)
        tex[band], glow[band] = np.clip(a, 0, 255), lit


def marks(a, owner, starts, level, rng):
    """I segni di uno stato: graffi chiari, ammaccature, crepe scure e bruciature, in quest'ordine."""
    def pick(share, area):
        # tanti punti di partenza che segni di `area` texel coprano la parte `share`
        return starts[rng.choice(len(starts), int(len(starts) * share / area))]

    light = 38 * level.dim + 10
    for r, c in pick(level.scratches, 3 * HALF * HALF):
        for spot in walk(rng, owner, r, c, int(rng.integers(2, 5)) * HALF):
            a[spot][:3] = np.minimum(255, a[spot][:3] + light)
    for r, c in pick(level.dents, HALF * HALF):
        spot = slice(r, r + HALF), slice(c, c + HALF)
        a[spot][owner[spot] == owner[r, c], :3] *= 0.62
    for r, c in pick(level.cracks, 4 * HALF * HALF):
        for spot in walk(rng, owner, r, c, int(rng.integers(4, 11)) * HALF):
            a[spot][:3] *= 0.3
    for r, c in pick(level.burns, 6 * HALF * HALF):
        spot = slice(max(0, r - HALF), r + HALF + 1), slice(max(0, c - HALF), c + HALF + 1)
        burnt = owner[spot] == owner[r, c]
        burnt[burnt] = rng.random(np.count_nonzero(burnt)) < 0.7
        a[spot][burnt, :3] *= 0.55
