"""Draws the original Errenx knife over every sword. Run: python3 makeknife.py"""
import json, os
from PIL import Image
root = 'resourcepack-knife'
tex = f'{root}/assets/minecraft/textures/item'
os.makedirs(tex, exist_ok=True)

def knife(tip, glow):
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    def put(x, y, c): img.putpixel((x, y), c)
    outline, dark, mid = (10, 8, 16, 255), (34, 28, 48, 255), (62, 52, 84, 255)
    # handle: pale grip in the lower left corner
    for i in range(4):
        x, y = 1 + i, 14 - i
        put(x, y, (205, 212, 225, 255)); put(x + 1, y, (150, 158, 176, 255)); put(x, y - 1, (240, 244, 250, 255))
    # straight dark blade with rivet holes
    for i in range(7):
        x, y = 5 + i, 10 - i
        put(x, y, mid if i % 2 else outline)
        put(x + 1, y, dark); put(x, y - 1, dark)
        put(x + 2, y, outline); put(x, y - 2, outline)
    # glowing crystal tip
    for x, y, c in [(12,3,tip),(13,3,tip),(12,2,tip),(13,2,glow),(14,2,tip),(13,1,tip),(14,1,glow),(12,4,tip),(11,3,tip)]:
        put(x, y, c)
    return img

colors = {
    'netherite': ((170, 60, 255, 255), (240, 205, 255, 255)),
    'diamond': ((60, 220, 235, 255), (215, 255, 255, 255)),
    'iron': ((200, 205, 215, 255), (255, 255, 255, 255)),
    'golden': ((255, 195, 40, 255), (255, 245, 180, 255)),
    'stone': ((120, 120, 130, 255), (190, 190, 200, 255)),
    'wooden': ((150, 100, 55, 255), (220, 175, 110, 255)),
    'copper': ((225, 120, 70, 255), (255, 200, 165, 255)),
}
FRAMES = 12

def animated(tip, glow):
    """A vertical strip of frames: a shine runs up the blade and the tip pulses."""
    strip = Image.new('RGBA', (16, 16 * FRAMES), (0, 0, 0, 0))
    for f in range(FRAMES):
        pulse = 1 - abs(f - FRAMES / 2) / (FRAMES / 2)  # 0 -> 1 -> 0
        mixed = tuple(int(a + (b - a) * pulse) for a, b in zip(tip, glow))
        img = knife(mixed, glow)
        shine = 5 + f  # column the shine is on
        for x in (shine, shine + 1):
            for y in range(16):
                if 5 <= x < 16 and img.getpixel((x, y))[3] and abs((x + y) - 15) <= 1:
                    img.putpixel((x, y), glow)
        strip.paste(img, (0, 16 * f))
    return strip

for name, (tip, glow) in colors.items():
    animated(tip, glow).save(f'{tex}/{name}_sword.png')
    json.dump({"animation": {"frametime": 2, "interpolate": True}},
              open(f'{tex}/{name}_sword.png.mcmeta', 'w'))
knife(*colors['netherite']).resize((64, 64), Image.NEAREST).save(f'{root}/pack.png')
json.dump({"pack": {"description": "Errenx knife (all swords)", "min_format": [75, 0], "max_format": [75, 0]}},
          open(f'{root}/pack.mcmeta', 'w'), indent=2)
