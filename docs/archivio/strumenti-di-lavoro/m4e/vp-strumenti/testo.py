import sys; sys.dont_write_bytecode = True
sys.path.insert(0, '@BLOCCO@/m4e/vp-strumenti')
from scena import *
for p in sys.argv[1:]:
    try: im = sr.read_shot(p)
    except Exception as e: print(p, str(e)[:80]); continue
    w = (im >= 245).all(axis=2)
    for y0, y1, x0, x1 in ((380, 430, 200, 760), (330, 540, 674, 960), (0, 380, 200, 760)):
        s = w[y0:y1, x0:x1]; ys, xs = np.nonzero(s)
        print(p.split('/')[-3:], (y0, y1, x0, x1), 'bianchi', len(xs), (int(xs.min()+x0), int(xs.max()+x0), int(ys.min()+y0), int(ys.max()+y0)) if len(xs) else '')
