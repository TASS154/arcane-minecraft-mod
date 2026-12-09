# Lista de conferência: modelos do Blockbench no jogo (9 dez 2026)

**Nada abaixo foi visto em jogo.** O que foi testado (JUnit e GameTest): os modelos e as animações carregam, as bones esperadas existem,
as texturas existem, cada glifo escolhe o modelo certo, o Rastejador nasce e morde, os blocos e itens têm modelo. Como o desenho
fica, se a pose está certa, se a animação encaixa e se o tamanho combina **só dá para conferir olhando**. Marque cada item.

Os modelos são lidos do JSON do Blockbench na hora de abrir o jogo (`client/model/BedrockGeo`, `BedrockAnim`, `GeoModel`; nada de classe
gerada). Para importar de novo depois de mexer no Blockbench: `python tools/import_blockbench.py` (só copia, não mexe em `tools/blockbench`).
Tamanhos e escalas ficam em `client/render/GeoModels` (escala visual, sombra e a altura de referência da Hidra); limiares de animação em
`GeoAnimators.Tuning`.

## Se algo aparecer errado em TODOS os modelos
- **Bichos de cabeça para baixo, de costas ou espelhados (esquerda e direita trocadas):** é a conversão de eixos em `BedrockGeo.parse`. Avise qual deles.
- **Roxo e preto:** textura faltando em `assets/arcane/textures/entity/geo/`. Avise o nome.
- **Animação girando para o lado errado:** é o sinal da rotação (`BedrockGeo`/`GeoModel.mix`; corrigido em 9 dez: o Bedrock já usa a convenção do Java). Avise qual bone.

## 1. Hidras (um modelo por glifo, mais uma variante sorteada pela semente)
Como ver: `/summon arcane:hydra ~ ~ ~ {HydraVariant:N,HydraStage:7}` (N = 0 a 6, na ordem abaixo; o comando `/arcane hydra <estágio>`
sorteia o glifo e só funciona depois do primeiro Guardião de Ruína). Use `/kill` para tirar. `HydraVariant:-1` mostra o modelo procedural antigo.

| N | Glifo | Modelo base | Variante (sorteada pela semente) | Olhar |
|---|---|---|---|---|
| 0 | Parar o Tempo | `hydra_tempo` | `hydra_ex_tempo_3` | |
| 1 | Retroceder | `hydra_retroceder` | `hydra_ex_retroceder_21` | |
| 2 | Colapso Espacial | `hydra_colapso` | (só o base) | |
| 3 | Aniquilação | `hydra_aniquilacao` | `hydra_ex_aniquilacao_5` | |
| 4 | Eclipse | `hydra_eclipse` | `hydra_ex_eclipse_8` | |
| 5 | Gênese | `hydra_genese` | `hydra_ex_genese_14` | |
| 6 | Inversão da Gravidade | `hydra_inversao_gravidade` | `hydra_ex_inversao_gravidade_40` | |

Para cada uma, confira:
- O corpo é o do glifo (cada um tem forma e cor diferentes) e as olhos/veias brilham no escuro (camada `_glow`).
- **Parada:** respira e mexe os pescoços (animação `idle`). **Atacando** (morder alguém): `attack`. **Selada ou fraca:** `stunned`. **Morrendo:** `death`.
- Tamanho: a Hidra deve ter mais ou menos o tamanho do modelo antigo no mesmo estágio (a conta usa `GeoModels.HYDRA_BODY_REF_BLOCKS`; se vier grande ou pequena demais, é esse número).
- **Rugido** (poder Rugido, despertar ou rugido ocioso): os pescoços sobem de forma contínua, a cabeça se ergue e a boca abre; ao fim descem sem pular. **Mordida:** o clipe `attack` do export toca uma vez por mordida, sobre o idle. **Caminhada** (própria, procedural): passo em diagonal das 4 patas, joelho dobra no ar, corpo e cauda balançam; o ciclo anda com a distância, então não patina muito.
- Os pescoços viram para o alvo (limitado a cerca de 50 graus). Hidra de estágio baixo mostra menos cabeças que o modelo tem pescoços (as que faltam somem); cabeça arrancada some.
- Petrificada (efeito Petrificado): fica de pedra.
- Spawne duas Hidras do mesmo glifo com sementes diferentes (`/summon` várias vezes): algumas devem sair com a variante `ex`.
- O que **não** acontece mais nesses modelos: as patas procedurais (passos que se apoiam no terreno) e a paleta de cor por semente só valem no modelo procedural (sem glifo).

## 2. Guardiões
- **Guardião de Ruína** (`/arcane guardian`): modelo novo grande. Com a casca de gelo (ombros, peito, coroa) aparecendo; depois do Vapor (fogo num alvo Molhado) a casca some e ele fica de cabeça baixa (`vulnerable`). Andar (`walk`), parado (`idle`), golpe (`attack`) e morte (`death`: cai e fica). Brilho nos olhos/casca (camadas `_glow` e `_glow2`).
- **Rastejador de Pedra** (`/arcane crawler`, novo): inseto de pedra de cauda erguida. Parado (`idle`), andando (`walk`), perseguindo o jogador (`charge`), mordendo (`attack`), morrendo (`death`). **O `burrow` (enterrar) só toca se algo marcar o estado; hoje nada marca.** Só nasce pelo comando.
- **Sentinela de Cristal:** o modelo está importado e a camada registrada, mas **não existe criatura** com ele (decisão pendente, ver `PERGUNTAS.md`). Nada para ver em jogo.

## 3. Lobo Espectral e Golem Arcano
- **Lobo Espectral:** o item/glifo de invocação que já existe (Forma Invocação com Lobo, ou `/summon arcane:spectral_wolf`). Andar, correr (acima de uma velocidade), parado, golpe. Os três níveis de invocação só mudam de tamanho agora: o export só tem uma textura (antes cada nível tinha a sua).
- **Golem Arcano:** `/summon arcane:arcane_golem`. Andar, correr, parado, golpe. Mesma ressalva dos níveis. O clipe `skill_slam` (pancada no chão) e `skill_howl` (uivo) existem no export e **ainda não tocam**; entrarão quando as habilidades tiverem um estado sincronizado.

## 4. Blocos (modelos do Blockbench, só o desenho; a lógica não mudou)
Pegue no criativo (aba Arcane) ou `/give @s arcane:<nome>`.
- **Altar Arcano** (`arcane_altar`): modelo novo; confira a forma e a luz (o cutout deixa vazar partes transparentes).
- **Bancada Arcana** (`arcane_workbench`): modelo novo, com livro, vela, pena e tinteiro; confira que se enxerga a bancada e que a GUI ainda abre.
- **Lâmpada Rúnica** (`rune_lamp`): modelo novo, acende como antes.
- **Cristal de Mana** (`mana_crystal`): modelo novo (antes era animado; **a textura animada saiu**, o novo é estático).
- **Selo da Hidra** (`hydra_seal`): modelo novo (idem, sem textura animada). Aparece nos covis (`/arcane hydra find`).
- **Barreira Arcana** (`arcane_barrier`): **continua com o cubo antigo**: o Blockbench ainda não tem export dela (lacuna).
- **Tijolos Arcanos / Entalhados:** só a textura nova (`arcane_bricks_v2`, `chiseled_arcane_bricks_v2`); o modelo continua um cubo.
Em todos: o ícone no inventário, na mão e no chão (a posição de `display` vem do Blockbench: confira se não ficou enorme ou virado).

## 5. Itens
- **12 penas:** arcana, criatura, terra, comida, metal, fênix, poção, redstone, neve, pedra, arma, madeira.
- **7 tintas:** comum, sangue, invisível, permanente, e as 3 misturadas (comum, sangue, invisível).
- As bússolas **não** foram tocadas. O item da Ilusão não foi tocado.
Confira o ícone no inventário, na mão (primeira e terceira pessoa) e no chão. Todas usam a mesma paleta (`draw_palette`), então a cor sai da paleta e não da textura antiga de cada item.

## 6. Lacunas que ficam
Veja o fim de `docs/PENDENTE_HUMANO.md` (seção "Modelos do Blockbench integrados"): o desenho dos traços aleatórios (`hydra3.py`) não estava na pasta;
os modelos têm de 3 a 5 pescoços fixos; falta o `hydra_ex_colapso`; faltam export da barreira, da Sentinela como criatura e a textura de nível do lobo/golem;
as hitboxes não mudaram (o Guardião de Ruína fica 0,7 x 2,1, mais baixo que o modelo; decisão do Everton).
