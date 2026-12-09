# Pendente de olho, ouvido ou mão humana

Tudo que o código e os testes não conseguem confirmar (atualizado em 26 nov, depois do prompt 3: formas, Mais Próximo e poda de glifos). Ordem: prioridade (o que mais arrisca a experiência primeiro).
Cada item diz como ver. Marque `[x]` quando conferir e escreva o que achou ao lado. Comandos exigem cheats.

## P0: decisões que só você pode tomar (travam trabalho)

- [ ] **Números do Corte** (`docs/DECISIONS.md` item 3, tabela em `docs/PERGUNTAS.md`): escolher A, B ou C. Parado.
- [ ] **Forma Chuva** (implementada na etapa 5, 30 nov; `docs/DECISIONS.md` item 20): confirmar o custo (×3,5 ou ×6) e dizer se a
  nuvem, as gotas e o som de goteira estão bons. Formação e fim da nuvem (arte e som próprios) ainda não existem. NÃO visto em jogo.
- [ ] **Bônus do Toque** (+25%, config `touchPowerBonus`): confirmar ou subir até 1,5.
- [ ] O que sobrou da auditoria de 25 nov sem decisão: Velocidade do Projétil (`swift`), modificadores passando do teto,
  Explosão × Explosão Destrutiva, Olhos Noturnos (ver `docs/AUDITORIA_GLIFOS.md`). Planar, Atraso, Ferido, Carinho,
  Inverter e o efeito Chuva já foram cortados em 26 nov.
- [ ] **Carga do servidor** (`docs/CARGA.md`): calcular a cratera aos poucos? Teto de raio 64 no "Sem limites"? Teto do
  diário do Restaurar?
- [ ] **Balanço** (`docs/BALANCO_AUTO.md`, `docs/PERGUNTAS.md`): Explosão rende 10 a 13x a mediana de dano por mana;
  modificadores passam do teto da bancada; Enfraquecer encarece em vez de baratear.
- [ ] **Proposta de tags de estado** (`docs/PROPOSTA_TAGS_DE_ESTADO.md`): implementar? Com ou sem reações novas?

## P1a: Hidra e Guardião (9 dez), NÃO vistos em jogo

Correção de mira, pescoços e modelo, feita sem teste visual. Só a lógica do servidor tem teste (`HydraAimGameTests`, `HydraNeckTest`).

- [ ] **Mira**: com 2 alvos, um de cada lado, a cabeça da esquerda olha o alvo da esquerda (a origem agora é o nascimento do pescoço, não o centro do corpo).
- [ ] **Cabeça ociosa x travada**: só a ociosa sobe e desce; travada no alvo fica parada; ao soltar o alvo, a cabeça volta suave (sem teleporte).
- [ ] **De cima**: fora do alcance de mordida a cabeça encara o alvo no alto e o pescoço alonga um pouco; só desce ao morder. Magia sai de cabeça erguida.
- [ ] **Pescoços sem atravessar** (estágio 14, 9 cabeças): conferir se os desvios (`clearNecks`) parecem naturais e não tremem; os dois primeiros gomos não são checados (nascem juntos).
- [ ] **Variação**: (atualizado 9 dez) cada glifo tem o seu modelo do Blockbench e variantes sorteadas pela semente (`HydraLooks.GLYPH_MODELS`); a paleta por semente só vale no modelo procedural (sem glifo).
- [ ] **Guardião** com o modelo novo (lido do JSON do export, `GeoModels.RUIN_GUARDIAN`): escala 0,75, casca de gelo nos ombros/peito/coroa, andar e golpe; a hitbox continua 0,7 x 2,1 (decisão: aumentar?). Conferir orientação esquerda/direita e a textura.
- [ ] **Patas e corpo da Hidra grande** (apoios por pata, corpo pela média): conferir em terreno irregular se o corpo não flutua, se a troca de passo parece natural (valores em `ArcaneConfig`: `hydraStepLimit`, `hydraStepTicks`, `hydraStepLift`, `hydraFootRadius`, `hydraBodyFollow`) e se a perna não se deforma com degraus grandes.

## P1b: adendo de 25 nov (Fases H a N), NÃO visto nem ouvido em jogo

**Resumo do adendo (H a N, entregue em 26 nov).** Tudo passou nos testes automáticos; nada foi visto nem ouvido em jogo.

- **Olhos:** letreiro do Boneco; rastros dos modificadores de Projétil; Nuvem de Vapor e o véu na tela; aba Descobertas;
  folha de contato da maestria (`maestria` em `run/arcane_autotest.flag`, depois `tools/dev/contact_sheet.py`);
  Guardião de Ruína (texturas de pedra e de gelo, estilhaço ao rachar).
- **Ouvidos:** os 6 WAVs de `python tools/preview_voice.py` (em `tools/out/`); as 7 amostras de `sounds/voice/`;
  o chiado da nuvem (`sounds/element/reaction_vapor_1..3.ogg`); retorno de afinidade (agudo na fraqueza, abafado na
  resistência).
- **Decisões:** tabela de afinidades (`data/arcane/affinities/`); números provisórios de H a N (`docs/PERGUNTAS.md`,
  "Números provisórios"); receita do Boneco; aparência dos corações (❤ e ½); os dois itens de `docs/DECISIONS.md`
  (de onde vem o estilo da assinatura; afinidades da Hidra, proposta em `docs/PROPOSTA_HIDRA_AFINIDADES.md`).
- **Testes instáveis:** `threewettargetsburnedraiseacloudandenterthejournal` (K) falhou 2 vezes antes de esperar a
  conjuração e passou em todas depois; `areadialtradesareafordamageinverselyandchargegrowsarea` (antigo) falhou uma vez
  na rodada da N e passou na seguinte. Se voltarem a falhar, me avise com o log.

- [ ] **Boneco de Treino (H):** pegue o "Boneco de Treino Arcano" na aba criativa (ou fardo de feno + 4 gravetos),
  coloque-o e conjure nele. O letreiro sobre a cabeça é legível de dia e de noite? Barra de 10 corações, "Último:" com
  ❤ e ½, "Média: X ❤/s", tags (Molhado, Queimando...), "Mana: N". Clique de mão vazia troca a armadura (ferro, diamante,
  netherita); agachado + clique troca o perfil; agachado + soco recolhe. `/arcane dummy report` bate com o que você viu?
- [ ] **Afinidades (I):** no Boneco, perfil "Criaturas de fogo" e magia de gelo com dano: anel de impacto maior e som
  mais agudo? Com fogo: som abafado e nenhum dano? Sem texto no chat. **Decidir** a tabela (`data/arcane/affinities/`).
- [ ] **Modificadores de Projétil (J):** Projétil + Perseguir no Boneco fora da linha: a espiral em volta do orbe mostra a
  curva? Ricochete numa parede: faísca a cada quique, som mais agudo, golpe mais fraco no relatório? Fragmentar: cacos
  visíveis e pequenos? Arco: o orbe passa por cima de um muro e cai no Boneco? Na bancada, Raio + Perseguir dá aviso dourado.
- [ ] **Nuvem de Vapor (K):** molhe três Bonecos (Eu + Molhar neles, ou chuva) e conjure Aura + Fogo. A nuvem é branca e
  cinza, grande e suave? Dentro dela, a tela fica velada (e com "reduzir clarões", só as bordas)? O chiado é agradável
  (`reaction_vapor_1..3.ogg`)? Some em ~15 s? Duas nuvens perto viram uma maior?
- [ ] **Diário de descobertas (K):** a aba "Descobertas" do Grimório cabe na tela (4 abas agora)? "???" nas que faltam,
  "X de Y reações descobertas" no alto. O aviso "Descoberta: Vapor" acima da barra é discreto o bastante?
- [ ] **Ouvir a voz da magia (L):** rode `python tools/preview_voice.py` e ouça os 6 WAVs em `tools/out/` (Faísca, Bola de
  Fogo e a mesma invertida, Gelo em área, Tempestade em ritual, uma magia longa de Vazio). As famílias soam diferentes?
  A melodia cansa se repetida? Depois, no jogo: conjure a mesma magia várias vezes (sempre a mesma melodia?) e monte uma
  magia na bancada (cada glifo soa ao entrar). Opções em Arcane > Voz da magia.
- [ ] **Folha de contato da maestria (M):** escreva `maestria` em `run/arcane_autotest.flag`, abra o jogo e depois rode
  `tools/dev/contact_sheet.py`: 18 fotos (maestria 0, 0,5 e 1 × 2 assinaturas × fogo, gelo e tempestade). A maestria
  baixa parece "mal feita" sem parecer bug? A assinatura fica discreta (o elemento domina)? **Decidir** o item 1 de
  `docs/DECISIONS.md` (de onde vem o estilo).
- [ ] **Guardião de Ruína (N):** `/arcane guardian` (op) ou uma Ruína Arcana. Ver `docs/ROTEIRO_DE_TESTES.md`, item 13.7.
  A dica (molhar, depois fogo) se descobre sozinha ou precisa de texto no mundo?
- [ ] **Decidir:** receita do Boneco (placeholder), vida de 40 HP, aparência dos corações (❤ colorido; ½ para o meio;
  "♥×N" acima de 10). Usei o caractere ❤ e não os sprites do jogo (mais simples no letreiro 3D).

## P1: pode quebrar a sessão ou a sensação central

- [ ] **Voar invisível (crash corrigido em 25 nov):** dê-se Flutuar e Invisibilidade do glifo, voe em terceira pessoa (F5)
  por 1 minuto. Antes fechava o jogo com "Pose stack not empty". Confira também se o corpo ainda inclina ao voar.
- [ ] **Barra de chefe da Hidra some na morte (25 nov, NÃO visto):** `/arcane hydra 7`, depois `/kill @e[type=arcane:hydra]`:
  a barra deve sumir na hora e a Hidra se desfazer em runas por ~5 s.
- [ ] **Desempenho do servidor:** na sessão de 24 nov o log mostrou "Can't keep up" várias vezes (uma de 28 s). Anote o que
  estava acontecendo quando o jogo engasgar (Hidra grande? cratera? covil sendo gerado?).
- [ ] **Hidra nova andando:** `/arcane hydra 6`, em sobrevivência, deixe-a perseguir você em morro. Passada natural? As
  patas pisam no chão? O corpo sobe e desce suave?
- [ ] **Luta real contra Hidra grande** (estágio 9+): poderes legíveis? Dá para fugir da devastação? Decapitação aparece?
- [ ] **Roda R com teclado real:** andar, pular e correr com a roda aberta; escolher magia com o mouse.
- [ ] **Voo estilo Frieren:** níveis de velocidade pelo Ctrl, inclinação do corpo, aviso de fim de mana.

## P2: interface que ninguém viu

- [ ] Grimório (G) enxuto: estrela de favorita, clique ativa, Enter salva nome e pasta, botões T/C/S/A, chips 1–4, ✖.
- [ ] GUI do altar (abas Ritual e Oferendas, relatório à direita).
- [ ] `/arcane rules`: tela de regras e perfis Seguro, Épico, Sem limites.
- [ ] Tooltip da prévia na bancada (avisos de combinação inútil).
- [ ] Bolso Arcano (13 espaços, 5 travados).
- [ ] Livro-guia na primeira entrada; Projetor de Glifos (holograma); análise de resíduo.

## P3: efeitos visuais

- [ ] Formas: onda, pilar, impacto, flash de conjuração; coluna roxa (gravidade + Coluna); Petrificar (modelo em pedra).
- [ ] Correntes do Selamento, títulos do Batizar, sinais de mana vazando (círculo de raio 16 completo).
- [ ] Invisibilidade: distorção turva sem armadura nem itens.
- [ ] Estágios 5 a 7 do grimório (livro some no 6; terceiro anel no 7).
- [ ] Mortes da Hidra por glifo (runas, buraco negro do Eclipse, retroceder); covil e masmorra gerados em jogo normal.
- [ ] Hidra pegando fogo fica vermelha o tempo todo (o jogo pinta quem toma dano): decidir se incomoda.

## P3b: visual novo dos elementos (Fase C, 25 nov), NÃO visto em jogo por humano

Visto só nas fotos do roteiro automático (folha de contato em `run/screenshots/contact_sheet.png`; para refazer, escreva
`elementos` em `run/arcane_autotest.flag` e abra o cliente). Confira em jogo, de dia e de noite:
- [ ] Cada um dos 16 elementos tem cara própria (terra cai em lascas, água em gotas, luz pisca, sombra gira, sangue pinga,
  tempo gira como relógio, natureza solta folhas, som solta arcos).
- [ ] Composição: magia com dois elementos (Projétil + Fogo + Congelar) mostra o corpo do 1º e o rastro e o impacto do 2º.
- [ ] Marcas no bloco atingido (chamuscado, geada, rachadura, poça, mancha, cicatriz, flores, runa) somem em ~5 s.
- [ ] Reações: vapor (Fogo em alvo molhado), estilhaço (Fogo em alvo congelado), chiado (gelo apagando fogo).
- [ ] Brilho somado (luz, tempestade, tempo, som) não ofusca: "reduzir clarões".
- [ ] Qualidade: `fxQuality` (0,25 a 2) e `fxMaxParticlesPerCast` na config do servidor mudam a quantidade.

## P4: sons

- [ ] Todos os sons são sintetizados por `tools/gen_sounds.py`. Ouça conjuração e impacto de cada elemento e diga quais
  ficaram ruins.
- [ ] **Sons novos por elemento (25 nov, NÃO ouvidos por humano):** 16 elementos × conjuração e impacto × 3 variações, e
  vapor e estilhaço. Cada um em 3 camadas (ataque, corpo, cauda); a potência deixa mais alto e mais grave. Os de terra e
  sangue saíram os mais altos (graves); diga se incomodam. Substituíram os sons do jogo base que cada elemento usava.

## P5: sensação e multijogador

- [ ] Investida, Gancho, Atravessar: distância e sensação. (Planar foi cortado; a Pena faz a queda lenta.)
- [ ] Coro com dois clientes e latência real; voo em rede.
- [ ] Medo, Sono, Chamariz e Reanimar com mobs de IA real.

## Rodada 5, etapa 2 (29 nov): grimório, descoberta e zona

- [ ] Grimório caído: aparência de entidade parada no chão, clique do dono recolhe, outro jogador não recolhe.
- [ ] Esfera do vazio (Colapso Espacial): grimório puxado ao centro; 60 s depois, vai para o ponto no vazio. Rastrear Posse e Retorno acham o grimório lá?
- [ ] Aviso de descoberta na aba Descobertas (glifo identificado).
- [ ] Zona: "Quando a zona acabar" dispara com o conjurador saindo.

## Rodada 5, etapa 3 (29 nov): cristais e fragmentos

- [ ] Fragmento de Cristal de Mana: textura provisória (cópia animada do cristal). Arte própria e aparência no chão e na moldura de item.
- [ ] Efeito do fragmento perto (×1,5) e no inventário (×2): sensação de regeneração e de poder em jogo normal.
- [ ] Contador de exposição: Fraqueza aos 5 min, envenenamento a partir de 15 min. Confirmar que a descida de 2,5 min parece justa.
- [ ] Toque de Seda: cristal colocado de novo (estado SILK) perde uma zona. Ver se o teto de 16× aparece no HUD de mana.
- [ ] Sons e partículas do envenenamento de fragmento (reaproveitam os do cristal).

## Rodada 6, etapa 6: portão da Hidra e onda do Guardião

- [ ] Onda do Guardião de Ruína (choque roxo, visual de cada covil): NÃO visto em jogo. Conferir se o visual lê bem e se o raio de 32 blocos parece justo.
- [ ] Texto "O arcano do mundo foi desbalanceado" no chat para quem está no raio: confirmar o tom e a cor.
- [ ] Aviso da Hidra fechada (brilho e som de cristal, linha na barra de ação): ver se a mensagem é clara sem ser pesada.
- [ ] Selos abertos: quebrar com picareta leva o tempo de antes e a mineração não avança enquanto o portão estiver fechado.

## Restaurar híbrido (etapa 7, 30 nov 2026): NÃO visto em jogo
- [ ] Crater grande (raio 16) em terreno que o jogador nunca visitou: volta inteira depois da janela de 120 s? A primeira destruição num chunk novo pode cair no diário (o terreno original carrega em outra thread).
- [ ] Custo de lag da primeira geração de chunk no nível reserva (não medido em servidor com jogadores).
- [ ] Ruínas e covis do mod (colocados por código) destruídos por magia: voltam, ou só via diário? Hoje contam como construção de jogador.

## Correções do teste de 30 nov, sessão 1 (4 dez): NÃO visto em jogo

- [ ] **Dispel num desenho de bloco:** Toque + Dissipar numa armadilha com Persistência. O desenho fica cinza e não dispara por 60 s, depois volta. Sem Persistência, some.
- [ ] **Condutor:** Toque + Condutor numa pedra (ou Eu + Condutor), depois Trovão a até 24 blocos: o raio cai na pedra (ou em você). Dissipar tira o Condutor.
- [ ] **Carinho:** corações sobre o animal, sem cura.
- [ ] **Grimório caído:** morra no ar ou largue o grimório. Ele cai fechado e deitado no chão e fica ali, a qualquer distância do dono. Clique para recolher. Outro jogador também recolhe, mas o livro continua sendo seu.
- [ ] **Bancada:** depois de gravar uma magia, nenhuma sombra solta sobre a bancada.
- [ ] **Restaurar:** cratera grande (raio 16) longe de onde você já usou o Restaurar, e depois Restaurar no centro (raio 16): ela volta inteira em poucos segundos.

## Revamp visual (8 dez 2026)

- [ ] **Fragmento de cristal (F1):** NÃO visto em jogo. A textura de item agora é uma lasca com fundo transparente (cerca de 44% de cobertura), não o quadrado do bloco. Confira no inventário e na mão.
- [ ] **Nuvem de Vapor (F2):** NÃO visto em jogo. Provoque a nuvem (3 molhados queimados ou Chuva + Fogo): deve ser branca e cinza, grande e suave, sem forma de gota, crescendo e girando devagar, e some sem estourar. Números provisórios em `ElementFxParticle` (`MIST_*`) e `Fx` (`VAPOR_*`).
- [ ] **Base de compatibilidade e opções (F3):** NÃO visto em jogo. Em /arcane rules, o botão "Cutscenes dos originais" aparece (coluna da direita, abaixo de "Item único quebra o teto") e alterna sem mudar o perfil. Em Opções do Arcane, a nova linha de três botões pequenos (Pós, Pulso, Cutscenes) cabe na tela, os rótulos não são cortados e as dicas aparecem. Ainda sem efeito: as três opções só ligam funções das próximas fases. O log do cliente deve trazer "Arcane render compat: Embeddium/Rubidium=..., Oculus=...". Embeddium e Oculus reais NÃO testados (sem jars de dev).
- [ ] **Chuva (F4):** NÃO visto em jogo. Conjure Chuva (sem teto, depois dentro de casa): em cerca de 1 s uma nuvem cinza (tingida pelo elemento) se forma a 8 blocos, com raio 5 e um disco escuro na base; riscos de chuva caem contínuos dentro do raio até o chão (ou o teto, dentro de casa), com respingos leves no chão; nada de anel nem partículas piscando a cada segundo. Ao fim dos 6 s a chuva enfraquece e a nuvem se dissolve (a névoa some devagar). Confira tamanho dos puffs, densidade e brilho dos riscos, e o desempenho com 3 chuvas ao mesmo tempo. Som da chuva contínua NÃO existe ainda (só o `rainfall_drop` por pulso, como antes). Constantes em `RainCloudShape`.
- [ ] **Pulso de bordas do Eco (F5, geometria):** NÃO visto em jogo. Conjure `Eco` numa caverna: um anel claro (cor do elemento) cresce do peito até o raio em cerca de 1,2 s, com um disco fino atrás dele, e some em cerca de 1,5 s; as arestas e os cantos das paredes que o servidor revelou acendem quando o anel passa, **são vistos através da parede** (sem teste de profundidade) e apagam em cerca de 2 s. Nenhuma partícula `GLOW`. Confira: se o anel e as arestas ficam legíveis (largura, brilho, cantos mais claros que o meio), se 1.500 arestas por quadro bastam numa caverna cheia (raio 32) e o desempenho, se "reduzir clarões" enfraquece de verdade, e a opção `edgePulse` desligando tudo. Em terceira pessoa o anel sai do peito do personagem. Sem som novo (só o chime de sempre). O contorno por post (Sobel, só vale com a F6) e o fallback do cliente para as faces à vista NÃO existem ainda. Números em `PulseMath` e `EdgePulseRenderer`.
- [ ] **Pulso de bordas, contorno por post (F6):** NÃO visto em jogo, e **o GLSL nunca foi compilado**: `edge_pulse.fsh` só foi conferido por leitura e pelo JUnit estático (`ArcanePostAssetsTest`: arquivos, uniforms e constantes batem). A compilação do shader só é confirmada no `runClient`: abra o jogo, conjure Eco e procure no `latest.log` do cliente por "Arcane post: cadeia do pulso de bordas carregada (2 passes)" (bom) ou "a cadeia do pulso de bordas nao carregou" / erro de shader (ruim; o pulso segue só pela geometria). Confira: o contorno de blocos e criaturas aparece só em volta do anel (faixa) e no rastro atrás dele, some junto com o anel, bate com o anel da geometria (mesmo raio, mesma largura), não deixa a tela preta nem trava o quadro nem o HUD/mão (o post roda em `AFTER_LEVEL`, antes da mão), "reduzir clarões" corta pela metade, opção `postEffects` desligada tira só o contorno (o anel e as arestas continuam), e com um shaderpack do Oculus o post não roda. Em terceira pessoa o contorno deve acompanhar o anel (sai do personagem). Se o contorno acender chão inclinado demais, ajuste `EDGE_LO` (ver `docs/PERGUNTAS.md`). Embeddium e Oculus reais NÃO testados.
- [ ] **Cutscene dos originais (F7):** NÃO visto em jogo. Lista exata (lida do registro pela família `original`, 7 glifos): Parar o Tempo (`arcane:time_stop`), Retroceder (`arcane:rewind`), Colapso Espacial (`arcane:space_collapse`), Aniquilação (`arcane:annihilate`), Eclipse (`arcane:eclipse`), Gênese (`arcane:genesis`), Inversão da Gravidade (`arcane:gravity_inversion`). Black Flash (não existe), Domínio, Corte e Hidra NÃO têm cutscene. Conjure um deles em criativo com os glifos dados (`/arcane` ou o grimório): por até 2,5 s aparecem faixas pretas em cima e embaixo (12% da tela cada), o campo de visão fecha um pouco e abre no desfecho, a mão e toda a HUD somem, e há um clarão branco-violeta curto na entrada. Confira: se as faixas entram e saem suave, se o FOV não enjoa, se a HUD volta inteira ao fim (mana, barra de feitiços, hotbar), se mexer (apertar W/A/S/D, pulo, agachar, correr de novo) cancela na hora e volta tudo ao normal, se tomar dano cancela, se abrir inventário cancela, se com a opção `cutscenes` (Opções do Arcane) desligada nada aparece, se com a regra `cutscenes` desligada em /arcane rules nada aparece (o servidor nem manda), se "reduzir clarões" tira o clarão e deixa o resto, e se outro jogador por perto NÃO vê nada. **A câmera não se move** (sem access transformer, pergunta aberta (a) em `docs/PERGUNTAS.md`): é só enquadramento, a mesma trilha para os 7. Números em `CutsceneTrack`; sem som novo.

## Pendências do revamp (8 dez, fim da rodada)
- [ ] Sombra brincalhona: modelo do Blockbench, textura, renderer e pacote feitos, **NÃO vistos em jogo** (ver a seção abaixo). Boneco de treino: poste feito (ver a seção "Boneco de Treino como poste", NÃO visto em jogo).
- [ ] Plugin do Blockbench: não feito nesta rodada.
- [ ] GLSL de `edge_pulse`: só conferido por leitura; confirmar no `runClient` (log do cliente).

## Sombra Brincalhona (9 dez)
- [ ] **Sombra Brincalhona (modelo do Blockbench, só cliente):** NÃO visto em jogo. Conjure `self` + `playful_shadow` (padrão 600 ticks): um bichinho de sombra (corpo redondo, duas orelhas desiguais, pés e cauda curta) sobe do chão em cerca de 0,4 s, orbita os pés do alvo pulando (achata ao pousar), balança orelhas e cauda, pisca os olhos (emissivos) e olha para o alvo de vez em quando; nos últimos 0,5 s achata e afunda. Cor pelo elemento (Sombra, bem escura; teste com outro elemento antes do glifo). Confira: o modelo aparece **de pé e de frente para o lado certo** (o sinal do espelho de X e o `scale(-1,-1,1)` foram só conferidos por conta, não vistos), a escala (1,2) e a altura do pulo (0,35), a textura (topo claro, contorno), se os olhos brilham no escuro, se o conjurador vê a própria sombra em primeira e terceira pessoa, se outro jogador por perto a vê, e se recast com duração igual não reinicia (só renova com 20 ticks a mais). Veja também no `latest.log` do cliente se NÃO há "Failed to load model arcane:entity/playful_shadow" (se houver, mover o JSON para `assets/arcane/geo/`). Números em `ShadowMotion` e `PlayfulShadowRenderer`.

## Boneco de Treino como poste (9 dez)
- [ ] **Boneco de Treino (poste do Blockbench, só cliente):** NÃO visto em jogo. Coloque um Boneco de Treino: deve parecer um **objeto** (base cruzada, poste de madeira com veio, barra transversal e cabeça redonda de lona com costura), não um jogador nem um zumbi. Clique com a mão vazia para trocar a armadura: nível 0 sem placa; ferro mostra a placa do peito (cinza-claro); diamante soma as duas placas dos ombros (turquesa); netherita soma a placa do elmo (cinza-roxo escuro). Confira: o modelo está **de pé e de frente para o lado certo** (sinal do espelho de X só conferido por conta), a altura (cabe na hitbox e no letreiro, que continua acima da cabeça), as cores das placas (provisórias, `TrainingPlates.TINT`), se as placas somem de verdade ao voltar ao nível 0 (quatro cliques), se há briga de profundidade (cintilação) nas pontas da barra com as placas dos ombros, o balanço de 8 graus ao apanhar, a sombra no chão, e que o letreiro (corações, último golpe, média, tags, mana, armadura e perfil) aparece igual. Veja o `latest.log` do cliente por "Failed to load model arcane:entity/training_post". Responda à pergunta (d) em `docs/PERGUNTAS.md`: poste, alvo ou pilar rúnico? Números em `TrainingPlates` e `ArcaneDummyRenderer`.

## Modelos do Blockbench integrados (9 dez 2026): NÃO visto em jogo
Lista do que olhar, com comandos e blocos: `docs/LISTA_CONFERENCIA_MODELOS.md`. Importação: `python tools/import_blockbench.py` (copia de `tools/blockbench/models`, que não foi alterada).
- **Lacuna: desenho dos traços aleatórios das Hidras.** `tools/blockbench/HIDRA_ALEATORIZACAO.md` descreve a função `variant(glyph, seed)` do `hydra3.py`, que **não está na pasta**. No lugar, a semente sorteia entre o modelo base e as variantes `ex` de cada glifo (`HydraLooks.GLYPH_MODELS`). Sem o `hydra3.py` não há como gerar traços por semente em tempo de execução.
- **Lacuna: pescoços.** Cada modelo tem de 3 a 5 pescoços fixos; o jogo tem de 1 a 9 cabeças por estágio. Cabeças além dos pescoços do modelo não aparecem, e o servidor continua a contar todas (o dano e o alvo seguem a lógica de sempre).
- **Lacuna: `hydra_ex_colapso`** não existe no export (Colapso Espacial só tem o modelo base).
- **Hidra de glifo sem as patas procedurais e sem a paleta por semente**: elas só valem no modelo procedural (variante -1). Os modelos novos têm as patas desenhadas e uma textura por glifo.
- **Rastejador de Pedra** (`StoneCrawlerEntity`, `/arcane crawler`): guardião novo aprovado, comportamento mínimo (persegue e morde). Não nasce sozinho nas ruínas. O clipe `burrow` não é usado por nenhuma regra; os números estão em `StoneCrawlers` (provisórios).
- **Sentinela de Cristal:** modelo e animações importados e camada registrada, mas não há entidade (não foi pedida; ver `PERGUNTAS.md`).
- **Lobo e Golem:** os 3 níveis de invocação usam a mesma textura (o export só tem uma). `skill_howl` e `skill_slam` não tocam ainda.
- **Barreira Arcana:** sem export do Blockbench, continua com o cubo antigo.
- **Cristal de Mana e Selo da Hidra** perderam a textura animada (`.mcmeta` antigo fica sem uso); os modelos novos são estáticos.
- `tools/gen_geo_model.py` e o `RuinGuardianGeo.java` gerado saíram (o carregador lê o JSON). `tools/gen_summon_models.py` ficou sem efeito (os modelos procedurais do lobo e do golem saíram).

## Hidra dos modelos do Blockbench: rugido e caminhada (9 dez): NÃO visto em jogo
- [ ] **Rugido** (`/summon arcane:hydra ~ ~ ~ {HydraVariant:0,HydraStage:7}` e provoque o rugido, ou deixe-a acordar): os pescoços **sobem** de forma contínua (cerca de 0,5 s), cabeças erguidas, boca aberta; ao fim descem suave, sem teleporte.
- [ ] **Pose parada e atacando:** pescoço em curva para cima (não pendurado); a mordida mostra o `attack` sobre o idle sem pular.
- [ ] **Caminhada:** a Hidra anda com passo em diagonal das 4 patas, joelhos dobram no ar, corpo balança; os pés **não patinam** muito (se patinarem, ajuste `hydraWalkStride`); de perto e de longe, em estágios baixos e altos.
- [ ] **Se aparecer espelhado ou torto** (esquerda e direita, ou algum pescoço virando para fora): me diga qual modelo; a convenção de sinal é o suspeito (`BedrockGeo`).
- Números: `ArcaneConfig` (`hydraWalkSwing`, `hydraWalkLift`, `hydraWalkStride`, `hydraRoarLift`, `hydraPoseRate`) e `HydraGait` (corpo, cauda, boca).
