"""La testa e il busto del pesante, telaio e pezzi, e le due decalcomanie. Misure nello spazio di shapes.py."""
from exo import FACES
from heavy_design.shapes import SIDES, lerp, mirror_box, quarter, shift, subtract

# Il vuoto del pilota: la tuta e' 3 volte piu' grande di lui, che ci sta con i piedi a y 12. Qui dentro ha il busto, le
# braccia e la testa; le gambe non si disegnano (design exoframe pesante §3.1 e §3.2).
COCKPIT = ((-2.75, 15.75, -1.5), (2.75, 23.0, 1.5))
# Il vuoto davanti, nel solo telaio: senza il torso montato il pilota si vede da qui (design exoframe pesante §3.2).
WINDOW = ((-2.25, 16.5, -4.75), (2.25, 22.5, -1.5))
# Il vuoto nella corazza, 0,25 piu' largo da ogni lato: le sue pareti stanno dietro a quelle dell'abitacolo, mai sullo
# stesso piano.
PLATING_COCKPIT = ((-3.0, 15.5, -1.75), (3.0, 23.25, 1.75))

# Gli occhi, lato destro: tre blocchi che salgono a gradini verso l'esterno.
EYES = (('occhio interno', (0.25, 25.25, -2.25), (0.75, 25.5, -2.0)),
        ('occhio esterno', (0.75, 25.5, -2.25), (1.25, 25.75, -2.0)),
        ('occhio coda', (1.25, 25.75, -2.25), (1.5, 26.0, -2.0)))


def darker(value):
    """Tutte e sei le facce piu' scure di `value` livelli."""
    return {face: [('scuro', value)] for face in FACES}


def head(m):
    """La testa: collo e blocco del telaio, poi l'elmo."""
    m.box('head', 'frame', (-0.75, 23.5, -1.75), (0.75, 24.0, 0.0), 'f_joint', name='collo')
    m.box('head', 'frame', (-1.25, 24.0, -2.0), (1.25, 26.75, 0.25), 'f_dark', name='testa telaio',
          details={'north': [('sensore',)], 'east': [('piastra_telaio',)], 'west': [('piastra_telaio',)],
                   'south': [('piastra_telaio',)]})

    # Il guscio dell'elmo, in p2 e scurito, con sopra la cresta e davanti la maschera, in p1: due zone diverse, quindi
    # il contrasto resta con ogni coppia di colori. Sui fianchi il dettaglio 'fessura' continua quella degli occhi,
    # fra y 26 e 26,25. Nella faccia davanti le tasche degli occhi, profonde 0,25.
    def flank(front):
        return [('scuro', -80), ('fessura', 0.2727, 0.3636, front), ('cost_v',)]

    pockets = [(lo, hi) for _, lo, hi in EYES]
    pockets += [mirror_box(lo, hi) for lo, hi in pockets]
    for lo, hi in subtract((-1.5, 24.25, -2.25), (1.5, 27.0, 0.5), pockets):
        m.box('head', 'p2', lo, hi, 'trim', name='elmo',
              details={'north': [('scuro', -90)], 'east': flank(1), 'west': flank(-1),
                       'south': [('scuro', -70), ('pannello',)], 'up': [('scuro', -70)]})

    # La parte alta del guscio, larga la meta', e fra i due blocchi lo spigolo tagliato a 45 gradi: per lato una
    # lastra lunga quanto il blocco, con la faccia di fuori sulla linea fra i due spigoli. Ai capi la testa della
    # lastra sta sul piano di quella del blocco: la copre un tappo sottile, ruotato come lei e appoggiato fuori. Il
    # tappo arriva a y 27,5: piu' su la copre la piega della cresta, che un tappo piu' alto bucherebbe. Ogni taglio
    # segue un asse solo e non ne incrocia altri, quindi non restano angoli da chiudere.
    m.box('head', 'p2', (-0.75, 27.0, -2.25), (0.75, 27.75, 0.25), 'trim', details=darker(-70), name='elmo sopra')
    thick, cap = 0.75, 0.0625
    m.rod_z('head', 'p2', (1.5, 27.0), (0.75, 27.75), -2.25, 0.25, thick, 'trim_smooth', sym=True, below=True,
            details=darker(-75), name='smusso elmo')
    for z0, z1, name in ((-2.25 - cap, -2.25, 'elmo tappo davanti'), (0.25, 0.25 + cap, 'elmo tappo dietro')):
        m.rod_z('head', 'p2', (1.5, 27.0), (1.0, 27.5), z0, z1, thick, 'trim_corner', sym=True, below=True,
                details=darker(-75), name=name)

    # La cresta: tre pezzi dritti, davanti, sopra e dietro, uniti da due pieghe a 45 gradi. Le pieghe sono larghe 0,05
    # in piu' per lato, cosi' i loro fianchi non cadono sul piano dei pezzi dritti, e spesse 0,75, abbastanza da
    # coprire, davanti e dietro, la linea dove la testa delle lastre tocca quella del blocco alto.
    m.box('head', 'p1', (-0.75, 25.5, -3.0), (0.75, 27.0, -2.5), 'plate', details={'north': [('cresta',)]},
          name='cresta')
    m.box('head', 'p1', (-0.75, 27.75, -2.0), (0.75, 28.0, 0.0), 'plate', name='cresta sopra')
    m.box('head', 'p1', (-0.75, 26.0, 0.5), (0.75, 27.0, 1.0), 'plate', details={'south': [('bulloni_v',)]},
          name='cresta nuca')
    m.rod_x('head', 'p1', (27.0, -3.0), (28.0, -2.0), -0.8, 0.8, 0.75, 'plate', below=True, name='cresta piega fronte')
    m.rod_x('head', 'p1', (28.0, 0.0), (27.0, 1.0), -0.8, 0.8, 0.75, 'plate', below=True, name='cresta piega nuca')

    # Davanti al guscio, da z -2,5 a -2,25, piastre che lasciano libere le sole fessure degli occhi, con il ponte in
    # mezzo; gli occhi, in zona n, stanno in fondo, nelle tasche del guscio, 0,25 dietro la faccia delle piastre.
    front = {'north': [('scuro', -90)]}
    m.box('head', 'p2', (-1.5, 24.25, -2.5), (1.5, 25.25, -2.25), 'trim', details=front, name='faccia bassa')
    m.box('head', 'p2', (-0.25, 25.25, -2.5), (0.25, 25.5, -2.25), 'trim', details=front, name='faccia ponte')
    m.box('head', 'p2', (0.75, 25.25, -2.5), (1.5, 25.5, -2.25), 'trim', sym=True, details=front,
          name='faccia occhio 1')
    m.box('head', 'p2', (-0.75, 25.5, -2.5), (0.75, 25.75, -2.25), 'trim', details=front, name='faccia centro')
    m.box('head', 'p2', (1.25, 25.5, -2.5), (1.5, 25.75, -2.25), 'trim', sym=True, details=front,
          name='faccia occhio 2')
    m.box('head', 'p2', (-1.25, 25.75, -2.5), (1.25, 26.0, -2.25), 'trim', details=front, name='faccia sopra occhi')
    m.box('head', 'p2', (-1.5, 26.0, -2.5), (1.5, 27.0, -2.25), 'trim', details=front, name='faccia alta')
    for name, lo, hi in EYES:
        m.box('head', 'n', lo, hi, 'eye', sym=True, name=name)

    # La maschera, sotto la cresta: il bordo sale a gradini dal mento ai fianchi, e le guance girano sul lato
    # dell'elmo.
    m.box('head', 'p1', (-0.75, 24.25, -3.0), (0.75, 25.25, -2.5), 'plate', name='mento')
    m.box('head', 'p1', (0.75, 24.5, -3.0), (1.25, 25.5, -2.5), 'plate', sym=True, name='maschera')
    m.box('head', 'p1', (1.25, 24.75, -3.0), (1.5, 25.75, -2.5), 'plate', sym=True, name='maschera esterna')
    m.box('head', 'p1', (1.5, 25.0, -2.75), (1.75, 26.0, -1.25), 'plate', sym=True, name='guancia')


def torso_frame(m):
    """Il telaio del busto: gabbia, antenna, pistoni della schiena, cella, nucleo con l'abitacolo, anche."""
    # La gabbia davanti al pilota, due traverse e due montanti, e le prese delle spalle.
    m.box('body', 'frame', (-2.25, 21.5, -3.25), (2.25, 22.25, -2.75), 'f_steel', details={'north': [('rivetti',)]},
          name='costola alta davanti')
    m.box('body', 'frame', (-2.25, 18.25, -3.0), (2.25, 19.0, -2.5), 'f_steel', name='costola bassa davanti')
    m.box('body', 'frame', (1.75, 19.0, -3.0), (2.25, 21.5, -2.5), 'f_steel', sym=True, name='montante davanti')
    m.box('body', 'frame', (3.75, 21.25, -0.75), (4.75, 22.75, 0.75), 'f_joint', sym=True, name='presa spalla')

    # L'antenna dietro la testa: la barra con i pomelli ai capi, e il palo che la regge partendo dal nucleo.
    m.box('body', 'frame', (-3.5, 25.5, 2.75), (3.5, 25.75, 3.25), 'chrome', name='barra antenna')
    m.box('body', 'frame', (3.5, 25.25, 2.5), (4.25, 26.0, 3.5), 'f_steel', sym=True, name='pomello antenna',
          details={'north': [('bullone',)], 'south': [('bullone',)], 'east': [('bullone',)]})
    m.box('body', 'frame', (-0.5, 25.0, 2.5), (0.5, 26.0, 3.5), 'f_steel', details={'south': [('bullone',)]},
          name='giunto antenna')
    m.box('body', 'frame', (-0.25, 23.75, 3.0), (0.25, 25.0, 3.5), 'f_dark', name='palo antenna')

    # I due pistoni della schiena, inclinati dal disco vicino alla cella a quello della spalla: lo stelo entra nel
    # cilindro per il 15% della lunghezza.
    low, high = (2.25, 19.75), (4.75, 23.0)
    m.rod_z('body', 'frame', low, lerp(low, high, 0.6), 3.875, 4.375, 0.5, 'chrome', sym=True, name='stelo schiena')
    m.rod_z('body', 'frame', lerp(low, high, 0.45), high, 3.75, 4.5, 0.75, 'f_steel', sym=True, name='cilindro schiena')
    m.box('body', 'frame', (4.5, 22.5, 2.25), (5.25, 23.25, 4.25), 'f_steel', sym=True, name='disco spalla',
          details={'south': [('bullone',)], 'east': [('bullone',)]})
    m.box('body', 'frame', (1.75, 19.25, 3.75), (2.75, 20.25, 4.75), 'f_steel', sym=True, name='disco schiena',
          details={'south': [('anelli',)]})
    m.box('body', 'frame', (0.75, 19.5, 2.0), (1.75, 20.0, 4.0), 'f_joint', sym=True, name='attacco pistone schiena')

    # La cella di redstone: l'alloggio, la cella, accesa sulla sola faccia dietro (paint.py), e le sei lamelle che la
    # coprono in parte.
    m.box('body', 'frame', (-1.5, 17.75, 1.75), (1.5, 18.75, 2.75), 'f_dark', name='alloggio cella')
    m.box('body', 'frame', (-1.75, 17.5, 2.75), (1.75, 19.0, 3.0), 'cell', name='cella')
    for x0 in (0.25, 0.75, 1.25):
        m.box('body', 'frame', (x0, 17.5, 3.0), (x0 + 0.25, 19.0, 3.25), 'f_joint', sym=True, name=f'lamella {x0}')
    m.box('body', 'frame', (-2.25, 14.75, -1.75), (2.25, 15.5, 0.75), 'f_joint', name='vita')

    # Il nucleo: fette ottagonali piene, vuotate dell'abitacolo e della finestra, che le barre della gabbia
    # attraversano. Le quote delle fette sono sfasate di 0,25 da quelle della corazza, e alla stessa altezza il nucleo
    # rientra di almeno 0,5 da ogni lato: le facce di fuori dei due non si sovrappongono. Dietro, le quattro fette
    # all'altezza della cella le lasciano il posto (recess). Le spie stanno sulla sola fetta grande.
    plain = {part: [('piastra_telaio',)]
             for part in ('M:east', 'M:west', 'F1:north', 'F2:north', 'B2:south', 'B1:south')}
    lamps = {part: marks + ([('spia', 0.2, 0.5)] if part in ('M:east', 'M:west', 'F1:north') else [])
             for part, marks in plain.items()}
    mouth = (2.0, 1.75)
    for y0, y1, x1, z0, z1, recess in ((15.75, 17.25, 3.0, -2.75, 1.75, None),
                                       (17.25, 17.75, 3.25, -3.25, 2.25, mouth),
                                       (17.75, 18.25, 3.5, -3.5, 2.75, mouth),
                                       (18.25, 18.75, 3.75, -3.75, 3.25, mouth),
                                       (18.75, 19.25, 4.0, -4.0, 3.5, mouth),
                                       (19.25, 22.75, 4.0, -4.0, 3.75, None),
                                       (22.75, 23.25, 4.0, -3.75, 3.75, None),
                                       (23.25, 23.75, 3.5, -3.25, 3.5, None)):
        m.octagon('body', 'frame', -x1, x1, y0, y1, z0, z1, 'f_dark', quarter(0.22 * x1), quarter(0.45 * x1),
                  recess=recess, details=lamps if y0 == 19.25 else plain, name=f'nucleo busto {y0}', stack=(20.0, 4.0),
                  holes=[COCKPIT, WINDOW])

    # Dove le fette del nucleo sono piu' strette dell'abitacolo (gli spigoli in basso, dietro e davanti) e sotto,
    # pezzi spessi 0,25 ne chiudono le pareti: del pilota si vede solo cio' che passa dalla finestra. Stanno fra
    # l'abitacolo e il vuoto della corazza.
    for lo, hi in (((1.75, 15.75, 0.5), (3.0, 17.25, 1.75)), ((2.0, 17.25, 0.75), (3.0, 17.75, 1.75)),
                   ((2.75, 17.75, 1.25), (3.0, 18.25, 1.75))):
        for part_lo, part_hi in subtract(lo, hi, [COCKPIT]):
            m.box('body', 'frame', part_lo, part_hi, 'f_dark', sym=True, stack=(20.0, 4.0),
                  name='spigolo abitacolo dietro')
    m.box('body', 'frame', (2.25, 15.75, -1.75), (2.75, 17.25, -1.5), 'f_dark', sym=True, stack=(20.0, 4.0),
          name='spigolo abitacolo davanti')
    m.box('body', 'frame', (-3.0, 15.5, -1.25), (3.0, 15.75, 1.75), 'f_dark', name='pavimento abitacolo')
    m.box('body', 'frame', (-3.25, 13.5, -0.75), (3.25, 14.0, 0.0), 'f_dark', name='trave anche')
    m.box('body', 'frame', (0.75, 13.5, -2.5), (1.5, 15.75, -1.25), 'f_joint', sym=True, name='meccanica inguine')


def torso_pieces(m):
    """I pezzi del busto: corazza, petto, spallacci, schiena, cintura, bacino."""
    # La corazza: fette ottagonali piu' strette in basso e in cima, vuote dentro (PLATING_COCKPIT). Dietro, le tre
    # fette all'altezza della cella hanno un'apertura (recess) da cui la si vede.
    mouth = (1.75, 2.75)
    back = {'B2:south': [('pannelli_schiena',)], 'M:east': [('pannelli_lato',)], 'M:west': [('pannelli_lato',)]}
    for y0, y1, x1, z0, z1, recess, details in ((17.0, 17.5, 3.75, -3.75, 2.75, None, None),
                                                (17.5, 18.0, 4.0, -4.0, 3.25, mouth, None),
                                                (18.0, 18.5, 4.25, -4.25, 3.75, mouth, None),
                                                (18.5, 19.0, 4.5, -4.5, 4.0, mouth, None),
                                                (19.0, 23.0, 4.5, -4.5, 4.25, None, back),
                                                (23.0, 23.5, 4.5, -4.25, 4.25, None, None),
                                                (23.5, 24.0, 4.0, -3.75, 4.0, None, {'B2:south': [('oblo',)]})):
        m.octagon('body', 'p1', -x1, x1, y0, y1, z0, z1, 'plate', quarter(0.22 * x1), quarter(0.45 * x1), recess=recess,
                  details=details, name=f'botte {y0}', stack=(21.0, 4.25), holes=[PLATING_COCKPIT])
    m.box('body', 'n', (-2.0, 24.0, -3.0), (2.0, 24.25, 1.25), 'n_dark', name='colletto',
          details={side: [('rivetti_fila',)] for side in SIDES})

    # Il petto: per lato un pettorale a due strati e uno piu' in fuori, la barra in mezzo con il suo giunto, le
    # clavicole.
    m.box('body', 'p1', (0.5, 19.5, -4.75), (2.5, 22.75, -4.5), 'plate', sym=True, details={'north': [('pettorale',)]},
          name='pettorale')
    m.box('body', 'p1', (2.5, 19.75, -3.75), (3.5, 22.5, -3.5), 'plate', sym=True, details={'north': [('pettorale',)]},
          name='pettorale esterno')
    m.box('body', 'p1', (0.5, 20.25, -5.0), (2.5, 22.25, -4.75), 'plate', sym=True, details={'north': [('bombatura',)]},
          name='pettorale bombatura')
    m.box('body', 'p2', (-0.25, 19.5, -4.75), (0.25, 22.75, -4.5), 'trim', details={'north': [('bulloni_v',)]},
          name='barra petto')
    m.box('body', 'p2', (-0.5, 22.75, -5.0), (0.5, 23.25, -4.5), 'trim', details={'north': [('bullone',)]},
          name='giunto Y')
    # La guida del pistone della spalla (limbs.py), da y 19 a 22,5: quando il braccio oscilla il capo del pistone sale e
    # scende, e fino a 30 gradi il suo centro resta fra quelle quote.
    m.box('body', 'p2', (3.5, 19.0, -3.75), (4.25, 22.5, -2.5), 'trim', sym=True, details={'north': [('guida',)]},
          name='staffa pistone spalla')
    m.box('body', 'p1', (0.5, 23.25, -4.5), (2.5, 23.5, -4.25), 'plate', sym=True, name='clavicola bassa')
    m.box('body', 'p1', (0.5, 23.5, -4.0), (2.25, 24.0, -3.75), 'plate', sym=True, details={'north': [('diag',)]},
          name='clavicola')
    m.box('body', 'p2', (-1.75, 19.0, -4.75), (1.75, 19.5, -4.5), 'trim', details={'north': [('sorriso',)]},
          name='sorriso')
    m.box('body', 'p1', (-2.25, 17.75, -4.5), (2.25, 18.5, -4.25), 'plate', details={'north': [('solchi_h',)]},
          name='pancia')
    m.box('body', 'p2', (1.25, 17.75, -4.75), (2.0, 18.5, -4.5), 'trim', sym=True, details={'north': [('bullone',)]},
          name='borchia pancia')

    # Gli spallacci: tre lastre parallele, inclinate di circa 28 gradi verso l'esterno. Lo scudo; una piastra piu'
    # corta, che ne sporge sopra di 0,25; e una terza spessa quanto lo scudo, 0,25 piu' in basso, che esce davanti e
    # dietro, con sei fori su ogni capo. Nessuna faccia si sovrappone a un'altra.
    top, end = (3.0, 25.25), (6.75, 23.25)
    m.rod_z('body', 'p2', top, end, -4.125, 4.125, 2.0, 'trim', sym=True, below=True, name='spallaccio')
    m.rod_z('body', 'p2', lerp(top, end, 0.08), lerp(top, end, 0.85), -3.375, 3.375, 0.5, 'trim', sym=True,
            details={'up': [('pannello',)]}, name='spallaccio piastra')
    top, end = shift(lerp(top, end, 0.12), lerp(top, end, 0.88), -0.25)
    m.rod_z('body', 'p2', top, end, -4.625, 4.75, 2.0, 'trim', sym=True, below=True, name='spallaccio muso',
            details={'north': [('fori', 2, 3)], 'south': [('fori', 2, 3)]})

    # La schiena: il dorsale in due pezzi, perche' la fetta piu' alta della corazza finisce 0,25 piu' avanti, e ai lati
    # le due turbine con il mozzo.
    m.box('body', 'p2', (-0.25, 22.25, 4.25), (0.25, 23.5, 4.5), 'trim', details={'south': [('bulloni_v',)]},
          name='dorsale basso')
    m.box('body', 'p2', (-0.25, 23.5, 4.0), (0.25, 24.5, 4.25), 'trim', details={'south': [('bulloni_v',)]},
          name='dorsale alto')
    m.box('body', 'p2', (0.5, 20.5, 4.25), (2.5, 22.5, 4.5), 'trim', sym=True, details={'south': [('turbina',)]},
          name='turbina')
    m.box('body', 'p2', (1.25, 21.25, 4.5), (1.75, 21.75, 4.75), 'trim', sym=True, name='mozzo turbina')

    # La cintura: nella scatola che arriva piu' avanti e piu' indietro il vuoto e' piu' lungo di 0,25 davanti e dietro,
    # cosi' le pareti interne delle due scatole non stanno sullo stesso piano.
    m.slab('body', 'p2', -3.5, 3.5, 16.0, 17.0, -3.75, 2.75, 'trim', name='cintura',
           details={side: [('solco',), ('rivetti_fila',)] for side in SIDES}, holes=[PLATING_COCKPIT],
           cross_holes=[((-3.0, 15.5, -2.0), (3.0, 23.25, 2.0))])

    # Il bacino, davanti e dietro.
    m.box('body', 'p1', (-0.75, 13.25, -3.5), (0.75, 15.75, -2.25), 'plate', details={'north': [('pannello',)]},
          name='conchiglia')
    m.box('body', 'p1', (-0.5, 13.0, -3.25), (0.5, 13.25, -2.5), 'plate', name='conchiglia fondo')
    m.box('body', 'p1', (-1.75, 13.5, 2.0), (1.75, 16.0, 2.75), 'plate', details={'south': [('pannello',)]},
          name='piastra posteriore')
    m.box('body', 'p2', (-0.5, 15.0, 2.75), (0.5, 15.75, 3.0), 'trim', details={'south': [('anelli',)]},
          name='borchia posteriore')


def decals(m):
    """Le due decalcomanie: una faccia sola, trasparente (l'emblema lo mette il gioco), 0,25 davanti a una piastra che
    le sta dietro per intero. Il nome del cubo e' quello del suo osso."""
    chest = m.box('body', 'decal', (0.5, 20.25, -5.25), (2.5, 22.25, -5.0), 'decal', name='pieceTorso_decal')
    chest.faces = {'north'}
    # un po' in avanti sulla spalla, perche' dietro passa il pistone esterno
    shoulder = m.box('larm', 'decal', (-8.25, 20.25, -1.5), (-8.0, 22.5, 0.75), 'decal', name='pieceLeftArm_decal')
    shoulder.faces = {'west'}
