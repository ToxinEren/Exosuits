"""Confronta gli scatti di una corsa con quelli di una corsa di prima, file per file.

uso: python3 -I confronta.py <cartella dopo> <cartella prima> [cartella prima...] [--fogli <cartella>] [--solo <testo>]

Le cartelle sono quelle di corse.sh: <sequenza>-<variante>/<scatto>.png. Di ogni scatto che c'e' in tutte e due dice quanti
pixel cambiano (un canale di piu' di 24) e in che riquadro, dal piu' diverso; poi quali mancano da una parte. Con --fogli
scrive, per ogni scatto con piu' di 200 pixel diversi, prima | dopo | differenza, per guardarli. Non decide nulla: esce 0.
"""
import os, sys
import numpy as np
from PIL import Image

a = sys.argv[1:]
fogli = solo = None
for k in ('--fogli', '--solo'):
    if k in a:
        i = a.index(k)
        v = a[i + 1]
        del a[i:i + 2]
        if k == '--fogli':
            fogli = v
        else:
            solo = v
if len(a) < 2:
    sys.exit(__doc__)
dopo, prima = a[0], a[1:]


def scatti(c):
    return {os.path.relpath(os.path.join(d, f), c): os.path.join(d, f) for d, _, fs in os.walk(c) for f in fs
            if f.endswith('.png')}


righe = []
for s in sorted(os.listdir(dopo)):
    if not os.path.isdir(os.path.join(dopo, s)) or (solo and solo not in s):
        continue
    nuovi = scatti(os.path.join(dopo, s))
    vecchi = next((v for v in (scatti(os.path.join(p, s)) for p in prima if os.path.isdir(os.path.join(p, s))) if v), None)
    if vecchi is None:
        print(f'{s}: nessuna corsa di prima ({len(nuovi)} scatti)')
        continue
    for f in sorted(set(vecchi) ^ set(nuovi)):
        print(f'{s}/{f}: solo {"dopo" if f in nuovi else "prima"}')
    for f in sorted(set(vecchi) & set(nuovi)):
        x, y = (np.asarray(Image.open(p).convert('RGB'), dtype=np.int16) for p in (vecchi[f], nuovi[f]))
        if x.shape != y.shape:
            print(f'{s}/{f}: grandezza diversa, {x.shape[1]}x{x.shape[0]} e {y.shape[1]}x{y.shape[0]}')
            continue
        d = np.abs(x - y).max(axis=2)
        m = d > 24
        n = int(m.sum())
        r = ''
        if n:
            ys, xs = np.nonzero(m)
            r = f'{xs.min()},{ys.min()}-{xs.max()},{ys.max()}'
        righe.append((n, s, f, r))
        if fogli and n > 200:
            os.makedirs(fogli, exist_ok=True)
            diff = np.zeros_like(x, dtype=np.uint8)
            diff[m] = (255, 0, 255)
            foglio = np.concatenate([x.astype(np.uint8), y.astype(np.uint8), diff], axis=1)
            Image.fromarray(foglio).save(os.path.join(fogli, f'{s}--{f.replace("/", "_")}'))
for n, s, f, r in sorted(righe, key=lambda q: -q[0]):
    print(f'{n:8d}  {s}/{f}  {r}')
print(f'{len(righe)} scatti confrontati, {sum(1 for q in righe if q[0] == 0)} uguali, '
      f'{sum(1 for q in righe if q[0] > 200)} con piu\' di 200 pixel diversi')
