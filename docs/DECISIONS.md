# Decisões que esperam o Everton

Pedido de 25 nov: "decide little things and for big ones, leave at a decisions.md". Grande = mudar mecânica ou balanço
já aprovado, estética marcante, cortar ou fundir glifo, ou algo difícil de desfazer. Cada item traz a pergunta, as
opções, a minha recomendação e o que ficou parado esperando. As decisões pequenas ficam em `docs/PERGUNTAS.md`.

## 1. Assinatura da magia sem o sistema de estilo aprovado (Fase M)

**Pergunta.** O adendo pede que a assinatura venha do "estilo único" do jogador (`docs/ESTILO_UNICO_DESENHO.md`). Esse
sistema é só um desenho: as perguntas dele (afinidade por uso ou por escolha, decai ou não, bônus) não foram
respondidas. De onde a assinatura tira o estilo enquanto isso?

**Opções.**
- (a) Uma contagem só cosmética de quantas vezes o jogador conjura cada elemento; o estilo é o par dos dois mais
  usados. Nenhum bônus. Quando o sistema de estilo for aprovado, a assinatura passa a ler dele.
- (b) Só o UUID do jogador: assinatura fixa, sem relação com o que ele conjura.
- (c) Esperar a aprovação do sistema de estilo e não ter assinatura até lá.

**Recomendação:** (a). Já está assim (`StyleTally`, nos dados que sobrevivem à morte). É fácil de trocar: a assinatura
só lê `StyleTally.top`.

**Parado esperando:** nada. Se a resposta for (b) ou (c), é uma troca de poucas linhas.

## 2. Hidra com afinidades (Fase N)

**Pergunta.** A Hidra deve ganhar afinidades e reações? A proposta está em `docs/PROPOSTA_HIDRA_AFINIDADES.md`
(afinidade por cabeça, ou por fase).

**Opções.** Ver a proposta. Resumo: (a) nada muda; (b) afinidade fixa por estágio; (c) afinidade por cabeça viva.

**Recomendação:** (c), só depois de jogar contra o Guardião de Ruína e ver se o quebra-cabeça de elemento funciona
para jogadores de verdade.

**Parado esperando:** qualquer mudança na Hidra (`HydraEntity` não foi tocada, além de passar o selo e a fraqueza pelo
`PhaseGate` sem mudar o comportamento).

## 3. Números do Corte (prompt 3, B4)

**Pergunta.** O Corte passa a ser dano caro, de alvo único e com bônus pela armadura do alvo. Com que números?

**Opções.** Tabela completa em `docs/PERGUNTAS.md`, "Corte: proposta de números". Resumo: (A) dano padrão 6, +4% por
ponto de armadura do alvo, custo 4; (B) dano 3, +5% por ponto, custo 3; (C) dano 6, ignora metade da armadura, custo 4.

**Recomendação:** (A). Pior que o Dano contra alvo nu (1,5 contra 2 HP por mana), melhor contra netherite (0,77
contra 0,47). E ligar o "alvo único" junto com os números.

**Parado esperando:** os números e o alvo único do Corte. Nada mudou no código do Corte (ele já não tem raio, então a
Área não age nele, e não está na lista do Cadeia).

## 4. Forma Chuva (prompt 3, B5)

**Pergunta.** O desenho da forma Chuva está bom para implementar?

**Opções.** O desenho está em `docs/PROPOSTA_FORMA_CHUVA.md` (entrega, "sem teto", tick, Zona e Segurar, custo,
ritual, reações, exemplos e presença). Os pontos com escolha: teto parcial (cada criatura sozinha pelo centro do topo,
ou por qualquer canto) e Chuva dentro de casa (a nuvem desce até o teto, ou falha).

**Recomendação:** o desenho como está; teto pelo centro do topo; dentro de casa a nuvem desce.

**Parado esperando:** a forma inteira (glifo `rainfall`, handler, sons, testes). O efeito Chuva já saiu (vira Molhar
nas magias salvas). A Nuvem de Vapor continua com os outros dois gatilhos; o de "Chuva + Fogo" já aponta para
`rainfall` e volta a valer quando a forma existir.

## 5. Dissipar e desenhos de criatura/objeto (rodada 5, etapa 1): regra aplicada, confirmar tempo

**Pergunta.** Qual é a duração do desarme de um desenho com Persistência pelo Dissipar?

**Aplicado.** 60 s (`dispelDisarmSeconds`), provisório. Desenhos sem Persistência são destruídos. Escrituras no mundo não são afetadas.

**Opções.** 30 s, 60 s (atual), 5 min, ou "até o dono refazer o desenho".

**Recomendação.** Manter 60 s e medir no Boneco de Treino.

**Parado esperando.** Nada: o valor está em config.

## 6. Lendário com raio menor que 16 (rodada 5, etapa 1)

**Aplicado.** Oferta acima de 300% sem círculo de raio 16 não vira lendário (o ritual segue normal, sem aviso).

**Pergunta.** Deve aparecer uma mensagem ("círculo pequeno: falta raio 16 para o lendário")?

**Recomendação.** Sim, na prévia do altar. Não implementado.

## 7. Hidra engole grimório caído (rodada 5, etapa 2)

**Pergunta.** A regra "grimório com dono não pode ser destruído" vale também para a Hidra? Hoje ela engole o grimório caído perto dela e devolve quando morre.

**Opções.** (a) manter: engolir é guardar, não destruir (o grimório volta inteiro quando a Hidra morre); (b) a Hidra não engole grimório com dono (mudança de comportamento dela); (c) engolir conta como destruição e a Hidra morta não devolve.

**Recomendação:** (a), porque o pedido de não mudar a Hidra vale e o grimório volta. Ficou (a) no código.

**Parado esperando:** a resposta de Everton. Se for (b) ou (c), é uma troca pequena em `HydraEntity.devourNearby`.

## 8. Vazio que destrói o grimório com dono (rodada 5, etapa 2)

**Aplicado.** A esfera do vazio é o Colapso Espacial (única esfera de vazio). Janela de 60 s, depois o grimório vai para o ponto marcado no vazio. Não existe "Buraco Negro" no jogo.

**Pergunta.** Confirmar que o Colapso Espacial é a esfera certa, ou criar um efeito de vazio próprio. A recuperação por Rastrear Posse/Retorno no ponto do vazio não foi testada em jogo.

## 9. Cristais: limiares do contador e efeito sobre a área (rodada 5, etapa 3)

**Pergunta.** A QA diz "leva 10 min para chegar ao efeito pleno" e, logo depois, põe Fraqueza aos 5 min e envenenamento de zona 1 aos 15 min. Dez minutos e quinze não cabem juntos num único "pleno". Qual leitura vale?

**Opções.**
- (a) Limiares literais (5 min Fraqueza, 15 min zona 1, +1 zona a cada 10 min) e 10 min só como referência de subida. **Aplicado.**
- (b) Um "efeito pleno" aos 10 min, com os limiares recalculados para caber nele (ex.: Fraqueza aos 2,5 min, zona 1 aos 5 min).

**Recomendação.** (a): é o que a QA escreveu nos limiares, e a descida de 2,5 min para zero vale para os dois.

**Parado esperando.** A confirmação de Everton. Se for (b), é troca em `ArcaneConfig` (`crystalExposureWeaknessSeconds`, `crystalExposurePoisonSeconds`), sem mudar código.

**9b. Poder do fragmento e área.** O bônus de poder (×2 e ×1,5) entra em `potencyMultiplier`, que também cresce a área (com teto de 32). Opções: (a) manter, como a QA pede ("poder ×1,5"), com a área crescendo junto **aplicado**; (b) o poder do fragmento afeta só o dano e o efeito, nunca a área. Recomendação: (a), mas com atenção no teste de carga de cratera se alguém carregar fragmentos na área de um ritual.

## 10. Conhecimento e maestria ficam no jogador, não no grimório
**Decidido.**
- Nível de conhecimento de cada glifo, maestria e reserva de mana por experiência ficam **no jogador** (dados que sobrevivem à morte, como `StyleTally`).
- O grimório guarda só magias, páginas e notas.
- Perder o grimório é só retrabalho e perda de fórmulas que o jogador talvez não saiba refazer. Nunca apaga conhecimento, maestria nem o pool de mana.
- Estudar o grimório de outro copia só fórmulas e dá "suspeita". Ninguém rouba maestria.

**Consequências no código (a fazer):** mover o mapa de conhecimento de `GrimoireState` para o jogador; `ManaBonuses` passa a ler do jogador; `GrimoireTransfer.restore` deixa de mesclar conhecimento.

**Base verificada (commit `941751e`):** `GlyphKnowledge` tem `UNKNOWN, SUSPECTED, PARTIAL, IDENTIFIED, MASTERED`. `MASTERED` hoje vem de `AnalysisService` (analisar resíduo) e das Hidras (`HydraLairs`), sem efeito mecânico. `ManaBonuses` dá +1,5 de mana por glifo `PARTIAL` ou melhor, lendo do grimório. A maestria (Fase M) é só aparência.

---

## 11. Cinco níveis de conhecimento e o que cada um dá
**Decidido** (a estrutura). **Aberto** (os números de mana).

Níveis: **Desconhecido, Suspeito, Aprendiz (`PARTIAL`), Dominado (`IDENTIFIED`), Mestre (`MASTERED`)**.

- **Precisão:** baixíssima em Desconhecido, sobe até 100% em Dominado. "Imprecisão" significa menos poder nos parâmetros (magia menos configurável). Glifos Desconhecido e Suspeito podem ser usados com grimório roubado ou pergaminho, só que imprecisos.
- **Mestre** dá bônus de poder e de mana.
  - **Proposta:** o bônus de poder vale só para os glifos Mestres **daquela magia**, não global, para não empilhar com a mana e o custo.
- **Mana por glifo:** hoje 1,5. **Aberto (confirmar):** Aprendiz 2, Dominado 3, Mestre 5. Com todos os 205 em Mestre seriam cerca de 1.025 de mana além da base de 100.
- **Reserva por experiência:** cresce com o uso, até um teto de 1.200 a 1.500 de mana máxima. Um mago real, Mestre em 30 a 60 glifos, fica entre 500 e 800.

---

## 12. Como se chega a Dominado e a Mestre
**Dominado — Decidido** (por estudo): testar, descobrir as reações e explorar os parâmetros.
- **Proposta:** uma lista de estudo por glifo (extremos de parâmetro, combinações, alvos diferentes, reações quando houver). Há só cerca de 8 regras de reação e 1 reação em massa, então "descobrir todas as reações" não basta para a maioria dos glifos.

**Mestre — Decidido o princípio:** só por uso em campo ou treino, com algoritmo que não vire "spamma e ganha".

**Proposta de algoritmo (aprovar ou ajustar):**
1. Só pontua se o efeito aconteceu de verdade (dano, cura ou alvo realmente afetado).
2. Pontos por **novidade de contexto**: tipo de alvo, faixa de distância, bioma ou dimensão, dia ou noite, clima, glifos que vieram junto. Com saturação: repetir o mesmo cenário rende quase nada.
3. A mesma criatura conta uma vez por janela de tempo.
4. O Boneco de Treino vale, mas pouco e com teto (distância fixa).
5. **Portões de amplitude** além dos pontos: pelo menos 3 tipos de alvo, 3 faixas de distância, 2 contextos e 2 magias diferentes.
6. Os pontos do dia só são consolidados ao dormir, com limite diário. A reserva de mana também sobe por dia de sono.
7. Dica qualitativa no Diário, sem barra ("usou em muitos alvos, nunca à distância").

**Decidido:** os originais das Hidras entram como **Dominado**; o Mestre vem pelo uso.

---

## 13. Afinidade: todos a 100, os dois mais usados custam menos
**Decidido.** Todo elemento vai a 100%. Os dois elementos de maior afinidade têm **custo de mana menor** (não ficam mais fortes). A sinergia entre os dois é mais forte. Continuam valendo: afinidade nunca cai; sem penalidade entre opostos (rejeitada); 120 pares de sinergia escritos à mão; só a aparência e o efeito mudam, sem avisos.

**Proposta:**
- Se todo elemento chega a 100, "os dois mais altos" empata. Ranquear pela **contagem sem teto** que já existe (`StyleTally`); os valores de 0 a 100 servem só para o desconto.
- Em magia com mais de um elemento, o desconto vale pelo **elemento dominante** da magia (`SpellElement.of`).
- **Atenção técnica:** as interações ainda usam o mapa antigo de 23 efeitos; os 16 elementos vêm de `effects.json`. Os dois mapas precisam ser unificados antes do desconto.

O fragmento de cristal (×2 no inventário, 20% de chance, contador que sobe devagar e desce 4× mais rápido) continua sendo a única forma de levar um pouco do poder para fora, com exposição.

---

## 14. Penalidade de morte com grimório perdido
**Proposta (confirmar).**
- A penalidade é um **percentual da mana máxima** (proporcional ao que o mago tem).
- Morrer de novo sem o grimório **não reinicia** o prazo de 3 dias. O provisório que cair some.
- Casos de borda do reaparecimento:
  - **End** fora das ilhas: volta para a ilha principal ou para o último ponto seguro.
  - **Nether:** acima do chão e abaixo do teto.
  - Se o chunk não estiver carregado: carrega antes de mover.

---

## 15. Explosão: custo e dano pelo raio
**Decidido (direção):** "meio a meio": o custo da Explosão **sobe com o raio** e o dano **cai**. Hoje ela rende de 10 a 13 vezes a mediana de dano por mana (`docs/BALANCO_AUTO.md`).

**Proposta (números, a medir):**
- Custo: base × (raio ÷ 3)². Crescimento com a área, não linear.
- Dano por raio: dano base ÷ (raio ÷ 3)^0,5.
- **Critério de aceite:** rodar a simulação de balanço (`BalanceSimulationGameTests`, com `arcane_balance.flag`) e checar que a eficiência mediana da Explosão fica até 2× a mediana geral.
- **Aberto:** confirmar a fórmula e o critério.

---

## 16. Aliases: ids antigos que mudam
**Decidido** (princípio: nenhum grimório ou inscrição salva pode quebrar).

| Id antigo | Vira | Situação |
|---|---|---|
| `glide` (Planar) | `feather` (Pena) | feito |
| `delay` (Atraso) | `after_seconds` | feito |
| `wounded` (Ferido) | removido (`DROPPED`) | feito |
| `invert` (Inverter) | removido (`DROPPED`) | feito |
| `rain` (efeito Chuva) | `wet` (Molhar), sem `radius` | feito |
| `mode` 1 de Eletrificar | Condutor (glifo novo) | feito na etapa 1 (confirmar se há alias no mapa) |
| `pet` (Carinho) | mantido como glifo próprio | Carinho voltou a ser glifo próprio (etapa 1): **o alias `pet → heal` deve ser removido** |
| Enfraquecer / glifo de raio | glifo novo de raio | **Aberto:** o id do glifo de raio ainda não existe |
| forma Chuva | `rainfall` | a aplicar quando a forma existir |

**Ação:** conferir o mapa `GlyphAliases.APPROVED` contra esta tabela e incluir um teste de migração para cada linha.

---

## Pendências desta lista (para responder)
- **11:** confirmar mana por nível (2, 3, 5).
- **12:** confirmar o algoritmo de Mestre (passos 1 a 7) e a lista de estudo do Dominado.
- **13:** confirmar o desconto só pelo elemento dominante e a regra de "dois mais altos" com teto 100.
- **14:** confirmar a penalidade em percentual e as regras de reaparecimento.
- **15:** confirmar a fórmula de custo e dano da Explosão.
- **16:** confirmar o id do glifo de raio (Enfraquecer).

---

## 17. Reanimar Jogador: glifo novo, uma vez por morte (rodada 5, etapa 4)
**Aplicado** (QA, item 6: "traz um jogador de volta uma vez, custando metade da vida restante do conjurador, exige uma Potência").
- Glifo novo `revive` ("Reanimar Jogador"). O `reanimate` (Reanimar Aliado, só criaturas) continua como estava.
- Alvo: a morte de um jogador que ainda não renasceu (ele fica na tela de morte), até 120 s depois, a até 16 blocos do conjurador, no mesmo mundo. Área aumenta o raio.
- Uma vez por morte. O jogador volta no ponto da morte com metade da vida máxima. O conjurador perde metade da vida restante, paga só quando acha um jogador.
- Sem Potência na magia, nada acontece (a mana é gasta, como nos outros casos de falha depois da conjuração).

**Pergunta (respondida por mim, sem Everton).** "Uma vez" pode ser uma vez por morte ou uma vez por jogador na vida toda. Onde ele volta: no ponto da morte ou no spawn? Sem Potência, a magia deve falhar sem gastar mana, como o Raio no vazio?

**Opções.** (a) uma vez por morte, e volta no ponto da morte (aplicado); (b) uma vez por jogador na vida toda, persistida no mundo; (c) volta no spawn. Sem Potência: (i) gasta a mana (aplicado), ou (ii) falha sem gastar mana.

**Recomendação.** (a) por morte e no ponto da morte: a janela de 120 s é curta e o registro não é persistido. Para a Potência, (ii), porque é o que os outros glifos que exigem alvo fazem; fica para depois.

**Parado esperando.** Nada bloqueia. Números provisórios em config (`reviveWindowSeconds` = 120, `reviveHealthShare` = 0,5) e no glifo (raio 16). O registro de mortes (`PlayerDeaths`) não sobrevive a reinício do servidor: a janela é curta. Não testado em jogo com a tela de morte de verdade; os testes simulam a morte e o renascer.

## 18. Corte: alvo único e escala com armadura e vida (rodada 5, etapa 4)
**Aplicado** (QA, item 7, opção B aprovada por Everton: dano 3, +5% por ponto de armadura, custo 3, alvo único, sem área e sem cadeia, dano escala com a vida restante do alvo).
- Custo 3. Alvo único: se a magia pega várias criaturas (Aura, por exemplo), o Corte acerta só a primeira da lista; em blocos, só o primeiro.
- Dano final = 3 × (1 + 0,05 × armadura do alvo) × parcela da vida restante, com piso de 25 % (`cutHealthFloor`).

**Pergunta (respondida por mim).** "Escala com a vida restante" pode ser: (a) proporcional, quem tem mais vida leva mais dano; (b) execução, quem tem menos vida leva mais dano.

**Opções.** (a) proporcional com piso (aplicado); (b) execução; (c) escala fixa, sem vida.

**Recomendação.** (a): é a leitura mais literal de "escala com a vida restante", e o piso impede que o Corte zere contra alvo quase morto. Números em `cutArmorBonusPerPoint` (0,05) e `cutHealthFloor` (0,25), provisórios.

**Parado esperando.** Confirmar (a). Se for (b), a troca é a fórmula em `CutEffectHandler.scaledDamage`, sem mudar o resto. Entre vários alvos, a "primeira" é a ordem da lista de alvos do motor, não a mais perto: se Everton quiser a mais perto, é uma linha.

## 19. Custo pelo valor final dos modificadores (rodada 5, item 11)
**Aprovado por Everton** (QA, item 11: "custo pelo valor final dos modificadores, como já é com a área").
- O custo de cada efeito é calculado pelos parâmetros depois de Potência, Duração, Sobrecarga e os outros modificadores que mudam parâmetros, e não pelo valor escrito.
- O Alcance da forma (Alcance, e o alcance de Toque) é cobrado como a Área: só sobe, com a mesma curva (alcance ×1,5 custa ×1,66; teto ×12). Formas de área (Aura, Onda, Pilar, Barreira) continuam pagando pelo raio.
- A Potência segue cobrando ×1,5 por glifo afetado (QA, rodada 3, item 6), e agora o efeito que ela aumenta também custa mais.

**Consequência.** Magias já salvas com Potência, Duração, Sobrecarga ou Alcance passam a custar mais. Nenhuma migração foi feita: a magia continua válida, só custa mais mana. Testes: `ReviveCutCostGameTests` (custo do Corte, da Potência e do Alcance) e o `CutDamageTest`.

**Pergunta.** Nenhuma: é a decisão aprovada. Só a forma exata da curva do Alcance ficou por minha conta (a mesma da Área).

**Parado esperando.** Nada. Se Everton quiser outra curva para o Alcance, a troca é `SpellLimits.rangeCostFactor`.

## 20. Forma Chuva (rodada 5, etapa 5)
**Aplicado** (QA item 8, desenho em `PROPOSTA_FORMA_CHUVA.md` aprovado por Everton: raio 5, 6 s, 1 pulso por segundo, teto pelo centro do topo, dentro de casa a nuvem desce até o teto). Glifo `rainfall` (forma, custo 3, tier 3, família tempestade), `RainfallFormHandler`.

Decisões que tomei sem Everton (escolha conservadora, cada uma pode ser trocada numa linha):

- **Custo (grande).** O desenho manda usar "o mesmo multiplicador de zona" (`SpellLimits.zoneMultiplier`), mas o exemplo dele (Chuva 3 + Fogo 2 × 6 pulsos = 15) usa ×6, e a regra existente dá ×3,5 para 6 s de 1 s. Apliquei a regra existente: Chuva + Fogo custa 3 + 2 × 3,5 = 10, perto de Aura + Zona de 6 s com Fogo (que é a comparação que o próprio desenho faz). **Alternativa mais cara:** ×6 (15). **Recomendação:** manter ×3,5. Parado: confirmar.
- **Zona não acelera a chuva (grande).** A Zona troca só a duração ("Chuva + Zona: os segundos da Zona substituem os da Chuva"). Se a Zona pedir intervalo menor que 1 s, o intervalo volta a 1 s, antes do cálculo de custo (`InscriptionCompiler`). Isso segue "continua 1 pulso por segundo" do desenho.
- **Molhado.** Cada gota molha quem está sem teto por `rainfallWetTicks` (100 ticks = 5 s, renovado a cada pulso). Com Fogo na magia, não molha (o desenho: a gota viraria vapor e o Fogo nunca pegaria).
- **Chão.** Sem Fogo, a chuva apaga fogo e rega terra sem teto, até `rainfallBlocksPerPulse` (24) blocos por pulso, respeitando `worldAlteringSpells` e as proteções. "Regar plantações" ficou só na umidade da terra; o crescimento das plantas não muda.
- **Teto do centro (lacuna do desenho).** A altura da nuvem é uma só para o círculo inteiro: o teto mais baixo acima do **centro** define a altura. Consequência: uma árvore no centro baixa a nuvem para debaixo da copa; quem está em cima da copa não recebe a chuva, e quem está embaixo, sim. Aceito pelo desenho (que pede a nuvem descer), mas é o efeito que mais pode parecer estranho em jogo.
- **Ritual.** O círculo ritual vira o raio da área, centrado no altar, com a nuvem a 12 blocos. **Não implementado:** a duração de 60 s do lendário. Não há teste de ritual de Chuva.
- **Presença (grande, parte pendente).** Implementado: anel da nuvem a cada pulso, fitas nas gotas que caem no chão e um som de goteira por pulso (`rainfall_drop`, sintetizado em `tools/gen_sounds.py`). **Não implementado:** a fase de formação (nuvem subindo, som de pressão) e a fase final (anel que se desfaz, som de goteira final), e as fitas até o teto. A cor é a do efeito; sem efeito de elemento, gelo (azul). **NÃO visto em jogo.**

**Parado esperando.** Confirmar o custo (×3,5 ou ×6) e as duas fases de presença que faltam (formação e fim), que pedem arte e som próprios.

## 21. Portão da Hidra e onda do Guardião (rodada 6, etapa 6)
**Aplicado** (QA rodada 2 item 3, aprovado por Everton: portão do primeiro Guardião de Ruína, onda com o texto "O arcano do mundo foi desbalanceado", selos destrutíveis depois da onda).
- Antes do portao: a Hidra não é ferida (só o `/kill` passa, como já passava pelos selos), os selos não podem ser minerados e `/arcane hydra` é recusado. Quem tenta é avisado com a mesma luz e som de cristal dos selos, mais uma linha na barra de ação.
- A morte de um `arcane:ruin_guardian` abre o portão (uma vez por mundo) e manda a onda: visual de choque, texto para quem está no raio (`ruinWaveRadius`, 32 blocos, provisório), nenhum dano.
- Depois: cada selo vira quebrável (propriedade `open` no estado do bloco; dureza de sempre). Cada selo quebrado libera uma corrente; o último desperta a Hidra. Comportamento de despertar e fraqueza intacto.

**Pergunta.** O portão é do mundo ou de cada jogador? A onda libera os covis todos ou só os da região?
**Opções.** (a) do mundo, e a onda libera todos os covis; (b) por jogador; (c) só os covis dentro do raio da onda.
**Recomendação e aplicado.** (a). Os covis ficam a 700 a 2800 blocos das ruínas; com (c) quase nunca seriam liberados. A onda mostra o visual também em cada covil, mas sem efeito lá além do portão.
**Parado esperando.** Se Everton quiser (b) ou (c), a troca é `HydraLairs.openGate` e `RuinWave`.

**Pendência (não implementada, aprovada em princípio):** afinidades da Hidra por cabeça viva (opção C, `PROPOSTA_HIDRA_AFINIDADES.md`). Não entra nesta etapa; o que sobra é o perfil por cabeça, o elemento sorteado no nascimento, o multiplicador ×0,75 e ×1,25, a janela de fraqueza por reação e as duas etapas de aprovação da proposta (cor só visual antes, multiplicadores depois).

## 22. Restaurar híbrido (rodada 2 item 12, rodada 5 item 10; etapa 7)
**Aprovado por Everton** (QA, rodada 2 item 12, "Restaurar: híbrido confirmado"): terreno natural volta pela geração da seed, sem limite; só construções de jogador e de magia vão para o diário, no teto de 4.096 (`restoreJournalCap`).

**Escolha grande que tomei sozinho: como regenerar o terreno.** Um nível reserva (`NaturalTerrain`) com a mesma seed e o mesmo gerador da dimensão gera os chunks sob demanda pelo pipeline normal do Minecraft, estruturas incluídas. Ele vive numa pasta temporária fora dos saves e não toca no mundo real; é fechado e apagado ao parar o servidor. Um bloco destruído por magia é "natural" quando o estado de antes é igual ao que a seed cria naquela posição (`NaturalTerrain.isNatural`). Natural vai para `NaturalLog` (só posição e tick, sem estado, sem teto); o resto vai para o diário, como antes.

**Alternativas descartadas.**
- (a) Gerar o chunk só com as etapas de ruído e superfície (`fillFromNoise` + `buildSurface`) e replicar a decoração à mão: descartada, não reproduz árvores, minérios e estruturas, e o erro apareceria como buraco ou bloco fora de lugar.
- (b) Guardar uma cópia do chunk na primeira alteração (snapshot por chunk): descartada, não é o que foi aprovado (regeneração pela seed) e cada chunk custa dezenas de KB salvos.
- (c) Só subir o diário para 32.768: descartada pelo próprio QA (duas explosões de raio 16 somam ~34.300 blocos).

**Limitações aceitas.**
- O que o próprio mod põe no mundo por código ao carregar o chunk (ruínas, covis da Hidra, câmaras seladas) não existe no nível reserva. Quando destruído por magia, conta como construção de jogador e vai para o diário (no teto). Não é restaurado como natural.
- Blocos naturais só voltam se o lugar estiver vazio ou com algo que a magia deixa (ar, fogo, água, planta substituível). Se um jogador pôs qualquer outro bloco ali, não se mexe (mesma regra do diário). Um jogador que colocou algo substituível (neve em camada, grama alta) é sobrescrito; aceito.
- A validade continua sendo `restoreWindowSeconds` (120 s): o terreno natural também expira, só que sem limite de quantidade.
- Custo: a primeira consulta a cada chunk gera esse chunk no nível reserva, na thread do servidor (dezenas de ms). Crateras grandes em terreno nunca consultado pagam isso uma vez por chunk. Medido nos testes, não em servidor de verdade (ver `docs/CARGA.md`).
- Memória: o nível reserva guarda até `restoreScratchChunks` (256) chunks; ao passar, é reconstruído do zero (custa regerar).

**Pergunta.** Nenhuma: é o híbrido aprovado. Os números novos (`restoreScratchChunks`) estão em `docs/PERGUNTAS.md`, "Números provisórios".
**Parado esperando.** Nada. Se a medição em servidor de verdade mostrar lag na primeira cratera em terreno novo, a saída é gerar chunks em lote a partir do primeiro tick de magia.

**Correção (30 nov, mesma etapa): carregamento assíncrono.** A primeira versão gerava o chunk de reserva com `getChunk(..., create=true)` dentro da thread do servidor. Isso travou a suíte (thread do servidor presa em `ServerChunkCache.getChunk`, dentro de um teste de magia; processo de GameTest morto à mão). Agora `NaturalTerrain.original` nunca espera: pede o chunk com um ticket próprio (`arcane_restore_terrain`) e devolve "desconhecido" até ele ficar pronto. `NaturalTerrain.tick()`, chamado a cada tick do servidor, avança o carregamento e guarda o chunk pronto. Enquanto o terreno de uma posição é desconhecido, a destruição cai no diário (comportamento antigo, com teto), e o Restaurar deixa a posição natural no log para tentar de novo depois. Custo: a primeira destruição num chunk novo pode ir para o diário; a partir do tick seguinte, o terreno natural já é classificado.

## 23. Correções do teste em jogo de 30 nov (sessão de correções 1, 3 dez)

**Dispel em desenhos no mundo.** *Pergunta:* o Dispel deve desarmar e destruir os desenhos da Pena em blocos? Até aqui, "Dispel não afeta escrituras" (QA rodada 4, item 7) foi lido como "não toca em nada desenhado no mundo", então o Dispel só pegava desenhos de criaturas e objetos. Everton testou em jogo esperando o desarme nos desenhos dos blocos. *Opções:* (a) manter a leitura antiga; (b) Dispel desarma (com Persistência, 60 s) ou destrói (sem Persistência) os desenhos dos blocos e pontos alvo, e o pó solvente continua sendo o único jeito de **apagar de vez** um desenho com Persistência; (c) Dispel apaga tudo. *Escolha:* (b). *Motivo:* é o que o teste em jogo pediu e a regra da rodada 5 ("a inscrição fica inativa por um tempo"), e o solvente mantém o seu papel (o desenho sem Persistência já some ao disparar uma vez). O desarme vale para qualquer tinta e é salvo com o mundo.

**Condutor e o raio do Trovão.** *Causa do "não vi o Condutor funcionar":* o desvio ignorava todo raio de magia (`arcane_caster`). Sem tempestade, nenhum raio podia ser atraído em jogo. *Escolha:* raios do glifo Trovão também são atraídos; o conjurador continua imune ao próprio raio, e o impacto extra (molhado) vale onde o raio caiu de fato.

**Carinho.** Everton (30 nov): "só mostra os corações, sem curar". A decisão da rodada 2 dizia "cura de 4 HP"; vale a palavra mais nova. O parâmetro `amount` saiu do glifo; o custo (2) não mudou (ver `PERGUNTAS.md`).

**Grimório.** *Causa do "voa para o dono" e do "não cai":* o cliente desenhava o grimório **caído** ao lado do dono sempre que o dono estava carregado (o mesmo caminho do grimório em uso). Agora a entidade diz o modo (`renderMode`: caído, bancada, em uso); caído é desenhado fechado e deitado onde está, e cai até o chão com gravidade (morte no ar). *Sombra solta:* a sombra sai na posição real da entidade, que em uso fica ao lado do dono, longe do livro desenhado; com o dono junto da bancada, ela aparecia sobre a bancada. Sombra desligada. *Outro jogador:* agora pode recolher o grimório caído; leva o livro no inventário como portador (60%, estudo na bancada), e o dono continua o mesmo. *Recuperação pela bancada:* é o combinado da etapa da bancada: pousado, o livro volta sozinho quando o dono chega a até 4,5 blocos da bancada depois que a pena termina (`GrimoireDesk.REACH`); o "clique" do relatório foi essa aproximação. Mantido.

**Restaurar em crateras grandes.** *Causas medidas:* (1) numa área que o Restaurar nunca consultou, o terreno original ainda não está pronto no tick da explosão, e tudo ia para o diário com teto de 4.096 (o teste da etapa 7 preparava os chunks antes e escondia isso); (2) posições cujo terreno ainda carregava eram puladas pela conjuração; (3) teto de 1.024 blocos e 0,3 de mana por bloco por conjuração; (4) 6 blocos por tick (uma esfera de raio 16, ~17 mil blocos, levaria ~140 s, e o chunk descarregado no caminho perdia os blocos). *Escolhas:* destruições com terreno desconhecido ficam numa lista sem classificar (com o estado de antes, teto `restoreUnclassifiedCap`) e são classificadas quando o chunk fica pronto; o Restaurar devolve essas pelo estado de antes e adia as naturais cujo terreno ainda carrega; terreno natural tem teto, preço e ritmo próprios (`restoreNaturalMaxBlocksPerCast`, `restoreManaPerNaturalBlock`, `restoreNaturalBlocksPerTick`); bloco natural num chunk descarregado volta ao log. Construções de jogador continuam com os números antigos. *Motivo:* o aprovado foi "terreno natural sem limite"; os tetos antigos eram da época do diário. Números provisórios em `PERGUNTAS.md`.

**Restaurar, medição e causas extras (4 dez).** O teste de cratera de raio 16 em terreno novo (`radius16CraterInFreshTerrainComesBackWhole`) achou mais duas causas: (5) chave errada ao classificar (o iterador do fastutil reaproveita a entrada, e a chave lida depois do `remove` era de outra posição), e (6) cascalho recolocado antes do bloco de baixo caía de novo (agora o terreno natural volta de baixo para cima). Medido: 16.233 blocos; destruir 0,2 a 0,3 s; classificar 50 a 95 ticks; nível reserva com 95 chunks, média de 0,4 a 0,8 s por chunk e o mais lento até 29 s com a suíte rodando; recolocar 127 ticks (6,4 s); voltaram 16.232. Testada e descartada: gerar os 8 vizinhos até a decoração antes de marcar o chunk como pronto (não mudou nada e dobrou o tempo do nível reserva). Enquanto não são classificados, os blocos contam como diário (teto, ritmo de 6 por tick e preço de 0,3) e são salvos no diário. O Restaurar só pega chunks carregados (em jogo, os de perto do jogador).

**24. Revamp visual (8 dez 2026, análise Opus em `docs/REVAMP_ANALISE_OPUS.md`).** Decisões grandes, padrão conservador:
1. **Post próprio** (`PostChain` do mod), não o slot único de `GameRenderer.loadEffect`. *Descartada:* o slot, que briga com o espectador e outros mods.
2. **Oculus com shaderpack ativo desliga o post**; cada efeito cai para geometria. *Descartada:* integrar num pack (sem API estável).
3. **Embeddium e Oculus só por `ModList` e reflexão**, sem jar no build. *Descartada:* `compileOnly` da API (dependência nova).
4. **Pulso de bordas híbrido:** anel e pontos escondidos em geometria, contorno visível por post. *Descartadas:* só geometria (custo) e glow vanilla.
5. **Gatilho do pulso = glifo Eco**, sem mudar o que ele revela. *Descartada:* tecla nova ou pulso em Sentir e Revelar (mecânica nova).
6. **Cutscene sem mover a câmera nesta rodada** (sem access transformer). *Descartada por ora:* AT em `Camera` (pergunta aberta ao Everton).
7. **Lista da cutscene pela família `original`** (7 glifos: Parar o Tempo, Retroceder, Colapso Espacial, Aniquilação, Eclipse, Gênese, Inversão da Gravidade). *Descartada:* lista fixa no código. Black Flash não existe no código; Domínio, Cortes e Hidra ficam de fora.
8. **Sombra Brincalhona só visual no cliente**, sem entidade no servidor. *Descartada:* entidade real (muda mecânica).
9. **Boneco de treino sem armadura humanoide visível**; a armadura segue equipada e aparece por placas e pelo letreiro. *Descartada:* manter a silhueta humanoide.

**25. Modelos de entidade novos (9 dez 2026).** Nascem no Blockbench em formato **Bedrock** (geometry JSON em `assets/arcane/models/entity/`), exportados pelo bridge a partir de listas de comandos em `tools/blockbench/models/`, e viram `LayerDefinition` por carregador próprio (`BedrockModelLoader`, sem rotação estática nem UV por face na v1); a textura é gerada por `tools/gen_model_textures.py` lendo o mesmo JSON. *Descartadas:* Java do formato `modded_entity` (não exporta JSON), `LayerDefinition` à mão, GeckoLib (dependência nova).

**26. Sombra Brincalhona e Boneco de Treino (9 dez 2026).** Sombra: visual só no cliente (`S2CPlayfulShadowPacket`, uma vez por ativação, `TRACKING_ENTITY_AND_SELF`), bichinho que pula ao redor do alvo. Boneco: poste com `MobRenderer`, armadura só no servidor (equipada como antes), nível mostrado por placas cumulativas tingidas (peito, ombros, elmo). *Descartadas:* entidade real para a sombra; silhueta humanoide com camada de armadura.
