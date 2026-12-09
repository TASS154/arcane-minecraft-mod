#!/usr/bin/env python3
"""Importa os exports do Blockbench (tools/blockbench/models) para os assets do mod. Nao edita a pasta de origem.

  python tools/import_blockbench.py

- criaturas: export/<n>.geo.json -> assets/arcane/geo/, export/<n>.animation.json -> assets/arcane/animations/,
  textura (e _glow, se houver) -> assets/arcane/textures/entity/geo/<n>.png (o modelo e lido em tempo de execucao por
  client/model/BedrockGeo, sem classe gerada);
- blocos: export/block/<n>.json -> assets/arcane/models/block/<n>.json (texturas com namespace, render_type cutout) e a
  atlas -> textures/block/; itens: export/item/<n>.json -> models/item/<n>.json e draw_palette -> textures/item/;
- tijolos: so a textura (arcane_bricks_v2 / chiseled_arcane_bricks_v2).
Barreira: o Blockbench ainda nao tem export dela (lacuna registrada em docs/LISTA_CONFERENCIA_MODELOS.md).
"""
import json, os, shutil, sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SRC = os.path.join(ROOT, 'tools', 'blockbench', 'models')
AS = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'arcane')

HYDRAS = ['hydra_tempo', 'hydra_retroceder', 'hydra_colapso', 'hydra_aniquilacao', 'hydra_eclipse', 'hydra_genese',
          'hydra_inversao_gravidade', 'hydra_ex_tempo_3', 'hydra_ex_retroceder_21', 'hydra_ex_aniquilacao_5',
          'hydra_ex_eclipse_8', 'hydra_ex_genese_14', 'hydra_ex_inversao_gravidade_40']
CREATURES = HYDRAS + ['ruin_guardian', 'crystal_sentinel', 'stone_crawler', 'spectral_wolf', 'arcane_golem']
BLOCKS = {'arcane_altar': 'arcane_altar_atlas', 'arcane_workbench': 'arcane_workbench_atlas', 'hydra_seal': 'hydra_seal_atlas',
          'mana_crystal': 'mana_crystal_atlas', 'rune_lamp': 'rune_lamp_atlas'}
ITEMS = ['arcane_pen', 'creature_pen', 'earth_pen', 'food_pen', 'metal_pen', 'phoenix_pen', 'potion_pen', 'redstone_pen',
         'snow_pen', 'stone_pen', 'weapon_pen', 'wood_pen', 'blood_ink', 'common_ink', 'invisible_ink', 'mixed_blood_ink',
         'mixed_common_ink', 'mixed_invisible_ink', 'permanent_ink']


def ns(kind, v):
    """Textura com namespace: o export ja vem com 'arcane:block/x' em alguns modelos e so com 'x' em outros."""
    return v if ':' in v else f'arcane:{kind}/{v}'


def cp(src, dst):
    os.makedirs(os.path.dirname(dst), exist_ok=True)
    shutil.copyfile(src, dst)


def main():
    for n in CREATURES:
        cp(f'{SRC}/export/{n}.geo.json', f'{AS}/geo/{n}.geo.json')
        cp(f'{SRC}/export/{n}.animation.json', f'{AS}/animations/{n}.animation.json')
        cp(f'{SRC}/textures/{n}.png', f'{AS}/textures/entity/geo/{n}.png')
        # camadas luminosas: <n>_glow.png (hidras) ou <n>_t1.png / <n>_t2.png (guardioes, lobo, golem); viram <n>_glow.png e <n>_glow2.png
        found = [f for f in (f'{SRC}/textures/{n}_glow.png', f'{SRC}/textures/{n}_t1.png', f'{SRC}/textures/{n}_t2.png') if os.path.exists(f)]
        for i, f in enumerate(found):
            cp(f, f'{AS}/textures/entity/geo/{n}_glow{"" if i == 0 else i + 1}.png')
    for n, atlas in BLOCKS.items():
        d = json.load(open(f'{SRC}/export/block/{n}.json', encoding='utf-8'))
        d['textures'] = {k: ns('block', v) for k, v in d['textures'].items()}
        d['textures']['particle'] = d['textures']['0']
        d['render_type'] = 'minecraft:cutout'
        json.dump(d, open(f'{AS}/models/block/{n}.json', 'w', encoding='utf-8'), indent=1)
        cp(f'{SRC}/textures/{atlas}.png', f'{AS}/textures/block/{atlas}.png')
    for n in ITEMS:
        d = json.load(open(f'{SRC}/export/item/{n}.json', encoding='utf-8'))
        d['textures'] = {k: ns('item', v) for k, v in d['textures'].items()}
        d['textures'].setdefault('particle', d['textures']['0'])
        json.dump(d, open(f'{AS}/models/item/{n}.json', 'w', encoding='utf-8'), indent=1)
    cp(f'{SRC}/textures/draw_palette.png', f'{AS}/textures/item/draw_palette.png')
    cp(f'{SRC}/textures/arcane_bricks_v2.png', f'{AS}/textures/block/arcane_bricks.png')
    cp(f'{SRC}/textures/chiseled_arcane_bricks_v2.png', f'{AS}/textures/block/chiseled_arcane_bricks.png')
    print('ok:', len(CREATURES), 'criaturas,', len(BLOCKS), 'blocos,', len(ITEMS), 'itens')


if __name__ == '__main__':
    main()
