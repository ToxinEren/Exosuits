import sys; sys.dont_write_bytecode = True
sys.path.insert(0, '@BLOCCO@/m4e/vp-strumenti')
from scena import *
EYE = {'standard': 1.62 * 1.65, 'heavy': 1.62 * 2.75}
DIST = {'standard': 4.0, 'heavy': 6.0}
def show(tag, m, ref=None):
    e = ''
    if ref: e = f"dm={100*(m['m']/ref['m']-1):+.1f}% dy={100*(m['y']/ref['y']-1):+.1f}% dl={m['l']-ref['l']:+d} dr={m['r']-ref['r']:+d}"
    print(f"  {tag:46s} m={m['m']:6d} y={m['y']:6d} l={m['l']} r={m['r']} top={m['top']} bot={m['bot']} {e}")
for b in ('standard', 'heavy'):
    print(b, 'USCITA. Giocatore a z=-0.5 (un blocco davanti, verso nord), telaio in z=0.5, yaw 180')
    frame = Suit(b, (0.5, -60, 0.5), 180)
    # fine: telecamera a 4 dal giocatore, altezza 1.62
    cam = third(0.5, -60, -0.5, 180, 1.62, 4.0)
    _, c = paint([(frame, None)], cam); ref = measure(c); show('ultimo (telecamera ferma a 1.62)', ref)
    sr.write_image(f'uscita-ultimo-{b}.png', c.reshape(H, W, 3))
    # prima
    cam = third(0.5, -60, 0.5, 180, EYE[b], DIST[b])
    _, c = paint([(frame, (0.05, 0))], cam); show('prima (tuta addosso)', measure(c), ref)
    print('   codice giusto: la telecamera scende')
    for t in (0, 0.5, 1, 1.5, 2, 2.5, 3, 4, 5, 6, 8):
        def at(n): return 1.62 + (EYE[b] - 1.62) * 0.5 ** n
        n = int(t); h = at(n) + (at(n + 1) - at(n)) * (t - n)
        cam = third(0.5, -60, -0.5, 180, h, 4.0)
        _, c = paint([(frame, None)], cam); show(f't={t} h={h:.3f}', measure(c), ref)
        if t in (0, 1): sr.write_image(f'uscita-t{t}-{b}.png', c.reshape(H, W, 3))
    print('   codice di oggi: telaio e tuta insieme (telecamera alla distanza e altezza della tuta)')
    cam = third(0.5, -60, -0.5, 180, EYE[b], DIST[b])
    worn = Suit(b, (0.5, -60, -0.5), 180)
    _, c = paint([(frame, None), (worn, (0.05, 0))], cam); show('tutti e due', measure(c), ref)
    sr.write_image(f'uscita-due-{b}.png', c.reshape(H, W, 3))
    _, c = paint([(frame, None)], cam); show('solo il telaio, stessa telecamera', measure(c), ref)
