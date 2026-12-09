# Revisão das decisões: combinado e fora do jogo (9 dez 2026)

Lidos: `docs/revamp 8-12-26.md`, `REVAMP_RELATORIO_FINAL.md`, `PENDENTE_HUMANO.md`, `PERGUNTAS.md`, `DECISIONS.md` (não existe `DECISOES.md` neste repositório).
"Aplicado agora" = só código, feito nesta rodada. O resto precisa de decisão, de arte/som, ou mexe em mecânica e dados salvos.

## Aplicado agora (só código)
- **Hidra dos modelos do Blockbench:** rugido sobe com interpolação, caminhada própria e o erro de sinal das rotações do Bedrock (ver `docs/CHANGELOG_DEV.md`, "Hidra: rugido e caminhada").
- **Texto desatualizado:** `PENDENTE_HUMANO.md` ainda dizia "só 1 modelo por enquanto" e citava o `RuinGuardianGeo` já removido; corrigido. `REVAMP_RELATORIO_FINAL.md` diz que o plugin do Blockbench "não foi feito" na seção da primeira rodada; o adendo de 9 dez já diz o contrário (plugin `arcane_bridge` usado). Não reescrevi o relatório histórico.

## Combinado e não está no jogo (depende de decisão, arte ou mexe em dados)

| # | O que foi combinado | Onde | Por que não apliquei | Pergunta |
|---|---|---|---|---|
| 1 | **Chuva no ritual lendário dura 60 s** | `PROPOSTA_FORMA_CHUVA.md` (aprovada), `DECISIONS.md` item 20 ("Não implementado") | É código, mas precisa passar `RitualBonus.legendary` até `ExecutionContext` e `Zones.begin`, que guarda zonas no disco; muda mecânica de ritual e pede teste de ritual de Chuva (que não existe). | Posso fazer como tarefa própria, com teste? |
| 2 | **Chuva: som de formação e de fim, e fitas até o teto** | `DECISIONS.md` item 20 (presença) | Pede arte e som próprios. A forma visual da nuvem (formar e dissolver) já está. | Gero os sons por `tools/gen_sounds.py` (sintetizados, sem ouvir) ou espera o Everton ouvir? |
| 3 | **Afinidades da Hidra por cabeça viva** (opção C) | `DECISIONS.md` itens 2 e 21, `PROPOSTA_HIDRA_AFINIDADES.md` ("aprovada em princípio", em 2 etapas: cor só visual antes, multiplicadores depois) | Muda o combate da Hidra; a própria proposta pede aprovar em etapas. | Faço a etapa 1 (só a cor por cabeça, sem mecânica) agora? |
| 4 | **Cutscene com câmera em movimento** | `REVAMP_RELATORIO_FINAL.md`, pergunta (a) | Precisa de access transformer em `Camera`. | Pode usar access transformer? |
| 5 | **Pulso de bordas também em Sentir e Revelar** | pergunta (c) | É mecânica nova (o Eco é o único gatilho hoje). | Vale também para Sentir e Revelar? |
| 6 | **Embeddium e Oculus de verdade** | pergunta (b) | Só existe a detecção por reflexão; sem jars de dev não testei. | Posso baixar os jars só para teste em dev? |
| 7 | **Véu de Vapor por post e cinza do Parar o Tempo** | `REVAMP_RELATORIO_FINAL.md` | O revamp deixou para depois de ver o `ArcanePost` em jogo; o GLSL nunca foi compilado. | Esperar o Everton ver o pulso primeiro? |
| 8 | **Conhecimento, maestria e mana por experiência ficam no jogador** | `DECISIONS.md` item 10 ("Decidido", "a fazer") | `GrimoireState` ainda guarda o mapa de conhecimento e `ManaBonuses` lê dele. Mover muda o formato salvo e a transferência (`GrimoireTransfer.restore`). | Faço a migração, com conversão dos mundos antigos? |
| 9 | **Mensagem "círculo pequeno" para o lendário** | `DECISIONS.md` item 6 (recomendação "sim", sem resposta) | Nunca foi aprovada. | Quer a mensagem na prévia do altar? |
| 10 | **Itens 11 a 16 de `DECISIONS.md` (mana por nível, maestria, afinidade, penalidade de morte, Explosão, id do glifo de raio)** | "Pendências desta lista" | A lista diz "confirmar"; o código já segue a recomendação, falta a resposta. Enfraquecer/glifo de raio: "Aberto". | Confirma os itens 11 a 16? |
| 11 | **Números do Corte** | `DECISIONS.md` item 3 | Escolher A, B ou C. | A, B ou C? |
| 12 | **Hitbox do Guardião de Ruína** (0,7 x 2,1) frente ao modelo novo (cerca de 3,3 de altura) | `PERGUNTAS.md` | Regra de jogo. | Aumentar a hitbox? |
| 13 | **Sentinela de Cristal** só tem modelo; nenhuma criatura | `PERGUNTAS.md` | Não foi pedida como criatura. | Quer um guardião novo com ela? |
| 14 | **Rastejador de Pedra:** nascer nas ruínas e usar o `burrow` | `PENDENTE_HUMANO.md` | Aprovado só como entidade básica. | Onde nasce e quando se enterra? |
