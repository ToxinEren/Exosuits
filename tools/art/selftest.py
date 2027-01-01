#!/usr/bin/env python3
"""Prove negative dei controlli del generatore: python3 tools/art/selftest.py

Inietta un difetto alla volta in una copia del modello (costruita in memoria: non scrive nulla nel repository) e
pretende che i controlli lo segnalino. Esce con 1 se un difetto passa inosservato. La esegue tools/check_art.sh.

  1. facce complanari con la stessa normale, in tre varianti:
     a. la parte comune e' coperta solo da un pezzo di un altro slot (si vede quando quel pezzo non e' montato);
     b. la parte comune e' coperta solo da una decalcomania (il renderer la nasconde);
     c. una faccia "sepolta" con una striscia scoperta di 0,25 px su un lato lungo un numero dispari di quarti, che
        non deve sparire dall'atlante;
  2. scatola dentro la testa del pilota;
  3. scatola fuori dai limiti;
  4. coordinata fuori dalla griglia dei quarti di pixel;
  5. linea sottile fuori dalla sua scatola;
  6. stato visivo piu' chiaro del precedente;
  7. regione dell'atlante piena;
  8. faccia con la griglia fine diversa dalla sua versione a densita' normale;
  9. un osso di primo livello con i pezzi di due slot;
 10. build.py si ferma su un modello che non passa i controlli: esce con 1 e non scrive nessun file.

Prove della stazione di manutenzione (tools/art/station.py, bench.Bench.check), sulla direzione del mod (officina):
 11. una tasca del fronte aperta verso terra (arriva alla riga del suolo);
 12. una tasca del fronte unita a una tasca del piano, senza aprirsi verso il piano;
 13. station.py si ferma su una stazione che non passa i controlli: esce con 1 e non scrive nessun file;
 14. facce della stazione con un vertice a T (un vertice di una faccia dentro un lato di un'altra): una faccia divisa a
     meta' e' segnalata da bench.t_junctions, e station.py senza la divisione dei rettangoli (le facce di prima) esce
     con 1 senza scrivere nulla.

Prove della schermata, dell'HUD e della vignetta (tools/art/gui.py, gui.check), sulle texture del mod costruite in
memoria:
 15. un disegno fuori dalla sua texture (un posto della mappa che esce dai 512 pixel di station.png);
 16. due disegni sovrapposti (un posto della mappa sopra un altro);
 17. un texel non trasparente fuori dai disegni;
 18. un buco nello sfondo della schermata (un texel trasparente);
 19. un colore della legenda ritoccato in station.png: il bordo di un posto e il riempimento della barra della durata;
 20. un colore della legenda ritoccato in hud.png: un pezzo della sagoma, un riempimento della barra e un avviso;
 21. un texel "magenta" per arm_measure.sh, in ciascuna delle quattro immagini;
 22. la vignetta fuori dalla regola del design: un texel oltre 107 (0,42), il pixel d'angolo sotto 107, un texel non
     trasparente sul lato opposto di un angolo, un riflesso in un angolo in basso;
 23. gui.py si ferma su texture che non passano i controlli: esce con 1 e non scrive nessun file, ne' le texture ne'
     la mappa in JSON;
 24. l'anello bianco della scelta ritoccato su ciascuno dei quattro lati (non solo in alto);
 25. la prima riga piu' chiara di una barra ritoccata: un riempimento della barra della durata in station.png e uno
     della barra dell'energia in hud.png;
 26. la figura dei pezzi non montati ritoccata: l'opacita' del fondo al centro di un pezzo, il colore del contorno;
 27. la vignetta senza i due riflessi in alto;
 28. l'icona del kit di 16x17 invece di 16x16;
 29. un disegno della grandezza sbagliata (un posto 19x20, l'icona spenta della cella 5x7): screen_sheet e hud_sheet
     si fermano con ValueError, che gui.py trasforma in un'uscita 1.

Prove del telaio pesante (tools/art/heavy.py, heavy_design/checks.py): una regola per prova e solo sui cubi che le
servono, senza dipingere, che costa secondi:
 30. le ossa: una con un altro nome, di un altro genitore, con il perno spostato, due scambiate, l'ultima in meno;
 31. i cubi ruotati: un secondo angolo, il perno fuori dal centro; le parole che non esistono: la parte, la zona e il
     materiale di un cubo, la faccia di un dettaglio; e i rifiuti di chi costruisce e di chi dipinge: un ottagono con i
     dettagli su una parte che non ha, un cubo senza volume, con due angoli, ruotato senza perno, con sym a x negativa,
     un dettaglio che non esiste, che non sta sulla sua faccia, scritto male o senza un argomento;
 32. un cubo dritto fuori dai quarti di pixel;
 33. il pilota sollevato di meno e di piu', e un cubo ruotato che gli entra nel braccio solo con uno spigolo;
 34. la testa della tuta che si china di 25 e di 32 gradi: a 20, il massimo nel gioco, il pilota e' ancora libero;
 35. le facce sovrapposte che si vedono (heavy_design/surfaces.py): lastre a filo con altre, anche larghe 0,01, cubi
     ruotati uno nell'altro, un cubo dritto contro uno ruotato, a destra o a sinistra, una sbarra in croce con la sua
     copia specchiata, una piastra in meno che ne scopre due; e le facce che non si disegnano: a un cubo con la copia
     uno messo da un lato solo non ne toglie nessuna, e una decalcomania o un cubo ruotato con una faccia sola restano
     con quella;
 36. la tuta aperta: senza il pavimento dell'abitacolo, la cintura o una fetta della corazza, e senza tappare le due
     aperture che hanno un nome;
 37. il telaio staccato: un cubo, una catena di quattro, un braccio, tutte le rotazioni con il segno opposto, due cubi
     ruotati che non si toccano;
 38. l'atlante: un cubo troppo largo o troppo alto per la fascia del telaio, un rettangolo sopra un altro o fuori dalla
     sua fascia, uno stato dei pezzi in piu';
 39. l'usura: una zona sola che nello stato 2 torna chiara come nello stato 0, su un atlante finto;
 40. heavy.py si ferma su una forma o su una pittura che non passa i controlli: esce con 1, non scrive nessun file, dice
     ogni problema e non dipinge una forma sbagliata; e ogni regola la chiama check() o check_paint(), con i cubi che
     deve guardare.

Le prove che dipendono dal disegno del mod (1a, 1b, 1c, 11, 12, 14, 15-29) verificano prima la loro premessa (che
cosa copre la parte iniettata; per la stazione e per le texture dell'interfaccia, che senza il difetto passino il
controllo): se il disegno cambia e la premessa non vale piu', la prova fallisce dicendolo, invece di passare senza
provare nulla. 1a e 1b verificano la premessa sulla faccia nord e contano solo una segnalazione su quella faccia: la
coppia iniettata e' complanare anche su altre facce, e una segnalazione su un'altra faccia non proverebbe la regola.
Le 30-40 vogliono per ogni difetto il numero esatto di problemi, e zero senza difetto; se nel modello non c'e' piu' il
cubo che cercano per nome, falliscono dicendolo. Senza nessuna prova registrata l'esecuzione fallisce.
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)

import paint  # noqa: E402
from build import build_model  # noqa: E402
from exo import Model  # noqa: E402

CASES = []


class Premise(Exception):
    """La premessa di una prova non vale piu' (il disegno e' cambiato): la prova non proverebbe nulla."""


def case(name):
    """Registra una prova; si eseguono in main(), non all'import."""
    def wrap(fn):
        CASES.append((name, fn))
        return fn
    return wrap


def run(fn):
    try:
        return fn()
    except Premise as e:
        return False, f'premessa non valida: {e}'
    except Exception as e:  # un'eccezione inattesa e' un fallimento della prova, non del controllo
        return False, f'eccezione inattesa: {type(e).__name__}: {e}'


def common_cells(m, a, b, face):
    """Centri delle celle da un quarto di pixel della parte comune delle facce `face` di a e b, appena fuori dal
    piano."""
    from exo import face_frame
    n = face_frame(face, a.lo, a.hi)[5]
    plane = [k for k in range(3) if not n[k]]
    return [p for p in m._cell_centres(a, face, 0.01) if all(b.lo[k] < p[k] < b.hi[k] for k in plane)]


def old_rule_cover(m, a, b, face, kind):
    """Premessa delle prove 1a/1b: con la regola di prima (qualunque scatola visibile insieme ad a e b copre) la parte
    comune sarebbe tutta coperta, e solo da scatole che la regola nuova non conta, di cui almeno una del tipo `kind`
    ('slot': pezzo di un altro slot, 'decal': decalcomania). Altrimenti solleva Premise."""
    cells = common_cells(m, a, b, face)
    if not cells:
        raise Premise(f'{a.name} e {b.name} non hanno una parte comune sulla faccia {face}')
    covers = set()
    for p in cells:
        cs = [c for c in m.boxes if c is not a and c is not b and m._together(c, a) and m._together(c, b)
              and m._inside(p, c.lo, c.hi)]
        if not cs:
            raise Premise(f'la cella {p} non e\' coperta da nulla: la prova non distingue le due regole')
        if any(m._always_with(c, a, b) for c in cs):
            raise Premise(f'la cella {p} e\' coperta da una scatola sempre presente: la prova non distingue le due '
                          f'regole')
        covers.update(cs)
    want = {'slot': lambda c: c.bone.state is not None, 'decal': lambda c: c.bone.region == 'decal'}[kind]
    if not any(want(c) for c in covers):
        raise Premise(f'nessuna delle scatole che coprono la parte comune e\' del tipo atteso ({kind}): '
                      f'{sorted(c.name for c in covers)}')
    return sorted(c.name for c in covers)


def real_model():
    """Il modello del mod, impacchettato (una copia nuova a ogni prova)."""
    return build_model()


def tiny_model(fine=True):
    """Modello minimo per le prove del pittore: un pezzo (elmo) con una piastra colorabile e una con linee sottili."""
    m = Model('selftest', fine=fine)
    m.bone('frameHead', 'armorHead', 'frame')
    m.box('frameHead', 'post', (-6, 30, -6), (-5, 31, -5), 'steel')
    m.piece_bones('Helmet', 'armorHead')
    from exo import piece
    m.box(piece('Helmet', 'p1'), 'plate', (-6, 26, -8), (-3, 29, -7.5), 'paint')
    m.box(piece('Helmet', 'p1'), 'slats', (3, 26, -8), (5, 27.5, -7.5), 'paint',
          lines=[('h', y, 3.25, 4.75) for y in (26.5, 27)])
    return m


@case('1a. striscia complanare coperta solo da un pezzo di un altro slot')
def coplanar_other_slot():
    m = real_model()
    # due scatole del telaio con le facce davanti (z 4.75) e dietro (z 5) complanari, sovrapposte in x -1..0: la parte
    # comune sta dentro la piastra della schiena del torso (back_plate), che col torso smontato non c'e'
    m.box('frameBody', 'selftest_a', (-2, 18, 4.75), (0, 20, 5), 'gun')
    m.box('frameBody', 'selftest_b', (-1, 18, 4.75), (1, 20, 5), 'gun')
    m.pack()
    a, b = (next(x for x in m.boxes if x.name == n) for n in ('selftest_a', 'selftest_b'))
    covers = old_rule_cover(m, a, b, 'north', 'slot')
    hits = [p for p in m.check() if 'selftest_a' in p and 'selftest_b' in p and '(north,' in p]
    return bool(hits), (hits[0] + f' (coperta solo da {", ".join(covers)})') if hits else 'nessuna segnalazione'


@case('1b. striscia complanare coperta solo da una decalcomania')
def coplanar_decal():
    m = real_model()
    # facce davanti (z -8) complanari, parte comune x -2.5..-2 dentro la decalcomania del torso (nascosta nel gioco);
    # le facce dietro stanno su piani diversi
    m.box('frameBody', 'selftest_d', (-3, 19, -8), (-2, 20, -7.75), 'gun')
    m.box('frameBody', 'selftest_e', (-2.5, 19, -8), (-1.5, 20, -7.5), 'gun')
    m.pack()
    a, b = (next(x for x in m.boxes if x.name == n) for n in ('selftest_d', 'selftest_e'))
    covers = old_rule_cover(m, a, b, 'north', 'decal')
    hits = [p + f' (coperta solo da {", ".join(covers)})' for p in m.check()
            if 'selftest_d' in p and 'selftest_e' in p and '(north,' in p]
    return bool(hits), hits[0] if hits else 'nessuna segnalazione'


@case('1c. faccia "sepolta" con una striscia scoperta di 0,25 px (lato di 0,75 px)')
def buried_odd_strip():
    m = real_model()
    # la faccia dietro (z 1) di X e' larga 0,75 px; C1 e C2 dello stesso osso la coprono tranne x 10,25..10,5
    m.box('frameBody', 'selftest_x', (10, 1, 0), (10.75, 2, 1), 'gun')
    m.box('frameBody', 'selftest_c1', (10, 1, 1), (10.25, 2, 1.5), 'gun')
    m.box('frameBody', 'selftest_c2', (10.5, 1, 1), (10.75, 2, 1.5), 'gun')
    m.pack()
    x = next(b for b in m.boxes if b.name == 'selftest_x')
    # premessa: i centri dei texel (la regola di prima) cadono tutti su parti coperte, una cella da un quarto no
    others = [c for c in m.boxes if c is not x and c.bone is x.bone]
    covered = lambda p: any(m._inside(p, c.lo, c.hi) for c in others)  # noqa: E731
    texel_centres = [(10 + (i + 0.5) * 0.375, 1.5, 1.01) for i in range(2)]
    if not all(covered(p) for p in texel_centres):
        raise Premise('un centro di texel della faccia e\' scoperto: anche la regola di prima la esporterebbe')
    if all(covered(p) for p in m._cell_centres(x, 'south', 0.01)):
        raise Premise('nessuna cella della faccia e\' scoperta: la faccia e\' davvero sepolta')
    ok = 'south' in x.faces
    return ok, 'faccia esportata' if ok else 'la faccia con la striscia scoperta non e\' nell\'atlante (buco)'


@case('2. scatola dentro la testa del pilota')
def inside_pilot_head():
    m = real_model()
    m.box('frameHead', 'selftest_head', (-0.5, 26, -0.5), (0.5, 27, 0.5), 'gun')
    m.pack()
    hits = [p for p in m.check() if 'selftest_head' in p and 'pilota' in p]
    return bool(hits), hits[0] if hits else 'nessuna segnalazione'


@case('3. scatola fuori dai limiti')
def out_of_bounds():
    m = real_model()
    m.box('frameBody', 'selftest_far', (20, 10, 0), (21, 11, 1), 'gun')
    m.pack()
    hits = [p for p in m.check() if 'selftest_far' in p and 'ingombro' in p]
    return bool(hits), hits[0] if hits else 'nessuna segnalazione'


@case('4. coordinata fuori dalla griglia dei quarti di pixel')
def off_grid():
    m = real_model()
    try:
        m.box('frameBody', 'selftest_grid', (0, 10, 0), (1.1, 11, 1), 'gun')
    except ValueError as e:
        return True, str(e)
    return False, 'accettata'


@case('5. linea sottile fuori dalla sua scatola')
def line_outside_box():
    m = tiny_model()
    from exo import piece
    m.box(piece('Helmet', 'p2'), 'bad_slats', (3, 28, -8), (5, 29, -7.5), 'paint', lines=[('h', 30, 3.25, 4.75)])
    m.pack()
    b = next(b for b in m.boxes if b.name == 'bad_slats_s0')
    try:
        paint.fine_lines(b, 'north', b.faces['north'])
    except ValueError as e:
        return True, str(e)
    return False, 'accettata'


@case('6. stato visivo piu\' chiaro del precedente')
def lighter_state():
    m = tiny_model()
    m.pack()
    saved = dict(paint.WEAR)
    try:
        grime = list(paint.WEAR['grime'])
        grime[3] = 1.6          # lo stato 3 diventa piu' chiaro del 2
        paint.WEAR['grime'] = tuple(grime)
        atlas, _ = paint.paint_model(m)
    finally:
        paint.WEAR.clear()
        paint.WEAR.update(saved)
    hits = paint.check_wear(m, atlas)
    return bool(hits), hits[0] if hits else 'nessuna segnalazione'


@case('7. regione dell\'atlante piena')
def region_full():
    m = real_model()
    for k in range(40):
        m.box('pieceHelmet_s0_p1', f'selftest_big_{k}', (-12, 0, -8), (12, 30, -7), 'paint')
    try:
        m.pack()
    except ValueError as e:
        return 'piena' in str(e), str(e)
    return False, 'impacchettato senza errori'


@case('8. faccia fine diversa dalla sua versione a densita\' normale')
def fine_differs():
    m = tiny_model()
    m.pack()
    ref = tiny_model(fine=False)
    ref.pack()
    # controllo: senza il difetto il modello fine e' pulito
    clean = paint.check_fine(m, *paint.paint_model(m), ref)
    if clean:
        raise Premise(f'il modello fine senza difetti non e\' pulito: {clean[0]}')
    b = next(b for b in m.boxes if b.name == 'slats_s0')
    b.seed ^= 1                 # la faccia fine si dipinge con un altro seme: non e' piu' quella normale ingrandita
    atlas, glow = paint.paint_model(m)
    hits = paint.check_fine(m, atlas, glow, ref)
    return bool(hits), hits[0] if hits else 'nessuna segnalazione'


@case('9. un osso di primo livello con i pezzi di due slot')
def two_slots_one_bone():
    m = Model('selftest')
    m.piece_bones('Helmet', 'armorHead')
    try:
        m.piece_bones('Torso', 'armorHead')
    except ValueError as e:
        return True, str(e)
    return False, 'accettato'


@case('10. build.py si ferma su un modello che non passa i controlli')
def build_stops():
    import tempfile
    import build
    saved_build, saved_argv = build.build_model, sys.argv

    def broken(designs=None, fine=True):
        m = saved_build(designs, fine)
        m.box('frameBody', 'selftest_far', (20, 10, 0), (21, 11, 1), 'gun')
        m.pack()
        return m

    import contextlib
    import io
    with tempfile.TemporaryDirectory() as out:
        build.build_model = broken
        sys.argv = ['build.py', '--out', out]
        try:
            with contextlib.redirect_stderr(io.StringIO()), contextlib.redirect_stdout(io.StringIO()):
                build.main()
        except SystemExit as e:
            code = e.code
        else:
            code = 0
        finally:
            build.build_model, sys.argv = saved_build, saved_argv
        written = [os.path.join(d, f) for d, _, fs in os.walk(out) for f in fs]
    if code != 1:
        return False, f'build.py e\' uscito con {code} invece di 1'
    if written:
        return False, f'build.py ha scritto {written} nonostante il difetto'
    return True, 'uscita 1, nessun file scritto'


STATION_DIRECTION = 'officina'      # la direzione nel mod (tools/check_art.sh)


def station_bench(extra=None):
    """La stazione del mod come banco (bench.Bench), con il difetto `extra(bench)` aggiunto dopo il disegno. Premessa:
    senza il difetto il banco passa bench.Bench.check."""
    from bench import Bench
    from station_designs import load
    design = load(STATION_DIRECTION)
    clean = Bench()
    design.build(clean)
    problems = clean.check()
    if problems:
        raise Premise(f'la stazione {STATION_DIRECTION} senza difetti non passa il controllo: {problems[0]}')
    b = Bench()
    design.build(b)
    if extra:
        extra(b)
    return b


def ground_pocket(b):
    # colonne 20-23 della tela del fronte (la meta' laterale), righe 10-15: l'ultima riga e' quella del suolo (y 0)
    b.cut('front', (20, 10, 24, 16), 2)


@case('11. tasca della stazione aperta verso terra')
def station_ground_pocket():
    hits = [p for p in station_bench(ground_pocket).check() if 'tasca di front aperta verso bottom' in p]
    return bool(hits), hits[0] if hits else 'nessuna segnalazione'


@case('12. tasche della stazione unite fra due facce')
def station_joined_pockets():
    def joined(b):
        # sul piano, colonne 4-7 e righe 13-14 (z 2 e 1), profonda 1 (y 15); sul fronte, le stesse colonne e la riga 1
        # (y 14), profonda 2 (z 0 e 1): le due tasche si toccano in z 1, e nessuna arriva al piano dell'altra faccia
        b.cut('top', (4, 13, 8, 15), 1)
        b.cut('front', (4, 1, 8, 2), 2)
    problems = station_bench(joined).check()
    opened = [p for p in problems if 'aperta' in p]
    if opened:
        raise Premise(f'il difetto iniettato apre anche una tasca: {opened[0]}')
    hits = [p for p in problems if 'unite' in p and 'front' in p and 'top' in p]
    return bool(hits), hits[0] if hits else 'nessuna segnalazione'


@case('13. station.py si ferma su una stazione che non passa i controlli')
def station_stops():
    import contextlib
    import io
    import tempfile
    import types
    import station
    real = station.load(STATION_DIRECTION)

    def broken_build(b):
        real.build(b)
        ground_pocket(b)

    broken = types.SimpleNamespace(build=broken_build, icon=real.icon)
    saved_load, saved_argv = station.load, sys.argv
    with tempfile.TemporaryDirectory() as out:
        station.load = lambda name: broken
        sys.argv = ['station.py', '--direction', STATION_DIRECTION, '--out', out]
        try:
            with contextlib.redirect_stderr(io.StringIO()), contextlib.redirect_stdout(io.StringIO()):
                station.main()
        except SystemExit as e:
            code = e.code
        else:
            code = 0
        finally:
            station.load, sys.argv = saved_load, saved_argv
        written = [os.path.join(d, f) for d, _, fs in os.walk(out) for f in fs]
    if code != 1:
        return False, f'station.py e\' uscito con {code} invece di 1'
    if written:
        return False, f'station.py ha scritto {written} nonostante il difetto'
    return True, 'uscita 1, nessun file scritto'


@case('14. facce della stazione con un vertice a T: il controllo le trova e station.py le rifiuta')
def station_t_junction():
    import contextlib
    import io
    import tempfile
    import bench
    import station
    models = station_bench().models()
    if bench.t_junctions(models):
        raise Premise(f'i modelli della stazione {STATION_DIRECTION} hanno gia\' un vertice a T')
    # difetto 1: la prima faccia lunga almeno 2 lungo un asse, divisa in due a meta': i due vertici nuovi stanno dentro
    # i lati delle facce accanto (in modelli senza vertici a T quei lati coincidono con i suoi)
    for half in ('main', 'side'):
        for n, e in enumerate(models[half]['elements']):
            k = next((k for k in range(3) if e['to'][k] - e['from'][k] >= 2), None)
            if k is not None:
                break
        else:
            continue
        break
    else:
        raise Premise('nessuna faccia lunga almeno 2')
    mid = (e['from'][k] + e['to'][k]) // 2
    first, second = dict(e, to=list(e['to'])), dict(e, **{'from': list(e['from'])})
    first['to'][k] = second['from'][k] = mid
    models[half]['elements'][n:n + 1] = [first, second]
    hits = bench.t_junctions(models)
    if not hits:
        return False, f'nessuna segnalazione per la faccia {e["from"]} {e["to"]} di station_{half} divisa a meta\''
    # difetto 2: station.py senza la divisione dei rettangoli (le facce com'erano prima, con i vertici a T che nel gioco
    # lasciavano vedere il cielo): deve uscire con 1 senza scrivere nulla
    saved_conform, saved_argv = bench._conform, sys.argv
    bench._conform = lambda rects: rects
    try:
        if not bench.t_junctions(station_bench().models()):
            raise Premise('senza la divisione i rettangoli non hanno vertici a T: la prova non distingue nulla')
        with tempfile.TemporaryDirectory() as out:
            sys.argv = ['station.py', '--direction', STATION_DIRECTION, '--out', out]
            try:
                with contextlib.redirect_stderr(io.StringIO()), contextlib.redirect_stdout(io.StringIO()):
                    station.main()
            except SystemExit as exc:
                code = exc.code
            else:
                code = 0
            written = [os.path.join(d, f) for d, _, fs in os.walk(out) for f in fs]
    finally:
        bench._conform, sys.argv = saved_conform, saved_argv
    if code != 1:
        return False, f'station.py senza la divisione e\' uscito con {code} invece di 1'
    if written:
        return False, f'station.py ha scritto {written} nonostante i vertici a T'
    return True, f'{hits[0]}; station.py senza la divisione: uscita 1, nessun file scritto'



# --- schermata, HUD e vignetta (tools/art/gui.py) ---------------------------------------------------------------------
def gui_textures():
    """Le texture dell'interfaccia del mod costruite in memoria (gui.build), copie da guastare. Premessa: senza difetti
    passano gui.check."""
    import gui
    out = gui.build()
    problems = gui.check(out)
    if problems:
        raise Premise(f'le texture dell\'interfaccia senza difetti non passano il controllo: {problems[0]}')
    return {k: v.copy() for k, v in out.items()}


def gui_hits(out, words):
    """Le segnalazioni di gui.check che contengono tutte le parole date."""
    import gui
    return [p for p in gui.check(out) if all(w in p for w in words)]


def atlas_hits(atlas, words):
    """Le segnalazioni del controllo dei posti di station.png con la mappa data, che contengono le parole date."""
    import gui
    import gui_layout
    problems = []
    gui.check_atlas('station.png', gui_textures()['schermata'], atlas, gui_layout.STATION_TEX, problems)
    return [p for p in problems if all(w in p for w in words)]


def first_transparent(img, used_by):
    """Un texel trasparente fuori da ogni disegno della mappa, per iniettarci un texel pieno."""
    import numpy as np
    used = np.zeros(img.shape[:2], bool)
    for u, v, w, h in used_by.values():
        used[v:v + h, u:u + w] = True
    ys, xs = np.nonzero(~used & (img[..., 3] == 0))
    if not len(ys):
        raise Premise('nessun texel libero nella texture')
    return int(ys[0]), int(xs[0])


@case('15. un disegno dell\'interfaccia fuori dalla sua texture')
def gui_outside():
    import gui_layout
    atlas = dict(gui_layout.STATION_ATLAS)
    u, v, w, h = atlas['tutti.normale']
    atlas['tutti.normale'] = (512 - w + 4, v, w, h)
    hits = atlas_hits(atlas, ('tutti.normale', 'fuori dalla texture'))
    return bool(hits), hits[0] if hits else 'nessuna segnalazione'


@case('16. due disegni dell\'interfaccia sovrapposti')
def gui_overlap():
    import gui_layout
    atlas = dict(gui_layout.STATION_ATLAS)
    u, v, _, _ = atlas['tutti.normale']
    w, h = atlas['scelta'][2:]
    atlas['scelta'] = (u + 2, v + 2, w, h)
    if atlas_hits(dict(gui_layout.STATION_ATLAS), ()):
        raise Premise('la mappa del mod ha gia\' una segnalazione')
    hits = atlas_hits(atlas, ('scelta', 'si sovrappone'))
    return bool(hits), hits[0] if hits else 'nessuna segnalazione'


@case('17. un texel non trasparente fuori dai disegni')
def gui_stray_texel():
    import gui_layout
    out = gui_textures()
    y, x = first_transparent(out['hud'], gui_layout.HUD_ATLAS)
    out['hud'][y, x] = (40, 40, 40, 255)
    hits = gui_hits(out, ('hud.png', 'fuori dai disegni'))
    return bool(hits), hits[0] if hits else 'nessuna segnalazione'


@case('18. un buco nello sfondo della schermata')
def gui_background_hole():
    out = gui_textures()
    out['schermata'][100, 150, 3] = 0
    hits = gui_hits(out, ('sfondo', 'opaco'))
    return bool(hits), hits[0] if hits else 'nessuna segnalazione'


@case('19. un colore della legenda ritoccato in station.png (bordo di un posto, barra della durata)')
def gui_station_legend():
    import gui_layout
    found = []
    for key, (dy, dx) in (('posto.critico', (0, 5)), ('durata.danneggiato', (3, 60))):
        out = gui_textures()
        u, v, _, _ = gui_layout.STATION_ATLAS[key]
        out['schermata'][v + dy, u + dx, 1] ^= 1
        hits = gui_hits(out, (key.split('.')[1], 'colore esatto'))
        if not hits:
            return False, f'nessuna segnalazione per {key}'
        found.append(hits[0])
    return True, '; '.join(found)


@case('20. un colore della legenda ritoccato in hud.png (sagoma, barra, avviso)')
def gui_hud_legend():
    import gui_layout
    found = []
    x0, y0, x1, y1 = gui_layout.SIL_PIECES['torso']
    cases = (('sagoma.danneggiato', ((y0 + y1) // 2, (x0 + x1) // 2), ('sagoma.danneggiato.torso',)),
             ('barra.rossa', (3, 30), ('barra.rossa', 'colore esatto')),
             ('avviso.grigia', (7, 1), ('avviso.grigia', 'colore esatto')))
    for key, (dy, dx), words in cases:
        out = gui_textures()
        u, v, _, _ = gui_layout.HUD_ATLAS[key]
        out['hud'][v + dy, u + dx, 0] ^= 1
        hits = gui_hits(out, words)
        if not hits:
            return False, f'nessuna segnalazione per {key}'
        found.append(hits[0])
    return True, '; '.join(found)


@case('21. un texel "magenta" in ciascuna delle quattro immagini dell\'interfaccia')
def gui_magenta():
    import gui_layout
    found = []
    u, v, _, _ = gui_layout.HUD_ATLAS['piastra']
    for key, name, (y, x) in (('schermata', 'station.png', (50, 50)), ('hud', 'hud.png', (v + 10, u + 10)),
                              ('vignetta', 'hud_vignette.png', (5, 5)), ('kit', 'repair_kit.png', (8, 8))):
        out = gui_textures()
        out[key][y, x] = (200, 0, 200, 255 if key != 'vignetta' else 60)
        hits = gui_hits(out, (name, 'magenta'))
        if not hits:
            return False, f'nessuna segnalazione per {name}'
        found.append(hits[0])
    return True, '; '.join(found)


@case('22. la vignetta fuori dalla regola del design')
def gui_vignette_rule():
    import gui_layout
    vw, vh = gui_layout.VIGNETTE_W, gui_layout.VIGNETTE_H
    found = []
    for what, change, words in (
            ('un texel oltre 107', lambda a: a.__setitem__((3, 3, 3), 120), ('oltre',)),
            ('il pixel d\'angolo sotto 107', lambda a: a.__setitem__((0, 2 * vw - 1, 3), 100), ('pixel d\'angolo',)),
            ('un texel sul lato opposto', lambda a: a.__setitem__((10, vw - 1, 3), 4), ('lati opposti',)),
            ('un riflesso in basso', lambda a: a.__setitem__((2 * vh - 5, 20), (236, 250, 250, 40)),
             ('riflesso negli angoli in basso',))):
        out = gui_textures()
        change(out['vignetta'])
        hits = gui_hits(out, ('hud_vignette.png',) + words)
        if not hits:
            return False, f'nessuna segnalazione per {what}'
        found.append(hits[0])
    return True, '; '.join(found)


@case('23. gui.py si ferma su texture che non passano i controlli')
def gui_stops():
    import contextlib
    import io
    import tempfile
    import gui
    real_build = gui.build

    def broken_build():
        out = real_build()
        out['schermata'][100, 150, 3] = 0
        return out

    saved_argv = sys.argv
    with tempfile.TemporaryDirectory() as out:
        gui.build = broken_build
        sys.argv = ['gui.py', '--out', out, '--kit', '--map-json', os.path.join(out, 'gui_map.json')]
        try:
            with contextlib.redirect_stderr(io.StringIO()), contextlib.redirect_stdout(io.StringIO()):
                gui.main()
        except SystemExit as e:
            code = e.code
        else:
            code = 0
        finally:
            gui.build, sys.argv = real_build, saved_argv
        written = [os.path.join(d, f) for d, _, fs in os.walk(out) for f in fs]
    if code != 1:
        return False, f'gui.py e\' uscito con {code} invece di 1'
    if written:
        return False, f'gui.py ha scritto {written} nonostante il difetto'
    return True, 'uscita 1, nessun file scritto'


@case('24. l\'anello bianco della scelta ritoccato su ciascuno dei quattro lati')
def gui_selection_ring():
    import gui_layout
    u, v, w, h = gui_layout.STATION_ATLAS['scelta']
    found = []
    # un texel a meta' di ogni lato: quelli a sinistra, a destra e in basso stanno fuori dalla riga in alto
    for side, (dy, dx) in (('in alto', (0, w // 2)), ('in basso', (h - 1, w // 2)), ('a sinistra', (h // 2, 0)),
                           ('a destra', (h // 2, w - 1))):
        out = gui_textures()
        out['schermata'][v + dy, u + dx, 1] ^= 1
        hits = gui_hits(out, ('scelta', 'colore esatto'))
        if not hits:
            return False, f'nessuna segnalazione per un texel dell\'anello {side}'
        found.append(f'{side}: {hits[0]}')
    return True, '; '.join(found)


@case('25. la prima riga piu\' chiara di una barra ritoccata (durata in station.png, barra in hud.png)')
def gui_first_rows():
    import gui_layout
    found = []
    for img, atlas, key in (('schermata', gui_layout.STATION_ATLAS, 'durata.integro'),
                            ('hud', gui_layout.HUD_ATLAS, 'barra.verde')):
        u, v, w, _ = atlas[key]
        out = gui_textures()
        out[img][v, u + w // 2, 0] ^= 1
        hits = gui_hits(out, (key, 'prima riga'))
        if not hits:
            return False, f'nessuna segnalazione per la prima riga di {key}'
        found.append(hits[0])
    return True, '; '.join(found)


@case('26. la sagoma dei pezzi non montati ritoccata: il fondo al centro di un pezzo e il contorno')
def gui_absent_silhouette():
    import gui_layout
    u, v, _, _ = gui_layout.HUD_ATLAS['sagoma.assente']
    x0, y0, x1, y1 = gui_layout.SIL_PIECES['torso']
    cx = u + x0 + (x1 - x0) // 2
    found = []
    # il fondo: l'opacita' del texel al centro (gui.check lo vuole nero con l'alfa di UNMOUNTED_FILL); il contorno:
    # il rosso del texel in basso al centro
    for what, (y, channel), words in (('il fondo', (v + y0 + (y1 - y0) // 2, 3), ('sagoma.assente.torso', 'fondo')),
                                      ('il contorno', (v + y1 - 1, 0), ('sagoma.assente.torso, contorno',))):
        out = gui_textures()
        out['hud'][y, cx, channel] ^= 1
        hits = gui_hits(out, words)
        if not hits:
            return False, f'nessuna segnalazione per {what} del torso non montato'
        found.append(hits[0])
    return True, '; '.join(found)


@case('27. la vignetta senza riflessi negli angoli in alto')
def gui_vignette_no_glint():
    import gui_layout
    import gui_officina
    out = gui_textures()
    top = out['vignetta'][:gui_layout.VIGNETTE_H]
    glints = top[..., :3].max(axis=2) > max(gui_officina.GLASS)
    if not glints.any():
        raise Premise('la vignetta del mod non ha riflessi in alto')
    # tolti per colore soltanto: al loro posto il verde del vetro, con la stessa opacita' (le altre regole tengono)
    top[glints, :3] = gui_officina.GLASS
    hits = gui_hits(out, ('hud_vignette.png', 'nessun riflesso negli angoli in alto'))
    return bool(hits), hits[0] if hits else 'nessuna segnalazione'


@case('28. l\'icona del kit della grandezza sbagliata')
def gui_kit_size():
    import numpy as np
    out = gui_textures()
    out['kit'] = np.concatenate([out['kit'], out['kit'][-1:]])      # 16x17: una riga in piu' in fondo
    hits = gui_hits(out, ('repair_kit.png', '16x17 invece di 16x16'))
    return bool(hits), hits[0] if hits else 'nessuna segnalazione'


@case('29. un disegno della grandezza sbagliata: screen_sheet e hud_sheet si fermano con ValueError')
def gui_wrong_size():
    import gui_layout
    import gui_officina as A
    found = []

    def narrow_critical_place(real):
        # il posto di un pezzo critico largo 19 invece di 20, gli altri giusti
        return lambda edge, empty=False: real(edge, empty)[:, :19] if edge == gui_layout.RED else real(edge, empty)

    def short_dim_cell(real):
        # l'icona spenta della cella alta 7 invece di 8, quella accesa giusta
        return lambda dim: real(dim)[:7] if dim else real(dim)

    for sheet, name, broken, words in (
            ('screen_sheet', 'place', narrow_critical_place, ('posto.critico', '19x20 invece di 20x20')),
            ('hud_sheet', 'cell_icon', short_dim_cell, ('cella.spenta', '5x7 invece di 5x8'))):
        real = getattr(A, name)
        setattr(A, name, broken(real))
        try:
            getattr(A, sheet)()
        except ValueError as e:
            message = str(e)
        else:
            message = None
        finally:
            setattr(A, name, real)
        if message is None:
            return False, f'{sheet} non si e\' fermato'
        if not all(w in message for w in words):
            return False, f'{sheet} si e\' fermato per un altro motivo: {message}'
        found.append(f'{sheet}: {message}')
    return True, '; '.join(found)


# --- telaio pesante (tools/art/heavy.py, heavy_design/checks.py) ------------------------------------------------------
def heavy_model():
    """Il modello del telaio pesante, impacchettato (una copia nuova a ogni prova)."""
    from heavy_design import build
    return build()


def named(name):
    """Sceglie i cubi con quel nome, che resta scritto in `wanted`: se non ce n'e' nessuno, changed() dice quale. Le
    copie specchiate ne hanno un altro, con un asterisco in fondo."""
    def which(cube):
        return cube.name == name
    which.wanted = f'il cubo "{name}"'
    return which


def find(cubes, name):
    """Il primo dei cubi con quel nome, che nel modello deve esserci."""
    cube = next(filter(named(name), cubes), None)
    if cube is None:
        raise Premise(f'nel pesante non c\'e\' piu\' il cubo "{name}"')
    return cube


def changed(cubes, which, change):
    """L'elenco dei cubi, con quelli scelti da `which` cambiati da `change` in una copia: gli altri casi della prova
    li trovano com'erano."""
    import copy
    out = [copy.copy(c) if which(c) else c for c in cubes]
    copies = [new for new, old in zip(out, cubes) if new is not old]
    if not copies:
        raise Premise(f'nel pesante non c\'e\' piu\' {getattr(which, "wanted", "nessun cubo da cambiare")}')
    for cube in copies:
        change(cube)
    return out


def without(cubes, name):
    """L'elenco dei cubi senza quelli con quel nome."""
    rest = [c for c in cubes if c.name != name]
    if len(rest) == len(cubes):
        raise Premise(f'nel pesante non c\'e\' piu\' nessun cubo "{name}"')
    return rest


def slide(*by):
    """Sposta un cubo, e il suo perno se ruota."""
    def change(cube):
        cube.lo, cube.hi, cube.pivot = (spot and tuple(v + d for v, d in zip(spot, by))
                                        for spot in (cube.lo, cube.hi, cube.pivot))
    return change


def refusal(fn, *args, **kwargs):
    """Il messaggio del ValueError con cui si ferma una chiamata, in un elenco; vuoto se non si ferma."""
    try:
        fn(*args, **kwargs)
    except ValueError as e:
        return [str(e)]
    return []


def verdict(*cases):
    """L'esito di una prova di piu' casi: che cosa si e' fatto, i problemi segnalati, quanti devono essere e le parole
    che ogni messaggio deve avere. Fallisce al primo caso che non torna."""
    for what, problems, count, *words in cases:
        if len(problems) != count:
            return False, f'{what}: {len(problems)} problemi invece di {count}: {"; ".join(problems[:3])}'
        for p in problems:
            if not all(w in p for w in words):
                return False, f'{what}: nel messaggio manca una di {words}: {p}'
    return True, '; '.join(f'{what}: {count}' + (f' ({problems[0]})' if problems else '')
                           for what, problems, count, *_ in cases)


@case('30. le ossa del pesante diverse da quelle del telaio di oggi')
def heavy_bones():
    from heavy_design import checks
    from heavy_design.export import bones
    real = bones(heavy_model())
    # le ossa a parte del telaio, che il pesante ha in piu' (le dita e il pollice di ogni mano)
    extra = [b['name'] for b in real if b.get('parent', '').startswith('frame')]
    k = next(i for i, b in enumerate(real) if b['name'] == 'pieceTorso_s2_p1')
    f = next(i for i, b in enumerate(real) if b['name'] == 'frameRightArm_fingers')
    x, y, z = real[k]['pivot']

    def broken(defect):
        copies = [dict(b) for b in real]
        defect(copies)
        return checks.bone_layout(copies, extra)

    return verdict(
        ('senza difetto', checks.bone_layout(real, extra), 0),
        ('le ossa a parte sono quattro', [] if len(extra) == 4 else [f'sono {extra}'], 0),
        ('un osso a parte figlio di un pezzo', broken(lambda b: b[f].update(parent='pieceRightArm_s0_p1')), 1,
         'frameRightArm_fingers'),
        ('il perno di un osso a parte fuori dagli ottavi', broken(lambda b: b[f].update(pivot=[-7.75, 12.3, 0.0])), 1,
         'frameRightArm_fingers', 'ottavi'),
        ('un osso a parte non dichiarato', checks.bone_layout(real, [n for n in extra if n != 'frameLeftArm_thumb']),
         42),
        ('un altro nome', broken(lambda b: b[k].update(name='pieceTorso_s4_p1')), 1, 'pieceTorso_s4_p1'),
        ('un altro genitore', broken(lambda b: b[k].update(parent='armorHead')), 1, 'pieceTorso_s2_p1', 'armorHead'),
        ('il perno spostato di 0,1', broken(lambda b: b[k].update(pivot=[x, y + 0.1, z])), 1, 'pieceTorso_s2_p1',
         f'{y + 0.1}'),
        ('due ossa scambiate', broken(lambda b: b.insert(k, b.pop(k + 1))), 2, 'pieceTorso_s2_p1', 'pieceTorso_s2_p2'),
        ('l\'ultimo in meno', broken(lambda b: b.pop()), 1, '85', '86'))


@case('31. un cubo ruotato su due assi o non attorno al suo centro, o con una parola che non esiste, e cio\' che '
      'costruire e dipingere rifiutano')
def heavy_turned():
    import numpy as np
    from heavy_design import checks
    from heavy_design.atlas import face_size
    from heavy_design.details import DETAILS
    from heavy_design.paint import paint_face
    from heavy_design.shapes import Cube, Model as Heavy
    cubes, cylinder = heavy_model().cubes, named('back cylinder')

    def second_angle(cube):
        cube.rotation = (5.0, *cube.rotation[1:])

    def off_center(cube):
        cube.pivot = (cube.pivot[0] + 0.5, *cube.pivot[1:])

    def words(shape, *declared, face='north', **more):
        # i problemi delle parole con cui si dichiara una forma, o quello con cui la forma si ferma da sola
        m = Heavy()
        return (refusal(shape, m, *declared, details={face: [('panel',)]}, name='selftest', **more)
                or checks.known_words(m.cubes))

    def octagon(key):
        return words(Heavy.octagon, 'body', 'p1', 1, 5, 0, 1, -3, 2, 'plate', 0.75, 1.5, face=key)

    def refused_cube(hi, **turn):
        return refusal(Cube, 'body', 'frame', (0, 0, 0), hi, 'f_dark', name='selftest', **turn)

    def refused_detail(size, *mark):
        m = Heavy()
        cube = m.box('body', 'frame', (0, 0, 0), size, 'f_dark', details={'north': [mark]}, name='selftest')
        w, h = face_size(cube, 'north')
        return refusal(paint_face, m, cube, 'north', h, w, np.random.default_rng(0))

    def refused_mark(paint):
        # un dettaglio finto su una faccia grande, che nel registro resta solo per questa prova
        DETAILS['selftest_word'] = paint
        try:
            return refused_detail((1, 1, 1), 'selftest_word')
        finally:
            del DETAILS['selftest_word']

    box, where = ((1, 0, 0), (2, 1, 1)), ('faccia north', '"selftest"', '4x4 texel')
    return verdict(
        ('senza difetto', checks.turned_cubes(cubes), 0),
        ('un secondo angolo', checks.turned_cubes(changed(cubes, cylinder, second_angle)), 1, '"back cylinder"',
         'un asse solo'),
        ('il perno fuori dal centro di 0,5', checks.turned_cubes(changed(cubes, cylinder, off_center)), 1,
         '"back cylinder"', 'centro'),
        ('le parole di tutti i cubi', checks.known_words(cubes), 0),
        # con sym: la copia specchiata ha le stesse parole, e non conta
        ('una parte che non esiste', words(Heavy.box, 'torso', 'p1', *box, 'plate', sym=True), 1, '"selftest"',
         '"torso"'),
        ('una zona', words(Heavy.box, 'body', 'p3', *box, 'plate', sym=True), 1, '"selftest"', '"p3"'),
        ('un materiale', words(Heavy.box, 'body', 'p1', *box, 'plat', sym=True), 1, '"selftest"', '"plat"'),
        ('la faccia di un dettaglio', words(Heavy.box, 'body', 'p1', *box, 'plate', sym=True, face='soth'), 1,
         '"selftest"', '"soth"'),
        ('la stessa in una forma di due scatole', words(Heavy.slab, 'body', 'p1', 1, 5, 0, 1, -3, 2, 'plate',
                                                        face='soth'), 2, '"selftest', '"soth"'),
        ('una parte che l\'ottagono non ha', octagon('F3:north'), 1, 'selftest', '"F3:north"'),
        ('una faccia senza la sua parte', octagon('north'), 1, 'selftest', '"north"'),
        ('una parte senza la sua faccia', octagon('M'), 1, 'selftest', '"M"'),
        ('senza volume', refused_cube((1, 0, 1)), 1, 'selftest', 'senza volume'),
        ('costruito con due angoli', refused_cube((1, 1, 1), rotation=(5, 0, 5), pivot=(0, 0, 0)), 1, 'selftest',
         'un asse solo'),
        ('ruotato senza perno', refused_cube((1, 1, 1), rotation=(5, 0, 0)), 1, 'selftest', 'senza perno'),
        ('sym a x negativa', refusal(Heavy().box, 'body', 'frame', (-1, 0, 0), (1, 1, 1), 'f_dark', sym=True,
                                     name='selftest'), 1, 'selftest', 'x positiva'),
        ('un dettaglio che non esiste', refused_detail((1, 1, 1), 'selftest_word'), 1, '"selftest_word"', '"selftest"'),
        # le tre parole che vogliono almeno due righe o due colonne
        ('knee alto un texel', refused_detail((1, 0.25, 1), 'knee'), 1, '"knee"', '"selftest"', '4x1 texel',
         'non ci sta'),
        ('louver alto un texel', refused_detail((1, 0.25, 1), 'louver', 5), 1, '"louver"', '"selftest"', '4x1 texel',
         'non ci sta'),
        ('sensor largo un texel', refused_detail((0.25, 1, 1), 'sensor'), 1, '"sensor"', '"selftest"', '1x4 texel',
         'non ci sta'),
        # gli errori di chi scrive un dettaglio, o lo chiede con gli argomenti sbagliati: la faccia ha posto
        ('una riga che non c\'e\'', refused_mark(lambda p: p.a[99]), 1, '"selftest_word"', *where, 'IndexError', '99'),
        ('una forma sbagliata', refused_mark(lambda p: p.a + np.ones(5)), 1, '"selftest_word"', *where, 'ValueError',
         '(5,)'),
        ('louver senza il suo argomento', refused_detail((1, 1, 1), 'louver'), 1, '"louver"', *where, 'TypeError',
         'count'))


@case('32. un cubo dritto del pesante fuori dai quarti di pixel')
def heavy_grid():
    from heavy_design import checks
    cubes = heavy_model().cubes
    return verdict(
        ('senza difetto', checks.quarter_grid(cubes), 0),
        ('spostato di 0,1', checks.quarter_grid(changed(cubes, named('cockpit floor'), slide(0.1, 0, 0))), 1,
         '"cockpit floor"'))


@case('33. il pilota del pesante a un altro sollevamento, e un cubo che gli entra nel braccio solo con uno spigolo')
def heavy_pilot():
    from heavy_design import checks
    from heavy_design.shapes import Cube
    cubes = [c for c in heavy_model().cubes if c.zone != 'decal']

    def planted(zone, lo, hi, angle=0):
        turn = {'rotation': (0, 0, angle), 'pivot': tuple((a + b) / 2 for a, b in zip(lo, hi))} if angle else {}
        return checks.pilot_clear([Cube('body', zone, lo, hi, 'f_dark', name='selftest', **turn)])

    # tocca proprio il margine del braccio
    beside_arm = (2.75, 17, -0.5), (3.75, 18, 0.5)
    return verdict(
        ('sollevato di 36', checks.pilot_clear(cubes), 0),
        ('di 35', checks.pilot_clear(cubes, 35), 3, 'pilota (', '"cockpit floor"', '0.25 px'),
        ('di 37', checks.pilot_clear(cubes, 37), 1, 'pilota (head)', '0.5 px'),
        ('di 48', checks.pilot_clear(cubes, 48), 38, 'pilota ('),
        ('accanto al braccio, girato di 45 gradi', planted('p1', *beside_arm, 45), 1, '"selftest"', 'rightArm'),
        ('lo stesso cubo dritto', planted('p1', *beside_arm), 0),
        ('dentro il margine di un arrotondamento', planted('p1', (2.75 - 1e-7, 17, -0.5), (3.75, 18, 0.5)), 0),
        ('dentro di un centomillesimo', planted('p1', (2.75 - 1e-5, 17, -0.5), (3.75, 18, 0.5)), 1, '"selftest"'),
        # qui dentro la testa ci entra solo la scatola dritta che contiene la lastra
        ('una lastra sullo spigolo della testa', planted('frame', (0.5, 22.95, -1), (2.5, 23.2, 1), -45), 0))


@case('34. la testa del pesante che si china troppo sul pilota')
def heavy_head_tilt():
    from heavy_design import checks
    head = [c for c in heavy_model().cubes if c.group == 'head']
    return verdict(
        ('in giu\' di 20 gradi', checks.tilted_head(head), 0),
        ('di 25', checks.tilted_head(head, 25), 1, '"neck"', '25', 'pilota (head)'),
        ('di 32', checks.tilted_head(head, 32), 1, '"neck"', '32', 'pilota (head)'))


@case('35. facce sovrapposte del pesante che si vedono, anche di cubi ruotati, e facce tolte anche dove si vedono')
def heavy_overlaps():
    from heavy_design.shapes import FACE_AXES, MIRROR_FACES, Cube, Model as Heavy, mirror_box
    from heavy_design.surfaces import cull, overlaps
    cubes = [c for c in heavy_model().cubes if c.group in ('head', 'body')]
    body = [c for c in cubes if c.group == 'body']
    frame = [c for c in body if c.zone == 'frame']
    cylinder = find(frame, 'back cylinder')
    center, angle = cylinder.pivot, cylinder.rotation[2]

    def culled(cubes, *box, **more):
        m = Heavy()
        m.cubes = list(cubes)
        if box:
            m.box('body', *box, 'f_dark', name='selftest', **more)
        cull(m)
        return m

    def found(cubes, *box, **more):
        return overlaps(culled(cubes, *box, **more))

    def slab(x):
        return found(body, 'p2', (x, 19.5, -5), (1, 20.5, -4))

    def twin(side, more):
        lo, hi = (tuple(v + d * side / 2 for v in center) for d in (-1, 1))
        return found(frame, 'frame', lo, hi, rotation=(0, 0, angle + more), pivot=center)

    def bare(name, face, **more):
        # un cubo appoggiato a destra contro quella faccia: chi non ce l'ha piu', fra il cubo con quel nome e la sua
        # copia, che ha quella specchiata
        cube = find(frame, name)
        axis, lo, hi = FACE_AXES[face][0], list(cube.lo), list(cube.hi)
        lo[axis], hi[axis] = hi[axis], hi[axis] + 0.5
        wanted = {name: face, name + '*': MIRROR_FACES.get(face, face)}
        return [f'"{c.name}" senza la faccia {wanted[c.name]}' for c in culled(frame, 'frame', lo, hi, **more).cubes
                if c.name in wanted and wanted[c.name] not in c.faces]

    def regrown(zone, **turn):
        # un cubo con sym a cui si lascia la sola faccia east: chi non ha piu' quella sola, che nella copia e' west
        m = Heavy()
        m.box('body', zone, (1, 0, 0), (2, 1, 1), 'f_dark', sym=True, name='selftest', **turn).faces = {'east'}
        cull(m)
        return [f'"{c.name}" con le facce {", ".join(sorted(c.faces))}' for c in m.cubes
                if c.faces != {'west' if c.mirror_of else 'east'}]

    both, left = ('"selftest"', '"back cylinder"'), '"back cylinder*"'
    plate = (3.5, 21.5, 4), (4.5, 22.5, 4.5)
    cover = Cube('body', 'frame', (3.5, 21.5, 4.5), (4.5, 22.5, 5), 'f_dark', name='cover')
    return verdict(
        ('senza difetto', found(cubes), 0),
        ('una lastra a filo con il petto', slab(-1), 2, '"selftest"', '"pectoral bulge'),
        ('larga 0,05', slab(0.95), 1, '"selftest"', '"pectoral bulge"'),
        ('larga 0,01', slab(0.99), 1, '"selftest"', '"pectoral bulge"'),
        ('un cubo nel cilindro, girato come lui', twin(0.75, 0), 4, *both),
        ('di 90 gradi in piu\'', twin(0.75, 90), 4, *both),
        ('di 180', twin(0.75, 180), 4, *both),
        ('piu\' piccolo del cilindro', twin(0.625, 0), 0),
        ('un cubo dritto a filo con il capo del cilindro', found(frame, 'frame', *plate), 1, *both),
        ('lo stesso a sinistra', found(frame, 'frame', *mirror_box(*plate)), 1, '"selftest"', left),
        ('uno per lato, e quello di destra coperto', found([*frame, cover], 'frame', *plate, sym=True), 1,
         '"selftest*"', left),
        # non di 45 gradi: le due sbarre sarebbero perpendicolari, e le vedrebbe gia' parallel_overlaps()
        ('una sbarra in croce con la sua copia', found(body, 'p2', (-1.25, 17.75, 4.25), (1.75, 18.25, 4.75), sym=True,
                                                       rotation=(0, 0, 30), pivot=(0.25, 18, 4.5)), 2, '"selftest"',
         '"selftest*"'),
        ('senza "barrel 23.5 M"', found(without(cubes, 'barrel 23.5 M')), 1, 'si vedono'),
        ('un coperchio sul solo pomello di destra', bare('antenna knob', 'up'), 0),
        ('uno per lato', bare('antenna knob', 'up', sym=True), 2, '"antenna knob'),
        ('un cubo contro la sola spalla destra', bare('shoulder socket', 'east'), 0),
        ('una decalcomania con sym e una faccia sola', regrown('decal'), 0),
        ('un cubo ruotato con sym e una faccia sola', regrown('frame', rotation=(0, 0, 30), pivot=(1.5, 0.5, 0.5)), 0))


@case('36. il pesante aperto: una piastra in meno, o le aperture con un nome non tappate')
def heavy_open():
    from heavy_design import checks
    armed = [c for c in heavy_model().cubes if c.group == 'body' and c.zone != 'decal']
    naked = [c for c in armed if c.zone == 'frame']
    gap, both = (checks.FLOOR_GAP,), (checks.FLOOR_GAP, checks.WINDOW)
    cells = checks.closed(armed, gap)[1], checks.closed(naked, both)[1]
    if cells != (8088, 7656):
        return False, f'armato e nudo riempiono {cells} celle invece di (8088, 7656)'
    return verdict(
        ('armato', checks.closed(armed, gap)[0], 0),
        ('nudo', checks.closed(naked, both)[0], 0),
        ('nudo senza "cockpit floor"', checks.closed(without(naked, 'cockpit floor'), both)[0], 1, 'nudo'),
        ('armato senza "belt"', checks.closed(without(armed, 'belt'), gap)[0], 1, 'torso montato'),
        ('armato senza "barrel 17.0 M"', checks.closed(without(armed, 'barrel 17.0 M'), gap)[0], 1, 'torso montato'),
        # il giorno che da una delle due non si esce piu', dal controllo se ne va anche il suo nome
        ('nudo con la finestra aperta', checks.closed(naked, gap)[0], 1, 'nudo'),
        ('armato con la fessura aperta', checks.closed(armed, ())[0], 1, 'torso montato'))


@case('37. un cubo staccato dal telaio pesante, e le rotazioni con il segno opposto')
def heavy_detached():
    from heavy_design import checks
    from heavy_design.shapes import Cube
    frame = [c for c in heavy_model().cubes if c.zone == 'frame']
    problems, together = checks.connected(frame)
    if together != 265:
        return False, f'{together} cubi in un gruppo solo invece di 265'

    def broken(which, change):
        return checks.connected(changed(frame, which, change))[0]

    def opposite(cube):
        cube.rotation = tuple(-v for v in cube.rotation)

    # due cubi girati di 45 gradi attorno a due assi, a 0,096 uno dall'altro con uno spigolo ciascuno: li separa solo un
    # piano lungo i due spigoli, nessuna delle loro facce e neanche le scatole dritte che li contengono
    crossed = [Cube('body', 'frame', [v - 0.5 for v in center], [v + 0.5 for v in center], 'f_dark', name='selftest',
                    rotation=turn, pivot=center)
               for center, turn in (((0, 0, 0), (45, 0, 0)), ((-0.86, 0.86, -0.86), (0, 0, 45)))]
    return verdict(
        ('senza difetto', problems, 0),
        ('"antenna knob" alzato di 1', broken(named('antenna knob'), slide(0, 1, 0)), 1, '"antenna knob"'),
        ('"back disc" arretrato di 1', broken(named('back disc'), slide(0, 0, 1)), 4, 'body'),
        ('il braccio destro in fuori di 1', broken(lambda c: c.group == 'rarm', slide(1, 0, 0)), 38, 'rarm'),
        ('le rotazioni con il segno opposto', broken(lambda c: c.rotation, opposite), 18, 'non tocca'),
        ('due cubi vicini, spigolo contro spigolo', checks.connected(crossed)[0], 1, '"selftest"'))


@case('38. l\'atlante del pesante pieno, o con due facce nello stesso posto')
def heavy_atlas():
    from heavy_design import checks
    from heavy_design.atlas import pack

    def crowded(*size):
        m = heavy_model()
        m.box('body', 'frame', (0, 0, 0), size, 'f_dark', name='selftest')
        return refusal(pack, m)

    cubes = heavy_model().cubes
    knob = find(cubes, 'antenna knob')

    def rects(place):
        def change(cube):
            cube.uv = {**cube.uv, 'north': place}
        return checks.atlas_rects(changed(cubes, named('cockpit floor'), change))

    saved, checks.STATES = checks.STATES, 5
    try:
        five_states = checks.atlas_rects(cubes)
    finally:
        checks.STATES = saved
    return verdict(
        ('un cubo largo 260 pixel', crowded(260, 1, 1), 1, '1040x4 texel', 'righe 0-223'),
        ('un cubo alto 56, quanto la fascia', crowded(1, 56, 1), 1, 'texel', 'righe 0-223'),
        ('senza difetto', checks.atlas_rects(cubes), 0),
        ('una faccia nel posto di un\'altra', rects(knob.uv['north']), 1, 'north', '"cockpit floor"', 'ne copre'),
        ('una faccia del telaio sotto le decalcomanie', rects((0, 240, 8, 8)), 1, 'north', '"cockpit floor"',
         'fuori dalle sue righe, 0-223'),
        ('cinque stati dei pezzi', five_states, 1, '5 stati', '1216 righe'))


@case('39. uno stato dei pezzi del pesante non piu\' scuro di quello prima, in una zona sola')
def heavy_wear():
    import numpy as np
    from heavy_design import checks
    from heavy_design.atlas import ATLAS_SIZE, PIECE_BAND, STATE_STEP
    cubes = heavy_model().cubes
    atlas = np.zeros((ATLAS_SIZE, ATLAS_SIZE, 4), np.uint8)
    grays = 200, 160, 120, 68
    for state, gray in enumerate(grays):
        first = PIECE_BAND[0] + state * STATE_STEP
        atlas[first:first + STATE_STEP] = gray
    lighter = atlas.copy()
    for cube in cubes:
        if (cube.group, cube.zone) == ('rarm', 'n'):
            for u, v, w, h in cube.uv.values():
                lighter[v + 2 * STATE_STEP:v + 2 * STATE_STEP + h, u:u + w] = grays[0]
    return verdict(
        ('senza difetto', checks.worn_states(cubes, atlas), 0),
        ('la zona n del braccio, da critica chiara come da integra', checks.worn_states(cubes, lighter), 1, 'rarm n'))


def run_heavy(**broken):
    """Esegue heavy.py in una cartella vuota, con alcune delle sue funzioni sostituite: il codice di uscita, le righe su
    stderr e i file scritti."""
    import contextlib
    import io
    import tempfile
    import heavy
    saved, saved_argv, err = {name: getattr(heavy, name) for name in broken}, sys.argv, io.StringIO()
    with tempfile.TemporaryDirectory() as out:
        sys.argv = ['heavy.py', '--out', out]
        try:
            for name, fn in broken.items():
                setattr(heavy, name, fn)
            with contextlib.redirect_stderr(err), contextlib.redirect_stdout(io.StringIO()):
                heavy.main()
        except SystemExit as e:
            code = e.code
        else:
            code = 0
        finally:
            sys.argv = saved_argv
            for name, fn in saved.items():
                setattr(heavy, name, fn)
        written = [os.path.join(d, f) for d, _, fs in os.walk(out) for f in fs]
    return code, err.getvalue().splitlines(), written


def rule_calls():
    """Quante sono le regole di heavy_design/checks.py, e quelle che check() e check_paint() non chiamano con i loro
    cubi, un messaggio per regola. Al posto di ogni regola ne lavora una finta, che si segna gli argomenti."""
    import inspect
    from heavy_design import checks
    from heavy_design.export import bones
    model, atlas = heavy_model(), object()
    suit = [c for c in model.cubes if c.zone != 'decal']
    frame = [c for c in suit if c.zone == 'frame']
    head, torso, bare_torso = ([c for c in cubes if c.group == group]
                               for cubes, group in ((suit, 'head'), (suit, 'body'), (frame, 'body')))
    # regola -> gli argomenti di ogni sua chiamata
    extra = [bone['name'] for bone in bones(model) if bone.get('parent', '').startswith('frame')]
    wanted = {
        'known_words': [(model.cubes,)],
        'bone_layout': [(bones(model), extra)],
        'moving_parts': [(model,)],
        'turned_cubes': [(model.cubes,)],
        'quarter_grid': [(model.cubes,)],
        'pilot_clear': [(suit,)],
        'tilted_head': [(head,)],
        'overlaps': [(model,)],
        'closed': [(torso, [checks.FLOOR_GAP]), (bare_torso, [checks.FLOOR_GAP, checks.WINDOW])],
        'connected': [(frame,)],
        'atlas_rects': [(model.cubes,)],
        'worn_states': [(model.cubes, atlas)],
    }
    rules = {name for name, fn in inspect.getmembers(checks, inspect.isfunction)
             if fn.__module__ == checks.__name__ and not name.startswith('_')} - {'check', 'check_paint'} | {'overlaps'}
    if rules != wanted.keys():
        return len(rules), [f'{name}: ' + ('questa prova non sa con che cubi va chiamata' if name in rules
                                           else 'non e\' piu\' una regola') for name in sorted(rules ^ wanted.keys())]
    calls, saved = {name: [] for name in rules}, {name: getattr(checks, name) for name in rules}

    def stand_in(name):
        def rule(*args):
            calls[name].append(args)
            # closed() e connected() rendono anche un numero
            return ([name], 0) if name in ('closed', 'connected') else [name]
        return rule

    try:
        for name in rules:
            setattr(checks, name, stand_in(name))
        problems = checks.check(model) + checks.check_paint(model, atlas)
    finally:
        for name, fn in saved.items():
            setattr(checks, name, fn)
    wrong = []
    for name, right in wanted.items():
        if len(calls[name]) != len(right):
            wrong.append(f'{name}: chiamata {len(calls[name])} volte invece di {len(right)}')
        elif any(args not in calls[name] for args in right):
            wrong.append(f'{name}: chiamata con altri argomenti')
        elif problems.count(name) != len(right):
            wrong.append(f'{name}: chiamata, ma i suoi problemi si perdono')
    return len(rules), wrong


@case('41. la mano del pesante: un osso a parte non dichiarato, un dito che chiuso entra nel tetto, il pollice fuori '
      'dall\'ingombro, un dito ruotato')
def heavy_hand():
    from heavy_design import checks

    def broken(defect):
        m = heavy_model()
        defect(m)
        return checks.moving_parts(m)

    def longer_tip(m):
        tip = find(m.cubes, 'finger 0 tip')
        tip.lo = (6.25, *tip.lo[1:])        # chiusa, la punta sale di mezzo pixel in piu' e finisce nel tetto

    def lower_thumb(m):
        tip = find(m.cubes, 'thumb tip')
        tip.lo, tip.hi = (tip.lo[0], tip.lo[1] - 0.75, tip.lo[2]), (tip.hi[0], tip.hi[1] - 0.75, tip.hi[2])

    def turned_finger(m):
        finger = find(m.cubes, 'finger 2')
        finger.rotation, finger.pivot = (0.0, 0.0, 10.0), (7.75, 11.375, 0.25)

    return verdict(
        ('senza difetto', checks.moving_parts(heavy_model()), 0),
        ('il pollice destro non dichiarato', broken(lambda m: m.pivots.pop(('rarm', 'thumb'))), 1, 'rarm', 'fingers'),
        # sale fino a y 13,75: entra nel tetto della mano e nella fascia del polso
        ('la punta di un dito piu\' lunga di mezzo pixel', broken(longer_tip), 2, 'chiusa', '"finger 0 tip"'),
        ('la punta del pollice 0,75 pixel piu\' in basso', broken(lower_thumb), 1, 'aperta', '"thumb tip"', 'ingombro'),
        ('un dito ruotato', broken(turned_finger), 1, '"finger 2"', 'ruotato'))


@case('40. heavy.py si ferma su una forma o su una pittura che non passa i controlli')
def heavy_stops():
    import numpy as np
    from heavy_design.atlas import ATLAS_SIZE, pack
    from heavy_design.surfaces import cull
    # le prove 30-39 chiamano le regole da sole: di una che check() o check_paint() dimentica, o chiama con i cubi
    # sbagliati, non si accorgerebbero
    rules, wrong = rule_calls()
    if wrong:
        return False, f'check() e check_paint(): {"; ".join(wrong)}'
    painted = []

    def intruder():
        # nella testa del pilota, senza facce sovrapposte: se ne accorge solo la regola del pilota
        m = heavy_model()
        m.box('body', 'p1', (-0.5, 21, -0.5), (0.5, 22, 0.5), 'plate', name='selftest')
        cull(m)
        pack(m)
        return m

    def black(model):
        painted.append(model)
        blank = np.zeros((ATLAS_SIZE, ATLAS_SIZE, 4), np.uint8)
        return blank, blank

    found = []
    for what, broken, count, times, *words in (
            ('un cubo nella testa del pilota', {'build': intruder, 'paint': black}, 1, 0, '"selftest"',
             'pilota (head)'),
            ('una pittura tutta nera', {'paint': black}, 11, 1, 'usura')):
        painted.clear()
        code, lines, written = run_heavy(**broken)
        if code != 1:
            return False, f'{what}: heavy.py e\' uscito con {code} invece di 1 e ha scritto {len(written)} file'
        if written:
            return False, f'{what}: heavy.py ha scritto {written} nonostante il difetto'
        if len(painted) != times:
            return False, f'{what}: la pittura e\' stata chiamata {len(painted)} volte invece di {times}'
        found.append((what, lines, count, 'FAIL: ', *words))
    ok, detail = verdict(*found)
    if not ok:
        return False, detail
    return True, f'uscita 1, nessun file scritto; {detail}; tutte e {rules} le regole chiamate con i loro cubi'


def main():
    failed = 0
    for name, fn in CASES:
        ok, detail = run(fn)
        print(f'{"ok  " if ok else "FAIL"} {name}: {detail}')
        failed += not ok
    total = len(CASES)
    if not total:
        print('FAIL selftest: nessuna prova registrata', file=sys.stderr)
        sys.exit(1)
    if failed:
        print(f'FAIL selftest: {failed} prove su {total} fallite (difetto non segnalato o premessa non valida)',
              file=sys.stderr)
        sys.exit(1)
    print(f'OK selftest: {total} difetti su {total} segnalati, premesse valide')


if __name__ == '__main__':
    main()
