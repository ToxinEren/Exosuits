import random
random.seed(1)
def prova(delta, periodo=1/30, n=200000):
    vuoti = 0; doppi = 0
    for _ in range(n):
        # client: il clic parte in testa al fotogramma k (t=0); server lo elabora dopo 'lat', in una fase a caso del suo tick
        lat = random.uniform(0.0005, 0.003)
        u = random.uniform(0, 0.050)
        slot = lat + u + random.uniform(0.001, 0.001 + delta)
        # fotogrammi del client a k+1, k+2..: leggono i pacchetti in testa
        t = periodo; k = 0
        while slot > t:
            k += 1; t += periodo
        vuoti += k > 0
        doppi += k > 1
    return vuoti / n, doppi / n
for d in (0.002, 0.005, 0.010):
    p, pp = prova(d)
    print(f'ritardo del tick fino a {d*1000:.0f} ms: P(almeno un fotogramma vuoto) = {p:.2f}, due o piu\' = {pp:.3f}; tre su tre = {p**3:.3f}; dodici su dodici (2 corporature, 2 varianti) = {p**12:.1e}; nessuno in 12 = {(1-p)**12:.4f}')
