"""Le braccia e le gambe del pesante, telaio e pezzi: si dichiara la destra, la sinistra e' lo specchio (Model.box).
Misure nello spazio di shapes.py."""
from heavy_design.shapes import SIDES, lerp


def arm_frame(m):
    """Il telaio del braccio: spalla, omero, gomito, avambraccio, mano e i due pistoni."""
    # L'omero parte da x 5,5: il suo fianco interno non sta sul piano di quelli degli anelli della corazza (x 5 e 5,25).
    # I nuclei della spalla e dell'omero riempiono la cupola e gli anelli, senza facce sovrapposte che si vedano.
    m.box('arm', 'frame', (4.5, 21.0, -1.0), (6.25, 23.0, 1.0), 'f_joint', name='shoulder ball')
    m.box('arm', 'frame', (5.5, 18.5, -0.5), (7.0, 21.0, 0.5), 'f_dark', details={side: [('bands',)] for side in SIDES},
          name='upper arm')
    m.box('arm', 'frame', (5.0, 20.5, -1.75), (7.25, 22.25, 1.75), 'f_dark', name='shoulder core',
          details={'east': [('brass_hub', 1.25)], 'north': [('frame_plate',)], 'south': [('frame_plate',)],
                   'up': [('frame_plate',)]})
    m.box('arm', 'frame', (5.75, 18.75, -1.25), (6.75, 20.5, 1.25), 'f_dark', details={'east': [('fine_ribs',)]},
          name='upper arm core')

    # Il gomito: l'asse, e sul fianco un disco con il perno, fra la cupola e l'avambraccio.
    m.box('arm', 'frame', (5.5, 17.75, -0.5), (7.75, 18.5, 0.5), 'f_dark', name='elbow axle')
    m.box('arm', 'frame', (5.0, 17.75, -0.75), (5.5, 18.75, 0.75), 'f_joint', name='inner elbow')
    m.disc_x('arm', 'frame', 7.75, 19.0, 0.0, 2.5, 'f_brass', 'elbow disc')
    m.box('arm', 'frame', (8.25, 18.75, -0.25), (8.75, 19.25, 0.25), 'f_steel', name='elbow pin')

    # L'avambraccio, con i due anelli arancioni ai capi. Quello del polso avvolge una fascia d'acciaio che ne esce
    # sopra e sotto: anello e fascia stanno fuori dai piani davanti e dietro del palmo (z -1,5 e 1,25) e da quelli dei
    # fianchi dei montanti (x 6,25 e 8,25).
    m.box('arm', 'frame', (6.25, 14.0, -0.5), (6.75, 17.75, 0.5), 'f_steel', name='inner forearm post')
    m.box('arm', 'frame', (7.75, 14.0, -0.5), (8.25, 17.5, 0.5), 'f_steel', name='outer forearm post')
    m.box('arm', 'frame', (6.5, 14.75, -1.5), (8.0, 17.25, 1.5), 'f_dark', name='forearm core',
          details={'east': [('frame_plate',), ('lamp', 0.15, 0.5)], 'north': [('frame_plate',)],
                   'south': [('frame_plate',)]})
    m.box('arm', 'frame', (6.5, 13.5, -1.25), (8.0, 14.5, 1.5), 'f_steel', name='wrist band')
    m.box('arm', 'frame', (6.0, 13.75, -1.75), (8.5, 14.0, 1.75), 'f_orange', name='wrist ring')
    m.box('arm', 'frame', (5.75, 18.0, -1.5), (7.75, 18.25, 1.5), 'f_orange', name='elbow ring')

    # La mano: il palmo, quattro dita di due falangi, il pollice.
    m.box('arm', 'frame', (5.75, 12.5, -1.5), (8.5, 13.75, 1.25), 'f_steel', details={'east': [('knuckles',)]},
          name='palm')
    for i, x0 in enumerate((5.75, 6.5, 7.25, 8.0)):
        m.box('arm', 'frame', (x0, 11.75, -1.5), (x0 + 0.5, 12.5, 0.25), 'f_steel', name=f'finger {i} upper',
              details={'north': [('finger_joint',)]})
        m.box('arm', 'frame', (x0, 10.75, -1.25), (x0 + 0.5, 11.75, 0.5), 'f_steel', name=f'finger {i} lower',
              details={'north': [('finger_joint',)]})
    m.box('arm', 'frame', (6.0, 11.75, -2.25), (6.5, 13.25, -1.5), 'f_steel', name='thumb')
    m.box('arm', 'frame', (6.0, 11.25, -2.0), (6.5, 11.75, -1.5), 'f_steel', name='thumb tip')

    # Il pistone davanti alla spalla: dalla guida sul petto (upper.py) sale verso l'esterno fino alla cupola, sotto lo
    # spallaccio. Cilindro e stelo hanno le profondita' in ottavi, fuori dai piani dei pettorali (z -3,75) e della
    # cupola (z -2,5).
    low, high = (3.75, 20.5), (6.0, 21.5)
    m.rod_z('arm', 'frame', low, lerp(low, high, 0.5), -3.625, -2.625, 1.0, 'f_steel', details={'north': [('bands',)]},
            name='shoulder cylinder')
    m.rod_z('arm', 'frame', lerp(low, high, 0.4), high, -3.375, -2.875, 0.5, 'chrome', name='shoulder rod')
    m.box('arm', 'frame', (5.75, 21.0, -3.5), (6.5, 21.75, -2.5), 'f_steel', details={'north': [('center_bolt',)]},
          name='shoulder piston socket')
    m.box('arm', 'frame', (5.75, 21.25, -2.5), (6.25, 21.75, -1.0), 'f_joint', name='shoulder piston support')

    # Il pistone esterno: dalla staffa in alto, dietro la cupola, scende in avanti fino al perno del gomito, piu' in
    # fuori del disco.
    m.box('arm', 'frame', (8.0, 22.75, 1.75), (9.5, 23.5, 2.75), 'f_steel', name='upper outer disc',
          details={'east': [('center_bolt',)], 'north': [('center_bolt',)]})
    m.box('arm', 'frame', (5.75, 22.25, 1.0), (8.25, 22.75, 2.75), 'f_dark', name='outer bracket')
    high, low = (23.0, 2.25), (19.0, 0.0)
    m.rod_x('arm', 'frame', high, lerp(high, low, 0.55), 8.5, 9.25, 0.75, 'f_steel', name='outer cylinder')
    m.rod_x('arm', 'frame', lerp(high, low, 0.45), low, 8.625, 9.125, 0.5, 'chrome', name='outer rod')


def arm_pieces(m):
    """I pezzi del braccio: cupola, anelli, avambraccio, paranocche."""
    # La cupola della spalla, tre fette, e sotto due anelli fino al gomito; fra la cupola e il primo anello resta
    # scoperto un tratto dell'omero. Il lato verso il busto e' dritto (flat_x0).
    for y0, y1, x1, z1 in ((20.25, 22.5, 8.0, 2.5), (22.5, 23.0, 7.75, 2.25), (23.0, 23.25, 7.25, 1.75)):
        m.octagon('arm', 'p1', 4.75, x1, y0, y1, -z1, z1, 'plate', 0.5, 1.0, flat_x0=True, name=f'shoulder dome {y0}',
                  stack=(21.75, 1.5))
    m.octagon('arm', 'p2', 5.0, 7.75, 19.25, 20.0, -2.25, 2.25, 'trim', 0.5, 1.0, flat_x0=True, name='arm ring 1',
              details={'M:east': [('groove',)], 'F2:north': [('groove',)], 'B2:south': [('groove',)]})
    m.octagon('arm', 'p1', 5.25, 7.5, 18.5, 19.25, -2.0, 2.0, 'plate', 0.5, 1.0, flat_x0=True, name='arm ring 2',
              details={'M:east': [('ribs',)], 'F2:north': [('ribs',)], 'B2:south': [('ribs',)]})

    # L'avambraccio, con la cassetta sul fianco e, in zona n, la canna e la lente.
    m.slab('arm', 'p1', 6.0, 8.5, 14.25, 17.75, -2.0, 2.0, 'plate', inset=0.25, name='forearm',
           details={'north': [('ribs',)], 'south': [('panel',)], 'west': [('panel',)],
                    'east': [('panel',)]})
    m.box('arm', 'p2', (8.5, 14.5, -1.75), (9.5, 17.25, 1.25), 'trim', name='forearm box',
          details={'north': [('hole_grid', 3, 2)], 'east': [('slots',)], 'south': [('panel',)]})
    m.box('arm', 'n', (8.75, 14.75, -2.75), (9.5, 15.5, -1.75), 'n_dark', details={'north': [('nozzle',)]},
          name='muzzle')
    m.box('arm', 'n', (7.0, 15.0, -2.25), (7.5, 15.5, -2.0), 'n_dark', details={'north': [('lens',)]}, name='lens')
    m.box('arm', 'p2', (5.75, 12.75, -1.75), (8.5, 13.75, -1.5), 'trim', details={'north': [('knuckles',)]},
          name='knuckle guard')


def leg_frame(m):
    """Il telaio della gamba: anca, ginocchio, stinco, caviglia, piede e i due pistoni."""
    # L'anca: il perno, e sul fianco un disco con dietro un anello arancione, dipinto anche sulla faccia interna, che
    # col solo telaio si vede. I montanti entrano nella cerniera del ginocchio, fino a y 10: non finiscono sul piano
    # del fondo della corazza della coscia (y 10,25). La coscia sono due scatole in croce, dentro la corazza e senza
    # facce sovrapposte alle sue.
    m.box('leg', 'frame', (3.5, 13.25, -0.75), (4.5, 14.0, 0.0), 'f_joint', name='hip pin')
    ring = {side: [('disc', 2.5, 'ring')] for side in ('east', 'west')}
    m.box('leg', 'frame', (4.5, 12.5, -1.5), (4.75, 15.0, 1.0), 'f_orange', details=ring, name='hip ring')
    m.disc_x('leg', 'frame', 4.75, 13.75, -0.25, 2.0, 'f_brass', 'hip disc')
    m.box('leg', 'frame', (2.0, 10.0, -1.0), (2.5, 13.0, 0.0), 'f_steel', name='inner thigh post')
    m.box('leg', 'frame', (3.0, 10.0, -1.0), (3.5, 13.0, 0.0), 'f_steel', name='outer thigh post')
    m.box('leg', 'frame', (1.25, 11.25, -1.25), (4.25, 14.25, 0.25), 'f_dark', name='hip',
          details={side: [('frame_plate',)] for side in SIDES})
    m.box('leg', 'frame', (2.0, 11.5, -2.0), (3.5, 14.0, 1.0), 'f_steel', name='thigh core',
          details={'north': [('ribs',)], 'south': [('panel',)]})

    # Il pistone della coscia: dal disco dell'anca scende in avanti fin davanti al ginocchio. Sta fra x 5,25, dove
    # finisce il disco, e 5,75, dove a riposo comincia la mano.
    high, low = (13.75, -0.25), (9.75, -1.75)
    m.rod_x('leg', 'frame', high, lerp(high, low, 0.55), 5.25, 5.75, 1.0, 'f_steel', details={'east': [('bands',)]},
            name='thigh cylinder')
    m.rod_x('leg', 'frame', lerp(high, low, 0.45), low, 5.375, 5.625, 0.5, 'chrome', name='thigh rod')

    # Il ginocchio: una cerniera, due scatole in croce, con un disco e il suo anello sul fianco esterno e un tappo su
    # quello interno.
    m.box('leg', 'frame', (1.25, 8.75, -0.5), (4.5, 10.25, 0.5), 'f_steel', details={'up': [('bands',)]},
          name='knee hinge')
    m.box('leg', 'frame', (1.5, 9.0, -0.75), (4.25, 10.0, 0.75), 'f_dark', name='knee hinge bands',
          details={'north': [('fine_ribs',)], 'south': [('fine_ribs',)]})
    m.box('leg', 'frame', (4.5, 8.25, -1.75), (4.75, 10.75, 0.75), 'f_orange', details=ring, name='knee ring')
    m.disc_x('leg', 'frame', 4.75, 9.5, -0.5, 2.0, 'f_brass', 'knee wheel')
    m.box('leg', 'frame', (0.75, 8.75, -0.75), (1.25, 10.25, 0.75), 'f_steel', details={'west': [('two_rings',)]},
          name='knee plug')
    m.box('leg', 'frame', (5.25, 9.5, -2.0), (5.75, 10.0, -1.5), 'f_joint', name='lower thigh mount')

    # Lo stinco.
    m.box('leg', 'frame', (2.0, 2.5, -0.5), (2.5, 8.75, 0.5), 'f_steel', name='inner shin post')
    m.box('leg', 'frame', (3.5, 2.5, -0.5), (4.0, 8.75, 0.5), 'f_steel', name='outer shin post')
    m.box('leg', 'frame', (2.5, 2.75, -1.0), (3.5, 8.25, 0.75), 'f_dark', name='frame shin')
    m.box('leg', 'frame', (1.25, 3.5, -1.5), (4.75, 7.75, 0.25), 'f_dark', name='shin core',
          details={'north': [('frame_plate',)], 'south': [('frame_plate',)],
                   'east': [('frame_plate',), ('lamp', 0.12, 0.3)], 'west': [('frame_plate',)]})
    m.box('leg', 'frame', (2.25, 3.75, -2.25), (3.75, 7.5, 1.0), 'f_steel', name='shin core cross',
          details={'north': [('ribs',)], 'south': [('panel',)]})

    # Il pistone dello stinco, piu' grosso: da dietro, sotto il ginocchio, scende in avanti fino al disco davanti alla
    # caviglia.
    high, low = (7.25, 0.25), (1.75, -2.75)
    m.rod_x('leg', 'frame', high, lerp(high, low, 0.5), 5.5, 6.25, 1.0, 'f_steel', details={'east': [('bands',)]},
            name='shin cylinder')
    m.rod_x('leg', 'frame', lerp(high, low, 0.45), low, 5.625, 6.125, 0.5, 'chrome', name='shin rod')
    m.box('leg', 'frame', (4.0, 7.0, -0.25), (5.75, 7.5, 0.75), 'f_joint', name='upper shin mount')
    m.disc_x('leg', 'frame', 5.5, 1.75, -2.75, 1.5, 'f_brass', 'ankle joint')
    m.box('leg', 'frame', (4.25, 1.5, -3.0), (5.5, 2.0, -1.25), 'f_joint', name='ankle joint mount')

    # La caviglia, il tallone, la staffa che regge il triangolo forato (leg_pieces) e la suola, appesa alla caviglia
    # con un perno: col solo telaio non resta staccata.
    m.box('leg', 'frame', (1.75, 1.75, -1.5), (4.25, 2.5, 1.0), 'f_joint', name='ankle')
    m.box('leg', 'frame', (2.75, 2.5, 1.0), (3.25, 4.25, 1.5), 'f_steel', name='heel tie')
    m.box('leg', 'frame', (2.0, 1.75, 1.0), (2.5, 3.25, 1.5), 'f_dark', name='inner heel post')
    m.box('leg', 'frame', (3.5, 1.75, 1.0), (4.0, 3.25, 1.5), 'f_dark', name='outer heel post')
    m.box('leg', 'frame', (4.25, 1.75, -0.75), (5.0, 3.25, 0.75), 'f_joint', name='ankle triangle bracket')
    m.box('leg', 'frame', (2.5, 0.5, -3.0), (4.0, 1.25, 2.0), 'f_dark', name='sole')
    m.box('leg', 'frame', (2.75, 1.25, -1.0), (3.75, 1.75, 0.5), 'f_joint', name='sole pin')
    m.box('leg', 'frame', (2.5, 0.0, -2.5), (4.0, 0.5, -1.5), 'f_joint', name='toe support')
    m.box('leg', 'frame', (2.5, 0.0, 0.5), (4.0, 0.5, 1.5), 'f_joint', name='heel support',
          details={'east': [('center_bolt',)], 'west': [('center_bolt',)]})


def leg_pieces(m):
    """I pezzi della gamba: coscia, stinco, triangolo della caviglia, piede."""
    for y0, y1, x0, x1, z0, z1, c1, c2 in ((14.5, 15.0, 1.25, 4.25, -2.5, 1.5, 0.5, 1.0),
                                           (11.0, 14.5, 1.0, 4.5, -3.0, 2.0, 0.75, 1.5),
                                           (10.25, 11.0, 1.5, 4.25, -2.5, 1.5, 0.5, 1.0)):
        m.octagon('leg', 'p1', x0, x1, y0, y1, z0, z1, 'plate', c1, c2, name=f'thigh {y0}', stack=(12.4, 2.75),
                  details={'F2:north': [('thigh',)], 'B2:south': [('panel',)], 'M:east': [('panel',)]})

    # Lo stinco: la fetta grande e, sopra, un bordo piu' basso davanti (y 8,25), dove sta la ginocchiera, che ai lati
    # e dietro (y 8,75). Davanti la ginocchiera con le sue costole e la griglia, sul fianco l'aletta, dietro il
    # polpaccio.
    m.octagon('leg', 'p1', 1.75, 4.5, 8.0, 8.25, -2.75, 1.75, 'plate', 0.5, 1.0, name='upper shin', stack=(5.75, 3.0))
    m.box('leg', 'p1', (1.75, 8.25, -2.25), (2.25, 8.75, 1.25), 'plate', name='inner shin wing')
    m.box('leg', 'p1', (4.0, 8.25, -2.25), (4.5, 8.75, 1.25), 'plate', name='outer shin wing')
    m.box('leg', 'p1', (2.25, 8.25, -1.75), (4.0, 8.75, 1.75), 'plate', name='upper shin back')
    m.octagon('leg', 'p1', 1.0, 5.0, 3.25, 8.0, -3.25, 2.0, 'plate', 0.75, 1.5, name='shin', stack=(5.75, 3.0),
              details={'F2:north': [('shin',)], 'M:west': [('panel',)], 'B2:south': [('calf',)]})
    m.box('leg', 'p1', (1.25, 2.25, -3.25), (4.75, 3.25, -1.75), 'plate', name='shin lip')
    m.box('leg', 'p2', (2.0, 7.0, -3.5), (4.0, 8.5, -3.25), 'trim', details={'north': [('knee',)]},
          name='knee pad')
    for i, y0 in enumerate((7.25, 7.75, 8.25)):
        m.box('leg', 'p2', (2.25, y0, -3.75), (3.75, y0 + 0.25, -3.5), 'trim', name=f'knee pad rib {i + 1}')
    m.box('leg', 'p2', (1.75, 3.5, -3.5), (4.25, 6.5, -2.5), 'trim', details={'north': [('louver', 5)]},
          name='shin grille')
    m.rod_x('leg', 'p2', (8.25, -3.0), (9.75, -3.75), 2.375, 3.625, 0.5, 'trim', name='knee spur')
    m.box('leg', 'p1', (5.0, 3.5, -2.0), (5.5, 8.25, 0.5), 'plate', details={'east': [('panel',)]},
          name='shin fin')
    m.box('leg', 'p1', (2.0, 4.25, 2.0), (4.0, 6.75, 2.25), 'plate', details={'south': [('four_grooves',)]},
          name='calf')

    # Il triangolo sul fianco della caviglia, due gradini, con dieci fori.
    m.box('leg', 'p2', (5.0, 1.75, -1.25), (5.25, 3.0, 1.25), 'trim', details={'east': [('hole_grid', 2, 4)]},
          name='ankle triangle 1')
    m.box('leg', 'p2', (5.0, 3.0, -0.75), (5.25, 3.75, 0.75), 'trim', details={'east': [('hole_grid', 1, 2)]},
          name='ankle triangle 2')

    # Il piede: una piastra sopra e, su due file, punte e talloni. Ognuno ha la base piatta, un riempimento e una
    # lastra inclinata che scende fino al bordo, 0,25 piu' larga per lato.
    m.box('leg', 'p1', (1.75, 1.25, -3.25), (4.75, 1.75, 2.25), 'plate', details={'up': [('panel',)]},
          name='foot plate')
    for x0, x1, side in ((1.5, 2.5, 'inner'), (4.0, 5.0, 'outer')):
        m.box('leg', 'p2', (x0, 0.0, -5.0), (x1, 0.5, -2.0), 'trim', name=f'{side} toe')
        m.box('leg', 'p2', (x0, 0.5, -3.5), (x1, 1.0, -2.0), 'trim', name=f'{side} toe filler')
        m.rod_x('leg', 'p2', (0.5, -5.0), (1.5, -2.0), x0 - 0.25, x1 + 0.25, 0.5, 'trim', below=True,
                name=f'{side} toe slope')
        m.box('leg', 'p2', (x0, 0.0, 1.0), (x1, 0.5, 3.75), 'trim', name=f'{side} heel')
        m.box('leg', 'p2', (x0, 0.5, 1.0), (x1, 1.0, 2.25), 'trim', name=f'{side} heel filler')
        m.rod_x('leg', 'p2', (0.5, 3.75), (1.5, 1.0), x0 - 0.25, x1 + 0.25, 0.5, 'trim', below=True,
                name=f'{side} heel slope')
