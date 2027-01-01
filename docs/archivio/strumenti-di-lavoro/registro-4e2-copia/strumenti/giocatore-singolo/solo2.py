#!/usr/bin/env python3
"""solo2.py <variante> <cartella>: i passi 1-9 della pagina, nell'ordine finale e in giocatore singolo, nel client vero, con i
sottotitoli accesi e l'audio scritto in un file. Usa-e-getta, dietro posto.sh."""
import os, re, shutil, signal, subprocess, sys, time
T = '@BLOCCO@/m4e2/t8'
C = '@BLOCCO@/m4e2/cloni/documenti'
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
showSubtitles:true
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
# 1
for c in ('/difficulty peaceful', '/gamerule doMobSpawning false', '/gamerule doDaylightCycle false', '/gamerule doWeatherCycle false', '/time set noon', '/weather clear'): dopo(c)
dopo('/exoframe debug wear scrap', 0.7); dopo('/exoframe debug opening off', 0.8); shot('01-jar')
for c in ('/playsound minecraft:block.piston.contract master @s', '/playsound minecraft:block.netherite_block.place player @s ~ ~ ~ 0.6 1.2', '/playsound minecraft:block.piston.extend master @s'): dopo(c, 1.5)
# 2
dopo('/tp @s 0.5 -60 0.5 180 0'); V(); dopo('/tp @s 0.5 -60 -1.5 0 10'); F5(); wait(1)
film('02-ingresso', 3); click(); wait(3)
dopo('/exoframe debug opening play', 1.6); F5(); wait(0.5)
film('02-freccia', 4); x('key', 't'); wait(0.4); x('key', 'Up'); wait(0.2); log('invio freccia in su'); x('key', 'Return'); wait(3.5)
hold('F3', 0.1); wait(0.4); shot('02-f3'); hold('F3', 0.1); wait(0.3)
V(); wait(0.5); shot('02-uscito'); F5()
# 3
dopo('/tp @s 3.5 -60 0.5 90 10'); F5(); wait(1); click(); wait(1.6); V()
dopo('/tp @s 0.5 -60 -12.5 0 0', 1); corri(); wait(1.8); shot('03-corsa')
V(); F5(); dopo('/tp @s 0.5 -60 -1.5 0 10', 1)
film('03-intorno', 3); click(); wait(0.12)
for _ in range(4): x('mousemove_relative', '--', 150, 0); wait(0.03)
wait(2.9); F5(); F5()
# 4
dopo('/tp @s 20.5 -60 0.5 180 0'); dopo('/exoframe debug wear heavy scrap', 1); V()
dopo('/tp @s 20.5 -60 -1.5 0 0', 1); film('04-fronte', 3); click(); wait(3); V()
dopo('/item replace entity @s weapon.offhand with minecraft:shield'); dopo('/tp @s 23.5 -60 0.5 90 0', 1); film('04-scudo', 3); click(); wait(3); V()
dopo('/tp @s 20.5 -60 -12.5 0 0', 1); corri(); wait(1.8); F5(); wait(0.5); dopo('/exoframe debug opening play', 1.6); V(); wait(0.5); shot('04-uscito')
dopo('/item replace entity @s weapon.offhand with minecraft:air')
for c in ('/playsound minecraft:block.netherite_block.place player @s ~ ~ ~ 0.6 1.2', '/playsound minecraft:block.chain.place player @s ~ ~ ~ 0.6 1.2', '/playsound minecraft:block.netherite_block.place player @s ~ ~ ~ 1 1.2', '/playsound minecraft:block.chain.place player @s ~ ~ ~ 1 1.2'): dopo(c, 1.2)
# 5
dopo('/tp @s 30.5 -60 0.5 180 0'); dopo('/exoframe debug wear scrap', 1)
film('05-pausa', 7); chat(PLAY); wait(0.3); x('key', 'Escape'); log('Esc'); wait(2.6); shot('05-pausa-ferma'); at(480, 160); wait(3.4)
film('05-fuori', 5); chat(PLAY); wait(0.3); x('key', 'Escape'); log('Esc'); wait(0.7); at(480, 400); log('esce dal mondo'); wait(6)
shot('05-titolo'); at(480, titolo); wait(2); at(480, 140); wait(0.5); shot('05-scelto')
film('05-rientro', 14); at(322, 456); joined(2, 120); wait(5); shot('05-rientrato'); wait(4)
dopo('/exoframe debug opening 100', 0.8); shot('05-aperta'); film('05-morte', 5); chat('/kill @s'); wait(1); shot('05-morto'); wait(4); at(480, 298); wait(2)
if piano:
    dopo('/tp @s 100.5 -60 0.5 180 0', 1); dopo('/exoframe debug wear scrap', 1); dopo('/tick rate 2', 1.2)
    film('05-piano', 18); chat(PLAY, 1.2); wait(0.8); chat('/kill @s', 1.2); log('muore'); wait(2); shot('05-piano-morto'); wait(12); at(480, 298); wait(2); chat('/tick rate 20', 1.2); wait(1.5); shot('05-piano-rinato')
F5()
# 6
dopo('/tp @s 40.5 -60 0.5 180 0'); dopo('/exoframe debug place scrap'); dopo('/summon minecraft:boat 40.5 -60 -2.5'); dopo('/tp @s 40.5 -60 -4.5 0 0'); dopo('/ride @s mount @e[type=minecraft:boat,limit=1,sort=nearest]'); F5(); wait(1); shot('06-in-barca')
film('06-barca', 4)
for k in range(5):
    x('mousemove_relative', '--', 10, 0)
    if k == 1: click()
    wait(0.03)
wait(3.8); hold('F3', 0.1); wait(0.4); shot('06-f3'); hold('F3', 0.1); F5(); F5(); x('mousemove_relative', '--', 0, 230); wait(0.5); shot('06-barca-vuota')
# 7
V(); dopo('/kill @e[type=minecraft:boat]'); dopo('/item replace entity @s weapon.offhand with minecraft:torch'); dopo('/tp @s 40.5 -60 -2.5 0 15', 1)
film('07-torcia', 3); click(); wait(3)
V(); dopo('/item replace entity @s weapon.offhand with minecraft:shield'); dopo('/tp @s 40.5 -60 -2.5 0 15', 1); film('07-scudo', 3); click(); wait(3)
dopo('/gamemode survival'); V(); dopo('/tp @s 40.5 -60 -2.5 0 15', 1)
film('07-inventario', 4); click(); wait(0.2); x('key', 'e'); wait(3); shot('07-inventario-aperto'); wait(0.8); x('key', 'e'); wait(0.6)
# 8
film('08-intero', 6); hold('r', 4); wait(2)
hold('r', 1); wait(1.2)
film('08-schermata', 5); x('keydown', 'r'); wait(1); x('key', 'e'); wait(1); x('key', 'e'); wait(0.6); x('keyup', 'r'); wait(2.4)
# 9
dopo('/gamerule naturalRegeneration false'); dopo('/effect give @s minecraft:wither 30 2', 6.6)
film('09-morte', 6); x('keydown', 'r'); wait(3.5); x('keyup', 'r'); shot('09-morto'); wait(2.2); at(480, 298); wait(2); shot('09-rinato')
dopo('/gamemode creative'); dopo('/gamerule naturalRegeneration true'); wait(1); shot('09-fine')
for p in films: p.wait()
log('fine'); done(0)
