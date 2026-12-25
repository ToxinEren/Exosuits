import sys; sys.dont_write_bytecode = True
sys.path.insert(0, '@BLOCCO@/m4e/vp-strumenti')
from scena import *
EYE = {'standard': 1.62 * 1.65, 'heavy': 1.62 * 2.75}
DIST = {'standard': 4.0, 'heavy': 6.0}
def lamp(c):
    img = c.reshape(H, W, 3)
    r = sr.reddish(img)
    ys, xs = np.nonzero(r)
    return (len(xs), round(float(xs.mean()), 1) if len(xs) else None, int(xs.min()) if len(xs) else None, int(xs.max()) if len(xs) else None)
def show(tag, m, extra=''): print(f"  {tag:34s} m={m['m']:6d} y={m['y']:6d} l={m['l']} r={m['r']} top={m['top']} bot={m['bot']} {extra}")
for b in ('standard', 'heavy'):
    print(b, 'INGRESSO GIUSTO: la telecamera sale (occhi a t tick dalla tuta), braccia a meta\' dondolio')
    ref = None
    for t in (99, 0, 0.5, 1, 1.5, 2, 2.5, 3, 4, 5, 6, 8):
        # il gioco: eyeHeight += (meta - eyeHeight)*0.5 a tick, disegnato interpolato
        def at(n): return EYE[b] + (1.62 - EYE[b]) * 0.5 ** n
        n = int(t); h = at(n) + (at(n + 1) - at(n)) * (t - n) if t < 99 else EYE[b]
        cam = third(0.5, -60, 0.5, 180, h, DIST[b])
        _, c = paint([(Suit(b, (0.5, -60, 0.5), 180), (0.05, 0.0))], cam)
        m = measure(c)
        if ref is None: ref = m
        show(f't={t} h={h:.3f}', m, f"dm={100*(m['m']/ref['m']-1):+.1f}% dy={100*(m['y']/ref['y']-1):+.1f}% luci={lamp(c)}")
    print(b, 'solo la distanza 4 (attimo fra annuncio e slot)')
    cam = third(0.5, -60, 0.5, 180, 1.62, 4.0)
    _, c = paint([(Suit(b, (0.5, -60, 0.5), 180), None)], cam); show('telaio, d=4, h=1.62', measure(c))
    print(b, 'finestra della cella, girata')
    for turn in (0, 6, 12, 24, 50):
        cam = third(0.5, -60, 0.5, 180, EYE[b], DIST[b])
        _, c = paint([(Suit(b, (0.5, -60, 0.5), 180 + turn), (0.05, 0.0))], cam)
        print('   ', turn, lamp(c))
