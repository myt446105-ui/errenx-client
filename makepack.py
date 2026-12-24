"""Draws the original Errenx CPvP resource pack. Run: python3 makepack.py"""
import json, os, math
from PIL import Image, ImageDraw
root = 'resourcepack'
def save(img, path):
    full = f'{root}/{path}'
    os.makedirs(os.path.dirname(full), exist_ok=True)
    img.save(full)
def blank(w=16, h=16): return Image.new('RGBA', (w, h), (0, 0, 0, 0))
def art(rows, colors):
    img = blank()
    top = 16 - len(rows) - 1
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch != '.': img.putpixel((x + (16 - len(row)) // 2, y + top), colors[ch])
    return img

gold = {'o': (90,55,0,255), 'g': (255,200,40,255), 'l': (255,240,150,255), 'e': (40,220,120,255)}
save(art(['..oooo..', '..ogeo..', 'ooollooo', 'ogggggso'.replace('s','g'), '.oolloo.', '..oggo..', '..oooo..'], gold),
     'assets/minecraft/textures/item/totem_of_undying.png')
crystal = {'o': (60,0,70,255), 'p': (255,60,220,255), 'w': (255,230,255,255)}
save(art(['....oo....', '...opwo...', '..oppwwo..', '.oppppwpo.', '.oppppppo.', '..oppppo..', '...oppo...', '....oo....'], crystal),
     'assets/minecraft/textures/item/end_crystal.png')

obsidian = Image.new('RGBA', (16, 16), (18, 10, 30, 255))
d = ImageDraw.Draw(obsidian)
d.rectangle([0, 0, 15, 15], outline=(170, 70, 255, 255))
for p in [(4,4),(5,5),(10,9),(11,10),(6,11)]: obsidian.putpixel(p, (70, 40, 105, 255))
save(obsidian, 'assets/minecraft/textures/block/obsidian.png')

# short swords: smaller blades take up less of the screen
for name, blade in [('netherite_sword', (120,80,140,255)), ('diamond_sword', (80,235,225,255))]:
    img = blank()
    for i in range(6):
        x, y = 7 + i, 9 - i
        img.putpixel((x, y), blade); img.putpixel((x - 1, y), (20,20,28,255)); img.putpixel((x, y + 1), (240,240,250,255))
    for p in [(4,8),(5,9),(6,10),(7,11),(8,12)]: img.putpixel(p, (255,190,60,255))
    for p in [(5,11),(4,12),(3,13)]: img.putpixel(p, (90,55,30,255))
    save(img, f'assets/minecraft/textures/item/{name}.png')

# low fire: flames only in the bottom few pixels, 8 animation frames
for n, phase in [('fire_0', 0.0), ('fire_1', 2.0)]:
    img = blank(16, 16 * 8)
    for f in range(8):
        for x in range(16):
            h = 3 + int(round(1.6 * math.sin(x * 1.3 + f * 0.8 + phase) + 0.8 * math.sin(x * 2.9 - f * 1.6)))
            h = max(1, min(6, h))
            for k in range(h):
                t = k / h
                img.putpixel((x, f * 16 + 15 - k), (255, int(235 - 170 * t), int(90 - 70 * t), int(255 - 110 * t)))
    save(img, f'assets/minecraft/textures/block/{n}.png')
    open(f'{root}/assets/minecraft/textures/block/{n}.png.mcmeta', 'w').write('{"animation": {"frametime": 2}}')

# explosions: a thin fading ring instead of a big white cloud
for i in range(16):
    img = blank(32, 32)
    r = 4 + i * 0.7
    ImageDraw.Draw(img).ellipse([16 - r, 16 - r, 16 + r, 16 + r], outline=(190, 120, 255, max(30, 190 - i * 11)))
    save(img, f'assets/minecraft/textures/particle/explosion_{i}.png')

icon = Image.new('RGBA', (64, 64), (16, 8, 28, 255))
icon.paste(Image.open(f'{root}/assets/minecraft/textures/item/end_crystal.png').resize((64, 64), Image.NEAREST), (0, -4), Image.open(f'{root}/assets/minecraft/textures/item/end_crystal.png').resize((64, 64), Image.NEAREST))
save(icon, 'pack.png')
open(f'{root}/pack.mcmeta', 'w').write(json.dumps({"pack": {"description": "Errenx CPvP pack",
     "min_format": [75, 0], "max_format": [75, 0]}}, indent=2))

# ---- colour variants: same shapes, one hue each ----
import colorsys, shutil
for name, hue, label in [('crimson', 0.98, 'Errenx Crimson pack'), ('ice', 0.54, 'Errenx Ice pack')]:
    out = f'resourcepack-{name}'
    shutil.rmtree(out, ignore_errors=True)
    shutil.copytree(root, out)
    for folder, _, files in os.walk(out):
        for file in files:
            if not file.endswith('.png'): continue
            img = Image.open(os.path.join(folder, file)).convert('RGBA')
            px = img.load()
            for x in range(img.width):
                for y in range(img.height):
                    r, g, b, a = px[x, y]
                    h, s, v = colorsys.rgb_to_hsv(r / 255, g / 255, b / 255)
                    if a and s > 0.12:
                        r, g, b = (int(c * 255) for c in colorsys.hsv_to_rgb(hue, s, v))
                        px[x, y] = (r, g, b, a)
            img.save(os.path.join(folder, file))
    meta = json.load(open(f'{out}/pack.mcmeta'))
    meta['pack']['description'] = label
    open(f'{out}/pack.mcmeta', 'w').write(json.dumps(meta, indent=2))
