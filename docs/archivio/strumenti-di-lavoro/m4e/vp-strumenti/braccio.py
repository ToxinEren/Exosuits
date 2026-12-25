import sys, os; sys.dont_write_bytecode = True
sys.path.insert(0, '@BLOCCO@/m4e/vp-strumenti')
from scena import *
base = sys.argv[1]
def rd(n): return sr.read_shot(os.path.join(base, n + '.png'))
for a, b in (('braccio-rottame', 'tuta-senza'), ('braccio-nudo', 'nudo-senza'), ('base-prima', 'base-senza')):
    try: x, y = rd(a), rd(b)
    except Exception as e: print(a, 'manca'); continue
    d = sr.differ(x, y)
    ys, xs = np.nonzero(d)
    r, g = x[..., 0], x[..., 1]
    arm = r >= g
    print(a, 'braccio pixel', d.sum(), 'riquadro', sr.box(d), 'di questi r>=g', (arm & d).sum(), f'{100*(arm&d).sum()/d.sum():.1f}%', 'r<g', ((~arm) & d).sum())
    x0, x1, y0, y1 = xs.min(), xs.max(), ys.min(), ys.max()
    bg = y[y0:y1+1, x0:x1+1]
    print('   nel riquadro, senza braccio: pixel con r>=g', int((bg[..., 0] >= bg[..., 1]).sum()), 'su', bg.shape[0]*bg.shape[1])
    # righe piu' alte del braccio: colore
    for frac in (10, 30, 60):
        rows = (np.arange(H)[:, None] < y0 + frac) & d
        print(f'   prime {frac} righe del braccio: {int(rows.sum())} px, di cui r>=g {int((rows&arm).sum())}')
