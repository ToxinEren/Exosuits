"""Risolve un conflitto di git nei file di testo con righe lunghissime, fondendo parola per parola.

uso, nel checkout con un cherry-pick fermo: python3 -I fondi-parole.py <file>...
Prende le tre versioni dall'indice (base, nostra, loro), mette una parola per riga, chiama git merge-file e rimette insieme.
Se due modifiche toccano le stesse parole non scrive il file, mostra i punti ed esce con 1.
"""
import os
import re
import subprocess
import sys
import tempfile


def stage(number, path):
    return subprocess.run(['git', 'show', f':{number}:{path}'], check=True, capture_output=True).stdout.decode()


def split(text):
    return ''.join(word.replace('\n', '\x01') + '\n' for word in re.findall(r'[^ \n]*[ \n]|[^ \n]+$', text))


def join(text):
    return ''.join(line.replace('\x01', '\n') for line in text.split('\n'))


bad = 0
for path in sys.argv[1:]:
    with tempfile.TemporaryDirectory() as folder:
        names = []
        for number, name in ((2, 'nostra'), (1, 'base'), (3, 'loro')):
            names.append(os.path.join(folder, name))
            text = stage(number, path)
            assert join(split(text)) == text, (path, name)
            with open(names[-1], 'w', encoding='utf-8', newline='') as out:
                out.write(split(text))
        done = subprocess.run(['git', 'merge-file', '-p', *names], capture_output=True)
        merged = done.stdout.decode()
    if done.returncode:
        bad = 1
        for block in re.findall(r'<<<<<<< .*?>>>>>>> [^\n]*', merged, re.S):
            print('CONFLITTO', path, join(block)[:900], '\n')
        continue
    with open(path, 'w', encoding='utf-8', newline='') as out:
        out.write(join(merged))
    print('fuso', path)
sys.exit(bad)
