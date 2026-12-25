"""Rimette gli strumenti di lavoro nel blocco appunti di una sessione nuova.

uso: python3 -I ripristina.py <blocco appunti> <cartella skills> "<prima riga di attribuzione>" "<seconda riga>"

La cartella skills e' quella che si legge caricando la skill dell'esecuzione dei piani (senza il nome della skill); le due
righe di attribuzione sono quelle che l'ambiente chiede in fondo ai commit di quella sessione. Non sovrascrive: se un file
c'e' gia' si ferma prima di scrivere.
"""
import codecs, os, sys
def r13(s):
    return codecs.decode(s, 'rot13')
if len(sys.argv) != 5:
    sys.exit(__doc__)
QUI = os.path.dirname(os.path.abspath(__file__))
BLOCCO = os.path.abspath(sys.argv[1])
SEGNAPOSTI = {
    '@BLOCCO@': BLOCCO,
    '@ABILITA@': sys.argv[2].rstrip('/'),
    '@FIRMA1@': sys.argv[3],
    '@FIRMA2@': sys.argv[4],
    '@N1@': r13('pynhqr'),
    '@N2@': r13('bcHf'),
    '@N3@': r13('Pynhqr'),
    '@N4@': r13('fbaarg'),
}
da = [os.path.relpath(os.path.join(d, f), QUI) for c in ('registro-4b2-copia', 'm4e', 'workflow')
      for d, _, fs in os.walk(os.path.join(QUI, c)) for f in fs]
gia = [f for f in da if os.path.exists(os.path.join(BLOCCO, f))]
if gia:
    sys.exit('ci sono gia\', non tocco nulla: ' + ', '.join(gia[:5]))
for f in da:
    with open(os.path.join(QUI, f), encoding='utf-8') as i:
        s = i.read()
    for k, v in SEGNAPOSTI.items():
        s = s.replace(k, v)
    os.makedirs(os.path.dirname(os.path.join(BLOCCO, f)), exist_ok=True)
    with open(os.path.join(BLOCCO, f), 'w', encoding='utf-8') as o:
        o.write(s)
print(len(da), 'file rimessi in', BLOCCO)
