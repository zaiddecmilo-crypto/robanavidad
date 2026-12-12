"""Genera modelo GeckoLib (huesos), animaciones, texturas y GUI de Robanavidad.exe.
Ejecutar:  python3 tools/gen_assets.py   (necesita Pillow)"""
import json, math, os, random
from PIL import Image, ImageDraw, ImageFont

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.join(HERE, '..', 'src', 'main', 'resources', 'assets', 'robanavidad_exe')
R = lambda *p: os.path.join(ROOT, *p)
for d in ['textures/entity', 'textures/gui', 'textures/block', 'geo', 'animations',
          'models/block', 'models/item', 'blockstates', 'lang']:
    os.makedirs(R(d), exist_ok=True)
random.seed(7)
TEX = 128

# Paleta (nada de negro/blanco puro)
FUR=(94,150,72); FUR_D=(66,112,54); FUR_L=(126,176,96); BELLY=(150,190,112)
HAND=(74,124,62); FOOT=(58,96,50); BONE=(222,214,196)
SCARF=(176,46,42); SCARF_D=(122,30,32); SCARF_L=(214,92,72)
EYE=(232,196,58); IRIS=(200,36,36); TEETH=(232,226,210); MOUTH=(70,20,28)
NOSE=(40,54,38); ANT=(152,118,84); ANT_D=(112,84,60); DARK=(30,40,30)

# ------------------------------------------------------------------ MODELO
bones, cubes = [], []
def bone(n, p, pv): bones.append(dict(name=n, parent=p, pivot=pv))
def cube(b, o, s, k): cubes.append(dict(bone=b, origin=o, size=s, kind=k))
def mir(o, s): return [-(o[0] + s[0]), o[1], o[2]]

bone('root', None, [0, 0, 0])
bone('torso', 'root', [0, 12, 0])
cube('torso', [-5, 12, -3], [10, 12, 6], 'fur')
cube('torso', [-4, 12.5, -4.5], [8, 6, 2], 'belly')
bone('neck', 'torso', [0, 24, 0]);  cube('neck', [-2, 24, -2], [4, 3, 4], 'fur')
bone('scarf', 'torso', [0, 25, 0]); cube('scarf', [-3.5, 23.5, -3.5], [7, 3, 7], 'scarf')
bone('scarf_tail', 'scarf', [0, 24, 3.5]); cube('scarf_tail', [-1.5, 13, 3.5], [3, 11, 1], 'scarf')
bone('head', 'neck', [0, 27, 0])
cube('head', [-4, 28, -4], [8, 7, 8], 'head')
cube('head', [-2, 28.2, -6], [4, 3, 2], 'snout')
bone('jaw', 'head', [0, 27.5, 3]);  cube('jaw', [-3.5, 26.5, -4], [7, 2, 7], 'jaw')

def sided(name, parent, pivot_r, cube_list):
    for s in ('r', 'l'):
        pv = list(pivot_r) if s == 'r' else [-pivot_r[0], pivot_r[1], pivot_r[2]]
        bone(f'{name}_{s}', parent.replace('{s}', s), pv)
        for o, sz, k in cube_list:
            cube(f'{name}_{s}', o if s == 'r' else mir(o, sz), sz, k)

sided('ear', 'head', [-4, 32, 0], [([-6, 31, -0.5], [2, 3, 1], 'fur')])
sided('antler', 'head', [-3, 35, 0], [
    ([-3.5, 35, -0.5], [1, 6, 1], 'antler'), ([-5.5, 37, -0.5], [2, 1, 1], 'antler'),
    ([-5.5, 38, -0.5], [1, 2, 1], 'antler'), ([-4.5, 39, -0.5], [1, 1, 1], 'antler')])
sided('arm', 'torso', [-6.5, 23, 0], [([-8, 16, -1.5], [3, 8, 3], 'fur')])
sided('forearm', 'arm_{s}', [-6.5, 16, 0], [([-8, 8, -1.5], [3, 8, 3], 'fur')])
sided('hand', 'forearm_{s}', [-6.5, 8, 0], [
    ([-8.5, 5, -2], [4, 3, 4], 'hand'), ([-8.5, 3, -1.5], [1, 2, 1], 'claw'),
    ([-7, 3, -1.5], [1, 2, 1], 'claw'), ([-5.5, 3, -1.5], [1, 2, 1], 'claw')])
sided('leg', 'root', [-2.5, 12, 0], [([-4.5, 6, -2], [4, 6, 4], 'fur')])
sided('shin', 'leg_{s}', [-2.5, 6, 0], [([-4.5, 1.5, -2], [4, 5, 4], 'fur')])
sided('foot', 'shin_{s}', [-2.5, 1.5, 0], [([-4.5, 0, -5], [4, 2, 7], 'foot')])

# empaquetado de UV (caja Bedrock)
for c in cubes:
    w, h, d = c['size']; c['fw'] = int(2 * (d + w)); c['fh'] = int(d + h)
x = y = rowh = 0
for c in sorted(cubes, key=lambda c: -c['fh']):
    if x + c['fw'] > TEX: x = 0; y += rowh + 1; rowh = 0
    c['uv'] = [x, y]; x += c['fw'] + 1; rowh = max(rowh, c['fh'])
assert y + rowh <= TEX, 'textura demasiado pequeña'

geo_bones = []
for b in bones:
    e = {'name': b['name'], 'pivot': b['pivot']}
    if b['parent']: e['parent'] = b['parent']
    cs = [dict(origin=c['origin'], size=c['size'], uv=c['uv']) for c in cubes if c['bone'] == b['name']]
    if cs: e['cubes'] = cs
    geo_bones.append(e)
json.dump({'format_version': '1.12.0', 'minecraft:geometry': [{
    'description': {'identifier': 'geometry.robanavidad', 'texture_width': TEX, 'texture_height': TEX,
                    'visible_bounds_width': 4, 'visible_bounds_height': 4, 'visible_bounds_offset': [0, 1.5, 0]},
    'bones': geo_bones}]}, open(R('geo', 'robanavidad.geo.json'), 'w'), indent=1)

# ------------------------------------------------------------------ TEXTURA
img = Image.new('RGBA', (TEX, TEX), (0, 0, 0, 0)); px = img.load()
glow = Image.new('RGBA', (TEX, TEX), (0, 0, 0, 0)); gx = glow.load()
def nz(c, a=7): return tuple(max(0, min(255, v + random.randint(-a, a))) for v in c) + (255,)
def rect(x0, y0, w, h, col, a=7, target=None):
    t = target or px
    for yy in range(y0, y0 + h):
        for xx in range(x0, x0 + w): t[xx, yy] = nz(col, a) if a else col + (255,)
def faces(u, v, w, h, d):
    return {'up': (u + d, v, w, d), 'down': (u + d + w, v, w, d), 'west': (u, v + d, d, h),
            'north': (u + d, v + d, w, h), 'east': (u + d + w, v + d, d, h), 'south': (u + 2 * d + w, v + d, w, h)}
BASE = dict(fur=FUR, belly=BELLY, hand=HAND, foot=FOOT, claw=BONE, head=FUR, snout=FUR_L, jaw=FUR_D, antler=ANT, scarf=SCARF)
for c in cubes:
    w, h, d = map(int, c['size']); u, v = c['uv']; k = c['kind']; F = faces(u, v, w, h, d)
    for name, (fx, fy, fw, fh) in F.items():
        if k == 'scarf':
            for yy in range(fy, fy + fh):
                col = SCARF_D if (yy - fy) % 4 == 0 else (SCARF_L if (yy - fy) % 7 == 3 else SCARF)
                rect(fx, yy, fw, 1, col, 6)
        elif k == 'antler':
            rect(fx, fy, fw, fh, ANT, 6)
            if fh > 1: rect(fx, fy + fh - 1, fw, 1, ANT_D, 4)
        else:
            rect(fx, fy, fw, fh, BASE[k], 9)
            for _ in range(max(1, fw * fh // 14)):            # manchas de pelaje
                px[fx + random.randrange(fw), fy + random.randrange(fh)] = nz(random.choice([FUR_D, FUR_L]) if k in ('fur', 'head') else BASE[k], 4)
    nx, ny, nw, nh = F['north']
    if k == 'head':
        for i, (dx, dy) in enumerate([(0, 0), (1, 0), (2, 1), (5, 1), (6, 0), (7, 0)]): px[nx + dx, ny + dy] = DARK + (255,)  # cejas enfadadas
        for ex in (1, 5):
            for dx in (0, 1):
                for dy in (2, 3):
                    px[nx + ex + dx, ny + dy] = EYE + (255,); gx[nx + ex + dx, ny + dy] = EYE + (255,)
            ix = nx + ex + (1 if ex == 1 else 0); px[ix, ny + 3] = IRIS + (255,); gx[ix, ny + 3] = IRIS + (255,)
        for dx in (2, 5): px[nx + dx, ny + 5] = FUR_D + (255,)
    if k == 'snout':
        px[nx + 1, ny] = NOSE + (255,); px[nx + 2, ny] = NOSE + (255,)
    if k == 'jaw':
        for dx in range(nw): px[nx + dx, ny] = (TEETH if dx % 2 == 0 else MOUTH) + (255,)
    if k == 'belly':
        for dx in (2, 5): px[nx + dx, ny + 3] = FUR_D + (255,)
img.save(R('textures', 'entity', 'robanavidad.png'))
glow.save(R('textures', 'entity', 'robanavidad_glowmask.png'))

# ------------------------------------------------------------------ GUI
S = 8
def supers(size, fn):
    im = Image.new('RGBA', (size * S, size * S), (0, 0, 0, 0)); fn(ImageDraw.Draw(im), S)
    return im.resize((size, size), Image.LANCZOS)

def portrait(dr, s):
    dr.rectangle([0, 0, 64 * s, 64 * s], fill=(24, 34, 30, 255))
    for sx in (1, -1):
        cx = 32 * s
        pts = lambda *p: [(cx + sx * (a - 32) * s, b * s) for a, b in p]
        dr.line(pts((24, 22), (18, 10), (16, 3)), fill=ANT + (255,), width=3 * s)
        dr.line(pts((20, 14), (12, 12)), fill=ANT + (255,), width=2 * s)
        dr.line(pts((18, 8), (23, 4)), fill=ANT + (255,), width=2 * s)
        dr.polygon(pts((14, 30), (6, 26), (13, 38)), fill=FUR_D + (255,))
    dr.ellipse([12 * s, 16 * s, 52 * s, 58 * s], fill=FUR + (255,))
    dr.ellipse([14 * s, 38 * s, 50 * s, 60 * s], fill=FUR_D + (255,))
    dr.ellipse([22 * s, 34 * s, 42 * s, 48 * s], fill=FUR_L + (255,))
    dr.ellipse([29 * s, 35 * s, 35 * s, 39 * s], fill=NOSE + (255,))
    for sx in (-1, 1):
        ex = 32 + sx * 9
        dr.ellipse([(ex - 5) * s, 28 * s, (ex + 5) * s, 36 * s], fill=EYE + (255,))
        dr.ellipse([(ex - 2 + (-sx)) * s, 29 * s, (ex + 2 + (-sx)) * s, 35 * s], fill=IRIS + (255,))
        dr.line([((ex - sx * 6) * s, 24 * s), ((ex + sx * 5) * s, 29 * s)], fill=DARK + (255,), width=2 * s)
    dr.ellipse([20 * s, 42 * s, 44 * s, 54 * s], fill=MOUTH + (255,))
    for i in range(6):
        tx = 22 + i * 3.8
        dr.polygon([(tx * s, 44 * s), ((tx + 3.4) * s, 44 * s), ((tx + 1.7) * s, 49 * s)], fill=TEETH + (255,))
    for i in range(0, 14):
        dr.rectangle([0, (56 + i * 0.6) * s, 64 * s, 64 * s], fill=(SCARF if i % 3 else SCARF_D) + (255,)) if i == 0 else None
supers(64, portrait).save(R('textures', 'gui', 'portrait_robanavidad.png'))

def arrow(dr, s):
    pts = [(16 * s, 2 * s), (28 * s, 27 * s), (16 * s, 20 * s), (4 * s, 27 * s)]
    dr.polygon(pts, fill=(80, 60, 24, 255)); 
    inner = [(16 * s, 6 * s), (24.5 * s, 23.5 * s), (16 * s, 18 * s), (7.5 * s, 23.5 * s)]
    dr.polygon(inner, fill=(242, 211, 107, 255))
supers(32, arrow).save(R('textures', 'gui', 'arrow.png'))

g = Image.new('RGBA', (32, 32), (0, 0, 0, 0)); d = ImageDraw.Draw(g)
d.rectangle([6, 14, 26, 28], fill=(46, 22, 24, 255)); d.rectangle([7, 15, 25, 27], fill=(190, 52, 48, 255))
d.rectangle([5, 10, 27, 14], fill=(46, 22, 24, 255)); d.rectangle([6, 11, 26, 13], fill=(224, 78, 66, 255))
d.rectangle([15, 10, 17, 28], fill=(70, 150, 80, 255))
d.rectangle([9, 5, 15, 9], fill=(46, 22, 24, 255)); d.rectangle([17, 5, 23, 9], fill=(46, 22, 24, 255))
d.rectangle([10, 6, 14, 8], fill=(70, 150, 80, 255)); d.rectangle([18, 6, 22, 8], fill=(70, 150, 80, 255))
d.rectangle([14, 8, 18, 11], fill=(96, 180, 104, 255))
g.save(R('textures', 'gui', 'icon_gift.png'))

# foto de perfil PLACEHOLDER (reemplázala por la del creador, 64x64 PNG)
pf = Image.new('RGBA', (64, 64), (176, 46, 42, 255)); pd = ImageDraw.Draw(pf)
try: font = ImageFont.load_default(size=22)
except TypeError: font = ImageFont.load_default()
pd.text((32, 32), 'XMC', fill=(240, 232, 214, 255), font=font, anchor='mm')
pf.save(R('textures', 'gui', 'creator_pfp.png'))

# bloque regalo
def block(top):
    im = Image.new('RGBA', (16, 16)); p = im.load()
    for yy in range(16):
        for xx in range(16):
            col = nz(SCARF, 8)
            if xx in (7, 8) or (top and yy in (7, 8)): col = nz((62, 140, 76), 6)
            if xx in (0, 15) or yy in (0, 15): col = nz(SCARF_D, 5)
            p[xx, yy] = col
    if top:
        for xx, yy in [(6, 6), (9, 6), (6, 9), (9, 9), (7, 7), (8, 8), (7, 8), (8, 7)]: p[xx, yy] = (110, 190, 118, 255)
    return im
block(False).save(R('textures', 'block', 'regalo_maldito_side.png'))
block(True).save(R('textures', 'block', 'regalo_maldito_top.png'))
json.dump({'variants': {'': {'model': 'robanavidad_exe:block/regalo_maldito'}}}, open(R('blockstates', 'regalo_maldito.json'), 'w'))
json.dump({'parent': 'minecraft:block/cube_column', 'textures': {
    'end': 'robanavidad_exe:block/regalo_maldito_top', 'side': 'robanavidad_exe:block/regalo_maldito_side'}},
    open(R('models', 'block', 'regalo_maldito.json'), 'w'))
json.dump({'parent': 'robanavidad_exe:block/regalo_maldito'}, open(R('models', 'item', 'regalo_maldito.json'), 'w'))
for lang, d_ in {'es_es': {'block.robanavidad_exe.regalo_maldito': 'Regalo Maldito',
                           'entity.robanavidad_exe.robanavidad': 'Robanavidad.exe'},
                 'en_us': {'block.robanavidad_exe.regalo_maldito': 'Cursed Gift',
                           'entity.robanavidad_exe.robanavidad': 'Robanavidad.exe'}}.items():
    json.dump(d_, open(R('lang', lang + '.json'), 'w'), ensure_ascii=False, indent=1)

# ------------------------------------------------------------------ ANIMACIONES
T = lambda t: repr(round(t, 4))
def sample(L, fn, n=8):
    return {T(L * i / n): fn(L * i / n) for i in range(n + 1)}
def cyc(L, A, B, S, F0, F1, C, bob, lean, scarf, jaw, head_x):
    w = lambda t: 2 * math.pi * t / L
    b = {
     'leg_r': sample(L, lambda t: [A * math.cos(w(t)), 0, 0]),
     'leg_l': sample(L, lambda t: [A * math.cos(w(t) + math.pi), 0, 0]),
     'shin_r': sample(L, lambda t: [6 + S * max(0, math.sin(w(t))), 0, 0]),
     'shin_l': sample(L, lambda t: [6 + S * max(0, -math.sin(w(t))), 0, 0]),
     'arm_r': sample(L, lambda t: [-B * math.cos(w(t)), 0, 0]),
     'arm_l': sample(L, lambda t: [B * math.cos(w(t)), 0, 0]),
     'forearm_r': sample(L, lambda t: [-(F0 + F1 * (0.5 + 0.5 * math.cos(w(t)))), 0, 0]),
     'forearm_l': sample(L, lambda t: [-(F0 + F1 * (0.5 - 0.5 * math.cos(w(t)))), 0, 0]),
     'torso': {'rotation': sample(L, lambda t: [lean, C * math.cos(w(t)), 0]),
               'position': sample(L, lambda t: [0, bob * abs(math.sin(w(t))), 0])},
     'head': sample(L, lambda t: [head_x, -C * 0.8 * math.cos(w(t)), 0]),
     'scarf_tail': sample(L, lambda t: [scarf + 6 * math.sin(w(t)), 0, 0]),
     'jaw': {T(0): [jaw, 0, 0], T(L): [jaw, 0, 0]},
    }
    return b
def pack(b):
    out = {}
    for k, v in b.items():
        out[k] = v if 'rotation' in v or 'position' in v else {'rotation': v}
    return out
walk = dict(loop=True, animation_length=1.0, bones=pack(cyc(1.0, 28, 20, 38, 12, 18, 5, 0.9, 3, 10, 6, -2)))
run = dict(loop=True, animation_length=0.6, bones=pack(cyc(0.6, 55, 60, 70, 70, 6, 6, 1.6, 14, 40, 14, -12)))
L = 4.0; w4 = lambda t: 2 * math.pi * t / L
idle = dict(loop=True, animation_length=L, bones=pack({
    'torso': sample(L, lambda t: [1.5 + 1.5 * math.sin(w4(t)), 0, 0]),
    'head': sample(L, lambda t: [-1 + 2 * math.sin(w4(t) + 1), 12 * math.sin(w4(t)), 0]),
    'forearm_r': sample(L, lambda t: [-8 - 3 * math.sin(w4(t)), 0, 0]),
    'forearm_l': sample(L, lambda t: [-8 - 3 * math.sin(w4(t) + 2), 0, 0]),
    'arm_r': sample(L, lambda t: [2 * math.sin(w4(t)), 0, 0]),
    'arm_l': sample(L, lambda t: [-2 * math.sin(w4(t)), 0, 0]),
    'scarf_tail': sample(L, lambda t: [6 + 5 * math.sin(w4(t) + 1), 0, 0]),
    'jaw': sample(L, lambda t: [2 + 2 * math.sin(w4(t)), 0, 0]),
    'antler_r': sample(L, lambda t: [0, 0, 1.5 * math.sin(w4(t))]),
    'antler_l': sample(L, lambda t: [0, 0, -1.5 * math.sin(w4(t))])}))
attack = dict(loop=False, animation_length=0.9, bones=pack({
    'arm_r': {T(0): [0, 0, 0], T(.25): [-150, 0, 0], T(.4): [-160, 0, 0], T(.5): [-20, 0, 0], T(.9): [0, 0, 0]},
    'arm_l': {T(0): [0, 0, 0], T(.25): [-150, 0, 0], T(.4): [-160, 0, 0], T(.5): [-20, 0, 0], T(.9): [0, 0, 0]},
    'forearm_r': {T(0): [-5, 0, 0], T(.25): [-40, 0, 0], T(.5): [-10, 0, 0], T(.9): [-5, 0, 0]},
    'forearm_l': {T(0): [-5, 0, 0], T(.25): [-40, 0, 0], T(.5): [-10, 0, 0], T(.9): [-5, 0, 0]},
    'torso': {T(0): [0, 0, 0], T(.25): [-18, 0, 0], T(.5): [26, 0, 0], T(.9): [0, 0, 0]},
    'head': {T(0): [0, 0, 0], T(.25): [-15, 0, 0], T(.5): [20, 0, 0], T(.9): [0, 0, 0]},
    'jaw': {T(0): [0, 0, 0], T(.25): [40, 0, 0], T(.5): [8, 0, 0], T(.9): [0, 0, 0]},
    'scarf_tail': {T(0): [10, 0, 0], T(.25): [-10, 0, 0], T(.5): [45, 0, 0], T(.9): [10, 0, 0]}}))
L = 2.0
jawk = {0: 0, .15: 16, .3: 2, .5: 20, .65: 4, .9: 14, 1.1: 0, 1.3: 18, 1.5: 3, 1.75: 14, 2.0: 0}
talk = dict(loop=True, animation_length=L, bones=pack({
    'jaw': {T(k): [v, 0, 0] for k, v in jawk.items()},
    'head': {T(0): [0, 0, 0], T(.5): [5, 6, 0], T(1.0): [-3, -4, 0], T(1.5): [5, 5, 0], T(2.0): [0, 0, 0]},
    'torso': sample(L, lambda t: [2 + 1.5 * math.sin(2 * math.pi * t / L), 0, 0]),
    'arm_r': {T(0): [-10, 0, 0], T(.5): [-60, 0, 0], T(1.0): [-30, 0, 0], T(1.5): [-60, 0, 0], T(2.0): [-10, 0, 0]},
    'forearm_r': {T(0): [-20, 0, 0], T(.5): [-70, 0, 0], T(1.0): [-40, 0, 0], T(1.5): [-70, 0, 0], T(2.0): [-20, 0, 0]},
    'forearm_l': sample(L, lambda t: [-10, 0, 0]),
    'scarf_tail': sample(L, lambda t: [6 + 4 * math.sin(2 * math.pi * t / L), 0, 0])}))
death = dict(loop='hold_on_last_frame', animation_length=0.95, bones=pack({
    'leg_r': {T(0): [0, 0, 0], T(.4): [-30, 0, 0], T(.95): [-40, 0, 0]},
    'leg_l': {T(0): [0, 0, 0], T(.4): [-30, 0, 0], T(.95): [-40, 0, 0]},
    'shin_r': {T(0): [5, 0, 0], T(.4): [75, 0, 0], T(.95): [90, 0, 0]},
    'shin_l': {T(0): [5, 0, 0], T(.4): [75, 0, 0], T(.95): [90, 0, 0]},
    'torso': {T(0): [0, 0, 0], T(.4): [22, 0, 0], T(.95): [30, 0, 0]},
    'head': {T(0): [0, 0, 0], T(.4): [30, 0, 0], T(.95): [35, 0, 0]},
    'jaw': {T(0): [0, 0, 0], T(.4): [30, 0, 0], T(.95): [32, 0, 0]},
    'arm_r': {T(0): [0, 0, 0], T(.4): [-15, 0, 0], T(.95): [-30, 0, 0]},
    'arm_l': {T(0): [0, 0, 0], T(.4): [-15, 0, 0], T(.95): [-30, 0, 0]},
    'root': {'rotation': {T(0): [0, 0, 0], T(.4): [0, 0, 0], T(.95): [0, 0, 90]}}}))
json.dump({'format_version': '1.8.0', 'animations': {
    'animation.robanavidad.idle': idle, 'animation.robanavidad.walk': walk, 'animation.robanavidad.run': run,
    'animation.robanavidad.attack': attack, 'animation.robanavidad.talk': talk, 'animation.robanavidad.death': death}},
    open(R('animations', 'robanavidad.animation.json'), 'w'), indent=1)
print('OK: huesos =', len(bones), ' cubos =', len(cubes))
