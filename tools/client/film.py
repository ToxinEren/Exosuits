#!/usr/bin/env python3
"""I film del passo @filma di client_shot.sh, misurati un fotogramma alla volta (design M4 §23.7).

Nel film c'e' una tuta dipinta di magenta, ripresa da dietro e con l'interfaccia nascosta, che entra in un telaio o ne
esce. Di ogni fotogramma si prendono i pixel magenta con i loro bordi sinistro e destro, che dicono dove stanno telaio e
tuta, e i pixel rosso lampada, le luci della schiena, con il loro centro orizzontale, che dice se la tuta e' dritta: i
bordi non lo dicono, perche' le braccia a riposo li spostano di una decina di pixel. I due colori sono quelli delle
misure magenta e luci di arm_measure.sh. In verticale non si misura nulla: entrando e uscendo la telecamera sale o
scende per qualche tick. Conta, non giudica.

  python3 -I tools/client/film.py ingresso <film> <riferimento.png> <centro>
      <nome> fotogrammi=<N> prima=<N> dopo=<N> vuoti=<N> altri=<N>
      Il riferimento e' uno scatto della stessa tuta, ferma e dritta nel posto del telaio; <centro> e' quanti pixel il
      centro delle luci puo' stare lontano dal suo.
  python3 -I tools/client/film.py uscita <film>
      La stessa riga; il riferimento e' l'ultimo fotogramma, dove il telaio e' rimasto solo.
  python3 -I tools/client/film.py --selftest
      OK film
      Misura film di pochi fotogrammi, disegnati e scritti al momento in una cartella temporanea.

La classe di un fotogramma e' la prima che vale, in quest'ordine:
  vuoto   i pixel magenta sono meno di un quarto di quelli del riferimento: non c'e' ne' il telaio ne' la tuta
  dopo    i due bordi stanno entro 14 pixel da quelli del riferimento e, negli ingressi, i pixel delle luci sono almeno
          la meta' dei suoi, con il centro entro <centro> pixel dal suo: la tuta al suo posto e dritta, o il telaio
  prima   i due bordi stanno entro 14 pixel da quelli del primo fotogramma e, negli ingressi, i pixel delle luci sono
          meno della meta' di quelli del riferimento: il telaio visto di fronte, con chi sta per entrarci
  altro   tutto il resto: la tuta storta o fuori posto, il telaio e la tuta insieme

Accanto al film scrive <nome>.csv, con una riga per fotogramma: il numero, da 0, i pixel magenta, i loro due bordi, i
pixel delle luci, il loro centro e la classe; un bordo o un centro che non c'e' resta vuoto.

Uscite: 0 con una riga su stdout; 1 il file .csv che non si scrive o una prova del selftest non riuscita; 2 uso
sbagliato, un film o un riferimento che non si legge, di due misure diverse, o senza cio' con cui si confronta (il
magenta e, negli ingressi, le luci), numpy o ffmpeg (ffmpeg e ffprobe) che mancano. Ogni errore stampa su stderr una
riga "ERRORE: ...".
"""
import os
import re
import shutil
import subprocess
import sys
import tempfile
from typing import NamedTuple, Optional

try:
    import numpy as np
except ImportError:
    print("ERRORE: manca numpy: python3 -m pip install -r tools/art/requirements.txt (python3 -I non vede i pacchetti "
          "messi con --user)", file=sys.stderr)
    sys.exit(2)

USAGE = """\
Uso: python3 -I tools/client/film.py ingresso <film> <riferimento.png> <centro>
     python3 -I tools/client/film.py uscita <film>
     python3 -I tools/client/film.py --selftest"""

SIDE = 14  # quanti pixel un bordo puo' stare lontano da quello del riferimento, o del primo fotogramma
CLASSES = {'prima': 'prima', 'dopo': 'dopo', 'vuoto': 'vuoti', 'altro': 'altri'}  # la classe, e come si conta


class Failure(Exception):
    """Un errore da dire su stderr, con la sua uscita."""

    def __init__(self, message, code=2, usage=False):
        super().__init__(message)
        self.code = code
        self.usage = usage


# --- la misura di un fotogramma ----------------------------------------------------------------------------

class Scene(NamedTuple):
    """Cio' che si prende di un fotogramma; un bordo o un centro che non c'e' e' None."""
    magenta: int
    left: Optional[int]
    right: Optional[int]
    lights: int
    centre: Optional[float]


def measure(image):
    """I pixel magenta e quelli rosso lampada di un fotogramma. Le regole sono quelle di arm_measure.sh, in interi da 0
    a 255: 0,2 e' 51, 0,30 sono 3 decimi, 0,45 sono 9 ventesimi."""
    red, green, blue = (image[:, :, channel].astype(np.int32) for channel in range(3))
    painted = (red > 51) & (blue > 51) & (10 * green < 3 * red) & (10 * green < 3 * blue)
    lit = (red > 51) & (20 * green < 9 * red) & (20 * blue < 9 * red)
    columns = np.flatnonzero(painted.any(axis=0))
    left, right = (int(columns[0]), int(columns[-1])) if len(columns) else (None, None)
    by_column = lit.sum(axis=0)
    lights = int(by_column.sum())
    centre = float(by_column @ np.arange(len(by_column))) / lights if lights else None
    return Scene(int(painted.sum()), left, right, lights, centre)


# --- il film -----------------------------------------------------------------------------------------------

def size_of(path, what):
    """Larghezza e altezza di un film o di uno scatto."""
    done = subprocess.run(['ffprobe', '-v', 'error', '-select_streams', 'v:0', '-show_entries', 'stream=width,height',
                           '-of', 'csv=p=0', f'file:{path}'], capture_output=True, text=True, check=False)
    found = re.match(r'([0-9]+),([0-9]+)\s*$', done.stdout)
    if done.returncode or not found:
        raise Failure(f"{what} '{path}' non si legge")
    return int(found[1]), int(found[2])


def scenes(path, what, width, height):
    """La misura di ogni fotogramma di un film, o dell'unico di uno scatto. I fotogrammi arrivano da un tubo, uno alla
    volta: tutti insieme sarebbero centinaia di megabyte. Con -fps_mode passthrough sono quelli del film; senza, ffmpeg
    terrebbe un passo costante, e dove la ripresa ha un buco ne rifarebbe uno uguale a quello prima."""
    size = width * height * 3
    measured = []
    with subprocess.Popen(['ffmpeg', '-nostdin', '-v', 'quiet', '-i', f'file:{path}', '-fps_mode', 'passthrough',
                           '-f', 'rawvideo', '-pix_fmt', 'rgb24', '-'], stdout=subprocess.PIPE) as pipe:
        while len(data := pipe.stdout.read(size)) == size:
            measured.append(measure(np.frombuffer(data, np.uint8).reshape(height, width, 3)))
    if pipe.returncode or data or not measured:
        raise Failure(f"{what} '{path}' non si legge fino in fondo")
    return measured


def near(scene, other):
    """I due bordi della vernice stanno dove li ha l'altro."""
    return None not in (scene.left, other.left) and abs(scene.left - other.left) <= SIDE \
        and abs(scene.right - other.right) <= SIDE


def class_of(scene, first, reference, reach):
    """La classe di un fotogramma; reach e' None nelle uscite, dove le luci non contano."""
    lit = 2 * scene.lights >= reference.lights
    if 4 * scene.magenta < reference.magenta:
        return 'vuoto'
    if near(scene, reference) and (reach is None or lit and abs(scene.centre - reference.centre) <= reach):
        return 'dopo'
    if near(scene, first) and (reach is None or not lit):
        return 'prima'
    return 'altro'


def report(words):
    """La riga di un comando; accanto al film scrive il suo .csv."""
    if len(words) == 4 and words[0] == 'ingresso':
        film, shot = words[1:3]
        if not re.fullmatch(r'[0-9]+(\.[0-9]+)?', words[3]):
            raise Failure(f"<centro> '{words[3]}': vuole un numero di pixel, per esempio 10")
        reach = float(words[3])
    elif len(words) == 2 and words[0] == 'uscita':
        film, shot, reach = words[1], None, None
    else:
        raise Failure('argomenti sbagliati', usage=True)

    size = size_of(film, 'il film')
    if shot:
        still = size_of(shot, 'il riferimento')
        if still != size:
            raise Failure(f"il riferimento '{shot}' e' {still[0]}x{still[1]}, il film {size[0]}x{size[1]}")
    measured = scenes(film, 'il film', *size)
    reference = scenes(shot, 'il riferimento', *size)[0] if shot else measured[-1]
    called = f"il riferimento '{shot}'" if shot else f"l'ultimo fotogramma di '{film}'"
    if not reference.magenta:
        raise Failure(f'{called} non ha un pixel magenta')
    if shot and not reference.lights:
        raise Failure(f'{called} non ha un pixel rosso lampada')

    found = [class_of(scene, measured[0], reference, reach) for scene in measured]
    base = os.path.splitext(film)[0]
    try:
        with open(f'{base}.csv', 'w', encoding='ascii') as rows:
            print('fotogramma,magenta,sinistra,destra,luci,centro,classe', file=rows)
            for number, (scene, kind) in enumerate(zip(measured, found)):
                values = (number, *scene[:4], scene.centre and f'{scene.centre:.1f}', kind)
                print(*('' if value is None else value for value in values), sep=',', file=rows)
    except OSError as error:
        raise Failure(f"il file '{base}.csv' non si scrive: {error.strerror}", code=1) from error
    counts = ' '.join(f'{many}={found.count(kind)}' for kind, many in CLASSES.items())
    return f'{os.path.basename(base)} fotogrammi={len(found)} {counts}'


# --- prova (--selftest) ------------------------------------------------------------------------------------
# I film sono di 320x180. La tuta, vista da dietro, ha la vernice in due bande, ai lati di una schiena grigia con le
# luci al centro: bordi 100 e 219, 800 pixel di luci con il centro a 159,5.
WIDTH, HEIGHT = 320, 180
SKY, GREY, PAINT, LAMP = (120, 170, 230), (110, 110, 120), (200, 0, 200), (200, 40, 30)
STRAIGHT = 159.5


def draw(left=100, right=219, centre=STRAIGHT, lights=40, top=60, onto=None):
    """Un fotogramma: la vernice fra i bordi left e right, alta 80 righe da top, e le luci larghe 20 pixel attorno a
    centre, su lights righe. Sopra un altro fotogramma, se onto c'e'."""
    image = np.full((HEIGHT, WIDTH, 3), SKY, np.uint8) if onto is None else onto.copy()
    image[top:top + 80, left:right + 1] = PAINT
    image[top:top + 80, left + 20:right - 19] = GREY
    first = int(centre + 0.5) - 10
    image[top + 20:top + 20 + lights, first:first + 20] = LAMP
    return image


def write_film(path, images, *options):
    """Scrive i fotogrammi in un film senza perdita, a 60 al secondo come quelli di client_shot.sh."""
    subprocess.run(['ffmpeg', '-nostdin', '-y', '-v', 'error', '-f', 'rawvideo', '-pix_fmt', 'rgb24', '-s',
                    f'{images[0].shape[1]}x{images[0].shape[0]}', '-r', '60', '-i', '-', *options, '-c:v', 'ffv1',
                    '-pix_fmt', 'bgr0', path], input=b''.join(image.tobytes() for image in images), check=True)


def write_shot(path, image):
    """Scrive un fotogramma in PNG."""
    subprocess.run(['ffmpeg', '-nostdin', '-y', '-v', 'error', '-f', 'rawvideo', '-pix_fmt', 'rgb24', '-s',
                    f'{image.shape[1]}x{image.shape[0]}', '-i', '-', path], input=image.tobytes(), check=True)


def selftest():
    """Le prove; la riga di OK, o Failure con quante non tornano."""
    cases, failed = 0, 0

    def expect(name, want, got):
        nonlocal cases, failed
        cases += 1
        if got != want:
            failed += 1
            print(f'selftest: {name}\n  atteso:  {want}\n  trovato: {got}', file=sys.stderr)

    empty = np.full((HEIGHT, WIDTH, 3), SKY, np.uint8)
    suit = draw()                                           # la tuta dritta, al posto del telaio: il riferimento
    front = draw(108, 211, centre=140.5, lights=8)          # il telaio di fronte: poche luci, bordi a 8 pixel dai suoi
    beside = draw(160, 279, centre=219.5)                   # uscendo: il telaio, con la telecamera su chi e' di lato
    both = draw(160, 279, centre=219.5, onto=draw(60, 179, centre=119.5))  # il telaio e la tuta fianco a fianco

    with tempfile.TemporaryDirectory(prefix='film.') as folder:
        def path(name):
            return os.path.join(folder, name)

        def run(*words):
            """La riga di un comando, o il suo errore con l'uscita in fondo; i file per nome."""
            try:
                return report([path(word) if '.' in word and not word[0].isdigit() else word for word in words])
            except Failure as failure:
                return f'ERRORE: {failure} (uscita {failure.code})'.replace(folder + os.sep, '')

        def entry(name, want, *parts, centre='10', reference='tuta.png', options=()):
            """Un ingresso: i fotogrammi sono coppie (quante volte, quale)."""
            write_film(path('film.mkv'), [image for times, image in parts for _ in range(times)], *options)
            expect(name, f'film {want}', run('ingresso', 'film.mkv', reference, centre))

        def leaving(name, want, *parts):
            """Un'uscita, scritta come un ingresso."""
            write_film(path('film.mkv'), [image for times, image in parts for _ in range(times)])
            expect(name, f'film {want}', run('uscita', 'film.mkv'))

        write_shot(path('tuta.png'), suit)

        entry('un ingresso: tutti prima e poi dopo', 'fotogrammi=12 prima=5 dopo=7 vuoti=0 altri=0',
              (5, front), (7, suit))
        entry('un fotogramma vuoto in mezzo', 'fotogrammi=12 prima=5 dopo=6 vuoti=1 altri=0',
              (5, front), (1, empty), (6, suit))
        entry('la tuta storta: gli stessi bordi, le luci 20 pixel piu\' a sinistra',
              'fotogrammi=12 prima=5 dopo=5 vuoti=0 altri=2',
              (5, front), (2, draw(centre=STRAIGHT - 20)), (5, suit))
        entry('il telaio di fronte con i bordi della tuta: lo dicono le luci, meno della meta\'',
              'fotogrammi=9 prima=4 dopo=5 vuoti=0 altri=0', (4, draw(centre=130.5, lights=8)), (5, suit))
        entry('la tuta al contrario, che ha le luci del telaio di fronte e altri bordi',
              'fotogrammi=9 prima=4 dopo=4 vuoti=0 altri=1',
              (4, front), (1, draw(90, 229, centre=130.5, lights=8)), (4, suit))
        entry('la tuta solo piu\' in alto', 'fotogrammi=6 prima=2 dopo=4 vuoti=0 altri=0',
              (2, front), (1, draw(top=35)), (1, draw(top=48)), (2, suit))
        entry('le braccia che ondeggiano di 10 pixel', 'fotogrammi=6 prima=2 dopo=4 vuoti=0 altri=0',
              (2, front), (1, draw(90, 229)), (1, draw(110, 209)), (2, suit))
        leaving('un\'uscita: la tuta, poi il telaio', 'fotogrammi=12 prima=6 dopo=6 vuoti=0 altri=0',
                (6, draw(60, 179, centre=119.5)), (6, beside))
        leaving('un\'uscita con telaio e tuta fianco a fianco', 'fotogrammi=12 prima=5 dopo=5 vuoti=0 altri=2',
                (5, draw(60, 179, centre=119.5)), (2, both), (5, beside))
        leaving('un\'uscita non guarda le luci', 'fotogrammi=6 prima=3 dopo=3 vuoti=0 altri=0',
                (1, draw(60, 179, centre=119.5)), (2, draw(60, 179, centre=139.5)), (2, draw(160, 279, lights=0)),
                (1, beside))

        leaving('una scena che non cambia mai e\' tutta dopo', 'fotogrammi=4 prima=0 dopo=4 vuoti=0 altri=0',
                (4, beside))

        # I limiti, ciascuno dai due lati. Il primo fotogramma ha bordi lontani da tutti gli altri.
        far = draw(20, 299, centre=130.5, lights=8)
        for name, image, want in (
                ('il bordo sinistro a 14 pixel', draw(86, 219), 'dopo=2 vuoti=0 altri=0'),
                ('il bordo sinistro a 15', draw(115, 219), 'dopo=1 vuoti=0 altri=1'),
                ('il bordo destro a 14 pixel', draw(100, 205), 'dopo=2 vuoti=0 altri=0'),
                ('il bordo destro a 15', draw(100, 234), 'dopo=1 vuoti=0 altri=1'),
                ('il centro delle luci a 10 pixel', draw(centre=STRAIGHT + 10), 'dopo=2 vuoti=0 altri=0'),
                ('il centro delle luci a 11', draw(centre=STRAIGHT - 11), 'dopo=1 vuoti=0 altri=1'),
                ('meta\' delle luci', draw(lights=20), 'dopo=2 vuoti=0 altri=0'),
                ('meno della meta\' delle luci, con i bordi della tuta', draw(lights=19), 'dopo=1 vuoti=0 altri=1')):
            entry(name, f'fotogrammi=3 prima=1 {want}', (1, far), (1, image), (1, suit))
        for name, centre, want in (('con <centro> 5, a 5 pixel', STRAIGHT - 5, 'dopo=2 vuoti=0 altri=0'),
                                   ('con <centro> 5, a 6', STRAIGHT - 6, 'dopo=1 vuoti=0 altri=1')):
            entry(name, f'fotogrammi=3 prima=1 {want}', (1, far), (1, draw(centre=centre)), (1, suit), centre='5')
        # la tuta ha 3200 pixel magenta: un quarto sono 800, qui dieci righe di 80, ai bordi della tuta
        thin = empty.copy()
        thin[70:80, 100:140] = thin[70:80, 180:220] = PAINT
        thinner = thin.copy()
        thinner[70, 100] = SKY
        leaving('un quarto del magenta non e\' vuoto', 'fotogrammi=3 prima=1 dopo=2 vuoti=0 altri=0',
                (1, far), (1, thin), (1, suit))
        leaving('un pixel in meno si\'', 'fotogrammi=3 prima=1 dopo=1 vuoti=1 altri=0',
                (1, far), (1, thinner), (1, suit))

        # Un film con un buco, come lo lascia una ripresa in ritardo: i fotogrammi si contano, non si rifanno
        entry('un buco nel film', 'fotogrammi=8 prima=4 dopo=4 vuoti=0 altri=0', (4, front), (2, empty), (4, suit),
              options=('-vf', 'select=lt(n\\,4)+gt(n\\,5)', '-fps_mode', 'passthrough'))

        # I due colori, con le regole di arm_measure.sh: macchie da 100 pixel su colonne note, in un fotogramma solo
        patches = empty.copy()
        for column, colour in ((20, (64, 0, 64)), (40, (255, 85, 255)), (60, (137, 50, 184)), (80, (200, 59, 199)),
                               (100, (200, 60, 200)), (120, (51, 0, 51)), (150, (52, 0, 0)), (170, (200, 89, 89)),
                               (190, (200, 90, 89)), (210, (51, 0, 0)), (230, (200, 120, 30))):
            patches[20:30, column:column + 10] = colour
        patches[25:30, 170:180] = SKY  # il centro e' la media dei pixel, non la meta' fra il primo e l'ultimo
        write_film(path('macchie.mkv'), [patches])
        run('uscita', 'macchie.mkv')
        with open(path('macchie.csv'), encoding='ascii') if os.path.exists(path('macchie.csv')) \
                else open(os.devnull, encoding='ascii') as rows:
            expect('le regole dei due colori', ['fotogramma,magenta,sinistra,destra,luci,centro,classe',
                                                '0,200,20,89,150,161.2,dopo'], rows.read().splitlines())

        # Il file .csv di un ingresso con una riga di ogni classe
        write_film(path('film.mkv'), [front, empty, draw(centre=STRAIGHT - 20), suit])
        run('ingresso', 'film.mkv', 'tuta.png', '10')
        with open(path('film.csv'), encoding='ascii') if os.path.exists(path('film.csv')) \
                else open(os.devnull, encoding='ascii') as rows:
            expect('il file .csv', ['fotogramma,magenta,sinistra,destra,luci,centro,classe',
                                    '0,3200,108,211,160,140.5,prima', '1,0,,,0,,vuoto',
                                    '2,3200,100,219,800,139.5,altro', '3,3200,100,219,800,159.5,dopo'],
                   rows.read().splitlines())

        # Gli errori, con l'uscita 2 e che cosa non va
        write_shot(path('piccolo.png'), suit[:90])
        write_shot(path('spenta.png'), draw(lights=0))
        write_shot(path('cielo.png'), empty)
        write_film(path('cielo.mkv'), [suit, empty])
        with open(path('rotto.mkv'), 'w', encoding='ascii') as out:
            out.write('non e\' un film')
        for name, want, words in (
                ('un film che non c\'e\'', "il film 'manca.mkv' non si legge", ('uscita', 'manca.mkv')),
                ('un film che non e\' un film', "il film 'rotto.mkv' non si legge", ('uscita', 'rotto.mkv')),
                ('un riferimento che non c\'e\'', "il riferimento 'manca.png' non si legge",
                 ('ingresso', 'film.mkv', 'manca.png', '10')),
                ('un riferimento di un\'altra misura', "il riferimento 'piccolo.png' e' 320x90, il film 320x180",
                 ('ingresso', 'film.mkv', 'piccolo.png', '10')),
                ('un riferimento senza vernice', "il riferimento 'cielo.png' non ha un pixel magenta",
                 ('ingresso', 'film.mkv', 'cielo.png', '10')),
                ('un riferimento senza luci', "il riferimento 'spenta.png' non ha un pixel rosso lampada",
                 ('ingresso', 'film.mkv', 'spenta.png', '10')),
                ('un\'uscita che finisce nel vuoto', "l'ultimo fotogramma di 'cielo.mkv' non ha un pixel magenta",
                 ('uscita', 'cielo.mkv')),
                ('un <centro> che non e\' un numero', "<centro> 'dieci': vuole un numero di pixel, per esempio 10",
                 ('ingresso', 'film.mkv', 'tuta.png', 'dieci')),
                ('un ingresso senza riferimento', 'argomenti sbagliati', ('ingresso', 'film.mkv')),
                ('una misura che non c\'e\'', 'argomenti sbagliati', ('entrata', 'film.mkv')),
                ('nessun argomento', 'argomenti sbagliati', ())):
            expect(name, f'ERRORE: {want} (uscita 2)', run(*words))
        write_film(path('occupato.mkv'), [suit])
        os.mkdir(path('occupato.csv'))
        expect('un .csv che non si scrive', "ERRORE: il file 'occupato.csv' non si scrive: Is a directory (uscita 1)",
               run('uscita', 'occupato.mkv'))

    if failed:
        raise Failure(f'selftest: {failed} casi su {cases} diversi dagli attesi', code=1)
    return 'OK film'


def main():
    for program in ('ffmpeg', 'ffprobe'):
        if not shutil.which(program):
            print(f'ERRORE: manca il programma {program} (su Debian/Ubuntu: apt-get install -y ffmpeg)',
                  file=sys.stderr)
            return 2
    try:
        print(selftest() if sys.argv[1:] == ['--selftest'] else report(sys.argv[1:]))
    except Failure as failure:
        if failure.usage:
            print(USAGE, file=sys.stderr)
        print(f'ERRORE: {failure}', file=sys.stderr)
        return failure.code
    return 0


if __name__ == '__main__':
    sys.exit(main())
