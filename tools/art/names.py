#!/usr/bin/env python3
"""Cerca nei file i nomi di un elenco: di terzi, di persone, di modelli e fornitori di IA.

Uso, dalla radice del repository:
    python3 -I tools/art/names.py <cartella o file>...     cerca nei file dati e in quelli sotto le cartelle date
    python3 -I tools/art/names.py --selftest               le prove negative, in una cartella temporanea

Cerca nel nome e nei byte di ogni file, senza badare a maiuscole: la codifica non conta, e un file Latin-1 si legge
come gli altri. Di un file binario (uno con un byte 0) guarda solo il nome; le cartelle di SKIP le salta.

Stampa `file:riga` per ogni riga trovata, e per il nome di un file o di una cartella solo la cartella in cui sta, con
la barra in fondo. Il testo trovato non lo stampa mai, nemmeno quando sta nel percorso (al suo posto mette ***): i
registri della CI sono pubblici.

Esce con 0 se non trova nulla, con 1 se trova un nome, con 2 se non ha potuto controllare: un percorso che manca, una
cartella senza file, un file che non si legge (su stderr dice quale). Cosi' una cartella rinominata non passa in
silenzio. Se capitano insieme stampa tutto ed esce con 1.

tools/check_art.sh lo esegue su tools/ e sulle risorse, dove non deve trovare nulla (design exoframe pesante §14.6).
Non vede un nome spezzato, scritto con altri caratteri o disegnato in un'immagine, ne' un commento che dice a che cosa
somiglia una parte: quelli si rileggono a occhio.
"""
import argparse
import codecs
import contextlib
import io
import os
import re
import sys
import tempfile

# L'elenco: un'espressione regolare per riga, in ROT13, perche' anche questo file e' fra quelli controllati. Un nome
# nuovo si aggiunge qui; delle espressioni regolari la prova sa usare x?, (a|b) e \. (sample).
ROT13 = r'''
pynhqr
bchf
fbaarg
unvxh
snoyr
naguebcvp
bcranv
pbqrk
tcg-
zrful
xylagne
zneiry
veba ?z(n|b)a
snyybhg
unyb
zwbyave
wneivf
yhvtv
tznvy
/gzc/pynhqr
\.pynhqr/
'''
ALTERNATIVES = [codecs.decode(line, 'rot13') for line in ROT13.split('\n') if line]
NAMES = re.compile('|'.join(ALTERNATIVES).encode('ascii'), re.I)
# cartelle che non si committano: le librerie e le immagini del visore, i file compilati di Python
SKIP = (b'node_modules', b'out', b'__pycache__')


def shown(path):
    """Il percorso come si stampa: in ASCII, e con *** al posto di un nome dell'elenco."""
    return NAMES.sub(b'***', path).decode('ascii', 'backslashreplace')


def search(path, found, errors):
    """Cerca nel nome di `path` e in cio' che contiene: aggiunge a `found` e a `errors` le righe da stampare, e
    restituisce quanti file ha incontrato."""
    folder, name = os.path.split(path.rstrip(b'/'))
    if NAMES.search(name):
        found.append(shown(folder or b'.') + '/')
    try:
        if os.path.isdir(path):
            files = 0
            for child in sorted(os.listdir(path)):
                inside = os.path.join(path, child)
                if child not in SKIP or not os.path.isdir(inside):
                    files += search(inside, found, errors)
            return files
        with open(path, 'rb') as fh:
            data = fh.read()
    except OSError as e:
        errors.append(f'{shown(path)}: {e.strerror}')
        return 1
    if b'\0' not in data:
        found.extend(f'{shown(path)}:{n}' for n, line in enumerate(data.split(b'\n'), 1) if NAMES.search(line))
    return 1


def run(paths):
    """Cerca in ogni percorso, stampa che cosa ha trovato e che cosa non ha letto, e restituisce l'uscita."""
    found, errors = [], []
    for path in map(os.fsencode, paths):
        if not search(path, found, errors):
            errors.append(f'{shown(path)}: nessun file')
    for line in found:
        print(line)
    for line in errors:
        print(f'FAIL: {line}', file=sys.stderr)
    return 1 if found else 2 if errors else 0


def sample(alternative):
    """Una parola che corrisponde all'alternativa: di (a|b) prende a, e il carattere facoltativo lo mette. Vuota se
    l'alternativa usa altro."""
    word = re.sub(r'\((.*?)\|.*?\)', r'\1', alternative).replace('?', '').replace('\\', '')
    return word if re.fullmatch(alternative, word) else ''


def outcome(paths):
    """Cerca senza stampare: restituisce (uscita, righe trovate, quante righe di errore)."""
    out, err = io.StringIO(), io.StringIO()
    with contextlib.redirect_stdout(out), contextlib.redirect_stderr(err):
        code = run(paths)
    return code, out.getvalue().splitlines(), len(err.getvalue().splitlines())


def write(path, text):
    os.makedirs(os.path.dirname(path) or '.', exist_ok=True)
    with open(path, 'wb') as fh:
        fh.write(text.encode('latin-1'))


def selftest():
    """Le prove negative, in una cartella temporanea; restituisce True se passano tutte. Di un caso fallito stampa che
    cosa doveva uscire e non che cosa e' uscito, che potrebbe contenere il nome."""
    words = [sample(alternative) for alternative in ALTERNATIVES]
    if '' in words:
        print(f"FAIL names: alternativa {words.index('') + 1}: sample non sa ricavarne una parola", file=sys.stderr)
        return False
    cases = []

    def case(what, *searches):
        """Un caso: di ogni ricerca i percorsi, l'uscita, le righe trovate e quante righe di errore."""
        cases.append([f'{what}, ricerca {n}: attese uscita {code}, righe {found}, {errors} di errore'
                      for n, (paths, code, found, errors) in enumerate(searches, 1)
                      if outcome(paths) != (code, found, errors)])

    with tempfile.TemporaryDirectory() as tmp, contextlib.chdir(tmp):
        for i, word in enumerate(words, 1):
            for form, text in (('minuscola', word.lower()), ('maiuscola', word.upper())):
                write('testo.txt', f'prima riga\nqui {text} in mezzo\nterza riga\n')
                case(f'alternativa {i}, {form}', (['testo.txt'], 1, ['testo.txt:2'], 0))
        word = next(w for w in words if '/' not in w)      # va anche nei nomi dei file

        # accanto al file pulito, due cose che non si guardano
        write('pulita/accenti.txt', 'perch\xe9\ncos\xec, pi\xf9 in l\xe0\n')
        write('pulita/binario', f'\0\n{word}\n')
        write('pulita/out/testo.txt', f'{word}\n')
        case('un file pulito in Latin-1', (['pulita/accenti.txt'], 0, [], 0), (['pulita'], 0, [], 0))

        write('accenti.txt', f'perch\xe9\ncos\xec, {word} pi\xf9 in l\xe0\n')
        case('un nome in un file Latin-1', (['accenti.txt'], 1, ['accenti.txt:2'], 0))

        # di un file la sola cartella; di una cartella quella in cui sta, e il nome non esce nemmeno con le sue righe
        write(f'cartella/{word}.txt', 'pulito\n')
        write(f'{word}/testo.txt', f'prima riga\n{word}\n')
        case('un nome nel nome di un file', (['cartella'], 1, ['cartella/'], 0),
             ([f'{word}/'], 1, ['./', '***/testo.txt:2'], 0))

        # ne' lei ne' un file che non si legge (un collegamento rotto) passano per puliti; e non nascondono un nome
        os.mkdir('rotta')
        os.symlink('assente', 'rotta/collegamento')
        case('una cartella assente', (['assente'], 2, [], 1), (['rotta'], 2, [], 1),
             (['assente', 'accenti.txt'], 1, ['accenti.txt:2'], 1))
        os.mkdir('vuota')
        case('una cartella vuota', (['vuota'], 2, [], 1))
    failed = [problem for problems in cases for problem in problems]
    for problem in failed:
        print(f'FAIL names: {problem}', file=sys.stderr)
    if not failed:
        print(f'OK names: {len(cases)} casi')
    return not failed


def main():
    ap = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    ap.add_argument('--selftest', action='store_true', help='prima le prove negative, in una cartella temporanea')
    ap.add_argument('paths', nargs='*', metavar='percorso', help='una cartella o un file in cui cercare')
    args = ap.parse_args()
    if not args.selftest and not args.paths:
        ap.error('nessuna cartella e nessun file in cui cercare')
    if args.selftest and not selftest():
        return 1
    return run(args.paths)


if __name__ == '__main__':
    sys.exit(main())
