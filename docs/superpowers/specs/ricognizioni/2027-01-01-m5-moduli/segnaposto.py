#!/usr/bin/env python3
"""Segnaposto dei moduli nel formato dell'incarico (§4, §6): geometria, atlante e maschera per i due telai.
   python3 segnaposto.py <cartella> [--pieno N]   con --pieno ogni telaio ha N cubi (spezza le scatole), per i conti dei tempi."""
import json, os, struct, sys, zlib

TOP = {'armorHead': (0, 24, 0), 'armorBody': (0, 24, 0), 'armorRightArm': (-5, 22, 0), 'armorLeftArm': (5, 22, 0),
       'armorRightLeg': (-2, 12, 0), 'armorLeftLeg': (2, 12, 0)}
# una piastrella di 16 texel per materiale: colore, acceso
MATERIALS = {'steel': ((74, 79, 85), False), 'light': ((138, 143, 150), False), 'brass': ((176, 137, 62), False),
             'copper': ((168, 96, 60), False), 'lamp': ((226, 44, 32), True), 'lens': ((70, 226, 96), True),
             'flame_in': ((255, 240, 150), True), 'flame_out': ((255, 140, 32), True)}
TILE = {name: (i * 16, 0) for i, name in enumerate(MATERIALS)}


def build(heavy):
    b = {}  # osso -> (padre, perno, [(materiale, x0, x1, y0, y1, z0, z1)]) per il lato destro o il centro
    if not heavy:
        b['moduleJetpack'] = ('armorBody', None, [('steel', s * 3.5, s * 6, 16, 26.5, 10.5, 14.5) for s in (1, -1)]
                              + [('copper', s * 3.75, s * 5.75, 14, 16, 11.25, 13.75) for s in (1, -1)]
                              + [('lamp', s * 4.25, s * 5.25, 22, 24, 14.25, 14.75) for s in (1, -1)]
                              + [('light', -6, 6, 26.25, 27.5, 11.25, 13.25)])
        for side, s in (('Right', -1), ('Left', 1)):
            b['moduleJetpack_flame' + side] = ('moduleJetpack', (s * 4.75, 14, 12.5), [
                ('flame_out', s * 4, s * 5.5, 8, 14, 11.75, 13.25), ('flame_in', s * 4.25, s * 5.25, 6, 13.75, 12, 13)])
            leg, arm = 'armor%sLeg' % side, 'armor%sArm' % side
            b['moduleShockwave' + side] = (leg, None, [('steel', s * 1.25, s * 5.25, 1.25, 2.75, 5.25, 7.25),
                                                       ('copper', s * 6.35, s * 7.75, 1, 5.5, .75, 3.75)])
            b['moduleShockwave' + side + '_ram'] = ('moduleShockwave' + side, (s * 3.25, 2.75, 6.25),
                                                    [('light', s * 2, s * 4.5, 1, 2.5, 5.5, 7)])
            b['moduleServos' + side] = (leg, None, [('brass', s * 6.35, s * 7, 3, 6.25, -4, -.5)])
            b['moduleServos' + side + '_wheel'] = ('moduleServos' + side, (s * 7.25, 4.625, -2.25), [
                ('steel', s * 7, s * 7.75, 3.125, 6.125, -2.75, -1.75), ('light', s * 7.05, s * 7.7, 4.125, 5.125, -3.75, -.75)])
            b['moduleBlade' + side] = (arm, None, [('steel', s * 13.6, s * 13.85, 9.75, 18.25, -2.25, 2.25),
                                                   ('brass', s * 13.85, s * 15.25, 17, 18.25, -2.25, 2.25),
                                                   ('copper', s * 15, s * 15.25, 9.75, 17, -2.25, 2.25)])
            b['moduleBlade' + side + '_edge'] = ('moduleBlade' + side, (s * 14.4, 10, 0),
                                                 [('light', s * 14.15, s * 14.65, 10, 16.75, -1.5, 1.5)])
        b['moduleNightVision'] = ('armorHead', None, [('brass', s * 5.35, s * 5.6, 27.5, 29.5, -2, 0) for s in (1, -1)])
        b['moduleNightVision_visor'] = ('moduleNightVision', (0, 28.5, -1), [
            ('steel', -3.5, 3.5, 28.25, 31, -7.5, -6.5), ('lens', -2.75, 2.75, 28.75, 30.5, -7.75, -7.25)])
    else:
        b['moduleJetpack'] = ('armorBody', None, [('steel', s * 2.25, s * 5.25, 18, 24.5, 5.25, 9.25) for s in (1, -1)]
                              + [('copper', s * 2.75, s * 4.75, 16, 18, 6.25, 8.25) for s in (1, -1)]
                              + [('lamp', s * 3.25, s * 4.25, 22, 23.5, 9, 9.5) for s in (1, -1)]
                              + [('light', -2.25, 2.25, 22.5, 24, 5.5, 8)])
        for side, s in (('Right', -1), ('Left', 1)):
            b['moduleJetpack_flame' + side] = ('moduleJetpack', (s * 3.75, 16, 7.25), [
                ('flame_out', s * 3, s * 4.5, 10, 16, 6.5, 8), ('flame_in', s * 3.25, s * 4.25, 8, 15.75, 6.75, 7.75)])
            leg, arm = 'armor%sLeg' % side, 'armor%sArm' % side
            b['moduleShockwave' + side] = (leg, None, [('steel', s * 1.5, s * 4.75, 4, 6.75, 3, 4.75)])
            b['moduleShockwave' + side + '_ram'] = ('moduleShockwave' + side, (s * 3.125, 4, 4),
                                                    [('light', s * 2.25, s * 4, 1.75, 4.5, 3.25, 4.5)])
            b['moduleServos' + side] = (leg, None, [('brass', s * 6.35, s * 6.75, 6.75, 9.5, -2, 1)])
            b['moduleServos' + side + '_wheel'] = ('moduleServos' + side, (s * 7, 8.125, -.5), [
                ('steel', s * 6.75, s * 7.5, 6.875, 9.375, -.875, -.125), ('light', s * 6.8, s * 7.45, 7.75, 8.5, -1.75, .75)])
            b['moduleBlade' + side] = (arm, None, [('steel', s * 9.75, s * 10, 11.25, 17.5, -1.5, 1.5),
                                                   ('brass', s * 10, s * 11.25, 16.5, 17.5, -1.5, 1.5),
                                                   ('copper', s * 11, s * 11.25, 11.25, 16.5, -1.5, 1.5)])
            b['moduleBlade' + side + '_edge'] = ('moduleBlade' + side, (s * 10.5, 11.5, 0),
                                                 [('light', s * 10.25, s * 10.75, 11.5, 16.25, -1, 1)])
        b['moduleNightVision'] = ('armorHead', None, [('brass', s * 1.85, s * 2.1, 26, 27.25, -1.5, -.25) for s in (1, -1)])
        b['moduleNightVision_visor'] = ('moduleNightVision', (0, 26.5, -.75), [
            ('steel', -2, 2, 26.75, 28.25, -3.75, -3.35), ('lens', -1.5, 1.5, 27, 28, -4, -3.6)])
    return b


def cubes_of(boxes, pieces):
    out = []
    for material, xa, xb, y0, y1, z0, z1 in boxes:
        x0, x1 = min(xa, xb), max(xa, xb)
        n = pieces
        for i in range(n):  # spezzata in altezza in n fette, per arrivare al numero di cubi voluto
            ya, yb = y0 + (y1 - y0) * i / n, y0 + (y1 - y0) * (i + 1) / n
            size = [x1 - x0, yb - ya, z1 - z0]
            u, v = TILE[material]
            uv = {}
            for face, (w, h) in {'north': (0, 1), 'south': (0, 1), 'east': (2, 1), 'west': (2, 1), 'up': (0, 2),
                                 'down': (0, 2)}.items():
                uv[face] = {'uv': [u, v], 'uv_size': [max(1, min(16, round(size[w] * 2))), max(1, min(16, round(size[h] * 2)))]}
            out.append({'origin': [round(x0, 4), round(ya, 4), round(z0, 4)], 'size': [round(s, 4) for s in size], 'uv': uv})
    return out


def write_png(path, side, tiles):
    rows = []
    for y in range(side):
        row = bytearray([0])
        for x in range(side):
            row += bytes(tiles.get((x // 16, y // 16), (0, 0, 0, 0)))
        rows.append(bytes(row))
    def chunk(tag, data):
        return struct.pack('>I', len(data)) + tag + data + struct.pack('>I', zlib.crc32(tag + data))
    with open(path, 'wb') as f:
        f.write(b'\x89PNG\r\n\x1a\n' + chunk(b'IHDR', struct.pack('>IIBBBBB', side, side, 8, 6, 0, 0, 0))
                + chunk(b'IDAT', zlib.compress(b''.join(rows), 9)) + chunk(b'IEND', b''))


def main():
    out = sys.argv[1]
    full = int(sys.argv[3]) if len(sys.argv) > 3 else 0
    for heavy in (False, True):
        name, side = ('exoframe_heavy_modules', 512) if heavy else ('exoframe_modules', 256)
        bones = [{'name': n, 'pivot': list(p)} for n, p in TOP.items()]
        parts = build(heavy)
        total = sum(len(boxes) for _, _, boxes in parts.values())
        pieces = 1
        extra = 0
        if full:
            pieces, extra = divmod(full, total)
        for bone, (parent, pivot, boxes) in parts.items():
            cubes = []
            for box in boxes:
                n = pieces + (1 if extra > 0 else 0)
                extra -= 1 if extra > 0 else 0
                cubes += cubes_of([box], n)
            bones.append({'name': bone, 'parent': parent, 'pivot': list(pivot or TOP[parent]), 'cubes': cubes})
        geo = {'format_version': '1.12.0', 'minecraft:geometry': [{'description': {
            'identifier': 'geometry.' + name, 'texture_width': side, 'texture_height': side, 'visible_bounds_width': 4,
            'visible_bounds_height': 6, 'visible_bounds_offset': [0, 2, 0]}, 'bones': bones}]}
        os.makedirs(os.path.join(out, 'geo'), exist_ok=True)
        os.makedirs(os.path.join(out, 'textures/entity'), exist_ok=True)
        with open(os.path.join(out, 'geo', name + '.geo.json'), 'w') as f:
            json.dump(geo, f, separators=(',', ':'))
        atlas = {(x // 16, y // 16): MATERIALS[m][0] + (255,) for m, (x, y) in TILE.items()}
        mask = {(x // 16, y // 16): MATERIALS[m][0] + (255,) for m, (x, y) in TILE.items() if MATERIALS[m][1]}
        write_png(os.path.join(out, 'textures/entity', name + '.png'), side, atlas)
        write_png(os.path.join(out, 'textures/entity', name + '_glowmask.png'), side, mask)
        print(name, len(bones), 'ossa', sum(len(b.get('cubes', ())) for b in bones), 'cubi')


main()
