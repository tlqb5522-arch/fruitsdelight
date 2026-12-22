#!/usr/bin/env python3
"""Chuyển tài nguyên Fruits Delight 1.21.1 (NeoForge, datagen) sang định dạng 26.3 Fabric.
Đọc src/generated/resources + src/main/resources (bản gốc), ghi vào src/main/resources."""
import json, os, shutil, sys, glob
ROOT = sys.argv[1]
GEN = f'{ROOT}/src/generated/resources'
MAIN = f'{ROOT}/src/main/resources'
NS = 'fruitsdelight'

def load(p):
    with open(p, encoding='utf-8') as f: return json.load(f)
def save(p, d):
    os.makedirs(os.path.dirname(p), exist_ok=True)
    with open(p, 'w', encoding='utf-8') as f: json.dump(d, f, indent=2, ensure_ascii=False); f.write('\n')

# 1. Gộp generated vào main
for src in glob.glob(f'{GEN}/**/*', recursive=True):
    if os.path.isdir(src): continue
    rel = os.path.relpath(src, GEN)
    if rel.startswith('.cache') or rel.startswith('data/neoforge') or rel.startswith('data/sereneseasons') \
       or rel.startswith('data/diet') or rel.startswith('data/l2core') or '/neoforge/' in rel \
       or '/cuisinedelight_config/' in rel or '/loot_modifiers/' in rel or rel.startswith('META-INF'):
        continue
    dst = f'{MAIN}/{rel}'
    os.makedirs(os.path.dirname(dst), exist_ok=True)
    shutil.copy(src, dst)
shutil.rmtree(GEN)
for p in ['META-INF/neoforge.mods.toml', 'META-INF/accesstransformer.cfg']:
    if os.path.exists(f'{MAIN}/{p}'): os.remove(f'{MAIN}/{p}')

# 2. Công thức
def ing(i):
    if isinstance(i, list): return [ing(x) for x in i]
    if isinstance(i, str): return i
    if 'item' in i and len(i) == 1: return i['item']
    if 'tag' in i and len(i) == 1: return '#' + i['tag']
    if i.get('type') == 'l2core:potion':
        return {'fabric:type': 'fabric:components', 'base': 'minecraft:potion',
                'components': {'minecraft:potion_contents': {'potion': i['potion']}}}
    raise ValueError(i)
removed = []
for f in glob.glob(f'{MAIN}/data/{NS}/recipe/**/*.json', recursive=True):
    d = load(f)
    if 'neoforge:conditions' in d or d['type'].split(':')[0] in ('create', 'botanypots'):
        os.remove(f); removed.append(os.path.relpath(f, f'{MAIN}/data/{NS}/recipe')); continue
    t = d['type']
    if 'ingredients' in d: d['ingredients'] = [ing(x) for x in d['ingredients']]
    if 'ingredient' in d: d['ingredient'] = ing(d['ingredient'])
    if 'key' in d: d['key'] = {k: ing(v) for k, v in d['key'].items()}
    if t == 'farmersdelight:cooking' and 'container' in d:
        d['container'] = {'id': d['container']['id']}
    if t == 'farmersdelight:cutting':
        tool = d['tool']
        if isinstance(tool, dict) and 'tag' in tool and len(tool) == 1: d['tool'] = '#' + tool['tag']
        elif isinstance(tool, dict) and 'item' in tool and len(tool) == 1: d['tool'] = tool['item']
    r = d.get('result')
    if isinstance(r, dict) and r.get('count') == 1: del r['count']
    save(f, d)

# 3. Tiến trình mở khóa công thức
for f in glob.glob(f'{MAIN}/data/{NS}/advancement/**/*.json', recursive=True):
    rel = os.path.relpath(f, f'{MAIN}/data/{NS}/advancement/recipes')
    d = load(f)
    recs = d.get('rewards', {}).get('recipes', [])
    if any(not os.path.exists(f'{MAIN}/data/{NS}/recipe/{r.split(":")[1]}.json') for r in recs if r.startswith(NS + ':')):
        os.remove(f); continue
    for c in d['criteria'].values():
        cond = c.get('conditions', {})
        if 'recipe' in cond: cond['recipes'] = cond.pop('recipe')
    save(f, d)

# 4. Bảng loot
def cond(c):
    if isinstance(c, list):
        c = [cond(x) for x in c]
        return c[0] if len(c) == 1 else {'type': 'minecraft:all_of', 'terms': c}
    t = c.pop('condition')
    if t == 'minecraft:match_tool':
        p = c['predicate']
        if 'predicates' in p and 'minecraft:enchantments' in p['predicates']: return 'minecraft:tool/can_silk_touch'
        if p.get('items') in ('#c:tools/shear', 'minecraft:shears', '#c:tools/shears'): return 'minecraft:tool/can_shear'
        raise ValueError(p)
    if t == 'minecraft:block_state_property':
        return {'type': 'minecraft:match_block', 'blocks': c['block'], 'state': c['properties']}
    if t in ('minecraft:any_of', 'minecraft:all_of'):
        return {'type': t, 'terms': [cond(x) for x in c['terms']]}
    if t == 'minecraft:inverted':
        return {'type': t, 'term': cond(c['term'])}
    return {'type': t, **c}
def func(fn):
    fn = dict(fn); t = fn.pop('function')
    out = {'type': t}
    if 'conditions' in fn: out['condition'] = cond(fn.pop('conditions'))
    out.update(fn); return out
def loot(o):
    if isinstance(o, list): return [loot(x) for x in o]
    if not isinstance(o, dict): return o
    o = dict(o)
    if 'conditions' in o: o['condition'] = cond(o.pop('conditions'))
    if 'functions' in o:
        fs = [func(x) for x in o.pop('functions')]
        o['modifier'] = fs[0] if len(fs) == 1 else fs
    for k in ('entries', 'children', 'pools'):
        if k in o: o[k] = loot(o[k])
    if o.get('bonus_rolls') == 0.0: del o['bonus_rolls']
    return o
for f in glob.glob(f'{MAIN}/data/{NS}/loot_table/**/*.json', recursive=True):
    save(f, loot(load(f)))

# 5. Worldgen
def state(s):
    if 'Properties' in s: return {'id': s['Name'], 'properties': s['Properties']}
    return s['Name']
def prov(p):
    t = p['type']
    if t == 'minecraft:simple_state_provider': return state(p['state'])
    if t == 'minecraft:weighted_state_provider':
        return {'type': 'minecraft:weighted', 'entries': [{'data': state(e['data']), 'weight': e['weight']} for e in p['entries']]}
    raise ValueError(t)
def fixpred(o):
    if isinstance(o, list): return [fixpred(x) for x in o]
    if isinstance(o, dict):
        o = {k: fixpred(v) for k, v in o.items()}
        if o.get('type') == 'minecraft:would_survive': o['state'] = state(o['state']) if 'Name' in o['state'] else o['state']
        return o
    return o
WG = f'{MAIN}/data/{NS}/worldgen'
extra_place = {}
for f in glob.glob(f'{WG}/configured_feature/**/*.json', recursive=True):
    rel = os.path.relpath(f, f'{WG}/configured_feature')
    d = load(f); t = d['type']; c = d['config']
    if t == 'minecraft:tree':
        out = {'type': t, 'below_trunk_provider': 'minecraft:soil_beneath_tree', 'decorators': c['decorators'],
               'foliage_placer': c['foliage_placer'], 'foliage_provider': prov(c['foliage_provider']),
               'ignore_vines': c.get('ignore_vines', False), 'minimum_size': c['minimum_size'],
               'trunk_placer': c['trunk_placer'], 'trunk_provider': prov(c['trunk_provider'])}
    elif t == 'minecraft:random_patch':
        inner = c['feature']
        fe = inner['feature']
        out = {'type': fe['type'], 'to_place': prov(fe['config']['to_place'])}
        tri = lambda n: {'type': 'minecraft:trapezoid', 'max': n, 'min': -n, 'plateau': 0}
        extra_place[rel] = [{'type': 'minecraft:count', 'count': c['tries']},
                            {'type': 'minecraft:offset', 'x': tri(c['xz_spread']), 'y': tri(c['y_spread']), 'z': tri(c['xz_spread'])}] \
                           + fixpred(inner.get('placement', []))
    else:
        raise ValueError(t)
    save(f'{WG}/feature/{rel}', out)
shutil.rmtree(f'{WG}/configured_feature')
for f in glob.glob(f'{WG}/placed_feature/**/*.json', recursive=True):
    rel = os.path.relpath(f, f'{WG}/placed_feature')
    d = load(f)
    d['placement'] = fixpred(d['placement']) + extra_place.get(rel, [])
    save(f, d)

# 6. Model: render_type -> force_translucent; separate_transforms bỏ (items/ xử lý riêng)
for f in glob.glob(f'{MAIN}/assets/{NS}/models/**/*.json', recursive=True):
    d = load(f); ch = False
    rt = d.pop('render_type', None)
    if rt is not None: ch = True
    if rt == 'minecraft:translucent':
        for k, v in list(d.get('textures', {}).items()):
            if k != 'particle' and isinstance(v, str) and not v.startswith('#'):
                d['textures'][k] = {'sprite': v, 'force_translucent': True}
    if ch: save(f, d)
print('Đã bỏ', len(removed), 'công thức compat')
