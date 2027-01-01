"""I controlli della forma e della pittura del pesante (design exoframe pesante §14.6).

Una funzione per regola: riceve i cubi che le servono e rende un messaggio per problema; closed() e connected() anche
un conto. Le facce sovrapposte le cerca surfaces.overlaps(). check() e check_paint() chiamano tutte le regole, e
heavy.py non scrive nulla se una trova qualcosa. Che ognuna sappia fallire lo dicono le prove 30-40 di
tools/art/selftest.py.
"""
import json
import os

import numpy as np

from exo import FACES, PILOT, TOP_PIVOT
from heavy_design.atlas import ATLAS_SIZE, FRAME_BAND, PIECE_BAND, STATES, STATE_STEP
from heavy_design.export import GROUPS, ZONES, bones
from heavy_design.limbs import HAND_CLOSED, HAND_ROOM
from heavy_design.materials import COLORED, GRAY
from heavy_design.shapes import Cube, mirror_box, quarter, rotation_matrix
from heavy_design.surfaces import EPS, bounds, corners, overlaps

# Nel gioco la tuta si disegna SUIT_SCALE volte piu' grande, attorno ai piedi, e il pilota resta a grandezza normale,
# sollevato di PILOT_LIFT_PX pixel (design exoframe pesante §3.1). Ognuna sola sulla sua riga, come in exo.py, perche'
# un test in Java le possa leggere.
SUIT_SCALE = 3.0
PILOT_LIFT_PX = 36.0
# di quanti gradi si china al massimo la testa della tuta (design exoframe pesante §3.2)
HEAD_TILT = 20
# a questa distanza, in pixel di modello, due cubi si toccano
TOUCH = 1e-3

# Il riempimento che dice se la tuta e' chiusa: il lato di una cella e la scatola in cui si allarga.
CELL = 0.25
FILL_BOX = (-7, 12, -6), (7, 28, 6)
# Le due aperture che restano, come tappi sottili. In upper.py ci sono i vuoti tagliati nelle piastre: la sua WINDOW e'
# la stessa finestra, ma arriva al davanti (z -4,75), e COCKPIT e' tutto l'abitacolo.
WINDOW = (-2.25, 16.5, -2.25), (2.25, 22.5, -1.5)       # nel telaio nudo il pilota si vede da qui
# La fessura fra il pavimento dell'abitacolo e la parete davanti. Chiuderla allungando il pavimento crea due facce
# sovrapposte che si vedono e sposta tre quarti dell'atlante; con il torso montato e' solo una riga scura, da cui il
# pilota non si vede mai (design exoframe pesante §14.6).
FLOOR_GAP = (-2.75, 15.5, -1.5), (2.75, 15.75, -1.25)

# la geometria del telaio di oggi, che ha le ossa della mod
TODAY_GEO = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', '..', 'src', 'main', 'resources',
                         'assets', 'redstone_exoframes', 'geo', 'exoframe.geo.json')


def _label(cube):
    return f'{cube.group} "{cube.name}"'


# --- parole, ossa e cubi --------------------------------------------------------------------------------------
def known_words(cubes):
    """La parte, la zona e il materiale di ogni cubo, e le facce dei suoi dettagli, sono parole che esistono. Con una
    sbagliata il cubo o il dettaglio sparirebbe senza che nulla lo dica, o la pittura si fermerebbe senza dire su quale
    cubo. Le copie specchiate hanno le parole del loro cubo; le decalcomanie non si dipingono, e il loro materiale non
    conta."""
    problems = []
    for cube in cubes:
        if cube.mirror_of is not None:
            continue
        words = [('parte sconosciuta', cube.group, GROUPS.values()),
                 ('zona sconosciuta', cube.zone, ('frame', 'decal', *ZONES))]
        if cube.zone != 'decal':
            words.append(('materiale sconosciuto', cube.material, (*GRAY, *COLORED)))
        words += [('dettagli su una faccia sconosciuta', face, FACES) for face in cube.details]
        problems += [f'cubo {_label(cube)}: {what} "{word}"' for what, word, known in words if word not in known]
    return problems


def bone_layout(found, extra=()):
    """Le ossa (export.bones) sono quelle del telaio di oggi: nomi, genitori, perni e ordine. In piu' il pesante ha
    le ossa a parte del telaio (`extra`, i loro nomi nel file): ognuna viene dopo il suo genitore, che e' un osso del
    telaio, e ha il perno sulla griglia degli ottavi."""
    with open(TODAY_GEO, encoding='utf-8') as f:
        wanted = json.load(f)['minecraft:geometry'][0]['bones']
    found, wanted = ([{k: v for k, v in bone.items() if k != 'cubes'} for bone in side] for side in (found, wanted))
    added = [bone for bone in found if bone['name'] in extra]
    found = [bone for bone in found if bone['name'] not in extra]
    names = [bone['name'] for bone in found]
    problems = []
    for bone in added:
        parent = bone.get('parent', '')
        if not parent.startswith('frame') or parent not in names or not bone['name'].startswith(parent + '_'):
            problems.append(f'ossa: {bone["name"]} non e\' figlio di un osso del telaio con il suo nome davanti')
        elif any(abs(v * 8 - round(v * 8)) > 1e-9 for v in bone['pivot']):
            problems.append(f'ossa: il perno di {bone["name"]}, {bone["pivot"]}, non sta sulla griglia degli ottavi')
    problems += [f'ossa: al posto {i} c\'e\' {a} invece di {b}' for i, (a, b) in enumerate(zip(found, wanted)) if a != b]
    if len(found) != len(wanted):
        problems.append(f'ossa: sono {len(found)} invece di {len(wanted)}')
    return problems


def turned_cubes(cubes):
    """Un cubo ruotato gira su un asse solo e attorno al suo centro."""
    problems = []
    for cube in cubes:
        if not cube.rotation:
            continue
        if sum(abs(angle) > EPS for angle in cube.rotation) != 1:
            problems.append(f'cubo {_label(cube)}: gira di {cube.rotation} gradi, non su un asse solo')
        if any(abs(p - (a + b) / 2) > EPS for p, a, b in zip(cube.pivot, cube.lo, cube.hi)):
            problems.append(f'cubo {_label(cube)}: gira attorno a {cube.pivot}, che non e\' il suo centro')
    return problems


def quarter_grid(cubes):
    """Le misure di un cubo dritto sono quarti di pixel."""
    return [f'cubo {_label(c)}: fuori dai quarti di pixel, da {c.lo} a {c.hi}' for c in cubes
            if not c.rotation and any(abs(v - quarter(v)) > EPS for v in (*c.lo, *c.hi))]


# --- pilota ---------------------------------------------------------------------------------------------------
def _pilot(lift):
    """Le parti del pilota (exo.PILOT) in pixel di modello, allargate del margine che la tuta deve lasciare: (nome,
    margine in pixel del giocatore, minimo, massimo)."""
    for part, lo, hi, margin in PILOT:
        lo, hi = mirror_box(lo, hi)     # exo.py usa la x del file
        yield (part, margin, tuple((v + up - margin) / SUIT_SCALE for v, up in zip(lo, (0, lift, 0))),
               tuple((v + up + margin) / SUIT_SCALE for v, up in zip(hi, (0, lift, 0))))


def _gap(a, b):
    """Quanto vuoto c'e' fra due cubi, anche ruotati, lungo l'asse che li separa di piu'; se e' negativo, uno entra
    nell'altro. Gli assi che contano sono le normali delle facce dei due e i prodotti vettoriali dei loro spigoli: se
    due scatole non si toccano, ce n'e' sempre uno che le separa."""
    edges = [rotation_matrix(c.rotation).T if c.rotation else np.eye(3) for c in (a, b)]
    axes = np.concatenate([*edges, np.cross(edges[0][:, None], edges[1][None]).reshape(-1, 3)])
    lengths = np.linalg.norm(axes, axis=1)
    axes = axes[lengths > EPS] / lengths[lengths > EPS, None]       # due spigoli paralleli non danno un asse
    (a_lo, a_hi), (b_lo, b_hi) = ((along.min(axis=0), along.max(axis=0))
                                  for along in (corners(c) @ axes.T for c in (a, b)))
    return np.maximum(b_lo - a_hi, a_lo - b_hi).max()


def _too_close(cubes, lift, **turn):
    """I cubi dentro il margine di una parte del pilota, girato come dice `turn`. Qualcuno tocca proprio il margine: e'
    troppo vicino solo chi ci entra di piu' di EPS."""
    problems = []
    for part, margin, lo, hi in _pilot(lift):
        body = Cube('pilot', 'frame', lo, hi, None, name=part, **turn)
        problems += [f'pilota ({part}): {_label(c)} a meno di {margin} px del giocatore'
                     for c in cubes if _gap(c, body) < -EPS]
    return problems


def pilot_clear(cubes, lift=PILOT_LIFT_PX):
    """La tuta non entra nei margini del pilota: 0,5 pixel del giocatore attorno alla testa, 0,25 attorno a busto e
    braccia."""
    return _too_close(cubes, lift)


def tilted_head(cubes, degrees=HEAD_TILT):
    """Lo stesso, per la testa della tuta con l'elmo, girata in giu' (il muso scende). In su e di lato non tocca mai:
    con il segno sbagliato la regola passerebbe sempre. Qui si gira invece il pilota in su, attorno allo stesso perno:
    fra i due e' lo stesso, e il pilota resta un cubo ruotato su un asse solo."""
    return [f'testa girata in giu\' di {degrees} gradi: {problem}' for problem in
            _too_close(cubes, PILOT_LIFT_PX, rotation=(degrees, 0, 0), pivot=TOP_PIVOT['armorHead'])]


# --- chiuso e collegato ---------------------------------------------------------------------------------------
def _cells(lo, hi):
    """Le celle di FILL_BOX che stanno tutte fra i due vertici di una scatola."""
    first = np.array(FILL_BOX[0]) / CELL
    start, stop = np.ceil(np.array(lo) / CELL - EPS) - first, np.floor(np.array(hi) / CELL + EPS) - first
    return tuple(slice(max(0, int(a)), max(0, int(b))) for a, b in zip(start, stop))


def _spread(filled, empty):
    """Le celle riempite e, dei loro sei vicini, quelli vuoti."""
    out = filled.copy()
    for axis in range(3):
        before, after = np.moveaxis(filled, axis, 0), np.moveaxis(out, axis, 0)     # viste delle due matrici
        after[1:] |= before[:-1]
        after[:-1] |= before[1:]
    return out & empty


def closed(cubes, openings):
    """Dal pilota non si esce, se si tappano le aperture date: il vuoto si riempie a partire da lui e dai suoi margini,
    una cella dopo l'altra, e non deve arrivare al bordo di FILL_BOX. I cubi dritti stanno sui quarti di pixel, quindi
    il conto e' esatto; quelli ruotati valgono come vuoto, che e' piu' severo. Rende i problemi e quante celle ha
    riempito."""
    empty = np.ones([int((b - a) / CELL) for a, b in zip(*FILL_BOX)], bool)
    for lo, hi in [*((c.lo, c.hi) for c in cubes if not c.rotation), *openings]:
        empty[_cells(lo, hi)] = False
    filled, border = np.zeros_like(empty), np.ones_like(empty)
    for _, _, lo, hi in _pilot(PILOT_LIFT_PX):
        filled[_cells(lo, hi)] = True
    filled &= empty
    border[1:-1, 1:-1, 1:-1] = False
    count = 0
    while filled.sum() > count:
        count = int(filled.sum())
        filled = _spread(filled, empty)
        out = np.argwhere(filled & border)
        if len(out):
            suit = 'il telaio nudo' if all(c.zone == 'frame' for c in cubes) else 'il telaio con il torso montato'
            spot = ' '.join(f'{v:g}' for v in FILL_BOX[0] + (out[0] + 0.5) * CELL)
            return [f'chiuso: {suit} e\' aperto, dal pilota si arriva fuori, in ({spot})'], count
    return [], count


def connected(cubes):
    """I cubi del telaio, di tutte le ossa insieme, sono un gruppo solo: da ognuno si arriva agli altri passando per
    cubi che si toccano. Osso per osso "hip beam" resterebbe fuori, perche' tocca solo le gambe. Il contatto si misura
    sui cubi ruotati, non sulle scatole che li contengono: cosi' e' la sola regola che si accorge se le rotazioni hanno
    il segno sbagliato. Di un cubo solo non sempre, perche' girato al contrario puo' toccare gli altri lo stesso, e dei
    pezzi mai, perche' qui non ci sono. Rende un messaggio per ogni cubo fuori dal gruppo piu' grande, e quanti cubi ha
    il gruppo."""
    lo, hi = (np.array(side) for side in zip(*map(bounds, cubes)))
    apart = np.maximum(lo[:, None] - hi[None], lo[None] - hi[:, None]).max(axis=2)
    group = np.arange(len(cubes))
    for i, j in np.argwhere(np.triu(apart <= TOUCH, 1)):
        if group[i] != group[j] and _gap(cubes[i], cubes[j]) <= TOUCH:
            group[group == group[j]] = group[i]
    main = np.bincount(group).argmax()
    return ([f'collegato: {_label(c)} non tocca il resto del telaio' for c, g in zip(cubes, group) if g != main],
            int(np.count_nonzero(group == main)))


# --- atlante e pittura ----------------------------------------------------------------------------------------
def atlas_rects(cubes):
    """Il rettangolo di ogni faccia sta nella fascia della sua zona e non ne copre un altro; le fasce di tutti gli stati
    stanno nell'atlante."""
    problems = []
    rows = PIECE_BAND[0] + STATES * STATE_STEP
    if rows > ATLAS_SIZE:
        problems.append(f'atlante: con {STATES} stati dei pezzi servono {rows} righe, ce ne sono {ATLAS_SIZE}')
    bands = {'frame': FRAME_BAND, 'decal': (FRAME_BAND[1], PIECE_BAND[0])}
    taken = np.zeros((ATLAS_SIZE, ATLAS_SIZE), bool)
    for cube in cubes:
        first, end = bands.get(cube.zone, PIECE_BAND)
        for face, (u, v, w, h) in cube.uv.items():
            spot = taken[v:v + h, u:u + w]
            if u < 0 or u + w > ATLAS_SIZE or v < first or v + h > end:
                problems.append(f'atlante: la faccia {face} di {_label(cube)} fuori dalle sue righe, {first}-{end - 1}')
            elif spot.any():
                problems.append(f'atlante: la faccia {face} di {_label(cube)} ne copre un\'altra')
            spot[:] = True
    return problems


def worn_states(cubes, atlas):
    """Ogni zona di ogni pezzo e' in media piu' scura a ogni stato, da integra a rotta. Le copie specchiate hanno i
    texel del loro cubo."""
    zones = {}
    for cube in cubes:
        if cube.zone not in ('frame', 'decal') and cube.mirror_of is None:
            zones.setdefault(f'{cube.group} {cube.zone}', []).extend(cube.uv.values())
    gray, problems = atlas[..., :3].mean(axis=2), []
    for zone, rects in zones.items():
        light = [np.concatenate([gray[v + down:v + down + h, u:u + w].ravel() for u, v, w, h in rects]).mean()
                 for down in range(0, STATES * STATE_STEP, STATE_STEP)]
        if any(b >= a for a, b in zip(light, light[1:])):
            steps = ', '.join(f'{v:.1f}' for v in light)
            problems.append(f'usura: {zone} non scurisce a ogni stato, luminosita\' media {steps}')
    return problems


# --- tutte insieme --------------------------------------------------------------------------------------------
def _turned_z(cube, pivot, degrees):
    """La scatola di un cubo dritto girato attorno all'asse z che passa per il perno, di un multiplo di 90 gradi
    (positivo: da x verso y)."""
    (x0, y0, z0), (x1, y1, z1) = cube.lo, cube.hi
    points = [(x0 - pivot[0], y0 - pivot[1]), (x1 - pivot[0], y1 - pivot[1])]
    for _ in range(int(round(degrees / 90.0)) % 4):
        points = [(-y, x) for x, y in points]
    xs, ys = sorted(p[0] + pivot[0] for p in points), sorted(p[1] + pivot[1] for p in points)
    return (xs[0], ys[0], z0), (xs[1], ys[1], z1)


def _inside(a, b):
    """Di quanto due scatole entrano una nell'altra: zero se si toccano soltanto."""
    return max(0.0, min(min(a[1][i], b[1][i]) - max(a[0][i], b[0][i]) for i in range(3)))


def moving_parts(model):
    """Le ossa a parte del telaio, cioe' le parti che il gioco muove: oggi le dita e il pollice di ogni mano
    (limbs.HAND_CLOSED dice di quanto girano per chiudersi, attorno all'asse z del loro perno). Ogni osso ha i suoi
    cubi, dritti; aperta e chiusa la mano sta nell'ingombro della mano di prima (limbs.HAND_ROOM), cosi' quello che
    e' stato misurato attorno alla tuta vale ancora; e non entra nei cubi fermi del braccio, nei suoi pezzi, ne' un
    osso nell'altro. Il passaggio da aperta a chiusa non si guarda."""
    problems = []
    for side, sign in (('rarm', 1), ('larm', -1)):
        declared = [name for group, name in model.pivots if group == side]
        if sorted(declared) != sorted(HAND_CLOSED):
            problems.append(f'ossa a parte di {side}: sono {sorted(declared)}, non {sorted(HAND_CLOSED)}')
            continue
        (x0, y0, z0), (x1, y1, z1) = HAND_ROOM
        room = ((x0, y0, z0), (x1, y1, z1)) if sign > 0 else ((-x1, y0, z0), (-x0, y1, z1))
        still = [c for c in model.cubes if c.group == side and c.zone != 'decal' and not c.bone and not c.rotation]
        posed = {}
        for name in declared:
            cubes = [c for c in model.cubes if c.group == side and c.bone == name]
            if not cubes:
                problems.append(f'osso a parte {name} di {side}: senza cubi')
            problems += [f'osso a parte {name}: {_label(c)} e\' ruotato' for c in cubes if c.rotation]
            for pose, degrees in (('aperta', 0.0), ('chiusa', sign * HAND_CLOSED[name])):
                posed[name, pose] = [(_turned_z(c, model.pivots[side, name], degrees), c) for c in cubes
                                     if not c.rotation]
        for (name, pose), boxes in posed.items():
            for box, cube in boxes:
                if any(box[0][i] < room[0][i] - TOUCH or box[1][i] > room[1][i] + TOUCH for i in range(3)):
                    problems.append(f'mano {pose}: {_label(cube)} esce dall\'ingombro della mano di prima, '
                                    f'{box[0]}-{box[1]}')
                problems += [f'mano {pose}: {_label(cube)} entra in {_label(other)}' for other in still
                             if _inside(box, (other.lo, other.hi)) > TOUCH]
                for (other_name, other_pose), others in posed.items():
                    if other_pose == pose and other_name > name:
                        problems += [f'mano {pose}: {_label(cube)} entra in {_label(other)}' for other_box, other
                                     in others if _inside(box, other_box) > TOUCH]
    return problems


def check(model):
    """I problemi della forma e dell'atlante."""
    suit = [c for c in model.cubes if c.zone != 'decal']
    frame = [c for c in suit if c.zone == 'frame']
    extra = [bone['name'] for bone in bones(model) if bone.get('parent', '').startswith('frame')]
    return [
        *known_words(model.cubes),
        *bone_layout(bones(model), extra),
        *moving_parts(model),
        *turned_cubes(model.cubes),
        *quarter_grid(model.cubes),
        *pilot_clear(suit),
        *tilted_head([c for c in suit if c.group == 'head']),
        *overlaps(model),
        *closed([c for c in suit if c.group == 'body'], [FLOOR_GAP])[0],
        *closed([c for c in frame if c.group == 'body'], [FLOOR_GAP, WINDOW])[0],
        *connected(frame)[0],
        *atlas_rects(model.cubes),
    ]


def check_paint(model, atlas):
    """I problemi della pittura. La maschera la guarda gia' GlowMaskTest, nei test Java."""
    return worn_states(model.cubes, atlas)
