# Revamp visual: modelos da Sombra Brincalhona e do Boneco de Treino (análise Opus, 9 dez 2026)

Base: `docs/REVAMP_ANALISE_OPUS.md` (D, E, F8, F9), `docs/REVAMP_RELATORIO_FINAL.md`, `tools/blockbench/arcane_bridge.js`,
skill `arcane-presence`. Nada aqui foi visto em jogo.

## 0. Correções ao brief

- **`modded_entity` não exporta Bedrock.** No Blockbench, o codec do formato "Modded Entity" compila uma **classe Java**
  (template de LayerDefinition), não JSON. Quem exporta `"minecraft:geometry"` (ossos com `pivot`, cubos com
  `origin/size/uv`) é o formato **`bedrock`**. Plano: o bridge passa a usar `new_model` com `format: "bedrock"`.
- **Público do pacote da sombra:** `TRACKING_ENTITY` exclui o próprio jogador; o conjurador não veria a própria sombra.
  Use `PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> alvo)` (o `sendParticles` antigo também chegava a ele).
- **A sombra segue o alvo, não só o conjurador:** `Charm.apply` roda `each` para cada `LivingEntity` dos alvos. O pacote
  leva o id da entidade-alvo (na maioria dos casos é o próprio conjurador).

## 1. Entrega 1: Sombra Brincalhona (só cliente)

**Servidor (`LifeEffects.PlayfulShadow`):** sai o `SQUID_INK`. `PlayfulShadow` sobrescreve `apply` (roda **uma vez por
execução**, não a cada tick) e não agenda mais `Timed`. Para cada alvo vivo: `ticks = min(2400, duration, padrão 600)`
(mesma conta do `Charm`, extraída para `Charm.ticks(c, call)`), cor = elemento do plano (o helper da Chuva,
`rainElement`, generalizado para `SpellElement.dominant(plan)`; sem elemento, Vazio). Sem spam: um mapa estático
`UUID -> fim (gameTime)` em `PlayfulShadow`; manda só se não houver sombra ativa ou se o novo fim passar o atual em
20 ticks ou mais (recast vira renovação; pulsos de zona não repetem). O mapa é podado a cada envio.

**Pacote:** `network/packet/S2CPlayfulShadowPacket(int entityId, int ticks, int rgb)`, `ticks` limitado a 1..2400,
registrado em `ModNetwork` no fim da lista (mesmo padrão de `S2CCutscenePacket`). `ModNetwork.sendPlayfulShadow(LivingEntity,
packet)` com contador e último pacote só para testes (como `CUTSCENE_SENDS`).

**Cliente:** `client/render/PlayfulShadowRenderer` (padrão do `RainCloudRenderer`): `Map<Integer, Shadow>` (máx. 64),
`ClientTickEvent` avança e remove quando a duração acaba, a entidade some (`level.getEntity(id) == null`, `isRemoved`,
`!isAlive`) ou o nível muda (limpa ao sair do mundo). Novo pacote com o mesmo id substitui. Desenho em
`RenderLevelStageEvent` (`AFTER_ENTITIES`), interpolando a posição da entidade com `partialTick`. Movimento puro em
`client/render/ShadowMotion` (JUnit): órbita de raio 0,9 a `0,15 rad/tick` (como antes), pulos de 12 ticks com altura
`|sin| * 0,35` bloco, achatamento ao tocar o chão, olhar voltado ao alvo de vez em quando. Fases: **windup** 8 ticks
(sobe do chão, escala 0 a 1), **sustain** (pulos, orelhas e cauda balançam, piscar a cada ~3 s por `eyes.yScale`),
**resolve** últimos 10 ticks (achata e afunda). Corpo em `entityTranslucent` com cor do elemento escurecida (alfa 0,9);
olhos em `RenderType.eyes` (emissivo só nos olhos). Escala `SHADOW_SCALE = 1.2f` (constante provisória). Sem som novo.
Quem entra no alcance depois do início não vê (aceito, igual à Chuva).

## 2. Caminho e formato dos modelos

- `src/main/resources/assets/arcane/models/entity/playful_shadow.json`
- `src/main/resources/assets/arcane/models/entity/training_post.json`
- Formato: Bedrock `format_version 1.12.0`, um `minecraft:geometry` com `description.identifier`
  (`geometry.playful_shadow`, `geometry.training_post`), `texture_width/height`, `bones[]` com `name`, `pivot`, `cubes[]`
  (`origin`, `size`, `uv` de caixa, `inflate`/`mirror` opcionais).

**O Forge 1.20.1 não carrega isso.** Não há carregador de modelo de entidade em JSON (só bloco e item pelo `ModelBakery`).
Plano: **carregador próprio** que monta `LayerDefinition`. Como `RegisterLayerDefinitions` roda antes dos recursos, ele
lê do classpath (`getResourceAsStream("/assets/arcane/models/entity/<id>.json")`); pacote de recursos não sobrescreve
(aceito). Risco a conferir no `runClient`: o lister de `models/` do 1.20.1 pode tentar ler esses JSON como modelo de bloco;
o esperado é um modelo vazio ignorado. Se aparecer "Failed to load model arcane:entity/..." no log, mover para
`assets/arcane/geo/`.

**Classes:**
- `client/render/model/BedrockGeometry.java`, **puro** (Gson, sem classe de cliente): lê e valida, devolve
  `record Geometry(int texW, int texH, List<Bone>)`, `record Bone(String name, String parent, float[] offset, List<Box>)`,
  `record Box(int u, int v, float[] min, float[] size, float inflate, boolean mirror)` já em espaço Java.
- `client/render/model/BedrockModelLoader.java` (`@OnlyIn(CLIENT)`): `LayerDefinition load(String id)`; `Geometry` em
  `MeshDefinition` (`CubeListBuilder.texOffs(u,v).mirror(m).addBox(min, size, new CubeDeformation(inflate))`,
  `PartPose.offset`), `LayerDefinition.create(mesh, texW, texH)`. Erro vira `IllegalStateException` com o nome do arquivo.

**Conversão passo a passo** (pixels; Bedrock: Y para cima, pés em y = 0, coordenadas absolutas; Java: Y para baixo, pés em y = 24, relativas ao pivô do pai):
1. Desfazer o espelho de X do Bedrock (o Blockbench nega X ao exportar): `P = (-pivot.x, pivot.y, pivot.z)`;
   `from = (-(origin.x + size.x), origin.y, origin.z)`.
2. Offset do osso: sem pai, `(P.x, 24 - P.y, P.z)`; com pai de pivô `Q`, `(P.x - Q.x, Q.y - P.y, P.z - Q.z)`.
3. Caixa relativa ao pivô: `x0 = from.x - P.x`, `y0 = P.y - (from.y + size.y)`, `z0 = from.z - P.z`; tamanho = `size`.
4. Exemplo (poste): pivô (0,2,0), origem (-2,2,-2), tamanho (4,20,4): offset (0,22,0), caixa (-2,-20,-2): vai de 2 a 22 px acima dos pés.
5. v1 **rejeita** rotação de osso ou cubo diferente de zero e UV por face (toda rotação é animada em código); o teste
   garante. Rotação estática fica para depois, com conferência visual do sinal.

**Alternativas descartadas:** (a) exportar o Java do `modded_entity` e colar (template de mapeamento, sem teste de
limites, perde o JSON único); (b) LayerDefinition à mão ou por tabela Python como `gen_summon_models.py` (o Blockbench viraria
só visualizador, contra o pedido do Everton); (c) GeckoLib (dependência nova).

**Bridge (ajuste em `tools/`, não no mod):** `new_model` aceita `format: "bedrock"`, `name` (vira
`Project.geometry_name`) e `texture_size: [w,h]` (`Project.texture_width/height`); `add_cube` exige `group` (Bedrock
precisa de osso). Fonte reproduzível: `tools/blockbench/models/<id>.commands.json` (lista de comandos) e
`tools/blockbench/run_bridge.py` (stdlib, manda um por vez e espera `result.json` com o mesmo id, timeout de 10 s).
Atenção: o JSON exportado terá `origin.x = -to.x`; as listas abaixo estão em `from/to` do Blockbench (entrada do bridge).
Esquerda = +X (convenção dos modelos Java).

## 3. Modelo da Sombra (`playful_shadow`, textura 32×32, 10 px de altura, cerca de 0,75 bloco com a escala)

Bichinho redondo com pés, duas orelhas desiguais e cauda curta: silhueta sólida, nada de fumaça.

| Osso (pivô) | Cubo | from | to | UV | Ocupa no UV |
|---|---|---|---|---|---|
| body (0,1,0) | body | -3,1,-3 | 3,6,3 | 0,0 | 0–24 × 0–11 |
| body | cap | -2,6,-2 | 2,8,2 | 0,12 | 0–16 × 12–18 |
| eyes (0,4,-3) | eye_left | 1,3,-3.5 | 2,5,-2.5 | 16,12 | 16–20 × 12–15 |
| eyes | eye_right | -2,3,-3.5 | -1,5,-2.5 | 20,12 | 20–24 × 12–15 |
| ear_left (2,7,0) | ear_left | 1,7,-1 | 3,10,0 | 0,18 | 0–6 × 18–22 |
| ear_right (-2,7,0) | ear_right | -3,7,-1 | -1,9,0 | 6,18 | 6–12 × 18–21 |
| foot_left (2,1,0) | foot_left | 1,0,-2 | 3,1,1 | 12,18 | 12–22 × 18–22 |
| foot_right (-2,1,0) | foot_right | -3,0,-2 | -1,1,1 | 12,22 | 12–22 × 22–26 |
| tail (0,3,3) | tail | -1,2,3 | 1,4,6 | 0,22 | 0–10 × 22–27 |

Ossos esperados: `body, eyes, ear_left, ear_right, foot_left, foot_right, tail` (todos na raiz; o pulo e o achatamento
vão no `PoseStack`). Classe `client/render/model/PlayfulShadowModel` (`extends Model`) com
`LAYER = new ModelLayerLocation(arcane:playful_shadow, "main")`.

## 4. Boneco de Treino (`training_post`, textura 64×64, 30 px, cabe na hitbox de 1,95)

Poste de madeira em base cruzada, barra transversal e cabeça arredondada (caixa central + duas faixas cruzadas).

| Osso (pivô) | Cubo | from | to | UV | Ocupa no UV |
|---|---|---|---|---|---|
| base (0,0,0) | base | -5,0,-5 | 5,2,5 | 0,0 | 0–40 × 0–12 |
| post (0,2,0) | post | -2,2,-2 | 2,22,2 | 40,0 | 40–56 × 0–24 |
| crossbar (0,18.5,0) | crossbar | -8,17,-1.5 | 8,20,1.5 | 0,12 | 0–38 × 12–18 |
| head (0,22,0) | head | -4,22,-4 | 4,29,4 | 0,18 | 0–32 × 18–33 |
| head | head_cap | -3,29,-3 | 3,30,3 | 32,24 | 32–56 × 24–31 |
| head | head_round_x | -5,23,-3 | 5,28,3 | 0,33 | 0–32 × 33–44 |
| head | head_round_z | -3,23,-5 | 3,28,5 | 0,44 | 0–32 × 44–59 |
| plate_chest (0,13,-2) | plate_chest | -3,10,-3 | 3,16,-2 | 32,33 | 32–46 × 33–40 |
| plate_shoulders (0,18.5,0) | shoulder_right | -8,16,-2.5 | -4,21,2.5 | 46,33 | 46–64 × 33–43 |
| plate_shoulders | shoulder_left | 4,16,-2.5 | 8,21,2.5 | 46,43 | 46–64 × 43–53 |
| plate_helm (0,26,-5) | plate_helm | -4,25,-6 | 4,27,-5 | 32,59 | 32–50 × 59–62 |

**Placas por nível** (`armorTier()` já sincronizado; `ARMOR_NAMES = none, iron, diamond, netherite`), cumulativas:
0 nenhuma; 1 (ferro) `plate_chest`; 2 (diamante) + `plate_shoulders`; 3 (netherite) + `plate_helm`. Via
`ModelPart.visible` no `setupAnim`. A textura das placas é cinza-claro neutro; a cor vem do nível em segunda passada do
`renderToBuffer` (madeira sem tinta, depois as placas com `PLATE_TINT = {—, 0xD8D8D8, 0x6FE6DD, 0x4D4248}`, constantes
provisórias). Mapeamento puro em `client/render/model/TrainingPlates.platesFor(int tier)` (com `floorMod`).

**Renderer:** `ArcaneDummyRenderer extends MobRenderer<ArcaneDummyEntity, TrainingPostModel>`, sombra 0,45, textura
`textures/entity/training_post.png`; saem `HumanoidArmorLayer` e o modelo de zumbi (a armadura segue equipada no
servidor; `ArcaneDummyEntity` não muda, hitbox 0,6×1,95 também). Balanço ao apanhar: `setupRotations` soma
`sin(hurtTime) * 8°` em Z, pivô nos pés. **Letreiro:** `render()` chama `super.render` (que abre e fecha o próprio
`PoseStack`) e depois desenha as linhas a partir de `getBbHeight()`; nada disso depende de `HumanoidMobRenderer`
(`getFont`, `entityRenderDispatcher` vêm de `EntityRenderer`). `shouldShowName` continua `false`. Não quebra.
A barra (16 px) passa da largura da hitbox (aceito, é visual). `training_dummy.png` sai no mesmo commit se o grep não
achar outra referência (o `AssetIntegrityTest` confere).

**ClientSetup:** `registerLayers` ganha `PlayfulShadowModel.LAYER -> BedrockModelLoader.load("playful_shadow")` e
`TrainingPostModel.LAYER -> load("training_post")`; o renderer do boneco continua registrado igual.
`PlayfulShadowRenderer` no barramento do Forge, como o `RainCloudRenderer`.

## 5. Testes

**JUnit (sem Forge rodando):**
- `EntityModelAssetsTest`: os 2 JSON existem e são válidos; 1 geometria com o identifier certo; tamanho de textura
  (32×32, 64×64); **conjunto exato de ossos**; cada cubo com tamanho > 0, sem rotação, UV de caixa dentro do canvas
  (`u + 2(d+w) <= W`, `v + d + h <= H`) e sem sobreposição entre cubos; altura do boneco ≤ 31 px; cada PNG existe e tem o
  tamanho do JSON (ImageIO); no `playful_shadow_glow.png`, pixel opaco só dentro das áreas dos olhos.
- `BedrockGeometryTest`: JSON escrito no teste; o exemplo do poste dá offset (0,22,0) e caixa (-2,-20,-2); espelho de X;
  cadeia com pai; rejeita rotação, UV por face, falta de `texture_width`.
- `TrainingPlatesTest`: 0→{}, 1→{chest}, 2→{chest, shoulders}, 3→{+helm}, -1 e 4 por `floorMod`.
- `ShadowMotionTest`: escala 0→1 no windup, 1 no sustain, →0 no resolve; altura do pulo em [0; 0,35]; determinístico.
- `BedrockModelBakeTest`: `load(...)` + `bakeRoot()` acha `plate_chest`, `eyes`. Os testes atuais já usam classes do
  Minecraft (`Vec3`) e no JUnit não há remoção de `@OnlyIn`, então deve passar; se a carga de classe de cliente
  falhar, registrar em `STATUS.md` e confiar no `runClient`.
- `VanillaFxUsageTest` continua verde (sai `SQUID_INK`).

**GameTest:** `runGameTestServer` é servidor dedicado: `ModelPart` e `LayerDefinition` (cliente) **não** carregam ali,
então o carregador não vai para GameTest. Vai: `PlayfulShadowGameTests` (lote próprio `playful_shadow`, contador
global): um cast em `TestPlayers.add` manda 1 pacote com o id do alvo e 600 ticks; um segundo `apply` igual com a sombra
ativa não manda; `duration` maior que o atual + 20 manda a renovação. `TrainingDummyGameTests` sem mudança (armadura no
servidor).

## 6. Texturas

- `textures/entity/playful_shadow.png` (32×32), `textures/entity/playful_shadow_glow.png` (32×32, só olhos),
  `textures/entity/training_post.png` (64×64).
- **Geradas por `tools/`**, não pintadas no Blockbench: novo `tools/gen_model_textures.py` lê os JSON de
  `models/entity/`, calcula as faces de cada caixa e pinta por material (tabela osso → material): madeira com veio
  (base, poste, barra), lona com costura na cabeça (paleta de `gen_dummy_assets.py`), metal neutro com rebites (placas),
  corpo da sombra violeta-escuro com topo mais claro (lê como sólido) e olhos brancos no glow. Pillow, já usado por 12
  geradores (não é dependência nova), semente fixa. UV e pintura não desencontram porque o script lê o mesmo JSON.

## 7. Registro

**DECISIONS.md, item 25:** "Modelos de entidade novos nascem no Blockbench em formato Bedrock (geometry JSON em
`assets/arcane/models/entity/`), exportados pelo bridge a partir de listas de comandos em `tools/blockbench/models/`, e
viram `LayerDefinition` por carregador próprio (`BedrockModelLoader`, sem rotação estática na v1); a textura é gerada por
`tools/gen_model_textures.py` lendo o mesmo JSON. *Descartadas:* Java do `modded_entity`, LayerDefinition à mão, GeckoLib."

**DECISIONS.md, item 26:** "Sombra Brincalhona: visual só no cliente (`S2CPlayfulShadowPacket`, uma vez por ativação,
`TRACKING_ENTITY_AND_SELF`), bichinho que pula ao redor do alvo; Boneco de Treino: poste com `MobRenderer`, armadura
só no servidor, nível mostrado por placas cumulativas tingidas. *Descartadas:* entidade real para a sombra; silhueta
humanoide com camada de armadura."

**PERGUNTAS.md (Revamp visual), padrões adotados:** tamanho da sombra (10 px, escala 1,2); cor pelo elemento com olhos
emissivos; renovação só se o fim crescer 20 ticks ou mais; quem chega depois não vê; sem som novo; placas
cumulativas e cores provisórias; balanço de 8° ao apanhar; barra mais larga que a hitbox; pergunta (d) respondida com
o poste (o Everton pode trocar). Tudo em `PENDENTE_HUMANO.md` como NÃO visto em jogo, com folha de contato do autoteste.
