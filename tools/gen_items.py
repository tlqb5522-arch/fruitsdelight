#!/usr/bin/env python3
"""Sinh assets/fruitsdelight/items/*.json (định nghĩa mô hình vật phẩm 26.x) từ models/item có sẵn."""
import json, glob, os, re, sys
ROOT = sys.argv[1]
A = f'{ROOT}/src/main/resources/assets/fruitsdelight'
src = open(f'{ROOT}/src/main/java/dev/xkmc/fruitsdelight/init/food/FruitType.java').read()
colors = {m.group(1).lower(): int(m.group(2), 16) for m in re.finditer(r'^\t([A-Z]+)\(\d+, 0x([0-9A-Fa-f]{6})', src, re.M)}
def argb(c):
    v = 0xFF000000 | c
    return v - (1 << 32)
def const(c): return {'type': 'minecraft:constant', 'value': c}
os.makedirs(f'{A}/items', exist_ok=True)
overlay = {'jam_bread': 1}
for f in sorted(glob.glob(f'{A}/models/item/*.json')):
    name = os.path.basename(f)[:-5]
    if name in ('durian_helmet_base',): continue
    model = {'type': 'minecraft:model', 'model': f'fruitsdelight:item/{name}'}
    m = re.fullmatch(r'([a-z]+)_(jam|jam_block|jello_block)', name)
    if m and m.group(1) in colors:
        c = argb(colors[m.group(1)])
        model['tints'] = [const(-1), const(c)] if m.group(2) == 'jam' else [const(c)]
    if name in overlay:
        model['tints'] = [const(-1)] + [{'type': 'fruitsdelight:jam_layer', 'layer': i + 1} for i in range(overlay[name])]
    if name == 'durian_helmet':
        model = {'type': 'minecraft:select', 'property': 'minecraft:display_context',
                 'cases': [{'when': 'head', 'model': {'type': 'minecraft:model', 'model': 'fruitsdelight:item/durian_helmet_head'}}],
                 'fallback': {'type': 'minecraft:model', 'model': 'fruitsdelight:item/durian_helmet_gui'}}
    json.dump({'model': model}, open(f'{A}/items/{name}.json', 'w'), indent=2)
# mũ sầu riêng: tách mô hình separate_transforms của NeoForge
h = json.load(open(f'{A}/models/item/durian_helmet.json'))
json.dump({'parent': 'minecraft:item/generated', 'textures': {'layer0': 'fruitsdelight:item/durian_helmet'}},
          open(f'{A}/models/item/durian_helmet_gui.json', 'w'), indent=2)
head = h.get('perspectives', {}).get('head')
if head is None: raise SystemExit('không thấy perspectives.head: ' + json.dumps(h)[:300])
json.dump(head, open(f'{A}/models/item/durian_helmet_head.json', 'w'), indent=2)
os.remove(f'{A}/models/item/durian_helmet.json')
print('items:', len(glob.glob(f'{A}/items/*.json')), 'colors', len(colors))
