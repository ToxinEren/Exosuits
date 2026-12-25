import sys; sys.dont_write_bytecode = True
sys.path.insert(0, '@BLOCCO@/m4e/vp-strumenti')
from scena import *
sr.TINTS = {'p1': 0xFF00FF, 'p2': 0xFF00FF}
import math
for b, h, dist in (('standard', 1.62*1.65, 4.0), ('heavy', 1.62*2.75, 6.0)):
    p = math.radians(36)
    ahead = (0, -math.sin(p), -math.cos(p))
    eye = (0.5 - ahead[0]*dist, -60 + h - ahead[1]*dist, 0.5 - ahead[2]*dist)
    cam = Cam(eye, 180, 36)
    ls, rs, ms = [], [], []
    for age in range(0, 700, 7):
        _, c = paint([(Suit(b, (0.5, -60, 0.5), 180), age)], cam)
        m = measure(c); ls.append(m['l']); rs.append(m['r']); ms.append(m['m'])
    print(b, 'modello, vista a 36 gradi: sinistra', min(ls), max(ls), 'destra', min(rs), max(rs), 'magenta', min(ms), max(ms))
