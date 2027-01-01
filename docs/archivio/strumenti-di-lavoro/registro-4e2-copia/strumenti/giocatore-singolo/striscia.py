"""striscia.py <film> <png> [prima] [dopo] [passo] [larghezza]: i fotogrammi attorno al cambio piu' grande."""
import subprocess, sys
import numpy as np
film, out = sys.argv[1:3]
prima, dopo, passo, larg = [int(x) for x in (sys.argv[3:] + ['4','8','1','320'][len(sys.argv)-3:])]
W, H = 960, 540
raw = subprocess.run(['ffmpeg','-v','error','-i',film,'-f','rawvideo','-pix_fmt','rgb24','-'],stdout=subprocess.PIPE,check=True).stdout
a = np.frombuffer(raw, np.uint8).reshape(-1, H, W, 3)
d = np.abs(a[1:].astype(np.int16) - a[:-1]).mean(axis=(1,2,3))
k = int(np.argmax(d)) + 1
idx = [i for i in range(k - prima*passo, k + dopo*passo, passo) if 0 <= i < len(a)]
h = larg * H // W
from PIL import Image, ImageDraw
cols = 4
rows = (len(idx) + cols - 1) // cols
sheet = Image.new('RGB', (cols*larg, rows*h))
for n, i in enumerate(idx):
    im = Image.fromarray(a[i]).resize((larg, h))
    ImageDraw.Draw(im).text((4, 4), f'{i} ({(i-k)*1000//60:+d} ms)', fill=(255, 0, 0))
    sheet.paste(im, ((n % cols)*larg, (n//cols)*h))
sheet.save(out)
print(film.split('/')[-1], 'fotogrammi', len(a), 'cambio a', k, 'diff', round(float(d[k-1]), 1), 'altri salti', [(int(i)+1, round(float(d[i]),1)) for i in np.argsort(d)[::-1][1:5]])
