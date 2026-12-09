#!/usr/bin/env python3
"""Converte um export Bedrock do Blockbench (*.geo.json) em uma classe Java que monta a camada de modelo
(LayerDefinition) do Minecraft Java, sem GeckoLib e sem ler JSON em tempo de execucao.

Uso:
  python tools/gen_geo_model.py tools/blockbench/models/export/ruin_guardian.geo.json RuinGuardianGeo \
      src/main/java/com/arcane/client/render/RuinGuardianGeo.java [--texture tools/blockbench/models/textures/ruin_guardian.png \
      src/main/resources/assets/arcane/textures/entity/ruin_guardian.png]

Conversao (Bedrock -> Java): y cresce para cima no Bedrock e para baixo no Java, com o chao em y = 24 (como nos modelos
de vanilla); entao pivo_java = (x, 24 - y, z) e cada caixa vira addBox(ox - px, py - oy - sy, oz - pz, sx, sy, sz). A
rotacao de uma bone troca o sinal de x e z (reflexo em y). Os UVs de caixa (texOffs) sao os mesmos. Cada bone vira um
PartDefinition filho do seu pai; a classe gerada tambem traz index(root), com todas as bones por nome.
Rode de novo quando o export mudar; o arquivo gerado nao deve ser editado a mao.
"""
import json, math, shutil, sys


def f(v):
    s = ('%.4f' % v).rstrip('0').rstrip('.')
    if s in ('', '-0'):
        s = '0'
    return s + 'f'


def main():
    args = sys.argv[1:]
    tex = None
    if '--texture' in args:
        i = args.index('--texture')
        tex = (args[i + 1], args[i + 2])
        del args[i:i + 3]
    src, cls, out = args
    geo = json.load(open(src, encoding='utf-8'))['minecraft:geometry'][0]
    desc = geo['description']
    tw, th = desc['texture_width'], desc['texture_height']
    bones = geo['bones']
    by = {b['name']: b for b in bones}
    pivot = {b['name']: b.get('pivot', [0, 0, 0]) for b in bones}

    def jp(name):
        p = pivot[name]
        return (p[0], 24 - p[1], p[2])

    done, order = set(), []

    def visit(b):
        if b['name'] in done:
            return
        if b.get('parent'):
            visit(by[b['parent']])
        done.add(b['name'])
        order.append(b)

    for b in bones:
        visit(b)

    L = []
    w = L.append
    w('package com.arcane.client.render;')
    w('')
    w('import net.minecraft.client.model.geom.ModelPart;')
    w('import net.minecraft.client.model.geom.PartPose;')
    w('import net.minecraft.client.model.geom.builders.CubeListBuilder;')
    w('import net.minecraft.client.model.geom.builders.LayerDefinition;')
    w('import net.minecraft.client.model.geom.builders.MeshDefinition;')
    w('import net.minecraft.client.model.geom.builders.PartDefinition;')
    w('')
    w('import java.util.HashMap;')
    w('import java.util.Map;')
    w('')
    w('/** GERADO por tools/gen_geo_model.py a partir de %s (%s). NAO edite a mao: rode o gerador de novo. */' % (src.replace(chr(92), '/').split('blockbench/')[-1], desc['identifier']))
    w('public final class %s {' % cls)
    w('  private %s() {}' % cls)
    w('')
    w('  public static LayerDefinition createLayer() {')
    w('    MeshDefinition mesh = new MeshDefinition();')
    w('    PartDefinition p = mesh.getRoot();')
    var = {}
    for b in order:
        name = b['name']
        v = 'b_' + name
        var[name] = v
        par = b.get('parent')
        px, py, pz = jp(name)
        if par:
            qx, qy, qz = jp(par)
            ox, oy, oz = px - qx, py - qy, pz - qz
            parent_v = var[par]
        else:
            ox, oy, oz = px, py, pz
            parent_v = 'p'
        rot = b.get('rotation', [0, 0, 0])
        rx, ry, rz = -math.radians(rot[0]), math.radians(rot[1]), -math.radians(rot[2])
        cubes = b.get('cubes', [])
        cb = 'CubeListBuilder.create()'
        bpx, bpy, bpz = pivot[name]
        for c in cubes:
            if 'rotation' in c:
                raise SystemExit('cubo com rotacao propria em ' + name + ': nao suportado')
            u, vv = c['uv']
            o, s = c['origin'], c['size']
            cb += '\n        .texOffs(%d, %d).addBox(%s, %s, %s, %s, %s, %s)' % (
                u, vv, f(o[0] - bpx), f(bpy - o[1] - s[1]), f(o[2] - bpz), f(s[0]), f(s[1]), f(s[2]))
        pose = 'PartPose.offset(%s, %s, %s)' % (f(ox), f(oy), f(oz))
        if rx or ry or rz:
            pose = 'PartPose.offsetAndRotation(%s, %s, %s, %s, %s, %s)' % (f(ox), f(oy), f(oz), f(rx), f(ry), f(rz))
        w('    PartDefinition %s = %s.addOrReplaceChild("%s", %s,\n        %s);' % (v, parent_v, name, cb, pose))
    w('    return LayerDefinition.create(mesh, %d, %d);' % (tw, th))
    w('  }')
    w('')
    w('  /** Todas as bones do modelo baked, por nome. */')
    w('  public static Map<String, ModelPart> index(ModelPart root) {')
    w('    Map<String, ModelPart> m = new HashMap<>();')
    pv = {}
    for b in order:
        name = b['name']
        par = b.get('parent')
        w('    ModelPart m_%s = %s.getChild("%s");' % (name, 'm_' + par if par else 'root', name))
        w('    m.put("%s", m_%s);' % (name, name))
    w('    return m;')
    w('  }')
    w('}')
    open(out, 'w', encoding='utf-8', newline='\n').write('\n'.join(L) + '\n')
    if tex:
        shutil.copyfile(tex[0], tex[1])
    print('ok:', out, len(order), 'bones')


if __name__ == '__main__':
    main()
