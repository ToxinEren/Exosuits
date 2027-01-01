"""Rinnova sul ramo d'archivio la copia degli strumenti di lavoro, con i segnaposti che ripristina.py rimette.

uso: python3 -I prepara-strumenti.py <copia di docs/archivio/strumenti-di-lavoro> <blocco appunti> <cartella skills>
     "<prima riga di attribuzione>" "<seconda riga>" <registro-XXX-copia> [cartella del registro da copiare...]

Legge <blocco appunti>/<registro-XXX-copia>/<cartella>/ (di norma modelli e, se ci sono, gli strumenti di un task), toglie
dalla copia le cartelle registro-* vecchie e scrive le nuove; le altre cartelle non le tocca. Poi controlla che non resti
nessun nome vietato e che, rimessi i segnaposti, ogni file torni uguale al byte. Non tocca git. Esce 1 se qualcosa non va.
"""
import codecs, os, re, shutil, sys


def r13(s):
    return codecs.decode(s, 'rot13')


if len(sys.argv) < 8:
    sys.exit(__doc__)
COPIA, BLOCCO, ABILITA = os.path.abspath(sys.argv[1]), os.path.abspath(sys.argv[2]), sys.argv[3].rstrip('/')
REGISTRO, CARTELLE = sys.argv[6], sys.argv[7:]
# nell'ordine in cui si tolgono: prima i testi lunghi, che contengono quelli corti
# (i segnaposti qui non sono scritti interi: anche questo file finisce nella copia)
SEGNAPOSTI = [(vero, f'@{segno}@') for vero, segno in (
    (ABILITA, 'ABILITA'), (BLOCCO, 'BLOCCO'), (sys.argv[4], 'FIRMA1'), (sys.argv[5], 'FIRMA2'), (r13('pynhqr'), 'N1'),
    (r13('bcHf'), 'N2'), (r13('Pynhqr'), 'N3'), (r13('fbaarg'), 'N4'))]
NOMI = re.compile(r13('pynhqr|bchf|fbaarg|unvxh|snoyr|naguebcvp|bcranv|pbqrk|tcg-|zrful|xylagne|zneiry|veba ?z(n|b)a|'
                      'snyybhg|unyb|zwbyave|wneivf|yhvtv|tznvy|znyqren'), re.I)
if not os.path.isfile(os.path.join(COPIA, 'ripristina.py')):
    sys.exit('non e\' la cartella strumenti-di-lavoro: manca ripristina.py')
for d in os.listdir(COPIA):
    if d.startswith('registro-'):
        shutil.rmtree(os.path.join(COPIA, d))
guai = n = 0
for c in CARTELLE:
    for d, _, fs in os.walk(os.path.join(BLOCCO, REGISTRO, c)):
        for f in sorted(fs):
            da = os.path.join(d, f)
            try:
                with open(da, encoding='utf-8', newline='') as i:
                    prima = i.read()
            except UnicodeDecodeError:
                print('salto, non e\' testo:', da)
                continue
            s = prima
            for vero, segno in SEGNAPOSTI:
                if segno in s:
                    print('KO', da, 'contiene gia\'', segno)
                    guai += 1
                s = s.replace(vero, segno)
            for k, riga in enumerate(s.split('\n'), 1):
                m = NOMI.search(riga)
                if m:
                    print(f'KO nome: {da}:{k}: …{riga[max(0, m.start() - 40):m.end() + 40]}…')
                    guai += 1
            torna = s
            for vero, segno in SEGNAPOSTI:
                torna = torna.replace(segno, vero)
            if torna != prima:
                print('KO non torna uguale:', da)
                guai += 1
            a = os.path.join(COPIA, os.path.relpath(da, BLOCCO))
            os.makedirs(os.path.dirname(a), exist_ok=True)
            with open(a, 'w', encoding='utf-8', newline='') as o:
                o.write(s)
            n += 1
p = os.path.join(COPIA, 'ripristina.py')
with open(p, encoding='utf-8') as i:
    s = i.read()
t = re.sub(r"for c in \('registro-[^']*'", f"for c in ('{REGISTRO}'", s)
if t.count(f"('{REGISTRO}'") != 1:
    print('KO ripristina.py: non trovo l\'elenco delle cartelle')
    guai += 1
with open(p, 'w', encoding='utf-8') as o:
    o.write(t)
print(n, 'file,', guai, 'guai')
sys.exit(1 if guai else 0)
