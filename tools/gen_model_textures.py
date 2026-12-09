"""Pinta as texturas dos modelos de entidade feitos no Blockbench (Bedrock), lendo o MESMO JSON do modelo.

Uso: python tools/gen_model_textures.py
Entradas: src/main/resources/assets/arcane/models/entity/<id>.json  (exportado pelo bridge do Blockbench)
Saidas:   src/main/resources/assets/arcane/textures/entity/<id>.png
O script calcula as 6 faces de cada caixa (UV de caixa: u, v + largura, altura, profundidade) e pinta cada uma pelo
material do osso (tabela MATERIALS). Como a pintura sai do mesmo JSON que o jogo carrega, UV e arte nao desencontram.
Pillow (ja usado pelos outros geradores). Semente fixa: a saida e a mesma a cada execucao.

training_post: base, poste e barra em madeira com veio; cabeca em lona com costura; as tres placas (peito, ombros, elmo)
em metal cinza-claro NEUTRO com rebites (o render multiplica pela cor do nivel de armadura, ver TrainingPlates).

playful_shadow: corpo cinza-violeta claro e neutro (o jogo multiplica pela cor do elemento, entao a matiz vem de la),
topo mais claro e base mais escura para ler como solido; os olhos sao brancos (o renderer os desenha emissivos).
"""
import json
import os
import random
from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
MODELS = os.path.join(ROOT, "src/main/resources/assets/arcane/models/entity")
TEXTURES = os.path.join(ROOT, "src/main/resources/assets/arcane/textures/entity")

# osso -> material, por modelo
MATERIALS = {
    "playful_shadow": {
        "body": "shadow", "eyes": "eye", "ear_left": "shadow_ear", "ear_right": "shadow_ear",
        "foot_left": "shadow_dark", "foot_right": "shadow_dark", "tail": "shadow_ear",
    },
    "training_post": {
        "base": "wood", "post": "wood", "crossbar": "wood", "head": "canvas",
        "plate_chest": "metal", "plate_shoulders": "metal", "plate_helm": "metal",
    },
}

# material -> (cor base, cor do topo, cor da base/baixo, contorno)
PALETTE = {
    "shadow": ((150, 146, 168), (190, 186, 208), (108, 104, 128), (84, 80, 102)),
    "shadow_ear": ((138, 134, 158), (176, 172, 198), (100, 96, 120), (78, 74, 96)),
    "shadow_dark": ((112, 108, 134), (140, 136, 164), (86, 82, 106), (66, 62, 84)),
    "eye": ((255, 255, 255), (255, 255, 255), (235, 235, 245), (225, 225, 240)),
    "wood": ((146, 104, 62), (172, 128, 80), (106, 74, 44), (84, 58, 34)),
    "canvas": ((176, 146, 98), (190, 160, 110), (150, 122, 80), (118, 90, 56)),
    "metal": ((205, 205, 210), (232, 232, 236), (164, 164, 172), (122, 122, 132)),
}
THREAD = (92, 64, 40)


def faces(u, v, w, h, d):
    """Retangulos (x0, y0, x1, y1, nome) do layout de caixa do Minecraft."""
    return [
        (u + d, v, u + d + w, v + d, "top"),
        (u + d + w, v, u + d + 2 * w, v + d, "bottom"),
        (u, v + d, u + d, v + d + h, "right"),
        (u + d, v + d, u + d + w, v + d + h, "front"),
        (u + d + w, v + d, u + 2 * d + w, v + d + h, "left"),
        (u + 2 * d + w, v + d, u + 2 * d + 2 * w, v + d + h, "back"),
    ]


def shade(base, k):
    return tuple(max(0, min(255, int(c * k))) for c in base)


def paint_face(img, rng, rect, name, material):
    x0, y0, x1, y1, _ = rect[0], rect[1], rect[2], rect[3], rect[4]
    base, top, bottom, outline = PALETTE[material]
    color = top if name == "top" else bottom if name == "bottom" else base
    for y in range(y0, y1):
        for x in range(x0, x1):
            k = 1.0 + rng.uniform(-0.04, 0.04) if material != "eye" else 1.0
            c = shade(color, k)
            edge = material != "eye" and (x in (x0, x1 - 1) or y in (y0, y1 - 1)) and (x1 - x0 > 2 and y1 - y0 > 2)
            if edge:
                c = shade(outline, 1.0)
            img.putpixel((x, y), c + (255,))


def detail(img, rng, rect, name, material):
    """Veio da madeira, costura da lona e rebites do metal (so os materiais novos; nao mexe na sombra)."""
    x0, y0, x1, y1 = rect[0], rect[1], rect[2], rect[3]
    w, h = x1 - x0, y1 - y0
    if material == "wood" and name not in ("top", "bottom") and w > 2 and h > 2:
        for x in range(x0 + 1, x1 - 1):
            if rng.random() < 0.28:  # veio vertical mais escuro
                for y in range(y0 + 1, y1 - 1):
                    if rng.random() < 0.8:
                        c = img.getpixel((x, y))
                        img.putpixel((x, y), shade(c[:3], 0.86) + (255,))
        if w >= 4 and h >= 6 and rng.random() < 0.5:  # um nozinho
            kx, ky = rng.randrange(x0 + 1, x1 - 2), rng.randrange(y0 + 1, y1 - 2)
            for dx, dy in ((0, 0), (1, 0), (0, 1), (1, 1)):
                img.putpixel((kx + dx, ky + dy), shade(PALETTE["wood"][3], 1.0) + (255,))
    elif material == "canvas" and name in ("front", "back", "left", "right") and w >= 4 and h >= 4:
        cx = x0 + w // 2  # costura vertical, ponto sim ponto nao
        for y in range(y0 + 1, y1 - 1, 2):
            img.putpixel((cx, y), THREAD + (255,))
    elif material == "metal" and w >= 4 and h >= 4 and name in ("front", "back"):
        for x, y in ((x0 + 1, y0 + 1), (x1 - 2, y0 + 1), (x0 + 1, y1 - 2), (x1 - 2, y1 - 2)):
            img.putpixel((x, y), (250, 250, 252, 255))
            if x + 1 < x1 - 1 and y + 1 < y1 - 1 and (x, y) == (x0 + 1, y0 + 1):
                img.putpixel((x + 1, y + 1), (150, 150, 160, 255))


def paint(model_id):
    path = os.path.join(MODELS, model_id + ".json")
    with open(path, encoding="utf8") as f:
        geo = json.load(f)["minecraft:geometry"][0]
    desc = geo["description"]
    w_tex, h_tex = int(desc["texture_width"]), int(desc["texture_height"])
    img = Image.new("RGBA", (w_tex, h_tex), (0, 0, 0, 0))
    rng = random.Random(1234 + len(model_id))
    table = MATERIALS[model_id]
    for bone in geo["bones"]:
        material = table[bone["name"]]
        for cube in bone.get("cubes", []):
            sw, sh, sd = (int(round(s)) for s in cube["size"])
            u, v = cube["uv"]
            for rect in faces(int(u), int(v), sw, sh, sd):
                paint_face(img, rng, rect, rect[4], material)
                detail(img, rng, rect, rect[4], material)
    os.makedirs(TEXTURES, exist_ok=True)
    out = os.path.join(TEXTURES, model_id + ".png")
    img.save(out)
    return out, (w_tex, h_tex)


def main():
    for model_id in MATERIALS:
        out, size = paint(model_id)
        print("gerado", os.path.relpath(out, ROOT), size)


if __name__ == "__main__":
    main()
