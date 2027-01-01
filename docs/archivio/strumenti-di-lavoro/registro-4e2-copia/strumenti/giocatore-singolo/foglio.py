"""foglio.py <film> <png> <da ms> <a ms> <ogni ms> [larghezza]: fotogrammi a passo fisso."""
import subprocess, sys
import numpy as np
from PIL import Image, ImageDraw
film, out, da, a_, ogni = sys.argv[1], sys.argv[2], *[int(x) for x in sys.argv[3:6]]
larg = int(sys.argv[6]) if len(sys.argv) > 6 else 320
raw = subprocess.run(['ffmpeg','-v','error','-i',film,'-f','rawvideo','-pix_fmt','rgb24','-'],stdout=subprocess.PIPE,check=True).stdout
v = np.frombuffer(raw, np.uint8).reshape(-1, 540, 960, 3)
t = [ms for ms in range(da, a_+1, ogni) if ms*60//1000 < len(v)]
h = larg*540//960; cols = 1280//larg
s = Image.new('RGB', (cols*larg, ((len(t)+cols-1)//cols)*h))
for n, ms in enumerate(t):
    im = Image.fromarray(v[ms*60//1000]).resize((larg, h))
    ImageDraw.Draw(im).text((4,4), f'{ms} ms', fill=(255,0,0)); s.paste(im, ((n%cols)*larg, (n//cols)*h))
s.save(out)
