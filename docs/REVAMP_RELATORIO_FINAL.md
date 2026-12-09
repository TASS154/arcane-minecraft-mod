# Revamp visual: relatório final (8 dez 2026)

Escopo do Everton: (1) shader próprio com Embeddium/Oculus opcionais; (2) pulso de bordas; (3) refazer Chuva, Vapor,
fragmento, sombra brincalhona e dummy; (4) plugin do Blockbench; (5) cutscene opcional dos glifos originais.

## O que foi feito (commits em `main`)

| Fase | Commit | Conteúdo | Testes na hora do commit |
|---|---|---|---|
| Base | `cb25bc4` | ponto de partida | 381 GameTests + JUnit verdes |
| F1 Fragmento | `18b031b` | textura própria (lasca, 44% de cobertura) | 381 + `CrystalFragmentTextureTest` |
| F2 Vapor | `33ced3d` | família `mist` (sprite macio); `Fx.vapor` deixa a água | 382 + `MistFamilyTest`, `MistCurvesTest` |
| F3 Compat | `83ec382` | `RenderCompat` (Embeddium, Oculus por reflexão); opções `postEffects`, `edgePulse`, `cutscenes`; regra `cutscenes` fora dos perfis | 384 + `RenderCompatTest`, `CutsceneRuleGameTests` |
| F4 Chuva | `81b3a09` | nuvem com chuva contínua: início/fim no servidor, renderer geométrico no cliente; mecânica intocada | 386 + `RainCloudShapeTest` |
| F5 Pulso (geometria) | `0fb8855` | Eco manda `S2CEdgePulsePacket`; anel e arestas reveladas sem teste de profundidade; sai a partícula GLOW | 389 + `PulseMathTest`, `EdgeSweepTest` |
| F6 Pulso (post) | `ec60828` | `ArcanePost`/`ArcanePostChain`; `edge_pulse` com Sobel na profundidade | 389 + `ArcanePostAssetsTest`, `ArcanePostTest` |
| F7 Cutscene | `6c83d82` | 7 glifos originais; só ao conjurador; regra `cutscenes` desligável; `CutsceneDirector` (cliente) | 396 + `CutsceneSendGameTests`, `CutsceneTrackTest` |

Suíte na última rodada: **396 GameTests obrigatórios verdes** (`build/gametest-run/logs/latest.log`) e JUnit verde.

## Arquivos principais criados

- Cliente: `client/post/ArcanePost.java`, `client/post/ArcanePostChain.java`, `client/compat/RenderCompat.java`,
  `client/render/EdgePulseRenderer.java`, `client/render/PulseMath.java`, `client/render/EdgeSweep.java`,
  `client/render/RainCloudRenderer.java`, `client/render/RainCloudShape.java`, `client/render/ArcaneRenderTypes.java`,
  `client/CutsceneDirector.java`, `client/CutsceneTrack.java`.
- Servidor: `execution/Cutscenes.java`, pacotes `S2CRainCloudPacket`, `S2CEdgePulsePacket`, `S2CCutscenePacket`.
- Shaders: `assets/arcane/shaders/post/edge_pulse.json`, `assets/arcane/shaders/program/edge_pulse.{json,vsh,fsh}`.
- Textura: `assets/arcane/textures/item/mana_crystal_fragment.png`; sprites `textures/particle/fx_mist_0..3.png`.
- Testes: `CrystalFragmentTextureTest`, `MistFamilyTest`, `MistCurvesTest`, `RenderCompatTest`, `RainCloudShapeTest`,
  `PulseMathTest`, `EdgeSweepTest`, `ArcanePostAssetsTest`, `ArcanePostTest`, `CutsceneTrackTest`;
  GameTests `CutsceneRuleGameTests`, `EdgePulseGameTests`, `CutsceneSendGameTests`.

## Como testar

```powershell
$env:JAVA_HOME = "$env:USERPROFILE\.gradle\jdks\eclipse_adoptium-17-amd64-windows\jdk-17.0.11+9"
.\gradlew.bat test runGameTestServer --offline
```

Para ver o visual: `.\gradlew.bat runClient --offline -PquickPlay=ArcaneTest` e conferir o log do cliente por
"Arcane post: cadeia do pulso de bordas carregada (2 passes)" ou erro de shader.

## O que foi testado de fato

- JUnit e GameTests dos itens acima passaram na suíte (ver tabela).
- O GLSL de `edge_pulse` **não foi compilado**: só conferido por leitura e por JUnit estático (uniforms e constantes
  batem entre `.json`, `.fsh` e Java).
- `PostChain` do 1.20.1 não tem `setUniform(String, float)` (confirmado com `javap`); a F6 contornou com subclasse que
  sobrescreve `addPass`, só API pública.

## Pendente (com motivo)

- **Sombra brincalhona (escopo 3):** não feita. Depende da silhueta do modelo (plugin do Blockbench). A infraestrutura
  (pacote e renderer só visual, sem entidade no servidor) é viável, mas ficou fora desta rodada.
- **Boneco de treino (escopo 3):** não feito. Depende de modelo de objeto (Blockbench) e de decisão de design sobre a
  armadura (estética do boneco: poste com saco, alvo ou pilar rúnico; pergunta aberta ao Everton).
- **Plugin do Blockbench (escopo 4):** não feito. Exige baixar o Blockbench (autorizado pelo Everton, mas o arquivo
  não foi baixado nem registrado nesta rodada) e escrever o plugin em JavaScript; não há como testar dentro do app aqui.
- **Movimento de câmera na cutscene:** pede access transformer (pergunta aberta (a)).
- **Embeddium e Oculus reais:** não testados (exigem jars de dev; pergunta (b)).
- **Véu de Vapor por post e cinza do Parar o Tempo:** não feitos; só depois de ver o `ArcanePost` em jogo.
- **Sons novos** (chuva contínua, pulso): não feitos; continuam os sons atuais.
- **Tudo visual:** NÃO visto em jogo (lista em `docs/PENDENTE_HUMANO.md`).

## O que precisa do Everton de manhã

1. Ver em jogo o pulso (anel, arestas e contorno por post), a nuvem da Chuva, a névoa do Vapor e o fragmento.
2. Ver a cutscene dos 7 glifos originais e decidir se a câmera deve se mover (access transformer).
3. Responder as perguntas abertas em `docs/PERGUNTAS.md` (seção "Revamp visual"): (a) access transformer; (b) jars de
   Embeddium e Oculus para teste de dev; (c) pulso também em Sentir e Revelar; (d) estética do boneco de treino.
4. Confirmar o download e a origem do Blockbench para o plugin (se quiser que a próxima rodada faça a sombra e o boneco).
