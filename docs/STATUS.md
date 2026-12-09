# Arcane: status atual

Atualizado em 4 dez 2026. Fonte curta do estado do mod. O histórico de cada rodada está em `docs/CHANGELOG_DEV.md`; a
lista de glifos, em `docs/GLIFOS.md` (gerada). O que precisa de olho, ouvido ou mão humana está em
`docs/PENDENTE_HUMANO.md`.


## Números

- **209 glifos** (fonte: `tools/glyph_table.py`; 30 nov: +Chuva (forma), +Reanimar Jogador; 29 nov: +Condutor e +Carinho de volta): 12 formas, 15 filtros, 30 condições, 111 efeitos, 37 modificadores e
  1 ativador (26 nov: saíram Planar, Atraso, Ferido, Inverter, o efeito Chuva e Carinho, com aliases). Tiers 1 a 4, mais 7 glifos originais de tier 5 (só ao derrotar uma Hidra).
- Testes: JUnit (`src/test/java`) e 381 GameTests obrigatórios (`src/main/java/com/arcane/gametest`); 4 dez: 381 verdes (JUnit verde).
  Comando: `.\gradlew.bat test runGameTestServer --offline` com JDK 17.
- Até 10 glifos por magia; custo cresce com fator 1,3 a partir do 4º glifo.

## O que existe (mecânica coberta por testes)

- **Motor de magia:** a ordem dos glifos importa (forma, filtros, condições, efeitos, modificadores, grupos, repetição e
  atrasos que se somam). Alvos tipados (criaturas, blocos, pontos vazios), prévia na bancada, zonas, barramento de eventos
  (`SpellEvents`), tabela de interações elementais em `data/arcane/interactions/*.json`.
- **Conjuração:** modos tocar, carregar, segurar e alternar; roda radial (R), conjuntos 1 a 4, regulador de área;
  magias armadas (Ao Sofrer Dano, Ao Morrer, Após N Acertos, Ao Dormir etc.); contramagia; Coro (vários jogadores).
- **Bancada e grimório:** grimório cai ao morrer (só o dono recupera, com penalidade de mana); pousado na bancada, a pena
  escreve 1 s por glifo; outro mago pode levá-lo e estudá-lo (1 glifo por dia de jogo). Estágios 1 a 7 do grimório.
- **Mana:** base, bônus por glifos e poções, cristais (zonas ×N), envenenamento por mana, nível contra controle.
- **Fragmentos de cristal (rodada 5, etapa 3):** 20% de chance de fragmento ao quebrar sem Toque de Seda; ×1,5 perto
  (chão ou moldura, 8 blocos) e ×2 no inventário, para regeneração e poder; contador de exposição que sobe 1 s/s e desce
  4 s/s sem zerar (Fraqueza I aos 5 min, veneno de zona 1 aos 15 min); Toque de Seda com teto de 16× e zona menos uma.
  Números provisórios em `ArcaneConfig`; decisões em `DECISIONS.md` (item 9).
- **Rituais:** altar com oferendas, giz, Bússola Arcana (desenho animado), círculos de raio 4, 8 e 16, lendário pelo valor
  das oferendas. O glifo **Ativar** dispara um ritual armazenado num altar a até 48 blocos.
- **Desenhos em objetos:** Pena Arcana + tintas (comum, sangue, invisível), canetas de bloco, Caneta de Fênix e de
  Criatura, solvente; gatilhos por pisar, abrir, proximidade, sinal de redstone; armadura e escudo.
- **Mundo:** magos NPC (18 variantes, personalidades), cristais de mana, Ruínas Arcanas, covis de Hidra com masmorra
  procedural, Hidras de 14 estágios (seladas, fases por cabeça, fúria, morte por glifo), Golem Rúnico e Lobo Espectral.
- **Restaurar híbrido** (etapa 7, 30 nov): terreno natural volta pela seed, sem teto; construções de jogador no diário (4.096). Ver `DECISIONS.md` item 22.
- Bolso Arcano, Cetro/cajado (6 magias, 48 aparências).
- **Regras do mundo:** `/arcane rules` com perfis Seguro, Épico e Sem limites; tetos de área, ritual e cristal em config.
- **Servidor dedicado:** subiu sem erro de classe do cliente (18 nov).

## NÃO visto em jogo por um humano (resumo; detalhe em PENDENTE_HUMANO.md)

Estes pontos foram vistos só pelo roteiro automático ou por nenhum teste visual. Everton jogou cerca de 2 h em 24 nov,
mas ainda não confirmou cada item.

- Interface: roda R com teclado real, grimório enxuto, GUI do altar, tela de regras e perfis, tooltip da prévia, Bolso.
- Hidra: (9 dez) mira por lado, alvo por hitbox, pescoços que se desviam e alongam, paleta por semente/glifo; modelos do Blockbench integrados com animações próprias (hidras por glifo, 3 guardiões, lobo, golem, blocos e itens; lista em `docs/LISTA_CONFERENCIA_MODELOS.md`; só a lógica e a carga têm teste);
- Hidra: modelo novo (patas digitigradas, pescoço e cauda longos) andando no terreno; luta real nos estágios altos;
  decapitação; mortes por glifo; covil e masmorra em jogo normal.
- Efeitos: onda, pilar, impacto, flash de conjuração, holograma do Projetor, coluna roxa da gravidade, Petrificar,
  correntes do Selamento, títulos do Batizar, sinais de mana vazando, invisibilidade (distorção).
- Sensação: voo estilo Frieren e níveis de velocidade, planar, Investida, Gancho, Atravessar, tremor de câmera.
- Som: todos os sons são sintetizados (`tools/gen_sounds.py`) e nenhum foi aprovado por ouvido humano.

## Testes instáveis e problemas conhecidos

| Teste ou problema | Situação |
|---|---|
| Foco entrega a criatura na mira | **Causa achada (25 nov):** a busca de entidades só vê seções já acessíveis; o teste conjurava no mesmo tick do spawn. Agora espera a criatura aparecer na busca. |
| Foco não vê através de parede | Mesmo defeito, mas passava sem testar nada (falso positivo). Corrigido junto. |
| Desenho por proximidade | **Causa achada (25 nov):** jogadores falsos de testes antigos ficavam na área (o GameTest não limpa jogadores). `TestPlayers`. |
| Golpe de cauda da Hidra | Provavelmente a mesma causa (mira o jogador remanescente); não falhou mais. |
| Masmorra do covil com 1 sala | **Corrigido (25 nov):** salas sem lugar eram puladas; `LairDungeonPlanTest`. |
| Pilar olhando de muito alto, Parar o Tempo | Não falharam nas rodadas de 25 nov; causa provável a mesma, não provada. |
| `/kill` não matou a Hidra do estágio 7 | **Explicado (25 nov):** morre na hora; a barra ficava nos 5,5 s da morte em runas. Barra some na morte. |
| Crash "Pose stack not empty" | **Corrigido (25 nov):** voar com Flutuar estando invisível pelo glifo empurrava a pose duas vezes e desfazia uma. |
| Servidor "Can't keep up" | **Medido (25 nov):** cratera de raio 64/128 trava 5,7/13,5 s no cálculo da lista (só sem os tetos). Ver `docs/CARGA.md`. |

## Limitações registradas

- O Restaurar híbrido cobre crateras grandes no terreno natural. Limitações: ruínas e covis que o mod põe por código contam como construção de jogador (diário); o terreno de reserva leva de 0,4 a 30 s por chunk (medido na suíte), então logo depois da explosão os blocos voltam pelo estado de antes, no ritmo do diário.
- Roubar o grimório da bancada só funciona com o dono online.
- `ArmedSpells` ainda não passa pelo barramento `SpellEvents`.
- "Propriedades de bloco" das canetas de bloco: design não definido.
- Caçadores sem magia: outro módulo, adiado por Everton.
- As interações elementais usam `SpellElement.mechanic` (mapa antigo de 23 efeitos); os 16 elementos visuais vêm de
  `data/arcane/elements/effects.json`.

## Build e CI

- Toolchain Java 17 (`build.gradle`). O workflow `.github/workflows/build.yml` instala JDK 21 só para rodar o Gradle;
  o toolchain 17 é baixado pelo Gradle. O CI roda `./gradlew build`, que não executa os GameTests.

## Andamento das fases

- **Revamp visual, F1 (fragmento de cristal), 8 dez: feita.** Textura do item própria (lasca, 44% de cobertura), antes cópia do bloco. Suíte: 381 GameTests obrigatórios verdes e JUnit verde (`CrystalFragmentTextureTest`). NÃO visto em jogo. Plano e fases: `docs/REVAMP_ANALISE_OPUS.md` (seção E). Decisões: `docs/DECISIONS.md` (item 24).
- **Revamp visual, F2 (Nuvem de Vapor), 8 dez: feita.** Família de partícula nova `mist` (4 quadros de 32 px, bolha macia sem aresta, `gen_art_vfx.py --element-fx`), com comportamento próprio no `ElementFxParticle` (vida 70 a 110 ticks, cresce de 0,6x a 1,7x, gira devagar, alpha de pico 0,32, nunca aditiva; constantes `MIST_*`). `Fx.vapor` passa a usar `Fx.vaporOptions` (família `mist`) em vez da água; `VaporOverlay` intocado. Testes: JUnit `MistFamilyTest` e `MistCurvesTest`, GameTest `vaporParticlesUseTheMistFamilyNotWater`. Suíte: JUnit verde e 382 GameTests obrigatórios verdes. NÃO visto em jogo (a folha de contato de elementos não tem a nuvem; tamanho, alpha e duração são provisórios).

- **Revamp visual, F3 (base de compatibilidade e regras), 8 dez: feita.** `client/compat/RenderCompat` detecta Embeddium/Rubidium e Oculus por `ModList` e o shaderpack por reflexão em `IrisApi` (sem import nem dependência; cache reavaliado a cada 40 ticks; predicados injetáveis). `ClientPrefs.postEffects`, `edgePulse` e `cutscenes` (padrão ligado, ainda sem consumidor além de `RenderCompat.postAllowed()`), três botões novos na tela de opções. `ArcaneConfig.CUTSCENES` e a regra `cutscenes` em `WorldRules.ALL`, fora dos `PROFILES` (botão na tela de /arcane rules). Testes: JUnit `RenderCompatTest` (11), GameTests `CutsceneRuleGameTests` (2). Suíte: JUnit verde e 384 GameTests obrigatórios verdes. NÃO visto em jogo (layout da tela de opções; Embeddium e Oculus reais não testados).

- **Revamp visual, F4 (Chuva), 8 dez: feita.** A forma Chuva deixa de mandar anel e partículas por pulso. `S2CRainCloudPacket` (início: centro, altura da nuvem, raio, duração, cor e elemento; fim: id) sai uma vez por conjuração e uma vez no fim da zona (`Zones.finish`); `client/render/RainCloudRenderer` desenha as 3 fases no cliente (puffs `mist` pela fachada `Fx`, disco escuro na base, riscos de chuva em quads gerados a cada tick e respingos), com orçamento por `FxSettings`; a geometria é `RainCloudShape` (pura). Mecânica (pulsos, molhar, teto) intocada e o som `rainfall_drop` por pulso mantido. Testes: JUnit `RainCloudShapeTest`, GameTests `rainfallSendsOneCloudStartPerCast` e `rainCloudIdMatchesBetweenStartAndEnd` (lote próprio) além dos 9 de `RainfallGameTests`. NÃO visto em jogo; sem som novo (chuva contínua pendente). Números: `docs/PERGUNTAS.md` (Revamp visual).
- **Revamp visual, F5 (Pulso de bordas, geometria), 8 dez: feita.** O Eco deixa de mandar `ParticleTypes.GLOW` por ponto: o servidor sorteia os mesmos pontos de sempre (até 700, raio 4 a 32) e manda UM `S2CEdgePulsePacket` só ao conjurador (origem, raio, cor e cor secundária do elemento, bloco base e 4 bytes por ponto: dx, dy, dz e máscara das faces com parede). `client/render/EdgePulseRenderer` desenha o anel (torus macio com núcleo claro, mais disco fino aditivo atrás) que cresce em 1,2 s e apaga em 1,5 s, e as arestas e cantos das paredes reveladas SEM teste de profundidade (`ArcaneRenderTypes.GLOW_NO_DEPTH`), acesas quando a frente passa e apagando em 2 s; orçamento de 1.500 arestas por quadro (as mais recentes), reduzido por `FxSettings.quality()`; opção `edgePulse` e "reduzir clarões" respeitadas. Contas puras em `PulseMath` e `EdgeSweep`. Testes: JUnit `PulseMathTest` e `EdgeSweepTest` (mundo falso, orçamento por quadro), GameTests `EdgePulseGameTests` (3, um lote por teste: só o conjurador recebe, até 700 pontos, nenhuma partícula do jogo base, raio preso em 4 a 32, mob não manda, pacote vai e volta). Suíte: JUnit verde (258) e 389 GameTests obrigatórios verdes. NÃO visto em jogo; sem som novo; o contorno por post (F6) e o fallback do cliente para faces à vista não existem ainda. Números: `docs/PERGUNTAS.md` (Revamp visual).
- **Revamp visual, F6 (Pulso de bordas, contorno por post), 8 dez: feita (GLSL NÃO compilado nem visto em jogo).** `client/post/ArcanePost` (instâncias próprias de `PostChain`, nunca o slot de `GameRenderer.loadEffect`; `AFTER_LEVEL`; só com pulso vivo e `RenderCompat.postAllowed()`; resize pela janela; fecha na recarga de recursos; se a cadeia falhar, log único e só geometria até recarregar) e `ArcanePostChain` (o `PostChain` do 1.20.1 não tem `setUniform`: a subclasse guarda os `PostPass` de `addPass` e ajusta uniforms escalares pelo `EffectInstance` público, sem AT nem reflexão). Assets: `shaders/post/edge_pulse.json` (lê `minecraft:main:depth` como auxtarget) e `shaders/program/edge_pulse.{json,vsh,fsh}`: Sobel na profundidade linear vezes `PulseMath.ringMask` (faixa gaussiana e rastro, mesmos pesos da geometria). `EdgePulseRenderer.latestView` (só leitura) e `PulseMath.ringMask`/`TRAIL_WEIGHT`/`BAND_WEIGHT` (a geometria passa a usar a mesma conta). Testes JUnit: `ArcanePostAssetsTest` (arquivos, programas, uniforms do .json x .fsh x `ArcanePost`, constantes do GLSL) e `ArcanePostTest` (predicado `usePost`, reduzir clarões, reconstrução da posição por profundidade). Números provisórios em `docs/PERGUNTAS.md`. Em terceira pessoa o post mede até o ponto real do pulso (sem o erro de 4 blocos). Pendente humano: compilar o GLSL no `runClient` e ver o contorno (`docs/PENDENTE_HUMANO.md`).
- **Revamp visual, F7 (Cutscene dos originais, servidor e esqueleto do cliente), 8 dez: feita (NÃO vista em jogo; sem movimento de câmera).** `execution/Cutscenes` lê do registro a família `original` (hoje os 7 glifos de tier 5: Parar o Tempo, Retroceder, Colapso Espacial, Aniquilação, Eclipse, Gênese, Inversão da Gravidade; nada escrito à mão) e manda a cutscene só ao conjurador (jogador conectado, não espectador) com a regra `cutscenes` do mundo ligada (`WorldRules.enabled`). `OriginalGlyphs.fx(ctx, call, ...)` recebe o conjurador (a mecânica não mudou; Retroceder manda uma vez só). `S2CCutscenePacket` (id do glifo e 1 a 50 ticks = 2,5 s) registrado em `ModNetwork` com contador de teste (`cutsceneSends`, `lastCutsceneTarget`, `lastCutscene`). Cliente: `CutsceneDirector` (faixas pretas, FOV, mão e HUD escondidas, clarão de entrada cortado por "reduzir clarões"; cancela com tecla de movimento apertada de novo, dano, tela aberta ou opção `cutscenes` desligada) e `CutsceneTrack` (quadros-chave e regras de cancelamento, funções puras). Sem access transformer: a câmera não se move (pergunta aberta (a)). Black Flash (não existe), Domínio, Corte e Hidra: nenhuma cutscene. Testes: JUnit `CutsceneTrackTest` (10), GameTests `CutsceneSendGameTests` (7, um lote por teste: lista elegível = tier 5 com família original, 1 pacote só ao conjurador, os 7 originais conjurados de verdade, regra desligada, Corte, mob e espectador, Domínio, pacote ida e volta). Suíte: JUnit 282 verdes e 396 GameTests obrigatórios verdes. Números em `docs/PERGUNTAS.md` e visual em `docs/PENDENTE_HUMANO.md`.
- **Revamp visual, Sombra Brincalhona (modelo do Blockbench), 9 dez: feita (NÃO vista em jogo).** `LifeEffects.PlayfulShadow` deixa de mandar `SQUID_INK`: roda uma vez por execução, guarda `UUID -> fim` (só reenvia se o fim passar o atual em 20 ticks ou mais) e manda `S2CPlayfulShadowPacket(entityId, ticks, rgb)` por `TRACKING_ENTITY_AND_SELF` para cada alvo vivo (cor = elemento da magia; sem elemento, Vazio). Cliente: `PlayfulShadowRenderer` (3 fases, corpo translúcido, olhos emissivos em `RenderType.eyes`) com a conta pura em `ShadowMotion`; modelo `assets/arcane/models/entity/playful_shadow.json` exportado do Blockbench (formato bedrock, plugin arcane_bridge) e carregado por `BedrockGeometry` (puro) e `BedrockModelLoader` (`LayerDefinition` do classpath; recusa rotação estática e UV por face). Textura 32x32 por `tools/gen_model_textures.py`. O JSON saiu com `identifier` e tamanho de textura padrão porque o plugin carregado era o 0.1.0: os 3 campos foram corrigidos à mão (o bridge 0.2.0 do repositório já aceita `name` e `texture_size`; precisa recarregar o plugin). Testes: JUnit 20 novos (`BedrockGeometryTest`, `EntityModelAssetsTest`, `BedrockModelBakeTest`, `ShadowMotionTest`, `S2CPlayfulShadowPacketTest`; o carregador monta e assa o modelo em JUnit), GameTests `PlayfulShadowGameTests` (3, um lote por teste). Suíte: JUnit 302 verdes e 399 GameTests obrigatórios verdes (entrega 1). `runClient` até o fim do recarregamento de recursos sem "Failed to load model" (o JSON em `models/entity` é ignorado; não precisou ir para `geo/`). Números: `docs/PERGUNTAS.md`; visual: `docs/PENDENTE_HUMANO.md`.
- **Revamp visual, Boneco de Treino como poste (entrega 2 dos modelos), 9 dez: feito (NÃO visto em jogo).** O boneco deixa de ser `HumanoidMobRenderer` com modelo de zumbi e camada de armadura (reprovado em jogo em 30 nov) e vira um objeto: `ArcaneDummyRenderer` agora é `MobRenderer` com `TrainingPostModel` (base cruzada, poste, barra transversal e cabeça redonda de lona, 30 px; modelo `assets/arcane/models/entity/training_post.json`, exportado do Blockbench desktop pelo plugin arcane_bridge, carregado por `BedrockModelLoader` via `ClientSetup`). Placas cumulativas pelo nível de armadura que já existia no servidor (`armorTier()`): ferro = peito, diamante soma os ombros, netherita soma o elmo, ligadas por `ModelPart.visible`; a cor do nível (`TrainingPlates.TINT`, provisória) multiplica a textura cinza neutra numa segunda passada. Balanço de 8 graus ao apanhar. Letreiro, `shouldShowName`, hitbox, entidade, dano, medidor, relatório e armadura equipada no servidor não mudaram. Textura 64x64 de `tools/gen_model_textures.py` (estendido); sai `textures/entity/training_dummy.png` (e `entity_texture()` de `tools/gen_dummy_assets.py`). O JSON saiu com `identifier` e tamanho de textura padrão (plugin 0.1.0 ainda carregado no Blockbench): os 3 campos foram corrigidos à mão, o resto é a exportação. Testes: JUnit `TrainingPlatesTest` (lógica pura nível -> placas, cores, balanço), `EntityModelAssetsTest` (ossos, caixas e UV no canvas 64x64, textura, placas neutras), `BedrockModelBakeTest` (o poste assa e o nível liga as placas); GameTests `TrainingPostGameTests` (lote próprio `training_post`: nível sincronizado manda nas placas, armadura equipada no servidor, hitbox igual). Suíte: JUnit 311 verdes e 401 GameTests obrigatórios verdes ("All 401 required tests passed"). Números e desvios: `docs/PERGUNTAS.md`; visual: `docs/PENDENTE_HUMANO.md`.
- **Correções do teste em jogo de 30 nov, sessão 1 (4 dez): feita.** Dispel desarma (Persistência, 60 s) ou destrói os desenhos da Pena nos blocos e pontos alvo; o Condutor atrai também o raio do glifo Trovão; Carinho só mostra corações; grimório caído cai até o chão e é desenhado parado ali (não segue mais o dono), sem sombra solta, e outro jogador pode recolhê-lo sem virar dono; Restaurar devolve crateras grandes em terreno novo (raio 16: 16.232 de 16.233 blocos em 6,4 s). Testes novos em `DispelWorldGameTests`, `GrimoireFallGameTests` e `HybridRestoreGameTests`. Suíte: 381 GameTests obrigatórios e JUnit verdes. NÃO visto em jogo. Decisões em `docs/DECISIONS.md` (item 23).

- **Rodada 2 item 12 (Restaurar híbrido), etapa 7 (30 nov): feita.** Terreno natural regenerado pela seed num nível reserva (thread própria, nunca bloqueia o servidor), sem teto; construções de jogador no diário (4.096). Suíte: 366 GameTests obrigatórios verdes, incluindo `HybridRestoreGameTests` (6), e JUnit verde (`NaturalLogTest`). NÃO visto em jogo. Decisões em `docs/DECISIONS.md` (item 22) e `docs/PERGUNTAS.md`.

- **Rodada 6 do QA, etapa 6 (30 nov): feita.** Portão da Hidra: antes do primeiro Guardião de Ruína morto no mundo, a Hidra não é ferida (só o `/kill`), os selos não podem ser minerados e `/arcane hydra` é recusado (quem tenta vê a luz dos selos e uma linha na barra de ação). A morte do Guardião (`arcane:ruin_guardian`) abre o portão uma vez por mundo e manda a onda (`RuinWave`): visual, texto "O arcano do mundo foi desbalanceado" para quem está no raio, sem dano. Depois, os selos viram quebráveis pela propriedade `open` do bloco (`HydraSealBlock`). Testes em `HydraGateGameTests` (5 GameTests); suíte: JUnit verde e 360 GameTests obrigatórios verdes. Ajuste de teste existente: `hydraSleepsSealedUntilTheLastSealBreaks` abre o portão antes. NÃO visto em jogo: a onda, o aviso e a quebra dos selos. Decisões em `docs/DECISIONS.md` (item 21) e `docs/PERGUNTAS.md`.

- **Rodada 5 do QA, etapa 5 (30 nov): feita.** Forma Chuva (`rainfall`): nuvem de raio 5 no ponto mirado, 6 s, um pulso por segundo; só molha e atinge quem está sem teto (centro do topo; dentro de casa a nuvem desce até o teto). Sem Fogo molha e apaga fogo; com Fogo, a gota não molha e a Nuvem de Vapor pode nascer. Sem chão, falha antes da mana. Código em `RainfallFormHandler`; testes em `RainfallGameTests` (9 GameTests). Números provisórios em `ArcaneConfig` (`rainfall*`) e no glifo. Som `rainfall_drop` sintetizado. Suíte: JUnit verde e 355 GameTests obrigatórios verdes. Ajustes de testes existentes: contagem de glifos (208→209) e o teste de loot das ruínas agora ignora baús naturais do mundo (`minecraft:chests/`), que nasciam dentro da área do teste. NÃO visto em jogo: nuvem, gotas, som e a fase de formação e fim da nuvem (ainda não existem). Decisões em `docs/DECISIONS.md` (item 20) e `docs/PERGUNTAS.md`.

- **Rodada 5 do QA, etapa 4 (30 nov): feita.** Reanimar Jogador (`revive`): revive um jogador que morreu há até 120 s, a até 16 blocos, uma vez por morte, no ponto da morte com metade da vida; custa metade da vida restante do conjurador e exige Potência (`PlayerDeaths`, `RevivePlayerEffect`). Corte: custo 3, alvo único, dano +5% por ponto de armadura e escalado pela vida restante (piso 25%). Custo pelo valor final: efeitos e alcance pagam pelo valor depois dos modificadores (Potência, Duração, Sobrecarga, Alcance). Rascunho de 28 nov integrado em `DECISIONS.md` (itens 10 a 19). Suíte: JUnit verde e 346 GameTests obrigatórios verdes. NÃO visto em jogo (a tela de morte real não foi testada; os testes simulam morte e renascer). Decisões em `docs/DECISIONS.md` (17 a 19) e `docs/PERGUNTAS.md`.

- **Rodada 5 do QA, etapa 2 (29 nov): feita.** Grimório com dono indestrutível (entidade parada, esfera do vazio, queda volta ao spawn), descoberta só pelas fontes da planilha (experimento não ensina), zona dispara com conjurador ausente ou mundo fechado. JUnit 196 e 328 GameTests verdes. NÃO visto em jogo. Detalhes em `docs/CHANGELOG_DEV.md` e `docs/PERGUNTAS.md`.

- **Rodada 5 do QA, etapa 1 (29 nov): feita.** `docs/PLANILHA_DESCOBERTA.md` (111 efeitos nas três colunas). Dispel desarma
  desenhos com Persistência por 60 s (config `dispelDisarmSeconds`) e destrói os demais; atinge desenhos de criaturas e de
  objetos que elas carregam; tira o Condutor; não toca em escrituras. Eletrificar e Condutor são glifos separados (`mode`
  salvo migra). Condutor atrai o raio para criatura, jogador ou bloco. Potência: ×1,5 por glifo afetado (config
  `powerCostPerAffected`). Carinho volta como glifo próprio (só animais, 4 HP). Toque sem alvo falha sem mana. Lendário
  exige círculo de raio 16. Suíte: JUnit verde e 317 GameTests obrigatórios verdes. NÃO visto em jogo.
  Decisões em `docs/PERGUNTAS.md` (rodada 5) e `docs/DECISIONS.md` itens 5 e 6.

Prompt 3 de 26 nov (formas, Mais Próximo, poda de glifos, contrato de presença):

- **Feito, 26 nov.** Mapa de aliases com caso "dropado" (`GlyphAliases`, `RemovedGlyphMigrationTest`); cortes de
  Planar, Atraso, Ferido, Inverter (sem tocar em Inversão da Gravidade), efeito Chuva e Carinho, com loot, idioma,
  ícones, handlers e testes; Vincular com uma frase e GameTest de distância. **Mais Próximo** logo depois da forma vira
  entrega (`Seek`): Raio, Toque e Foco miram a criatura mais perto, o Pilar assenta sob ela, o Projétil sai na direção
  dela, Aura e Onda ficam só com ela; depois de outro filtro, continua filtro. Prévia diz qual dos dois. **Raio** não
  entrega ponto vazio e falha sem mana no ar. **Projétil** detona no fim da vida. **Coluna** pega todas as criaturas do
  fuste e o terreno da coluna. **Toque** +25% (config) e alcança o bloco atrás da criatura. Falhas de forma antes da
  mana num lugar só (`CastingService.formFailure`). Presença: feixe que se apaga no ar e estouro do orbe; NÃO vistos.
  306/306.

Adendo de 25 nov (prompt 2): fases H a N, nesta ordem. Números novos: `docs/PERGUNTAS.md`, "Números provisórios".

- **H (Boneco de Treino Arcano), 25 nov: feita.** Entidade `training_dummy` (nunca morre, volta ao máximo após 5 s sem
  dano), letreiro em corações (barra, último golpe, média por segundo, tags de estado, mana da última conjuração),
  armadura e perfil de afinidade por clique, `/arcane dummy report` em HP exato. `DamageMeter` é o mesmo medidor da
  simulação de balanço. NÃO visto em jogo. 272/272.
- **I (afinidades elementais), 25 nov: feita.** `data/arcane/affinities/*.json` (6 perfis conservadores, provisórios),
  datapack sobrescreve por id, JSON inválido só gera aviso. O dano dentro de um efeito usa o elemento de gameplay dele
  (`effects.json`), uma vez por golpe, com teto `affinityMaxTotal` junto das reações. Retorno: anel maior e tom agudo na
  fraqueza, tom abafado na resistência (NÃO visto nem ouvido). Hidra sem perfil (inalterada). 276/276.
- **J (modificadores de Projétil), 25–26 nov: feita.** Glifos novos `homing` (Perseguir), `ricochet` (Ricochete),
  `fragment` (Fragmentar) e `arc` (Arco), pela `glyph_table.py`, com loot no padrão de tier. Só valem na forma Projétil
  (a prévia avisa nas outras). Perseguir curva com teto por tick, no cone à frente, e respeita o filtro do trecho; sem
  filtro, nunca você, aliados ou bichos. Ricochete conta cada quique como um acerto e perde força. Fragmentar parte
  em cacos fracos que nunca fragmentam. Arco cai no ponto mirado e Perseguir só curva na descida. Os quatro juntos
  degradam até caber em `projectileMaxTriggers` (8), sem erro. Rastros próprios (espiral, faísca, cacos) NÃO vistos. 283/283.
- **K (reações em massa, Nuvem de Vapor e Diário), 26 nov: feita.** As regras de `interactions/*.json` ganharam `id`,
  `name_key` e `hint_key` (opcionais; o formato antigo continua valendo). `mass_reactions` é uma estrutura genérica de
  limiar para zona; a única hoje é a Nuvem de Vapor (3 molhados queimados, 6 blocos de água no raio ou Chuva + Fogo):
  apaga fogo, molha, fere 0,25 ❤/s e some em 15 s, funde com as vizinhas, teto por chunk e por mundo, respeita
  `worldAlteringSpells`. Véu na tela só para quem está dentro (mais fraco com "reduzir clarões") e chiado novo
  (`reaction_vapor_*.ogg`), NÃO vistos nem ouvidos. Diário de descobertas por jogador (salvo no mundo), aba
  "Descobertas" no Grimório com "???" e "X de Y", aviso discreto e o som de glifo aprendido mais agudo. 287/287 (o teste da nuvem com 3 molhados falhou em 2 de 4 rodadas antes de esperar a conjuração; passou nas 2 últimas: vigiar).
- **L (voz da magia), 26 nov: feita.** `SpellVoice.compose` é pura e determinística (FNV-1a do id escolhe o grau da
  pentatônica, a categoria escolhe a oitava, no máximo 8 notas guardando a primeira, a última e as mais caras, tom
  entre 0,5 e 2,0). O servidor compõe e manda as notas num campo compacto do pacote de efeito de conjuração; o cliente
  toca por uma fila por tick (`VoicePlayer`), com uma amostra sustentada por família (7, em `sounds/voice/`). Rituais e
  magias grandes ganham quinta, oitava e cauda longa. Uma voz por jogador a cada 0,5 s. Opções: ligar/desligar, volume,
  nota ao passar o mouse no grimório (desligada). A pena da bancada soa na nota do glifo. `/arcane voice debug` e
  `tools/preview_voice.py` (WAVs em `tools/out/`). NÃO ouvido. 289/289.
- **M (maestria e assinatura, só aparência), 26 nov: feita.** Maestria (0 a 1) = média dos estados de conhecimento
  dos glifos, pesada pelo custo. Baixa: partículas tremidas, cor lavada, rastro com falhas, voz desafinada; alta:
  anel de acabamento e acorde limpo; maestria 1 é o visual de antes. Assinatura: semente pelo UUID e pelos dois
  elementos mais conjurados (contagem só cosmética, `StyleTally`; ver `docs/DECISIONS.md` item 1), motivo anel,
  espiral ou pontos em até 20% das partículas, paleta de daltonismo própria, desligada pelo Cor, opções para a sua e a
  dos outros. Vão no campo compacto do pacote de efeito. Teste de regressão: maestria 0 e 1 dão o mesmo dano e a mesma
  mana. Folha de contato: palavra `maestria` em `run/arcane_autotest.flag` (18 fotos). NÃO visto. 291/291.
- **N (Guardião de Ruína e Hidra), 26 nov: feita.** `HydraEntity` sem comportamento novo: o selo e o momento de
  fraqueza (×2) passaram pelo `PhaseGate` genérico (casca que só cai por estado ou reação + janela de vulnerabilidade),
  com a suíte verde. Proposta das afinidades da Hidra em `docs/PROPOSTA_HIDRA_AFINIDADES.md` (esperando aprovação,
  `docs/DECISIONS.md` item 2). Protótipo do **Guardião de Ruína** (`ruin_guardian`): só no Salão do Ritual das Ruínas
  Arcanas (50%), 60 HP fixos, casca de gelo que absorve tudo e só racha com Vapor (Molhar, depois Fogo), janela de 8 s
  com dano ×1,5, afinidade de gelo, recompensa modesta sem glifo original, tudo em `data/arcane/guardians/` e
  `affinities/ruin_guardian.json`. `/arcane guardian` (op) invoca um para teste. NÃO visto em jogo. 296/296.

- **E (manutenção), 25 nov: feita.** GameTests divididos por área (`GameTestSupport` + 8 classes); poderes, fases e
  morte da Hidra em `HydraPowers`, `HydraPhases`, `HydraDeath`. 267/267.

- **F (balanço por simulação), 25 nov: feita.** `BalanceSimulationGameTests` (roda só com flag); relatório em
  `docs/BALANCO_AUTO.md`: Explosão é o grande outlier; nenhum laço. Nada alterado. 267/267.

- **G (proposta), 25 nov: feita.** `docs/PROPOSTA_TAGS_DE_ESTADO.md` (tags de estado e reações num sistema só, com
  migração em 5 passos). Nada implementado.

- **D (robustez), 25 nov: feita.** Carga medida e limites propostos em `docs/CARGA.md`; diário do Restaurar salvo com
  autor; orçamento de reentrância; API `ProtectionProvider`; causa dos testes instáveis (jogadores de testes antigos) e
  do `/kill` na Hidra. 266/266.

- **C (visual dos elementos), 25 nov: feita.** Elementos em json, fachada `Fx`, sprites e sons novos, composição,
  reações, orçamento linear no raio. Visto só pelo roteiro (`docs/img/folha_elementos.jpg`); NÃO visto nem ouvido por
  humano. 261/261.

- **B (auditoria de glifos), 25 nov: B1 a B3 feitas; B4 aguarda aprovação.** Relatório em `docs/AUDITORIA_GLIFOS.md`
  (marque `[x]`). Em 26 nov o Inverter foi cortado e os GameTests opcionais do furo saíram junto. Aliases de glifo prontos (`GlyphAliases`, `GlyphAliasesTest`). 259/259.

- **A (higiene), 25 nov: feita.** CLAUDE.md, este STATUS, log movido para CHANGELOG_DEV, documento antigo arquivado,
  descrição do Ativar corrigida, CI consertado (o `gradlew` estava sem permissão de execução: as 19 últimas execuções
  falharam com "Permission denied" antes de compilar). Crash do voo invisível e Foco instável corrigidos. 257/257.
