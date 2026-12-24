"""Le braccia e le gambe del pesante, telaio e pezzi: si dichiara la destra, la sinistra e' lo specchio (Model.box).
Misure nello spazio di shapes.py."""
from heavy_design.shapes import SIDES, lerp


def arm_frame(m):
    """Il telaio del braccio: spalla, omero, gomito, avambraccio, mano e i due pistoni."""
    # L'omero parte da x 5,5: il suo fianco interno non sta sul piano di quelli degli anelli della corazza (x 5 e 5,25).
    # I nuclei della spalla e dell'omero riempiono la cupola e gli anelli, senza facce sovrapposte che si vedano.
    m.box('arm', 'frame', (4.5, 21.0, -1.0), (6.25, 23.0, 1.0), 'f_joint', name='sfera spalla')
    m.box('arm', 'frame', (5.5, 18.5, -0.5), (7.0, 21.0, 0.5), 'f_dark', details={side: [('fasce',)] for side in SIDES},
          name='omero')
    m.box('arm', 'frame', (5.0, 20.5, -1.75), (7.25, 22.25, 1.75), 'f_dark', name='nucleo spalla',
          details={'east': [('mozzo_ottone', 1.25)], 'north': [('piastra_telaio',)], 'south': [('piastra_telaio',)],
                   'up': [('piastra_telaio',)]})
    m.box('arm', 'frame', (5.75, 18.75, -1.25), (6.75, 20.5, 1.25), 'f_dark', details={'east': [('cost_v',)]},
          name='nucleo omero')

    # Il gomito: l'asse, e sul fianco un disco con il perno, fra la cupola e l'avambraccio.
    m.box('arm', 'frame', (5.5, 17.75, -0.5), (7.75, 18.5, 0.5), 'f_dark', name='asse gomito')
    m.box('arm', 'frame', (5.0, 17.75, -0.75), (5.5, 18.75, 0.75), 'f_joint', name='gomito interno')
    m.disc_x('arm', 'frame', 7.75, 19.0, 0.0, 2.5, 'f_brass', 'disco gomito')
    m.box('arm', 'frame', (8.25, 18.75, -0.25), (8.75, 19.25, 0.25), 'f_steel', name='perno gomito')

    # L'avambraccio, con i due anelli arancioni ai capi. Quello del polso avvolge una fascia d'acciaio che ne esce
    # sopra e sotto: anello e fascia stanno fuori dai piani davanti e dietro del palmo (z -1,5 e 1,25) e da quelli dei
    # fianchi dei montanti (x 6,25 e 8,25).
    m.box('arm', 'frame', (6.25, 14.0, -0.5), (6.75, 17.75, 0.5), 'f_steel', name='montante avambraccio int')
    m.box('arm', 'frame', (7.75, 14.0, -0.5), (8.25, 17.5, 0.5), 'f_steel', name='montante avambraccio est')
    m.box('arm', 'frame', (6.5, 14.75, -1.5), (8.0, 17.25, 1.5), 'f_dark', name='nucleo avambraccio',
          details={'east': [('piastra_telaio',), ('spia', 0.15, 0.5)], 'north': [('piastra_telaio',)],
                   'south': [('piastra_telaio',)]})
    m.box('arm', 'frame', (6.5, 13.5, -1.25), (8.0, 14.5, 1.5), 'f_steel', name='fascia polso')
    m.box('arm', 'frame', (6.0, 13.75, -1.75), (8.5, 14.0, 1.75), 'f_orange', name='polso')
    m.box('arm', 'frame', (5.75, 18.0, -1.5), (7.75, 18.25, 1.5), 'f_orange', name='anello gomito')

    # La mano: il palmo, quattro dita di due falangi, il pollice.
    m.box('arm', 'frame', (5.75, 12.5, -1.5), (8.5, 13.75, 1.25), 'f_steel', details={'east': [('nocche',)]},
          name='palmo')
    for i, x0 in enumerate((5.75, 6.5, 7.25, 8.0)):
        m.box('arm', 'frame', (x0, 11.75, -1.5), (x0 + 0.5, 12.5, 0.25), 'f_steel', details={'north': [('falange',)]},
              name=f'dito {i} alto')
        m.box('arm', 'frame', (x0, 10.75, -1.25), (x0 + 0.5, 11.75, 0.5), 'f_steel', details={'north': [('falange',)]},
              name=f'dito {i} basso')
    m.box('arm', 'frame', (6.0, 11.75, -2.25), (6.5, 13.25, -1.5), 'f_steel', name='pollice')
    m.box('arm', 'frame', (6.0, 11.25, -2.0), (6.5, 11.75, -1.5), 'f_steel', name='punta pollice')

    # Il pistone davanti alla spalla: dalla guida sul petto (upper.py) sale verso l'esterno fino alla cupola, sotto lo
    # spallaccio. Cilindro e stelo hanno le profondita' in ottavi, fuori dai piani dei pettorali (z -3,75) e della
    # cupola (z -2,5).
    low, high = (3.75, 20.5), (6.0, 21.5)
    m.rod_z('arm', 'frame', low, lerp(low, high, 0.5), -3.625, -2.625, 1.0, 'f_steel', details={'north': [('fasce',)]},
            name='cilindro spalla')
    m.rod_z('arm', 'frame', lerp(low, high, 0.4), high, -3.375, -2.875, 0.5, 'chrome', name='stelo spalla')
    m.box('arm', 'frame', (5.75, 21.0, -3.5), (6.5, 21.75, -2.5), 'f_steel', details={'north': [('bullone',)]},
          name='presa pistone spalla')
    m.box('arm', 'frame', (5.75, 21.25, -2.5), (6.25, 21.75, -1.0), 'f_joint', name='supporto presa spalla')

    # Il pistone esterno: dalla staffa in alto, dietro la cupola, scende in avanti fino al perno del gomito, piu' in
    # fuori del disco.
    m.box('arm', 'frame', (8.0, 22.75, 1.75), (9.5, 23.5, 2.75), 'f_steel', name='disco esterno alto',
          details={'east': [('bullone',)], 'north': [('bullone',)]})
    m.box('arm', 'frame', (5.75, 22.25, 1.0), (8.25, 22.75, 2.75), 'f_dark', name='staffa esterna')
    high, low = (23.0, 2.25), (19.0, 0.0)
    m.rod_x('arm', 'frame', high, lerp(high, low, 0.55), 8.5, 9.25, 0.75, 'f_steel', name='cilindro esterno')
    m.rod_x('arm', 'frame', lerp(high, low, 0.45), low, 8.625, 9.125, 0.5, 'chrome', name='stelo esterno')


def arm_pieces(m):
    """I pezzi del braccio: cupola, anelli, avambraccio, paranocche."""
    # La cupola della spalla, tre fette, e sotto due anelli fino al gomito; fra la cupola e il primo anello resta
    # scoperto un tratto dell'omero. Il lato verso il busto e' dritto (flat_x0).
    for y0, y1, x1, z1 in ((20.25, 22.5, 8.0, 2.5), (22.5, 23.0, 7.75, 2.25), (23.0, 23.25, 7.25, 1.75)):
        m.octagon('arm', 'p1', 4.75, x1, y0, y1, -z1, z1, 'plate', 0.5, 1.0, flat_x0=True, name=f'cupola {y0}',
                  stack=(21.75, 1.5))
    m.octagon('arm', 'p2', 5.0, 7.75, 19.25, 20.0, -2.25, 2.25, 'trim', 0.5, 1.0, flat_x0=True, name='anello braccio 1',
              details={'M:east': [('solco',)], 'F2:north': [('solco',)], 'B2:south': [('solco',)]})
    m.octagon('arm', 'p1', 5.25, 7.5, 18.5, 19.25, -2.0, 2.0, 'plate', 0.5, 1.0, flat_x0=True, name='anello braccio 2',
              details={'M:east': [('nervature',)], 'F2:north': [('nervature',)], 'B2:south': [('nervature',)]})

    # L'avambraccio, con la cassetta sul fianco e, in zona n, la canna e la lente.
    m.slab('arm', 'p1', 6.0, 8.5, 14.25, 17.75, -2.0, 2.0, 'plate', inset=0.25, name='avambraccio',
           details={'north': [('nervature',)], 'south': [('pannello',)], 'west': [('pannello',)],
                    'east': [('pannello',)]})
    m.box('arm', 'p2', (8.5, 14.5, -1.75), (9.5, 17.25, 1.25), 'trim', name='cassetta',
          details={'north': [('fori', 3, 2)], 'east': [('feritoie',)], 'south': [('pannello',)]})
    m.box('arm', 'n', (8.75, 14.75, -2.75), (9.5, 15.5, -1.75), 'n_dark', details={'north': [('ugello',)]},
          name='canna')
    m.box('arm', 'n', (7.0, 15.0, -2.25), (7.5, 15.5, -2.0), 'n_dark', details={'north': [('lente',)]}, name='lente')
    m.box('arm', 'p2', (5.75, 12.75, -1.75), (8.5, 13.75, -1.5), 'trim', details={'north': [('nocche',)]},
          name='paranocche')


def leg_frame(m):
    """Il telaio della gamba: anca, ginocchio, stinco, caviglia, piede e i due pistoni."""
    # L'anca: il perno, e sul fianco un disco con dietro un anello arancione, dipinto anche sulla faccia interna, che
    # col solo telaio si vede. I montanti entrano nella cerniera del ginocchio, fino a y 10: non finiscono sul piano
    # del fondo della corazza della coscia (y 10,25). La coscia sono due scatole in croce, dentro la corazza e senza
    # facce sovrapposte alle sue.
    m.box('leg', 'frame', (3.5, 13.25, -0.75), (4.5, 14.0, 0.0), 'f_joint', name='perno anca')
    ring = {side: [('disco', 2.5, 'anello')] for side in ('east', 'west')}
    m.box('leg', 'frame', (4.5, 12.5, -1.5), (4.75, 15.0, 1.0), 'f_orange', details=ring, name='anello anca')
    m.disc_x('leg', 'frame', 4.75, 13.75, -0.25, 2.0, 'f_brass', 'disco anca')
    m.box('leg', 'frame', (2.0, 10.0, -1.0), (2.5, 13.0, 0.0), 'f_steel', name='montante coscia int')
    m.box('leg', 'frame', (3.0, 10.0, -1.0), (3.5, 13.0, 0.0), 'f_steel', name='montante coscia est')
    m.box('leg', 'frame', (1.25, 11.25, -1.25), (4.25, 14.25, 0.25), 'f_dark', name='anca',
          details={side: [('piastra_telaio',)] for side in SIDES})
    m.box('leg', 'frame', (2.0, 11.5, -2.0), (3.5, 14.0, 1.0), 'f_steel', name='nucleo coscia',
          details={'north': [('nervature',)], 'south': [('pannello',)]})

    # Il pistone della coscia: dal disco dell'anca scende in avanti fin davanti al ginocchio. Sta fra x 5,25, dove
    # finisce il disco, e 5,75, dove a riposo comincia la mano.
    high, low = (13.75, -0.25), (9.75, -1.75)
    m.rod_x('leg', 'frame', high, lerp(high, low, 0.55), 5.25, 5.75, 1.0, 'f_steel', details={'east': [('fasce',)]},
            name='cilindro coscia')
    m.rod_x('leg', 'frame', lerp(high, low, 0.45), low, 5.375, 5.625, 0.5, 'chrome', name='stelo coscia')

    # Il ginocchio: una cerniera, due scatole in croce, con un disco e il suo anello sul fianco esterno e un tappo su
    # quello interno.
    m.box('leg', 'frame', (1.25, 8.75, -0.5), (4.5, 10.25, 0.5), 'f_steel', details={'up': [('fasce',)]},
          name='cerniera ginocchio')
    m.box('leg', 'frame', (1.5, 9.0, -0.75), (4.25, 10.0, 0.75), 'f_dark', name='cerniera ginocchio fasce',
          details={'north': [('cost_v',)], 'south': [('cost_v',)]})
    m.box('leg', 'frame', (4.5, 8.25, -1.75), (4.75, 10.75, 0.75), 'f_orange', details=ring, name='anello ginocchio')
    m.disc_x('leg', 'frame', 4.75, 9.5, -0.5, 2.0, 'f_brass', 'ruota ginocchio')
    m.box('leg', 'frame', (0.75, 8.75, -0.75), (1.25, 10.25, 0.75), 'f_steel', details={'west': [('anelli',)]},
          name='tappo ginocchio')
    m.box('leg', 'frame', (5.25, 9.5, -2.0), (5.75, 10.0, -1.5), 'f_joint', name='attacco basso coscia')

    # Lo stinco.
    m.box('leg', 'frame', (2.0, 2.5, -0.5), (2.5, 8.75, 0.5), 'f_steel', name='montante stinco int')
    m.box('leg', 'frame', (3.5, 2.5, -0.5), (4.0, 8.75, 0.5), 'f_steel', name='montante stinco est')
    m.box('leg', 'frame', (2.5, 2.75, -1.0), (3.5, 8.25, 0.75), 'f_dark', name='stinco telaio')
    m.box('leg', 'frame', (1.25, 3.5, -1.5), (4.75, 7.75, 0.25), 'f_dark', name='nucleo stinco',
          details={'north': [('piastra_telaio',)], 'south': [('piastra_telaio',)],
                   'east': [('piastra_telaio',), ('spia', 0.12, 0.3)], 'west': [('piastra_telaio',)]})
    m.box('leg', 'frame', (2.25, 3.75, -2.25), (3.75, 7.5, 1.0), 'f_steel', name='nucleo stinco croce',
          details={'north': [('nervature',)], 'south': [('pannello',)]})

    # Il pistone dello stinco, piu' grosso: da dietro, sotto il ginocchio, scende in avanti fino al disco davanti alla
    # caviglia.
    high, low = (7.25, 0.25), (1.75, -2.75)
    m.rod_x('leg', 'frame', high, lerp(high, low, 0.5), 5.5, 6.25, 1.0, 'f_steel', details={'east': [('fasce',)]},
            name='cilindro stinco')
    m.rod_x('leg', 'frame', lerp(high, low, 0.45), low, 5.625, 6.125, 0.5, 'chrome', name='stelo stinco')
    m.box('leg', 'frame', (4.0, 7.0, -0.25), (5.75, 7.5, 0.75), 'f_joint', name='attacco alto stinco')
    m.disc_x('leg', 'frame', 5.5, 1.75, -2.75, 1.5, 'f_brass', 'snodo caviglia')
    m.box('leg', 'frame', (4.25, 1.5, -3.0), (5.5, 2.0, -1.25), 'f_joint', name='attacco snodo caviglia')

    # La caviglia, il tallone, la staffa che regge il triangolo forato (leg_pieces) e la suola, appesa alla caviglia
    # con un perno: col solo telaio non resta staccata.
    m.box('leg', 'frame', (1.75, 1.75, -1.5), (4.25, 2.5, 1.0), 'f_joint', name='caviglia')
    m.box('leg', 'frame', (2.75, 2.5, 1.0), (3.25, 4.25, 1.5), 'f_steel', name='tirante tallone')
    m.box('leg', 'frame', (2.0, 1.75, 1.0), (2.5, 3.25, 1.5), 'f_dark', name='montante tallone int')
    m.box('leg', 'frame', (3.5, 1.75, 1.0), (4.0, 3.25, 1.5), 'f_dark', name='montante tallone est')
    m.box('leg', 'frame', (4.25, 1.75, -0.75), (5.0, 3.25, 0.75), 'f_joint', name='staffa triangolo')
    m.box('leg', 'frame', (2.5, 0.5, -3.0), (4.0, 1.25, 2.0), 'f_dark', name='suola')
    m.box('leg', 'frame', (2.75, 1.25, -1.0), (3.75, 1.75, 0.5), 'f_joint', name='perno suola')
    m.box('leg', 'frame', (2.5, 0.0, -2.5), (4.0, 0.5, -1.5), 'f_joint', name='appoggio punta')
    m.box('leg', 'frame', (2.5, 0.0, 0.5), (4.0, 0.5, 1.5), 'f_joint', name='appoggio tallone',
          details={'east': [('bullone',)], 'west': [('bullone',)]})


def leg_pieces(m):
    """I pezzi della gamba: coscia, stinco, triangolo della caviglia, piede."""
    for y0, y1, x0, x1, z0, z1, c1, c2 in ((14.5, 15.0, 1.25, 4.25, -2.5, 1.5, 0.5, 1.0),
                                           (11.0, 14.5, 1.0, 4.5, -3.0, 2.0, 0.75, 1.5),
                                           (10.25, 11.0, 1.5, 4.25, -2.5, 1.5, 0.5, 1.0)):
        m.octagon('leg', 'p1', x0, x1, y0, y1, z0, z1, 'plate', c1, c2, name=f'coscia {y0}', stack=(12.4, 2.75),
                  details={'F2:north': [('coscia',)], 'B2:south': [('pannello',)], 'M:east': [('pannello',)]})

    # Lo stinco: la fetta grande e, sopra, un bordo piu' basso davanti (y 8,25), dove sta la ginocchiera, che ai lati
    # e dietro (y 8,75). Davanti la ginocchiera con le sue costole e la griglia, sul fianco l'aletta, dietro il
    # polpaccio.
    m.octagon('leg', 'p1', 1.75, 4.5, 8.0, 8.25, -2.75, 1.75, 'plate', 0.5, 1.0, name='stinco alto', stack=(5.75, 3.0))
    m.box('leg', 'p1', (1.75, 8.25, -2.25), (2.25, 8.75, 1.25), 'plate', name='ala stinco int')
    m.box('leg', 'p1', (4.0, 8.25, -2.25), (4.5, 8.75, 1.25), 'plate', name='ala stinco est')
    m.box('leg', 'p1', (2.25, 8.25, -1.75), (4.0, 8.75, 1.75), 'plate', name='stinco alto dietro')
    m.octagon('leg', 'p1', 1.0, 5.0, 3.25, 8.0, -3.25, 2.0, 'plate', 0.75, 1.5, name='stinco', stack=(5.75, 3.0),
              details={'F2:north': [('schiniere',)], 'M:west': [('pannello',)], 'B2:south': [('polpaccio',)]})
    m.box('leg', 'p1', (1.25, 2.25, -3.25), (4.75, 3.25, -1.75), 'plate', name='stinco labbro')
    m.box('leg', 'p2', (2.0, 7.0, -3.5), (4.0, 8.5, -3.25), 'trim', details={'north': [('ginocchiera',)]},
          name='ginocchiera')
    for i, y0 in enumerate((7.25, 7.75, 8.25)):
        m.box('leg', 'p2', (2.25, y0, -3.75), (3.75, y0 + 0.25, -3.5), 'trim', name=f'costola ginocchiera {i + 1}')
    m.box('leg', 'p2', (1.75, 3.5, -3.5), (4.25, 6.5, -2.5), 'trim', details={'north': [('lamelle', 5)]},
          name='griglia stinco')
    m.rod_x('leg', 'p2', (8.25, -3.0), (9.75, -3.75), 2.375, 3.625, 0.5, 'trim', name='sperone')
    m.box('leg', 'p1', (5.0, 3.5, -2.0), (5.5, 8.25, 0.5), 'plate', details={'east': [('pannello',)]},
          name='aletta stinco')
    m.box('leg', 'p1', (2.0, 4.25, 2.0), (4.0, 6.75, 2.25), 'plate', details={'south': [('costole_polpaccio',)]},
          name='polpaccio')

    # Il triangolo sul fianco della caviglia, due gradini, con dieci fori.
    m.box('leg', 'p2', (5.0, 1.75, -1.25), (5.25, 3.0, 1.25), 'trim', details={'east': [('fori', 2, 4)]},
          name='triangolo caviglia 1')
    m.box('leg', 'p2', (5.0, 3.0, -0.75), (5.25, 3.75, 0.75), 'trim', details={'east': [('fori', 1, 2)]},
          name='triangolo caviglia 2')

    # Il piede: una piastra sopra e, su due file, punte e talloni. Ognuno ha la base piatta, un riempimento e una
    # lastra inclinata che scende fino al bordo, 0,25 piu' larga per lato.
    m.box('leg', 'p1', (1.75, 1.25, -3.25), (4.75, 1.75, 2.25), 'plate', details={'up': [('pannello',)]},
          name='piastra piede')
    for x0, x1, side in ((1.5, 2.5, 'int'), (4.0, 5.0, 'est')):
        m.box('leg', 'p2', (x0, 0.0, -5.0), (x1, 0.5, -2.0), 'trim', name=f'punta {side}')
        m.box('leg', 'p2', (x0, 0.5, -3.5), (x1, 1.0, -2.0), 'trim', name=f'punta {side} riempimento')
        m.rod_x('leg', 'p2', (0.5, -5.0), (1.5, -2.0), x0 - 0.25, x1 + 0.25, 0.5, 'trim', below=True,
                name=f'punta {side} pendenza')
        m.box('leg', 'p2', (x0, 0.0, 1.0), (x1, 0.5, 3.75), 'trim', name=f'tallone {side}')
        m.box('leg', 'p2', (x0, 0.5, 1.0), (x1, 1.0, 2.25), 'trim', name=f'tallone {side} riempimento')
        m.rod_x('leg', 'p2', (0.5, 3.75), (1.5, 1.0), x0 - 0.25, x1 + 0.25, 0.5, 'trim', below=True,
                name=f'tallone {side} pendenza')
