
## Dúvidas registradas na Fase 0
- **Zonas restauradas:** voltam só quando o conjurador (jogador online ou criatura carregada) existe; se o prazo passou com o mundo fechado, somem sem disparar "Quando a zona acabar". Preferi isso a disparar efeitos fora de contexto. Confirmar.
- **Ao Entrar na Zona:** quem já estava dentro na hora de conjurar não conta como "entrou". Confirmar.
- **Convidados:** a lista é por jogador (não por inscrição) e vale também para animais domesticados. "Dono/Lista" de uma inscrição em bloco usa o conjurador de quem dispara, não de quem escreveu. Confirmar se deve guardar o autor na inscrição.
- **Cristal:** explosões têm teto absoluto (40 e 36 blocos) mesmo com x32, por segurança do servidor.

## Dúvidas registradas na Fase 1
- **Modo de conjuração "na bancada":** escolhi o Grimório (aba Magias) para não mudar o pacote de salvar da Bancada. Se for essencial na Bancada, é uma adição pequena. Confirmar.
- **Carregar:** custo = 1,5x o custo da magia, gasto aos poucos durante 3 s; a magia sai gratuita e até 3x mais forte. Se soltar antes, gasta só o que carregou e sai proporcionalmente mais fraca. Valores provisórios (`CastChannels`).
- **Segurar:** repete a cada 0,5 s pagando o custo cheio; para sem mana. Sem recarga especial.
- **Teclas 1-9** no modo Conjurador consomem as teclas da hotbar (a roda do mouse ainda troca a hotbar).
- **"Usadas recentemente"** usa a última conjuração (por qualquer modo), guardada em tempo de jogo.

## Dúvidas registradas na Fase 2
- **Glifo novo ou Flutuar?** Reaproveitei Flutuar (já era voo, "puxado pela cabeça"). Se quiser um glifo separado "Voo", é só renomear/duplicar com a tabela; o comportamento fica igual.
- **Custo:** 0,25 mana por tick por bloco/tick de velocidade (ex.: velocidade 1 = 5 mana/s; velocidade 3 = 15 mana/s). Provisório, em `flightManaPerTick`.
- **Queda segura:** uma queda, até 60 s depois do voo. Se quiser dano normal ao cair de grandes alturas quando faltar mana (punição), é uma linha.

## Dúvidas registradas na Fase 3
- **Chuva vs. Clima:** Clima já existe como ritual global. Criei Chuva como efeito local (molha, apaga fogo, rega). Se a intenção era "chuva de verdade no mundo", isso já é o Clima.
- **Investida vs. Empurrão em si mesmo:** o Empurrão em si mesmo já dá impulso para a frente. Investida difere por mirar o alvo, ter alcance (3 a 16) e ferir quem está no caminho. Se achar redundante, posso remover.
- **Planar vs. Flutuar:** Planar é queda lenta passiva (poção); Flutuar continua sendo o voo.
- **Inverter:** par Cegar/Invisibilidade e Medo/Provocar foram escolha minha; Levitação/Gravidade mapeia duração para força (usa o padrão da força). Confirmar a lista de pares.
- **Sono:** acordar por qualquer dano remove Lentidão/Fraqueza do alvo, inclusive as de outras fontes. Valores provisórios (duração máx. 30 s).
- **Ao Cair:** só dispara com queda de 3 blocos ou mais (o limite é fixo, não tem parâmetro).
- **Chuva ou Tempestade:** lê o clima do mundo (não exige estar sob o céu). Segurando Item X: só a mão principal.
- **Molhar na regra do Fogo:** o Fogo em alvo molhado ou na chuva "nem pega" (vira vapor), por regra JSON; mudei o dano do Raio com alvo molhado de +0,3 para +0,5.

## Dúvidas registradas na Fase 4
- **Não duplicados:** Telecinese já existe; Persistente é igual a Duração (dobra o tempo); Runa de Chão é Zona + Ao Entrar na Zona. Se quiser uma Runa com visual próprio, posso criar só a casca.
- **Eletrificar/Condutor:** um glifo só, com `mode` 0 (arcos de dano) ou 1 (condutor de raios). Se preferir dois glifos, é só dividir a tabela.
- **Reanimar Aliado:** interpretei como "erguer uma criatura que morreu há pouco" (até 2 min, não jogador nem chefe, máx. 2), com metade da vida e IA de apoio. Se queria reviver um aliado/jogador, é outra mecânica.
- **Encantar:** é um encanto temporário de golpes (tag no item), não um encantamento permanente do jogo; só corpo a corpo.
- **Vincular:** o significado não estava claro; escolhi "o efeito de poção acaba se o conjurador morrer ou se afastar". Confirmar.
- **Sobrecarga vs. Potência:** Potência (+50%) já existia; Sobrecarga dobra a força mas cobra 1 coração de dano mágico por efeito (nunca letal). Valores provisórios.
- **Furtivo e Falso Rastro:** só atuam no resíduo de mundo (cicatrizes) e no alarde da conjuração; não tornam a conjuração invisível a quem está olhando.
- **Ativar por Sinal:** vale em inscrições no mundo; dispara na subida do sinal e usa a criatura mais perto (6 blocos) como origem. Sem criatura por perto, nada acontece.
- **Silêncio:** quem está silenciado não consegue nem se dissipar; só o tempo (ou outro meio futuro) resolve. Dissipar em outros não tira Silêncio.
- **Escalada e Gancho no jogador:** dependem de velocidade/entrada aplicadas no servidor; podem precisar de ajuste fino no cliente.

## Revisão de 18 nov 2026 (padrões adotados)
- **Regulador de área:** Ctrl+scroll (ou scroll simples no modo Conjurador), só em magias com área. Mude se preferir outra tecla.
- **Constantes do custo:** zona até 60x, área ^1,25 com teto 12x, invocação por tamanho e quantidade. Ajuste em `SpellLimits` se ainda parecer barato.
- **Regras do mundo na tela de Opções:** só editáveis em mundo local.
- **Ritual sem forma:** vira Aura centrada no altar.
- **Golem:** sem opção de quantidade (era ignorada no custo).

## Segunda revisão de 18 nov 2026 (padrões adotados)
- **Valor das oferendas:** tabela em `OfferingValue` (provisória). Cada oferenda consome 1 unidade; slot repetido conta uma vez. Cada item é uma unidade, não a pilha inteira.
- **Lendário:** vem só do valor das oferendas (> 300%), sem exigir círculo maior nem glifo de nível 4; basta um círculo válido. Se achar forte demais, volte a exigir círculo maior.
- **Teto 1500%:** `ritualMaxPercent` (100 a 100000).
- **Cratera:** esfera de até raio 24 (mais que isso a cratera para em 24); vanilla continua para raios menores que 2,5.
- **Onda (runas):** o círculo é só uma aproximação do leque.
- **Segurar:** só Pilar fica fixo; feixe e aura seguem o conjurador.

## Terceira revisão de 18 nov 2026 (padrões adotados)
- **Itens únicos:** cabeça de dragão, ovo de dragão e elitro. Estrela do Nether NÃO é única (renovável). Quebram o teto por inteiro, não só sobem ele.
- **"Sem limite" = 0** nos tetos de ritual, cristal e carga.
- **Raio fixo das áreas:** um único interruptor (`areaHardCaps`) em vez de um por forma.

## Dúvidas registradas na Fase 5
- **Bolso, 13 espaços:** "metade de um baú pequeno" virou 13 (27 / 2 arredondado para baixo). O menu mostra 2 fileiras (18) e os 5 últimos ficam travados. Se preferir 14 ou 9, é só mudar `pocketSlots`.
- **Coro, "ao mesmo tempo":** interpretei como uma janela de 3 s (60 ticks) a partir de quem começa, com o círculo de raio 8 ao redor dele. Os outros precisam ter a mesma magia equipada. Dispara no fim da janela, para contar todo mundo. Tudo em config (`chorusRadius`, `chorusWindowTicks`, `chorusMaxParticipants`).
- **Coro e rituais/inscrições do mundo:** não valem (só conjuração direta de jogadores). Magias carregadas e NPCs também não.
- **Restaurar:** os mesmos blocos nunca voltam duas vezes; o autor da destruição não é guardado; sem recarga (o custo em mana limita). Se virar "pincel", reavaliar uma recarga curta.
- **Explosões sem loot:** vale para Explosão Destrutiva e Cadeia, Cortar e Dano em blocos frágeis. Congelar e Fogo (gelo/neve) nunca soltaram item.
- **Raridade:** Bolso, Restaurar e Coro ficaram no tier 3 (raro). Confirmar se o Bolso e o Coro devem ser mais raros ou mais comuns.

## Auditoria de glifos (25 nov 2026), detalhes em `docs/AUDITORIA_GLIFOS.md`
- **Modificadores passam do teto da bancada:** Potência, Duração, Área, Alcance e Sobrecarga multiplicam sem limite (Dano 20 com 2 Potências = 45; com Sobrecarga, 90). Devem respeitar o teto? Proposta: limitar ao máximo do parâmetro × 2.
- **Custo pelo valor antes do modificador:** o efeito é cobrado pelo valor escrito; o modificador soma um custo fixo. Só a área é recobrada pelo valor final. Recobrar tudo pelo valor final? (Isso faz Enfraquecer baratear, como a descrição dele promete; hoje ele encarece.)
- **Inverter ignora o conhecimento do glifo oposto** (Dano + Inverter cura sem conhecer Cura; Fogo vira Congelar, tier 1 → 3). Proposta: a validação exige conhecer o oposto.
- **Par de Inverter de Congelar:** hoje Fogo; a descrição de Aquecer diz "o inverso de Congelar". Qual deve ser?

## Carga do servidor (25 nov 2026), detalhes em `docs/CARGA.md`
- **Cratera sem teto trava o servidor** 5,7 s (raio 64) e 13,5 s (raio 128) num tick, no cálculo da lista. Posso calcular aos poucos (mesmo resultado no mundo)? Quer teto de 64 também no "Sem limites"?
- **Restaurar e crateras grandes:** o diário guarda 4.096 blocos; subir o teto padrão (32.768, ~3 MB salvos) ou aceitar que crateras grandes não voltam inteiras?

## Balanço automático (25 nov 2026), detalhes em `docs/BALANCO_AUTO.md`
- **Explosão:** 10 a 13 de dano por mana em área (mediana ~0,8). O custo deve crescer com o raio, ou o dano dela cair?
- **Enfraquecer** não afeta a Explosão (que não tem `amount`). Incluir `radius` (ou o dano da explosão) no que ele divide?

## Números provisórios (adendo de 25 nov: Fases H a N)

Todo número novo de balanceamento entra aqui, com o lugar onde mora (config ou JSON), o motivo e como medir no Boneco
de Treino (`/arcane dummy report` dá os valores exatos em HP). Nenhum número já existente foi mudado.

| Fase | Número | Valor | Onde | Motivo | Como medir no Boneco |
|---|---|---|---|---|---|
| H | Vida do Boneco | 40 HP (20 corações) | `ArcaneDummyEntity.MAX_HEALTH` | Barra legível de 10 corações (cada um = 4 HP); o Boneco nunca morre, então a vida só define a escala da barra | Bata até a barra esvaziar: ela para em 1 HP e o relatório soma o dano inteiro |
| H | Volta ao máximo | 5 s sem dano | `ArcaneDummyEntity.RESET_TICKS` (pedido do adendo) | Fecha a "sessão" de medida | Pare de bater; em 5 s a barra enche e a sessão fecha |
| I | Teto afinidade × reação | 2,0 | config `affinityMaxTotal` | Fraqueza + reação não passam do dobro | Perfil com fraqueza num alvo molhado (Tempestade): o relatório mostra no máximo 2x o dano escrito |
| I | Criaturas de fogo | imune a fogo; gelo e água ×1,5 | `affinities/fire_creatures.json` | Imunidade só no óbvio (blaze, ghast, magma cube, strider) | Perfil "Criaturas de fogo" no Boneco, conjure Congelar com dano e compare com "Neutro" |
| I | Criaturas do gelo | gelo ×0,5; fogo ×1,5 | `affinities/frost_creatures.json` | Stray, golem de neve, urso-polar | Idem com o perfil do gelo |
| I | Aquáticos | tempestade ×1,5; fogo ×0,75; água ×0,5 | `affinities/aquatic.json` | Peixes, afogados, guardiões | Idem |
| I | Mortos-vivos | luz ×1,5; sombra ×0,75; veneno ×0,5 | `affinities/undead.json` | Zumbis, esqueletos (tag), fantasma | Idem |
| I | Artrópodes | veneno ×0,75; fogo ×1,25 | `affinities/arthropods.json` | Aranhas, traça, abelha | Idem |
| I | Criaturas do End | vazio ×0,5; água ×1,5 | `affinities/end_creatures.json` | Enderman, shulker | Idem |
| H | Receita do Boneco | fardo de feno + 4 gravetos (" H ", "SSS", " S ") | `tools/gen_data.py` | Barata e simples, placeholder | (decisão de design) |
| J | Teto de disparos por projétil | 8 (acerto final + quiques + cacos) | config `projectileMaxTriggers` | Os quatro modificadores no máximo dariam 11; corta cacos primeiro, depois quiques | Projétil + os quatro no máximo + Dano: o relatório conta no máximo 8 golpes |
| J | Curva do Perseguir | 3° por tick por nível (1 a 3) | config `homingDegreesPerLevel` | Nível 3 fecha uma curva de 90° em 10 ticks: persegue, mas ainda dá para desviar | Boneco a 2 blocos fora da linha a 5 de distância: nível 1 erra, 3 acerta |
| J | Cone do Perseguir | 35° (meio ângulo), 16 blocos | config `homingConeDegrees`, `homingRange` | Só o que está à frente; não vira para trás | Boneco fora do cone: o orbe segue reto |
| J | Perda por quique | 25% do poder | config `ricochetPowerLoss` | 4 quiques somam 1 + 0,75 + 0,56 + 0,42 + 0,32 = 3,05 golpes de poder; quique fraco | Boneco atrás de uma parede, Ricochete 1: o golpe do quique marca 75% do direto |
| J | Poder dos cacos | soma até 1,2 do orbe; cada um no máximo 0,5 | config `fragmentTotalPower`, `fragmentMaxEach` | Fragmentar espalha, não multiplica: 20% a mais só se todos acertarem | Cinco Bonecos em leque: a soma do relatório fica abaixo de 1,2 do golpe direto |
| J | Cacos vivos por mundo | 64 | config `fragmentsPerWorld` | Proteção contra lag; o excesso não nasce | (desempenho) |
| J | Arco | gravidade 0,05 bloco/tick²; altura 1 a 12 (padrão 4); mira até 48 blocos | `ProjectileMods.ARC_GRAVITY`, glifo `arc` | O orbe cai no ponto mirado; a velocidade do glifo Projétil não vale no Arco | Mire num Boneco atrás de um muro de 3 blocos com altura 4 |
| J | Custo de mana dos glifos | Perseguir 2, Ricochete 2, Fragmentar 3, Arco 2 | `tools/glyph_table.py` | No padrão de Velocidade (1) e Potência (2) | Mana da última conjuração no letreiro do Boneco |
| K | Limiar da Nuvem: alvos molhados queimados | 3 no mesmo efeito | `interactions/default.json` (`mass_reactions`) | "Muitos" sem precisar de uma multidão | Três Bonecos molhados (Molhar) e Aura + Fogo: o relatório mostra "vapor_cloud" |
| K | Limiar da Nuvem: água no raio | 6 blocos de água a até 3 blocos do ponto | idem | Fogo jogado num lago, não numa poça | Projétil + Fogo na beira de um lago |
| K | Limiar da Nuvem: Chuva + Fogo | 1 (qualquer efeito de fogo na forma Chuva) | idem | Combinação óbvia, sempre dispara | Chuva + Fogo sobre os Bonecos |
| K | Nuvem: raio, duração | 4 blocos; 15 s (preso entre 10 e 20) | idem | Some antes de virar parede permanente | Cronometre do chiado até sumir |
| K | Nuvem: dano | 0,25 coração por segundo (0,5 HP) | idem | Leve: a nuvem atrapalha, não mata | Boneco dentro da nuvem: "Média" perto de 0,3 ❤/s |
| K | Nuvem: limites | 2 por chunk, 16 por mundo, raio máximo 8 na fusão | idem e `ReactionZones.MAX_RADIUS` | Fundir em vez de empilhar | (desempenho) |
| L | Magia grande (voz) | custo de mana ≥ 40, ou ritual | `CastingService.BIG_SPELL_MANA` | Só magias caras ganham quinta, oitava e cauda longa | (só som) |
| L | Ritmo da voz | 3 ticks entre notas; volume padrão 80% | `SpellVoice.STEP_TICKS`, config do cliente `spellVoiceVolume` | 8 notas em 1,2 s: curto o bastante para não cansar | `python tools/preview_voice.py` e ouça `tools/out/` |
| M | Maestria: tremida, falhas, cor | tremida até 0,18 bloco; falhas até 35% (nenhuma acima de 0,8); saturação 70% a 100%; desafinação até 3% | `fx/CastStyle` | Só aparência: maestria 1 é o visual de antes | Conjure com glifos Identificados e depois Dominados (só olhar) |
| M | Acabamento e acorde | a partir de maestria 0,85 | `CastStyle.polished` | Prêmio visual para quem domina a magia | (só olhar e ouvir) |
| M | Assinatura | no máximo 20% das partículas; matiz deslocado até 8% | `CastStyle.SIGNATURE_SHARE`, `MAX_HUE_SHIFT` | O elemento continua dominante | (só olhar) |
| N | Guardião: vida e ataque | 60 HP (30 corações), 5 de ataque, sem escala | `guardians/frost_warden.json` | Mini-chefe de ruína, não chefe de mundo | `/arcane guardian` e conte os golpes na janela |
| N | Guardião: janela | 8 s de dano ×1,5 depois do Vapor; depois a casca volta | idem | Recompensa quem preparou o alvo | Cronometre do estilhaço até o gelo voltar |
| N | Guardião: afinidade | gelo imune, fogo ×1,25, água ×0,5 | `affinities/ruin_guardian.json` | Lê como "criatura de gelo" | Perfil no Boneco não existe: meça no próprio guardião |
| N | Guardião: aparece | 50% dos Salões do Ritual (fixo pela posição) | `spawn_chance` no JSON | Nem toda ruína tem guarda | (exploração) |
| N | Guardião: recompensa | 2 a 4 tintas comuns, 1 a 3 gelo azul, 30% de nota de glifo até tier 3 | `reward` no JSON | Modesta; glifo original nunca | (loot) |

### Modificadores de Projétil (Fase J): dúvidas
- **Tier e família:** Perseguir, Ricochete e Arco no tier 2 (família força), Fragmentar no tier 3 (força e terra). Entram
  no loot das estruturas pelo padrão de tier do `gen_data.py`. Confirmar.
- **Cacos:** saem do ponto de acerto em leque, voam 1,5 s e não acertam a criatura que o orbe atingiu. Não herdam
  Perseguir, Ricochete nem Arco.
- **Ricochete em criatura:** não quica; o acerto em criatura é o final (e aí Fragmentar parte).

### Reações em massa e Diário (Fase K): dúvidas
- **"Mesma conjuração":** o limiar é contado por efeito de uma conjuração (Aura + Fogo em 3 molhados = 3 vapores). Dois
  efeitos de fogo na mesma magia não somam. Confirmar.
- **Zonas:** a Nuvem não entra na lista de zonas das magias (`Zones`), porque essas contam no limite de 2 zonas por
  conjurador e a Nuvem apagaria a zona do jogador. Usei um gerenciador próprio com o mesmo padrão de pulso
  (`ReactionZones`). Decisão pequena, fácil de mudar.
- **Diário:** salvo no mundo (`arcane_reaction_journal`), por jogador. As reações antigas ganharam ids e nomes
  (Chuva Carregada, Condução, Vapor, Congelamento Súbito, Estilhaço, Degelo, Chiado, Florada). Os nomes são meus.
- **Quem descobre:** só quem conjurou a magia que causou a reação. Reação sem conjuração (fogo que já estava queimando)
  não conta para ninguém.

### Afinidades (Fase I): dúvidas
- **Elemento do efeito:** usei o de `effects.json` (por glifo), como pede o adendo. Isso faz Dano e Explosão contarem
  como arcano e fogo; o Fogo (que só acende) não fere dentro do efeito, então a imunidade só pega o que fere na hora.
  Queimar e veneno que vêm depois não passam pela afinidade. Confirmar.
- **Teto:** só limita bônus (fraqueza); se a reação sozinha já passa do teto, a afinidade fica neutra e a reação fica
  como era (não mexi em número existente).

## Redesign de formas, Mais Próximo e poda de glifos (prompt 3, 26 nov 2026)

### Números provisórios novos

| Número | Valor | Onde | Motivo | Como medir no Boneco |
|---|---|---|---|---|
| Bônus de contato do Toque | ×1,25 nos efeitos (parâmetros de magnitude: dano, cura, duração...) | config `touchPowerBonus` (1 a 2) | O pedido diz 1,25 a 1,5; comecei pelo menor para o Toque não engolir o Raio a 3 blocos | Boneco a 2 blocos: `Toque → Dano 4` marca 5 HP no relatório; `Raio → Dano 4`, 4 HP |
| Alcance da busca do Mais Próximo como entrega | até 48 blocos (o alcance da forma, se menor); Projétil 32 | `Seek.MAX_RANGE`, `Seek.PROJECTILE_RANGE` | O Raio "sem limite" (512) e o Pilar não podem varrer o mundo atrás de criaturas | Boneco a 40 e a 50 blocos com `Raio → Mais Próximo → Dano`: só o de 40 |
| Blocos do fuste da Coluna | até 32 blocos acima da marca no chão | `PillarFormHandler.SHAFT_BLOCK_HEIGHT` | O fuste visual vai ao céu; varrer blocos até o limite do mundo custaria caro | (mundo) |
| Detonação de fim de vida | só com 32 blocos carregados em volta do orbe | `ArcaneProjectileEntity.EXPIRE_LOADED_RADIUS` | Não gerar chunks no meio do tick (segurança do servidor, não balanço) | (desempenho) |

### Decisões pequenas que tomei

- **Ordem do Mais Próximo:** "logo após a forma" ignora qualquer modificador (de entrega ou de efeito) no meio; um
  filtro, efeito, condição ou ativador antes dele o devolve ao papel de filtro. Formas que não miram (Eu, Barreira,
  Invocar) mantêm o filtro e a prévia avisa.
- **Mais Próximo como entrega inclui aliados e bichos** (como o filtro sempre fez). Suportes de armadura não contam.
  Para mirar só inimigos: `Raio → Hostis → Mais Próximo` (filtro) ou `Raio → Mais Próximo → Hostis` (entrega, depois
  filtro: se o mais perto for um aliado, nada acontece).
- **Falhas de forma antes da mana, num lugar só** (`CastingService.formFailure`): Foco sem criatura, Coluna sem chão,
  Raio que não pega criatura nem bloco, e Mais Próximo sem ninguém à vista. Vale para jogador e para criaturas que
  conjuram. Inscrições no mundo, zonas e magias armadas não passam por ali: nelas a forma só entrega vazio.
- **Raio vazio com efeitos que não dependem de alvo** (só Salto, Bolso, Clima...): não falha, como antes.
- **Toque sem alvo continua gastando mana** (só o Raio falha no vazio, como o pedido diz). Se quiser o mesmo padrão no
  Toque, é uma linha em `formFailure`.
- **Privilégio do Toque:** ao tocar uma criatura, a mão chega também ao bloco logo atrás dela na mesma linha (dentro dos
  3 blocos). Escolhi este entre os três sugeridos porque é o único que o Raio não pode copiar (ele para no primeiro).
- **Projétil:** o orbe que vence o tempo de vida detona no ponto onde está (efeitos de ponto agem ali); "Ao Atingir" e
  "Ao Bater" não disparam, porque não houve acerto. Os cacos do Fragmentar só somem.
- **Coluna:** os blocos entregues são o terreno exposto dentro do círculo, do chão até 32 blocos acima, de baixo para
  cima. Cavar quebra no máximo 4 por conjuração, como sempre: numa Coluna, os de baixo primeiro.
- **Aliases** (`GlyphAliases.APPROVED`, tabela em `docs/AUDITORIA_GLIFOS.md`): Planar → Pena; Atraso → Após Segundos;
  efeito Chuva → Molhar (perde o raio); Carinho → Cura com 4 de vida (Carinho só curava animais; a Cura vale para
  qualquer criatura); Ferido e Inverter saem da inscrição (dropados). Uma magia salva com `Aura → Ferido → Dano` passa a
  ferir todos na aura; uma com `Dano → Inverter` volta a ferir em vez de curar. Não achei substituto honesto para
  nenhum dos dois.
- **Atraso → Após Segundos:** a magia antiga fica 1 de mana mais barata, e um Grupo aberto antes do atraso deixa de ser
  alcançado por um modificador depois dele (a condição fecha o grupo). Caso raro, registrado na auditoria de 25 nov.
- **Vincular** (uma frase): prende à sua presença um efeito de poção que você pôs em outra criatura; ele acaba quando
  você morre, sai do mundo ou fica a mais de 40 blocos dela.

### Corte: proposta de números (B4). PARADO esperando aprovação

O desenho aprovado: dano caro, alvo único, sem Área nem Cadeia, bônus proporcional à armadura do alvo. **Nenhum número
foi mudado no código.** A regra que não pede número já vale: o Corte **não tem raio** (Área não age nele) e **não está
na lista do Cadeia** (`EffectReach.CHAINABLE` = Dano, Explosão, Explosão Destrutiva). O "alvo único" (numa Aura, só a
criatura mais perto de você leva o Corte) eu **não** liguei: muda o que magias salvas fazem hoje e é parte do mesmo
pacote; entra junto com os números.

Conta feita com a fórmula de armadura do Minecraft 1.20.1 (`CombatRules.getDamageAfterAbsorb`: armadura e resistência
da armadura; ferro 15/0, diamante 20/8, netherite 20/12). Não rodei o Boneco: os valores são exatos pela fórmula, e o
relatório do Boneco deve bater com eles (`/arcane dummy report`, clique para trocar a armadura).

Dano efetivo (HP) por conjuração:

| Magia | Mana | Sem armadura | Ferro | Diamante | Netherite |
|---|---|---|---|---|---|
| Dano 4 (hoje) | 2 | 4,00 | 1,92 | 0,96 | 0,93 |
| Corte 3 (hoje) | 2 | 3,00 | 1,38 | 0,69 | 0,67 |
| **Proposta A:** Corte 6, +4% por ponto de armadura do alvo, custo 4 | 4 | 6,00 | 5,68 | 3,33 | 3,09 |
| Proposta B: Corte 3, +5% por ponto, custo 3 | 3 | 3,00 | 2,65 | 1,56 | 1,49 |
| Proposta C: Corte 6, ignora metade da armadura, custo 4 | 4 | 6,00 | 4,92 | 3,96 | 3,89 |

- O bônus de A e B multiplica o dano **antes** da armadura: `dano × (1 + k × armadura)`, com armadura de 0 a 20 (teto
  ×1,8 em A). A armadura ainda reduz; o Corte só chega mais perto do dano escrito.
- C é mais forte que A contra diamante e netherite e quase igual contra ferro; é "perfurar", não "proporcional à
  armadura" como o desenho pede.
- **Recomendação: A.** Contra alvo sem armadura o Corte rende 1,5 HP por mana (o Dano rende 2): pior. Contra netherite,
  0,77 HP por mana (o Dano, 0,47): melhor. Isso dá ao Corte um nicho claro ("abre armadura") sem virar o novo Dano. Alvo
  único e sem Área impedem Aura + Corte de limpar uma sala.
- O padrão do parâmetro `amount` passaria de 3 para 6 (intervalo 1 a 16, igual), e o custo do glifo de 2 para 4. O `k`
  ficaria na config (`cutArmorBonusPerPoint`, provisório).
- Perguntas: (1) A, B, C ou outra? (2) Ligar o alvo único junto? (3) O bônus vale contra a armadura natural de mobs
  (zumbi tem 2)? Recomendo sim: é o mesmo atributo `ARMOR` que a armadura vestida soma.

## Rodada 5 (29 nov 2026), etapa 1: números provisórios e decisões pequenas

Números novos (todos em `ArcaneConfig` ou `SpellLimits`, nunca no código):
- `dispelDisarmSeconds` = 60 s: tempo que um desenho **com Persistência** fica desarmado pelo Dissipar (provisório, QA rodada 5).
- `powerCostPerAffected` = 1,5: custo da Potência por glifo afetado (aprovado, QA rodada 3, item 6).
- Condutor: alcance de 24 blocos (já existia) e duração padrão de 200 ticks (10 s), entre 40 e 600 (provisório).
- Carinho: ~~4 HP~~ sem cura desde 3 dez (só corações; ver o fim deste arquivo).

Decisões pequenas tomadas nesta etapa (Everton estava fora):
- **Dissipar e desenhos:** atinge desenhos de criaturas (nbt), dos objetos que a criatura segura ou veste e, desde 3 dez,
  os desenhos da Pena nos blocos e pontos alvo (`DECISIONS.md` item 23). Vale também em si mesmo.
- **Dissipar e o pó solvente:** o solvente apaga também os desenhos desarmados que são de tinta apagável.
- **Toque sem alvo:** falha antes da mana, sem a exceção de "efeitos independentes" que o Raio tem. Vale mesmo com
  Salto/Bolso etc. na magia (leitura literal de "Toque sem alvo não dispara").
- **Potência sem efeito antes dela:** conta como um glifo afetado (o acréscimo de 1,5 entra uma vez).
- **Eletrificar com `mode` 1 salvo:** migra para Condutor; `mode` 0 segue Eletrificar. O parâmetro `mode` sai dos dois.
- **Condutor em bloco:** raio atraído para o centro do bloco; dimensão faz parte da chave (mesmo bloco em outra dimensão não conta).
- **Lendário com raio menor que 16:** a oferta passa de 300% mas não vira lendário; o ritual segue como nível normal (sem aviso novo).
- **Carinho:** voltou como glifo próprio (`pet`, tier 1). A entrada de alias `pet → heal` saiu de `GlyphAliases`.

Não resolvido (pergunta para Everton):
- Mensagem nova quando o lendário não é aceito por raio pequeno (hoje é silencioso).
- Contagem de glifos da planilha: a rodada 5 fala em 114 efeitos, a tabela tem 111 (ver `docs/PLANILHA_DESCOBERTA.md`).

## Rodada 5 (29 nov 2026), etapa 2: grimório, descoberta e zona

Números novos (provisórios, em `ArcaneConfig`):
- `voidSinkSeconds` = 60 s: janela da esfera do vazio (Colapso Espacial) antes de o grimório ir para o ponto marcado no vazio (aprovado, QA rodada 5, item 8).
- `discoveryRange` = 32 blocos: alcance para testemunhar um efeito visual ou uma conjuração de mago.
- `discoveryViewDegrees` = 90: largura do campo de visão que conta como ver um efeito (cone de 45° para cada lado).
- Profundidade do ponto marcado no vazio: 40 blocos abaixo do piso (constante `GrimoireEntity.VOID_POINT_DEPTH`).

Decisões pequenas tomadas nesta etapa (Everton estava fora):
- **Esfera do vazio:** o jogo não tinha esfera de vazio. Usei o **Colapso Espacial** (única esfera de efeito de vazio). O grimório caído dentro do raio é puxado para o centro e, passados 60 s sem ninguém tirá-lo, vai para o ponto marcado no vazio. A recuperação por Rastrear Posse e Retorno não foi conferida em jogo.
- **Queda no vazio do mundo:** o grimório volta para a cama do dono ou, sem cama ou com o dono offline, para o spawn do mundo (dimensão da cama, se houver).
- **Grimório caído:** entidade parada, invulnerável a fogo, lava, explosão e ataques; `/kill` não mata; só o dono recolhe (clique direito). Item do grimório com dono que entra no mundo vira essa entidade, pela mesma regra.
- **Descoberta, fontes:** quem **sofreu** um efeito (jogador atingido) descobre o glifo; quem **viu** um efeito "só vendo" atingir outro dentro do campo de visão descobre; armadilha visível (tinta que não é invisível) revela os glifos de quem pisou/chegou perto; mago conjurando revela a magia a quem o vê no campo de visão ou é o alvo. Descoberta entra como IDENTIFICADO.
- **Experimentos na bancada não descobrem nada.** Antes, cada experimento empurrava o glifo até identificado (brecha apontada no item 39).
- **Coluna da planilha:** gerada de `docs/PLANILHA_DESCOBERTA.md` por `tools/gen_discovery.py` (`DiscoveryColumns.java`).
- **Zona:** "Quando a zona acabar" dispara quando o conjurador sai/morre (com a zona ainda viva), quando a zona vence ao fechar o mundo, e ao reabrir se o conjurador já estiver presente. Se o conjurador não voltar a entrar no mundo, o fim fica salvo e espera ele.

Não resolvido (pergunta para Everton):
- A Hidra engole grimório caído (comportamento antigo mantido, o grimório volta quando ela morre). Isso conflita com "não pode ser destruído". Ver `docs/DECISIONS.md`.
- Zona com conjurador offline ao reabrir o mundo: dispara só quando ele voltar.
- Mensagem "círculo pequeno" para o lendário continua pendente (rodada 5, etapa 1).

## Rodada 5 (29 nov 2026), etapa 3: cristais e fragmentos

Números provisórios (em `ArcaneConfig`, todos com o nome abaixo):
- `crystalFragmentChance` = 0,2 (aprovado): chance de um cristal quebrado sem Toque de Seda soltar fragmento.
- `crystalFragmentRadius` = 8 blocos: raio em que fragmento no chão ou em moldura de item dá o bônus de perto.
- `crystalFragmentNearMultiplier` = 1,5 (regeneração de mana e poder, perto).
- `crystalFragmentCarryMultiplier` = 2,0 (regeneração de mana e poder, no inventário).
- `crystalExposureFallRate` = 4,0 (aprovado): a descida é 4× mais rápida que a subida.
- `crystalExposureWeaknessSeconds` = 300: Fraqueza I (esboço da rodada 4).
- `crystalExposurePoisonSeconds` = 900: envenenamento de zona 1 (esboço da rodada 4).
- `crystalExposureZoneStepSeconds` = 600: uma zona a mais a cada 10 min, até a zona 5.
- `crystalSilkZoneLoss` = 1: zonas que o Toque de Seda perde (teto 32× vira 16×).
- Taxa de envenenamento do fragmento por zona (constante `CrystalExposure.poisonRate`, não em config): zona 1 = 0,2 (só confunde, sem dano); cada zona acima soma 0,1. Escala igual à do cristal.

Decisões pequenas tomadas nesta etapa (Everton estava fora):
- **Contador em segundos:** sobe 1 s por segundo com fragmento perto ou no inventário, desce 4 s por segundo sem ele, nunca fica negativo e não tem teto (a zona para em 5). Largar o fragmento ou se afastar só muda o ritmo, não zera. Com isso a dúvida 3a da QA fica confirmada: Fraqueza aos 5 min desce a zero em 75 s.
- **"10 min para o efeito pleno":** a QA dá 10 min como referência de subida, mas os limiares (Fraqueza 5 min, zona 1 aos 15 min) são maiores que 10. Mantive os limiares literais e não criei um "efeito pleno" separado. Registrado em `docs/DECISIONS.md` (item 9).
- **Entidades que contam:** fragmento solto no chão (`ItemEntity`) e moldura de item (`ItemFrame`). Outras entidades não contam (a QA pede a pergunta em aberto; por ora, só esses dois).
- **Inventário:** conta o fragmento direto no inventário do jogador (inclui armadura e mão secundária). Fragmento dentro de shulker, bau ou barril não conta, porque é container.
- **Perto e inventário não somam:** vale o maior (no inventário ×2 vence perto ×1,5).
- **Poder:** o bônus entra em `environment.potencyMultiplier()` para quem conjura (jogador). Consequência: o poder também aumenta o tamanho de área, com o teto de `crystalAreaCap` (32). NPCs e bonecos não recebem o bônus.
- **Regeneração:** multiplicador transitório no `ManaState` (`fragmentMultiplier`), recalculado a cada segundo. Não é gravado.
- **Contador gravado** nos dados persistentes do jogador (sobrevive a sair do servidor).
- **Toque de Seda:** o cristal sai com a marca `arcane_silk` no item e, ao ser colocado, vira o estado `silk=true`. Esse cristal perde `crystalSilkZoneLoss` zonas tanto no multiplicador (teto 16×) quanto no envenenamento. Toque de Seda não solta fragmento. Cristal marcado quebrado sem Toque de Seda sai como ametista.
- **"Perde uma zona"** foi lido como: zona − 1 para multiplicador e envenenamento (a QA não separa os dois).
- **Textura provisória:** o item "Fragmento de Cristal de Mana" usa cópia da textura animada do cristal. Arte própria fica para depois. NÃO visto em jogo.

Não resolvido (pergunta para Everton):
- Confirmar os números acima, principalmente 20%, raio 8 e os limiares 5 e 15 min (ver `docs/DECISIONS.md`, item 9).
- Entidades não-container além da moldura e do chão (ex.: suporte de armadura com fragmento).
- Efeito de poder do fragmento sobre a área (item 9b em `docs/DECISIONS.md`).

## Rodada 5 (30 nov 2026), etapa 4: Reanimar Jogador, Corte e custo pelo valor final

Decisões pequenas tomadas sem Everton (ele está fora). As grandes estão em `docs/DECISIONS.md`, itens 17 a 19.

### Decisões pequenas
- **Reanimar Jogador** é um glifo novo (`revive`), separado do Reanimar Aliado (`reanimate`, só criaturas, sem mudança).
  Nome na bancada: "Reanimar Jogador". Categoria: efeito, nível 4, custo 6 (como o Reanimar Aliado).
- **Potência** ganhou uma marca interna (`power_gate`) que coloca no efeito anterior. O Reanimar só age se ela existir.
- **Alvo do Reanimar:** a morte de jogador mais recente, no mesmo mundo, dentro do raio e da janela, que ainda não foi
  desfeita. Uma vez por morte. Quem renasce sem ter sido desfeito tem o registro apagado.
- **Registro de mortes** (`PlayerDeaths`) fica só na memória: a janela é curta, e reiniciar o servidor cancela o feitiço.
- **Corte, alvo único:** o primeiro alvo da lista do motor (não o mais perto). Em blocos, o primeiro bloco.
- **Alcance:** cobrado com a mesma curva da Área (só sobe). Formas de área (Aura, Onda, Pilar, Barreira) não cobram de novo.
- **Reanimar sem Potência:** gasta a mana e não faz nada (escolha pequena; a alternativa, falhar sem mana, fica em aberto).

### Números provisórios (em `ArcaneConfig` ou no glifo)
| Número | Valor | Onde |
|---|---|---|
| Janela para reviver um jogador | 120 s | `reviveWindowSeconds` |
| Vida com que o jogador volta | 50% da máxima | `reviveHealthShare` |
| Custo do conjurador | metade da vida restante | fixo (QA) |
| Raio do Reanimar Jogador | 16 blocos (4 a 32) | glifo `revive` |
| Custo base do Reanimar Jogador | 6 de mana | glifo `revive` |
| Corte: dano por ponto de armadura do alvo | +5% | `cutArmorBonusPerPoint` |
| Corte: piso da escala pela vida | 25% do dano | `cutHealthFloor` |
| Corte: dano base e custo | 3 e 3 | glifo `cut` |
| Corte: fórmula | 3 × (1 + 0,05 × armadura) × max(0,25; vida ÷ vida máxima) | `CutEffectHandler.scaledDamage` |

## Rodada 5 (30 nov 2026), etapa 5: forma Chuva

Desenho em `docs/PROPOSTA_FORMA_CHUVA.md`, aprovado por Everton (QA item 8). Decisões grandes em `DECISIONS.md` (item 20).

### Números provisórios (em `ArcaneConfig` ou no glifo)
| Número | Valor | Onde |
|---|---|---|
| Raio do círculo | 5 blocos (3 a 10) | glifo `rainfall`, `radius` |
| Duração (segundos da zona) | 6 s (3 a 15) | glifo `rainfall`, `zone_seconds`; a Zona troca |
| Intervalo entre pulsos | 1 s, fixo (Zona não acelera) | glifo `rainfall`, `zone_interval` |
| Altura da nuvem acima do chão | 8 blocos (2 a 16); desce até 1 bloco abaixo do teto mais baixo acima do centro | `rainfallCloudHeight` |
| Altura da nuvem num ritual | 12 blocos (2 a 24) | `rainfallRitualCloudHeight` |
| Gotas no chão por pulso | até 3 | `rainfallDropsPerPulse` |
| Tempo molhado por gota (sem Fogo) | 100 ticks (5 s) | `rainfallWetTicks` |
| Blocos apagados ou regados por pulso | até 24 | `rainfallBlocksPerPulse` |
| Custo | Chuva 3 + efeitos × ×3,5 (curva de zona de 6 s) | `SpellLimits.zoneMultiplier` (ver DECISIONS 20) |

### Pequenas decisões
- Chuva com Fogo: a gota não molha nem apaga fogo. Sem Fogo, apaga e rega (ver DECISIONS 20).
- Quem conjura entra no alvo, como qualquer criatura debaixo da nuvem. Para se poupar, use Exceto Eu.
- Som de goteira: `rainfall_drop` (sintetizado, provisório; troque o `.ogg` mantendo o nome).
- Mensagem de falha sem chão: `message.arcane.rainfall.needs_ground`.

## Rodada 6, etapa 6: portão da Hidra e onda do Guardião

### Números provisórios
| Número | Valor | Onde | Motivo | Como medir |
|---|---|---|---|---|
| Raio da onda do Guardião | 32 blocos (4 a 128) | config `ruinWaveRadius` | Quem está perto lê o texto "O arcano do mundo foi desbalanceado" | Morrer o Guardião com um jogador a 20 e outro a 50 blocos: só o de 20 lê |
| Dureza dos selos abertos | 12 (a de antes do portão) | `HydraSealBlock` (getDestroyProgress; dureza não muda) | "Vida" do selo: a picareta leva o mesmo tempo de antes | Quebrar um selo aberto com diamante e comparar com o tempo antigo |
| Janela de vulnerabilidade do Guardião | 8 s ×1,5 (já existia, não mudou) | JSON `guardians/frost_warden.json` | Nada novo | Boneco e Guardião |

### Decisões pequenas que tomei
- **Portão do mundo, não do jogador.** Um Guardião morto por qualquer jogador abre o portão para todos. Motivo: os covis ficam longe das ruínas e o portão é um estado do mundo (`HydraLairs`, salvo no mundo).
- **Onda libera todos os covis.** A liberação é global; a onda mostra o visual também em cada covil carregado (quem está a até 96 blocos vê). Sem dano em lugar nenhum.
- **Só o primeiro Guardião conta.** Guardiões mortos depois não repetem a onda nem mudam nada.
- **Explosões não quebram selos.** A resistência de explosão (3.6M) fica como estava; a liberação vale para mineração e magia (a magia de escavar já ignora dureza acima de 5, e a Aniquilação pula a resistência alta).
- **Telecinese não move selo fechado.** Senão mover o selo contaria como selo quebrado.
- **Desafio direto.** O único caminho é `/arcane hydra`; ele é recusado antes do portão, com mensagem no chat do comando.
- **Mensagem de recusa do portão:** `message.arcane.hydra.gate` (barra de ação), `message.arcane.ruin_wave` (chat).

## Restaurar híbrido (etapa 7, 30 nov 2026): números e decisões pequenas
Decisão grande (regeneração pela seed, nível reserva) em `docs/DECISIONS.md` item 22.

### Números provisórios (em `ArcaneConfig`)
- `restoreScratchChunks` = 256 (16 a 4.096): chunks que o nível reserva guarda antes de ser reconstruído do zero. Memória estimada: dezenas de KB por chunk.
- Os demais números do Restaurar não mudaram: `restoreWindowSeconds` (120 s), `restoreMaxBlocksPerCast` (1.024), `restoreBlocksPerTick` (6), `restoreJournalCap` (4.096, agora só para construções de jogador), `restoreManaPerBlock` (0,3).

### Decisões pequenas que tomei
- **Teto por conjuração** vale para o total (diário mais natural): uma conjuração recompõe no máximo `restoreMaxBlocksPerCast`, mesmo que o terreno natural não tenha teto de quantidade. Assim o custo de mana por bloco continua valendo para crateras.
- **Terreno natural expira** com a mesma janela de 120 s. Sem limite de quantidade, mas com validade (a cratera de raio 16 fica restaurável por 2 minutos).
- **Lugar com algo substituível** (ar, fogo, água, grama alta, neve em camada) recebe o bloco natural de volta; qualquer outro bloco no lugar impede a volta (mesma regra do diário, que compara com o estado de depois).
- **Eco do Passado** mostra também o terreno natural destruído (o brilho dourado).
- **Diário salvo com o mundo** (`data/arcane_restore_journal.dat`) guarda agora também as posições naturais (`natural`, pares posição e tick, sem teto).
- **Blocos que o mod põe por código** (ruínas, covis, câmaras) contam como construção de jogador: vão para o diário.
- **Nível reserva** usa pasta temporária do sistema (`arcane-restore-*`), apagada ao parar o servidor.

### Lacunas que não foram verificadas
- O custo real da primeira geração de um chunk num servidor com jogadores (não medido em carga; só nos GameTests).
- Se as ruínas e covis que o mod põe por código voltariam iguais: não voltam como natural (ver acima).

## Correções do teste em jogo de 30 nov (sessão 1, 3 dez)

### Números provisórios (em `ArcaneConfig`)
- `restoreNaturalMaxBlocksPerCast` = 32.768: teto de blocos de terreno natural por conjuração do Restaurar (o de construções continua 1.024).
- `restoreManaPerNaturalBlock` = 0,01: mana por bloco natural recolocado (construções continuam 0,3). Esfera de raio 16 ≈ 170 de mana.
- `restoreNaturalBlocksPerTick` = 128: blocos naturais recolocados por tick (construções continuam 6).
- `restoreUnclassifiedCap` = 262.144: destruições guardadas enquanto o terreno original do chunk carrega.

### Decisões pequenas
- Carinho: só corações (5 partículas), sem cura; custo 2 mantido. Pergunta: baixar para 1, já que é só visual?
- Dispel no mundo: pega os blocos e pontos alvo da forma (Toque, Raio, Projétil, Aura, Pilar...). Não pega o bloco sob os pés de uma criatura alvo.
- Desenho desarmado aparece em cinza (cor do decalque) até voltar.
- Grimório caído recolhido por outro jogador: inventário cheio recusa (o livro fica no chão). O dono online recebe o aviso "roubado por".

## Revamp visual (8 dez 2026)

Decisões pequenas do corte (análise Opus). Números provisórios, em `ArcaneConfig` ou constantes nomeadas.
- Regra `cutscenes` ligada por padrão, fora dos 3 perfis; opção do cliente `cutscenes` também ligada.
- Cutscene: até 2,5 s, sem travar a entrada; cancela com movimento ou dano; não toca em quem não conjurou nem em espectador.
- Pulso: cresce em cerca de 1,2 s e apaga em cerca de 1,5 s; cor do elemento do Eco; orçamento de 1.500 arestas por quadro.
- Vapor: família `mist` nova em vez de recolorir a água.
- Chuva: riscos de chuva gerados no cliente (sem custo de rede por gota); o servidor manda só início e fim.
- Chuva (F4), números provisórios em `RainCloudShape` (todos NÃO vistos em jogo): nuvem forma em 20 ticks e dissolve em 24; puffs de névoa (`mist`) 2 por bloco de raio (4 a 48, pela qualidade), renascem a cada 40 ticks e param 40 ticks antes do fim, escala 1,3 por bloco de raio (4 a 14); riscos de chuva 0,45 por bloco² por tick (teto 48 e `fxMaxParticlesPerCast / 8`), queda de 0,85 a 1,25 blocos/tick, comprimento de 0,9 a 1,6, largura 0,05; respingo em 30% dos riscos que tocam o chão; disco escuro na base (alfa 0,26 no centro, 0 na borda). Até 4 nuvens por cliente, nenhuma gerada a mais de 96 blocos.
- Chuva (F4): o início sai na conjuração (gatilho que não é `zone_tick` nem `zone_end`); o fim sai de `Zones.finish` para todos da dimensão; o cliente já dissolve sozinho pela duração. Quem entra no alcance depois do início não vê a nuvem (aceito). O som `rainfall_drop` por pulso continua; sem som novo nesta fase (chuva contínua fica pendente).
- Pulso de bordas (F5, geometria), números provisórios em `PulseMath` e `EdgePulseRenderer` (todos NÃO vistos em jogo): anel cresce em 24 ticks (1,2 s, curva suave que sai rápido e chega devagar) e apaga de 12 a 30 ticks (1,5 s); meia largura da faixa 0,08 por bloco de raio (0,45 a 1,6); disco fino atrás do anel com rastro de 0,35 por bloco de raio (2 a 8), alfa 0,16, 6 linhas até 3 rastros atrás; torus com corpo macio (alfa 0,35) e núcleo fino (30% da faixa, 50% branco, alfa 0,9). Arestas: acendem quando a frente passa pelo centro da célula, apagam em 40 ticks (2 s, curva quadrática), alfa 0,85 no canto e 40% no meio, largura 0,03 mais 0,004 por bloco de distância (até 0,14). Orçamento: 1.500 arestas por quadro (as mais recentes), reduzido pela qualidade de `FxSettings` (de 25% a 100%, nunca acima de 1.500); segmentos do anel 24 a 72 pela qualidade; até 3 pulsos vivos; "reduzir clarões" corta tudo pela metade. O servidor manda ao conjurador: origem (peito), raio (4 a 32), cor e cor secundária do elemento (Eco é `sound`), bloco base e até 700 pontos de 4 bytes (dx, dy, dz, máscara das 6 faces com parede). Mecânica do Eco intocada (mesmo sorteio, mesmos pontos, mesmo som); só sai a partícula `GLOW`. Pontos fora do raio (o Eco revela um cubo) acendem quando o anel termina de crescer. O contorno por post (Sobel) e a varredura do cliente para as faces expostas à vista (fallback) ficam para a F6.
- Fragmento: textura própria, cobertura de 40 a 55% (ficou em 44%); o modelo `item/generated` fica.
- "Reduzir clarões" corta o post do pulso pela metade e tira o flash da cutscene.
- Em terceira pessoa, o pulso mede a distância da câmera (erro aceito).
- Pulso de bordas (F6, contorno por post), números provisórios em `ArcanePost` (todos NÃO vistos em jogo; o GLSL espelha as constantes e o `ArcanePostAssetsTest` confere): mesmos pesos do disco da geometria para rastro e faixa (`PulseMath.TRAIL_WEIGHT` 0,7 e `BAND_WEIGHT` 0,5, agora em `PulseMath.ringMask`, usados pela geometria e pelo shader); Sobel 3x3 na profundidade linear dividido pela distância (mínimo `MIN_Z` 0,5 bloco), borda entre `EDGE_LO` 0,06 e `EDGE_HI` 0,22 (smoothstep); ganho `EDGE_GAIN` 1,4 sobre a cena, brilho com `EDGE_WHITE` 35% de branco sobre a cor do elemento; pixel de céu (profundidade >= `SKY_DEPTH` 0,9999) não recebe contorno; o post só entra com alfa do anel > 0,01 e raio > 0,3 (mesmos pisos da geometria). "Reduzir clarões" multiplica a intensidade por 0,5 (`PulseMath.REDUCED_FLASH_INTENSITY`). Faixa e rastro vêm de `PulseMath.bandHalfWidth` e `trailLength` (mesmas contas da geometria). O post desenha só o pulso mais recente (a geometria desenha até 3).
- Pulso (F6), correção da análise: o `PostChain` do 1.20.1 NÃO tem `setUniform(String, float)`. Os uniforms escalares são ajustados por `ArcanePostChain` (subclasse que guarda cada `PostPass` devolvido por `addPass`, chamado pelo construtor da superclasse, e usa `PostPass.getEffect().getUniform(nome).set(float)`): tudo API pública, sem access transformer e sem reflexão. O centro do anel é levado ao espaço da câmera pela matriz do evento (três escalares `CenterX/Y/Z`), então a distância é até o ponto real do pulso: **em terceira pessoa o post NÃO tem o erro de 4 blocos** (a análise supunha distância da câmera). O contorno por Sobel acende também rampas oblíquas (chão visto de raspão) quando a variação de profundidade por pixel passa do limite; se ficar poluído, o caminho é subir `EDGE_LO` ou trocar o Sobel por um laplaciano da profundidade inversa (decisão de estética, fica para depois de ver em jogo).
- Cutscene (F7), números provisórios (todos NÃO vistos em jogo): duração 50 ticks (2,5 s, o teto; `S2CCutscenePacket.MAX_TICKS`, `Cutscenes.TICKS`; o decodificador prende de 1 a 50). Quadros-chave em `CutsceneTrack.DEFAULT` (curva suave 3t²-2t³ entre eles): faixas pretas entram até 12% da cena, FOV 1,00 → 0,90 → 0,88 → 0,93 (até 70%) → 1,08 (85%) → 1,00, faixas saem nos últimos 15%; clarão de 0 a 1 só na entrada (pico em 12%, some em 22%), alfa máximo 0,45 (`FLASH_ALPHA`) em branco-violeta; altura de cada faixa 12% da tela (`BAR_HEIGHT_FRACTION`); FOV aceito entre 0,5x e 1,5x. "Reduzir clarões" corta só o clarão (faixas e FOV ficam). Cancela por: tecla de movimento (frente, trás, esquerda, direita, pulo, agachar, correr) apertada **de novo** depois do início (quem já vinha andando ao conjurar não cancela sem querer; soltar e apertar outra vez cancela), perda de vida ou absorção, abrir qualquer tela, ou a opção `cutscenes` desligada. Se já há uma cutscene em curso, o novo início é ignorado (um feitiço com dois originais mostra só a primeira). Mão e toda a HUD somem (inclusive as camadas do Arcane), menos a camada da própria cutscene. Retroceder manda a cutscene uma vez só, mesmo atingindo várias criaturas. Quem recebe: só o conjurador, se for jogador conectado e não espectador, o glifo for da família `original` (lida do registro, hoje 7) e a regra `cutscenes` do mundo estiver ligada; mobs que conjuram um original não mandam nada. **Sem movimento de câmera** (sem access transformer; pergunta aberta (a)): só enquadramento (faixas, FOV, clarão), a mesma trilha para os 7 glifos (enquadramento por glifo, como câmera baixa na Inversão ou olhando o céu no Eclipse, fica para depois de ver em jogo).

- Sombra Brincalhona (entrega 1 dos modelos), números provisórios, todos NÃO vistos em jogo, em `ShadowMotion` e `PlayfulShadowRenderer`: bichinho de 10 px de altura com `SHADOW_SCALE` 1,2 (cerca de 0,75 bloco); sobe do chão em 8 ticks, orbita o alvo a 0,9 bloco de raio e 0,15 rad/tick (a mesma órbita da partícula antiga), pula a cada 12 ticks com altura de `|sin|` x 0,35 bloco e achata a 72% ao pousar (alarga a 118%), pisca a cada 60 ticks (5 ticks, olhos até 10% da altura), orelhas e cauda balançam (0,30 e 0,50 rad), olha para o alvo 18 de cada 60 ticks e para onde anda no resto; nos últimos 10 ticks achata a 12% da altura, alarga a 135% e afunda 0,25 bloco. Corpo translúcido (alfa 0,9) na cor do elemento clareada em 45% de branco (a textura é cinza-violeta neutra), olhos emissivos com 60% de branco. Cor = elemento da magia (o glifo é `shadow`; sem elemento próprio, Vazio). Servidor: um pacote por ativação, só reenvia se o novo fim passar o atual em 20 ticks ou mais (`PLAYFUL_SHADOW_RENEW_TICKS`); duração do glifo (padrão 600, teto 2400); vai a quem rastreia o alvo e ao próprio alvo. Quem entra no alcance depois do início não vê (igual à Chuva). Se a entidade sai do alcance de rastreio, a sombra some e não volta. Sem som novo. Até 64 sombras por cliente, nenhuma desenhada a mais de 64 blocos. Textura 32x32 gerada por `tools/gen_model_textures.py` a partir do JSON do Blockbench; modelo em `assets/arcane/models/entity/playful_shadow.json`.

- Boneco de Treino como poste (entrega 2 dos modelos), números provisórios, todos NÃO vistos em jogo, em `TrainingPlates`, `TrainingPostModel` e `ArcaneDummyRenderer`: pergunta (d) respondida com o **poste** (madeira, cabeça redonda de lona, barra transversal); o Everton pode trocar por alvo ou pilar rúnico. 30 px de altura (hitbox 1,95 bloco = 31,2 px; a entidade e a hitbox não mudaram), barra de 16 px (mais larga que os 9,6 px da hitbox, só visual). Placas cumulativas pelo nível de armadura (o cálculo existente, `armorTier()`): ferro = peito; diamante soma os ombros; netherita soma o elmo (`ModelPart.visible`). Cores provisórias das placas (`TrainingPlates.TINT`): ferro `0xD8D8D8`, diamante `0x6FE6DD`, netherita `0x4D4248`; a textura da placa é cinza neutro e a cor é multiplicada no render (segunda passada; a madeira sai sem tinta). Balanço ao apanhar: `HURT_WOBBLE_DEGREES` 8 graus em Z, pivô nos pés, curva `sin(hurtTime/hurtDuration * pi)`. Sombra no chão de 0,45 bloco. Desvio da análise: a faixa Z da cabeça (`head_round_z`) tem 23,5 a 27,5 em Y (e não 23 a 28) para não brigar de profundidade com o topo e o fundo da faixa X; ombros com `inflate` 0,2 e elmo com 0,1 pelo mesmo motivo (a ponta da barra e a face da cabeça são coplanares). A textura antiga `textures/entity/training_dummy.png` (corpo humanoide) saiu; a textura do item não mudou. Textura 64x64 por `tools/gen_model_textures.py` (madeira com veio, lona com costura, metal com rebites).

**Perguntas abertas ao Everton:** (a) pode usar access transformer para mover a câmera na cutscene? (b) pode baixar Embeddium e Oculus só para teste em dev? (c) o pulso deve valer também para Sentir e Revelar? (d) estética final do boneco de treino (respondida provisoriamente com o poste: confirma ou troca por alvo ou pilar rúnico?)

- Sentinela de Cristal: o modelo e as animações do Blockbench (`crystal_sentinel`: idle, cast, shield, death) já estão importados, mas **não existe criatura**. Quer um guardião novo com ela (conjura e tem escudo)? Sem a resposta, só o modelo fica pronto. Rastejador de Pedra (aprovado): vida 30, dano 4, velocidade 0,3, armadura 4, hitbox 1,2 x 0,9 em `StoneCrawlers` (provisórios, a confirmar); não nasce sozinho nas ruínas ainda.
- Hitbox do Guardião de Ruína: o modelo novo tem cerca de 3,3 blocos de altura na escala atual e a hitbox continua 0,7 x 2,1 (não mexi: regra de jogo). Quer aumentar a hitbox para acompanhar o modelo?

- Revisão das decisões (9 dez): as perguntas abertas que o Everton ainda não respondeu estão numa tabela única em `docs/REVISAO_DECISOES_9DEZ.md` (Chuva lendário 60 s, som da Chuva, afinidades da Hidra por cabeça, câmera da cutscene, pulso em Sentir/Revelar, jars do Embeddium/Oculus, conhecimento no jogador, mensagem do círculo pequeno, Corte A/B/C, hitbox do Guardião, Sentinela e Rastejador).
