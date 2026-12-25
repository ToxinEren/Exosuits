import sys, math, os, json
sys.dont_write_bytecode = True
sys.path.insert(0, '/home/user/exosuits/tools/client')
import suit_reference as sr
import numpy as np

sr.TINTS = {'p1': 0xFF00FF, 'p2': 0xFFFF00}
W, H = sr.W, sr.H

class Posed(sr.Model):
    """Come sr.Model, ma di ogni faccia tiene l'osso padre, per girare le braccia."""
    def __init__(self, build):
        super().__init__(sr.ASSETS, build)
        path = os.path.join(sr.ASSETS, 'geo', f'{sr.FILES[build]}.geo.json')
        g = json.load(open(path))['minecraft:geometry'][0]
        parents, names = [], []
        for bone in g['bones']:
            n = len(list(sr.bone_faces(bone, 'x')))
            parents += [bone.get('parent') or ''] * n
            names += [bone['name']] * n
        self.parent = np.array(parents); self.name = np.array(names)
        assert len(self.parent) == len(self.corner)
        self.rest = (self.corner.copy(), self.across.copy(), self.down.copy(), self.normal.copy())

    def arms(self, age=None, z=None, x=None):
        """Il dondolio a riposo del gioco (AnimationUtils.bobModelPart) all'eta' data in tick; None: braccia dritte."""
        self.corner, self.across, self.down, self.normal = (a.copy() for a in self.rest)
        if age is None and z is None:
            return self
        if z is None:
            z = math.cos(age * 0.09) * 0.05 + 0.05
            x = math.sin(age * 0.067) * 0.05
        for part, side in (('armorRightArm', 1), ('armorLeftArm', -1)):
            m = self.parent == part
            pivot = np.array([5.0 * side, 22.0 + sr.LIFT, 0.0])
            turn = sr.rotation(2, math.degrees(z * side)) @ sr.rotation(0, math.degrees(x * side))
            self.corner[m] = (self.corner[m] - pivot) @ turn.T + pivot
            for name in ('across', 'down', 'normal'):
                a = getattr(self, name); a[m] = a[m] @ turn.T
        return self

class Cam:
    def __init__(self, eye, yaw, pitch=0.0):
        self.eye = tuple(eye)
        yaw, pitch = math.radians(yaw), math.radians(pitch)
        ahead = (-math.sin(yaw) * math.cos(pitch), -math.sin(pitch), math.cos(yaw) * math.cos(pitch))
        right = (-math.cos(yaw), 0, -math.sin(yaw))
        self.axes = np.array([right, np.cross(right, ahead), ahead])

class Suit:
    def __init__(self, build, feet, yaw, lit=True, state=0, armed=True):
        self.build, self.feet, self.yaw, self.lit, self.state, self.armed = build, list(feet), yaw, lit, state, armed

MODELS = {}
def model(build):
    if build not in MODELS:
        MODELS[build] = Posed(build)
    return MODELS[build]

def third(px, py, pz, yaw, height, dist):
    y = math.radians(yaw)
    ahead = (-math.sin(y), 0, math.cos(y))
    return Cam((px - ahead[0] * dist, py + height, pz - ahead[2] * dist), yaw)

def paint(layers, camera):
    """layers: (Suit, eta' o None[, z, x]). Torna profondita' e colore."""
    depth, colour = np.full(H * W, np.inf), np.zeros((H * W, 3), np.int16)
    for suit, age in layers:
        m = model(suit.build)
        if isinstance(age, tuple):
            m.arms(z=age[0], x=age[1])
        else:
            m.arms(age)
        pixel, d, c, glow = sr.draw(m, suit, camera)
        near = d < depth[pixel]
        depth[pixel[near]] = d[near]; colour[pixel[near]] = c[near]
    return depth, colour

def add_boxes(depth, colour, boxes, camera, rgb=(120, 100, 90)):
    """Scatole piene (il giocatore), come facce: ognuna (centro della base, misure, imbardata)."""
    for (cx, cy, cz), (sx, sy, sz), yaw, roll, pivot_y in boxes:
        pass
    return depth, colour

def masks(colour):
    c = colour.reshape(H, W, 3).astype(float)
    r, g, b = c[..., 0], c[..., 1], c[..., 2]
    mag = (g < 0.30 * r) & (g < 0.30 * b)
    yel = (b < 0.30 * r) & (b < 0.30 * g)
    return mag, yel

def measure(colour, mask=None):
    mag, yel = masks(colour)
    if mask is not None:
        mag, yel = mag & mask, yel & mask
    u = mag | yel
    ys, xs = np.nonzero(u)
    if not len(xs):
        return dict(m=0, y=0, l=None, r=None, top=None, bot=None)
    return dict(m=int(mag.sum()), y=int(yel.sum()), l=int(xs.min()), r=int(xs.max()), top=int(ys.min()), bot=int(ys.max()))
