#!/usr/bin/env python3
import re, os, glob, sys

ROOT = 'app/src/main'
KT = glob.glob(ROOT + '/java/**/*.kt', recursive=True)
LAY = {os.path.basename(p)[:-4]: p for p in glob.glob(ROOT + '/res/layout/*.xml')}
DRAW = set(os.path.basename(p.rsplit('.',1)[0]) for p in glob.glob(ROOT + '/res/drawable/*.xml'))
COLORS = set(re.findall(r'<color name="(\w+)"', open(ROOT+'/res/values/colors.xml').read()))
for cf in glob.glob(ROOT + '/res/color/*.xml'):
    COLORS.add(os.path.basename(cf).rsplit('.',1)[0])
STRINGS = set(re.findall(r'<string name="(\w+)"', open(ROOT+'/res/values/strings.xml').read()))
for extra in ['stat_cell.xml']:
    COLORS |= set(re.findall(r'"@color/(\w+)"', open(ROOT+'/res/values/'+extra).read()))

MENU_IDS = set()
for m in glob.glob(ROOT + '/res/menu/*.xml'):
    MENU_IDS |= set(re.findall(r'android:id="@\+id/(\w+)"', open(m).read()))

def ids_in(xml_path):
    return set(re.findall(r'android:id="@\+id/(\w+)"', open(xml_path).read()))

errors = []
warnings = []

# 1. duplicate ids within a layout
for name, path in LAY.items():
    found = re.findall(r'android:id="@\+id/(\w+)"', open(path).read())
    dupes = set(x for x in found if found.count(x) > 1)
    if dupes:
        errors.append(f'{name}: duplicate ids {dupes}')

# map kt file -> layouts inflated there
layout_of = {}
for kt in KT:
    src = open(kt).read()
    layouts = re.findall(r'R\.layout\.(\w+)', src)
    layout_of[kt] = layouts
    for l in layouts:
        if l not in LAY:
            errors.append(f'{kt}: references missing layout {l}')

# 2. findViewById ids must exist in one of the inflated layouts of that file
for kt, layouts in layout_of.items():
    src = open(kt).read()
    all_ids = set()
    for l in layouts:
        all_ids |= ids_in(LAY[l])
    for rid in set(re.findall(r'R\.id\.(\w+)', src)):
        if rid not in all_ids and rid not in MENU_IDS:
            errors.append(f'{os.path.basename(kt)}: R.id.{rid} not in {layouts}')

# 3. resource references in layouts and kt files exist
for path in glob.glob(ROOT + '/res/**/*.xml', recursive=True):
    src = open(path).read()
    for d in re.findall(r'@drawable/(\w+)', src):
        if d not in DRAW:
            errors.append(f'{path}: missing drawable {d}')
    for c in re.findall(r'@color/(\w+)', src):
        if c not in COLORS:
            errors.append(f'{path}: missing color {c}')
    for sname in re.findall(r'@string/(\w+)', src):
        if sname not in STRINGS:
            errors.append(f'{path}: missing string {sname}')

# 4. kt code R.drawable/R.color/R.string references
for kt in KT:
    src = open(kt).read()
    for d in re.findall(r'R\.drawable\.(\w+)', src):
        if d not in DRAW:
            errors.append(f'{kt}: missing drawable {d}')
    for c in re.findall(r'R\.color\.(\w+)', src):
        if c not in COLORS:
            errors.append(f'{kt}: missing color {c}')
    for sname in re.findall(r'R\.string\.(\w+)', src):
        if sname not in STRINGS:
            errors.append(f'{kt}: missing string {sname}')

# 5. menu icons
menu_dir = ROOT + '/res/menu'
if os.path.isdir(menu_dir):
    for m in glob.glob(menu_dir + '/*.xml'):
        src = open(m).read()
        for d in re.findall(r'@drawable/(\w+)', src):
            if d not in DRAW:
                errors.append(f'{m}: missing drawable {d}')

# 6. manifests activity classes exist
man = open(ROOT + '/AndroidManifest.xml').read()
for act in re.findall(r'android:name="\.(\w+)"', man):
    found = any(os.path.basename(k) == act + '.kt' for k in KT)
    if not found:
        errors.append(f'manifest: activity {act} kt not found')

print('LAYOUTS CHECKED:', len(LAY))
print('KT FILES CHECKED:', len(KT))
if errors:
    print('\nERRORS:')
    for e in errors: print(' -', e)
    sys.exit(1)
print('\nALL UI STATIC CHECKS PASSED')
