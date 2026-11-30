# Rascunho de decisões (28 nov 2026): para colar em `docs/DECISIONS.md`

Este arquivo é um rascunho. Vai para `docs/DECISIONS.md` depois que a etapa 3 (cristais) commitar, porque o arquivo principal tem edições não commitadas dela. Nada aqui foi aplicado ao código. Todos os números são **provisórios** (config em `ArcaneConfig` ou JSON).

**Legenda:** **Decidido** = veio do autor do projeto (Everton) nas conversas de 25 a 28 nov. **Proposta** = sugestão de Claude, sem aprovação. **Aberto** = falta resposta.

**Numeração:** os itens 1 a 9 já estão em `DECISIONS.md`. Este rascunho continua a partir do 10.

---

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
