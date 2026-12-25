import sys; sys.dont_write_bytecode = True
sys.path.insert(0, '@BLOCCO@/m4e/vp-strumenti')
from scena import *
EYE = {'standard': 1.62 * 1.65, 'heavy': 1.62 * 2.75}
DIST = {'standard': 4.0, 'heavy': 6.0}
def show(tag, m, ref=None):
    e = ''
    if ref: e = f"dm={100*(m['m']/ref['m']-1):+.1f}% dy={100*(m['y']/ref['y']-1):+.1f}% dl={m['l']-ref['l']:+d} dr={m['r']-ref['r']:+d}"
    print(f"  {tag:52s} m={m['m']:6d} y={m['y']:6d} l={m['l']} r={m['r']} {e}")
for b in ('standard', 'heavy'):
    print(b, 'USCITA DI LATO: giocatore a x=-0.5 (sinistra), telaio in x=0.5')
    frame = Suit(b, (0.5, -60, 0.5), 180)
    cam = third(-0.5, -60, 0.5, 180, 1.62, 4.0)
    _, c = paint([(frame, None)], cam); ref = measure(c); show('ultimo (telecamera ferma)', ref)
    for t in (0, 0.5, 1, 1.5, 2, 3, 4, 5):
        def at(n): return 1.62 + (EYE[b] - 1.62) * 0.5 ** n
        n = int(t); h = at(n) + (at(n + 1) - at(n)) * (t - n)
        cam = third(-0.5, -60, 0.5, 180, h, 4.0)
        _, c = paint([(frame, None)], cam); show(f'codice giusto t={t}', measure(c), ref)
    cam = third(-0.5, -60, 0.5, 180, EYE[b], DIST[b])
    worn = Suit(b, (-0.5, -60, 0.5), 180)
    _, c = paint([(frame, None), (worn, (0.05, 0))], cam); show('oggi: telaio e tuta insieme', measure(c), ref)
    sr.write_image(f'uscita-lato-due-{b}.png', c.reshape(H, W, 3))
