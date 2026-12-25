import sys; sys.dont_write_bytecode = True
sys.path.insert(0, '@BLOCCO@/m4e/vp-strumenti')
from scena import *
EYE = {'standard': 1.62 * 1.65, 'heavy': 1.62 * 2.75}
DIST = {'standard': 4.0, 'heavy': 6.0}
def lamp(c):
    c = c.reshape(H, W, 3).astype(float)
    r, g, b = c[..., 0], c[..., 1], c[..., 2]
    on = (r > 0.2 * 255) & (g < 0.45 * r) & (b < 0.45 * r)
    ys, xs = np.nonzero(on)
    return (len(xs), xs.mean() if len(xs) else 0, xs.min() if len(xs) else 0, xs.max() if len(xs) else 0)
for b in ('standard', 'heavy'):
    print(b)
    for off in (0, 6, 12, 17, 24, 35, 50, 90, 126, 180):
        out = []
        for ph in (-0.05, 0.05):
            cam = third(0.5, -60, 0.5, 180, EYE[b], DIST[b])
            _, c = paint([(Suit(b, (0.5, -60, 0.5), 180 + off), (0.05 + ph, ph))], cam)
            n, cx, l, r = lamp(c); out.append(f'{n:5d} px centro {cx:6.1f} [{l},{r}]')
        print(f'  corpo girato di {off:3d}: ' + '  |  '.join(out))
    for t in (0, 0.5, 1, 2, 3, 5):
        n = int(t); at = lambda k: EYE[b] + (1.62 - EYE[b]) * 0.5 ** k
        h = at(n) + (at(n + 1) - at(n)) * (t - n)
        cam = third(0.5, -60, 0.5, 180, h, DIST[b])
        _, c = paint([(Suit(b, (0.5, -60, 0.5), 180), (0.05, 0))], cam)
        n_, cx, l, r = lamp(c); print(f'  dritta, telecamera a t={t}: {n_:5d} px centro {cx:6.1f} [{l},{r}]')
