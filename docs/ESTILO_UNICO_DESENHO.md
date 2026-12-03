# Estilo de magia único por jogador

Estado: **aprovado, ainda não implementado** (etapa 8 da rodada 5). Regras consolidadas das respostas de Everton em
`docs/QA.md` (rodada 2, item 4; rodada 4, itens 1 e 5). A versão antiga deste documento, com bônus em porcentagem e
penalidade entre elementos opostos, foi substituída por estas regras.

## Regras aprovadas

- **Afinidade por uso.** Cada jogador tem uma afinidade de 0 a 100 por elemento. Ela sobe ao conjurar magias daquele
  elemento (`SpellElement.of(plan)`).
- **Nunca cai.** Chegou a 100, fica 100. Testar outros elementos não penaliza.
- **Cada elemento vai a 100 sozinho.** Os parâmetros são separados e não há limite total.
- **Estilo = os dois elementos mais altos.** Quando outro elemento passa um deles, só o efeito muda; nenhuma afinidade
  cai.
- **Sem pares opostos.** A penalidade entre elementos opostos foi **rejeitada** (rodada 4, item 5).
- **Sinergia por par, escrita à mão.** Cada combinação de dois elementos tem um efeito próprio. Com 16 elementos são
  **120 pares**, todos escritos e revisados um a um (rodada 4, item 1), sem regra geradora, para nenhum par sair
  favorecido. Os pares ficam em dados (JSON), com teste de que nenhum repete o efeito de outro.
- **Desconto pela afinidade** (`docs/DECISIONS.md`, item 13): os dois elementos mais usados custam menos.
- **Implícito.** Nenhuma mensagem, barra, tela ou aviso. A evolução é silenciosa, para evitar farm; o efeito aparece
  só no que o jogador conjura.
- **Magos NPC** recebem um estilo fixo ao nascer (spawn).
- **Visual:** o grimório do jogador brilha levemente com as cores dos dois elementos dominantes (como em Black Clover).
  Seguir a skill `arcane-presence`.

## Já existe no código

- `StyleTally` conta quantas vezes o jogador conjurou cada elemento, hoje só para a assinatura visual da Fase M
  (`CastStyle`). Pode virar a base da afinidade.

## Falta

- Escrever os 120 pares (texto e efeito).
- Guardar a afinidade de 0 a 100 no jogador e aplicar desconto, sinergia e brilho do grimório.
- Estilo fixo dos magos NPC no spawn.
- Tags de estado (`docs/PROPOSTA_TAGS_DE_ESTADO.md`, aprovada inteira), que entram na mesma etapa.
