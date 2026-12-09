/*
 * Arcane Bridge: plugin do Blockbench (desktop) que deixa o Claude criar e editar modelos
 * sem clicar, lendo comandos de um arquivo JSON e gravando o resultado em outro.
 *
 * Pasta de troca (criada se não existir): tools/blockbench/bridge/
 *   command.json  -> o Claude escreve um comando (ver formato abaixo)
 *   result.json   -> o plugin grava o resultado de cada comando (ok, erro, dados)
 *
 * Formato de comando (um por vez; o plugin apaga o command.json depois de ler):
 *   { "id": "c1", "action": "new_model", "format": "bedrock", "name": "playful_shadow", "texture_size": [32, 32] }
 *       (format "bedrock" exporta o JSON "minecraft:geometry"; "modded_entity" exporta uma classe Java, nao serve.
 *        "name" vira o identificador "geometry.<name>"; "texture_size" vira texture_width/height.)
 *   { "id": "c2", "action": "add_group", "name": "body", "origin": [0, 0, 0] }
 *   { "id": "c3", "action": "add_cube", "name": "head", "group": "body",   (o grupo e obrigatorio: Bedrock precisa de osso)
 *     "from": [-4, 24, -4], "to": [4, 32, 4], "origin": [0, 24, 0], "uv_offset": [0, 0] }
 *   { "id": "c4", "action": "export", "path": "C:/.../saida.json" }
 *   { "id": "c5", "action": "status" }
 *
 * Só funciona no app desktop (precisa de acesso a arquivos). Valores são provisórios.
 */
(function () {
  const fs = typeof require !== 'undefined' ? require('fs') : null;
  const pathLib = typeof require !== 'undefined' ? require('path') : null;

  // Pasta de troca: relativa ao plugin. Se o caminho não existir, o plugin avisa no status.
  const BRIDGE_DIR = 'C:/Users/Thiago/Downloads/arcane-minecraft-mod/tools/blockbench/bridge';
  const CMD = BRIDGE_DIR + '/command.json';
  const RESULT = BRIDGE_DIR + '/result.json';

  let timer = null;
  let lastId = null;

  function writeResult(obj) {
    if (!fs) return;
    try {
      fs.mkdirSync(BRIDGE_DIR, { recursive: true });
      fs.writeFileSync(RESULT, JSON.stringify(obj, null, 2), 'utf8');
    } catch (e) {
      console.error('[arcane_bridge] não consegui gravar result.json:', e);
    }
  }

  function findGroup(name) {
    if (!name) return null;
    return Group.all.find((g) => g.name === name) || null;
  }

  function act(cmd) {
    switch (cmd.action) {
      case 'status':
        return {
          project: Project ? Project.name || 'sem nome' : null,
          format: Project && Project.format ? Project.format.id : null,
          cubes: Cube.all.length,
          groups: Group.all.length,
          geometry_name: Project ? Project.geometry_name || null : null,
          texture_size: Project ? [Project.texture_width, Project.texture_height] : null,
        };

      case 'new_model': {
        const format = cmd.format || 'free';
        const ok = newProject(format);
        if (!ok) throw new Error('formato desconhecido: ' + format);
        if (cmd.name) {
          Project.name = cmd.name;
          Project.geometry_name = cmd.name;
        }
        if (cmd.texture_size) {
          Project.texture_width = cmd.texture_size[0];
          Project.texture_height = cmd.texture_size[1];
        }
        return { format: format, name: Project.geometry_name || Project.name || null,
                 texture_size: [Project.texture_width, Project.texture_height] };
      }

      case 'add_group': {
        if (!Project) throw new Error('nenhum projeto aberto (use new_model antes)');
        const g = new Group({
          name: cmd.name || 'grupo',
          origin: cmd.origin || [0, 0, 0],
          rotation: cmd.rotation || [0, 0, 0],
        }).addTo().init();
        return { uuid: g.uuid, name: g.name };
      }

      case 'add_cube': {
        if (!Project) throw new Error('nenhum projeto aberto (use new_model antes)');
        if (!cmd.group) throw new Error('add_cube exige "group" (osso): crie o grupo antes com add_group');
        const parent = findGroup(cmd.group);
        if (!parent) throw new Error('grupo não encontrado: ' + cmd.group);
        const c = new Cube({
          name: cmd.name || 'cubo',
          from: cmd.from || [0, 0, 0],
          to: cmd.to || [1, 1, 1],
          origin: cmd.origin || [0, 0, 0],
          rotation: cmd.rotation || [0, 0, 0],
          uv_offset: cmd.uv_offset || [0, 0],
          inflate: cmd.inflate || 0,
        });
        c.addTo(parent).init();
        return { uuid: c.uuid, name: c.name };
      }

      case 'export': {
        if (!Project) throw new Error('nenhum projeto aberto');
        if (!fs) throw new Error('exportar precisa do app desktop');
        if (!cmd.path) throw new Error('falta "path"');
        const content = Project.format.codec.compile();
        fs.mkdirSync(pathLib.dirname(cmd.path), { recursive: true });
        fs.writeFileSync(cmd.path, content, 'utf8');
        return { path: cmd.path, bytes: content.length };
      }

      default:
        throw new Error('ação desconhecida: ' + cmd.action);
    }
  }

  function poll() {
    if (!fs || !fs.existsSync(CMD)) return;
    let cmd;
    try {
      cmd = JSON.parse(fs.readFileSync(CMD, 'utf8'));
    } catch (e) {
      // arquivo ainda sendo escrito: tenta de novo no próximo ciclo
      return;
    }
    if (!cmd || cmd.id === lastId) return;
    lastId = cmd.id;
    try {
      const data = act(cmd);
      writeResult({ id: cmd.id, ok: true, data: data });
    } catch (e) {
      writeResult({ id: cmd.id, ok: false, error: String(e && e.message ? e.message : e) });
    }
    try { fs.unlinkSync(CMD); } catch (e) { /* já removido */ }
  }

  Plugin.register('arcane_bridge', {
    title: 'Arcane Bridge',
    author: 'Arcane',
    description: 'Deixa o Claude criar e editar modelos do Arcane por arquivo de comandos (só desktop).',
    about: 'Lê tools/blockbench/bridge/command.json a cada segundo e grava tools/blockbench/bridge/result.json. Veja o cabeçalho do arquivo para o formato.',
    icon: 'smart_toy',
    version: '0.2.0',
    variant: 'desktop',
    onload() {
      if (!fs) {
        console.warn('[arcane_bridge] sem acesso a arquivos: este plugin só funciona no app desktop.');
        return;
      }
      timer = setInterval(poll, 1000);
      writeResult({ id: 'boot', ok: true, data: { status: 'pronto' } });
    },
    onunload() {
      if (timer) clearInterval(timer);
    },
  });
})();
