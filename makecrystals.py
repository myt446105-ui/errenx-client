"""Draws the original Errenx end crystal look. Run: python3 makecrystals.py"""
import json, os
from PIL import Image, ImageDraw
root = 'resourcepack-crystals'
folder = f'{root}/assets/minecraft/textures/entity/end_crystal'
os.makedirs(folder, exist_ok=True)
img = Image.new('RGBA', (128, 64), (0, 0, 0, 0))
d = ImageDraw.Draw(img)

def face(x, y, w, h, fill, edge, shine=None):
    d.rectangle([x, y, x + w - 1, y + h - 1], fill=fill, outline=edge)
    if shine: d.line([x + 3, y + h - 6, x + w - 6, y + 3], fill=shine, width=2)

def cube(ox, fill, edge, shine):
    for x in (16, 32): face(ox + x, 0, 16, 16, fill, edge, shine)
    for x in (0, 16, 32, 48): face(ox + x, 16, 16, 16, fill, edge, shine)

# outer glass: bright frame, see-through middle
cube(0, (0, 0, 0, 0), (90, 235, 255, 255), (210, 250, 255, 170))
# core: glowing magenta
cube(64, (255, 50, 210, 255), (130, 20, 190, 255), (255, 215, 250, 255))
# base: dark slab with purple trim
for x in (24, 48): face(x, 32, 24, 24, (20, 14, 32, 255), (170, 70, 255, 255))
for x in (0, 24, 48, 72): face(x, 56, 24, 8, (20, 14, 32, 255), (170, 70, 255, 255))
img.save(f'{folder}/end_crystal.png')
img.crop((64, 16, 80, 32)).resize((64, 64), Image.NEAREST).save(f'{root}/pack.png')
json.dump({"pack": {"description": "Errenx glass end crystals", "min_format": [75, 0], "max_format": [75, 0]}},
          open(f'{root}/pack.mcmeta', 'w'), indent=2)
