import sys, os; sys.dont_write_bytecode = True
sys.path.insert(0, '@BLOCCO@/m4e/vp-strumenti')
from scena import *
base = sys.argv[1]
def rd(n): return sr.read_shot(os.path.join(base, n + '.png'))
for a, b in (('braccio-pesante', 'vuoto'), ('braccio-pesante', 'tuta-senza'), ('braccio-pesante', 'base-senza'), ('braccio-pesante','nudo-senza')):
    try: x, y = rd(a), rd(b)
    except Exception as e: print(a, b, 'manca', e); continue
    d = sr.differ(x, y); d[:, :480] = False; d[:300] = False
    if not d.any(): print(a, b, 'nessuna differenza'); continue
    ys, xs = np.nonzero(d); y0 = ys.min()
    r, g, bl = x[..., 0], x[..., 1], x[..., 2]
    red = r >= g; notgreen = (r >= g) | (bl >= g)
    print(a, b, 'px', d.sum(), 'riquadro', sr.box(d), f'rosso>=verde {100*(red&d).sum()/d.sum():.1f}% verde non massimo {100*(notgreen&d).sum()/d.sum():.1f}%')
    for n in (1, 3, 5, 8, 10, 15, 20, 40, 60):
        rows = (np.arange(H)[:, None] < y0 + n) & d
        print(f'   prime {n} righe: {int(rows.sum())} px, rosso>=verde {int((rows&red).sum())}, verde non massimo {int((rows&notgreen).sum())}')
