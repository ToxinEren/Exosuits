"""L'atlante del pesante: quanti texel prende ogni faccia, dove sta il suo rettangolo e con quali UV lo cita il file.

Dall'alto: le righe del telaio, le due decalcomanie, poi STATES fasce uguali, una per stato dei pezzi. I cubi di un
pezzo sono gli stessi in tutti gli stati, quindi si impacchetta il solo stato 0: i rettangoli degli altri sono i suoi,
piu' in basso di STATE_STEP righe per stato.
"""
from exo import FACES
from heavy_design.shapes import MIRROR_FACES

ATLAS_SIZE = 1024
DENSITY = 4                 # texel per pixel di modello
HALF = DENSITY // 2         # mezzo pixel di modello, in texel
FRAME_BAND = (0, 224)       # le righe del telaio, la seconda esclusa
STATES = 4                  # gli stati di un pezzo: 0 integro, l'ultimo rotto
STATE_STEP = 192            # le righe di uno stato
PIECE_BAND = (256, 256 + STATE_STEP)    # le righe dello stato 0
DECAL_SIZE = 14
DECAL_UV = {'pieceTorso_decal': (0, 224), 'pieceLeftArm_decal': (14, 224)}


class Shelf:
    """Una fascia di righe dell'atlante, riempita a scaffali: i rettangoli uno accanto all'altro, e a capo quando la
    riga e' piena. Lo scaffale e' alto quanto il suo rettangolo piu' alto."""

    def __init__(self, first, end):
        self.first, self.end = first, end
        self.x, self.y, self.height = 0, first, 0

    def put(self, w, h):
        if self.x + w > ATLAS_SIZE:
            self.x, self.y, self.height = 0, self.y + self.height, 0
        if w > ATLAS_SIZE or self.y + h > self.end:
            raise ValueError(f'atlante: un rettangolo di {w}x{h} texel non sta nelle righe {self.first}-{self.end - 1}')
        spot = self.x, self.y
        self.x += w
        self.height = max(self.height, h)
        return spot


def texels(length):
    return max(1, int(round(length * DENSITY)))


def face_size(cube, face):
    """Larghezza e altezza in texel di una faccia."""
    w, h, d = cube.size()
    if face in ('north', 'south'):
        return texels(w), texels(h)
    if face in ('east', 'west'):
        return texels(d), texels(h)
    return texels(w), texels(d)


def pack(model):
    """Da' un rettangolo a ogni faccia che si dipinge: dalla piu' alta alla piu' bassa, a parita' di altezza dalla
    piu' larga, a parita' di misura nell'ordine dei cubi e di FACES. Le copie specchiate usano quello del loro cubo
    (face_uv), le decalcomanie hanno un posto fisso. Riparte ogni volta da capo, come surfaces.cull().

    Le toppe (Cube.patch, Model.legacy) non spostano nulla: i cubi tolti tengono il loro rettangolo, che resta vuoto, e
    quelli aggiunti si impacchettano dopo tutti gli altri, nello spazio che segue."""
    frame, pieces = Shelf(*FRAME_BAND), Shelf(*PIECE_BAND)
    todo, added = [], []
    for cube in model.ordered():
        cube.uv = {}
        if cube.zone == 'decal':
            cube.uv = {face: (*DECAL_UV[cube.name], DECAL_SIZE, DECAL_SIZE) for face in cube.faces}
        elif cube.mirror_of is None:
            faces = [(cube, face, *face_size(cube, face)) for face in FACES if face in cube.faces]
            (added if cube.patch else todo).extend(faces)
    for faces in (todo, added):
        for cube, face, w, h in sorted(faces, key=lambda item: (-item[3], -item[2])):
            shelf = frame if cube.zone == 'frame' else pieces
            cube.uv[face] = (*shelf.put(w, h), w, h)


def face_uv(cube, face, v_offset):
    """Le UV di una faccia nel file, v_offset righe piu' in basso. Una copia specchiata cita il rettangolo della
    faccia da cui viene, da destra a sinistra (larghezza negativa)."""
    if cube.mirror_of is None:
        u, v, w, h = cube.uv[face]
        return {'uv': [u, v + v_offset], 'uv_size': [w, h]}
    u, v, w, h = cube.mirror_of.uv[MIRROR_FACES.get(face, face)]
    return {'uv': [u + w, v + v_offset], 'uv_size': [-w, h]}
