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
