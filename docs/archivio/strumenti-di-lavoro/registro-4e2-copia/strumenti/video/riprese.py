#!/usr/bin/env python3
"""riprese.py <variante> <cartella>: le riprese per il video al proprietario, in giocatore singolo, con i colori naturali e
l'audio scritto in un file. Dietro posto.sh."""
import os, re, shutil, signal, subprocess, sys, time
T = '@BLOCCO@/m4e2/t8'
C = os.environ['CLONE']
v, out = sys.argv[1:3]
os.makedirs(out, exist_ok=True)
cdir = f'{C}/versions/{v}/run-shot-client'
saves = f'{cdir}/saves/prova-4e'
shutil.rmtree(saves, ignore_errors=True)
os.makedirs(saves)
subprocess.run([sys.executable, '-I', f'{T}/strumenti/mondo.py', f'{C}/versions/{v}/run-shot-server/world/level.dat', f'{saves}/level.dat', 'prova-4e'], check=True)
for f in ('redstone_exoframes.json', 'redstone_exoframes-client.json'):
    p = f'{cdir}/config/{f}'
    if os.path.exists(p): os.remove(p)
dv = 3465 if v.startswith('1.20.1') else 3955
open(f'{cdir}/options.txt', 'w').write(f'''version:{dv}
onboardAccessibility:false
narrator:0
tutorialStep:none
pauseOnLostFocus:false
skipMultiplayerWarning:true
joinedFirstServer:true
renderDistance:4
simulationDistance:5
maxFps:30
enableVsync:false
graphicsMode:1
renderClouds:"false"
guiScale:2
fov:0.0
showSubtitles:false
soundCategory_master:1.0
soundCategory_music:0.0
soundCategory_ambient:0.0
rawMouseInput:false
autoJump:false
mainHand:"right"
''')
wav = f'{out}/audio.wav'
if os.path.exists(wav): os.remove(wav)
open(f'{out}/alsoft.conf', 'w').write(f'[general]\ndrivers = wave\nchannels = stereo\nfrequency = 44100\nsample-type = int16\n[wave]\nfile = {wav}\n')
env = dict(os.environ, ALSOFT_CONF=f'{out}/alsoft.conf', ALSOFT_LOGLEVEL='3', ALSOFT_LOGFILE=f'{out}/alsoft.log')
tag = f'solo-{os.getpid()}'
t0 = time.time()
logf = open(f'{out}/passi.txt', 'w')
def audio():
    try: return max(0, os.path.getsize(wav) - 44) / (44100 * 2 * 2)
    except OSError: return 0.0
def log(*a):
    s = f'[{time.time()-t0:7.2f}s audio {audio():7.2f}] ' + ' '.join(str(x) for x in a)
    print(s, flush=True); print(s, file=logf, flush=True)
r, w = os.pipe()
xv = subprocess.Popen(['Xvfb', '-displayfd', str(w), '-screen', '0', '960x540x24', '-nolisten', 'tcp', '-noreset'], pass_fds=[w], stdout=open(f'{out}/xvfb.log', 'w'), stderr=subprocess.STDOUT)
os.close(w)
env['DISPLAY'] = ':' + os.read(r, 32).decode().strip()
os.environ['DISPLAY'] = env['DISPLAY']
glog = f'{out}/gradle-client.log'
g = subprocess.Popen(['./gradlew', '--console=plain', '-I', f'{T}/strumenti/solo.init.gradle', f'-Pexo.shot.tag={tag}', f':{v}:runClient'], cwd=C, env=env, stdout=open(glog, 'w'), stderr=subprocess.STDOUT)
def done(code):
    for p in films: p.wait()
    subprocess.run(['pkill', '-TERM', '-f', '--', f'-Dexo.shot.tag={tag}-client'])
    g.terminate()
    for _ in range(40):
        if subprocess.run(['pgrep', '-f', '--', f'exo.shot.tag={tag}'], stdout=subprocess.DEVNULL).returncode: break
        time.sleep(1)
    else: subprocess.run(['pkill', '-KILL', '-f', '--', f'exo.shot.tag={tag}'])
    time.sleep(1); xv.terminate()
    if os.path.exists(f'{cdir}/logs/latest.log'): shutil.copy(f'{cdir}/logs/latest.log', f'{out}/client.log')
    sys.exit(code)
signal.signal(signal.SIGTERM, lambda *a: done(143))
films = []
def x(*a): subprocess.run(['xdotool', *[str(i) for i in a]], check=True)
def shot(n): subprocess.run(['import', '-window', 'root', f'{out}/{n}.png'], check=True); log('scatto', n)
def film(n, s):
    for p in films: p.wait()
    films.clear()
    p = subprocess.Popen(['ffmpeg', '-nostdin', '-y', '-v', 'error', '-f', 'x11grab', '-framerate', '60', '-video_size', '960x540', '-draw_mouse', '0', '-fpsprobesize', '0', '-thread_queue_size', '64', '-i', env['DISPLAY'], '-t', str(s), '-c:v', 'ffv1', f'{out}/{n}.mkv'], stderr=open(f'{out}/ffmpeg.log', 'a'))
    films.append(p); time.sleep(0.5); log('filma', n, s)
def wait(s): time.sleep(s)
def hold(k, s): x('keydown', k); time.sleep(s); x('keyup', k)
def chat(c, apri=0.35):
    x('key', 't'); wait(apri); x('type', '--delay', '12', '--', c); wait(0.1); log('invio', c); x('key', 'Return')
def click(b=3): x('click', b); log('clic', b)
def at(px, py): x('mousemove', px, py); wait(0.15); x('click', 1); log('clic in', px, py)
def joined(n, secs):
    for i in range(secs):
        t = open(glog, errors='replace').read()
        if sum('joined the game' in l and '[CHAT]' not in l for l in t.splitlines()) >= n: log('entrato', n); return
        if 'BUILD FAILED' in t or g.poll() is not None: log('fermo'); done(1)
        if i and i % 20 == 0 and os.path.exists(f'{cdir}/logs/latest.log'): shot(f'attesa-{n}-{i}')
        time.sleep(1)
    shot(f'non-entrato-{n}'); log('non entrato', n); done(1)
V = lambda: (hold('v', 1.6), wait(0.6))
F5 = lambda: (hold('F5', 0.15), wait(0.3))
piano = v.startswith('1.21.1')
PLAY = '/exoframe debug opening play'
titolo = 218 if 'neoforge' in v else 250
def corri():
    x('keydown', 'Control_L'); x('keydown', 'w'); wait(1.6); x('mousemove_relative', '--', 12, 0); click(); x('mousemove_relative', '--', 12, 0); wait(0.15); x('keyup', 'w'); x('keyup', 'Control_L')
def dopo(c, s=0.4): chat(c); wait(s)
joined(1, 900); wait(9)
for c in ('/difficulty peaceful', '/gamerule doMobSpawning false', '/gamerule doDaylightCycle false', '/gamerule doWeatherCycle false', '/gamerule sendCommandFeedback false', '/time set noon', '/weather clear'): dopo(c)
hold('F1', 0.15); wait(0.3)
def ripresa(nome, telaio, x0):
    # il telaio in x0, girato a nord; chi entra gli sta davanti, visto da dietro; poi la stessa apertura vista di fronte
    dopo(f'/tp @s {x0} -60 0.5 180 0'); dopo(f'/exoframe debug wear {telaio}', 1); V()
    dopo(f'/tp @s {x0} -60 -2.0 0 0'); F5(); wait(1.2)
    film(f'{nome}-dietro', 4); wait(0.7); click(); wait(3.6)
    F5(); wait(0.8)
    film(f'{nome}-fronte', 4); wait(0.3); chat(PLAY); wait(3.2)
    V(); wait(0.3); F5(); wait(0.5)
ripresa('oggi', 'scrap', 0.5)
ripresa('pesante', 'heavy scrap', 20.5)
# i due colpi: quello di adesso, e l'altro candidato
dopo('/tp @s 60.5 -60 0.5 180 0', 1)
for k in range(3): dopo('/playsound minecraft:block.netherite_block.place player @s ~ ~ ~ 0.6 1.2', 1.3)
for k in range(3): dopo('/playsound minecraft:block.chain.place player @s ~ ~ ~ 0.6 1.2', 1.3)
for p in films: p.wait()
log('fine'); done(0)
