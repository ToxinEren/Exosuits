"""Disegna una tuta in posa con il disegnatore di tools/client/suit_reference.py. Spazio di GeckoLib: destra di chi indossa = +x."""
import sys, json, os, math
sys.dont_write_bytecode = True
sys.path.insert(0, '/home/user/exosuits/tools/client')
import numpy as np
import suit_reference as sr
from PIL import Image, ImageDraw, ImageFont

BUILD = {'std': 'standard', 'hvy': 'heavy'}
PIV = {'armorHead': (0, 24, 0), 'armorBody': (0, 24, 0), 'armorRightArm': (5, 22, 0), 'armorLeftArm': (-5, 22, 0),
       'armorRightLeg': (2, 12, 0), 'armorLeftLeg': (-2, 12, 0)}
SCALE = {'std': 1.65, 'hvy': 3.0}
UP = {'std': 15.6, 'hvy': 36.0}
SKIN, HAIR, SHIRT, EYE = (196, 145, 110), (74, 48, 32), (20, 150, 150), (60, 60, 140)
_cache = {}

def base(which):
    if which in _cache:
        return _cache[which]
    m = sr.Model(sr.ASSETS, BUILD[which])
    path = os.path.join(sr.ASSETS, 'geo', f'{sr.FILES[BUILD[which]]}.geo.json')
    g = json.load(open(path))['minecraft:geometry'][0]
    names, parents = [], []
    for bone in g['bones']:
        n = sum(1 for _ in sr.bone_faces(bone, ''))
        names += [bone['name']] * n
        parents += [bone.get('parent')] * n
    m.names, m.parents = np.array(names), np.array(parents)
    assert len(names) == len(m.corner)
    # righe in piu' per il pilota
    h, w = m.atlas.shape[:2]
    extra = np.zeros((16, w, 4), np.uint8); extra[..., 3] = 255
    face = np.tile(np.array(SKIN, np.uint8), (8, 8, 1))
    face[:2] = HAIR; face[2, [0, 7]] = HAIR
    face[4, [1, 6]] = (240, 240, 240); face[4, [2, 5]] = EYE; face[6, 3:5] = (140, 90, 70)
    extra[0:8, 0:8, :3] = face
    extra[0:8, 8:16, :3] = SKIN; extra[0:8, 16:24, :3] = HAIR; extra[0:8, 24:32, :3] = SHIRT
    m.atlas = np.concatenate([m.atlas, extra]); m.mask = np.concatenate([m.mask, np.zeros_like(extra)])
    m.h = h
    _cache[which] = m
    return m

def rx(d): return sr.rotation(0, d)
def ry(d): return sr.rotation(1, d)
def rz(d): return sr.rotation(2, d)

class Posed: pass

def pose_model(which, moves=(), hide=(), pilot=(), pilot_moves=None):
    """moves: lista di (prefisso dell'osso o osso armor, R o None, perno, spostamento), applicate in ordine (le figlie prima)."""
    m = base(which)
    p = Posed()
    p.corner, p.across, p.down, p.normal = (a.astype(float).copy() for a in (m.corner, m.across, m.down, m.normal))
    p.uv, p.tint, p.state, p.atlas, p.mask = m.uv, m.tint, m.state.copy(), m.atlas, m.mask
    for bone, R, piv, t in moves:
        sel = (m.parents == bone) if bone.startswith('armor') else np.char.startswith(m.names, bone)
        R = np.eye(3) if R is None else R
        piv = np.array(piv if piv is not None else PIV.get(bone, (0, 0, 0)), float)
        p.corner[sel] = (p.corner[sel] - piv) @ R.T + piv + np.array(t, float)
        for a in (p.across, p.down, p.normal):
            a[sel] = a[sel] @ R.T
    keep = np.ones(len(p.corner), bool)
    for bone in hide:
        keep &= ~((m.parents == bone) if bone.startswith('armor') else np.char.startswith(m.names, bone))
    parts = [[], [], [], [], [], [], []]
    S, up = SCALE[which], UP[which]
    boxes = {'head': ((-4, 24, -4), (4, 32, 4), 'head'), 'body': ((-4, 12, -2), (4, 24, 2), 'shirt'),
             'rarm': ((4, 12, -2), (8, 24, 2), 'arm'), 'larm': ((-8, 12, -2), (-4, 24, 2), 'arm')}
    pivs = {'head': (0, 24, 0), 'body': (0, 24, 0), 'rarm': (5, 22, 0), 'larm': (-5, 22, 0)}
    for name in pilot:
        lo, hi, kind = boxes[name]
        lo, hi = np.array(lo, float), np.array(hi, float)
        size = hi - lo
        for f, (normal, start, across, down) in sr.FACES.items():
            u = {'head': 0 if f == 'north' else (16 if f in ('up', 'south', 'east', 'west') else 8), 'shirt': 24, 'arm': 8}[kind]
            if kind == 'arm':
                u = 8
            c = lo + size * np.array(start)
            a, d, n = size * np.array(across), size * np.array(down), np.array(normal, float)
            if pilot_moves and name in pilot_moves:
                R, t = pilot_moves[name]
                pv = np.array(pivs[name], float)
                c = (c - pv) @ R.T + pv + np.array(t, float); a, d, n = a @ R.T, d @ R.T, n @ R.T
            c = (c + (0, up, 0)) / S
            for lst, v in zip(parts, (c + (0, sr.LIFT, 0), a / S, d / S, n, (u + 8, u, m.h, m.h + 8), (1, 1, 1), sr.ALWAYS)):
                lst.append(v)
    fields = ('corner', 'across', 'down', 'normal', 'uv', 'tint', 'state')
    for f, extra in zip(fields, parts):
        a = getattr(p, f)[keep]
        if extra:
            a = np.concatenate([a, np.array(extra).reshape((-1,) + a.shape[1:]).astype(a.dtype)])
        setattr(p, f, a)
    return p

def shot(which, model, cam, armed=True, state=0, lit=True, yaw=180, bg=(170, 190, 215)):
    suit = sr.Suit(f"{BUILD[which]}:0,0,0:{yaw}:{'armed' if armed else 'bare'}:{state}:{'on' if lit else 'off'}")
    camera = sr.Camera(cam)
    px, dist, colour, lamp = sr.draw(model, suit, camera)
    img = np.empty((sr.H * sr.W, 3)); img[:] = bg
    img[px] = np.clip(colour, 0, 255)
    return img.reshape(sr.H, sr.W, 3).astype(np.uint8)

def sheet(cells, cols, path, crop=None, zoom=1.0):
    ims = []
    for label, img in cells:
        im = Image.fromarray(img)
        if crop:
            im = im.crop(crop)
        if zoom != 1:
            im = im.resize((int(im.width * zoom), int(im.height * zoom)), Image.LANCZOS)
        d = ImageDraw.Draw(im)
        d.rectangle((0, 0, im.width, 15), fill=(0, 0, 0))
        d.text((3, 2), label, fill=(255, 255, 255))
        ims.append(im)
    w, h = ims[0].size
    rows = (len(ims) + cols - 1) // cols
    out = Image.new('RGB', (w * cols, h * rows), (255, 255, 255))
    for i, im in enumerate(ims):
        out.paste(im, ((i % cols) * w, (i // cols) * h))
    out.save(path)
    print(path, out.size)
