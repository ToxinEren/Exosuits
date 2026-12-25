"""Le due sceneggiature, una funzione pura del tempo in tick. Angoli in gradi, spostamenti in pixel della tuta.
Oggi si muovono solo i pezzi (elmo, piastre delle braccia); nel pesante l'elmo e le braccia intere (telaio + pezzo)."""
def clamp(t): return min(1.0, max(0.0, t))
def smooth(t): t = clamp(t); return t * t * (3 - 2 * t)
def snap(t): t = clamp(t); return t * t
def span(t, a, b, f=smooth): return f((t - a) / (b - a))
def bump(t, o0, o1, c0, c1, close=smooth): return span(t, o0, o1) * (1 - span(t, c0, c1, close))
S = {
 ('oggi', 'A'): dict(dur=12, up=(2.0, 0, 3, 8, 12), tilt=(0, 0, 3, 8, 12), hinge=(26, 6), arm=(12, 2, 4, 5, 8), out=(2.5, 0, 2, 8, 10)),
 ('oggi', 'B'): dict(dur=18, up=(4.0, 0, 3, 15, 18), tilt=(45, 3, 7, 9, 15), hinge=(26, 6), arm=(22, 3, 6, 7, 11), out=(3.0, 0, 3, 11, 14)),
 ('pesante', 'A'): dict(dur=12, up=(0, 0, 3, 8, 12), tilt=(25, 0, 4, 7, 12), hinge=(26.5, 1), arm=(15, 1, 5, 5, 9), out=(1.0, 0, 2, 9, 11)),
 ('pesante', 'B'): dict(dur=18, up=(0, 0, 3, 8, 12), tilt=(60, 1, 6, 10, 18), hinge=(26.5, 1), arm=(25, 1, 6, 7, 12), out=(2.0, 0, 3, 12, 15)),
}
def pose(which, alt, t):
    s = S[which, alt]
    v = lambda k, close=smooth: s[k][0] * bump(t, *s[k][1:], close)
    return dict(up=v('up', snap), tilt=v('tilt', snap if which == 'pesante' else smooth), hinge=s['hinge'], arm=v('arm'), out=v('out', snap))
