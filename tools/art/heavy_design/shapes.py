"""Il cubo e le forme fatte di cubi con cui si costruisce il pesante: solo misure, nessun colore.

Le misure sono in pixel di modello, nello spazio di lavoro di questa cartella: y verso l'alto, il davanti della tuta a
-z, il suo lato destro a +x. E' lo spazio del file .geo.json con la x cambiata di segno; la cambia export.py.
"""
import math

import numpy as np

from exo import FACES

# le facce verticali
SIDES = ('north', 'east', 'south', 'west')
# faccia -> (asse della sua normale, verso)
FACE_AXES = {'east': (0, 1), 'west': (0, -1), 'up': (1, 1), 'down': (1, -1), 'south': (2, 1), 'north': (2, -1)}
# le due facce che uno specchio in x scambia; le altre quattro restano
MIRROR_FACES = {'east': 'west', 'west': 'east'}


class Cube:
    """Un cubo della tuta (una scatola di misure qualunque).

    group      la parte: head, body, rarm, larm, rleg, lleg
    zone       frame (telaio), p1, p2, n (le tre zone di colore dei pezzi) o decal (decalcomania)
    lo, hi     i due vertici opposti, prima della rotazione
    rotation   gradi attorno a x, y, z, uno solo diverso da zero, attorno a pivot; None se il cubo e' dritto
    material   la base di ogni faccia (materials.py)
    details    faccia -> elenco di (parola, argomenti...): i dettagli che ci si dipingono sopra (details.py)
    stack      (quota del centro, mezza altezza) della pila di fette di cui fa parte: la luce scende lungo tutta la
               pila e non ricomincia a ogni fetta
    mirror_of  il cubo di cui e' la copia specchiata: non si dipinge, usa gli stessi texel
    faces      le facce che si disegnano; le toglie surfaces.cull()
    uv         faccia -> (u, v, larghezza, altezza) in texel; lo riempie atlas.pack()
    bone       l'osso a parte del telaio in cui sta (Model.bone), per le parti che il gioco muove; '' se sta
               nell'osso della sua parte
    patch      il nome della toppa che l'ha aggiunto dopo l'approvazione (vedi Model.legacy_box), o None
    """
    __slots__ = ('group', 'zone', 'lo', 'hi', 'rotation', 'pivot', 'material', 'details', 'stack', 'mirror_of', 'faces',
                 'uv', 'name', 'bone', 'patch')

    def __init__(self, group, zone, lo, hi, material, details=None, name='', stack=None, rotation=None, pivot=None,
                 mirror_of=None, bone='', patch=None):
        self.group, self.zone, self.material, self.name = group, zone, material, name
        self.bone, self.patch = bone, patch
        self.lo = tuple(float(v) for v in lo)
        self.hi = tuple(float(v) for v in hi)
        self.rotation = tuple(float(v) for v in rotation) if rotation else None
        self.pivot = tuple(float(v) for v in pivot) if pivot else None
        self.details = details or {}
        self.stack = stack
        self.mirror_of = mirror_of
        self.faces = set(FACES)
        self.uv = {}
        if any(self.hi[i] <= self.lo[i] for i in range(3)):
            raise ValueError(f'cubo {name}: senza volume, da {self.lo} a {self.hi}')
        if self.rotation:
            if sum(1 for v in self.rotation if abs(v) > 1e-9) != 1:
                raise ValueError(f'cubo {name}: gira su un asse solo, non di {self.rotation}')
            if self.pivot is None:
                raise ValueError(f'cubo {name}: ruotato senza perno')

    def size(self):
        return tuple(self.hi[i] - self.lo[i] for i in range(3))


class Model:
    """I cubi della tuta, nell'ordine in cui si dichiarano. L'ordine conta: e' quello dei cubi nel file, delle facce
    nell'atlante a parita' di misura, e dei numeri casuali della pittura."""

    def __init__(self):
        self.cubes = []
        self.legacy = []        # (posto fra i cubi, cubo): i cubi tolti da una toppa (legacy_box)
        self.pivots = {}        # (gruppo, osso a parte) -> perno, nello spazio dei cubi (bone)

    def bone(self, group, name, pivot):
        """Dichiara un osso a parte del telaio di braccia ('arm') o gambe ('leg'), per una parte che il gioco muove:
        frame<Parte>_<name> nel file, figlio di frame<Parte>, con il perno dato per il lato destro; il sinistro lo ha a
        specchio. Ci vanno i cubi dichiarati con bone=name."""
        if group not in ('arm', 'leg'):
            raise ValueError(f'osso {name}: le ossa a parte sono di braccia e gambe, non di {group}')
        x, y, z = (float(v) for v in pivot)
        self.pivots['r' + group, name] = (x, y, z)
        self.pivots['l' + group, name] = (-x, y, z)

    def legacy_box(self, group, zone, lo, hi, material, details=None, name=''):
        """Un cubo tolto da una toppa, cioe' da un cambio fatto dopo l'approvazione della grafica. Non si disegna
        piu' e non sta fra i cubi, ma tiene il suo rettangolo nell'atlante e le sue estrazioni di numeri casuali
        (ordered, atlas.pack, paint.paint): cosi' tutto il resto resta dipinto com'era, texel per texel. Si dichiara
        nel punto in cui stava, prima dei cubi che lo sostituiscono, e quelli si dichiarano con patch=<nome>."""
        if group not in ('arm', 'leg'):
            raise ValueError(f'cubo {name}: legacy_box e\' per braccia e gambe, non per {group}')
        cube = Cube('r' + group, zone, lo, hi, material, details, name)
        copy = Cube('l' + group, zone, *mirror_box(lo, hi), material, details, name + '*', mirror_of=cube)
        self.legacy += [(len(self.cubes), cube), (len(self.cubes), copy)]
        return cube

    def ordered(self):
        """I cubi nell'ordine che atlante e pittura hanno sempre percorso: quelli di adesso, con i cubi tolti dalle
        toppe al posto che avevano."""
        out, legacy = [], list(self.legacy)
        for i, cube in enumerate(self.cubes):
            while legacy and legacy[0][0] == i:
                out.append(legacy.pop(0)[1])
            out.append(cube)
        return out + [cube for _, cube in legacy]

    def box(self, group, zone, lo, hi, material, sym=False, details=None, name='', stack=None, rotation=None,
            pivot=None, bone='', patch=None):
        """Aggiunge un cubo. Di braccia ('arm') e gambe ('leg') si dichiara il destro, e il sinistro e' la sua copia
        specchiata nell'altro osso; in testa e busto la copia, nello stesso osso, la chiede sym=True. Il nome della
        copia e' quello del cubo con un asterisco. Rende il cubo dichiarato."""
        if group in ('arm', 'leg'):
            group, mirror_group = 'r' + group, 'l' + group
        else:
            mirror_group = group if sym else None
            if sym and lo[0] < 0 and not (rotation and pivot[0] > 0):
                raise ValueError(f'cubo {name}: con sym si dichiara il lato a x positiva, non da x {lo[0]}')
        if bone and (group, bone) not in self.pivots:
            raise ValueError(f'cubo {name}: l\'osso a parte {bone} non e\' dichiarato per {group}')
        if bone and zone != 'frame':
            raise ValueError(f'cubo {name}: le ossa a parte sono del telaio, non della zona {zone}')
        cube = Cube(group, zone, lo, hi, material, details, name, stack, rotation, pivot, bone=bone, patch=patch)
        self.cubes.append(cube)
        if mirror_group:
            lo, hi = mirror_box(lo, hi)
            if rotation:
                rotation, pivot = mirror_rotation(rotation, pivot)
            self.cubes.append(Cube(mirror_group, zone, lo, hi, material, details, name + '*', stack, rotation, pivot,
                                   mirror_of=cube, bone=bone, patch=patch))
        return cube

    def turned(self, group, zone, center, size, rotation, material, sym=False, details=None, name=''):
        """Un cubo dato per centro e misure, ruotato attorno al suo centro."""
        lo = tuple(center[i] - size[i] / 2 for i in range(3))
        hi = tuple(center[i] + size[i] / 2 for i in range(3))
        self.box(group, zone, lo, hi, material, sym=sym, details=details, name=name, rotation=rotation, pivot=center)

    def rod_z(self, group, zone, p0, p1, z0, z1, thick, material, sym=False, details=None, name='', below=False):
        """Una lastra lungo il segmento da p0 a p1, due punti (x, y), larga da z0 a z1 e spessa `thick`. Il segmento
        le passa in mezzo; con below=True e' la sua faccia di sopra, e lo spessore sta tutto sotto."""
        dx, dy = p1[0] - p0[0], p1[1] - p0[1]
        length = math.hypot(dx, dy)
        angle = math.degrees(math.atan2(dy, dx))
        cx, cy = (p0[0] + p1[0]) / 2, (p0[1] + p1[1]) / 2
        if below:
            nx, ny = upward_normal(dx, dy, length, 1)
            cx, cy = cx - nx * thick / 2, cy - ny * thick / 2
        self.turned(group, zone, (cx, cy, (z0 + z1) / 2), (length, thick, z1 - z0), (0, 0, angle), material, sym=sym,
                    details=details, name=name)

    def rod_x(self, group, zone, p0, p1, x0, x1, thick, material, sym=False, details=None, name='', below=False):
        """Come rod_z nel piano y-z: il segmento va da p0 a p1, due punti (y, z), e la lastra e' larga da x0 a x1."""
        dy, dz = p1[0] - p0[0], p1[1] - p0[1]
        length = math.hypot(dy, dz)
        angle = math.degrees(math.atan2(dz, dy))
        cy, cz = (p0[0] + p1[0]) / 2, (p0[1] + p1[1]) / 2
        if below:
            ny, nz = upward_normal(dy, dz, length, 0)
            cy, cz = cy - ny * thick / 2, cz - nz * thick / 2
        self.turned(group, zone, ((x0 + x1) / 2, cy, cz), (x1 - x0, length, thick), (angle, 0, 0), material, sym=sym,
                    details=details, name=name)

    def disc_x(self, group, zone, x0, yc, zc, diameter, material, name):
        """Un disco girato verso +x: due scatole in croce, la prima alta e stretta (K1), la seconda larga e bassa (K2)
        0,25 piu' in fuori, cosi' le loro facce di fuori non si sovrappongono. Il cerchio lo dipinge il dettaglio
        'disc'."""
        r, s = diameter / 2, quarter(0.3 * diameter)
        details = {'east': [('disc', diameter)]}
        self.box(group, zone, (x0, yc - r, zc - s), (x0 + 0.25, yc + r, zc + s), material, details=details,
                 name=name + ' K1')
        self.box(group, zone, (x0 + 0.25, yc - s, zc - r), (x0 + 0.5, yc + s, zc + r), material, details=details,
                 name=name + ' K2')

    def slab(self, group, zone, x0, x1, y0, y1, z0, z1, material, inset=0.5, details=None, name='', holes=(),
             cross_holes=None):
        """Un blocco con gli spigoli tagliati: una scatola piena in x e rientrata di `inset` davanti e dietro, e una
        seconda (' B') piena in z e rientrata di `inset` in x e di 0,25 in y. Le loro facce di fuori non stanno mai
        sullo stesso piano. holes: i vuoti da togliere; cross_holes: quelli della seconda scatola, se sono altri."""
        whole = (x0, y0, z0 + inset), (x1, y1, z1 - inset)
        for lo, hi in subtract(*whole, holes):
            self.box(group, zone, lo, hi, material, details=outer_details(details, lo, hi, whole), name=name)
        whole = (x0 + inset, y0 + 0.25, z0), (x1 - inset, y1 - 0.25, z1)
        for lo, hi in subtract(*whole, holes if cross_holes is None else cross_holes):
            self.box(group, zone, lo, hi, material, details=outer_details(details, lo, hi, whole), name=name + ' B')

    def octagon(self, group, zone, x0, x1, y0, y1, z0, z1, material, c1, c2, flat_x0=False, recess=None, details=None,
                name='', stack=None, holes=()):
        """Una fetta orizzontale a otto lati: cinque scatole affiancate lungo z (F2 e F1 davanti, M in mezzo, B1 e B2
        dietro), senza sovrapposizioni. c1 e c2 sono i rientri dei due gradini, uguali in x e in z. flat_x0: il lato
        x0 resta dritto. recess=(mezza larghezza, z): in mezzo, per |x| sotto la mezza larghezza, la fetta si ferma a
        quella z. details: 'parte:faccia' -> dettagli, con una delle cinque parti. holes: i vuoti da togliere."""
        def across(inset):
            return (x0 if flat_x0 else x0 + inset), x1 - inset

        parts = (('M', across(0), (z0 + c2, z1 - c2)),
                 ('F1', across(c1), (z0 + c1, z0 + c2)), ('F2', across(c2), (z0, z0 + c1)),
                 ('B1', across(c1), (z1 - c2, z1 - c1)), ('B2', across(c2), (z1 - c1, z1)))
        starts = tuple(f'{tag}:' for tag, _, _ in parts)
        for key in details or ():
            if not key.startswith(starts):
                raise ValueError(f'fetta {name}: dettagli su "{key}", che non comincia con {" ".join(starts)}')
        for tag, (px0, px1), (pz0, pz1) in parts:
            if px1 <= px0 or pz1 <= pz0:
                continue
            pieces = [(px0, px1, pz0, pz1)]
            if recess and pz1 > recess[1] and px0 < recess[0] and px1 > -recess[0]:
                half, stop = recess
                pieces = [(px0, -half, pz0, pz1), (half, px1, pz0, pz1), (-half, half, pz0, stop)]
            own = {key.split(':')[1]: value for key, value in (details or {}).items() if key.startswith(tag + ':')}
            for qx0, qx1, qz0, qz1 in pieces:
                if qx1 <= qx0 or qz1 <= qz0:
                    continue
                whole = (qx0, y0, qz0), (qx1, y1, qz1)
                for lo, hi in subtract(*whole, holes):
                    self.box(group, zone, lo, hi, material, details=outer_details(own, lo, hi, whole),
                             name=f'{name} {tag}', stack=stack)


def mirror_box(lo, hi):
    """Lo specchio in x di una scatola."""
    return (-hi[0], lo[1], lo[2]), (-lo[0], hi[1], hi[2])


def mirror_rotation(rotation, pivot):
    """Lo specchio in x di una rotazione: attorno a x resta, attorno a y e z cambia segno."""
    return (rotation[0], -rotation[1], -rotation[2]), (-pivot[0], pivot[1], pivot[2])


def rotation_matrix(rotation):
    """La matrice di una rotazione in gradi attorno a un asse solo."""
    rx, ry, rz = (math.radians(v) for v in rotation)
    if abs(rx) > 1e-12:
        c, s = math.cos(rx), math.sin(rx)
        return np.array([[1, 0, 0], [0, c, -s], [0, s, c]])
    if abs(ry) > 1e-12:
        c, s = math.cos(ry), math.sin(ry)
        return np.array([[c, 0, s], [0, 1, 0], [-s, 0, c]])
    c, s = math.cos(rz), math.sin(rz)
    return np.array([[c, -s, 0], [s, c, 0], [0, 0, 1]])


def upward_normal(du, dv, length, up):
    """La normale, lunga 1 e rivolta verso l'alto, di un segmento di direzione (du, dv) in un piano verticale; up dice
    quale delle due coordinate del piano e' la y (0 la prima, 1 la seconda)."""
    normal = -dv / length, du / length
    return (-normal[0], -normal[1]) if normal[up] < 0 else normal


def quarter(v):
    """Il quarto di pixel piu' vicino."""
    return round(v * 4) / 4


def lerp(p, q, t):
    """Il punto del segmento p-q alla frazione t."""
    return tuple(p[i] + (q[i] - p[i]) * t for i in range(len(p)))


def shift(p, q, d):
    """Il segmento p-q spostato di d lungo la sua normale verso l'alto."""
    dx, dy = q[0] - p[0], q[1] - p[1]
    nx, ny = upward_normal(dx, dy, math.hypot(dx, dy), 1)
    return (p[0] + nx * d, p[1] + ny * d), (q[0] + nx * d, q[1] + ny * d)


def subtract(lo, hi, holes):
    """La scatola lo..hi meno le scatole `holes`, come scatole affiancate che non si sovrappongono. Attorno a ogni
    vuoto si taglia prima ai lati (x), poi davanti e dietro (z), poi sotto e sopra (y)."""
    parts = [(tuple(lo), tuple(hi))]
    for hole_lo, hole_hi in holes:
        rest = []
        for a, b in parts:
            if any(min(b[k], hole_hi[k]) - max(a[k], hole_lo[k]) <= 1e-9 for k in range(3)):
                rest.append((a, b))
                continue
            a, b = list(a), list(b)
            for k in (0, 2, 1):
                if a[k] < hole_lo[k]:
                    cut = list(b)
                    cut[k] = hole_lo[k]
                    rest.append((tuple(a), tuple(cut)))
                    a[k] = hole_lo[k]
                if b[k] > hole_hi[k]:
                    cut = list(a)
                    cut[k] = hole_hi[k]
                    rest.append((tuple(cut), tuple(b)))
                    b[k] = hole_hi[k]
        parts = rest
    return parts


def outer_details(details, lo, hi, whole):
    """I dettagli di un pezzo lo..hi uscito da subtract(), solo sulle facce che stanno sul bordo della scatola intera:
    le pareti dei vuoti restano lisce. Quelli su una faccia che non esiste restano, e li segnala checks.known_words()
    con il nome del cubo."""
    return {face: marks for face, marks in (details or {}).items()
            if face not in FACE_AXES or on_border(face, lo, hi, whole)}


def on_border(face, lo, hi, whole):
    """Se la faccia della scatola lo..hi sta sul piano della stessa faccia della scatola intera."""
    axis, sign = FACE_AXES[face]
    return hi[axis] == whole[1][axis] if sign > 0 else lo[axis] == whole[0][axis]
