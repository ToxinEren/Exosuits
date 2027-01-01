"""audio.py <cartella di solo.py>: gli attacchi dei suoni in audio.wav, accanto ai passi scritti in passi.txt."""
import re, sys
import numpy as np
d = sys.argv[1]
b = open(f'{d}/audio.wav', 'rb').read()
k = b.index(b'data') + 8
a = np.frombuffer(b[k:k + (len(b) - k) // 4 * 4], '<i2').reshape(-1, 2).astype(float)
m = np.abs(a).max(axis=1)
w = 441  # 10 ms
n = len(m) // w
e = m[:n * w].reshape(n, w).max(axis=1)
on, sil = [], 0
i = 0
while i < n:
    if e[i] > 120:  # un attacco: dopo almeno 60 ms piu' bassi di un quarto del picco che segue
        peak = e[i:i + 8].max()
        before = e[max(0, i - 6):i].max() if i else 0
        if before < peak / 4:
            on.append((i / 100, int(peak), float(np.sqrt((a[i * w:(i + 40) * w] ** 2).mean()))))
            i += 8; continue
    i += 1
steps = []
for l in open(f'{d}/passi.txt'):
    q = re.match(r'\[\s*([\d.]+)s audio\s+([\d.]+)\] (.*)', l)
    if q: steps.append((float(q[2]), q[3]))
ev = [(t, 'passo   ' + s) for t, s in steps] + [(t, f'  SUONO picco {p:5d} rms {r:6.0f}') for t, p, r in on]
for t, s in sorted(ev): print(f'{t:8.2f}  {s}')
