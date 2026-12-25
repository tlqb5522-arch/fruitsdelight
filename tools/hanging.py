"""Quả treo dưới tán và quả xanh: texture, mô hình, loot, worldgen, tên dịch. Chạy lại được nhiều lần."""
import json, os, random
from PIL import Image
R = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src', 'main', 'resources')
A, D = 'assets/fruitsdelight/', 'data/fruitsdelight/'
ID = lambda n: 'fruitsdelight:' + n
def w(p, o):
    p = os.path.join(R, p); os.makedirs(os.path.dirname(p), exist_ok=True)
    with open(p, 'w', encoding='utf-8', newline='\n') as f: f.write(json.dumps(o, indent=2, ensure_ascii=False) + '\n')
def r(p):
    with open(os.path.join(R, p), encoding='utf-8') as f: return json.load(f)
def h(c): return tuple(int(c[i:i + 2], 16) for i in (0, 2, 4)) + (255,)
def load(p): return Image.open(os.path.join(R, A, 'textures', p + '.png')).convert('RGBA')
def save(im, p): im.save(os.path.join(R, A, 'textures', p + '.png'))

GREEN = ['3f6a24', '55862e', '6fa23c', '8dbd52', 'b4d880']
# tên: (kiểu, rộng, cao, màu quả tối -> sáng, màu cuống/đài, cánh hoa, nhụy, số quả, tên Việt, tên Anh, tên quả xanh Việt)
FRUITS = {
 'apple': ('one', 6, 6, ['7a1010', 'a01818', 'c82424', 'e44a3c', 'ffb0a0'], '5a3a1c', 'f4f4ea', 'e8d070', (1, 2), 'Quả táo', 'Apple', 'Táo xanh'),
 'pear': ('pear', 6, 5, ['7d861c', '9ea62a', 'bcc43a', 'd6dc5c', 'f4f6b0'], '5a4a1c', 'f2f0dc', 'e6a83a', (1, 2), 'Quả lê', 'Pear', 'Lê xanh'),
 'hawberry': ('bunch', 3, 3, ['7a1020', 'a0182c', 'cc2840', 'e85468', 'ffb4bc'], '7a5a2c', 'f6f4ec', 'e8b83c', (2, 3), 'Chùm sơn tra', 'Hawberries', 'Sơn tra xanh'),
 'lychee': ('bunch', 3, 3, ['7a1434', 'a02448', 'c43c60', 'e06c88', 'ffc4d0'], '7a5a2c', 'f4e27a', 'e0b030', (2, 3), 'Chùm vải', 'Lychees', None),
 'persimmon': ('one', 6, 4, ['a03c10', 'c45418', 'e47028', 'f49448', 'ffd0a0'], '5a7a2a', 'f6d23c', '7a4a1c', (1, 2), 'Quả hồng', 'Persimmon', 'Hồng xanh'),
 'peach': ('one', 6, 6, ['c04c44', 'dc6c60', 'f09080', 'f8b4a0', 'ffe0d4'], '4f8a34', 'e86cc0', 'f4d04c', (1, 2), 'Quả đào', 'Peach', 'Đào xanh'),
 'orange': ('one', 6, 6, ['b85a0c', 'd87812', 'f0962a', 'fcb450', 'ffdca0'], '4d8a34', 'f8f6ea', 'e8d050', (1, 2), 'Quả cam', 'Orange', 'Cam xanh'),
 'mangosteen': ('one', 5, 5, ['2c0e1c', '441830', '5e2844', '7a3c58', 'a87088'], '6f9a3c', 'ee78c8', 'f4d8ec', (1, 2), 'Quả măng cụt', 'Mangosteen', 'Măng cụt xanh'),
 'bayberry': ('bunch', 3, 3, ['280a20', '44122e', '641c40', '86345a', 'b46c90'], '5a7a2a', 'ee7c58', 'f8c090', (2, 3), 'Chùm thanh mai', 'Bayberries', 'Thanh mai xanh'),
 'kiwi': ('one', 5, 6, ['4a2f18', '614022', '7a5430', '946c42', 'b8966a'], '5a3a1c', 'f4f6d8', 'b4d04c', (1, 2), 'Quả kiwi', 'Kiwi', 'Kiwi xanh'),
 'fig': ('pear', 6, 5, ['6e4050', '8c5866', 'a8747c', 'c09a88', 'dcc8a8'], '6f8a3c', 'a8b84c', 'd0d880', (1, 2), 'Quả sung', 'Fig', 'Sung xanh'),
}
# ---- Texture: thân quả (0,0), mặt trên (7,0), mặt dưới (7,6), cánh hoa (0,10), cuống (14,0) ----
def sheet(pal, wd, hd, cap=None, petal=None, center=None, seed=1):
    im = Image.new('RGBA', (16, 16)); rr = random.Random(seed)
    def region(x0, y0, a, b, shade):
        for x in range(a):
            for y in range(b): im.putpixel((x0 + x, y0 + y), h(pal[max(0, min(4, round(shade(x, y, a, b) + rr.random() * 0.5 - 0.25)))]))
    region(0, 0, 7, 8, lambda *a: 2)
    region(0, 0, wd, hd, lambda x, y, a, b: 3.0 - 2.2 * y / max(1, b - 1) + (0.6 if x < a / 2 else -0.3))
    if wd >= 4: im.putpixel((1, 1), h(pal[4])); im.putpixel((2, 1), h(pal[4]))
    region(7, 0, 6, 6, lambda x, y, a, b: 3.2 - (0.8 if x in (0, a - 1) or y in (0, b - 1) else 0))
    region(7, 6, 6, 6, lambda x, y, a, b: 0.9 + (0.5 if 0 < x < a - 1 and 0 < y < b - 1 else 0))
    if cap:
        m = wd // 2
        for x, y in ((m - 1, m - 1), (m, m - 1), (m - 1, m), (m, m)) if wd % 2 == 0 else ((m, m), (m - 1, m), (m + 1, m), (m, m - 1), (m, m + 1)): im.putpixel((7 + x, y), h(cap))
    for y in range(16): im.putpixel((14, y), h('6b5a2e' if y % 3 else '55702c'))
    if petal:
        for x in range(5):
            for y in range(5): im.putpixel((x, 10 + y), h(center if (x, y) == (2, 2) or (x + y) % 4 == 0 and 0 < x < 4 else petal))
    return im
def box(a, b, cx, y, cz, part='body'):
    x0, z0 = cx - a / 2, cz - a / 2
    if part == 'stem': u = {'side': [14, 0, 14 + a, b], 'up': [14, 0, 14 + a, a], 'down': [14, 0, 14 + a, a]}
    elif part == 'petal': u = {'side': [0, 10, a, 10 + b], 'up': [0, 10, a, 10 + a], 'down': [0, 10, a, 10 + a]}
    else: u = {'side': [0, 0, a, b], 'up': [7, 0, 7 + a, a], 'down': [7, 6, 7 + a, 6 + a]}
    return {'from': [x0, y, z0], 'to': [x0 + a, y + b, z0 + a], 'faces': {f: {'uv': u.get(f, u['side']), 'texture': '#fruit'} for f in ('up', 'down', 'north', 'south', 'east', 'west')}}
stem = lambda y: box(1, 16 - y, 8, y, 8, 'stem')
def shape(kind, a, b):
    bud = [box(5, 1, 8, 14, 8, 'petal'), box(3, 3, 8, 11, 8), stem(15)]
    if kind == 'bunch':
        return [bud, [box(2, 2, *p) for p in ((6, 12, 7), (9, 11, 7), (8, 9, 9), (10, 13, 10))] + [stem(11)],
                [box(3, 3, *p) for p in ((5.5, 11, 6.5), (9.5, 10, 5.5), (10.5, 11, 9.5), (6.5, 9, 9.5), (8.5, 6, 7.5))] + [stem(8)]]
    if kind == 'pear': return [bud, [box(4, 4, 8, 8, 8), box(2, 2, 8, 12, 8), stem(14)], [box(a, b, 8, 6, 8), box(4, 3, 8, 11, 8), stem(14)]]
    return [bud, [box(4, 4, 8, 10, 8), stem(14)], [box(a, b, 8, 14 - b, 8), stem(14)]]

def green_item(n):
    """Quả xanh vẽ lại từ hình quả chín theo độ sáng (táo thì vẽ mới)."""
    if n == 'apple':
        rows = ['................', '........b.......', '.......bkgg.....', '.......b.gk.....', '...ooooboooo....', '..ollmmdmmmmo...', '.olwwlmmmmmmdo..', '.olwllmmmmmmdo..', '.ollllmmmmmmdo..', '.olllmmmmmmddo..', '.ommmmmmmmmddo..', '..ommmmmmmddo...', '..odmmmmmdddo...', '...oddmmdddo....', '....ooooooo.....', '................']
        P = {'o': '33521c', 'd': '557f2c', 'm': '7aa83e', 'l': '9cc65a', 'w': 'dcf0b0', 'b': '5a3a1c', 'k': '2c5a26', 'g': '4f9a3c'}
        im = Image.new('RGBA', (16, 16))
        for y, row in enumerate(rows):
            for x, c in enumerate(row[:16]):
                if c in P: im.putpixel((x, y), h(P[c]))
        return im
    im = load(f'item/{n}'); lum = lambda p: .3 * p[0] + .59 * p[1] + .11 * p[2]
    px = [(x, y) for x in range(16) for y in range(16) if im.getpixel((x, y))[3]]
    leafy = lambda p: p[1] > p[0] + 12 and p[1] > p[2] + 12 and n not in ('pear', 'kiwi')
    body = [p for p in px if not leafy(im.getpixel(p))]; ls = [lum(im.getpixel(p)) for p in body]; lo, hi = min(ls), max(ls)
    cols = ['2c4a1a', '446e26', '5f9034', '7cb046', '9ccc62', 'cbe89c']; out = im.copy()
    for p in body: out.putpixel(p, h(cols[min(5, int((lum(im.getpixel(p)) - lo) / (hi - lo + 1) * 6))]))
    return out

vi, en, greens = {}, {}, []
for i, (n, (kind, a, b, pal, cap, petal, center, (lo, hi), tv, te, gv)) in enumerate(FRUITS.items()):
    save(sheet(GREEN, 3, 3, None, petal, center, i), f'block/hanging_{n}_stage0')
    s1 = 2 if kind == 'bunch' else 4
    save(sheet(GREEN, s1, s1, cap, seed=20 + i), f'block/hanging_{n}_stage1'); save(sheet(pal, a, b, cap, seed=40 + i), f'block/hanging_{n}_stage2')
    for k, els in enumerate(shape(kind, a, b)):
        t = ID(f'block/hanging_{n}_stage{k}'); w(A + f'models/block/hanging_{n}_age{k}.json', {'parent': 'minecraft:block/block', 'textures': {'particle': t, 'fruit': t}, 'elements': els})
    w(A + f'blockstates/hanging_{n}.json', {'variants': {f'age={k}': {'model': ID(f'block/hanging_{n}_age{k}')} for k in range(3)}})
    leaf = r(A + f'models/block/{n}_leaves.json')['textures']; leaf = leaf.get('all') or next(iter(leaf.values()))
    for m in ('flowers', 'fruits'):
        w(A + f'models/block/{n}_{m}.json', {'parent': 'minecraft:block/cube', 'textures': {'particle': leaf, 'down': ID(f'block/{n}_flowers'), **{f: leaf for f in ('up', 'north', 'south', 'east', 'west')}}})
    fruit = 'minecraft:apple' if n == 'apple' else ID(n)
    def pool(age, it, lo, hi): return {'condition': {'type': 'minecraft:match_block', 'blocks': ID('hanging_' + n), 'state': {'age': str(age)}}, 'entries': [{'type': 'minecraft:item', 'name': it,
        'modifier': [{'type': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': lo, 'max': hi}}, *([{'type': 'minecraft:apply_bonus', 'enchantment': 'minecraft:fortune', 'formula': 'minecraft:uniform_bonus_count', 'parameters': {'bonusMultiplier': 1}}] if age == 2 else [])]}], 'rolls': 1}
    pools = [pool(2, fruit, lo, hi)]
    if gv:
        pools.append(pool(1, ID('green_' + n), lo, hi)); greens.append(ID('green_' + n)); save(green_item(n), f'item/green_{n}')
        w(A + f'items/green_{n}.json', {'model': {'type': 'minecraft:model', 'model': ID(f'item/green_{n}')}}); w(A + f'models/item/green_{n}.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': ID(f'item/green_{n}')}})
        vi[f'item.fruitsdelight.green_{n}'] = gv; en[f'item.fruitsdelight.green_{n}'] = 'Green ' + n.capitalize()
    w(D + f'loot_table/blocks/hanging_{n}.json', {'type': 'minecraft:block', 'pools': pools})
    vi[f'block.fruitsdelight.hanging_{n}'] = tv; en[f'block.fruitsdelight.hanging_{n}'] = te
    p = D + f'loot_table/blocks/{n}_leaves.json'; o = r(p)
    for q in o['pools']:
        for e in q['entries']:
            if 'children' in e: e['children'] = [c for c in e['children'] if '"type": "fruits"' not in json.dumps(c)]
    w(p, o)
    for f, age in ((f'{n}_tree', 0), (f'{n}_tree_wild', 2)):
        p = D + f'worldgen/feature/tree/{f}.json'; o = r(p)
        o['foliage_provider'] = {'id': ID(n + '_leaves'), 'properties': {'type': 'leaves', 'distance': '7', 'persistent': 'false', 'waterlogged': 'false'}}
        if age == 0:   # cây trồng: tầng lá thấp nhất cách gốc 2 khối cho quả có chỗ treo
            o['trunk_placer'].update(base_height=4, height_rand_a=1)
            if 'blob_' in o['foliage_placer']['type']: o['foliage_placer']['height'] = 2
        o['decorators'] = [{'type': 'minecraft:attached_to_leaves', 'block_provider': {'id': ID('hanging_' + n), 'properties': {'age': str(age)}}, 'directions': ['down'],
                            'exclusion_radius_xz': 1, 'exclusion_radius_y': 0, 'probability': 0.14, 'required_empty_blocks': 1}]
        w(p, o)
# Món chấm muối, gỏi, tô trộn của Garden Delight nhận mọi quả trong thẻ này
w('data/gardendelight/tags/item/green_fruits.json', {'values': greens})
vi['tooltip.fruitsdelight.green_fruit'] = 'Hái bằng dao lúc quả còn xanh'; en['tooltip.fruitsdelight.green_fruit'] = 'Cut with a knife while still green'
for l, t in (('vi_vn', vi), ('en_us', en)):
    o = r(A + f'lang/{l}.json'); o.update(t); w(A + f'lang/{l}.json', dict(sorted(o.items())) if list(o) == sorted(o) else o)
