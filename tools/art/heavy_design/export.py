"""Le ossa del pesante e la sua geometria, nella forma del file .geo.json (design exoframe pesante §14.5)."""
from exo import FACES, TOP_BONES
from heavy_design.atlas import ATLAS_SIZE, STATES, STATE_STEP, face_uv

# Le ossa della mod, come nella geometria del telaio di oggi: per ogni osso di primo livello (exo.TOP_BONES, senza
# cubi) l'osso del telaio, poi i pezzi stato per stato e zona per zona, poi la decalcomania della parte se c'e'; ogni
# figlio ha il perno del padre e nessuna rotazione. Fanno eccezione le ossa a parte del telaio (Model.bone), che il
# pesante ha in piu': frame<Parte>_<nome>, figlie di frame<Parte>, subito dopo di lui, ognuna con il suo perno.
ZONES = ('p1', 'p2', 'n')
# il pezzo di ogni parte (il nome dopo "armor"), se non ha lo stesso nome della parte
PIECES = {'Head': 'Helmet', 'Body': 'Torso'}
DECALS = {'Body': 'pieceTorso_decal', 'LeftArm': 'pieceLeftArm_decal'}
# parte -> il gruppo dei suoi cubi (shapes.Cube)
GROUPS = {'Head': 'head', 'Body': 'body', 'RightArm': 'rarm', 'LeftArm': 'larm', 'RightLeg': 'rleg', 'LeftLeg': 'lleg'}


def child_bones(part):
    """Le ossa figlie di una parte, nell'ordine della geometria della mod."""
    piece = PIECES.get(part, part)
    names = ['frame' + part]
    names += [f'piece{piece}_s{state}_{zone}' for state in range(STATES) for zone in ZONES]
    if part in DECALS:
        names.append(DECALS[part])
    return names


def content(bone):
    """La zona dei cubi di un osso figlio e lo stato del pezzo; il telaio e le decalcomanie hanno solo lo stato 0."""
    if bone.startswith('frame'):
        return 'frame', 0
    if bone in DECALS.values():
        return 'decal', 0
    _, state, zone = bone.split('_')
    return zone, int(state[1:])


def cube_json(cube, state):
    """Un cubo del file, con le UV dello stato dato. La x cambia segno, quindi l'origine e' il vertice con la x
    massima; gli angoli cambiano segno attorno a x e y, non attorno a z, come li legge il gioco (design exoframe
    pesante §10.1)."""
    def rounded(*values):
        return [round(v, 4) for v in values]

    out = {'origin': rounded(-cube.hi[0], cube.lo[1], cube.lo[2]), 'size': rounded(*cube.size())}
    if cube.rotation:
        (px, py, pz), (rx, ry, rz) = cube.pivot, cube.rotation
        out['pivot'] = rounded(-px, py, pz)
        out['rotation'] = rounded(-rx, -ry, rz)
    out['uv'] = {face: face_uv(cube, face, state * STATE_STEP) for face in FACES if face in cube.faces}
    return out


def bones(model):
    """Le ossa con i loro cubi. Un osso figlio ha sempre l'elenco, anche vuoto; uno di primo livello non ce l'ha
    mai."""
    out = []
    for top, pivot in TOP_BONES:
        part = top[len('armor'):]
        out.append({'name': top, 'pivot': list(pivot)})
        for name in child_bones(part):
            zone, state = content(name)
            cubes = [cube_json(c, state) for c in model.cubes
                     if c.group == GROUPS[part] and c.zone == zone and not c.bone]
            out.append({'name': name, 'parent': top, 'pivot': list(pivot), 'cubes': cubes})
            if zone == 'frame':
                for extra in extra_bones(model, part):
                    x, y, z = model.pivots[GROUPS[part], extra]
                    cubes = [cube_json(c, 0) for c in model.cubes
                             if c.group == GROUPS[part] and c.zone == 'frame' and c.bone == extra]
                    out.append({'name': f'{name}_{extra}', 'parent': name, 'pivot': [round(v, 4) for v in (-x, y, z)],
                                'cubes': cubes})
    return out


def extra_bones(model, part):
    """I nomi delle ossa a parte del telaio di una parte (Model.bone), nell'ordine in cui sono dichiarate."""
    return [name for group, name in model.pivots if group == GROUPS[part]]


def geometry(model):
    return {
        'format_version': '1.12.0',
        'minecraft:geometry': [{
            'description': {
                'identifier': 'geometry.exoframe_heavy',
                'texture_width': ATLAS_SIZE,
                'texture_height': ATLAS_SIZE,
                'visible_bounds_width': 4,
                'visible_bounds_height': 6,
                'visible_bounds_offset': [0, 3, 0],
            },
            'bones': bones(model),
        }],
    }
