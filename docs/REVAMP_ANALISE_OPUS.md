# Revamp visual: análise (Opus, 8 dez 2026)

Só análise; nenhum código foi alterado. Base: `docs/revamp 8-12-26.md`, `STATUS.md`, `RELATORIO_TESTE_JOGO_30NOV.md`,
`GLIFOS.md`, fim de `PERGUNTAS.md` e `DECISIONS.md`, skill `arcane-presence` e o código de `fx/`, `client/`,
`execution/`, `ArcaneConfig` e `WorldRules`.

## A. Glifos originais com cutscene

**Critério de "original":** glifo de **tier 5** cuja família é `original` em `tools/glyph_table.py` (linha 1173:
`families = ["original"] if tier == 5`), descrição começando com "Original:", handler em
`execution/handlers/OriginalGlyphs.java` e visual próprio em `client/render/OriginalFxRenderer.java` (tipos
`FX_TIME_STOP`..`FX_GRAVITY`, 0 a 6). Os três critérios dão os mesmos 7 glifos. A lista do código deve sair do registro
(família `original`), não de uma lista escrita à mão.

| Id | Nome | Por que a cutscene cabe |
|---|---|---|
| `arcane:time_stop` | Parar o Tempo | Cúpula, relógio que freia e mundo cinza: a câmera recua e mostra a esfera parada. |
| `arcane:rewind` | Retroceder | Hélice do destino até a origem: a câmera acompanha o eco do corpo voltando. |
| `arcane:space_collapse` | Colapso Espacial | Singularidade e criaturas sugadas num raio de 24: precisa de plano aberto para ser lida. |
| `arcane:annihilate` | Aniquilação | Esfera branca que vira vazio e coluna até o céu: o maior "momento" do mod. |
| `arcane:eclipse` | Eclipse | Disco negro no céu e raios em até 12 monstros (raio 64): a câmera sobe e olha o céu. |
| `arcane:genesis` | Gênese | Mandala, árvore de luz e terra florescendo no raio 24: plano aberto, calmo. |
| `arcane:gravity_inversion` | Inversão da Gravidade | Tudo sobe e despenca: câmera baixa olhando para cima. |

**Excluídos (pedido do Everton e critério):**
- **Black Flash:** não existe no código nem nos docs (zero ocorrências). Se vier a existir, não terá família `original`.
- **Domínio** (`arcane:domain`, modificador, tier 3).
- **Cortes:** o glifo **Corte** (`arcane:cut`, tier 1); também não há `SlashFx` no código.
- **Hidra:** os poderes (`FX_WARN`, `FX_DEVASTATE`, `FX_BREAKOUT`, `FX_AWAKEN`, `FX_ROAR`, `FX_SEAL_BREAK`, `FX_SHOCKWAVE`)
  passam pelo mesmo renderer, mas não são glifos.
- Todos os outros 202 glifos (tiers 1 a 4), inclusive os "grandes" (Explosão, Eco do Passado, Restaurar).

## B. Shader próprio e pós-processamento

**Estado atual.** Todo o render de magia usa `RenderLevelStageEvent` (`AFTER_PARTICLES` e `AFTER_TRANSLUCENT_BLOCKS`)
com `RenderType.lightning()`/`debugQuads()`. O único pós-processamento é o `desaturate.json` vanilla que
`OriginalFxRenderer` liga com `GameRenderer.loadEffect`. Esse slot é único: briga com o efeito do espectador e com
outros mods. Não há access transformer (comentado no `build.gradle`) nem mixin.

**Proposta (Forge puro, sem dependência):**
1. **`client/post/ArcanePost`**: dono de instâncias **próprias** de `PostChain` (não usa o slot de `GameRenderer`).
   Carrega `assets/arcane/shaders/post/<efeito>.json` e programas em `assets/arcane/shaders/program/`. Roda em
   `RenderLevelStageEvent.Stage.AFTER_LEVEL` (antes da GUI), chama `resize` quando a janela muda e `close` ao recarregar
   recursos. Um efeito só roda se estiver ativo (sem custo parado).
2. **Profundidade:** o JSON do post lê `minecraft:main:depth` como auxtarget (suportado no 1.20.1).
3. **Uniforms só escalares** via `PostChain.setUniform(String, float)`, que é público. Não precisa de matriz
   inversa: a distância à câmera sai da profundidade linear (`near`, `far`) e do UV de tela (`tanHalfFov`, `aspect`).
   Isso evita access transformer e reflexão em campo privado.
4. **Shaders de geometria próprios** (nuvem, anel com brilho suave) via `RegisterShadersEvent` (`ShaderInstance`) e um
   `RenderType` próprio. Também é Forge puro.
5. **O cinza do Parar o Tempo** passa para um post próprio do `ArcanePost`; o `desaturate.json` vanilla fica como
   fallback.

**Embeddium/Oculus opcionais (sem import):** `client/compat/RenderCompat` com
`ModList.get().isLoaded("embeddium")`/`"rubidium"`/`"oculus"`. Para o Oculus, chamar
`net.irisshaders.iris.api.v0.IrisApi.getInstance().isShaderPackInUse()` por reflexão (`Class.forName`, tudo em
`try/catch Throwable`, resultado guardado em cache e reavaliado a cada 40 ticks). Nada de `compileOnly` ou jar novo.
- **Embeddium:** só muda o render dos chunks; `RenderLevelStageEvent` e `PostChain` continuam valendo. Não há "caminho
  otimizado" real a ganhar. Ele entra como "compatível, conferido": é só detectado e registrado no log.
- **Oculus com shaderpack ativo:** o framebuffer principal e a profundidade passam a ser do pack, e o post próprio pode
  sair preto ou quebrado. Nesse caso o `ArcanePost` **se desliga** e cada efeito usa o caminho de geometria. Não existe
  API estável para injetar passes num shaderpack, então a "melhoria" com Oculus fica só em não quebrar e em pular o
  passe de sombra (`isRenderingShadowPass`, também por reflexão).
- Testar com os jars em `localRuntime` seria dependência nova de dev: **perguntar antes** (regra do CLAUDE.md).

**Fallback por efeito (vale sem post, com Oculus ativo ou com a opção desligada):**

| Efeito | Com post | Sem post |
|---|---|---|
| Pulso de bordas | Contorno por Sobel na profundidade, dentro da faixa do anel | Linhas de arestas (`RenderType.lines`) dos blocos e caixas das criaturas na faixa |
| Cinza do Parar o Tempo | Post próprio | `desaturate.json` vanilla (como hoje) e, com Oculus, só vinheta na GUI |
| Véu do Vapor | Desfoque e névoa leves | `VaporOverlay` atual (véu na GUI) |
| Chuva, nuvem, sombra, dummy | Não usam post | Geometria e partículas (é o caminho principal) |

Opções novas em `ClientPrefs`: `postEffects` (liga), `edgePulse` (liga). A opção "reduzir clarões" baixa a intensidade.

## C. Pulso de bordas

**Gatilho:** o glifo **Eco** (`arcane:echo`), que já é "um pulso mostra, só para você, o contorno das cavernas". Hoje
`LifeEffects.Echo` manda `ParticleTypes.GLOW` (vanilla como identidade, banido pela skill). A mecânica (quais pontos
são revelados, até 700, raio 4 a 32) fica igual; só o visual muda: o servidor manda um pacote ao conjurador com
origem, raio, cor e a lista de pontos.

**Técnica recomendada (híbrida):**
1. **Anel:** geometria própria (faixa de torus e disco fino aditivo) que cresce de 0 ao raio em cerca de 1,2 s e apaga
   por cerca de 1,5 s. Sempre roda, com ou sem post.
2. **Contorno do que se vê:** post `edge_pulse` com Sobel na profundidade linear, multiplicado por uma faixa gaussiana
   em volta de `dist == raioAtual` e por um rastro que decai atrás dela. Pega blocos **e** entidades de graça, a custo
   fixo por pixel.
3. **Contorno do que está escondido** (o propósito do Eco): os pontos do servidor viram arestas e cantos desenhados
   **sem teste de profundidade**, acesos quando a frente do anel passa por eles e apagando aos poucos. O post não vê o
   que está atrás da parede; por isso a parte geométrica não é opcional.
4. **Fallback do item 2:** varredura no cliente das faces expostas na faixa do anel, com orçamento por quadro (config,
   ex.: 1.500 arestas), mais as caixas das criaturas atravessadas.

**Descartadas:**
- Só geometria para tudo: custo na CPU cresce com o raio ao quadrado e dá contorno "de debug". Fica só como fallback.
- `setGlowingTag`/outline vanilla nas entidades: é visual vanilla, vaza para os outros jogadores pelo servidor e não
  pega blocos.
- Raio da distância por matriz inversa: exigiria access transformer para acessar os passes do `PostChain`.

Limite conhecido: em terceira pessoa o anel sai do jogador e o post mede a distância da câmera (erro de 4 blocos). É
aceito; documentar.

## D. Itens reprovados em jogo

**Chuva (`RainfallFormHandler.presence`).** A cada pulso (1/s) manda um `Fx.ring` na altura da nuvem e 2 partículas
por gota: é exatamente o "pisca a cada 1 s" do relatório. Não existe nuvem persistente nem chuva contínua.
*Mudança de render e dados:* pacote de início e fim (centro, altura da nuvem, raio, duração, cor do elemento) e um
`RainCloudRenderer` no cliente com 3 fases: nuvem que se forma (cerca de 1 s), sustain com puffs de névoa na altura da
nuvem e riscos de chuva contínuos em quads geométricos dentro do raio (gerados no cliente a cada tick, orçamento por
`FxSettings`), e dissolução. Respingos leves no chão. O servidor e a mecânica (pulsos, molhar, teto) não mudam.
*Viável sem Blockbench: sim, inteiro.*

**Nuvem de Vapor (`Fx.vapor`).** Usa `options(SpellElement.WATER, …)`, ou seja, a família de sprite **da água**: é a
"forma de gota" do relatório. *Mudança de render e dados:* família nova `mist` (sprite macio e redondo, 4 quadros, em
`gen_art_vfx.py --element-fx`), comportamento próprio no `ElementFxParticle` (cresce, gira devagar, alpha baixo, vida
longa) e `Fx.vapor` passando a usar `mist`. O `VaporOverlay` continua. *Viável sem Blockbench: sim.*

**Fragmento de cristal.** `textures/item/mana_crystal_fragment.png` é **idêntico byte a byte** (mesmo md5) a
`textures/block/mana_crystal.png`: a textura do bloco, opaca nos 16×16, nos 4 quadros. Por isso "ocupa o quadrado
inteiro". *Mudança de dados:* função `crystal_fragment()` em `gen_art_vfx.py` com silhueta de lasca (fundo
transparente, cerca de 40 a 55% de cobertura, mesma paleta e mesmo pulso de 4 quadros). O modelo `item/generated`
fica. *Viável: sim, é o item mais barato.*

**Sombra Brincalhona (`LifeEffects.PlayfulShadow`).** `ParticleTypes.SQUID_INK` em órbita a cada 2 ticks: fumaça preta
vanilla. *Render e dados:* trocar por um "boneco" só visual no cliente (pacote: alvo, duração; renderer com
`ModelPart`, pulos e olhar), **sem entidade no servidor**, para não mexer em mecânica (contagem de entidades, Dispel,
salvamento). *Depende de modelo novo:* a silhueta. A infraestrutura (pacote, renderer, animação procedural) é viável
agora; a forma final fica para o Blockbench.

**Boneco de Treino (`ArcaneDummyRenderer`).** É um `HumanoidMobRenderer` com o modelo do **zumbi** e a camada de
armadura humanoide. *Depende de modelo novo:* um objeto (poste com saco ou alvo). *Problema de design:* objeto não veste
armadura humanoide. Padrão: a armadura continua equipada no servidor (os números não mudam) e o visual mostra o nível
por placas ou faixas tintadas no modelo, mais o nome no letreiro (que já mostra). A hitbox (`Mob`) e o letreiro não
mudam. *Sem Blockbench:* só o código do renderer (trocar a classe base para `MobRenderer` com modelo próprio); o
modelo fica pendente.

## E. Corte para esta madrugada

Ordem pelo risco e pelo valor. Cada fase gera um commit, atualiza o `STATUS.md` e tem visual "NÃO visto em jogo" em
`PENDENTE_HUMANO.md`.

1. **F1, Fragmento.** Arquivos: `tools/gen_art_vfx.py`, `textures/item/mana_crystal_fragment.png` (+ `.mcmeta`).
   Teste JUnit `CrystalFragmentTextureTest`: a imagem é diferente da do bloco, tem 4 quadros e 30 a 70% de pixels
   transparentes. *Pronto:* teste verde e jar com a textura.
2. **F2, Vapor.** `gen_art_vfx.py`, `textures/particle/fx_mist_*`, `FxFamilies`, `ModParticles`, `ElementFxParticle`,
   `Fx.vapor`. Teste JUnit: as opções do vapor usam a família `mist`, e `VanillaFxUsageTest` continua verde.
   `VaporGameTests` verde. *Pronto:* suíte verde, folha de contato `elementos` com o vapor.
3. **F3, Base de compatibilidade e regras.** `client/compat/RenderCompat`, `ClientPrefs` (`postEffects`, `edgePulse`,
   `cutscenes`), `ArcaneConfig.CUTSCENES` + regra `cutscenes` em `WorldRules.ALL` (fora dos `PROFILES`, para não
   mudar a detecção de perfil), idiomas da tela de regras. Testes: JUnit `RenderCompatTest` (detecção com predicado
   injetado; a reflexão falha sem quebrar) e GameTest de lote próprio (`WorldRules.advance("cutscenes")` alterna e o
   perfil detectado não muda).
4. **F4, Chuva.** Pacote `S2CRainCloudPacket`, `ModNetwork`, `client/render/RainCloudRenderer`, `RainfallFormHandler.presence`.
   Testes: GameTest `rainfallSendsOneCloudStartPerCast` (contador de teste no `ModNetwork`) mais os 9 do `RainfallGameTests`
   sem mudança; JUnit da geometria pura (`RainCloudShape`: número de puffs e gotas limitado pela qualidade,
   determinístico pela semente).
5. **F5, Pulso (geometria).** Pacote `S2CEdgePulsePacket`, `LifeEffects.Echo` (sai o `GLOW`), `client/render/EdgePulseRenderer`,
   `PulseMath` (puro). Testes: GameTest "Eco manda o pulso só ao conjurador, até 700 pontos, sem partícula vanilla";
   JUnit do `PulseMath` (raio pelo tempo, faixa, decaimento) e da varredura de arestas com mundo falso (orçamento
   respeitado).
6. **F6, Pulso (post).** `client/post/ArcanePost`, `shaders/post/edge_pulse.json`, `shaders/program/edge_pulse.{json,vsh,fsh}`.
   Teste JUnit estático: os JSON existem, referenciam programas existentes, e os uniforms do `.json` batem com os do
   `.fsh` e com as constantes do `ArcanePost`. *Pronto:* sem erro no log do `runClient` e captura do autoteste.
7. **F7, Cutscene (servidor e esqueleto do cliente).** `execution/Cutscenes` (lista elegível a partir da família
   `original`; regra; envio só ao conjurador), `OriginalGlyphs.fx` recebe o conjurador, `S2CCutscenePacket`,
   `client/CutsceneDirector` com faixas pretas, FOV, ocultar a mão e a HUD, duração de até 2,5 s, cancelável por
   qualquer tecla de movimento ou por dano. Testes GameTest (lote próprio): original com a regra ligada manda 1 pacote
   só ao conjurador; com a regra desligada, nenhum; Corte e Domínio, nenhum; a lista elegível é igual aos glifos de
   tier 5. JUnit: interpolação dos quadros-chave.

**PENDENTE (não entra esta noite):**
- **Movimento da posição da câmera na cutscene** (órbita e recuo): `Camera.setPosition` é protegido e precisa de
  access transformer (decisão grande abaixo). Sem ele, a cutscene é só enquadramento (faixas, FOV, ângulo).
- **Modelos da Sombra e do Boneco:** dependem do plugin do Blockbench (fase 0 do revamp). Pode entrar a infraestrutura
  da sombra (pacote e renderer) se sobrar tempo, sem modelo definitivo.
- **Teste com Embeddium e Oculus reais:** exige baixar jars (dependência de dev; perguntar).
- **Véu de Vapor por post** e cinza próprio do Parar o Tempo: só depois de o `ArcanePost` ser visto em jogo.
- Sons novos (chuva contínua, pulso): sintetizados, nunca ouvidos.
- Tudo o que é visual: NÃO visto em jogo.

## F. Decisões para registrar

**Grandes (DECISIONS.md, item 24, com a alternativa descartada):**
1. **Post próprio com `PostChain` do mod**, não o slot de `GameRenderer.loadEffect`. Descartada: usar o slot único, que
   briga com o espectador e com outros mods.
2. **Oculus com shaderpack ativo desliga o post**; cada efeito cai para geometria. Descartada: tentar integrar no pack
   (sem API estável).
3. **Embeddium e Oculus só por `ModList` e reflexão**, sem jar no build. Descartada: `compileOnly` da API (é
   dependência nova).
4. **Pulso híbrido:** anel e pontos escondidos em geometria, contorno visível por post. Descartadas: só geometria (custo)
   e glow vanilla.
5. **Gatilho do pulso = glifo Eco**, sem mudar o que ele revela. Descartada: tecla nova ou pulso em Sentir e Revelar
   (seria mecânica nova).
6. **Cutscene sem mover a câmera nesta rodada** (sem access transformer). Descartada por agora: AT em `Camera`
   (pergunta aberta).
7. **Lista da cutscene pela família `original`** (7 glifos), lida do registro. Descartada: lista fixa no código.
8. **Sombra Brincalhona só visual no cliente**, sem entidade no servidor. Descartada: entidade real (muda mecânica).
9. **Boneco-objeto sem armadura humanoide visível**; a armadura continua equipada e aparece por placas e pelo letreiro.
   Descartada: manter a silhueta humanoide.

**Pequenas (PERGUNTAS.md, "Revamp visual"):**
- Regra `cutscenes` **ligada** por padrão, fora dos 3 perfis; mais a opção do cliente `cutscenes`, também ligada.
- Cutscene: até 2,5 s, sem travar a entrada; cancela com movimento ou dano; não toca em quem não conjurou nem para
  espectador.
- Pulso: cresce em cerca de 1,2 s e apaga em cerca de 1,5 s; cor do elemento do Eco (Conhecimento); orçamento de 1.500
  arestas por quadro (config provisória).
- Vapor: família `mist` nova em vez de recolorir a água.
- Chuva: riscos de chuva gerados no cliente (sem custo de rede por gota); o servidor manda só início e fim.
- Fragmento: textura própria, cobertura de 40 a 55%; o modelo `item/generated` fica.
- "Reduzir clarões" corta o post do pulso pela metade e tira o flash da cutscene.
- Em terceira pessoa, o pulso mede da câmera (erro aceito).

**Perguntas abertas ao Everton:** (a) pode usar access transformer (Forge, sem dependência) para mover a câmera na
cutscene? (b) pode baixar Embeddium e Oculus só para teste em dev? (c) o pulso deve valer também para Sentir e
Revelar? (d) estética final do boneco (poste com saco, alvo ou pilar rúnico).
