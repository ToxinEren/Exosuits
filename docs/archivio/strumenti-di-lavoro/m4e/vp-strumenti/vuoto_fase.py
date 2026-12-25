import random
random.seed(2)
# Client e server hanno due orologi da 50 ms esatti: la loro fase resta la stessa per tutta la corsa. Il tick del client
# gira in testa al primo fotogramma dopo il suo istante; i fotogrammi hanno un periodo che scivola poco (fps vero).
def corsa(ingressi, fps, distanza=10.0):
    P = 1000.0 / fps
    phi = random.uniform(0, 50); f0 = random.uniform(0, P); out = []
    t = 0.0
    for _ in range(ingressi):
        t += distanza * 1000 + random.uniform(-300, 300)
        k = int(t // 50) + 1; ideale = k * 50.0             # il tick del client che prende il clic
        n = int(-(-(ideale - f0) // P)); frame = f0 + n * P  # il primo fotogramma dopo
        arrivo = frame + random.uniform(0.5, 3)
        fase = (arrivo + phi) % 50
        slot = arrivo + (50 - fase) + random.uniform(1, 6)   # gli slot al tick dopo del server
        out.append(slot > frame + P)
    return out
for fps in (29.8, 29.95, 30.0):
    N = 20000
    tre = sum(all(corsa(3, fps)) for _ in range(N)) / N
    nes3 = sum(not any(corsa(3, fps)) for _ in range(N)) / N
    nes12 = sum(not any(corsa(12, fps)) for _ in range(N)) / N
    uno = sum(corsa(1, fps)[0] for _ in range(N)) / N
    print(f'fps {fps}: un ingresso {uno:.2f}; tre su tre {tre:.3f}; nessuno in 3 {nes3:.3f}; nessuno in 12 della stessa corsa {nes12:.3f}')
