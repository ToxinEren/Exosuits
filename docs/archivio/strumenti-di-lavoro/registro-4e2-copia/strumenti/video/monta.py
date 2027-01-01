"""monta.py: il video per il proprietario, dalle riprese di riprese.py. Uso: python3 -I monta.py <uscita.mp4>"""
import os, subprocess, sys
V = os.path.dirname(os.path.abspath(__file__)); R = V + '/riprese'; T = V + '/pezzi'
os.makedirs(T, exist_ok=True)
FONT = '/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf'
# quando comincia ogni film, nel tempo dell'audio: dal pistone e dal primo fotogramma con la tuta (di fronte, lo stesso ritardo)
INIZIO = {'oggi-dietro': 30.03 - 74 / 60, 'oggi-fronte': 35.43 - 0.45, 'pesante-dietro': 52.21 - 76 / 60, 'pesante-fronte': 57.61 - 0.46}
GUADAGNO = '8dB'
pezzi = []
def ff(*a): subprocess.run(['ffmpeg', '-nostdin', '-y', '-v', 'error', *a], check=True)
def testo(nome, righe):
    p = f'{T}/{nome}.txt'; open(p, 'w', encoding='utf-8').write(righe); return p
def scritta(p, grande=40, y='h-text_h-46'):
    return f"drawtext=fontfile={FONT}:textfile={p}:fontsize={grande}:fontcolor=white:line_spacing=12:box=1:boxcolor=black@0.55:boxborderw=18:x=(w-text_w)/2:y={y}"
COD = ['-c:v', 'libx264', '-preset', 'medium', '-crf', '17', '-pix_fmt', 'yuv420p', '-r', '60', '-c:a', 'aac', '-b:a', '192k', '-ar', '44100', '-ac', '2']
def film(nome, da, a, dico, lento=1):
    o = f'{T}/{len(pezzi):02d}.mp4'; t = testo(f'{len(pezzi):02d}', dico); d = (a - da) * lento
    vf = f"[0:v]trim={da}:{a},setpts=(PTS-STARTPTS)*{lento},scale=1920:1080:flags=neighbor,{scritta(t)}[v]"
    if lento == 1:
        s = INIZIO[nome] + da
        fa = f"[1:a]atrim={s}:{s + d},asetpts=PTS-STARTPTS,volume={GUADAGNO},afade=t=in:d=0.03,afade=t=out:st={d - 0.08}:d=0.08[a]"
        ff('-i', f'{R}/{nome}.mkv', '-i', f'{R}/audio.wav', '-filter_complex', vf + ';' + fa, '-map', '[v]', '-map', '[a]', *COD, '-t', f'{d:.3f}', o)
    else:
        ff('-i', f'{R}/{nome}.mkv', '-f', 'lavfi', '-i', 'anullsrc=r=44100:cl=stereo', '-filter_complex', vf, '-map', '[v]', '-map', '1:a', *COD, '-t', f'{d:.3f}', o)
    pezzi.append(o)
def colpo(nome, fotogramma, attacchi, dico):
    o = f'{T}/{len(pezzi):02d}.mp4'; t = testo(f'{len(pezzi):02d}', dico); k = 1.25; d = k * len(attacchi)
    ff('-i', f'{R}/{nome}.mkv', '-vf', f"select='eq(n,{fotogramma})',scale=1920:1080:flags=neighbor,eq=brightness=-0.12", '-frames:v', '1', f'{T}/fermo.png')
    fa = ''.join(f"[1:a]atrim={s - 0.05}:{s - 0.05 + k},asetpts=PTS-STARTPTS[a{i}];" for i, s in enumerate(attacchi))
    fa += ''.join(f'[a{i}]' for i in range(len(attacchi))) + f"concat=n={len(attacchi)}:v=0:a=1,volume={GUADAGNO}[a];[0:v]{scritta(t, 52, '(h-text_h)/2')}[v]"
    ff('-loop', '1', '-framerate', '60', '-t', f'{d:.3f}', '-i', f'{T}/fermo.png', '-i', f'{R}/audio.wav', '-filter_complex', fa, '-map', '[v]', '-map', '[a]', *COD, '-t', f'{d:.3f}', o)
    pezzi.append(o)
film('oggi-dietro', 0.5, 3.0, 'Telaio di oggi: entro con un clic')
film('oggi-dietro', 1.15, 2.0, 'rallentato tre volte', 3)
film('oggi-fronte', 1.5, 3.2, 'visto di fronte')
film('oggi-fronte', 1.5, 2.2, 'visto di fronte, rallentato tre volte', 3)
film('pesante-dietro', 0.5, 3.0, 'Pesante: entro con un clic')
film('pesante-dietro', 1.18, 2.05, 'rallentato tre volte', 3)
film('pesante-fronte', 1.5, 3.2, 'visto di fronte')
film('pesante-fronte', 1.5, 2.2, 'visto di fronte, rallentato tre volte', 3)
colpo('oggi-fronte', 135, (68.00, 70.32, 72.64), 'Il colpo quando si richiude\n\nA: quello che c\u2019è adesso')
colpo('oggi-fronte', 135, (74.84, 77.06, 79.30), 'Il colpo quando si richiude\n\nB: l\u2019altro candidato')
open(f'{T}/lista.txt', 'w').write(''.join(f"file '{p}'\n" for p in pezzi))
ff('-f', 'concat', '-safe', '0', '-i', f'{T}/lista.txt', '-c', 'copy', '-movflags', '+faststart', '-map_metadata', '-1', sys.argv[1])
