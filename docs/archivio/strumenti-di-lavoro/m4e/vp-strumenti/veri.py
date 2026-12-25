import sys; sys.dont_write_bytecode = True
sys.path.insert(0, '@BLOCCO@/m4e/vp-strumenti')
from scena import *
import subprocess, hashlib
R = '@BLOCCO@'
for name in ('indossato-oggi', 'indossato-pesante'):
    paths = subprocess.run(['find', R, '-name', name + '.png', '-size', '+20k'], capture_output=True, text=True).stdout.split('\n')
    seen = {}
    for p in sorted(x for x in paths if x and 'guasti' not in x and '/neg/' not in x and 'copie' not in x):
        h = hashlib.md5(open(p, 'rb').read()).hexdigest()
        if h in seen: continue
        try: img = sr.read_shot(p)
        except Exception as e: continue
        m = measure(img.reshape(-1, 3))
        if not m['m']: continue
        seen[h] = (m['l'], m['r'], m['m'], p.replace(R + '/', ''))
    print(name, len(seen), 'scatti diversi')
    for v in sorted(seen.values()): print('  ', v)
