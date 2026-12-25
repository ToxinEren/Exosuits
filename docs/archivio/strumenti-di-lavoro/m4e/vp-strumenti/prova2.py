import sys; sys.dont_write_bytecode = True
sys.path.insert(0, '@BLOCCO@/m4e/vp-strumenti')
from scena import *
EYE = {'standard': 1.62 * 1.65, 'heavy': 1.62 * 2.75}
DIST = {'standard': 4.0, 'heavy': 6.0}
def show(tag, m): print(f"  {tag:34s} m={m['m']:6d} y={m['y']:6d} l={m['l']} r={m['r']} top={m['top']} bot={m['bot']}")
for b in ('standard', 'heavy'):
    cam = third(0.5, -60, 0.5, 180, EYE[b], DIST[b])
    print(b, 'braccia che dondolano, tuta dritta, telecamera a regime')
    ls, rs, ms, ys = [], [], [], []
    for age in range(0, 200, 5):
        _, c = paint([(Suit(b, (0.5, -60, 0.5), 180), age)], cam)
        m = measure(c); ls.append(m['l']); rs.append(m['r']); ms.append(m['m']); ys.append(m['y'])
    print('   sinistra', min(ls), max(ls), 'destra', min(rs), max(rs), 'magenta', min(ms), max(ms), 'giallo', min(ys), max(ys))
    for z in (0.0, 0.025, 0.05, 0.075, 0.1):
        for x in (0.0,):
            _, c = paint([(Suit(b, (0.5, -60, 0.5), 180), (z, x))], cam)
            show(f'z={z} x={x}', measure(c))
    for z, x in ((0.05, 0.05), (0.05, -0.05)):
        _, c = paint([(Suit(b, (0.5, -60, 0.5), 180), (z, x))], cam)
        show(f'z={z} x={x}', measure(c))
    print(b, 'girata, braccia a meta\' dondolio')
    for turn in (0, 3, 6, 8, 12, -12, 17, 24, 35, 50, 90, 180):
        _, c = paint([(Suit(b, (0.5, -60, 0.5), 180 + turn), (0.05, 0.0))], cam)
        show(f'girata {turn}', measure(c))
