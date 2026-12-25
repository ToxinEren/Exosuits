import sys; sys.dont_write_bytecode = True
sys.path.insert(0, '@BLOCCO@/m4e/vp-strumenti')
from scena import *
import time
EYE = {'standard': 1.62 * 1.65, 'heavy': 1.62 * 2.75}
DIST = {'standard': 4.0, 'heavy': 6.0}
for b in ('standard', 'heavy'):
    t = time.time()
    s = Suit(b, (0.5, -60, 0.5), 180)
    cam = third(0.5, -60, 0.5, 180, EYE[b], DIST[b])
    d, c = paint([(s, None)], cam)
    print(b, 'ferma, braccia dritte', measure(c), f'{time.time()-t:.1f}s')
    sr.write_image(f'@BLOCCO@/m4e/vp-strumenti/dietro-{b}.png', c.reshape(H, W, 3))
    s2 = Suit(b, (0.5, -60, 0.5), 0)
    d, c = paint([(s2, None)], cam)
    print(b, 'di fronte', measure(c))
    sr.write_image(f'@BLOCCO@/m4e/vp-strumenti/fronte-{b}.png', c.reshape(H, W, 3))
