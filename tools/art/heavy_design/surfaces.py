"""Le facce del pesante che non si vedono mai, da non disegnare, e quelle che si sovrappongono, da non avere.

Due facce sovrapposte stanno sullo stesso piano, girate dalla stessa parte, e si coprono, anche solo in parte: nel gioco
si contendono la profondita' e si vedono a strisce. Contano solo se si vedono, cioe' se almeno un punto della zona
comune resta fuori da tutti i cubi che ci sono sempre insieme a loro.
"""
import numpy as np

from exo import FACES
from heavy_design.shapes import FACE_AXES, MIRROR_FACES, rotation_matrix

# asse -> gli altri due
OTHER_AXES = ((1, 2), (0, 2), (0, 1))
# sotto questa distanza due piani sono lo stesso, e sotto questa larghezza una zona comune non c'e'
EPS = 1e-6
# quanto davanti o dietro a un piano si guarda per sapere se li' c'e' un cubo
NEAR = 1e-3


def side(cube, axis, sign):
    """La quota, sul suo asse, della faccia girata verso sign."""
    return cube.hi[axis] if sign > 0 else cube.lo[axis]


def hidden(cube, face, others):
    """Se una faccia di un cubo dritto sta tutta dentro o contro un altro cubo dritto."""
    axis, sign = FACE_AXES[face]
    plane = side(cube, axis, sign)
    for other in others:
        lo, hi = other.lo[axis], other.hi[axis]
        if ((lo <= plane < hi) if sign > 0 else (lo < plane <= hi)) \
                and all(other.lo[i] <= cube.lo[i] and other.hi[i] >= cube.hi[i] for i in OTHER_AXES[axis]):
            return True
    return False


def before(model):
    """I cubi com'erano prima delle toppe: quelli che non vengono da una toppa, piu' quelli che le toppe hanno
    tolto. Senza toppe sono tutti i cubi."""
    return [c for c in model.cubes if c.patch is None] + [c for _, c in model.legacy]


def cull(model):
    """Toglie ai cubi dritti le facce che non si possono vedere. Una faccia del telaio la nasconde solo il telaio dello
    stesso osso, che c'e' sempre; una di un pezzo anche gli altri cubi del suo pezzo. Un cubo e la sua copia specchiata
    hanno le stesse facce, perche' hanno gli stessi texel: una cade solo se e' nascosta da tutti e due i lati, cosi' un
    cubo messo da un lato solo non apre un buco dall'altro. I cubi ruotati e le decalcomanie tengono le facce che hanno,
    e le loro copie le stesse. Riparte ogni volta dalle sei facce: chi aggiunge o toglie un cubo la richiama.

    Un cubo di un osso a parte (Cube.bone) si muove: lo nascondono solo i cubi del suo stesso osso, e lui non nasconde
    quelli degli altri. Le toppe non cambiano le facce di nessun altro: i cubi che non vengono da una toppa, e quelli
    che una toppa ha tolto (Model.legacy), hanno le facce di allora, cioe' le nascondono gli uni e gli altri e non i
    cubi aggiunti (before); solo i cubi aggiunti da una toppa guardano com'e' fatta la tuta adesso. Una faccia che una
    toppa ha scoperto resta quindi senza disegno: il gioco disegna le facce da tutti e due i lati, e da dietro si
    vede il rovescio di quella davanti."""
    for cube in model.cubes + [c for _, c in model.legacy]:
        if cube.zone == 'decal' or cube.rotation:
            continue
        around = [c for c in model.cubes if c.bone == cube.bone] if cube.patch else before(model)
        others = [c for c in around if c.group == cube.group and c is not cube and not c.rotation
                  and (c.zone == 'frame' if cube.zone == 'frame' else c.zone != 'decal')]
        cube.faces = {face for face in FACES if not hidden(cube, face, others)}
    for cube in model.cubes + [c for _, c in model.legacy]:
        original = cube.mirror_of
        if original is None:
            continue
        if cube.zone != 'decal' and not cube.rotation:
            original.faces |= {MIRROR_FACES.get(face, face) for face in cube.faces}
        cube.faces = {MIRROR_FACES.get(face, face) for face in original.faces}


def turn_axis(cube):
    """L'asse attorno a cui gira un cubo ruotato."""
    return next(i for i in range(3) if abs(cube.rotation[i]) > 1e-9)


def corners(cube):
    """Gli otto vertici, dove li porta la rotazione."""
    points = np.array([[x, y, z] for x in (cube.lo[0], cube.hi[0]) for y in (cube.lo[1], cube.hi[1])
                       for z in (cube.lo[2], cube.hi[2])])
    if cube.rotation:
        pivot = np.array(cube.pivot)
        points = (points - pivot) @ rotation_matrix(cube.rotation).T + pivot
    return points


def bounds(cube):
    """La scatola dritta piu' piccola che contiene il cubo."""
    if not cube.rotation:
        return cube.lo, cube.hi
    points = corners(cube)
    return tuple(points.min(axis=0)), tuple(points.max(axis=0))


def inside(cube, point, margin=EPS):
    """Se un punto sta dentro il cubo, ad almeno `margin` dalle sue facce."""
    if cube.rotation:
        pivot = np.array(cube.pivot)
        point = rotation_matrix(cube.rotation).T @ (point - pivot) + pivot
    return all(cube.lo[i] + margin < point[i] < cube.hi[i] - margin for i in range(3))


def samples(lo, hi, step):
    """Punti dentro (lo, hi) a distanza al piu' `step`, e sempre almeno quello di mezzo: anche una striscia piu'
    sottile del passo viene guardata."""
    n = max(1, int(np.ceil((hi - lo) / step - 1e-9)))
    return lo + (np.arange(n) + 0.5) * (hi - lo) / n


def common(a, b, axis):
    """La zona comune di due scatole (minimo, massimo) sui due assi diversi da `axis`: due intervalli, o None se non
    c'e'."""
    zone = [(max(a[0][i], b[0][i]), min(a[1][i], b[1][i])) for i in OTHER_AXES[axis]]
    return zone if all(hi - lo > EPS for lo, hi in zone) else None


def present_with(model, a, b):
    """I cubi che ci sono sempre quando ci sono tutti e due: il telaio delle loro ossa e, di ognuno dei due che e' un
    pezzo, gli altri cubi del pezzo."""
    frames = {a.group, b.group}
    pieces = {c.group for c in (a, b) if c.zone not in ('frame', 'decal')}
    return [c for c in model.cubes if c is not a and c is not b and c.zone != 'decal'
            and c.group in (frames if c.zone == 'frame' else pieces)]


def exposed(model, a, b, axis, plane, sign, zone, step, frame=None):
    """Se due facce sul piano `plane` dell'asse `axis`, girate verso `sign`, hanno in comune un punto che si vede.
    Prova la zona comune a passi di `step`: il punto subito dietro il piano deve stare in tutti e due i cubi, perche'
    di un cubo ruotato la zona conosce solo la scatola che lo contiene, e quello subito davanti in nessun altro cubo.
    Con frame=(matrice, perno) asse, piano e zona sono nello spazio del cubo `a` prima della sua rotazione."""
    covers = present_with(model, a, b)
    u, v = OTHER_AXES[axis]
    normal = np.eye(3)[axis] * sign
    if frame:
        matrix, pivot = frame
        normal = matrix @ normal
    for s in samples(*zone[0], step):
        for t in samples(*zone[1], step):
            point = np.zeros(3)
            point[axis], point[u], point[v] = plane, s, t
            if frame:
                point = matrix @ (point - pivot) + pivot
            behind, ahead = point - normal * NEAR, point + normal * NEAR
            if inside(a, behind) and inside(b, behind) and not any(inside(c, ahead) for c in covers):
                return True
    return False


def straight_overlaps(model):
    """Le coppie fra le facce dei cubi dritti: (cubo, altro cubo, asse, verso), come i due rilevatori qui sotto."""
    found = []
    for face in FACES:
        axis, sign = FACE_AXES[face]
        cubes = [c for c in model.cubes if not c.rotation and face in c.faces]
        for i, a in enumerate(cubes):
            plane = side(a, axis, sign)
            for b in cubes[i + 1:]:
                if abs(side(b, axis, sign) - plane) > EPS:
                    continue
                zone = common((a.lo, a.hi), (b.lo, b.hi), axis)
                if zone and exposed(model, a, b, axis, plane, sign, zone, 1 / 8):
                    found.append((a, b, axis, sign))
    return found


def end_overlaps(model):
    """Le coppie fra le due facce che un cubo ruotato tiene dritte, quelle perpendicolari al suo asse, e le facce
    parallele degli altri cubi, dritti o ruotati attorno allo stesso asse. Le copie specchiate si guardano come gli
    altri: un cubo messo da un lato solo puo' essere a filo con la copia, o coprire soltanto l'originale, e un cubo che
    passa da x 0 incrocia la sua."""
    found = []
    for a in model.cubes:
        if not a.rotation:
            continue
        axis = turn_axis(a)
        box = bounds(a)
        for b in model.cubes:
            if b is a or b.zone == 'decal' or (b.rotation and turn_axis(b) != axis):
                continue
            for sign in (-1, 1):
                plane = side(a, axis, sign)
                if abs(side(b, axis, sign) - plane) > EPS:
                    continue
                zone = common(box, bounds(b), axis)
                if zone and exposed(model, a, b, axis, plane, sign, zone, 1 / 16):
                    found.append((a, b, axis, sign))
    return found


def parallel_overlaps(model):
    """Le coppie fra due cubi ruotati attorno allo stesso asse di angoli che differiscono di un multiplo di 90 gradi:
    hanno facce su piani paralleli. Asse e verso sono nello spazio del primo prima della sua rotazione, dove anche il
    secondo e' una scatola dritta."""
    found = []
    turned = [c for c in model.cubes if c.rotation]
    for i, a in enumerate(turned):
        turn = turn_axis(a)
        matrix, pivot = rotation_matrix(a.rotation), np.array(a.pivot)
        for b in turned[i + 1:]:
            if turn_axis(b) != turn:
                continue
            rest = (b.rotation[turn] - a.rotation[turn]) % 90.0
            if min(rest, 90.0 - rest) > EPS:
                continue
            points = (corners(b) - pivot) @ matrix + pivot
            box = points.min(axis=0), points.max(axis=0)
            for axis in range(3):
                zone = common((a.lo, a.hi), box, axis)
                for sign in (-1, 1):
                    plane = side(a, axis, sign)
                    if zone and abs(box[sign > 0][axis] - plane) < EPS \
                            and exposed(model, a, b, axis, plane, sign, zone, 1 / 16, frame=(matrix, pivot)):
                        found.append((a, b, axis, sign))
    return found


def overlaps(model):
    """Le facce sovrapposte che si vedono, un messaggio per coppia di facce: nessuno se il modello va bene. Dei cubi
    dritti guarda quelle lasciate da cull(). Di due cubi ruotati i rilevatori trovano i capi piu' volte: contano una. Lo
    stesso difetto su un cubo e sulla sua copia specchiata conta due."""
    found = {}
    for a, b, axis, sign in straight_overlaps(model) + end_overlaps(model) + parallel_overlaps(model):
        where = f'{"+" if sign > 0 else "-"}{"xyz"[axis]}' + (' prima di ruotare il primo' if a.rotation else '')
        message = f'facce sovrapposte che si vedono: {a.group} "{a.name}" e {b.group} "{b.name}", lato {where}'
        found.setdefault((frozenset((a, b)), axis, sign), message)
    return list(found.values())
