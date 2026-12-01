# Relatório de teste em jogo (30 nov 2026)

Teste feito pelo autor (Everton) no mundo de teste. Só anotação: nenhuma correção foi feita ainda.

**Legenda:** OK = funciona como combinado. BUG = não funciona como combinado. NÃO TESTADO = precisa de outra condição (servidor dedicado ou outro jogador). DÚVIDA = precisa de decisão.

## Glifos e Dispel

| Item | Resultado | Detalhe |
|---|---|---|
| Dispel em desenhos | **BUG** | Não desfaz os desenhos e não os desabilita temporariamente. Esperado: com Persistência, desarma por 60 s e volta; sem Persistência, destrói. |
| Dispel no Condutor | NÃO TESTADO | Não foi possível confirmar que o Dispel tira o Condutor, porque o Condutor em si não foi visto funcionando. |
| Condutor (funcionamento) | DÚVIDA | Não foi possível confirmar se o raio é atraído para o ponto onde o Condutor foi colocado. |
| Eletrificar × Condutor separados | OK | |
| Potência (custo ×1,5 por glifo) | OK | "Parece ok". |
| Carinho | **BUG** | Ainda cura o animal. Esperado: só mostra os corações, sem curar. |
| Toque e Foco sem alvo | OK | Não gastam mana e não disparam. |
| Lendário (círculo raio 16) | OK | |
| Corte | OK | |

## Grimório e vazio

| Item | Resultado | Detalhe |
|---|---|---|
| Grimório caído | **BUG** | O livro não aparenta cair no chão. |
| Outro jogador recolher | **BUG (parcial)** | Outro jogador pode recolher, mas não deve virar o dono. Não foi confirmado se ele vira o dono. |
| Atração ao dono | **BUG** | A ~50 blocos do grimório, ele voa direto para o dono. Esperado: parado no chão. |
| Sombra estranha acima da bancada | **BUG** | Depois de criar uma magia numa bancada, aparece uma sombra estranha acima dela. |
| Recuperação pela bancada | DÚVIDA | Ao clicar de novo na bancada, o grimório foi recuperado. Confirmar se é o comportamento esperado. |
| Esfera do vazio (60 s) | NÃO TESTADO | Não foi testada porque a atração de 50 blocos acima interrompeu o teste. |
| Zona (acabar com conjurador ausente) | NÃO TESTADO | Precisa de servidor dedicado. |

## Fragmento de cristal

- **Textura:** parece boa, mas ocupa o quadrado inteiro. Visualmente estranho (escala ou recorte da textura). **BUG de aparência.**

## Reanimar

- NÃO TESTADO: precisa de outra pessoa para ser trazida de volta.

## Chuva e Nuvem de Vapor

| Item | Resultado | Detalhe |
|---|---|---|
| Forma Chuva | **BUG** | Não há nuvem nem chuva de verdade. Só algumas partículas que piscam a cada 1 s. Esperado: nuvem de raio 5 com chuva caindo. |
| Nuvem de Vapor ("névoa") | **BUG** | As partículas têm forma de gota e não formam uma nuvem. Esperado: nuvem branca e cinza, grande e suave. |

## Restaurar híbrido

- **Fraco em coisas grandes.** Crateras grandes não voltam como deveriam.
- **Dúvida:** a regeneração já usa a seed (relatório da etapa 7)? O relatório da etapa 7 diz que sim, por um nível de reserva; falta confirmar que isso está ativo no jogo.

## Mundo do teste

- **Mundo condenado:** uma explosão grande demais deixou o mundo que se recusa a carregar. Ficou assim por decisão do autor, para registro. **Não restaurar** sem backup, e não apagar a pasta do mundo.
- Possível causa a investigar: a explosão grande abriu um volume enorme de chunks ao mesmo tempo, com o Restaurar ou a cratera em andamento. A investigação fica para depois.

## Resumo para decidir

**Bugs que bloqueiam a rodada 5:**
1. Dispel não desarma nem destrói desenhos.
2. Carinho ainda cura.
3. Grimório não cai no chão, é atraído ao dono a ~50 blocos, e deixa uma sombra sobre a bancada.
4. Chuva e Nuvem de Vapor não formam nuvem (só partículas).
5. Textura do fragmento ocupa o quadrado inteiro.
6. Restaurar é fraco em crateras grandes.

**Não testados:** zona, Reanimar, Condutor (funcionamento e Dispel), esfera do vazio.
