"""Item do Boneco de Treino Arcano (Fase H): textura e modelo do item.

Uso:  python tools/gen_dummy_assets.py
Requer: Pillow. Placeholder: NÃO visto em jogo.
A textura da ENTIDADE (poste) agora sai de tools/gen_model_textures.py (training_post.png); a antiga
textures/entity/training_dummy.png (corpo humanoide) foi removida junto com o modelo de zumbi.
"""
import random
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/arcane"
rnd = random.Random(20261125)

CANVAS = [(176, 146, 98), (163, 134, 88), (188, 158, 108), (150, 122, 80)]
STITCH = (92, 64, 40)
RUNE = (120, 220, 255)
RING = (178, 34, 52)


def canvas_fill(img, x0, y0, w, h):
    for y in range(y0, y0 + h):
        for x in range(x0, x0 + w):
            c = CANVAS[(x * 3 + y * 7 + rnd.randint(0, 1)) % len(CANVAS)]
            img.putpixel((x, y), c + (255,))


def item_texture():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    # poste
    for y in range(9, 16):
        img.putpixel((7, y), (110, 78, 46, 255))
        img.putpixel((8, y), (96, 66, 38, 255))
    # braco
    for x in range(3, 13):
        img.putpixel((x, 7), (163, 134, 88, 255))
    # tronco e cabeca de lona
    for y in range(4, 11):
        for x in range(5, 11):
            img.putpixel((x, y), CANVAS[(x + y) % 4] + (255,))
    for y in range(0, 4):
        for x in range(6, 10):
            img.putpixel((x, y), CANVAS[(x * 2 + y) % 4] + (255,))
    # alvo
    for (x, y) in ((7, 6), (8, 6), (7, 8), (8, 8), (6, 7), (9, 7)):
        img.putpixel((x, y), RING + (255,))
    img.putpixel((7, 7), RUNE + (255,))
    img.putpixel((8, 7), RUNE + (255,))
    out = ROOT / "textures/item/training_dummy.png"
    img.save(out)
    print("  ", out)
    model = ROOT / "models/item/training_dummy.json"
    model.write_text('{\n  "parent": "minecraft:item/generated",\n  "textures": {\n    "layer0": "arcane:item/training_dummy"\n  }\n}\n',
                     encoding="utf-8")
    print("  ", model)


if __name__ == "__main__":
    item_texture()
