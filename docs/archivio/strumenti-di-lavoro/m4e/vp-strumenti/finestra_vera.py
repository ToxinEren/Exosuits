import sys, os, glob; sys.dont_write_bytecode = True
sys.path.insert(0, '@BLOCCO@/m4e/vp-strumenti')
from scena import *
def lamp(c):
    c = c.astype(float); r, g, b = c[..., 0], c[..., 1], c[..., 2]
    on = (r > 0.2 * 255) & (g < 0.45 * r) & (b < 0.45 * r)
    on[440:, :670] = False  # barra, cuori e HUD della tuta
    ys, xs = np.nonzero(on)
    return (len(xs), round(xs.mean(), 1) if len(xs) else 0, int(xs.min()) if len(xs) else 0, int(xs.max()) if len(xs) else 0)
for p in sys.argv[1:]:
    try: im = sr.read_shot(p)
    except Exception as e: print(p, e); continue
    if im.shape[:2] != (H, W): print(p, im.shape); continue
    print(lamp(im), '/'.join(p.split('/')[-4:]))
