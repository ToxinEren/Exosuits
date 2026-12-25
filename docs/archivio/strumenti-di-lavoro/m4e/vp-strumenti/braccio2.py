import sys, os; sys.dont_write_bytecode = True
sys.path.insert(0, '@BLOCCO@/m4e/vp-strumenti')
from scena import *
base = sys.argv[1]
def rd(n): return sr.read_shot(os.path.join(base, n + '.png'))
for a, b in (('braccio-rottame', 'tuta-senza'), ('braccio-nudo', 'nudo-senza')):
    x, y = rd(a), rd(b)
    d = sr.differ(x, y); ys, xs = np.nonzero(d); y0 = ys.min()
    r, g, bl = x[..., 0], x[..., 1], x[..., 2]
    red = r >= g; notgreen = (r >= g) | (bl >= g)
    bgr = (y[..., 0] >= y[..., 1]) | (y[..., 2] >= y[..., 1])
    print(a, 'rosso non sotto il verde', f'{100*(red&d).sum()/d.sum():.1f}%', 'verde non massimo', f'{100*(notgreen&d).sum()/d.sum():.1f}%', 'fondo falso', int(bgr[ys.min():, xs.min():xs.max()+1].sum()))
    for n in (1, 2, 3, 5, 8, 10, 15, 20):
        rows = (np.arange(H)[:, None] < y0 + n) & d
        print(f'   prime {n} righe: {int(rows.sum())} px, rosso>=verde {int((rows&red).sum())}, verde non massimo {int((rows&notgreen).sum())}')
print('riga piu\' alta', y0, 'colori delle prime righe', x[y0+1][d[y0+1]][:8].tolist())
