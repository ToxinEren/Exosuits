#!/usr/bin/env python3
"""I film del passo @filma di client_shot.sh, misurati un fotogramma alla volta (design M4 §23.7).

Nel film c'e' una tuta dipinta di magenta, ripresa da dietro e con l'interfaccia nascosta, che entra in un telaio o ne
esce. Di ogni fotogramma si prendono i pixel magenta con i loro bordi sinistro e destro, che dicono dove stanno telaio e
tuta, e i pixel rosso lampada, le luci della schiena, con il loro centro orizzontale, che dice se la tuta e' dritta: i
bordi non lo dicono, perche' le braccia a riposo li spostano di una decina di pixel. I due colori sono quelli delle
misure magenta e luci di arm_measure.sh. In verticale non si misura nulla: entrando e uscendo la telecamera sale o
scende per qualche tick. In un film in prima persona, invece, si prendono i pixel del braccio, che scende e risale
(design M4 §23.3; mani, qui sotto). Conta, non giudica.

  python3 -I tools/client/film.py ingresso <film> <riferimento.png> <centro>
      <nome> fotogrammi=<N> prima=<N> dopo=<N> vuoti=<N> altri=<N>
      Il riferimento e' uno scatto della stessa tuta, ferma e dritta nel posto del telaio; <centro> e' quanti pixel il
      centro delle luci puo' stare lontano dal suo.
  python3 -I tools/client/film.py uscita <film>
      La stessa riga; il riferimento e' l'ultimo fotogramma, dove il telaio e' rimasto solo.
  python3 -I tools/client/film.py mani <film> <riposo.png> ingresso|percentuale
      <nome> fotogrammi=<N> prima=<pixel> giu=<pixel> su=<pixel> riposo=<pixel>
      <riposo.png> e' uno scatto del braccio della tuta, fermo, nello stesso posto.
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

La misura mani vuole un film di 960x540, in prima persona con l'interfaccia visibile (senza, il gioco non disegna ne' la
mano ne' la percentuale) e lo sguardo in giu' di 15 gradi. Un pixel e' del braccio se il verde non e' il suo canale piu'
alto, nel riquadro 290x300+670+240, dove senza braccio c'e' solo erba. La riga ne dice quanti sono:
  prima   nel primo fotogramma
  giu     quando le mani devono essere giu', nel fotogramma che ne ha di piu': ingresso, da 100 a 200 ms (esclusi) dopo
          il primo fotogramma senza un pixel magenta nel quadrato di 40 pixel al centro, dove prima c'e' il telaio
          dipinto; percentuale, da 100 ms dopo il primo fotogramma con la percentuale fino all'ultimo che ce l'ha. La
          percentuale c'e' se sulla barra delle azioni, 300x20+330+394, i pixel bianchi sono almeno 500
  su      quando devono essere di nuovo su, nel fotogramma che ne ha di meno: ingresso, 600 ms dopo quello stesso
          fotogramma; percentuale, da 300 a 600 ms dopo l'ultimo che ce l'ha
  riposo  nello scatto
Contano gli istanti del film, non i numeri dei fotogrammi, che dove la ripresa ha un buco non vanno insieme. Le colonne
del .csv sono qui il numero, i millisecondi, i pixel del braccio, quelli magenta al centro, quelli bianchi della barra e
per che cosa il fotogramma conta, giu o su.

Uscite: 0 con una riga su stdout; 1 il file .csv che non si scrive o una prova del selftest non riuscita; 2 uso
sbagliato, un film o un riferimento che non si legge, di due misure diverse, o senza cio' con cui si confronta (il
magenta e, negli ingressi, le luci; il braccio), un film delle mani senza cio' che si cerca o che finisce prima, numpy o
ffmpeg (ffmpeg e ffprobe) che mancano. Ogni errore stampa su stderr una riga "ERRORE: ...".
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
     python3 -I tools/client/film.py mani <film> <riposo.png> ingresso|percentuale
     python3 -I tools/client/film.py --selftest"""

SIDE = 14  # quanti pixel un bordo puo' stare lontano da quello del riferimento, o del primo fotogramma
CLASSES = {'prima': 'prima', 'dopo': 'dopo', 'vuoto': 'vuoti', 'altro': 'altri'}  # la classe, e come si conta

# I riquadri delle mani, righe e colonne: valgono solo per uno schermo di questa misura
SCREEN = (960, 540)
ARM = np.s_[240:540, 670:960]    # 290x300+670+240, dove sta il braccio destro
AHEAD = np.s_[250:290, 460:500]  # il quadrato di 40 pixel al centro
BAR = np.s_[394:414, 330:630]    # 300x20+330+394, il testo della barra delle azioni
WHITE = 250                      # quanto ha almeno ogni canale di un pixel bianco: il gioco scrive a 252
WRITTEN = 500                    # quanti pixel bianchi ha almeno la percentuale (misurati da 928 a 1024)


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


class Hands(NamedTuple):
    """Cio' che si prende di un fotogramma in prima persona."""
    arm: int
    ahead: int
    white: int


def measure_hands(image):
    """I pixel del braccio, quelli magenta al centro e quelli bianchi della barra delle azioni."""
    arm = image[ARM]
    return Hands(int((arm[:, :, 1] <= np.maximum(arm[:, :, 0], arm[:, :, 2])).sum()), measure(image[AHEAD]).magenta,
                 int((image[BAR] >= WHITE).all(axis=2).sum()))


# --- il film -----------------------------------------------------------------------------------------------

def size_of(path, what):
    """Larghezza e altezza di un film o di uno scatto."""
    done = subprocess.run(['ffprobe', '-v', 'error', '-select_streams', 'v:0', '-show_entries', 'stream=width,height',
                           '-of', 'csv=p=0', f'file:{path}'], capture_output=True, text=True, check=False)
    found = re.match(r'([0-9]+),([0-9]+)\s*$', done.stdout)
    if done.returncode or not found:
        raise Failure(f"{what} '{path}' non si legge")
    return int(found[1]), int(found[2])


def scenes(path, what, width, height, take=measure):
    """La misura take di ogni fotogramma di un film, o dell'unico di uno scatto. I fotogrammi arrivano da un tubo, uno
    alla volta: tutti insieme sarebbero centinaia di megabyte. Con -fps_mode passthrough sono quelli del film; senza,
    ffmpeg terrebbe un passo costante, e dove la ripresa ha un buco ne rifarebbe uno uguale a quello prima."""
    size = width * height * 3
    measured = []
    with subprocess.Popen(['ffmpeg', '-nostdin', '-v', 'quiet', '-i', f'file:{path}', '-fps_mode', 'passthrough',
                           '-f', 'rawvideo', '-pix_fmt', 'rgb24', '-'], stdout=subprocess.PIPE) as pipe:
        while len(data := pipe.stdout.read(size)) == size:
            measured.append(take(np.frombuffer(data, np.uint8).reshape(height, width, 3)))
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


def write_rows(film, header, rows):
    """Scrive accanto al film il suo .csv, una riga per fotogramma; un valore che non c'e' resta vuoto."""
    path = f'{os.path.splitext(film)[0]}.csv'
    try:
        with open(path, 'w', encoding='ascii') as out:
            print(header, file=out)
            for row in rows:
                print(*('' if value is None else value for value in row), sep=',', file=out)
    except OSError as error:
        raise Failure(f"il file '{path}' non si scrive: {error.strerror}", code=1) from error


def instants(path):
    """Quando comincia ogni fotogramma di un film, in millisecondi."""
    done = subprocess.run(['ffprobe', '-v', 'error', '-select_streams', 'v:0', '-show_entries', 'packet=pts_time',
                           '-of', 'csv=p=0', f'file:{path}'], capture_output=True, text=True, check=False)
    return [round(1000 * float(seconds)) for seconds in re.findall(r'^[0-9]+\.[0-9]+', done.stdout, re.MULTILINE)]


def down_and_up(film, how, shown, when):
    """I fotogrammi in cui le mani devono essere giu' e quelli in cui devono essere di nuovo su, per numero."""
    def between(first, last):
        return [number for number, at in enumerate(when) if first <= at <= last]

    if how == 'ingresso':
        if not shown[0].ahead:
            raise Failure(f"il primo fotogramma di '{film}' non ha un pixel magenta al centro: il telaio non e' li'")
        gone = next((at for at, scene in zip(when, shown) if not scene.ahead), None)
        if gone is None:
            raise Failure(f"in '{film}' il telaio resta al centro fino in fondo")
        end = gone + 600
        # A 200 no: il gioco rialza la mano 250 ms dopo il primo tick dell'ingresso, e il primo fotogramma senza telaio
        # puo' essere gia' di un tick dopo
        down, up = between(gone + 100, gone + 199), between(end, when[-1])[:1]
    else:
        written = [at for at, scene in zip(when, shown) if scene.white >= WRITTEN]
        if not written:
            raise Failure(f"in '{film}' la percentuale non c'e' mai")
        end = written[-1] + 600
        down, up = between(written[0] + 100, written[-1]), between(written[-1] + 300, end)
    if not down or when[-1] < end:
        raise Failure(f"'{film}' non arriva a quando le mani devono essere giu', e poi di nuovo su")
    return down, up


def hands_report(film, shot, how):
    """La riga della misura mani; accanto al film scrive il suo .csv."""
    for path, what in ((film, 'il film'), (shot, 'lo scatto')):
        size = size_of(path, what)
        if size != SCREEN:
            raise Failure(f"{what} '{path}' e' {size[0]}x{size[1]}, e la misura mani vuole {SCREEN[0]}x{SCREEN[1]}")
    rest = scenes(shot, 'lo scatto', *SCREEN, measure_hands)[0].arm
    if not rest:
        raise Failure(f"lo scatto '{shot}' non ha un pixel del braccio")
    shown = scenes(film, 'il film', *SCREEN, measure_hands)
    when = instants(film)
    if len(when) != len(shown):
        raise Failure(f"il film '{film}' ha {len(shown)} fotogrammi e {len(when)} istanti")
    down, up = down_and_up(film, how, shown, when)
    write_rows(film, 'fotogramma,ms,braccio,centro,bianchi,mani',
               ((number, at, *scene, 'giu' if number in down else 'su' if number in up else None)
                for number, (at, scene) in enumerate(zip(when, shown))))
    worst_down, worst_up = max(shown[number].arm for number in down), min(shown[number].arm for number in up)
    return f'{os.path.splitext(os.path.basename(film))[0]} fotogrammi={len(shown)} prima={shown[0].arm}' \
           f' giu={worst_down} su={worst_up} riposo={rest}'


def report(words):
    """La riga di un comando; accanto al film scrive il suo .csv."""
    if len(words) == 4 and words[0] == 'mani' and words[3] in ('ingresso', 'percentuale'):
        return hands_report(*words[1:])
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
    write_rows(film, 'fotogramma,magenta,sinistra,destra,luci,centro,classe',
               ((number, *scene[:4], scene.centre and f'{scene.centre:.1f}', kind)
                for number, (scene, kind) in enumerate(zip(measured, found))))
    counts = ' '.join(f'{many}={found.count(kind)}' for kind, many in CLASSES.items())
    return f'{os.path.splitext(os.path.basename(film))[0]} fotogrammi={len(found)} {counts}'


# --- prova (--selftest) ------------------------------------------------------------------------------------
# I film sono di 320x180. La tuta, vista da dietro, ha la vernice in due bande, ai lati di una schiena grigia con le
# luci al centro: bordi 100 e 219, 800 pixel di luci con il centro a 159,5.
WIDTH, HEIGHT = 320, 180
SKY, GREY, PAINT, LAMP = (120, 170, 230), (110, 110, 120), (200, 0, 200), (200, 40, 30)
STRAIGHT = 159.5
# Quelli delle mani sono di 960x540, un fotogramma ogni 50 ms: un prato con il braccio, che a riposo ha 4000 pixel.
GRASS, SKIN, TEXT = (90, 130, 50), (190, 140, 110), (252, 252, 252)


def draw(left=100, right=219, centre=STRAIGHT, lights=40, top=60, onto=None):
    """Un fotogramma: la vernice fra i bordi left e right, alta 80 righe da top, e le luci larghe 20 pixel attorno a
    centre, su lights righe. Sopra un altro fotogramma, se onto c'e'."""
    image = np.full((HEIGHT, WIDTH, 3), SKY, np.uint8) if onto is None else onto.copy()
    image[top:top + 80, left:right + 1] = PAINT
    image[top:top + 80, left + 20:right - 19] = GREY
    first = int(centre + 0.5) - 10
    image[top + 20:top + 20 + lights, first:first + 20] = LAMP
    return image


def spill(box, many, colour):
    """Colora many pixel di un riquadro, dalla riga piu' bassa in su."""
    rows, rest = divmod(many, box.shape[1])
    box[box.shape[0] - rows:] = colour
    if rest:
        box[box.shape[0] - rows - 1, :rest] = colour


def draw_hands(arm=0, ahead=0, text=0):
    """Un fotogramma in prima persona: i pixel del braccio, del telaio dipinto al centro, della barra delle azioni."""
    image = np.full((SCREEN[1], SCREEN[0], 3), GRASS, np.uint8)
    for box, many, colour in ((ARM, arm, SKIN), (AHEAD, ahead, PAINT), (BAR, text, TEXT)):
        spill(image[box], many, colour)
    return image


def write_film(path, images, *options, rate=60):
    """Scrive i fotogrammi in un film senza perdita, a 60 al secondo come quelli di client_shot.sh."""
    subprocess.run(['ffmpeg', '-nostdin', '-y', '-v', 'error', '-f', 'rawvideo', '-pix_fmt', 'rgb24', '-s',
                    f'{images[0].shape[1]}x{images[0].shape[0]}', '-r', str(rate), '-i', '-', *options, '-c:v', 'ffv1',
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

        def hands(name, how, want, arms, *options):
            """Un film delle mani: di ogni fotogramma i pixel del braccio, o una terna, come la vuole draw_hands."""
            write_film(path('mani.mkv'), [draw_hands(*(arm if isinstance(arm, tuple) else (arm,))) for arm in arms],
                       *options, rate=20)
            expect(name, want, run('mani', 'mani.mkv', 'riposo.png', how))

        def written(*arms, white=928):
            """I fotogrammi con la percentuale."""
            return [(arm, 0, white) for arm in arms]

        write_shot(path('riposo.png'), draw_hands(4000))
        facing = [(1800, 700)] * 2         # davanti al telaio, con la mano del gioco
        rising = [500, 2500] + [4000] * 6  # il braccio della tuta che sale, da 300 a 650 ms dopo l'ingresso
        for name, how, down, up, arms in (
                ('un ingresso: scende la mano, sale il braccio della tuta', 'ingresso', 0, 4000,
                 (*facing, 1800, 900, 0, 0, 0, 0, *rising)),
                ('il braccio della tuta che compare di colpo', 'ingresso', 4000, 4000, (*facing, *[4000] * 14)),
                ('un ingresso con le mani che non risalgono', 'ingresso', 0, 0, (*facing, 1800, 900, *[0] * 12)),
                ('dall\'ingresso contano da 100 ms', 'ingresso', 3, 4000, (*facing, 1800, 900, 3, 0, 0, 0, *rising)),
                ('fino a 200, esclusi', 'ingresso', 5, 4000, (*facing, 1800, 900, 0, 5, 700, 800, *rising)),
                ('e poi a 600', 'ingresso', 0, 2345, (*facing, 1800, 900, *[0] * 10, 2345, 1000)),
                ('R tenuto: giu\' finche\' c\'e\' la percentuale', 'percentuale', 0, 4000,
                 (4000, 4000, *written(2000, 100, 0, 0, 0), 300, 2000, *[4000] * 12)),
                ('le mani che restano giu\' con il tasto', 'percentuale', 0, 0,
                 (4000, 4000, *written(2000, 100, 0, 0, 0), *[0] * 14)),
                ('dalla prima percentuale contano da 100 ms', 'percentuale', 2, 4000,
                 (4000, 4000, *written(2000, 100, 2, 0, 0), *[4000] * 14)),
                ('fino all\'ultima', 'percentuale', 6, 4000,
                 (4000, 4000, *written(2000, 100, 0, 0, 6), *[4000] * 14)),
                ('e poi da 300 dopo', 'percentuale', 0, 1234,
                 (4000, 4000, *written(2000, 100, 0, 0, 0), *[0] * 5, 1234, *[4000] * 8)),
                ('fino a 600', 'percentuale', 0, 1111,
                 (4000, 4000, *written(2000, 100, 0, 0, 0), *[4000] * 11, 1111, *[0] * 2)),
                ('500 pixel bianchi sono la percentuale', 'percentuale', 9, 4000,
                 (4000, 4000, *written(2000, 100, 9, 0, 0, white=500), *[4000] * 14))):
            first = arms[0][0] if isinstance(arms[0], tuple) else arms[0]
            hands(name, how, f'mani fotogrammi={len(arms)} prima={first} giu={down} su={up} riposo=4000', arms)
        hands('contano gli istanti, non i numeri dei fotogrammi: ne mancano due', 'ingresso',
              'mani fotogrammi=14 prima=1800 giu=7 su=4000 riposo=4000',
              (*facing, 1800, 900, 900, 7, 0, 800, *rising),
              '-vf', 'select=lt(n\\,3)+gt(n\\,4)', '-fps_mode', 'passthrough')

        # I riquadri e i colori delle mani, in un fotogramma solo: attorno a ogni riquadro un bordo di un pixel del suo
        # colore, che non conta; nei suoi quattro angoli un pixel che conta; nel mezzo i colori al limite
        edges = draw_hands()
        for left, top, wide, high, colour in ((670, 240, 290, 300, SKIN), (460, 250, 40, 40, PAINT),
                                              (330, 394, 300, 20, TEXT)):
            edges[top - 1:top + high + 1, left - 1:left + wide + 1] = colour
            edges[top:top + high, left:left + wide] = GRASS
            for row, column in ((top, left), (top, left + wide - 1), (top + high - 1, left),
                                (top + high - 1, left + wide - 1)):
                edges[row, column] = colour
        for row, colour in ((341, (100, 100, 50)), (343, (50, 60, 60)), (345, (30, 30, 30)), (347, (100, 101, 100)),
                            (349, (60, 61, 50))):
            edges[row, 700:710] = colour
        edges[400, 400:410] = (250, 250, 250)
        edges[402, 400:410] = (252, 249, 252)
        write_film(path('mani.mkv'), [draw_hands(0, 700), draw_hands(0, 700), edges, *[draw_hands(4000)] * 13], rate=20)
        run('mani', 'mani.mkv', 'riposo.png', 'ingresso')
        with open(path('mani.csv'), encoding='ascii') if os.path.exists(path('mani.csv')) \
                else open(os.devnull, encoding='ascii') as rows:
            expect('i riquadri e i colori delle mani, e il loro .csv',
                   ['fotogramma,ms,braccio,centro,bianchi,mani', '0,0,0,700,0,', '1,50,0,700,0,', '2,100,34,4,14,',
                    *(f'{n},{50 * n},4000,0,0,{"giu" if n in (5, 6) else "su" if n == 15 else ""}'
                      for n in range(3, 16))], rows.read().splitlines())

        # Gli errori, con l'uscita 2 e che cosa non va
        early = "'mani.mkv' non arriva a quando le mani devono essere giu', e poi di nuovo su"
        for name, how, want, arms in (
                ('un ingresso che non comincia davanti al telaio', 'ingresso',
                 "il primo fotogramma di 'mani.mkv' non ha un pixel magenta al centro: il telaio non e' li'", (0, 0)),
                ('un ingresso che non c\'e\' stato', 'ingresso',
                 "in 'mani.mkv' il telaio resta al centro fino in fondo", facing),
                ('un ingresso con meno di 600 ms dopo', 'ingresso', early, (*facing, *[0] * 12)),
                ('499 pixel bianchi non sono la percentuale', 'percentuale',
                 "in 'mani.mkv' la percentuale non c'e' mai", (*written(4000, 0, 0, 0, white=499), 4000)),
                ('una percentuale con meno di 600 ms dopo', 'percentuale', early,
                 (4000, *written(0, 0, 0), *[4000] * 11)),
                ('una percentuale di meno di 100 ms', 'percentuale', early, (4000, *written(0, 0), *[4000] * 15))):
            hands(name, how, f'ERRORE: {want} (uscita 2)', arms)
        write_shot(path('piccolo.png'), suit[:90])
        write_shot(path('spenta.png'), draw(lights=0))
        write_shot(path('cielo.png'), empty)
        write_shot(path('prato.png'), draw_hands())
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
                ('le mani in un film di un\'altra misura',
                 "il film 'film.mkv' e' 320x180, e la misura mani vuole 960x540",
                 ('mani', 'film.mkv', 'riposo.png', 'ingresso')),
                ('le mani con uno scatto di un\'altra misura',
                 "lo scatto 'tuta.png' e' 320x180, e la misura mani vuole 960x540",
                 ('mani', 'mani.mkv', 'tuta.png', 'ingresso')),
                ('uno scatto senza il braccio', "lo scatto 'prato.png' non ha un pixel del braccio",
                 ('mani', 'mani.mkv', 'prato.png', 'ingresso')),
                ('le mani di che cosa', 'argomenti sbagliati', ('mani', 'mani.mkv', 'riposo.png', 'uscita')),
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
