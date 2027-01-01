"""Prepara i fascicoli della parte per il ramo d'archivio: copia i .md ripuliti in una cartella e dice che cosa resta.

Uso: python3 -I archivia.py <cartella di uscita, che non deve esserci>
Non tocca git e non cambia gli originali. Esce 1 se resta un nome vietato, un percorso o un identificativo.
"""
import codecs, os, re, sys
W = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
out = sys.argv[1]
os.makedirs(out)
SKIP = re.compile(r'^(resoconto.*|memoria-da-scrivere|zoom-appunti)\.md$')
SUB = [
    (r'/tmp/@N1@-0/s/\d+/scratchpad', '<scratchpad>'),
    (r'/tmp/@N1@-0/[^\s`)\]"]*', '<cartella della sessione>'),
    (r'/root/\.@N1@/[^\s`)\]"]*', '<configurazione>'),
    (r'/root/\.(gradle|minecraft)', r'~/.\1'),
    (r'\bsession_[0-9A-Za-z]{10,}|\bcse_[0-9A-Za-z]{10,}', '<sessione>'),
    (r'\benv_[0-9A-Za-z]{10,}', '<ambiente>'),
    (r'\b[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}\b', '<id>'),
    (r'\ba[0-9a-f]{16}\b', '<agente>'),
    (r'(?<![\w-])1[A-Za-z0-9_-]{32}(?![\w-])', '<id nel Drive>'),
    (r'st@N2@ing' + 'Item', 'stop…UsingItem'),
    (r'`' + codecs.decode('fbaarg','rot13') + r'`', 'modello medio'),
    (r'Co-Authored-By: .*', "(prima riga di attribuzione dell'ambiente)"),
    (r'\S*-Session: \S+', "(seconda riga di attribuzione dell'ambiente)"),
]
NAMES = re.compile(codecs.decode('pynhqr|bchf|fbaarg|unvxh|snoyr|naguebcvp|bcranv|pbqrk|tcg-|zrful|xylagne|zneiry|'
    'veba ?z(n|b)a|snyybhg|unyb|zwbyave|wneivf|yhvtv|tznvy|znyqren', 'rot13'), re.I)
LEFT = re.compile(r'/tmp/@N1@|/root/\.|session_[0-9A-Za-z]{10}|\ba[0-9a-f]{16}\b|https://@N1@|docs\.google|drive\.google')
bad = 0
n = 0
names = sorted(os.listdir(W))
for sub in ('onda', 'finale'):
    if os.path.isdir(os.path.join(W, sub)):
        os.makedirs(os.path.join(out, sub))
        names += sorted(sub + '/' + f for f in os.listdir(os.path.join(W, sub)))
for f in names:
    if not f.endswith('.md') or SKIP.match(f):
        continue
    s = open(os.path.join(W, f), encoding='utf-8').read()
    for a, b in SUB:
        s = re.sub(a, b, s)
    s = '\n'.join(l.rstrip() for l in s.split('\n')).rstrip('\n') + '\n'
    open(os.path.join(out, f), 'w', encoding='utf-8').write(s)
    n += 1
    for i, l in enumerate(s.split('\n'), 1):
        for rx, what in ((NAMES, 'nome'), (LEFT, 'traccia')):
            m = rx.search(l)
            if m:
                bad += 1
                print(f'{what}: {f}:{i}: …{l[max(0, m.start() - 50):m.end() + 50]}…')
print(f'{n} file in {out}, {bad} righe da guardare')
sys.exit(1 if bad else 0)
