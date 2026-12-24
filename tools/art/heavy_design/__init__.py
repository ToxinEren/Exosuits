"""La grafica del telaio pesante (design exoframe pesante §14.2): forma, facce, atlante, geometria e pittura.

    shapes      il cubo, il modello e le forme composte
    upper       testa, busto e decalcomanie
    limbs       braccia e gambe
    surfaces    le facce nascoste, da non disegnare, e quelle sovrapposte, da non avere
    atlas       il rettangolo di ogni faccia
    export      le ossa e il file della geometria
    materials   la base di ogni faccia
    details     i dettagli dipinti
    shade       l'ombra e il tono
    paint       l'atlante intero e la maschera
    wear        gli stati consumati dei pezzi

build() e paint() bastano a chi genera. `heavy_design.paint` e' la funzione: le costanti del modulo con lo stesso nome
si prendono con `from heavy_design.paint import EYE_RGB`.
"""
from heavy_design import limbs, upper
from heavy_design.atlas import pack
from heavy_design.paint import paint
from heavy_design.shapes import Model
from heavy_design.surfaces import cull

__all__ = ['build', 'paint']


def build():
    """Un modello nuovo, con le facce che si vedono e i loro rettangoli. L'ordine dei cubi e' anche quello della
    pittura (paint.py). Chi cambia i cubi richiama surfaces.cull() e atlas.pack()."""
    model = Model()
    upper.head(model)
    upper.torso_frame(model)
    upper.torso_pieces(model)
    limbs.arm_frame(model)
    limbs.arm_pieces(model)
    limbs.leg_frame(model)
    limbs.leg_pieces(model)
    upper.decals(model)
    cull(model)
    pack(model)
    return model
