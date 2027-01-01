#!/usr/bin/env python3
"""I film del passo @filma di client_shot.sh, misurati un fotogramma alla volta (design M4 §23.7).

Nel film c'e' una tuta dipinta di magenta, ripresa da dietro e con l'interfaccia nascosta, che entra in un telaio o ne
esce. Di ogni fotogramma si prendono i pixel magenta con i loro bordi sinistro e destro, che dicono dove stanno telaio e
tuta sullo schermo e quanto la tuta e' aperta, e i pixel rosso lampada, le luci della schiena, con il loro centro
orizzontale, che dice se la tuta e' dritta: i bordi non lo dicono, perche' le braccia a riposo li spostano di una decina
di pixel. I due colori sono quelli delle misure magenta e luci di arm_measure.sh. Dove sta la tuta nel mondo il film non
lo dice: la telecamera la segue. In un film in prima persona, invece, si prendono i pixel del braccio, che scende e
risale (design M4 §23.3; mani, qui sotto). Conta, non giudica.

In verticale si legge una cosa sola, la cima della vernice, e solo in un ingresso: gli ultimi tick della tuta che si
richiude (design M4 §23.4) li fa il solo elmo, che di lato non si vede. Vale da 450 millisecondi dopo il primo
fotogramma con la tuta: prima sale la telecamera, che va con gli occhi di chi entra, e sullo schermo tutto scende (in 56
ingressi di una tuta che non si apre la cima era ferma, entro una riga, dopo 350-450 ms). Il primo fotogramma con la
tuta e' il primo con almeno la meta' delle luci del riferimento: la vernice non lo dice, perche' sulla 1.21.1 chi torna
dal Nether vede prima una schermata di caricamento tutta viola.

  python3 -I tools/client/film.py ingresso <film> <riferimento.png> <aperta.png> <centro>
      <nome> fotogrammi=<N> prima=<N> dopo=<N> vuoti=<N> altri=<N> apre=<N> largo=<pixel> ms=<N> braccia=<N>
      Il riferimento e' uno scatto della stessa tuta, ferma e dritta nel posto del telaio, e <aperta.png> lo stesso con
      la tuta tenuta tutta aperta ("exoframe debug opening 100"); <centro> e' quanti pixel il centro delle luci puo'
      stare lontano dal suo. largo e' di quanto la tuta, nel fotogramma in cui e' piu' larga, lo e' piu' che in quello
      in cui lo e' di meno. ms e' quanto dura l'apertura: dal primo fotogramma con la tuta all'ultimo con la cima almeno
      2 righe sopra quella del riferimento; 0 se da 450 in poi non ce n'e' nessuno. Gli ultimi tick sono dell'elmo:
      fino a quando sono aperte le braccia lo dice braccia, i millisecondi dallo stesso fotogramma all'ultimo "apre"; 0
      se non ce n'e' nessuno.
  python3 -I tools/client/film.py uscita <film> <centro> <sinistra> <destra>
      La stessa riga, senza le ultime quattro voci; il riferimento e' l'ultimo fotogramma, dove il telaio e' rimasto
      solo; <sinistra> e <destra> sono i due bordi del telaio rimasto solo, che sta sempre nello stesso posto.
  python3 -I tools/client/film.py mani <film> <riposo.png> ingresso|percentuale
      <nome> fotogrammi=<N> prima=<pixel> [vernice=<pixel>] giu=<pixel> su=<pixel> riposo=<pixel>
      <riposo.png> e' uno scatto del braccio della tuta, fermo, nello stesso posto.
  python3 -I tools/client/film.py --programmi
      Non scrive nulla ed esce con 0 se ci sono numpy, ffmpeg e ffprobe come servono agli altri comandi, senno' con 2:
      chi filma lo chiede prima di avviare il gioco.
  python3 -I tools/client/film.py --selftest
      OK film
      Misura film di pochi fotogrammi, disegnati e scritti al momento in una cartella temporanea.

La classe di un fotogramma e' la prima che vale, in quest'ordine:
  vuoto   i pixel magenta sono meno di un quarto di quelli del riferimento: non c'e' ne' il telaio ne' la tuta
  dopo    entrando la tuta chiusa, uscendo il telaio rimasto solo, dritti: i pixel delle luci sono almeno la meta' di
          quelli del riferimento, con il centro entro <centro> pixel dal suo. I due bordi della tuta stanno entro 14
          pixel da quelli del riferimento, e i suoi pixel magenta sono almeno 95 centesimi; i due bordi del telaio
          stanno entro 2 pixel da <sinistra> e <destra>
  prima   la scena del primo fotogramma, finche' non c'e' stato un "dopo": entrando il telaio visto di fronte, con chi
          sta per entrarci, uscendo la tuta. I due bordi del telaio stanno entro 2 pixel da quelli del primo fotogramma,
          e le luci sono meno della meta' di quelle del riferimento; i due bordi della tuta stanno entro 14 pixel
  apre    solo entrando, la tuta che si apre attorno a chi e' entrato: le luci come in "dopo", ciascun bordo fra quello
          del riferimento e quello di <aperta.png>, entro gli stessi 14 pixel, e i due in fuori di altrettanto, entro
          14. I pixel magenta sono almeno 95 centesimi di quelli di una tuta larga cosi': aprendosi la tuta di oggi ne
          mostra un sesto in piu', e senza l'elmo ne avrebbe ancora quanti da chiusa. Viene solo dopo un "dopo", una
          volta sola, e finisce: una tuta che compare aperta, che si riapre, o ancora aperta nell'ultimo mezzo secondo
          del film e' "altro"
  altro   tutto il resto: la tuta storta, girata, monca, con un braccio solo in fuori o lontana dal mezzo dello
          schermo, il telaio girato, uscendo il telaio e la tuta insieme, la scena di prima che si rivede
Entrando telaio e tuta stanno nello stesso posto: un telaio rimasto sotto la tuta qui non si distingue da lei.
Il telaio da solo sta fermo, la tuta ondeggia: per questo 2 pixel e 14, e per questo largo non si misura da uno scatto,
che prende le braccia dove capita, ma nel film: da solo l'ondeggio lo porta a 14-17. Le luci contano solo entro 60
colonne dal centro di quelle del riferimento: piu' in la' lo stesso rosso ce l'hanno gli anelli di rame delle braccia,
che ondeggiano.

Accanto al film scrive <nome>.csv, con una riga per fotogramma: il numero, da 0, i millisecondi, i pixel magenta, i loro
due bordi, la riga della loro cima, i pixel delle luci che contano, il loro centro e la classe; un bordo, una cima o un
centro che non c'e' resta vuoto.

La misura mani vuole un film di 960x540, in prima persona con l'interfaccia visibile (senza, il gioco non disegna ne' la
mano ne' la percentuale) e lo sguardo in giu' di 15 gradi. Un pixel e' del braccio se il verde non e' il suo canale piu'
alto, nel riquadro 290x300+670+240, dove senza braccio c'e' solo erba. La riga ne dice quanti sono:
  prima   nel primo fotogramma
  vernice solo per un ingresso: quanti sono magenta, cioe' della tuta dipinta e non della mano, nel fotogramma che ne ha
          di piu' fra il primo senza un pixel magenta nel quadrato di 40 pixel al centro, dove prima c'e' il telaio, e
          200 ms dopo (esclusi)
  giu     quando le mani devono essere giu', nel fotogramma che ne ha di piu': ingresso, da 100 a 200 ms (esclusi) dopo
          quello stesso primo fotogramma; percentuale, da 100 ms dopo il primo fotogramma con la percentuale fino
          all'ultimo che ce l'ha. La percentuale c'e' se sulla barra delle azioni, 300x20+330+394, i pixel bianchi sono
          almeno 500
  su      quando devono essere di nuovo su, nel fotogramma che ne ha di meno: ingresso, 600 ms dopo quello stesso
          fotogramma; percentuale, da 300 a 600 ms dopo l'ultimo che ce l'ha
  riposo  nello scatto
Contano gli istanti del film, non i numeri dei fotogrammi, che dove la ripresa ha un buco non vanno insieme. Le colonne
del .csv sono qui il numero, i millisecondi, i pixel del braccio, quanti di quelli sono magenta, i magenta al centro, i
bianchi della barra e per che cosa il fotogramma conta, giu o su.

Uscite: 0 con una riga su stdout; 1 il file .csv che non si scrive o una prova del selftest non riuscita; 2 uso
sbagliato, un film o un riferimento che non si legge, di due misure diverse, o senza cio' con cui si confronta (il
magenta e le luci; il braccio), un film che non dice quando comincia ogni suo fotogramma, un film delle mani senza cio'
che si cerca o che finisce prima, numpy o ffmpeg (ffmpeg e ffprobe) che mancano, o un ffmpeg che non ha -fps_mode, cioe'
di prima della 5.1. Ogni errore stampa su stderr una riga "ERRORE: ...".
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
Uso: python3 -I tools/client/film.py ingresso <film> <riferimento.png> <aperta.png> <centro>
     python3 -I tools/client/film.py uscita <film> <centro> <sinistra> <destra>
     python3 -I tools/client/film.py mani <film> <riposo.png> ingresso|percentuale
     python3 -I tools/client/film.py --programmi
     python3 -I tools/client/film.py --selftest"""

SIDE = 14    # quanti pixel un bordo della tuta puo' stare lontano da dov'e' atteso: le braccia a riposo ondeggiano
STILL = 2    # lo stesso per il telaio da solo, che sta fermo
AROUND = 60  # le luci contano solo entro tante colonne dal centro di quelle del riferimento
CLASSES = {'prima': 'prima', 'dopo': 'dopo', 'vuoto': 'vuoti', 'altro': 'altri'}  # la classe, e come si conta

# La tuta che si apre
RAISED = 2    # finche' l'elmo e' su la cima della vernice sta almeno tante righe sopra quella del riferimento
STEADY = 450  # da quanti millisecondi dopo il primo fotogramma con la tuta la cima si legge: prima sale la telecamera
LAST = 500    # per quanti millisecondi, in fondo al film, la tuta dev'essere gia' chiusa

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
    """Cio' che si prende di un fotogramma; un bordo, la cima o un centro che non c'e' e' None."""
    magenta: int
    left: Optional[int]
    right: Optional[int]
    top: Optional[int]  # la riga piu' alta della vernice
    lights: int
    centre: Optional[float]
    columns: np.ndarray  # i pixel rosso lampada di ogni colonna


def lit(scene, column=None):
    """La stessa scena con le sole luci entro AROUND colonne da quella data, o con tutte: quante sono e il loro centro.
    Piu' in la' stanno gli anelli di rame delle braccia, dello stesso rosso, che ondeggiano: con la telecamera bassa,
    nei primi istanti di un ingresso, se ne vedono da una parte piu' che dall'altra, e sposterebbero il centro."""
    places = np.arange(len(scene.columns))
    counted = scene.columns if column is None else np.where(abs(places - column) <= AROUND, scene.columns, 0)
    lights = int(counted.sum())
    return scene._replace(lights=lights, centre=float(counted @ places) / lights if lights else None)


def measure(image):
    """I pixel magenta e quelli rosso lampada di un fotogramma. Le regole sono quelle di arm_measure.sh, in interi da 0
    a 255: 0,2 e' 51, 0,30 sono 3 decimi, 0,45 sono 9 ventesimi."""
    red, green, blue = (image[:, :, channel].astype(np.int32) for channel in range(3))
    painted = (red > 51) & (blue > 51) & (10 * green < 3 * red) & (10 * green < 3 * blue)
    lamps = (red > 51) & (20 * green < 9 * red) & (20 * blue < 9 * red)
    columns, rows = (np.flatnonzero(painted.any(axis=axis)) for axis in (0, 1))
    left, right, top = (int(columns[0]), int(columns[-1]), int(rows[0])) if len(columns) else (None, None, None)
    return lit(Scene(int(painted.sum()), left, right, top, 0, None, lamps.sum(axis=0)))


class Hands(NamedTuple):
    """Cio' che si prende di un fotogramma in prima persona."""
    arm: int
    paint: int
    ahead: int
    white: int


def measure_hands(image):
    """I pixel del braccio, quanti di quelli sono magenta, cioe' della tuta, i magenta al centro e i bianchi della barra
    delle azioni."""
    arm = image[ARM]
    return Hands(int((arm[:, :, 1] <= np.maximum(arm[:, :, 0], arm[:, :, 2])).sum()), measure(arm).magenta,
                 measure(image[AHEAD]).magenta, int((image[BAR] >= WHITE).all(axis=2).sum()))


# --- il film -----------------------------------------------------------------------------------------------

# Che cosa si chiede a ffmpeg: i fotogrammi di un film come sono, uno dopo l'altro, in un tubo. Senza passthrough
# terrebbe un passo costante, e dove la ripresa ha un buco ne rifarebbe uno uguale a quello prima.
FRAMES = ['-fps_mode', 'passthrough', '-f', 'rawvideo', '-pix_fmt', 'rgb24', '-']


def programs():
    """Failure se manca un programma, o se ffmpeg non sa fare cio' che gli si chiede: la prova e' un fotogramma di
    quattro pixel, che deve tornare com'e'."""
    for program in ('ffmpeg', 'ffprobe'):
        if not shutil.which(program):
            raise Failure(f'manca il programma {program} (su Debian/Ubuntu: apt-get install -y ffmpeg)')
    frame = bytes(range(12))
    done = subprocess.run(['ffmpeg', '-nostdin', '-v', 'quiet', '-f', 'rawvideo', '-pix_fmt', 'rgb24', '-s', '2x2',
                           '-i', '-', *FRAMES], input=frame, capture_output=True, check=False)
    if done.stdout != frame:
        raise Failure('ffmpeg non sa dare i fotogrammi di un film come sono (-fps_mode passthrough): vuole la versione'
                      ' 5.1 o piu\' recente')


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
    alla volta: tutti insieme sarebbero centinaia di megabyte."""
    size = width * height * 3
    measured = []
    with subprocess.Popen(['ffmpeg', '-nostdin', '-v', 'quiet', '-i', f'file:{path}', *FRAMES],
                          stdout=subprocess.PIPE) as pipe:
        while len(data := pipe.stdout.read(size)) == size:
            measured.append(take(np.frombuffer(data, np.uint8).reshape(height, width, 3)))
    if pipe.returncode or data or not measured:
        raise Failure(f"{what} '{path}' non si legge fino in fondo")
    return measured


def near(scene, sides, reach):
    """I due bordi della vernice stanno entro reach pixel da quei due."""
    return None not in (scene.left, sides[0]) and abs(scene.left - sides[0]) <= reach \
        and abs(scene.right - sides[1]) <= reach


def from_behind(scene, reference):
    """Si vede almeno la meta' delle luci del riferimento, cioe' la schiena della tuta o del telaio."""
    return 2 * scene.lights >= reference.lights


def intact(scene, pixels):
    """La vernice e' almeno 95 centesimi di quei pixel: alla tuta non manca un pezzo."""
    return 20 * scene.magenta >= 19 * pixels


def ajar(scene, closed, wide):
    """I bordi e la vernice di una tuta aperta, poco o tanto: ciascun bordo sta fra quello di com'e' chiusa e quello di
    com'e' tutta aperta, e sono in fuori di altrettanto, entro SIDE pixel; la vernice e' quella di una larga cosi'."""
    left, right = closed.left - scene.left, scene.right - closed.right
    full = (closed.left - wide.left, wide.right - closed.right)
    share = min(max((left + right) / max(sum(full), 1), 0), 1)
    return -SIDE <= left <= full[0] + SIDE and -SIDE <= right <= full[1] + SIDE and abs(left - right) <= SIDE \
        and intact(scene, closed.magenta + share * (wide.magenta - closed.magenta))


def may_open(found):
    """A questo punto del film la tuta si puo' aprire: si e' gia' vista chiusa, e non si e' ancora aperta e richiusa."""
    start = found.index('apre') if 'apre' in found else len(found)
    return 'dopo' in found and 'dopo' not in found[start:]


def classes(measured, when, reference, centre, wide=None, alone=None):
    """La classe di ogni fotogramma di un ingresso, con wide la tuta tutta aperta, o di un'uscita, con alone i due bordi
    del telaio rimasto solo."""
    first = (measured[0].left, measured[0].right)
    found = []
    for at, scene in zip(when, measured):
        lamps = from_behind(scene, reference)
        straight = lamps and abs(scene.centre - reference.centre) <= centre
        if alone is None:
            before = near(scene, first, STILL) and not lamps
            after = near(scene, (reference.left, reference.right), SIDE) and straight \
                and intact(scene, reference.magenta)
        else:
            before = near(scene, first, SIDE)
            after = near(scene, alone, STILL) and straight
        if 4 * scene.magenta < reference.magenta:
            found.append('vuoto')
        elif after:
            found.append('dopo')
        elif before and 'dopo' not in found:
            found.append('prima')
        elif alone is None and straight and may_open(found) and when[-1] - at >= LAST and ajar(scene, reference, wide):
            found.append('apre')
        else:
            found.append('altro')
    return found


def course(measured, when, found, reference):
    """Di quanto si allarga la tuta in un ingresso, quanto dura l'apertura e fino a quando sono aperte le braccia: le
    voci largo, ms e braccia della riga. I due tempi partono dal primo fotogramma con la tuta, che si riconosce dalle
    luci: la schermata di caricamento di chi torna dal Nether puo' essere tutta del colore della vernice."""
    wide = [scene.right - scene.left for scene, kind in zip(measured, found) if kind in ('dopo', 'apre')]
    appeared = next((at for at, scene in zip(when, measured) if from_behind(scene, reference)), None)
    raised = [at - appeared for at, scene in zip(when, measured)
              if appeared is not None and at - appeared >= STEADY and scene.top is not None
              and scene.top <= reference.top - RAISED]
    arms = [at - appeared for at, kind in zip(when, found) if kind == 'apre']
    return max(wide) - min(wide) if wide else 0, raised[-1] if raised else 0, arms[-1] if arms else 0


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


def timed(film, measured):
    """Gli istanti dei fotogrammi misurati di un film, uno per ciascuno."""
    when = instants(film)
    if len(when) != len(measured):
        raise Failure(f"il film '{film}' ha {len(measured)} fotogrammi e {len(when)} istanti")
    return when


def down_and_up(film, how, shown, when):
    """I fotogrammi in cui le mani devono essere giu', quelli in cui devono essere di nuovo su e, in un ingresso, quelli
    in cui il braccio della tuta non si deve ancora vedere; per numero."""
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
        bare, down, up = between(gone, gone + 199), between(gone + 100, gone + 199), between(end, when[-1])[:1]
    else:
        written = [at for at, scene in zip(when, shown) if scene.white >= WRITTEN]
        if not written:
            raise Failure(f"in '{film}' la percentuale non c'e' mai")
        end = written[-1] + 600
        bare, down, up = [], between(written[0] + 100, written[-1]), between(written[-1] + 300, end)
    if not down or when[-1] < end:
        raise Failure(f"'{film}' non arriva a quando le mani devono essere giu', e poi di nuovo su")
    return down, up, bare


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
    when = timed(film, shown)
    down, up, bare = down_and_up(film, how, shown, when)
    write_rows(film, 'fotogramma,ms,braccio,vernice,centro,bianchi,mani',
               ((number, at, *scene, 'giu' if number in down else 'su' if number in up else None)
                for number, (at, scene) in enumerate(zip(when, shown))))
    worst_down, worst_up = max(shown[number].arm for number in down), min(shown[number].arm for number in up)
    paint = f' vernice={max(shown[number].paint for number in bare)}' if bare else ''
    return f'{os.path.splitext(os.path.basename(film))[0]} fotogrammi={len(shown)} prima={shown[0].arm}{paint}' \
           f' giu={worst_down} su={worst_up} riposo={rest}'


def pixels(word, name):
    """Un numero di pixel fra gli argomenti."""
    if not re.fullmatch(r'[0-9]+(\.[0-9]+)?', word):
        raise Failure(f"{name} '{word}': vuole un numero di pixel, per esempio 10")
    return float(word)


def report(words):
    """La riga di un comando; accanto al film scrive il suo .csv."""
    if len(words) == 4 and words[0] == 'mani' and words[3] in ('ingresso', 'percentuale'):
        return hands_report(*words[1:])
    if len(words) == 5 and words[0] == 'ingresso':
        film, shots, alone = words[1], words[2:4], None
        centre = pixels(words[4], '<centro>')
    elif len(words) == 5 and words[0] == 'uscita':
        film, shots, alone = words[1], [], (pixels(words[3], '<sinistra>'), pixels(words[4], '<destra>'))
        centre = pixels(words[2], '<centro>')
    else:
        raise Failure('argomenti sbagliati', usage=True)

    size = size_of(film, 'il film')
    for shot in shots:
        still = size_of(shot, 'il riferimento')
        if still != size:
            raise Failure(f"il riferimento '{shot}' e' {still[0]}x{still[1]}, il film {size[0]}x{size[1]}")
    measured = scenes(film, 'il film', *size)
    # cio' con cui si confronta, per nome: gli scatti della tuta chiusa e aperta, o la fine dell'uscita
    references = [(f"il riferimento '{shot}'", scenes(shot, 'il riferimento', *size)[0]) for shot in shots] \
        or [(f"l'ultimo fotogramma di '{film}'", measured[-1])]
    around = references[0][1].centre
    for called, scene in references:
        if not scene.magenta:
            raise Failure(f'{called} non ha un pixel magenta')
        if not lit(scene, around).lights:
            raise Failure(f'{called} non ha un pixel rosso lampada')
    measured = [lit(scene, around) for scene in measured]
    reference, *opened = (lit(scene, around) for _, scene in references)

    when = timed(film, measured)
    found = classes(measured, when, reference, centre, *opened, alone=alone)
    write_rows(film, 'fotogramma,ms,magenta,sinistra,destra,cima,luci,centro,classe',
               ((number, at, *scene[:5], scene.centre and f'{scene.centre:.1f}', kind)
                for number, (at, scene, kind) in enumerate(zip(when, measured, found))))
    row = f'{os.path.splitext(os.path.basename(film))[0]} fotogrammi={len(found)} ' \
        + ' '.join(f'{many}={found.count(kind)}' for kind, many in CLASSES.items())
    if opened:
        spread, lasted, arms = course(measured, when, found, reference)
        row += f' apre={found.count("apre")} largo={spread} ms={lasted} braccia={arms}'
    return row


# --- prova (--selftest) ------------------------------------------------------------------------------------
# I film sono di 320x180. La tuta, vista da dietro, ha la vernice in due bande, ai lati di una schiena grigia con le
# luci al centro: bordi 100 e 219, 800 pixel di luci con il centro a 159,5. Aprendosi le due bande vanno in fuori e
# l'elmo, una striscia di vernice larga 20 pixel che da chiusa non si vede, esce sopra la riga 60.
WIDTH, HEIGHT = 320, 180
SKY, GREY, PAINT, LAMP = (120, 170, 230), (110, 110, 120), (200, 0, 200), (200, 40, 30)
STRAIGHT = 159.5
# Un'apertura, un tick dopo l'altro: i pixel di ciascun lato in fuori e le righe dell'elmo in su
SIDES = (0, 10, 20, 30, 30, 30, 30, 20, 10, 0, 0, 0, 0)
HELMET = (0, 4, 8, 8, 8, 8, 8, 8, 8, 8, 6, 3, 0)
# Quelli delle mani sono di 960x540, un fotogramma ogni 50 ms: un prato con il braccio, che a riposo ha 4000 pixel.
GRASS, SKIN, TEXT = (90, 130, 50), (190, 140, 110), (252, 252, 252)


def draw(left=100, right=219, centre=STRAIGHT, lights=40, top=60, onto=None, helmet=0):
    """Un fotogramma: la vernice fra i bordi left e right, alta 80 righe da top, le luci larghe 20 pixel attorno a
    centre, su lights righe, e l'elmo che esce di helmet righe. Sopra un altro fotogramma, se onto c'e'."""
    image = np.full((HEIGHT, WIDTH, 3), SKY, np.uint8) if onto is None else onto.copy()
    image[top:top + 80, left:right + 1] = PAINT
    image[top:top + 80, left + 20:right - 19] = GREY
    first = int(centre + 0.5) - 10
    image[top + 20:top + 20 + lights, first:first + 20] = LAMP
    image[top - helmet:top, 150:170] = PAINT
    return image


def spill(box, many, colour):
    """Colora many pixel di un riquadro, dalla riga piu' bassa in su."""
    rows, rest = divmod(many, box.shape[1])
    box[box.shape[0] - rows:] = colour
    if rest:
        box[box.shape[0] - rows - 1, :rest] = colour


def draw_hands(arm=0, ahead=0, text=0, painted=0):
    """Un fotogramma in prima persona: i pixel del braccio, del telaio dipinto al centro, della barra delle azioni, e
    quanti di quelli del braccio sono dipinti."""
    image = np.full((SCREEN[1], SCREEN[0], 3), GRASS, np.uint8)
    for box, many, colour in ((ARM, arm, SKIN), (ARM, painted, PAINT), (AHEAD, ahead, PAINT), (BAR, text, TEXT)):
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

    def but(image, box, many, colour):
        """Lo stesso fotogramma con many pixel di un riquadro di quel colore."""
        image = image.copy()
        spill(image[box], many, colour)
        return image

    empty = np.full((HEIGHT, WIDTH, 3), SKY, np.uint8)
    suit = draw()                                           # la tuta dritta, al posto del telaio: il riferimento
    wide = draw(70, 249, helmet=8)                          # la stessa, tutta aperta: 30 pixel per lato
    front = draw(108, 211, centre=140.5, lights=8)          # il telaio di fronte: poche luci, bordi a 8 pixel dai suoi
    aside = draw(60, 179, centre=119.5)                     # uscendo: la tuta, con la telecamera su chi e' di lato
    beside = draw(160, 279, centre=219.5)                   # e il telaio rimasto solo, di 3200 pixel di vernice
    both = draw(160, 279, centre=219.5, onto=aside)         # il telaio e la tuta fianco a fianco
    # gli anelli di rame delle braccia: 200 pixel del rosso delle luci, 70 colonne piu' in la' del loro centro
    rings = np.s_[:20, 225:235]
    band = np.s_[60:140, 104:116]                           # l'interno di una banda di vernice della tuta
    closed = 'apre=0 largo=0 ms=0 braccia=0'                # in fondo alla riga di un ingresso senza apertura

    with tempfile.TemporaryDirectory(prefix='film.') as folder:
        def path(name):
            return os.path.join(folder, name)

        def run(*words):
            """La riga di un comando, o il suo errore con l'uscita in fondo; i file per nome."""
            try:
                return report([path(word) if '.' in word and not word[0].isdigit() else word for word in words])
            except Failure as failure:
                return f'ERRORE: {failure} (uscita {failure.code})'.replace(folder + os.sep, '')

        def entry(name, want, *parts, centre='10', reference='tuta.png', options=(), moving=closed, rate=60):
            """Un ingresso: i fotogrammi sono coppie (quante volte, quale)."""
            write_film(path('film.mkv'), [image for times, image in parts for _ in range(times)], *options, rate=rate)
            expect(name, f'film {want} {moving}', run('ingresso', 'film.mkv', reference, 'aperta.png', centre))

        def opening(name, counts, moving, ticks, rest=20, left=1, right=1, helmet=1, arms=None):
            """Un ingresso a un fotogramma per tick, cioe' ogni 50 ms: cinque davanti al telaio, la tuta ai tick dati
            della sua apertura, e poi chiusa per altri rest. Una parte con 0 non si muove; arms sono i tick delle sole
            braccia, se non sono quelli dell'elmo."""
            entry(name, f'fotogrammi={5 + len(ticks) + rest} prima=5 {counts}', (5, front),
                  *((1, draw(100 - left * SIDES[side], 219 + right * SIDES[side], helmet=helmet * HELMET[tick]))
                    for tick, side in zip(ticks, arms or ticks)), (rest, suit), moving=moving, rate=20)

        def leaving(name, want, *parts, centre='10', alone=('160', '279')):
            """Un'uscita, scritta come un ingresso; alone sono i bordi del telaio rimasto solo."""
            write_film(path('film.mkv'), [image for times, image in parts for _ in range(times)])
            expect(name, f'film {want}', run('uscita', 'film.mkv', centre, *alone))

        write_shot(path('tuta.png'), suit)
        write_shot(path('aperta.png'), wide)
        write_shot(path('anelli.png'), but(suit, rings, 40, LAMP))

        entry('un ingresso: tutti prima e poi dopo', 'fotogrammi=12 prima=5 dopo=7 vuoti=0 altri=0',
              (5, front), (7, suit))
        entry('un fotogramma vuoto in mezzo', 'fotogrammi=12 prima=5 dopo=6 vuoti=1 altri=0',
              (5, front), (1, empty), (6, suit))
        entry('la tuta storta: gli stessi bordi, le luci 20 pixel piu\' a sinistra',
              'fotogrammi=12 prima=5 dopo=5 vuoti=0 altri=2',
              (5, front), (2, draw(centre=STRAIGHT - 20)), (5, suit))
        entry('il telaio di fronte con i bordi della tuta: lo dicono le luci, meno della meta\'',
              'fotogrammi=9 prima=4 dopo=5 vuoti=0 altri=0', (4, draw(centre=130.5, lights=8)), (5, suit))
        entry('e la tuta storta con i bordi del telaio, che ne ha di piu\'',
              'fotogrammi=6 prima=2 dopo=2 vuoti=0 altri=2',
              (2, draw(centre=130.5, lights=8)), (2, draw(centre=STRAIGHT - 20)), (2, suit))
        entry('la tuta al contrario, che ha le luci del telaio di fronte e altri bordi',
              'fotogrammi=9 prima=4 dopo=4 vuoti=0 altri=1',
              (4, front), (1, draw(90, 229, centre=130.5, lights=8)), (4, suit))
        entry('il telaio che si rivede dopo la tuta', 'fotogrammi=9 prima=3 dopo=4 vuoti=0 altri=2',
              (3, front), (2, suit), (2, front), (2, suit))
        entry('la tuta solo piu\' in alto', 'fotogrammi=6 prima=2 dopo=4 vuoti=0 altri=0',
              (2, front), (1, draw(top=35)), (1, draw(top=48)), (2, suit))
        entry('le braccia che ondeggiano di 10 pixel', 'fotogrammi=6 prima=2 dopo=4 vuoti=0 altri=0',
              (2, front), (1, draw(90, 229)), (1, draw(110, 209)), (2, suit), moving='apre=0 largo=40 ms=0 braccia=0')
        entry('gli anelli delle braccia non spostano il centro delle luci',
              'fotogrammi=6 prima=2 dopo=4 vuoti=0 altri=0',
              (2, front), (2, but(suit, rings, 200, LAMP)), (2, suit))
        entry('nemmeno quello del riferimento', 'fotogrammi=4 prima=2 dopo=2 vuoti=0 altri=0',
              (2, front), (2, suit), centre='3', reference='anelli.png')

        # L'apertura, nei dodici tick dopo il primo fotogramma con la tuta: l'elmo e' ancora su nell'undicesimo
        ticks = list(range(13))
        for name, counts, moving, *how in (
                ('una tuta che si apre e si richiude', 'dopo=27 vuoti=0 altri=0', 'apre=6 largo=60 ms=550 braccia=350',
                 ticks),
                ('che parte aperta: il suo conto e\' quattro tick avanti', 'dopo=25 vuoti=0 altri=4',
                 'apre=0 largo=20 ms=0 braccia=0', ticks[4:]),
                ('che parte aperta e si richiude piano: il tempo si conta da quando compare', 'dopo=27 vuoti=0 altri=6',
                 'apre=0 largo=20 ms=550 braccia=0', [tick * 2 // 3 for tick in range(6, 19)]),
                ('che apre il solo braccio sinistro', 'dopo=27 vuoti=0 altri=6', 'apre=0 largo=10 ms=550 braccia=0',
                 ticks, {'right': 0}),
                ('o il solo destro', 'dopo=27 vuoti=0 altri=6', 'apre=0 largo=10 ms=550 braccia=0', ticks, {'left': 0}),
                ('in diciotto tick invece che in dodici', 'dopo=30 vuoti=0 altri=0',
                 'apre=9 largo=60 ms=850 braccia=550', [tick * 2 // 3 for tick in range(19)]),
                ('che non si richiude', 'dopo=2 vuoti=0 altri=10', 'apre=14 largo=60 ms=1250 braccia=750',
                 ticks[:5] + [5] * 21, {'rest': 0}),
                ('a cui resta su il solo elmo', 'dopo=20 vuoti=0 altri=0', 'apre=6 largo=60 ms=1250 braccia=350',
                 ticks[:10] + [9] * 16, {'rest': 0}),
                ('a cui restano aperte le sole braccia, otto tick in piu\'', 'dopo=27 vuoti=0 altri=0',
                 'apre=14 largo=60 ms=550 braccia=750', ticks + [0] * 8, {'arms': ticks[:5] + [5] * 8 + ticks[5:]}),
                ('che non si apre', 'dopo=33 vuoti=0 altri=0', closed, [0] * 13),
                ('che apre le braccia ma non l\'elmo', 'dopo=27 vuoti=0 altri=0', 'apre=6 largo=60 ms=0 braccia=350',
                 ticks, {'helmet': 0}),
                ('l\'elmo ma non le braccia', 'dopo=33 vuoti=0 altri=0', 'apre=0 largo=0 ms=550 braccia=0', ticks,
                 {'left': 0, 'right': 0}),
                ('che si riapre', 'dopo=34 vuoti=0 altri=6', 'apre=6 largo=60 ms=1200 braccia=350', ticks * 2),
                ('che si richiude per un istante solo', 'dopo=28 vuoti=0 altri=3',
                 'apre=3 largo=60 ms=600 braccia=200', ticks[:5] + [0] + ticks[5:])):
            opening(name, counts, moving, how[0], **dict(*how[1:]))
        # Chi torna dal Nether: mezzo secondo di schermata di caricamento, sulla 1.21.1 tutta del viola del portale, e
        # poi la tuta, chiusa, con la telecamera che per un quarto di secondo sale ancora
        entry('mezzo secondo di schermo magenta prima della tuta: i tempi si contano da lei',
              'fotogrammi=38 prima=0 dopo=25 vuoti=3 altri=10', (3, empty),
              (10, np.full((HEIGHT, WIDTH, 3), PAINT, np.uint8)), (5, draw(top=50)), (20, suit), rate=20)

        leaving('un\'uscita: la tuta, poi il telaio', 'fotogrammi=12 prima=6 dopo=6 vuoti=0 altri=0',
                (6, aside), (6, beside))
        leaving('un\'uscita con telaio e tuta fianco a fianco', 'fotogrammi=12 prima=5 dopo=5 vuoti=0 altri=2',
                (5, aside), (2, both), (5, beside))
        leaving('e tutti e due fino in fondo', 'fotogrammi=9 prima=5 dopo=0 vuoti=0 altri=4', (5, aside), (4, both))
        leaving('la tuta che si rivede dopo il telaio', 'fotogrammi=9 prima=3 dopo=4 vuoti=0 altri=2',
                (3, aside), (2, beside), (2, aside), (2, beside))
        leaving('un\'uscita non si apre: il telaio con i lati in fuori e\' altro',
                'fotogrammi=45 prima=2 dopo=42 vuoti=0 altri=1',
                (2, aside), (2, beside), (1, draw(145, 294, centre=219.5)), (40, beside))
        leaving('le luci della tuta che esce non contano', 'fotogrammi=6 prima=4 dopo=2 vuoti=0 altri=0',
                (2, aside), (2, draw(60, 179, centre=139.5)), (2, beside))
        leaving('gli anelli delle braccia del telaio non contano', 'fotogrammi=6 prima=2 dopo=4 vuoti=0 altri=0',
                (2, aside), (2, but(beside, np.s_[:20, 285:295], 200, LAMP)), (2, beside))
        leaving('la vernice del telaio puo\' essere meno: la telecamera scende',
                'fotogrammi=6 prima=2 dopo=4 vuoti=0 altri=0',
                (2, aside), (2, but(beside, np.s_[60:140, 164:176], 900, SKY)), (2, beside))
        leaving('una scena che non cambia mai e\' tutta dopo', 'fotogrammi=4 prima=0 dopo=4 vuoti=0 altri=0',
                (4, beside))
        leaving('che finisce con il telaio fuori dal suo posto', 'fotogrammi=4 prima=2 dopo=0 vuoti=0 altri=2',
                (2, aside), (2, beside), alone=('140', '259'))

        # I limiti, ciascuno dai due lati. Il film ha tre fotogrammi: la scena di prima, quella da provare, che vale
        # come la prima, come l'ultima o come nessuna delle due, e la scena di dopo
        as_first, as_last, neither = (f'fotogrammi=3 prima={before} dopo={after} vuoti=0 altri={other}'
                                      for before, after, other in ((2, 1, 0), (1, 2, 0), (1, 1, 1)))
        far = draw(20, 299, centre=130.5, lights=8)  # un telaio con i bordi lontani da quelli della tuta
        for name, image, want, *wider in (
                ('il bordo sinistro della tuta a 14 pixel', draw(86, 219), as_last, 14),
                ('il bordo sinistro della tuta a 15', draw(115, 219), neither),
                ('il bordo destro della tuta a 14 pixel', draw(100, 205), as_last, 14),
                ('il bordo destro della tuta a 15', draw(100, 234), neither),
                ('il centro delle luci a 10 pixel', draw(centre=STRAIGHT + 10), as_last),
                ('il centro delle luci a 11', draw(centre=STRAIGHT - 11), neither),
                ('meta\' delle luci', draw(lights=20), as_last),
                ('meno della meta\' delle luci, con i bordi della tuta', draw(lights=19), neither),
                ('novantacinque centesimi della vernice', but(suit, band, 160, SKY), as_last),
                ('meno di novantacinque, per un pixel', but(suit, band, 161, SKY), neither)):
            entry(name, want, (1, far), (1, image), (1, suit), moving=f'apre=0 largo={sum(wider)} ms=0 braccia=0')
        # Lo stesso per l'apertura, in un film in cui la tuta c'e' gia' e poi sta chiusa per piu' di mezzo secondo. Di
        # vernice la tuta aperta ne ha 3360 pixel, 3280 a meta'
        edge, half = np.s_[60:140, 74:84], np.s_[60:140, 90:100]  # l'interno della banda sinistra, aperta e a meta'
        for name, image, wider in (
                ('il bordo sinistro della tuta aperta 14 pixel piu\' in la\'', draw(56, 249), 74),
                ('il bordo sinistro della tuta aperta 15 pixel piu\' in la\'', draw(55, 250), None),
                ('il bordo destro della tuta aperta 14 pixel piu\' in la\'', draw(70, 263), 74),
                ('il bordo destro della tuta aperta 15 pixel piu\' in la\'', draw(69, 264), None),
                ('un lato in fuori 14 pixel piu\' dell\'altro', draw(70, 235), 46),
                ('un lato in fuori 15 pixel piu\' dell\'altro', draw(70, 234), None),
                ('tutti e due i lati in dentro di 15 pixel', draw(115, 204), None),
                ('la tuta aperta con novantacinque centesimi della vernice', but(wide, edge, 168, SKY), 60),
                ('e con meno, per un pixel', but(wide, edge, 169, SKY), None),
                ('mezza aperta, con novantacinque centesimi', but(draw(85, 234), half, 84, SKY), 30),
                ('e con meno, per un pixel', but(draw(85, 234), half, 85, SKY), None),
                ('aperta ma storta', draw(70, 249, centre=STRAIGHT - 11, helmet=8), None),
                ('aperta con meno della meta\' delle luci', draw(70, 249, lights=19, helmet=8), None)):
            good = wider is not None
            entry(name, f'fotogrammi=43 prima=1 dopo=41 vuoti=0 altri={1 - good}', (1, far), (1, suit), (1, image),
                  (40, suit), moving=f'apre={int(good)} largo={wider or 0} ms=0 braccia={16 * good}')
        entry('aperta mezzo secondo prima della fine', 'fotogrammi=33 prima=1 dopo=31 vuoti=0 altri=0', (1, far),
              (1, suit), (1, wide), (30, suit), moving='apre=1 largo=60 ms=0 braccia=16')
        entry('e un fotogramma dopo', 'fotogrammi=32 prima=1 dopo=30 vuoti=0 altri=1', (1, far), (1, suit), (1, wide),
              (29, suit))
        # E per la cima, un fotogramma ogni 50 ms: si legge da 450 dopo il primo con la tuta
        for name, before, rows, ms in (('l\'elmo su di 2 righe', 9, 2, 450), ('l\'elmo su di una riga', 9, 1, 0),
                                       ('l\'elmo su prima di 450 ms', 8, 8, 0)):
            entry(name, f'fotogrammi={before + 7} prima=1 dopo={before + 6} vuoti=0 altri=0', (1, far), (before, suit),
                  (1, draw(helmet=rows)), (5, suit), moving=f'apre=0 largo=0 ms={ms} braccia=0', rate=20)
        for name, centre, want in (('con <centro> 5, a 5 pixel', STRAIGHT - 5, as_last),
                                   ('con <centro> 5, a 6', STRAIGHT - 6, neither)):
            entry(name, want, (1, far), (1, draw(centre=centre)), (1, suit), centre='5')
        for name, sides, want in (('il bordo sinistro del telaio di fronte a 2 pixel', (106, 211), as_first),
                                  ('il bordo sinistro del telaio di fronte a 3', (111, 211), neither),
                                  ('il bordo destro del telaio di fronte a 2 pixel', (108, 213), as_first),
                                  ('il bordo destro del telaio di fronte a 3', (108, 208), neither)):
            entry(name, want, (1, front), (1, draw(*sides, centre=140.5, lights=8)), (1, suit))
        for name, sides, want in (('uscendo, il bordo sinistro della tuta a 14 pixel', (74, 179), as_first),
                                  ('uscendo, il bordo sinistro della tuta a 15', (45, 179), neither),
                                  ('uscendo, il bordo destro della tuta a 14 pixel', (60, 165), as_first),
                                  ('uscendo, il bordo destro della tuta a 15', (60, 194), neither)):
            leaving(name, want, (1, aside), (1, draw(*sides, centre=119.5)), (1, beside))
        for name, left, right, centre, lights, want in (
                ('il bordo sinistro del telaio solo a 2 pixel', 162, 279, 219.5, 40, as_last),
                ('il bordo sinistro del telaio solo a 3', 157, 279, 219.5, 40, neither),
                ('il bordo destro del telaio solo a 2 pixel', 160, 277, 219.5, 40, as_last),
                ('il bordo destro del telaio solo a 3', 160, 282, 219.5, 40, neither),
                ('il centro delle luci del telaio solo a 10 pixel', 160, 279, 209.5, 40, as_last),
                ('il centro delle luci del telaio solo a 11', 160, 279, 230.5, 40, neither),
                ('meta\' delle luci del telaio solo', 160, 279, 219.5, 20, as_last),
                ('meno della meta\' delle luci del telaio solo', 160, 279, 219.5, 19, neither)):
            leaving(name, want, (1, aside), (1, draw(left, right, centre, lights)), (1, beside))
        # la tuta ha 3200 pixel magenta: un quarto sono 800, qui dieci righe di 80, ai suoi bordi
        thin = empty.copy()
        thin[70:80, 100:140] = thin[70:80, 180:220] = PAINT
        entry('un quarto del magenta non e\' vuoto', 'fotogrammi=3 prima=1 dopo=1 vuoti=0 altri=1',
              (1, far), (1, thin), (1, suit))
        entry('un pixel in meno si\'', 'fotogrammi=3 prima=1 dopo=1 vuoti=1 altri=0',
              (1, far), (1, but(thin, np.s_[70:80, 100:140], 1, SKY)), (1, suit))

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
        run('uscita', 'macchie.mkv', '10', '20', '89')
        with open(path('macchie.csv'), encoding='ascii') if os.path.exists(path('macchie.csv')) \
                else open(os.devnull, encoding='ascii') as rows:
            expect('le regole dei due colori', ['fotogramma,ms,magenta,sinistra,destra,cima,luci,centro,classe',
                                                '0,0,200,20,89,20,150,161.2,dopo'], rows.read().splitlines())

        # Il file .csv di un ingresso con una riga di ogni classe, in un film di due fotogrammi al secondo. Delle luci
        # contano le colonne da 100 a 219, entro 60 dal centro del riferimento, 159,5: la tuta storta ne ha anche un
        # pixel nella 99, due nella 100, quattro nella 219 e otto nella 220
        crooked = draw(centre=STRAIGHT - 20)
        for column, many in ((99, 1), (100, 2), (219, 4), (220, 8)):
            crooked[:many, column] = LAMP
        write_film(path('film.mkv'), [front, empty, crooked, suit, wide, suit], rate=2)
        run('ingresso', 'film.mkv', 'tuta.png', 'aperta.png', '10')
        with open(path('film.csv'), encoding='ascii') if os.path.exists(path('film.csv')) \
                else open(os.devnull, encoding='ascii') as rows:
            expect('il file .csv', ['fotogramma,ms,magenta,sinistra,destra,cima,luci,centro,classe',
                                    '0,0,3200,108,211,60,160,140.5,prima', '1,500,0,,,,0,,vuoto',
                                    '2,1000,3200,100,219,60,806,139.8,altro', '3,1500,3200,100,219,60,800,159.5,dopo',
                                    '4,2000,3360,70,249,52,800,159.5,apre', '5,2500,3200,100,219,60,800,159.5,dopo'],
                   rows.read().splitlines())

        def hands(name, how, want, arms, *options):
            """Un film delle mani: di ogni fotogramma i pixel del braccio, o tutto cio' che vuole draw_hands."""
            write_film(path('mani.mkv'), [draw_hands(*(arm if isinstance(arm, tuple) else (arm,))) for arm in arms],
                       *options, rate=20)
            expect(name, want, run('mani', 'mani.mkv', 'riposo.png', how))

        def written(*arms, white=928):
            """I fotogrammi con la percentuale."""
            return [(arm, 0, white) for arm in arms]

        def suited(*arms):
            """I fotogrammi con il braccio della tuta, che e' dipinto; la mano no."""
            return [(arm, 0, 0, arm) for arm in arms]

        write_shot(path('riposo.png'), draw_hands(4000))
        facing = [(1800, 700)] * 2                 # davanti al telaio, con la mano del gioco
        rising = suited(500, 2500, *[4000] * 6)    # il braccio della tuta che sale, da 300 a 650 ms dopo l'ingresso
        for name, how, want, arms in (
                ('un ingresso: scende la mano, sale il braccio della tuta', 'ingresso', 'vernice=0 giu=0 su=4000',
                 (*facing, 1800, 900, 0, 0, 0, 0, *rising)),
                ('il braccio della tuta che compare di colpo', 'ingresso', 'vernice=4000 giu=4000 su=4000',
                 (*facing, *suited(*[4000] * 14))),
                ('che compare di colpo e poi scende', 'ingresso', 'vernice=4000 giu=0 su=4000',
                 (*facing, *suited(4000, 900), 0, 0, 0, 0, *rising)),
                ('la vernice conta dal primo fotogramma senza telaio', 'ingresso', 'vernice=1 giu=0 su=4000',
                 (facing[0], (1800, 700, 0, 2), (1800, 0, 0, 1), 900, 0, 0, 0, 0, *rising)),
                ('fino a 200 ms, esclusi', 'ingresso', 'vernice=3 giu=3 su=4000',
                 (*facing, 1800, 900, 0, *suited(3, 700, 800), *rising)),
                ('un ingresso con le mani che non risalgono', 'ingresso', 'vernice=0 giu=0 su=0',
                 (*facing, 1800, 900, *[0] * 12)),
                ('dall\'ingresso le mani contano da 100 ms', 'ingresso', 'vernice=0 giu=3 su=4000',
                 (*facing, 1800, 900, 3, 0, 0, 0, *rising)),
                ('fino a 200, esclusi', 'ingresso', 'vernice=0 giu=5 su=4000',
                 (*facing, 1800, 900, 0, 5, 700, 800, *rising)),
                ('e poi a 600', 'ingresso', 'vernice=0 giu=0 su=2345', (*facing, 1800, 900, *[0] * 10, 2345, 1000)),
                ('R tenuto: giu\' finche\' c\'e\' la percentuale', 'percentuale', 'giu=0 su=4000',
                 (4000, 4000, *written(2000, 100, 0, 0, 0), 300, 2000, *[4000] * 12)),
                ('le mani che restano giu\' con il tasto', 'percentuale', 'giu=0 su=0',
                 (4000, 4000, *written(2000, 100, 0, 0, 0), *[0] * 14)),
                ('dalla prima percentuale contano da 100 ms', 'percentuale', 'giu=2 su=4000',
                 (4000, 4000, *written(2000, 100, 2, 0, 0), *[4000] * 14)),
                ('fino all\'ultima', 'percentuale', 'giu=6 su=4000',
                 (4000, 4000, *written(2000, 100, 0, 0, 6), *[4000] * 14)),
                ('e poi da 300 dopo', 'percentuale', 'giu=0 su=1234',
                 (4000, 4000, *written(2000, 100, 0, 0, 0), *[0] * 5, 1234, *[4000] * 8)),
                ('fino a 600', 'percentuale', 'giu=0 su=1111',
                 (4000, 4000, *written(2000, 100, 0, 0, 0), *[4000] * 11, 1111, *[0] * 2)),
                ('500 pixel bianchi sono la percentuale', 'percentuale', 'giu=9 su=4000',
                 (4000, 4000, *written(2000, 100, 9, 0, 0, white=500), *[4000] * 14))):
            first = arms[0][0] if isinstance(arms[0], tuple) else arms[0]
            hands(name, how, f'mani fotogrammi={len(arms)} prima={first} {want} riposo=4000', arms)
        hands('contano gli istanti, non i numeri dei fotogrammi: ne mancano due', 'ingresso',
              'mani fotogrammi=14 prima=1800 vernice=0 giu=7 su=4000 riposo=4000',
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
        edges[241, 671:674] = PAINT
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
                   ['fotogramma,ms,braccio,vernice,centro,bianchi,mani', '0,0,0,0,700,0,', '1,50,0,0,700,0,',
                    '2,100,37,3,4,14,',
                    *(f'{n},{50 * n},4000,0,0,0,{"giu" if n in (5, 6) else "su" if n == 15 else ""}'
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
        write_film(path('spenta.mkv'), [aside, draw(160, 279, lights=0)])
        with open(path('rotto.mkv'), 'w', encoding='ascii') as out:
            out.write('non e\' un film')
        place = ('10', '160', '279')
        for name, want, words in (
                ('un film che non c\'e\'', "il film 'manca.mkv' non si legge", ('uscita', 'manca.mkv', *place)),
                ('un film che non e\' un film', "il film 'rotto.mkv' non si legge", ('uscita', 'rotto.mkv', *place)),
                ('un riferimento che non c\'e\'', "il riferimento 'manca.png' non si legge",
                 ('ingresso', 'film.mkv', 'manca.png', 'aperta.png', '10')),
                ('o quello della tuta aperta', "il riferimento 'manca.png' non si legge",
                 ('ingresso', 'film.mkv', 'tuta.png', 'manca.png', '10')),
                ('un riferimento di un\'altra misura', "il riferimento 'piccolo.png' e' 320x90, il film 320x180",
                 ('ingresso', 'film.mkv', 'piccolo.png', 'aperta.png', '10')),
                ('un riferimento senza vernice', "il riferimento 'cielo.png' non ha un pixel magenta",
                 ('ingresso', 'film.mkv', 'cielo.png', 'aperta.png', '10')),
                ('o quello della tuta aperta', "il riferimento 'cielo.png' non ha un pixel magenta",
                 ('ingresso', 'film.mkv', 'tuta.png', 'cielo.png', '10')),
                ('un riferimento senza luci', "il riferimento 'spenta.png' non ha un pixel rosso lampada",
                 ('ingresso', 'film.mkv', 'spenta.png', 'aperta.png', '10')),
                ('un\'uscita che finisce nel vuoto', "l'ultimo fotogramma di 'cielo.mkv' non ha un pixel magenta",
                 ('uscita', 'cielo.mkv', *place)),
                ('un\'uscita che finisce senza luci',
                 "l'ultimo fotogramma di 'spenta.mkv' non ha un pixel rosso lampada", ('uscita', 'spenta.mkv', *place)),
                ('un <centro> che non e\' un numero', "<centro> 'dieci': vuole un numero di pixel, per esempio 10",
                 ('ingresso', 'film.mkv', 'tuta.png', 'aperta.png', 'dieci')),
                ('un bordo che non e\' un numero', "<destra> 'a': vuole un numero di pixel, per esempio 10",
                 ('uscita', 'film.mkv', '10', '160', 'a')),
                ('un ingresso senza riferimento', 'argomenti sbagliati', ('ingresso', 'film.mkv')),
                ('un ingresso senza la tuta aperta', 'argomenti sbagliati', ('ingresso', 'film.mkv', 'tuta.png', '10')),
                ('un\'uscita senza il posto del telaio', 'argomenti sbagliati', ('uscita', 'film.mkv', '10')),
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
               run('uscita', 'occupato.mkv', '10', '100', '219'))

        # I programmi: ffmpeg e ffprobe finti, che chiamano quelli veri; il primo, vecchio, rifiuta -fps_mode
        def shim(name, refuse=''):
            """Un programma finto nella sua cartella, con che cosa rifiuta."""
            shelf = path(f'{name}{len(refuse)}')
            os.makedirs(shelf, exist_ok=True)
            with open(os.path.join(shelf, name), 'w', encoding='ascii') as out:
                out.write(f'#!/bin/sh\n{refuse}exec {shutil.which(name)} "$@"\n')
            os.chmod(out.name, 0o755)
            return shelf

        old = shim('ffmpeg', 'case " $* " in *" -fps_mode "*) exit 1 ;; esac\n')
        install = '(su Debian/Ubuntu: apt-get install -y ffmpeg)'
        for name, shelves, want in (
                ('senza ffmpeg', (shim('ffprobe'),), f'manca il programma ffmpeg {install}'),
                ('senza ffprobe', (shim('ffmpeg'),), f'manca il programma ffprobe {install}'),
                ('un ffmpeg vecchio', (old, shim('ffprobe')),
                 'ffmpeg non sa dare i fotogrammi di un film come sono (-fps_mode passthrough): vuole la versione'
                 ' 5.1 o piu\' recente'),
                ('i programmi che servono', (shim('ffmpeg'), shim('ffprobe')), None)):
            found, usual = None, os.environ['PATH']
            os.environ['PATH'] = os.pathsep.join(shelves)
            try:
                programs()
            except Failure as failure:
                found = str(failure)
            finally:
                os.environ['PATH'] = usual
            expect(name, want, found)

    if failed:
        raise Failure(f'selftest: {failed} casi su {cases} diversi dagli attesi', code=1)
    return 'OK film'


def main():
    try:
        programs()
        if sys.argv[1:] != ['--programmi']:
            print(selftest() if sys.argv[1:] == ['--selftest'] else report(sys.argv[1:]))
    except Failure as failure:
        if failure.usage:
            print(USAGE, file=sys.stderr)
        print(f'ERRORE: {failure}', file=sys.stderr)
        return failure.code
    return 0


if __name__ == '__main__':
    sys.exit(main())
