"""Tabela unica dos glifos do mod Arcane.

Fonte de: data/arcane/glyphs/*.json, nomes/descricoes nos arquivos de idioma e icones
(textura 16x16 com simbolo 8x8). Edite aqui e rode:  python tools/gen_glyphs.py

Campos:
  cat      form | effect | filter | modifier | condition | activator
  cost     mana base
  params   {nome: (padrao, minimo, maximo, tipo)}  (o servidor limita os valores a este intervalo)
  magnitude  parametros que o potencial ambiental (cristal) e a precisao amplificam
  scope    escopo do modificador (ver ModifierScope)
  comp     composicao (so formas: max 1, posicao inicial)
  pt / en  (nome, descricao)
  icon     8 linhas de 8 caracteres; '#' acende o pixel
"""

G = {}


def glyph(gid, cat, cost, pt, en, icon, params=None, magnitude=None, scope=None, comp=None, tier=1, ritual=0, components=None):
    G[gid] = dict(cat=cat, cost=cost, pt=pt, en=en, icon=icon, params=params or {}, magnitude=magnitude or [],
                  scope=scope, comp=comp, tier=tier, ritual=ritual, components=components or [])


FORM_COMP = {"max_per_inscription": 1, "position": "start"}

# ------------------------------------------------------------------ FORMAS
glyph("self", "form", 1,
      ("Eu", "Forma: o feitiço acontece em você."),
      ("Self", "Form: the spell happens on you."),
      ["..####..", ".#....#.", "#..##..#", "#.#..#.#", "#.#..#.#", "#..##..#", ".#....#.", "..####.."], comp=FORM_COMP)
glyph("touch", "form", 2,
      ("Toque", "Forma: contato. Afeta o que você toca bem perto (3 blocos). O contato deixa os efeitos 25% mais fortes, e ao tocar uma criatura a mão chega também ao bloco logo atrás dela. Sem alvo ao alcance, a magia falha e não gasta mana."),
      ("Touch", "Form: contact. Affects whatever you touch up close (3 blocks). Contact makes the effects 25% stronger, and touching a creature also reaches the block right behind it. With no target in reach, the spell fails and costs no mana."),
      ["..#.#...", "..#.#.#.", "..#.#.#.", "#.#####.", "#######.", ".######.", "..####..", "..####.."],
      params={"range": (3.0, 1.0, 6.0, "float")}, comp=FORM_COMP)
glyph("projectile", "form", 3,
      ("Projétil", "Forma: dispara uma carga que voa e aplica o feitiço onde acertar (criatura ou bloco). Pode errar; se não acertar nada em 10 s, detona onde estiver."),
      ("Projectile", "Form: fires a charge that flies and applies the spell where it lands (creature or block). It can miss; if it hits nothing in 10 s, it detonates where it is."),
      ["........", "....#...", "....##..", "########", "########", "....##..", "....#...", "........"],
      params={"speed": (1.5, 0.5, 3.0, "float")}, magnitude=["speed"], comp=FORM_COMP)
glyph("ray", "form", 3,
      ("Raio", "Forma: um feixe instantâneo que acerta agora a primeira criatura ou bloco na mira, a qualquer distância (reduza o alcance para limitar). No ar vazio não faz nada: a magia falha sem gastar mana."),
      ("Ray", "Form: an instant beam that hits the first creature or block you aim at right now, at any distance (lower the range to limit it). On thin air it does nothing: the spell fails without spending mana."),
      ["......##", "....###.", "...###..", "..###...", ".###....", "###.....", "##......", "#......."],
      params={"range": (48.0, 4.0, 48.0, "float")}, comp=FORM_COMP)
glyph("aura", "form", 4,
      ("Aura", "Forma: afeta todas as criaturas ao seu redor (menos você)."),
      ("Aura", "Form: affects every creature around you (except you)."),
      ["#..##..#", ".#.##.#.", "..####..", "########", "########", "..####..", ".#.##.#.", "#..##..#"],
      params={"radius": (5.0, 2.0, 12.0, "float")}, comp=FORM_COMP)

# ------------------------------------------------------------------ EFEITOS
glyph("damage", "effect", 2,
      ("Dano", "Efeito: fere o alvo. A criatura atingida passa a perseguir você."),
      ("Damage", "Effect: hurts the target. The creature will turn on you."),
      ["#......#", ".#....#.", "..#..#..", "...##...", "...##...", "..#..#..", ".#....#.", "#......#"],
      params={"amount": (4.0, 1.0, 20.0, "float")}, magnitude=["amount"])
glyph("fire", "effect", 2,
      ("Fogo", "Efeito: incendeia criaturas. Em blocos, nada acontece (use Incendiar)."),
      ("Fire", "Effect: sets creatures ablaze. Does nothing to blocks (use Ignite)."),
      ["...#....", "...##...", "..###.#.", ".#####..", ".######.", "########", ".######.", "..####.."],
      params={"duration": (60.0, 20.0, 200.0, "int")}, magnitude=["duration"])
glyph("push", "effect", 2,
      ("Empurrão", "Efeito: arremessa o alvo para longe de você. Em si mesmo, é um impulso para a frente."),
      ("Push", "Effect: knocks the target away from you. On yourself, it is a forward dash."),
      ["#...#...", ".#...#..", "..#...#.", "...#...#", "...#...#", "..#...#.", ".#...#..", "#...#..."],
      params={"strength": (1.0, 0.3, 3.0, "float")}, magnitude=["strength"])
glyph("heal", "effect", 3,
      ("Cura", "Efeito: recupera vida do alvo."),
      ("Heal", "Effect: restores the target's health."),
      ["...##...", "...##...", "...##...", "########", "########", "...##...", "...##...", "...##..."],
      params={"amount": (4.0, 1.0, 20.0, "float")}, magnitude=["amount"])
glyph("slow", "effect", 2,
      ("Lentidão", "Efeito: o alvo anda devagar por um tempo."),
      ("Slow", "Effect: the target moves slowly for a while."),
      ["#..##..#", ".#.##.#.", "..####..", "###..###", "###..###", "..####..", ".#.##.#.", "#..##..#"],
      params={"duration": (100.0, 20.0, 600.0, "int"), "level": (1.0, 0.0, 3.0, "int")}, magnitude=["duration"])
glyph("poison", "effect", 2,
      ("Veneno", "Efeito: envenena o alvo, ferindo-o aos poucos (não mata)."),
      ("Poison", "Effect: poisons the target, wearing it down (never kills)."),
      ["...##...", "..####..", ".######.", ".#.##.#.", ".######.", "..#..#..", "..####..", "...##..."],
      params={"duration": (100.0, 20.0, 400.0, "int"), "level": (0.0, 0.0, 2.0, "int")}, magnitude=["duration"])
glyph("speed", "effect", 2,
      ("Velocidade", "Efeito: o alvo corre mais rápido por um tempo."),
      ("Speed", "Effect: the target runs faster for a while."),
      ["#.......", "##......", "###..#..", "####.##.", "#####.##", "######.#", "..####.#", "....##.#"],
      params={"duration": (200.0, 20.0, 1200.0, "int"), "level": (1.0, 0.0, 3.0, "int")}, magnitude=["duration"])
glyph("levitate", "effect", 2,
      ("Levitação", "Efeito: o alvo flutua para cima por poucos segundos."),
      ("Levitate", "Effect: the target floats upward for a few seconds."),
      ["...##...", "..####..", ".######.", "...##...", "...##...", "........", ".######.", "........"],
      params={"duration": (40.0, 10.0, 200.0, "int")}, magnitude=["duration"])
glyph("shield", "effect", 3,
      ("Escudo", "Efeito: concede corações de absorção ao alvo."),
      ("Shield", "Effect: grants absorption hearts to the target."),
      [".######.", "########", "##.##.##", "##.##.##", "##.##.##", ".######.", "..####..", "...##..."],
      params={"duration": (600.0, 100.0, 2400.0, "int"), "level": (1.0, 0.0, 4.0, "int")}, magnitude=["duration"])
glyph("thunder", "effect", 6,
      ("Trovão", "Efeito: um raio cai sobre o alvo. Cuidado: o fogo se espalha."),
      ("Thunder", "Effect: a lightning bolt strikes the target. Beware of the fire."),
      ["...###..", "..###...", ".###....", "#######.", "...###..", "..###...", ".##.....", "##......"])
glyph("explode", "effect", 6,
      ("Explosão", "Efeito: explode no alvo sem destruir blocos. Fere quem estiver perto, inclusive você."),
      ("Explosion", "Effect: explodes at the target without breaking blocks. Hurts everyone nearby, you included."),
      ["#..#..#.", "..#.#...", ".#.#.#.#", "#.###.#.", "..###...", "#.###.#.", ".#.#.#.#", "#..#..#."],
      params={"radius": (2.0, 1.0, 6.0, "float")})
glyph("blink", "effect", 3,
      ("Salto", "Efeito: você é teleportado para o ponto que está mirando."),
      ("Blink", "Effect: you teleport to the spot you are aiming at."),
      ["#.#.....", ".#.#....", "..#.#...", "...#.#..", "...#.#..", "..#.#...", ".#.#....", "#.#....."],
      params={"distance": (8.0, 2.0, 24.0, "float")})
glyph("ignite", "effect", 2,
      ("Incendiar", "Efeito: acende fogo no bloco alvo, se houver espaço livre acima."),
      ("Ignite", "Effect: lights a fire on the target block, if there is free space above."),
      ["...#....", "..##....", ".###.#..", ".####.#.", ".#####.#", "########", "########", "########"])
glyph("dig", "effect", 3,
      ("Escavar", "Efeito: quebra o bloco alvo se for mole (terra, areia, madeira, pedra comum). Não quebra baús."),
      ("Dig", "Effect: breaks the target block if it is soft (dirt, sand, wood, plain stone). Never breaks chests."),
      ["..#####.", ".#....#.", "......##", "....#.##", "...#..#.", "..#.....", ".#......", "#......."],
      params={"power": (2.0, 0.5, 5.0, "float")})

# ------------------------------------------------------------------ NAO-COMBATE (utilidade)
glyph("grow", "effect", 2,
      ("Crescer", "Efeito: as plantas em volta do alvo crescem como com farinha de osso (raio 3; força = quantas doses)."),
      ("Grow", "Effect: plants around the target grow as if bone-mealed (radius 3; strength = how many doses)."),
      ["...##...", "..#..#..", "...##...", "#..##..#", ".#.##.#.", "..####..", "...##...", ".######."],
      params={"radius": (3.0, 1.0, 16.0, "float"), "strength": (2.0, 1.0, 8.0, "int")}, magnitude=["radius"])
glyph("light", "effect", 1,
      ("Luz", "Efeito: acende uma luz invisível no ponto mirado (ou acima da criatura). Duração 0 = para sempre."),
      ("Light", "Effect: lights an invisible light at the aimed spot (or above the creature). Duration 0 = forever."),
      ["...##...", "#..##..#", ".#....#.", "...##...", "..####..", "...##...", ".#....#.", "#..##..#"],
      params={"duration": (2400.0, 0.0, 72000.0, "int"), "brightness": (15.0, 1.0, 15.0, "int")}, magnitude=["duration"])
glyph("water_walk", "effect", 2,
      ("Andar na Água", "Efeito: a superfície da água sustenta o alvo como chão. Agachar afunda."),
      ("Water Walk", "Effect: the water surface holds the target like ground. Sneak to sink."),
      ["...##...", "..####..", "...##...", "..#..#..", "........", "#.#.#.#.", ".#.#.#.#", "........"],
      params={"duration": (1200.0, 20.0, 24000.0, "int")}, magnitude=["duration"])
glyph("breathe", "effect", 2,
      ("Respirar", "Efeito: o alvo respira debaixo d'água por um tempo."),
      ("Breathe", "Effect: the target breathes underwater for a while."),
      ["..###...", ".#...#..", ".#...#..", "..###...", "....#.#.", ".....#..", "...#..#.", "....#..."],
      params={"duration": (1200.0, 20.0, 24000.0, "int")}, magnitude=["duration"])
glyph("night_eye", "effect", 2,
      ("Olhos Noturnos", "Efeito: o alvo enxerga no escuro por um tempo."),
      ("Night Eyes", "Effect: the target sees in the dark for a while."),
      ["........", "..####..", ".#....#.", "#..##..#", "#..##..#", ".#....#.", "..####..", "........"],
      params={"duration": (2400.0, 20.0, 24000.0, "int")}, magnitude=["duration"])
glyph("feather", "effect", 1,
      ("Pena", "Efeito: o alvo cai devagar como uma pena, sem dano de queda."),
      ("Feather", "Effect: the target falls slowly like a feather, with no fall damage."),
      [".....##.", "....###.", "...###..", "..###...", ".###....", ".##.....", "#.......", "........"],
      params={"duration": (600.0, 20.0, 24000.0, "int")}, magnitude=["duration"])

# ------------------------------------------------------------------ ORIGINAIS (so das Hidras; tier 5 nao sai em bau)
glyph("time_stop", "effect", 40,
      ("Parar o Tempo", "Original: o tempo para numa esfera (raio 16). Criaturas, projéteis e blocos caindo congelam; só você se move."),
      ("Time Stop", "Original: time stops in a sphere (radius 16). Creatures, projectiles and falling blocks freeze; only you move."),
      ["########", "#......#", ".#....#.", "..#..#..", "..#..#..", ".#.##.#.", "#.####.#", "########"],
      params={"radius": (16.0, 4.0, 64.0, "float"), "duration": (100.0, 20.0, 600.0, "int")}, magnitude=["radius", "duration"], tier=5)
glyph("rewind", "effect", 30,
      ("Retroceder", "Original: o alvo (ou você) volta para onde estava, com a vida que tinha, há até 10 segundos. Apaga fogo e males."),
      ("Rewind", "Original: the target (or you) returns to where it was, with the health it had, up to 10 seconds ago. Clears fire and ailments."),
      ["..####..", ".#....#.", "#..#...#", "#..#...#", "#..###.#", "#......#", ".#....#.", "#.####.."],
      params={"seconds": (10.0, 1.0, 10.0, "int")}, tier=5)
glyph("space_collapse", "effect", 45,
      ("Colapso Espacial", "Original: o espaço se dobra. Toda criatura no raio (24) é arrancada até o ponto e esmagada."),
      ("Space Collapse", "Original: space folds. Every creature in the radius (24) is torn to the point and crushed."),
      ["#......#", ".#....#.", "..#..#..", "...##...", "...##...", "..#..#..", ".#....#.", "#......#"],
      params={"radius": (24.0, 4.0, 64.0, "float"), "damage": (14.0, 1.0, 60.0, "float")}, magnitude=["radius", "damage"], tier=5)
glyph("annihilate", "effect", 50,
      ("Aniquilação", "Original: apaga da existência uma esfera de blocos (raio 10) e fere tudo dentro. Rocha-mãe e baús resistem."),
      ("Annihilate", "Original: erases a sphere of blocks from existence (radius 10) and wounds everything inside. Bedrock and chests resist."),
      ["..####..", ".#.##.#.", "#..##..#", "########", "########", "#..##..#", ".#.##.#.", "..####.."],
      params={"radius": (10.0, 2.0, 48.0, "float"), "damage": (30.0, 1.0, 100.0, "float")}, magnitude=["radius", "damage"], tier=5)
glyph("eclipse", "effect", 35,
      ("Eclipse", "Original: a noite e a tempestade chegam na hora, e raios caem sobre até 12 monstros em volta (raio 64)."),
      ("Eclipse", "Original: night and storm fall at once, and lightning strikes up to 12 monsters around (radius 64)."),
      ["..####..", ".######.", "####..##", "###....#", "###....#", "####..##", ".######.", "..####.."],
      params={"radius": (64.0, 8.0, 96.0, "float")}, tier=5)
glyph("genesis", "effect", 40,
      ("Gênese", "Original: cura total, limpa os males e protege todos os jogadores e criaturas pacíficas no raio (24), e a terra floresce."),
      ("Genesis", "Original: full healing, cures ailments and shields every player and peaceful creature in the radius (24), and the land blooms."),
      ["...##...", "..####..", ".##..##.", "##.##.##", "##.##.##", ".##..##.", "..####..", "...##..."],
      params={"radius": (24.0, 4.0, 64.0, "float")}, magnitude=["radius"], tier=5)
glyph("gravity_inversion", "effect", 40,
      ("Inversão da Gravidade", "Original: a gravidade se inverte no raio (20): tudo sobe com força e despenca quando acaba. Projéteis viram para cima."),
      ("Gravity Inversion", "Original: gravity flips in the radius (20): everything rises hard and plummets when it ends. Projectiles turn upward."),
      ["...##...", "..####..", ".######.", "...##...", "...##...", ".######.", "..####..", "...##..."],
      params={"radius": (20.0, 4.0, 64.0, "float"), "duration": (80.0, 20.0, 600.0, "int")}, magnitude=["radius", "duration"], tier=5)

# ------------------------------------------------------------------ FILTROS
glyph("hostile", "filter", 1,
      ("Hostis", "Filtro: só afeta criaturas hostis."),
      ("Hostile", "Filter: only affects hostile creatures."),
      ["#......#", "##....##", ".######.", ".#.##.#.", ".######.", "..#..#..", "..####..", "........"])
glyph("self_filter", "filter", 0,
      ("Somente Eu", "Filtro: restringe o efeito a você."),
      ("Only Me", "Filter: restricts the effect to you."),
      [".######.", "#......#", "#..##..#", "#.####.#", "#.####.#", "#..##..#", "#......#", ".######."])
glyph("blocks", "filter", 1,
      ("Blocos", "Filtro: mira blocos em vez de criaturas."),
      ("Blocks", "Filter: targets blocks instead of creatures."),
      ["########", "#..#...#", "#..#...#", "########", "#...#..#", "#...#..#", "########", "........"])
glyph("players", "filter", 1,
      ("Jogadores", "Filtro: só afeta jogadores."),
      ("Players", "Filter: only affects players."),
      ["..####..", "..####..", "..####..", ".######.", "#.####.#", "..#..#..", "..#..#..", "..#..#.."])
glyph("animals", "filter", 1,
      ("Animais", "Filtro: só afeta animais."),
      ("Animals", "Filter: only affects animals."),
      ["#.#..#.#", "#.#..#.#", "..####..", ".######.", "########", "########", ".#....#.", ".#....#."])
glyph("undead", "filter", 1,
      ("Mortos-vivos", "Filtro: só afeta mortos-vivos (zumbis, esqueletos...)."),
      ("Undead", "Filter: only affects the undead (zombies, skeletons...)."),
      [".######.", "########", "#.####.#", "#.#..#.#", "########", "..####..", "..#..#..", "..####.."])
glyph("not_self", "filter", 0,
      ("Exceto Eu", "Filtro: tira você do alvo."),
      ("Not Me", "Filter: removes you from the targets."),
      [".######.", "#......#", "#.....##", "#....#.#", "#...#..#", "#..#...#", "##.....#", ".######."])
glyph("nearest", "filter", 1,
      ("Mais Próximo", "Filtro: logo depois da forma, a forma mira sozinha a criatura viva mais perto de você (Raio, Toque, Foco e Projétil apontam para ela; o Pilar assenta sob ela; Aura e Onda só a atingem). Depois de outro filtro, só fica a mais perto entre as já atingidas."),
      ("Nearest", "Filter: right after the form, the form aims by itself at the living creature closest to you (Ray, Touch, Focus and Projectile point at it; Pillar settles under it; Aura and Wave hit only it). After another filter, it only keeps the closest of those already hit."),
      ["...##...", "...##...", "...##...", "###..###", "###..###", "...##...", "...##...", "...##..."])

# ------------------------------------------------------------------ MODIFICADORES
glyph("area", "modifier", 2,
      ("Área", "Modificador: dobra o raio da forma e do efeito anteriores (Aura, Explosão)."),
      ("Area", "Modifier: doubles the radius of the form and effect (Aura, Explosion)."),
      ["#..##..#", "........", "..####..", "#.#..#.#", "#.#..#.#", "..####..", "........", "#..##..#"],
      scope={"target": "all", "kind": "effect", "mutate": {"radius": {"op": "multiply", "value": 2.0}}})
glyph("more_range", "modifier", 1,
      ("Alcance", "Modificador: aumenta em 50% o alcance da forma (Toque, Raio, Salto)."),
      ("Range", "Modifier: increases the form's range by 50% (Touch, Ray, Blink)."),
      ["........", "#...#...", ".#...#..", "..#...#.", "..#...#.", ".#...#..", "#...#...", "........"],
      scope={"target": "all", "kind": "form", "mutate": {"range": {"op": "multiply", "value": 1.5},
                                                         "distance": {"op": "multiply", "value": 1.5}}})
glyph("power", "modifier", 2,
      ("Potência", "Modificador: +50% de força no efeito anterior (dano, cura, empurrão, nível). Cada glifo que ela afeta multiplica o custo dela por 1,5."),
      ("Power", "Modifier: +50% strength on the previous effect (damage, heal, push, level). Each glyph it affects multiplies its cost by 1.5."),
      ["...##...", "...##...", "#.####.#", ".######.", "########", ".######.", "#.####.#", "...##..."],
      scope={"target": "previous_effect", "kind": "effect",
             "mutate": {"amount": {"op": "multiply", "value": 1.5}, "strength": {"op": "multiply", "value": 1.5},
                        "level": {"op": "add", "value": 1.0}, "power": {"op": "multiply", "value": 1.5},
                        "power_gate": {"op": "put", "value": 1.0}}})
glyph("lengthen", "modifier", 1,
      ("Duração", "Modificador: dobra o tempo do efeito anterior (fogo, lentidão, veneno...)."),
      ("Duration", "Modifier: doubles the previous effect's time (fire, slow, poison...)."),
      ["..#..#..", ".##..##.", "########", "########", ".##..##.", "..#..#..", "........", "........"],
      scope={"target": "previous_effect", "kind": "effect", "mutate": {"duration": {"op": "multiply", "value": 2.0}}})
glyph("swift", "modifier", 1,
      ("Velocidade do Projétil", "Modificador: o projétil voa 50% mais rápido."),
      ("Swift", "Modifier: the projectile flies 50% faster."),
      ["#.#.#...", "##.##...", "###.###.", "####.###", "###.###.", "##.##...", "#.#.#...", "........"],
      scope={"target": "delivery", "kind": "form", "mutate": {"speed": {"op": "multiply", "value": 1.5}}})
glyph("homing", "modifier", 2,
      ("Perseguir", "Modificador de Projétil: o orbe curva até a criatura mais próxima no cone à frente (força da curva 1 a 3). Respeita o filtro; sem filtro, nunca persegue você, aliados ou bichos. Em outras formas, não faz nada."),
      ("Homing", "Projectile modifier: the orb curves toward the nearest creature in the cone ahead (turn strength 1 to 3). Respects the filter; without one, it never chases you, allies or pets. On other forms, it does nothing."),
      ["....##..", "...#..#.", "..#....#", ".#......", "#.......", "#....#..", ".#..###.", "..##.#.."],
      params={"turn": (2.0, 1.0, 3.0, "int")},
      scope={"target": "delivery", "kind": "form", "mutate": {"homing": {"op": "put", "value": 2.0, "param": "turn"}}})
glyph("ricochet", "modifier", 2,
      ("Ricochete", "Modificador de Projétil: o orbe quica nos blocos até 1 a 4 vezes, perdendo força a cada quique. Cada quique conta como um acerto (Ao Bater dispara uma vez por quique). Em outras formas, não faz nada."),
      ("Ricochet", "Projectile modifier: the orb bounces off blocks up to 1 to 4 times, losing power at each bounce. Each bounce counts as a hit (On Impact fires once per bounce). On other forms, it does nothing."),
      ["#.......", ".#......", "..#...#.", "...#.#..", "....#...", "........", "########", "........"],
      params={"bounces": (2.0, 1.0, 4.0, "int")},
      scope={"target": "delivery", "kind": "form", "mutate": {"ricochet": {"op": "put", "value": 2.0, "param": "bounces"}}})
glyph("fragment", "modifier", 3,
      ("Fragmentar", "Modificador de Projétil: ao acertar, o orbe se parte em 2 a 6 cacos menores, que somam pouco mais que um orbe. Caco não se parte de novo. Em outras formas, não faz nada."),
      ("Fragment", "Projectile modifier: on hit, the orb splits into 2 to 6 smaller shards, which add up to a little more than one orb. A shard never splits again. On other forms, it does nothing."),
      ["#..#..#.", ".#.#.#..", "..###...", "###.###.", "..###...", ".#.#.#..", "#..#..#.", "........"],
      params={"count": (3.0, 2.0, 6.0, "int")},
      scope={"target": "delivery", "kind": "form", "mutate": {"fragment": {"op": "put", "value": 3.0, "param": "count"}}})
glyph("arc", "modifier", 2,
      ("Arco", "Modificador de Projétil: o orbe sobe e cai no ponto mirado, passando por cima da cobertura (altura do arco no parâmetro). Com Perseguir, só curva na descida. Em outras formas, não faz nada."),
      ("Arc", "Projectile modifier: the orb rises and falls on the aimed point, passing over cover (arc height in the parameter). With Homing, it only curves on the way down. On other forms, it does nothing."),
      ["........", "..####..", ".#....#.", "#......#", "#......#", "#......#", "........", "##....##"],
      params={"height": (4.0, 1.0, 12.0, "float")},
      scope={"target": "delivery", "kind": "form", "mutate": {"arc": {"op": "put", "value": 4.0, "param": "height"}}})

# ------------------------------------------------------------------ CONDICOES
glyph("on_hit_entity", "condition", 0,
      ("Ao Atingir", "Condição: o que vem depois só acontece ao atingir uma criatura."),
      ("On Hit", "Condition: what follows only happens when a creature is hit."),
      ["...#....", "..#.#...", "#..#..#.", ".#...#..", "..#.#...", ".#...#..", "#..#..#.", "...#...."])
glyph("on_hit_block", "condition", 0,
      ("Ao Bater", "Condição: o que vem depois só acontece ao atingir um bloco."),
      ("On Impact", "Condition: what follows only happens when a block is hit."),
      ["########", "#......#", "#.#..#.#", "#..##..#", "#..##..#", "#.#..#.#", "#......#", "########"])
glyph("after_seconds", "condition", 0,
      ("Após Segundos", "Condição: o que vem depois só acontece após alguns segundos."),
      ("After Seconds", "Condition: what follows only happens after a few seconds."),
      ["..####..", ".#..#.#.", "#...#..#", "#...#..#", "#....#.#", "#.....##", ".#....#.", "..####.."],
      params={"seconds": (2.0, 0.5, 30.0, "float")})
glyph("low_health", "condition", 0,
      ("Em Perigo", "Condição: o que vem depois só acontece se você estiver com menos da metade da vida."),
      ("In Danger", "Condition: what follows only happens if you are below half health."),
      [".##..##.", "########", "########", "########", ".######.", "..####..", "...##...", "........"])
glyph("sneaking", "condition", 0,
      ("Agachado", "Condição: o que vem depois só acontece se você estiver agachado."),
      ("Sneaking", "Condition: what follows only happens while you are sneaking."),
      ["..##....", ".####...", "..##....", ".######.", "#.####.#", "..####..", ".##..##.", "##....##"])
glyph("night", "condition", 0,
      ("Noite", "Condição: o que vem depois só acontece à noite."),
      ("Night", "Condition: what follows only happens at night."),
      ["..####..", ".##.....", "##......", "##......", "##......", ".##.....", "..####..", "........"])
glyph("in_water", "condition", 0,
      ("Na Água", "Condição: o que vem depois só acontece se você estiver na água."),
      ("In Water", "Condition: what follows only happens while you are in water."),
      ["........", "........", ".##..##.", "#..##..#", "........", ".##..##.", "#..##..#", "........"])

# ------------------------------------------------------------------ ATIVADOR
glyph("activate", "activator", 1,
      ("Ativar", "Ativador: dispara os rituais que você armazenou em altares a até 48 blocos (o círculo é conferido na hora)."),
      ("Activate", "Activator: triggers the rituals you stored in altars up to 48 blocks away (the circle is checked on the spot)."),
      ["...##...", ".#.##.#.", "#..##..#", "#..##..#", "#......#", "#......#", ".#....#.", "..####.."])

# ================================================================== DESIGN v2 (chat de design): novos glifos
glyph("wave", "form", 3,
      ("Onda", "Forma: uma onda em cone a sua frente, afetando todas as criaturas que ela alcança."),
      ("Wave", "Form: a cone-shaped wave in front of you, affecting every creature it reaches."),
      ["..#..#..", ".#....#.", "#..##..#", "........", "#..##..#", ".#....#.", "..#..#..", "........"],
      params={"range": (8.0, 2.0, 16.0, "float")}, comp=FORM_COMP)
glyph("pillar", "form", 4,
      ("Pilar", "Forma: marca o chão no ponto mirado (ou sob a criatura mirada) e ergue uma coluna até o céu: atinge todas as criaturas no fuste, em qualquer altura, e o terreno da coluna. Sem chão, falha sem gastar mana."),
      ("Pillar", "Form: marks the ground at the aimed point (or under the aimed creature) and raises a column to the sky: it hits every creature in the shaft, at any height, and the column's terrain. With no ground, it fails without spending mana."),
      ["..####..", "..#..#..", "..#..#..", "..#..#..", "..#..#..", "..#..#..", "..#..#..", ".######."],
      params={"range": (24.0, 4.0, 48.0, "float"), "radius": (2.0, 1.0, 6.0, "float")}, comp=FORM_COMP)
glyph("rainfall", "form", 3,
      ("Chuva", "Forma: uma nuvem se forma no ponto mirado (assentado no chão) e chove em volta dele por 6 s, um pulso por segundo. Só atinge quem está sem teto: teto parcial conta pelo centro do topo da criatura, e dentro de casa a nuvem desce até o teto. Sem chão debaixo do ponto, falha sem gastar mana."),
      ("Rainfall", "Form: a cloud forms over the aimed point (set on the ground) and rains around it for 6 s, one pulse per second. Only hits whoever has no roof: partial cover counts from the centre of the top of the creature, and indoors the cloud drops to the ceiling. With no ground under the point, it fails without spending mana."),
      ["..####..", ".######.", "########", "........", "#..#..#.", "..#..#..", "#..#..#.", "........"],
      params={"radius": (5.0, 3.0, 10.0, "float"), "zone_seconds": (6.0, 3.0, 15.0, "float"), "zone_interval": (1.0, 1.0, 1.0, "float")}, comp=FORM_COMP)
glyph("barrier", "form", 4,
      ("Barreira", "Forma: ergue uma parede de energia a sua frente (3x3 com raio 3; Area e raio ampliam). Com Domo, Esfera ou Anel vira uma casca em volta do centro. Os glifos seguintes atingem os blocos e quem estiver dentro ou encostado."),
      ("Barrier", "Form: raises a wall of energy in front of you (3x3 at radius 3; Area and radius enlarge it). With Dome, Sphere or Ring it becomes a shell around the center. Following glyphs hit the blocks and anyone inside or touching."),
      ["#.#.#.#.", "########", "#.#.#.#.", "########", "#.#.#.#.", "########", "#.#.#.#.", "########"],
      params={"duration": (200.0, 40.0, 600.0, "int"), "radius": (3.0, 2.0, 12.0, "float")}, magnitude=["duration"], comp=FORM_COMP)

glyph("mark", "effect", 1,
      ("Marcar", "Efeito: marca o alvo (ele brilha). Os Marcados podem ser escolhidos depois pelo filtro Marcados."),
      ("Mark", "Effect: marks the target (it glows). The Marked can be picked later with the Marked filter."),
      ["...##...", "..#..#..", ".#.##.#.", "#.#..#.#", "#.#..#.#", ".#.##.#.", "..#..#..", "...##..."],
      params={"duration": (200.0, 20.0, 1200.0, "int")}, magnitude=["duration"])
glyph("gravity", "effect", 3,
      ("Gravidade", "Efeito: o alvo fica pesado e é puxado para baixo (cai com força). Derruba areia, cascalho e bigornas. Vários Gravidade somam."),
      ("Gravity", "Effect: the target gets heavy and is slammed down (hard landing). Drops sand, gravel and anvils. Several Gravity glyphs add up."),
      ["...##...", "...##...", "...##...", "...##...", "#######.", ".#####..", "..###...", "...#...."],
      params={"strength": (1.0, 0.3, 4.0, "float")}, magnitude=["strength"])
glyph("attract", "effect", 2,
      ("Atrair", "Efeito: puxa o alvo na sua direção."),
      ("Attract", "Effect: pulls the target toward you."),
      ["#......#", ".#....#.", "..#..#..", "...##...", "..####..", "..#..#..", ".#....#.", "#......#"],
      params={"strength": (1.0, 0.3, 3.0, "float")}, magnitude=["strength"])
glyph("blind", "effect", 2,
      ("Cegar", "Efeito: o alvo fica cego por um tempo."),
      ("Blind", "Effect: the target is blinded for a while."),
      ["........", ".######.", "#......#", "#..##..#", "#..##..#", "#......#", ".######.", "#......#"],
      params={"duration": (100.0, 20.0, 400.0, "int")}, magnitude=["duration"])
glyph("wither", "effect", 3,
      ("Definhar", "Efeito: o alvo definha (dano contínuo do Wither)."),
      ("Wither", "Effect: the target withers (continuous Wither damage)."),
      ["..####..", ".######.", "##.##.##", "########", ".######.", "..#..#..", "..####..", "...##..."],
      params={"duration": (80.0, 20.0, 300.0, "int"), "level": (0.0, 0.0, 2.0, "int")}, magnitude=["duration"])
glyph("invisible", "effect", 3,
      ("Invisibilidade", "Efeito: o alvo fica invisível por um tempo, com armadura e itens, sem soltar partículas. Só uma distorção turva o denuncia, mais visível quanto mais rápido ele se move. Revelar desfaz."),
      ("Invisibility", "Effect: the target turns invisible for a while, armor and items included, without particles. Only a blurry distortion gives it away, more visible the faster it moves. Reveal undoes it."),
      ["..####..", ".#....#.", "#.#..#.#", "#......#", "#.#..#.#", "#..##..#", ".#....#.", "..####.."],
      params={"duration": (600.0, 100.0, 2400.0, "int")}, magnitude=["duration"])
glyph("cut", "effect", 3,
      ("Corte", "Efeito: dano físico (a armadura reduz) num único alvo, sem área e sem cadeia. Soma 5% por ponto de armadura do alvo e escala com a vida restante dele (mínimo 25%). Tosquia ovelhas e, em blocos, corta uma folha ou teia na hora."),
      ("Cut", "Effect: physical damage (armor reduces it) on a single target, never area or chain. Adds 5% per armor point of the target and scales with its remaining health (minimum 25%). Shears sheep and, on blocks, instantly cuts one leaf or cobweb."),
      ["#.......", ".#......", "..#..#..", "...##...", "..##....", ".##.....", "##......", "#......."],
      params={"amount": (3.0, 1.0, 16.0, "float")}, magnitude=["amount"])
glyph("freeze", "effect", 3,
      ("Congelar", "Efeito: congela criaturas (lentidão e frio) e, nos blocos, transforma água em gelo e lava em obsidiana."),
      ("Freeze", "Effect: freezes creatures (slowness and cold) and, on blocks, turns water to ice and lava to obsidian."),
      ["...##...", "#..##..#", ".#.##.#.", "..####..", "########", "..####..", ".#.##.#.", "#..##..#"],
      params={"duration": (100.0, 20.0, 400.0, "int"), "radius": (1.0, 0.5, 5.0, "float")}, magnitude=["duration"])

glyph("marked", "filter", 1,
      ("Marcados", "Filtro: só criaturas que foram Marcadas."),
      ("Marked", "Filter: only creatures that have been Marked."),
      ["...##...", "..#..#..", ".#.##.#.", "#.####.#", "#.####.#", ".#.##.#.", "..#..#..", "...##..."])
glyph("unmarked", "filter", 1,
      ("Não Marcados", "Filtro: só criaturas que NÃO foram Marcadas."),
      ("Unmarked", "Filter: only creatures that have NOT been Marked."),
      ["...##...", "..#..#..", ".#....#.", "#......#", "#......#", ".#....#.", "..#..#..", "...##..."])
glyph("allies", "filter", 1,
      ("Aliados", "Filtro: jogadores, animais domesticados, aldeões e golens de ferro."),
      ("Allies", "Filter: players, tamed animals, villagers and iron golems."),
      ["..####..", ".#....#.", "#..##..#", "#.####.#", "#..##..#", "#......#", ".#....#.", "..####.."])
glyph("wood", "filter", 1,
      ("Madeira", "Filtro: só blocos de madeira (troncos e tábuas)."),
      ("Wood", "Filter: only wooden blocks (logs and planks)."),
      ["########", "#.####.#", "##....##", "#.####.#", "##....##", "#.####.#", "##....##", "########"])

glyph("group", "modifier", 0,
      ("Grupo", "Modificador: abre um grupo. Um modificador depois de Fim do Grupo afeta todos os efeitos do grupo."),
      ("Group", "Modifier: opens a group. A modifier after End Group affects every effect in the group."),
      ["###.....", "#.......", "#.......", "#.......", "#.......", "#.......", "#.......", "###....."],
      scope={"target": "group_start", "kind": "structure"})
glyph("end_group", "modifier", 0,
      ("Fim do Grupo", "Modificador: fecha o grupo aberto por Grupo."),
      ("End Group", "Modifier: closes the group opened by Group."),
      [".....###", ".......#", ".......#", ".......#", ".......#", ".......#", ".......#", ".....###"],
      scope={"target": "group_end", "kind": "structure"})
glyph("weaken", "modifier", 1,
      ("Enfraquecer", "Modificador: metade da força do efeito anterior (dano, cura, empurrão, nível). Barateia a magia."),
      ("Weaken", "Modifier: half the strength of the previous effect (damage, heal, push, level). Makes the spell cheaper."),
      ["........", "........", "...##...", "..####..", ".######.", "...##...", "...##...", "........"],
      scope={"target": "previous_effect", "kind": "effect",
             "mutate": {"amount": {"op": "multiply", "value": 0.5}, "strength": {"op": "multiply", "value": 0.5},
                        "power": {"op": "multiply", "value": 0.5}}})
glyph("repeat", "modifier", 2,
      ("Repetição", "Modificador: repete o efeito anterior (no total, o número de vezes do parâmetro). Cada repetição custa o efeito de novo."),
      ("Repeat", "Modifier: repeats the previous effect (the parameter is the total number of times). Each repeat costs the effect again."),
      ["..####..", ".#....#.", "#.....##", "#....###", "#......#", "#.#....#", ".#....#.", "..####.."],
      params={"times": (2.0, 2.0, 4.0, "int")},
      scope={"target": "repeat", "kind": "effect", "repeat_param": "times"})

glyph("on_hurt", "condition", 0,
      ("Ao Sofrer Dano", "Condição: arma a magia em você: o que vem depois só acontece quando você levar dano (uma vez, por até 60 s)."),
      ("When Hurt", "Condition: arms the spell on you: what follows only happens when you take damage (once, for up to 60 s)."),
      ["...##...", "..#..#..", ".#.##.#.", "#..##..#", "#..##..#", ".#....#.", "..#..#..", "...##..."])
glyph("low_mana", "condition", 0,
      ("Mana Baixa", "Condição: o que vem depois só acontece se sua mana estiver abaixo de 20%."),
      ("Low Mana", "Condition: what follows only happens if your mana is below 20%."),
      ["...##...", "..####..", ".######.", ".######.", ".######.", "..####..", "...##...", "........"])
glyph("standing_still", "condition", 0,
      ("Parado", "Condição: o que vem depois só acontece se você estiver parado no chão."),
      ("Standing Still", "Condition: what follows only happens while you stand still on the ground."),
      ["..####..", "..####..", "..####..", ".######.", ".######.", "..#..#..", "..#..#..", ".##..##."])

# ================================================================== RITUAIS: glifos que SO existem como ritual
# ritual: 1 menor, 2 medio, 3 maior, 4 lendario (nivel do circulo desenhado). components: itens consumidos ao conjurar.
glyph("summon_wolves", "form", 4,
      ("Invocar Lobos", "Forma de RITUAL (menor): invoca Lobos Espectrais domesticados que lutam por você por um tempo. Número (count) e tamanho (size 1–3) são escolha sua: maiores têm outro modelo (Alfa, Fenrir) e mais vida e dano. Os lobos são os alvos do que vem depois."),
      ("Summon Wolves", "RITUAL form (minor): summons tamed Spectral Wolves that fight for you for a while. You pick the number (count) and size (1-3): bigger ones use another model (Alpha, Fenrir) with more health and damage. The wolves are the targets of what follows."),
      ["#.#..#.#", "###..###", ".##..##.", "..####..", ".######.", "..#..#..", "..####..", "...##..."],
      params={"count": (3.0, 1.0, 6.0, "int"), "size": (1.0, 1.0, 3.0, "int"), "duration": (1200.0, 200.0, 6000.0, "int")}, comp=FORM_COMP,
      tier=2, ritual=1, components=[("minecraft:bone", 6)])
glyph("summon_golem", "form", 6,
      ("Invocar Golem", "Forma de RITUAL (médio): ergue um Golem Rúnico que protege você por um tempo. Um golem só, e você escolhe o tamanho (size 1–3: Guardião, Colosso, Titã, cada um com modelo próprio): quanto maior e mais duradouro, mais mana. O golem é o alvo do que vem depois."),
      ("Summon Golem", "RITUAL form (medium): raises a Runic Golem that guards you for a while. One golem, and you pick its size (1-3: Guardian, Colossus, Titan, each with its own model): bigger and longer-lasting costs more mana. The golem is the target of what follows."),
      ["..####..", ".######.", "##.##.##", "########", "..####..", ".##..##.", ".##..##.", ".##..##."],
      params={"size": (1.0, 1.0, 3.0, "int"), "duration": (2400.0, 400.0, 12000.0, "int")}, comp=FORM_COMP,
      tier=3, ritual=2, components=[("minecraft:iron_block", 2), ("minecraft:carved_pumpkin", 1)])
glyph("warp", "effect", 8,
      ("Dobrar", "Efeito de RITUAL (maior): leva todas as criaturas alvo para o ponto que você mira (até 48). Com Aura ou Pilar e um círculo grande, desloca uma região inteira."),
      ("Warp", "RITUAL effect (major): moves every targeted creature to the point you aim at (up to 48). With Aura or Pillar and a big circle, it displaces a whole region."),
      ["#......#", ".#....#.", "..#..#..", "...##...", "...##...", "..#..#..", ".#....#.", "#......#"],
      params={"range": (32.0, 8.0, 64.0, "float")}, tier=4, ritual=3,
      components=[("minecraft:ender_pearl", 4), ("minecraft:crying_obsidian", 1)])
glyph("weather", "effect", 10,
      ("Clima", "Efeito de RITUAL (lendário): muda o clima do mundo (0 limpo, 1 chuva, 2 tempestade). Exige a oferenda de uma Estrela do Nether no círculo maior."),
      ("Weather", "RITUAL effect (legendary): changes the world's weather (0 clear, 1 rain, 2 storm). Requires a Nether Star offering in the major circle."),
      ["...##...", ".######.", "########", "########", ".######.", "...##...", "..#..#..", ".#....#."],
      params={"mode": (1.0, 0.0, 2.0, "int")}, tier=4, ritual=4,
      components=[("minecraft:lightning_rod", 1)])


# ================================================================== JURAMENTOS: poder em troca de uma restricao (checada no servidor)
VOW_MUT = lambda m: {"target": "all", "kind": "effect",
                     "mutate": {"amount": {"op": "vow", "value": 1.0}, "strength": {"op": "vow", "value": 1.0},
                                "power": {"op": "vow", "value": 1.0}}}
VOW_PARAMS = {"pledge": (2.0, 1.0, 5.0, "int")}
glyph("vow_stillness", "modifier", 1,
      ("Juramento da Quietude", "Juramento personalizável (Promessa 1 a 5): bônus = 28% x promessa^0,85 (promessa 2 = +50%). Exige ficar parado no chão por (promessa-1) x 1 s antes de conjurar."),
      ("Vow of Stillness", "Customizable vow (Pledge 1-5): bonus = 28% x pledge^0.85 (pledge 2 = +50%). Requires standing still on the ground for (pledge-1) x 1 s before casting."),
      ["...##...", "...##...", "..####..", "..####..", "...##...", "...##...", "..####..", "..####.."],
      params=VOW_PARAMS, scope=VOW_MUT(1.6))
glyph("vow_blood", "modifier", 1,
      ("Juramento de Sangue", "Juramento personalizável (Promessa 1 a 5): bônus = 30% x promessa^0,85 (promessa 2 = +54%). Custa 2 x promessa de vida e recusa se sobrar pouco."),
      ("Vow of Blood", "Customizable vow (Pledge 1-5): bonus = 30% x pledge^0.85 (pledge 2 = +54%). Costs 2 x pledge health and refuses if too little is left."),
      ["...##...", "..####..", ".######.", ".######.", "..####..", "..####..", "...##...", "........"],
      params=VOW_PARAMS, scope=VOW_MUT(1.7))
glyph("vow_daylight", "modifier", 1,
      ("Juramento da Luz", "Juramento personalizável (Promessa 1 a 5): bônus = 25% x promessa^0,85 (promessa 2 = +45%). 1 dia; 2 céu aberto; 3 sem chuva; 4 manhã a tarde; 5 perto do meio-dia."),
      ("Vow of Daylight", "Customizable vow (Pledge 1-5): bonus = 25% x pledge^0.85 (pledge 2 = +45%). 1 day; 2 open sky; 3 no rain; 4 morning to afternoon; 5 near noon."),
      ["#..##..#", ".#.##.#.", "..####..", "########", "########", "..####..", ".#.##.#.", "#..##..#"],
      params=VOW_PARAMS, scope=VOW_MUT(1.5))
glyph("vow_oath", "modifier", 1,
      ("Juramento Personalizado", "Você escolhe o castigo e quanto tempo ele dura, DEPOIS de conjurar. Tipo: 1 imobilidade, 2 silêncio (nenhuma outra magia), 3 mana selada, 4 fragilidade (+50% de dano recebido), 5 cegueira. Bônus = k x ln(1 + segundos/5), com k 0,30 / 0,22 / 0,35 / 0,25 / 0,20 e teto de +150%. Ex.: imobilidade por 30 s = +58%."),
      ("Custom Oath", "You choose the penalty and how long it lasts, AFTER casting. Kind: 1 immobile, 2 silence (no other spell), 3 sealed mana, 4 fragile (+50% damage taken), 5 blind. Bonus = k x ln(1 + seconds/5), with k 0.30 / 0.22 / 0.35 / 0.25 / 0.20, capped at +150%. E.g. immobile for 30 s = +58%."),
      ["..#..#..", ".######.", "#..##..#", "#.####.#", "#..##..#", ".######.", "..#..#..", "...##..."],
      params={"kind": (1.0, 1.0, 5.0, "int"), "seconds": (15.0, 3.0, 600.0, "float")}, scope=VOW_MUT(1.0))
glyph("on_death", "condition", 0,
      ("Ao Morrer", "Condição: arma a magia em você: o que vem depois só acontece quando você morrer (uma vez, por até 60 s)."),
      ("On Death", "Condition: arms the spell on you: what follows only happens when you die (once, for up to 60 s)."),
      ["..####..", ".######.", "##.##.##", "########", ".######.", "..#..#..", "..####..", "...##..."])


# ================================================================== FORMATOS e ORIGEM: valem para qualquer forma com area
def SHAPE_SCOPE(n):
    return {"target": "delivery", "kind": "form", "mutate": {"shape": {"op": "put", "value": float(n)}}}


glyph("shape_dome", "modifier", 2,
      ("Domo", "Formato: a forma vira uma meia-esfera (casca de blocos na Barreira; so quem esta dentro na Aura). Use Area para aumentar o raio."),
      ("Dome", "Shape: the form becomes a half-sphere (a block shell for Barrier; only those inside for Aura). Use Area to grow the radius."),
      ["..####..", ".#....#.", "#......#", "#......#", "#......#", "#......#", "########", "........"], scope=SHAPE_SCOPE(1))
glyph("shape_sphere", "modifier", 3,
      ("Esfera", "Formato: a forma vira uma esfera completa em volta do centro."),
      ("Sphere", "Shape: the form becomes a full sphere around the center."),
      ["..####..", ".#....#.", "#......#", "#......#", "#......#", "#......#", ".#....#.", "..####.."], scope=SHAPE_SCOPE(2))
glyph("shape_ring", "modifier", 2,
      ("Anel", "Formato: a forma vira um anel no chao em volta do centro (coluna de 2 blocos de altura)."),
      ("Ring", "Shape: the form becomes a ring on the ground around the center (2 blocks high)."),
      [".######.", "#......#", "#.####.#", "#.#..#.#", "#.#..#.#", "#.####.#", "#......#", ".######."], scope=SHAPE_SCOPE(3))
glyph("shape_cone", "modifier", 2,
      ("Cone", "Formato: a forma vira um cone de ~100 graus a sua frente (a Onda ja e assim). Na Barreira, uma tampa curva."),
      ("Cone", "Shape: the form becomes a ~100 degree cone in front of you (Wave already is). For Barrier, a curved cap."),
      ["...##...", "..####..", "..####..", ".######.", ".######.", "########", "########", "........"], scope=SHAPE_SCOPE(4))
glyph("shape_column", "modifier", 2,
      ("Coluna", "Formato: a forma vira uma coluna vertical no ponto mirado (o Pilar ja e assim). Na Barreira, um cilindro oco."),
      ("Column", "Shape: the form becomes a vertical column at the aimed point (Pillar already is). For Barrier, a hollow cylinder."),
      ["..####..", "..#..#..", "..#..#..", "..#..#..", "..#..#..", "..#..#..", "..#..#..", "..####.."], scope=SHAPE_SCOPE(5))
glyph("shape_wall", "modifier", 2,
      ("Parede", "Formato: a forma vira uma parede perpendicular ao seu olhar, a 3 blocos a frente (a Barreira ja e assim)."),
      ("Wall", "Shape: the form becomes a wall perpendicular to your gaze, 3 blocks ahead (Barrier already is)."),
      ["########", "#.#.#.#.", "########", "#.#.#.#.", "########", "#.#.#.#.", "########", "#.#.#.#."], scope=SHAPE_SCOPE(6))
glyph("origin_self", "modifier", 1,
      ("Eu (origem)", "Origem: o centro da forma passa a ser voce, mesmo em formas que normalmente miram (Pilar) ou ficam a frente (parede)."),
      ("Self (origin)", "Origin: the form's center becomes you, even for forms that normally aim (Pillar) or sit ahead (wall)."),
      ["..####..", ".#....#.", "#..##..#", "#.#..#.#", "#.#..#.#", "#..##..#", ".#....#.", "..####.."],
      scope={"target": "delivery", "kind": "form", "mutate": {"origin": {"op": "put", "value": -1.0}}})

glyph("origin_aim", "modifier", 1,
      ("Mira", "Origem: o centro da forma passa a ser o ponto para onde voce olha (ate 32 blocos), em vez de voce."),
      ("Aim", "Origin: the form's center becomes the point you look at (up to 32 blocks) instead of you."),
      ["...##...", "...##...", "..#..#..", "###..###", "###..###", "..#..#..", "...##...", "...##..."],
      scope={"target": "delivery", "kind": "form", "mutate": {"origin": {"op": "put", "value": 1.0}}})

glyph("zone", "modifier", 3,
      ("Zona", "Torna a forma persistente: ela se repete do mesmo lugar a cada intervalo, durante o tempo escolhido, reaplicando os efeitos em quem está dentro (Aura + Fogo vira um campo em chamas; Barreira vira parede contínua; Projétil vira torre). Parâmetros: segundos (até 60) e intervalo (mín. 0,5 s). No máximo 2 zonas suas ao mesmo tempo. Invocações ignoram a Zona."),
      ("Zone", "Makes the form persistent: it repeats from the same place every interval for the chosen time, reapplying effects to whoever is inside (Aura + Fire becomes a burning field; Barrier becomes a continuous wall; Projectile becomes a turret). Parameters: seconds (up to 60) and interval (min 0.5 s). At most 2 of your zones at once. Summons ignore Zone."),
      ["..####..", ".#....#.", "#.####.#", "#.#..#.#", "#.#..#.#", "#.####.#", ".#....#.", "..####.."],
      params={"seconds": (10.0, 2.0, 60.0, "float"), "interval": (1.0, 0.5, 5.0, "float")},
      scope={"target": "delivery", "kind": "form", "mutate": {"zone_seconds": {"op": "put", "value": 10.0, "param": "seconds"}, "zone_interval": {"op": "put", "value": 1.0, "param": "interval"}}})
glyph("domain", "modifier", 4,
      ("Domínio", "Modificador de Barreira: fecha um domo e o mantém. Tudo que está dentro recebe os efeitos da magia continuamente (a cada intervalo) até o domo quebrar: ele acaba quando perde cerca de 10% dos blocos da casca, ou quando passa o tempo. A casca não se refaz e não some sozinha enquanto o Domínio dura; quebrar um pedaço dela o encerra (e dispara \"Quando a zona acabar\"). Use com Barreira + Domo (ou Esfera) + um efeito (Cura, Dano, Lentidão...). Parâmetros: segundos (até 60) e intervalo (mín. 0,5 s). Conta como Zona (mesmo limite de 2 por conjurador)."),
      ("Domain", "Barrier modifier: closes a dome and keeps it. Everything inside receives the spell's effects continuously (every interval) until the dome breaks: it ends when about 10% of the shell blocks are gone, or when time runs out. The shell does not heal and does not fade on its own while the Domain lasts; breaking a piece of it ends it (and fires \"When the zone ends\"). Use with Barrier + Dome (or Sphere) + an effect (Heal, Damage, Slow...). Parameters: seconds (up to 60) and interval (min 0.5 s). Counts as a Zone (same limit of 2 per caster)."),
      ["..####..", ".#.##.#.", "#.#..#.#", "##.##.##", "##.##.##", "#.#..#.#", "########", "........"],
      params={"seconds": (30.0, 5.0, 60.0, "float"), "interval": (1.0, 0.5, 5.0, "float")},
      scope={"target": "delivery", "kind": "form", "mutate": {"zone_seconds": {"op": "put", "value": 30.0, "param": "seconds"}, "zone_interval": {"op": "put", "value": 1.0, "param": "interval"}, "domain": {"op": "put", "value": 1.0}}})
glyph("on_zone_end", "condition", 0,
      ("Quando a Zona Acabar", "Condição: o que vem depois só acontece quando a zona desta magia terminar (uma vez). Sem o glifo Zona, nunca acontece."),
      ("When the Zone Ends", "Condition: what follows only happens when this spell's zone ends (once). Without the Zone glyph, it never happens."),
      ["..####..", ".#....#.", "#..##..#", "#.####.#", "#.####.#", "#..##..#", ".#....#.", "..####.."])

glyph("on_zone_enter", "condition", 0,
      ("Ao Entrar na Zona", "Condição: o que vem depois só acontece nas criaturas que ENTRAM na zona desta magia (uma vez para cada entrada, conferida a cada pulso). Quem já estava dentro ao conjurar não conta. Sem o glifo Zona, nunca acontece."),
      ("On Zone Enter", "Condition: what follows only happens to creatures that ENTER this spell's zone (once per entry, checked every pulse). Whoever was already inside when cast does not count. Without the Zone glyph, it never happens."),
      ["..####..", ".#....#.", "#.#....#", "#.####.#", "#.####.#", "#.#....#", ".#....#.", "..####.."])
glyph("on_zone_exit", "condition", 0,
      ("Ao Sair da Zona", "Condição: o que vem depois só acontece nas criaturas que SAEM da zona desta magia (uma vez para cada saída, conferida a cada pulso). Sem o glifo Zona, nunca acontece."),
      ("On Zone Exit", "Condition: what follows only happens to creatures that LEAVE this spell's zone (once per exit, checked every pulse). Without the Zone glyph, it never happens."),
      ["..####..", ".#....#.", "#....#.#", "#.####.#", "#.####.#", "#....#.#", ".#....#.", "..####.."])
glyph("outsiders", "filter", 2,
      ("Forasteiros", "Filtro: afeta só quem NÃO é você nem está na sua lista de convidados (comando /arcane guest add|remove|list). Animais domesticados e invocações de você ou dos seus convidados também ficam de fora. Útil em inscrições e zonas que protegem a sua casa."),
      ("Outsiders", "Filter: affects only those who are NOT you nor on your guest list (command /arcane guest add|remove|list). Tamed animals and summons of you or your guests are also left out. Handy for inscriptions and zones that guard your home."),
      ["..####..", ".#....#.", "#.#..#.#", "#..##..#", "#..##..#", "#.#..#.#", ".#....#.", "..####.."])

glyph("blast", "effect", 8,
      ("Explosão Destrutiva", "Efeito: explode no alvo DESTRUINDO blocos (como TNT, com queda de itens) e ferindo quem está perto. Você é imune. Raio 1–6. Respeita as configs do servidor contra destruição de blocos."),
      ("Destructive Blast", "Effect: explodes at the target DESTROYING blocks (like TNT, dropping items) and hurting nearby creatures. You are immune. Radius 1-6. Respects the server configs against block destruction."),
      ["#.#..#.#", ".#.##.#.", "#.####.#", "..####..", "..####..", "#.####.#", ".#.##.#.", "#.#..#.#"],
      params={"radius": (3.0, 1.0, 6.0, "float")})
glyph("chain", "modifier", 3,
      ("Cadeia", "Modificador: o efeito anterior se propaga de criatura em criatura. Explosão e Explosão Destrutiva detonam de novo, menores, em quem estava perto (até 3 saltos, 8 extras); Dano salta em arco para a mais próxima, com 60% do dano a cada salto. Outros efeitos ignoram a Cadeia (a prévia avisa)."),
      ("Chain", "Modifier: the previous effect spreads from creature to creature. Explosion and Destructive Blast detonate again, smaller, on nearby creatures (up to 3 hops, 8 extra); Damage arcs to the nearest creature at 60% per hop. Other effects ignore Chain (the preview warns)."),
      ["#......#", "##....##", ".##..##.", "..####..", "..####..", ".##..##.", "##....##", "#......#"],
      scope={"target": "previous_effect", "kind": "effect", "mutate": {"chain": {"op": "put", "value": 1.0}}})

glyph("float", "effect", 5,
      ("Flutuar", "Efeito: o alvo paira e voa com suavidade na direção do olhar, como se fosse erguido pela cabeça (a cabeça vai primeiro, as pernas seguem). W avança, Espaço sobe, Shift desce, Ctrl acelera; sem comandos, ele paira parado. Velocidade de 0,3 a 3 blocos por tick, duração em ticks e planagem (0 a 1: sem comandos, o corpo plana adiante como numa elytra e cai devagar em vez de parar). Custa mana a cada tick enquanto voa (mais em velocidade alta) e acaba sem mana; a primeira queda depois do voo não causa dano. No Grimório, o modo Segurar ou Alternar mantém o voo enquanto você canaliza."),
      ("Float", "Effect: the target hovers and glides smoothly where it looks, as if lifted by the head (the head leads, the legs follow). W moves, Space rises, Shift sinks, Ctrl speeds up; with no input it hovers in place. Speed from 0.3 to 3 blocks per tick, duration in ticks and glide (0 to 1: with no input the body glides forward like an elytra and sinks slowly instead of stopping). It costs mana every tick while flying (more at high speed) and ends when mana runs out; the first fall after the flight deals no damage. In the Grimoire, Hold or Toggle mode keeps the flight going while you channel."),
      ["...##...", "..####..", "...##...", "..#..#..", ".#.##.#.", "#..##..#", "..#..#..", ".#....#."],
      params={"duration": (200.0, 40.0, 1200.0, "int"), "speed": (0.6, 0.3, 3.0, "float"), "glide": (0.0, 0.0, 1.0, "float")}, magnitude=["duration"])
glyph("telekinesis", "effect", 6,
      ("Telecinese", "Efeito: segura criaturas e blocos com a mente e os leva pairando diante da mira. O grupo de blocos é definido ao conjurar: um bloco; uma esfera (Esfera 1–6) ao redor do bloco mirado; ou, com Mesmo tipo, os blocos conectados do mesmo material (até 120), opcionalmente limitados pela esfera. Ao soltar, tudo cai com o embalo. Distância 2–16, duração até 20 s."),
      ("Telekinesis", "Effect: holds creatures and blocks with your mind and carries them hovering in front of your aim. The block group is decided when you cast: one block; a sphere (Sphere 1-6) around the aimed block; or, with Same type, the connected blocks of the same material (up to 120), optionally limited by the sphere. When released, everything falls with its momentum. Distance 2-16, duration up to 20 s."),
      ["#..##..#", ".#.##.#.", "..####..", "#.####.#", "#.####.#", "..####..", ".#.##.#.", "#..##..#"],
      params={"duration": (100.0, 20.0, 400.0, "int"), "distance": (6.0, 2.0, 16.0, "float"), "sphere": (0.0, 0.0, 6.0, "int"), "same_type": (0.0, 0.0, 1.0, "int")}, magnitude=["duration"])


# ================================================================== FASE 3: glifos de custo baixo
glyph("charge", "effect", 3,
      ("Investida", "Efeito: você avança em linha reta contra o alvo (ou para onde olha), até 16 blocos, ferindo quem estiver no caminho. Diferente de Empurrão em si mesmo, que só dá um impulso, e de Salto, que teleporta."),
      ("Charge", "Effect: you rush in a straight line at the target (or where you look), up to 16 blocks, hurting whoever is in the way. Unlike Push on yourself, which is only an impulse, and Blink, which teleports."),
      ["#.......", "##......", "###.##..", "########", "########", "###.##..", "##......", "#......."],
      params={"distance": (8.0, 3.0, 16.0, "float"), "damage": (3.0, 0.0, 12.0, "float")}, magnitude=["damage"])
glyph("taunt", "effect", 1,
      ("Provocar", "Efeito: criaturas hostis passam a perseguir você, largando outro alvo e acordando do Sono ou do Medo. Não afeta jogadores."),
      ("Taunt", "Effect: hostile creatures start chasing you, dropping any other target and waking from Sleep or Fear. Does not affect players."),
      ["..#..#..", ".##..##.", "##....##", "#.#..#.#", "#......#", ".#.##.#.", "..#..#..", "...##..."])
glyph("fear", "effect", 2,
      ("Medo", "Efeito: a criatura larga o alvo e foge de você; enquanto dura, não escolhe você como alvo (1 a 20 s). Jogadores ficam fracos e com as mãos pesadas."),
      ("Fear", "Effect: the creature drops its target and flees from you; while it lasts it will not pick you as a target (1 to 20 s). Players become weak and heavy-handed."),
      ["..####..", ".#....#.", "#.#..#.#", "#......#", "#..##..#", ".#.##.#.", "..####..", "...##..."],
      params={"duration": (100.0, 20.0, 400.0, "int")}, magnitude=["duration"])
glyph("sleep", "effect", 3,
      ("Sono", "Efeito: a criatura larga o alvo e adormece, imóvel e fraca, por até 30 s. Qualquer dano a acorda."),
      ("Sleep", "Effect: the creature drops its target and falls asleep, still and weak, for up to 30 s. Any damage wakes it."),
      ["....###.", "......#.", ".....#..", "....###.", ".###....", "..#.....", ".#......", ".###...."],
      params={"duration": (100.0, 20.0, 600.0, "int")}, magnitude=["duration"])
glyph("rumble", "effect", 3,
      ("Estrondo", "Efeito: um trovão seco no alvo: fere de leve, empurra para fora (raio 1–8) e deixa as criaturas zonzas por 1,5 s. Não quebra blocos nem causa fogo."),
      ("Rumble", "Effect: a dry thunderclap on the target: hurts lightly, shoves outward (radius 1-8) and leaves creatures dazed for 1.5 s. Breaks no blocks and starts no fire."),
      ["#..##..#", ".#.##.#.", "..####..", "###..###", "###..###", "..####..", ".#.##.#.", "#..##..#"],
      params={"radius": (3.0, 1.0, 8.0, "float"), "damage": (2.0, 0.0, 12.0, "float")}, magnitude=["damage"])
glyph("darkness", "effect", 2,
      ("Escuridão", "Efeito: o alvo fica envolto em escuridão pulsante (efeito Escuridão do jogo): a visão some aos poucos e volta. Mais suave que Cegar."),
      ("Darkness", "Effect: the target is wrapped in pulsing darkness (the game's Darkness effect): vision fades and returns. Softer than Blind."),
      ["..####..", ".######.", "########", "########", "########", "########", ".######.", "..####.."],
      params={"duration": (200.0, 20.0, 600.0, "int")}, magnitude=["duration"])
glyph("wet", "effect", 1,
      ("Molhar", "Efeito: deixa a criatura molhada por até 60 s e apaga o fogo dela. Molhado: Trovão e Raio ferem mais, Gelo congela mais rápido e mais forte, e Fogo nem pega (vira vapor). As regras estão em data/arcane/interactions."),
      ("Soak", "Effect: leaves the creature wet for up to 60 s and puts out its fire. While wet: Thunder and storm spells hurt more, Frost freezes faster and harder, and Fire fizzles into steam. The rules live in data/arcane/interactions."),
      ["...##...", "...##...", "..####..", ".######.", "########", "########", ".######.", "..####.."],
      params={"duration": (200.0, 40.0, 1200.0, "int")}, magnitude=["duration"])
glyph("lifesteal", "effect", 3,
      ("Roubo de Vida", "Efeito: fere o alvo e devolve a você 60% do dano que realmente causou. Não funciona em si mesmo."),
      ("Life Steal", "Effect: hurts the target and gives you back 60% of the damage actually dealt. Does not work on yourself."),
      ["..#..#..", ".######.", "########", "########", ".######.", "..####..", "...##...", "........"],
      params={"amount": (3.0, 1.0, 16.0, "float"), "ratio": (0.6, 0.1, 1.0, "float")}, magnitude=["amount"])
glyph("life_transfer", "effect", 2,
      ("Transferir Vida", "Efeito: você passa vida ao alvo (1–16), sem nunca cair abaixo de 1 coração."),
      ("Life Transfer", "Effect: you pass health to the target (1-16), never dropping below 1 heart."),
      ["........", "..#..#..", ".######.", "########", ".######.", "..####..", "...##...", "........"],
      params={"amount": (4.0, 1.0, 16.0, "float")}, magnitude=["amount"])
glyph("read_item", "effect", 1,
      ("Ler Item", "Efeito: mostra no chat o item que a criatura segura (ou o item solto no chão): nome, quantidade, durabilidade e encantamentos. Só informa; não muda nada."),
      ("Read Item", "Effect: shows in chat the item the creature is holding (or the dropped item): name, count, durability and enchantments. Informational only; changes nothing."),
      ["..####..", ".#....#.", "#..##..#", "#.#..#.#", "#.#..#.#", "#..##..#", ".#....#.", "..####.."])

glyph("on_kill", "condition", 0,
      ("Ao Matar", "Condição: arma a magia em você: o que vem depois só acontece quando você matar uma criatura (uma vez, por até 60 s). Com forma Eu, age em você."),
      ("On Kill", "Condition: arms the spell on you: what follows only happens when you kill a creature (once, for up to 60 s). With the Self form, it acts on you."),
      ["#......#", ".#....#.", "..#..#..", "...##...", "..####..", ".#.##.#.", "#..##..#", "...##..."])
glyph("on_fall", "condition", 0,
      ("Ao Cair", "Condição: arma a magia em você: o que vem depois só acontece quando você aterrissar depois de cair 3 blocos ou mais (uma vez, por até 60 s)."),
      ("On Fall", "Condition: arms the spell on you: what follows only happens when you land after falling 3 blocks or more (once, for up to 60 s)."),
      ["...##...", "...##...", "...##...", "..####..", ".######.", "........", "########", "........"])
glyph("on_jump", "condition", 0,
      ("Ao Pular", "Condição: arma a magia em você: o que vem depois só acontece quando você pular (uma vez, por até 60 s)."),
      ("On Jump", "Condition: arms the spell on you: what follows only happens when you jump (once, for up to 60 s)."),
      ["........", "...##...", "..####..", ".#.##.#.", "...##...", "...##...", "..#..#..", "########"])
glyph("target_health", "condition", 0,
      ("Vida do Alvo Abaixo de X", "Condição: o que vem depois só acontece se algum alvo criatura estiver com menos de X% da vida (X 5–95, padrão 30). Sem alvo criatura, não passa."),
      ("Target Health Below X", "Condition: what follows only happens if some creature target has less than X% health (X 5-95, default 30). With no creature target, it fails."),
      ["#.#..#.#", "########", "########", ".######.", "..####..", "...##...", "........", "###..###"],
      params={"percent": (30.0, 5.0, 95.0, "int")})
glyph("region", "condition", 0,
      ("Bioma ou Dimensão", "Condição: só acontece no lugar escolhido (kind): 1 Superfície, 2 Nether, 3 End, 4 Quente (deserto, mesa, Nether), 5 Frio (neve), 6 Floresta (floresta, selva, taiga), 7 Oceano, 8 Pântano."),
      ("Biome or Dimension", "Condition: only happens in the chosen place (kind): 1 Overworld, 2 Nether, 3 End, 4 Hot (desert, badlands, Nether), 5 Cold (snow), 6 Forest (forest, jungle, taiga), 7 Ocean, 8 Swamp."),
      ["..####..", ".######.", "##.##.##", "########", "..####..", ".#.##.#.", "#..##..#", "........"],
      params={"kind": (1.0, 1.0, 8.0, "int")})
glyph("holding", "condition", 0,
      ("Segurando Item X", "Condição: só acontece se o item na sua mão principal for do tipo escolhido (kind): 0 mão vazia, 1 espada ou machado, 2 ferramenta, 3 arco, besta ou tridente, 4 comida, 5 bloco, 6 poção, 7 qualquer item."),
      ("Holding Item X", "Condition: only happens if your main-hand item is of the chosen kind: 0 empty hand, 1 sword or axe, 2 tool, 3 bow, crossbow or trident, 4 food, 5 block, 6 potion, 7 any item."),
      ["...##...", "..####..", "...##...", "..####..", ".######.", ".#....#.", "#......#", "........"],
      params={"kind": (1.0, 0.0, 7.0, "int")})
glyph("raining", "condition", 0,
      ("Chuva ou Tempestade", "Condição: só acontece com chuva ou tempestade no mundo (storm 1: só tempestade)."),
      ("Rain or Storm", "Condition: only happens while it rains or storms in the world (storm 1: storms only)."),
      ["..####..", ".######.", "########", "........", ".#.#.#.#", "#.#.#.#.", ".#.#.#.#", "........"],
      params={"storm": (0.0, 0.0, 1.0, "int")})


# ================================================================== FASE 4: glifos medios
def _g(gid, cat, cost, pt, en, icon, **kw):
    glyph(gid, cat, cost, pt, en, icon, **kw)

_g("satellites", "effect", 4,
   ("Satélites", "Efeito: orbes giram ao redor do alvo (1–4, 2 blocos de raio) ferindo quem encostar neles, menos o dono. Duração até 30 s."),
   ("Satellites", "Effect: orbs circle the target (1-4, 2-block radius) hurting whoever touches them, except the owner. Lasts up to 30 s."),
   ["...##...", "#......#", "........", "##.##.##", "........", "#......#", "...##...", "........"],
   params={"count": (2.0, 1.0, 4.0, "int"), "duration": (200.0, 40.0, 600.0, "int"), "damage": (2.0, 0.5, 8.0, "float")}, magnitude=["damage"])
_g("link", "effect", 3,
   ("Elo", "Efeito: liga as duas primeiras criaturas alvo (ou você e o alvo): metade do dano que uma sofre passa para a outra, por até 60 s."),
   ("Link", "Effect: links the first two target creatures (or you and the target): half the damage one takes passes to the other, for up to 60 s."),
   [".##..##.", "#..##..#", "#.####.#", "#..##..#", ".##..##.", "........", "........", "........"],
   params={"duration": (300.0, 40.0, 1200.0, "int")}, magnitude=["duration"])
_g("trail", "effect", 3,
   ("Rastro", "Efeito: o alvo deixa para trás um rastro de brasas (até 24 pontos, 6 s cada) que fere e atrasa quem pisar, menos o dono."),
   ("Trail", "Effect: the target leaves a trail of embers behind (up to 24 points, 6 s each) that hurts and slows whoever steps on it, except the owner."),
   ["........", "......#.", ".....##.", "...###..", "..###...", ".##.....", "##......", "#......."],
   params={"duration": (200.0, 40.0, 600.0, "int"), "damage": (1.5, 0.5, 6.0, "float")}, magnitude=["damage"])
_g("hook", "effect", 2,
   ("Gancho", "Efeito: você é puxado em linha reta até o alvo (criatura, bloco ou ponto), como um cabo preso nele; a queda é anulada. Não puxa o alvo (isso é Atrair)."),
   ("Hook", "Effect: you are pulled in a straight line to the target (creature, block or point), like a cable anchored to it; fall damage is cancelled. It does not pull the target (that is Attract)."),
   ["....###.", "....#.#.", "....###.", "...#....", "..#.....", ".#......", "#.......", "#......."],
   params={"strength": (1.2, 0.5, 3.0, "float")}, magnitude=["strength"])
_g("climb", "effect", 2,
   ("Escalar", "Efeito: por um tempo, quem avança contra uma parede sobe por ela (jogadores: segurando para frente ou pulo; agache para parar). Anula a queda."),
   ("Climb", "Effect: for a while, whoever pushes against a wall climbs it (players: holding forward or jump; sneak to stop). Cancels falling."),
   ["#.......", "#..##...", "#.####..", "#..##...", "#..##...", "#.#..#..", "#.......", "#......."],
   params={"duration": (200.0, 40.0, 1200.0, "int")}, magnitude=["duration"])
_g("phase", "effect", 4,
   ("Atravessar", "Efeito: você atravessa uma parede de até 6 blocos na direção em que olha e sai do outro lado, onde houver espaço para você. Sem espaço, nada acontece."),
   ("Phase", "Effect: you pass through a wall up to 6 blocks thick in the direction you look and come out the other side, where there is room. With no room, nothing happens."),
   ["##....##", "##....##", "##.##.##", "##.##.##", "##.##.##", "##.##.##", "##....##", "##....##"],
   params={"thickness": (4.0, 1.0, 6.0, "int")})
_g("recall", "effect", 3,
   ("Retorno", "Efeito: o primeiro uso marca o lugar onde você está (10 min); o segundo leva você de volta, se estiver na mesma dimensão. Cada uso gasta a mana da magia."),
   ("Recall", "Effect: the first use marks where you stand (10 min); the second takes you back, if in the same dimension. Each use spends the spell's mana."),
   ["..####..", ".#....#.", "#..##..#", "#.#..#.#", "#..##.#.", ".#...##.", "..####..", "........"])
_g("imbue", "effect", 3,
   ("Encantar", "Efeito: a arma na mão do alvo ganha por um tempo (até 5 min) e por poucos golpes (1–10) +2 de dano e um efeito: kind 1 fogo, 2 gelo, 3 raio (+3), 4 veneno. Só vale golpe corpo a corpo."),
   ("Imbue", "Effect: the weapon in the target's hand gains for a while (up to 5 min) and for a few hits (1-10) +2 damage and an effect: kind 1 fire, 2 frost, 3 lightning (+3), 4 venom. Melee only."),
   ["....##..", "...###..", "..###...", ".###....", "###.#...", "##.###..", "#...#...", "........"],
   params={"duration": (1200.0, 200.0, 6000.0, "int"), "kind": (1.0, 1.0, 4.0, "int"), "hits": (6.0, 1.0, 10.0, "int")}, magnitude=["duration"])
_g("petrify", "effect", 4,
   ("Petrificar", "Efeito: o alvo vira pedra por até 15 s: imóvel, sem escolher alvos e com metade do dano recebido. O dano não quebra o efeito (diferente do Sono)."),
   ("Petrify", "Effect: the target turns to stone for up to 15 s: immobile, picking no targets and taking half damage. Damage does not break it (unlike Sleep)."),
   ["..####..", ".######.", "##.##.##", "########", "#.#..#.#", "########", ".######.", "..####.."],
   params={"duration": (60.0, 20.0, 300.0, "int")}, magnitude=["duration"])
_g("acid", "effect", 3,
   ("Ácido", "Efeito: fere ignorando a armadura e corrói as peças de armadura do alvo (até 60 pontos de durabilidade cada, nunca as quebra)."),
   ("Acid", "Effect: hurts ignoring armor and corrodes the target's armor pieces (up to 60 durability points each, never breaking them)."),
   ["...##...", "...##...", "..####..", ".######.", ".######.", ".######.", "..####..", "...##..."],
   params={"amount": (3.0, 1.0, 12.0, "float"), "corrode": (8.0, 0.0, 60.0, "int")}, magnitude=["amount"])
_g("electrify", "effect", 3,
   ("Eletrificar", "Efeito: o dano que o alvo sofre salta 35% para até 2 criaturas num raio de 4. Dura até 30 s."),
   ("Electrify", "Effect: the damage the target takes arcs 35% to up to 2 creatures within 4 blocks. Lasts up to 30 s."),
   ["...###..", "..###...", ".###....", "#######.", "...###..", "..###...", ".##.....", "##......"],
   params={"duration": (200.0, 40.0, 600.0, "int")}, magnitude=["duration"])
# Condutor (glifo proprio desde a rodada 5 de QA): o raio que cai a ate 24 blocos do ponto e atraido para ele.
_g("conduct", "effect", 3,
   ("Condutor", "Efeito: o raio que cair a até 24 blocos do alvo é atraído para ele: criatura, jogador ou bloco. Dura até 30 s."),
   ("Conductor", "Effect: lightning striking within 24 blocks of the target is drawn to it: creature, player or block. Lasts up to 30 s."),
   ["....#...", "...##...", "..##....", ".#######", "....##..", "...##...", "..#.....", "..#....."],
   params={"duration": (200.0, 40.0, 600.0, "int")}, magnitude=["duration"])
# Carinho volta (QA rodada 2, item 24): so o efeito de coracoes, em animais. Nao e mais alias de Cura.
# Teste em jogo de 30 nov: Carinho so mostra os coracoes, sem curar (Everton).
_g("pet", "effect", 2,
   ("Carinho", "Efeito: faz aparecer corações sobre os animais. Só visual: não cura. Não afeta jogadores nem criaturas hostis."),
   ("Pet", "Effect: makes hearts appear over animals. Visual only: it does not heal. Does not affect players or hostile creatures."),
   [".##..##.", "########", "########", "########", ".######.", "..####..", "...##...", "........"])
_g("contagion", "effect", 3,
   ("Contágio", "Efeito: os efeitos nocivos do alvo (e o fogo) passam para as criaturas num raio de 1,5–8, com 60% da duração. Sem efeito nocivo no alvo, nada acontece."),
   ("Contagion", "Effect: the target's harmful effects (and fire) spread to creatures within 1.5-8 blocks, at 60% duration. With no harmful effect on the target, nothing happens."),
   ["..#..#..", ".#.##.#.", "#.####.#", "..####..", "..####..", "#.####.#", ".#.##.#.", "..#..#.."],
   params={"radius": (4.0, 1.5, 8.0, "float")})
_g("reanimate", "effect", 6,
   ("Reanimar Aliado", "Efeito: ergue, perto do alvo, uma criatura que morreu há pouco (até 2 min, não jogador nem chefe), com metade da vida, que luta por você: nunca ataca você nem outros aliados seus e vai atrás de quem agrediu você ou de quem você agrediu. Máximo de 2 por vez e duração de até 2 min."),
   ("Reanimate Ally", "Effect: raises, near the target, a creature that died recently (up to 2 min ago, not a player or boss) at half health, fighting for you: it never attacks you or your other allies and goes after whoever hurt you or whoever you hurt. At most 2 at a time, lasting up to 2 min."),
   ["..####..", ".######.", "##.##.##", "########", "..####..", ".#.##.#.", "#......#", "#......#"],
   params={"duration": (600.0, 100.0, 2400.0, "int")}, magnitude=["duration"])
_g("revive", "effect", 6,
   ("Reanimar Jogador", "Efeito: traz de volta, uma vez por morte, um jogador que morreu há até 2 min num raio de 16 blocos de você (Área aumenta o raio). Ele volta no ponto da morte com metade da vida, e você perde metade da sua vida restante. Exige uma Potência: sem ela, nada acontece. Não ergue criaturas (para isso, use Reanimar Aliado)."),
   ("Revive Player", "Effect: brings back, once per death, a player who died up to 2 min ago within 16 blocks of you (Area widens the radius). They return at the point of death with half health, and you lose half your remaining health. Requires a Potency: without it, nothing happens. Does not raise creatures (use Reanimate Ally for those)."),
   ["..####..", ".######.", "#.#..#.#", "########", "..#..#..", ".######.", "#.#..#.#", "..####.."],
   params={"radius": (16.0, 4.0, 32.0, "float")})
_g("sense", "effect", 1,
   ("Sentir", "Efeito: só você percebe as criaturas vivas num raio de 4–32 blocos, mesmo atrás de paredes ou invisíveis (partículas só para você) e vê quantas são e quantas hostis."),
   ("Sense", "Effect: only you perceive living creatures within 4-32 blocks, even behind walls or invisible (particles for you only), and see how many there are and how many hostile."),
   ["........", "..####..", ".#.##.#.", "#..##..#", "#..##..#", ".#.##.#.", "..####..", "........"],
   params={"radius": (16.0, 4.0, 32.0, "float")})
_g("arcane_sight", "effect", 2,
   ("Visão Arcana", "Efeito: visão noturna por um tempo e mostra, só para você, resíduos de magia e inscrições num raio de até 32 blocos, com a contagem."),
   ("Arcane Sight", "Effect: night vision for a while and shows, for you only, magic residues and inscriptions within up to 32 blocks, with the count."),
   ["..####..", ".#....#.", "#.#..#.#", "#.####.#", "#.####.#", "#.#..#.#", ".#....#.", "..####.."],
   params={"duration": (400.0, 100.0, 1200.0, "int"), "radius": (24.0, 8.0, 32.0, "float")}, magnitude=["duration"])
_g("emit_signal", "effect", 1,
   ("Emitir Sinal", "Efeito: acende por instantes (0,5 a 10 s) um bloco de Sinal Arcano no ar onde o alvo está, que emite redstone 15 e some sozinho. Só ocupa espaço vazio; máximo 4 por conjuração."),
   ("Emit Signal", "Effect: briefly lights (0.5 to 10 s) an Arcane Signal block in the air where the target is; it emits redstone 15 and vanishes on its own. Only fills empty space; at most 4 per cast."),
   ["...##...", "..#..#..", ".#.##.#.", "#.#..#.#", "#.#..#.#", ".#.##.#.", "..#..#..", "...##..."],
   params={"duration": (40.0, 10.0, 200.0, "int")})
_g("dispel", "effect", 3,
   ("Dissipar", "Efeito: nos outros, tira efeitos benéficos e estados mágicos (Refletir, Eletrificar, Elo, Molhado, Marca); em você, tira os nocivos (Maldição, Silêncio, Petrificar, Medo, Sono) e o fogo."),
   ("Dispel", "Effect: on others, removes beneficial effects and magic states (Reflect, Electrify, Link, Wet, Mark); on yourself, removes harmful ones (Curse, Silence, Petrify, Fear, Sleep) and fire."),
   ["#......#", ".#....#.", "..#..#..", "...##...", "...##...", "..#..#..", ".#....#.", "#......#"])
_g("reflect", "effect", 3,
   ("Refletir", "Efeito: por até 20 s, projéteis que acertam o alvo voltam para quem os lançou e 40% do dano de perto volta ao agressor. Vale para você também."),
   ("Reflect", "Effect: for up to 20 s, projectiles hitting the target fly back at their shooter and 40% of melee damage returns to the attacker. Works on you too."),
   ["...##...", "..####..", ".##..##.", "##.##.##", "##.##.##", ".##..##.", "..####..", "...##..."],
   params={"duration": (100.0, 20.0, 400.0, "int")}, magnitude=["duration"])
_g("silence", "effect", 3,
   ("Silêncio", "Efeito: o alvo não consegue conjurar por até 30 s (jogadores e magos). Não afeta golpes comuns."),
   ("Silence", "Effect: the target cannot cast for up to 30 s (players and mages). Does not affect ordinary attacks."),
   ["..####..", ".#....#.", "#.#..#.#", "#......#", "#.####.#", ".#....#.", "..####..", "#......#"],
   params={"duration": (100.0, 20.0, 600.0, "int")}, magnitude=["duration"])
_g("drain_mana", "effect", 2,
   ("Drenar Mana", "Efeito: tira até 5–100 de mana de jogadores alvo e passa para você. Não afeta criaturas sem mana."),
   ("Drain Mana", "Effect: takes 5-100 mana from target players and gives it to you. Does not affect creatures without mana."),
   ["..####..", ".######.", "#.####.#", "########", "########", ".######.", "..####..", "...##..."],
   params={"amount": (20.0, 5.0, 100.0, "float")}, magnitude=["amount"])
_g("swap", "effect", 3,
   ("Troca", "Efeito: você e a primeira criatura alvo trocam de lugar (mesma dimensão)."),
   ("Swap", "Effect: you and the first target creature trade places (same dimension)."),
   ["..###...", ".#...#..", "#.....#.", ".#...#..", "..#####.", "..#...#.", "...#.#..", "....#..."])
_g("reveal", "effect", 2,
   ("Revelar", "Efeito: tira a invisibilidade e faz brilhar por 5 s as criaturas num raio de 3–24 blocos, e conta quantas estavam escondidas."),
   ("Reveal", "Effect: removes invisibility and makes creatures within 3-24 blocks glow for 5 s, counting how many were hidden."),
   ["...##...", "#..##..#", ".#.##.#.", "..####..", "########", "..####..", ".#.##.#.", "#..##..#"],
   params={"radius": (12.0, 3.0, 24.0, "float")})
_g("decoy", "effect", 2,
   ("Chamariz", "Efeito: uma ilusão no ponto mirado atrai criaturas num raio de 20 blocos e elas deixam de te escolher como alvo por até 15 s."),
   ("Decoy", "Effect: an illusion at the aimed spot draws creatures within 20 blocks and they stop picking you as a target for up to 15 s."),
   ["..####..", ".#....#.", "#.#..#.#", "#......#", "#.####.#", ".#....#.", "..####..", "........"],
   params={"duration": (100.0, 20.0, 300.0, "int")}, magnitude=["duration"])
_g("curse", "effect", 3,
   ("Maldição", "Efeito: por até 2 min o alvo leva 25% a mais de dano e não recupera vida. Dissipar em si mesmo tira."),
   ("Curse", "Effect: for up to 2 min the target takes 25% more damage and cannot recover health. Dispel on yourself removes it."),
   ["#..##..#", ".#.##.#.", "..####..", "########", "#.####.#", "..#..#..", ".#.##.#.", "#..##..#"],
   params={"duration": (300.0, 60.0, 2400.0, "int")}, magnitude=["duration"])

_g("after_hits", "condition", 0,
   ("Após N Acertos", "Condição: arma a magia em você: o que vem depois só acontece depois de você acertar N golpes em outras criaturas (N 2–10, padrão 3; por até 60 s)."),
   ("After N Hits", "Condition: arms the spell on you: what follows only happens after you land N hits on other creatures (N 2-10, default 3; for up to 60 s)."),
   ["#.#.#.#.", "#.#.#.#.", "#.#.#.#.", "#.#.#.#.", "........", "########", "........", "........"],
   params={"n": (3.0, 2.0, 10.0, "int")})
_g("on_signal", "condition", 0,
   ("Ativar por Sinal", "Condição: em uma inscrição no mundo, troca o gatilho: ela dispara quando o bloco recebe sinal de redstone (na subida do sinal), tendo como origem a criatura mais perto (6 blocos). Fora de inscrições, não faz nada."),
   ("Activate on Signal", "Condition: in a world inscription, changes the trigger: it fires when the block receives a redstone signal (on the rising edge), using the nearest creature (6 blocks) as origin. Outside inscriptions it does nothing."),
   ["...##...", "...##...", "..####..", "...##...", "...##...", "...##...", "..####..", "...##..."])

_g("on_near", "condition", 0,
   ("Ativar por Proximidade", "Condição: em uma inscrição no mundo, troca o gatilho: ela dispara quando uma criatura chega a 2,5 blocos do bloco (a criatura mais perto é a origem). Fora de inscrições, não faz nada."),
   ("Activate on Proximity", "Condition: in a world inscription, changes the trigger: it fires when a creature comes within 2.5 blocks of the block (the nearest creature is the origin). Outside inscriptions it does nothing."),
   ["#......#", ".#....#.", "..#..#..", "...##...", "...##...", "..#..#..", ".#....#.", "#......#"][::-1])
_g("persistence", "modifier", 3,
   ("Persistência", "Modificador: o desenho não se desfaz ao disparar. Sem ele, uma inscrição no mundo (armadilha, runa) some depois de disparar uma vez."),
   ("Persistence", "Modifier: the drawing does not fade when it fires. Without it, a world inscription (trap, rune) disappears after firing once."),
   ["..####..", ".#....#.", "#..##..#", "#.#..#.#", "#.#..#.#", "#..##..#", ".#....#.", "..####.."][::-1],
   scope={"target": "flag", "kind": "effect", "mutate": {}})

_g("stealth", "modifier", 2,
   ("Furtivo", "Modificador: a magia deixa menos rastro: o resíduo no mundo dura 1/4 do tempo e a conjuração não faz som nem partículas. Não esconde o efeito em si."),
   ("Stealth", "Modifier: the spell leaves less trace: the world residue lasts 1/4 as long and casting makes no sound or particles. It does not hide the effect itself."),
   ["........", "..####..", ".#....#.", "#......#", "#.#..#.#", "#......#", ".#....#.", "........"],
   scope={"target": "flag", "kind": "effect", "mutate": {}})
_g("false_trace", "modifier", 2,
   ("Falso Rastro", "Modificador: o resíduo no mundo leva uma assinatura falsa (que não é a sua) e a magia deixa um segundo resíduo isca a até 10 blocos. Quem analisa o resíduo é enganado."),
   ("False Trace", "Modifier: the world residue carries a false signature (not yours) and the spell leaves a second decoy residue up to 10 blocks away. Whoever analyzes the residue is fooled."),
   ["#......#", ".#....#.", "..#..#..", "...##...", "...##...", "..#..#..", ".#....#.", "#......#"],
   scope={"target": "flag", "kind": "effect", "mutate": {}})
_g("overcharge", "modifier", 3,
   ("Sobrecarga", "Modificador: dobra a força do efeito anterior (dano, cura, empurrão, raio, potência) e 50% de duração, mas você sofre 1 coração de dano mágico a cada efeito sobrecarregado (nunca fatal: só se você tiver mais de 1,5 coração). Mais forte que Potência, com preço."),
   ("Overcharge", "Modifier: doubles the previous effect's strength (damage, heal, push, radius, power) and 50% more duration, but you take 1 heart of magic damage per overcharged effect (never fatal: only if you have more than 1.5 hearts). Stronger than Power, with a price."),
   ["...##...", "..####..", ".######.", "...##...", ".######.", "..####..", "...##...", "........"],
   scope={"target": "previous_effect", "kind": "effect",
          "mutate": {"amount": {"op": "multiply", "value": 2.0}, "strength": {"op": "multiply", "value": 2.0},
                     "power": {"op": "multiply", "value": 2.0}, "radius": {"op": "multiply", "value": 1.5},
                     "duration": {"op": "multiply", "value": 1.5}, "overcharge": {"op": "put", "value": 1.0}}})
_g("bind", "modifier", 2,
   ("Vincular", "Modificador: prende à sua presença o efeito de poção anterior (Lentidão, Veneno, Cegar, Velocidade...) posto em outra criatura: ele acaba quando você morre, sai do mundo ou fica a mais de 40 blocos dela. Em você mesmo e em efeitos que não são de poção, o Vincular não faz nada."),
   ("Bind", "Modifier: ties the previous potion-type effect (Slow, Poison, Blind, Speed...) on another creature to your presence: it ends when you die, leave the world or are more than 40 blocks away from it. On yourself and on non-potion effects, Bind does nothing."),
   ["..####..", ".#....#.", ".#....#.", "########", "########", ".#....#.", ".#....#.", "..####.."],
   scope={"target": "previous_effect", "kind": "effect", "mutate": {"bind": {"op": "put", "value": 1.0}}})

# ================================================================== FASE 5: sistemas novos
_g("pocket", "effect", 2,
   ("Bolso Arcano", "Efeito: abre o seu Bolso Arcano, um espaço de 13 itens só seu (como um Baú do Fim), que permanece quando você morre. Não abre durante combate recente nem aceita shulkers, o grimório ou páginas."),
   ("Arcane Pocket", "Effect: opens your Arcane Pocket, a 13-item space only yours (like an Ender Chest) that stays with you when you die. It will not open during recent combat nor accept shulkers, the grimoire or pages."),
   ["..####..", ".#....#.", "..####..", ".######.", "##.##.##", "##.##.##", ".######.", "..####.."])
_g("focus", "form", 2,
   ("Foco", "Forma: entrega só a criatura viva sob a sua mira (até 24 blocos, não atravessa paredes). Não toca blocos nem pontos vazios e não faz efeito próprio: serve para Atrair, Marcar, Elo e outros que só fazem sentido com uma criatura. Sem criatura na mira, a magia falha e não gasta mana. Combina com Segurar ou Alternar (canal). Foco mira o que está na sua mira; para o que está mais perto de você, use Foco seguido de Mais Próximo."),
   ("Focus", "Form: delivers only the living creature under your aim (up to 24 blocks, never through walls). It does not touch blocks or empty points and has no effect of its own: made for Attract, Mark, Link and others that only make sense on a creature. With no creature in your aim the spell fails and costs no mana. Pairs with Hold or Toggle (channel). Focus takes what is under your aim; for whatever is closest to you, use Focus followed by Nearest."),
   ["...##...", "..#..#..", ".#.##.#.", "##.##.##", "##.##.##", ".#.##.#.", "..#..#..", "...##..."],
   params={"range": (24.0, 4.0, 48.0, "float")}, comp=FORM_COMP)
_g("restore", "effect", 4,
   ("Restaurar", "Efeito: recompõe, num raio de 2–16 blocos (padrão 10), aos poucos, os blocos que magias destruíram nos últimos 2 minutos (explosões, Cortar, Dano, gelo e fogo), onde ninguém construiu depois. Não devolve itens: explosões não soltam loot (configurável). Cobra um pouco de mana por bloco que volta."),
   ("Restore", "Effect: recomposes, within 2-16 blocks (default 10), gradually, the blocks spells destroyed in the last 2 minutes (explosions, Cut, Damage, ice and fire), where nobody has built since. It returns no items: explosions drop no loot (configurable). Charges a little mana per block that comes back."),
   ["#.####.#", "#.#..#.#", "..#.##..", "###..###", "###..###", "..##.#..", "#.#..#.#", "#.####.#"],
   params={"radius": (10.0, 2.0, 16.0, "float")}, magnitude=["radius"])
_g("chorus", "modifier", 2,
   ("Coro", "Modificador: a magia só dispara se 2–4 jogadores a conjurarem juntos, dentro do círculo que aparece no chão ao redor de quem começa (raio 8, 3 s para os outros). Todos precisam ter a mesma magia. A força sobe 35% por participante extra (máx. x2,4) e a mana é dividida entre eles. Sem gente suficiente, nada acontece e ninguém paga."),
   ("Chorus", "Modifier: the spell only fires if 2-4 players cast it together, inside the circle that appears on the ground around whoever starts (radius 8, 3 s for the others). Everyone needs the same spell. Strength rises 35% per extra participant (max x2.4) and the mana is split among them. Without enough people nothing happens and nobody pays."),
   ["..#..#..", ".#.##.#.", "#..##..#", ".#.##.#.", "..#..#..", ".#.##.#.", "#..##..#", ".#.##.#."],
   params={"min": (2.0, 2.0, 4.0, "int")},
   scope={"target": "flag", "kind": "effect", "mutate": {}})
# ---------------------------------------------------------------- raridade (tier 1-4) e familias (especialidades de dungeon)
# ------------------------------------------------------------------ RODADA 23 NOV (TARDE)
_g("on_barrier_break", "condition", 0,
   ("Ao Quebrar a Barreira", "Condição: o que vem depois espera alguém quebrar na mão ou com ferramenta um bloco (explosões e magias não quebram barreira) da barreira desta magia; roda uma vez, no ponto da quebra, nas criaturas a até 3 blocos dali. A barreira sumir sozinha não conta. Sem barreira, nunca acontece. Espera até 15 min."),
   ("On Barrier Break", "Condition: what follows waits for someone to break by hand or with a tool a block (explosions and spells do not break barriers) of this spell's barrier; it runs once, at the break point, on creatures within 3 blocks of it. The barrier fading by itself does not count. Without a barrier it never happens. Waits up to 15 min."),
   ["########", "#..#...#", "#..#...#", "#...#..#", "#..#...#", "#...#..#", "#..#...#", "########"])

_g("pierce", "modifier", 8,
   ("Perfurar", "Modificador: +20% do dano do efeito anterior vira perfurante, que ignora armadura, encantamentos de proteção, Resistência, a redução do Petrificar e a dureza de chefes. Empilha sem limite (5 camadas = 100%), mas cada Perfurar a mais na mesma magia custa o dobro do anterior."),
   ("Pierce", "Modifier: +20% of the previous effect's damage becomes piercing, ignoring armor, protection enchantments, Resistance, Petrify's reduction and boss toughness. Stacks without limit (5 layers = 100%), but each extra Pierce in the same spell costs double the previous one."),
   ["#.......", ".##.....", ".####...", "..#####.", "..#####.", ".####...", ".##.....", "#......."],
   scope={"target": "previous_effect", "kind": "effect", "mutate": {"pierce": {"op": "stack", "value": 0.2}}})

# ------------------------------------------------------------------ RODADA 23 NOV: lista aceita
_g('seal_creature', 'effect', 9,
   ('Selamento', 'Efeito: correntes douradas prendem a criatura por 2 s e depois a banem para dentro de um item (Criatura Selada), que a solta de novo ao ser usado num bloco. A sua mana máxima precisa alcançar o nível da criatura (vida + armadura); se não alcançar, as correntes se partem. Chefes resistem; jogadores só ficam presos, e só se a sua mana máxima alcançar a deles.'),
   ('Seal', "Effect: golden chains hold the creature for 2 s and then banish it into an item (Sealed Creature), which releases it again when used on a block. Your max mana must reach the creature's level (health + armor); otherwise the chains snap. Bosses resist; players are only held, and only if your max mana reaches theirs."),
   ['#..##..#', '.#.##.#.', '..####..', '########', '########', '..####..', '.#.##.#.', '#..##..#'])
_g('read_residue', 'effect', 3,
   ('Ler Resíduo', 'Efeito: no resíduo de magia mais perto do ponto mirado (até 8 blocos), mostra quantos glifos a magia tinha e em que ordem. Os que você não conhece aparecem como ???.'),
   ('Read Residue', 'Effect: on the spell residue closest to the aimed point (up to 8 blocks), shows how many glyphs the spell had and in which order. The ones you do not know show as ???.'),
   ['........', '.#.#.#..', '........', '#.#.#.#.', '........', '.#.#.#..', '........', '###.###.'])
_g('track_possession', 'effect', 4,
   ('Rastrear Posse', 'Efeito: sente para que lado está o SEU grimório perdido ou roubado (no chão, com alguém, numa bancada de estudo ou dentro de uma Hidra), até 500 blocos e na mesma dimensão. A direção tem erro de até 30 graus, que diminui ao chegar perto.'),
   ('Track Possession', 'Effect: senses which way YOUR lost or stolen grimoire is (on the ground, with someone, on a study desk or inside a Hydra), up to 500 blocks and in the same dimension. The direction is off by up to 30 degrees, less as you get closer.'),
   ['...#....', '..###...', '.#.#.#..', '...#....', '...#....', '.#####..', '.#...#..', '.#####..'])
_g('paired_portal', 'effect', 8,
   ('Portal Pareado', 'Efeito: liga onde você está ao ponto mirado por alguns segundos (até 30 s): quem entra num círculo sai no outro. Não atravessa dimensões.'),
   ('Paired Portal', 'Effect: links where you stand to the aimed point for a few seconds (up to 30 s): whoever steps into one circle comes out of the other. Does not cross dimensions.'),
   ['.##..##.', '#..##..#', '#..##..#', '.##..##.', '........', '.##..##.', '#..##..#', '.##..##.'],
   params={'duration': (200.0, 40.0, 600.0, 'int')}, magnitude=['duration'])
_g('counterspell', 'effect', 6,
   ('Contramagia', 'Efeito: interrompe magias. Depois de "Ao Ver Conjuração", anula a magia que você viu ser lançada se a força desta (mana com carga, ritual e cristal) for pelo menos o custo daquela; quem lançou perde a mana. Sem essa condição, corta o que os alvos estão canalizando (carregar, segurar, alternar).'),
   ('Counterspell', 'Effect: interrupts spells. After "On Seeing a Cast", it cancels the spell you saw being cast if this one\'s strength (mana with charge, ritual and crystal) is at least that spell\'s cost; the caster loses the mana. Without that condition, it cuts what the targets are channeling (charge, hold, toggle).'),
   ['#......#', '.#....#.', '..#..#..', '...##...', '...##...', '..#..#..', '.#....#.', '#......#'],
   params={'strength': (1.0, 0.5, 3.0, 'float')})
_g('lock', 'effect', 3,
   ('Trancar', 'Efeito: a porta, alçapão, portão ou baú mirado só abre para você e para os seus convidados. Fica 20 vezes mais duro de quebrar para os outros (não inquebrável). Dissipar tira a tranca (o dono, de graça; os outros, com magia forte).'),
   ('Lock', 'Effect: the aimed door, trapdoor, gate or chest only opens for you and your guests. It becomes 20 times harder for others to break (not unbreakable). Dispel removes the lock (free for the owner; others need a strong spell).'),
   ['..####..', '.#....#.', '.#....#.', '########', '###..###', '###..###', '####.###', '########'])
_g('seal_bench', 'effect', 12,
   ('Selar Bancada', 'Efeito: a bancada mirada só obedece a você: ninguém mais a abre, pega o seu grimório pousado nela ou estuda nela. Dura até você tirar o selo com Dissipar; outros magos precisam de uma magia forte (30 de mana ou mais) para quebrá-lo.'),
   ('Seal Workbench', 'Effect: the aimed workbench obeys only you: nobody else opens it, takes your grimoire resting on it or studies on it. Lasts until you remove it with Dispel; other mages need a strong spell (30+ mana) to break it.'),
   ['########', '#......#', '#.####.#', '#.#..#.#', '#.####.#', '#......#', '########', '.#....#.'])
_g('baptize', 'effect', 4,
   ('Batizar', 'Efeito: dá nome à área em volta do ponto mirado (raio 4 a 128). O nome é o nome desta magia. Quem entra vê o nome como título. Cada mago tem até 5 áreas batizadas.'),
   ('Baptize', "Effect: names the area around the aimed point (radius 4 to 128). The name is this spell's name. Anyone who enters sees it as a title. Each mage can have up to 5 named areas."),
   ['...##...', '..####..', '...##...', '########', '...##...', '...##...', '..#..#..', '.#....#.'],
   params={'radius': (24.0, 4.0, 128.0, 'float')}, magnitude=['radius'])
_g('mend', 'effect', 6,
   ('Remendar', 'Efeito: devolve 10% da durabilidade máxima do item na mão do alvo. Fraco e caro de propósito: não substitui o Remendo do encantamento.'),
   ('Mend', "Effect: restores 10% of the max durability of the target's held item. Weak and expensive on purpose: it does not replace the Mending enchantment."),
   ['......##', '.....##.', '....##..', '...##...', '..##.#..', '.##...#.', '##.....#', '#.......'],
   params={'strength': (1.0, 0.5, 3.0, 'float')}, magnitude=['strength'])
_g('organize', 'effect', 2,
   ('Organizar', 'Efeito: junta pilhas iguais e ordena o baú mirado; sem baú, organiza o inventário do alvo (a barra de atalhos fica como está).'),
   ('Organize', "Effect: merges equal stacks and sorts the aimed chest; without a chest, sorts the target's inventory (the hotbar is left alone)."),
   ['###.###.', '###.###.', '........', '###.###.', '###.###.', '........', '###.###.', '###.###.'])
_g('silent_step', 'effect', 3,
   ('Passo Surdo', 'Efeito: por um tempo (até 5 min), tudo que o alvo faz para se mover não faz som nem vibração: passos, pulos, quedas, nado e voo. O Warden e os sensores sculk não percebem.'),
   ('Silent Step', 'Effect: for a while (up to 5 min), everything the target does to move makes no sound and no vibration: steps, jumps, falls, swimming and flying. The Warden and sculk sensors do not notice.'),
   ['........', '.##.....', '.##..##.', '.....##.', '##......', '##..##..', '....##..', '#......#'],
   params={'duration': (1200.0, 200.0, 6000.0, 'int')}, magnitude=['duration'])
_g('mark_point', 'effect', 1,
   ('Marcar Ponto', 'Efeito: guarda o ponto mirado para você (até 3; o mais antigo sai) e mostra, só para você, uma coluna de luz nele por 1 minuto. Lembrar lista os pontos guardados.'),
   ('Mark Point', 'Effect: saves the aimed point for you (up to 3; the oldest goes) and shows, only to you, a column of light on it for 1 minute. Remember lists the saved points.'),
   ['...##...', '..####..', '..####..', '...##...', '...##...', '...##...', '..####..', '.######.'],
   params={'duration': (1200.0, 200.0, 12000.0, 'int')}, magnitude=['duration'])
_g('collect', 'effect', 2,
   ('Recolher', 'Efeito: puxa até você todos os itens soltos num raio de 8 a 32 blocos (bem mais longe que pegar do chão).'),
   ('Collect', 'Effect: pulls every loose item within 8 to 32 blocks to you (much farther than picking things up).'),
   ['#..#..#.', '.#.#.#..', '..###...', '########', '..###...', '.#.#.#..', '#..#..#.', '........'],
   params={'radius': (16.0, 8.0, 32.0, 'float')}, magnitude=['radius'])
_g('donate_mana', 'effect', 1,
   ('Doar Mana', 'Efeito: passa mana sua para os jogadores alvo (até a quantidade escolhida); chega 80% do que sai de você.'),
   ('Donate Mana', 'Effect: passes your mana to the target players (up to the chosen amount); 80% of what leaves you arrives.'),
   ['..#.....', '.###....', '..#..#..', '....###.', '.....#..', '........', '#####...', '........'],
   params={'amount': (20.0, 5.0, 200.0, 'float')})
_g('warm', 'effect', 2,
   ('Aquecer', 'Efeito: o inverso de Congelar. Tira o frio e a lentidão das criaturas alvo e derrete gelo e neve perto delas.'),
   ('Warm', 'Effect: the reverse of Freeze. Removes cold and slowness from the target creatures and melts ice and snow near them.'),
   ['...#....', '..#.#...', '..#.#...', '.#...#..', '.#.#.#..', '#..#..#.', '#.###.#.', '.#####..'],
   params={'radius': (3.0, 1.0, 8.0, 'float')}, magnitude=['radius'])
_g('rest_zone', 'effect', 4,
   ('Zona de Descanso', 'Efeito: regeneração lenta e fome mais lenta nos alvos, mas só em quem não deu nem levou dano nos últimos 2 minutos. Combine com Zona e um filtro (Aliados, Exceto Eu...) para a lista de quem descansa.'),
   ('Rest Zone', 'Effect: slow regeneration and slower hunger on the targets, but only for those who neither dealt nor took damage in the last 2 minutes. Combine with Zone and a filter (Allies, Not Me...) for the list of who rests.'),
   ['........', '..####..', '.#....#.', '#..##..#', '#.####.#', '########', '#......#', '#......#'])
_g('last_breath', 'effect', 10,
   ('Fôlego Final', 'Efeito: pelos próximos 10 minutos, a primeira morte do alvo vira 1 de vida, com a animação do totem e um clarão. Só uma vez por dia de jogo para cada criatura.'),
   ('Last Breath', "Effect: for the next 10 minutes, the target's first death becomes 1 health instead, with the totem animation and a flash. Only once per game day for each creature."),
   ['..#..#..', '.##..##.', '########', '########', '.######.', '..####..', '...##...', '........'])
_g('cook', 'effect', 2,
   ('Cozinhar', 'Efeito: assa até 5 comidas cruas por vez (itens no chão perto dos alvos ou na sua mão secundária). Não serve para metal nem para outras receitas de fornalha.'),
   ('Cook', 'Effect: roasts up to 5 raw foods at a time (items on the ground near the targets or in your off hand). Does not work on metal or other furnace recipes.'),
   ['..#.#...', '.#.#....', '..#.#...', '########', '#......#', '#......#', '.######.', '........'])
_g('dry', 'effect', 1,
   ('Secar', 'Efeito: seca as criaturas alvo (tira o molhado e o fogo); perto dos alvos, esponja molhada seca e lama vira terra.'),
   ('Dry', 'Effect: dries the target creatures (removes wetness and fire); near the targets, wet sponges dry and mud turns to dirt.'),
   ['...#....', '..###...', '.#####..', '.#####..', '..###...', '........', '#.#.#.#.', '.#.#.#..'],
   params={'radius': (2.0, 1.0, 6.0, 'float')}, magnitude=['radius'])
_g('harvest', 'effect', 2,
   ('Colheita', 'Efeito: colhe as plantações maduras em volta dos alvos (raio até 16) e replanta.'),
   ('Harvest', 'Effect: harvests the ripe crops around the targets (radius up to 16) and replants them.'),
   ['#..#..#.', '#..#..#.', '.#.#.#..', '..###...', '...#....', '...#....', '#######.', '........'],
   params={'radius': (5.0, 1.0, 16.0, 'float')}, magnitude=['radius'])
_g('herd', 'effect', 2,
   ('Pastorear', 'Efeito: os animais alvo seguem você por um tempo (até 1 min).'),
   ('Herd', 'Effect: the target animals follow you for a while (up to 1 min).'),
   ['......#.', '.....##.', '..####..', '.#####..', '.#...#..', '........', '#..#..#.', '#..#..#.'],
   params={'duration': (400.0, 100.0, 1200.0, 'int')}, magnitude=['duration'])
_g('echo', 'effect', 2,
   ('Eco', 'Efeito: um pulso mostra, só para você, o contorno das cavernas em volta (pontos de luz nas paredes escondidas), num raio de até 32.'),
   ('Echo', 'Effect: a pulse shows, only to you, the outline of the caves around you (dots of light on hidden walls), within up to 32 blocks.'),
   ['#......#', '.#....#.', '..#..#..', '...##...', '..#..#..', '.#....#.', '#......#', '........'],
   params={'radius': (20.0, 4.0, 32.0, 'float')}, magnitude=['radius'])
_g('prospect', 'effect', 2,
   ('Prospecção', 'Efeito: dá uma dica vaga dos minérios em volta (poucos, alguns, muitos), qual é o mais comum e para que lado fica o maior veio.'),
   ('Prospect', 'Effect: gives a vague hint of the ores around (few, some, many), which is the most common and which way the biggest vein lies.'),
   ['....###.', '...#..#.', '..#..#..', '.#..#...', '#.##....', '.#.#....', '#...#...', '#....#..'],
   params={'radius': (12.0, 4.0, 24.0, 'float')}, magnitude=['radius'])
_g('remember', 'effect', 1,
   ('Lembrar', 'Efeito: mostra onde você morreu e onde dormiu pela última vez, e os pontos que marcou.'),
   ('Remember', 'Effect: shows where you last died and last slept, and the points you marked.'),
   ['..####..', '.#....#.', '#..#...#', '#..#...#', '#..###.#', '#......#', '.#....#.', '..####..'])
_g('echo_past', 'effect', 5,
   ('Eco do Passado', 'Efeito: mostra, só para você, silhuetas de onde os jogadores passaram nos últimos 10 minutos e brilhos onde a magia mudou o terreno há pouco, em volta do ponto mirado.'),
   ('Echo of the Past', 'Effect: shows, only to you, silhouettes of where players walked in the last 10 minutes and glows where magic changed the terrain recently, around the aimed point.'),
   ['..##....', '..##..#.', '.####...', '#.##.#..', '..##....', '.#..#.#.', '.#..#...', '#....#..'],
   params={'radius': (12.0, 4.0, 32.0, 'float')}, magnitude=['radius'])
_g('arcane_fireworks', 'effect', 1,
   ('Fogos Arcanos', 'Efeito: estouros coloridos de fogos sobre os alvos. Só luz e som, sem dano.'),
   ('Arcane Fireworks', 'Effect: colorful firework bursts over the targets. Only light and sound, no damage.'),
   ['#..#..#.', '.#.#.#..', '..###...', '###.###.', '..###...', '.#.#.#..', '#..#..#.', '...#....'])
_g('flower_trail', 'effect', 1,
   ('Rastro de Flores', 'Efeito: por um tempo, o alvo deixa flores na grama por onde anda.'),
   ('Flower Trail', 'Effect: for a while, the target leaves flowers on the grass wherever it walks.'),
   ['.#......', '###.....', '.#...#..', '.#..###.', '.#...#..', '##...#..', '.#..##..', '########'],
   params={'duration': (600.0, 100.0, 2400.0, 'int')}, magnitude=['duration'])
_g('bubbles', 'effect', 1,
   ('Bolhas', 'Efeito: bolhas estouram em volta da cabeça do alvo por um tempo.'),
   ('Bubbles', "Effect: bubbles pop around the target's head for a while."),
   ['.##.....', '#..#..#.', '.##..#.#', '......#.', '..##....', '.#..#...', '.#..#...', '..##....'],
   params={'duration': (400.0, 100.0, 2400.0, 'int')}, magnitude=['duration'])
_g('tickle', 'effect', 1,
   ('Cócegas', 'Efeito: o alvo não consegue ficar parado: dá pulinhos e risadas por alguns segundos.'),
   ('Tickle', 'Effect: the target cannot keep still: it hops and giggles for a few seconds.'),
   ['#.#.#.#.', '.#.#.#..', '........', '..####..', '.#....#.', '.#.##.#.', '..####..', '........'],
   params={'duration': (80.0, 20.0, 400.0, 'int')}, magnitude=['duration'])
_g('twirl', 'effect', 1,
   ('Pirueta', 'Efeito: o alvo dá uma volta inteira em um segundo.'),
   ('Twirl', 'Effect: the target spins a full turn in one second.'),
   ['..####..', '.#....#.', '#......#', '#..#...#', '#...#..#', '.#...##.', '..###.#.', '......#.'],
   params={'duration': (20.0, 20.0, 200.0, 'int')})
_g('playful_shadow', 'effect', 1,
   ('Sombra Brincalhona', 'Efeito: uma sombrinha pula em volta dos pés do alvo por um tempo.'),
   ('Playful Shadow', "Effect: a little shadow hops around the target's feet for a while."),
   ['........', '..##....', '.####...', '..##....', '.#..#...', '........', '....###.', '..######'],
   params={'duration': (600.0, 100.0, 2400.0, 'int')}, magnitude=['duration'])
_g('starry_sky', 'effect', 1,
   ('Céu Estrelado', 'Efeito: um céu de estrelinhas aparece acima do alvo por um tempo, visível a quem está perto.'),
   ('Starry Sky', 'Effect: a sky of little stars appears above the target for a while, visible to anyone nearby.'),
   ['#....#..', '...#...#', '.#......', '......#.', '..#.#...', '#.......', '....#..#', '.#......'],
   params={'duration': (600.0, 100.0, 2400.0, 'int')}, magnitude=['duration'])
_g('glow_item', 'effect', 1,
   ('Brilhar Item', 'Efeito: os itens soltos perto dos alvos ganham contorno brilhante (visível através das paredes) por um tempo. Bom para achar o que caiu.'),
   ('Glow Item', 'Effect: loose items near the targets get a glowing outline (visible through walls) for a while. Good for finding what you dropped.'),
   ['#..#..#.', '.#...#..', '..###...', '##.#.##.', '..###...', '.#...#..', '#..#..#.', '........'],
   params={'duration': (1200.0, 200.0, 6000.0, 'int'), 'radius': (8.0, 2.0, 24.0, 'float')}, magnitude=['duration'])
_g('melody', 'effect', 1,
   ('Melodia', 'Efeito: uma melodia curta de harpa toca no alvo.'),
   ('Melody', 'Effect: a short harp melody plays at the target.'),
   ['....###.', '....#.#.', '....#.#.', '....#.#.', '..###.#.', '.####.#.', '.###.##.', '....###.'],
   params={'duration': (64.0, 32.0, 400.0, 'int')})
_g('on_sleep', 'condition', 0,
   ('Ao Dormir', 'Condição: arma a magia em você: o que vem depois acontece quando você pegar no sono (espera até 1 dia de jogo).'),
   ('On Sleep', 'Condition: arms the spell on you: what follows happens when you fall asleep (waits up to 1 game day).'),
   ['......##', '.....#..', '....#...', '.....#..', '#.....##', '##......', '########', '#......#'])
_g('on_fish', 'condition', 0,
   ('Ao Pescar', 'Condição: arma a magia em você: o que vem depois acontece quando você puxar algo da água com a vara (espera até 1 dia de jogo).'),
   ('On Fish', 'Condition: arms the spell on you: what follows happens when you reel something out of the water (waits up to 1 game day).'),
   ['#.......', '.#......', '..#.....', '...#....', '...#....', '...#..#.', '...#.###', '....#.#.'])
_g('on_dawn', 'condition', 0,
   ('Ao Amanhecer', 'Condição: arma a magia em você: o que vem depois acontece no próximo nascer do sol (também depois de dormir; espera até 1 dia de jogo).'),
   ('On Dawn', 'Condition: arms the spell on you: what follows happens at the next sunrise (also after sleeping; waits up to 1 game day).'),
   ['...#....', '.#.#.#..', '..###...', '#######.', '........', '########', '........', '........'])
_g('on_eat', 'condition', 0,
   ('Ao Comer', 'Condição: arma a magia em você: o que vem depois acontece quando você terminar de comer qualquer comida (espera até 1 dia de jogo).'),
   ('On Eat', 'Condition: arms the spell on you: what follows happens when you finish eating any food (waits up to 1 game day).'),
   ['...##...', '..#..#..', '.#.##.#.', '#.####.#', '#.####.#', '.#.##.#.', '..#..#..', '...##...'])
_g('on_see_cast', 'condition', 0,
   ('Ao Ver Conjuração', 'Condição: arma a magia em você: o que vem depois acontece quando você vir outra criatura conjurar uma magia a até 24 blocos (quem conjurou vira o alvo de Contramagia). Espera até 1 dia de jogo.'),
   ('On Seeing a Cast', "Condition: arms the spell on you: what follows happens when you see another creature cast a spell within 24 blocks (the caster becomes Counterspell's target). Waits up to 1 game day."),
   ['........', '..####..', '.#....#.', '#..##..#', '#..##..#', '.#....#.', '..####..', '........'])
_g('named', 'filter', 1,
   ('Nomeados', 'Filtro: só criaturas com nome (etiqueta de nome).'),
   ('Named', 'Filter: only creatures with a name (name tag).'),
   ['........', '#######.', '#.....#.', '#.###.#.', '#.....#.', '#######.', '...#....', '...#....'])
_g('aerial', 'filter', 1,
   ('Aéreos', 'Filtro: só quem está no ar: criaturas voadoras e quem está pulando, caindo ou planando.'),
   ('Aerial', 'Filter: only those in the air: flying creatures and anyone jumping, falling or gliding.'),
   ['........', '#......#', '.#....#.', '..#..#..', '...##...', '........', '........', '########'])
_g('random', 'modifier', 1,
   ('Aleatório', 'Modificador: a força do efeito anterior (dano, cura, raio, duração...) é sorteada a cada conjuração, de metade ao dobro.'),
   ('Random', "Modifier: the previous effect's strength (damage, heal, radius, duration...) is rolled each cast, from half to double."),
   ['######..', '#....#..', '#.#..#..', '#....###', '#..#.#.#', '######.#', '.....#.#', '.....###'],
   scope={'target': 'previous_effect', 'kind': 'effect', 'mutate': {'random': {'op': 'put', 'value': 1.0}}})

TIERS = {
    1: ["self", "projectile", "damage", "heal", "push", "fire", "hostile", "self_filter", "blocks", "area", "more_range",
        "on_hit_entity", "touch", "ignite", "cut", "marked", "unmarked", "not_self", "wood", "power", "group", "end_group",
        "taunt", "wet", "read_item", "sense", "emit_signal", "light", "feather", "pet"],
    2: ["focus", "slow", "poison", "speed", "players", "animals", "undead", "nearest", "allies", "lengthen",
        "weaken", "swift", "homing", "ricochet", "arc", "after_seconds", "on_hit_block", "sneaking", "night", "in_water", "mark", "blind", "attract",
        "ray", "dig", "shield", "shape_dome", "shape_ring", "shape_cone", "shape_wall", "standing_still", "low_mana", "wave",
        "charge", "fear", "rumble", "darkness", "lifesteal", "life_transfer", "on_jump",
        "target_health", "region", "holding", "raining",
        "grow", "water_walk", "breathe", "night_eye",
        "hook", "climb", "arcane_sight", "reveal", "decoy", "drain_mana", "stealth", "false_trace", "bind", "on_signal", "on_near"],
    3: ["levitate", "aura", "pillar", "barrier", "explode", "blink", "freeze", "wither", "repeat", "low_health", "on_hurt",
        "activate", "vow_blood", "on_death", "vow_oath", "shape_sphere", "shape_column", "zone", "on_zone_end", "on_zone_enter", "on_zone_exit", "on_barrier_break", "outsiders", "chain", "sleep", "on_kill", "on_fall",
        "satellites", "link", "trail", "recall", "imbue", "acid", "electrify", "conduct", "contagion", "dispel", "reflect", "silence", "swap",
        "curse", "overcharge", "after_hits", "fragment", "pocket", "restore", "chorus", "domain", "persistence"],
    4: ["pierce", "thunder", "gravity", "invisible", "blast", "float", "telekinesis", "phase", "petrify", "reanimate", "revive"],
}
FAMILIES = {
    "fire": ["fire", "ignite", "explode", "blast"],
    "ice": ["water_walk", "slow", "freeze", "shield", "wet", "petrify"],
    "storm": ["thunder", "ray", "pillar", "rainfall", "rumble", "raining", "wet", "electrify", "conduct", "on_signal", "emit_signal"],
    "blood": ["pierce", "damage", "poison", "wither", "cut", "hostile", "undead", "lifesteal", "life_transfer", "on_kill", "acid", "curse", "reanimate", "contagion", "overcharge", "after_hits"],
    "life": ["grow", "breathe", "chorus", "heal", "pet", "shield", "speed", "allies", "players", "animals", "revive"],
    "force": ["feather", "hook", "climb", "satellites", "imbue", "reflect", "trail", "charge", "taunt", "rumble", "on_fall", "on_jump", "float", "telekinesis", "chain", "shape_dome", "shape_sphere", "shape_ring", "push", "attract", "gravity", "levitate", "wave", "aura", "area", "power", "repeat", "homing", "ricochet", "arc"],
    "knowledge": ["light", "night_eye", "pocket", "mark", "marked", "unmarked", "nearest", "after_seconds", "on_hit_entity", "on_hit_block",
                  "group", "end_group", "lengthen", "weaken", "persistence", "on_near", "night", "in_water", "sneaking", "standing_still", "low_mana", "vow_stillness", "vow_daylight", "zone", "on_zone_end", "on_barrier_break", "read_item", "target_health", "region", "holding", "sense", "arcane_sight", "reveal", "dispel"],
    "void": ["vow_oath", "vow_blood", "on_death", "warp", "weather", "blink", "invisible", "blind", "on_hurt", "low_health", "activate", "not_self", "self_filter", "fear", "sleep", "darkness", "phase", "recall", "swap", "link", "silence", "drain_mana", "decoy", "stealth", "false_trace", "bind"],
    "earth": ["restore", "summon_wolves", "summon_golem", "dig", "barrier", "blocks", "wood", "more_range", "swift", "fragment", "origin_aim", "origin_self", "touch", "projectile", "self"],
}
for _tier, _ids in TIERS.items():
    for _gid in _ids:
        G[_gid]["tier"] = _tier
for _fam, _ids in FAMILIES.items():
    for _gid in _ids:
        G[_gid].setdefault("families", []).append(_fam)
G['seal_creature']["tier"] = 4; G['seal_creature'].setdefault("families", []).extend(['void'])
G['read_residue']["tier"] = 2; G['read_residue'].setdefault("families", []).extend(['knowledge'])
G['track_possession']["tier"] = 3; G['track_possession'].setdefault("families", []).extend(['knowledge'])
G['paired_portal']["tier"] = 4; G['paired_portal'].setdefault("families", []).extend(['void'])
G['counterspell']["tier"] = 4; G['counterspell'].setdefault("families", []).extend(['void'])
G['lock']["tier"] = 2; G['lock'].setdefault("families", []).extend(['earth'])
G['seal_bench']["tier"] = 4; G['seal_bench'].setdefault("families", []).extend(['knowledge'])
G['baptize']["tier"] = 3; G['baptize'].setdefault("families", []).extend(['knowledge'])
G['mend']["tier"] = 3; G['mend'].setdefault("families", []).extend(['earth'])
G['organize']["tier"] = 1; G['organize'].setdefault("families", []).extend(['knowledge'])
G['silent_step']["tier"] = 2; G['silent_step'].setdefault("families", []).extend(['void'])
G['mark_point']["tier"] = 1; G['mark_point'].setdefault("families", []).extend(['knowledge'])
G['collect']["tier"] = 1; G['collect'].setdefault("families", []).extend(['force'])
G['donate_mana']["tier"] = 2; G['donate_mana'].setdefault("families", []).extend(['life'])
G['warm']["tier"] = 2; G['warm'].setdefault("families", []).extend(['fire'])
G['rest_zone']["tier"] = 3; G['rest_zone'].setdefault("families", []).extend(['life'])
G['last_breath']["tier"] = 4; G['last_breath'].setdefault("families", []).extend(['life'])
G['cook']["tier"] = 1; G['cook'].setdefault("families", []).extend(['fire'])
G['dry']["tier"] = 1; G['dry'].setdefault("families", []).extend(['fire'])
G['harvest']["tier"] = 1; G['harvest'].setdefault("families", []).extend(['life'])
G['herd']["tier"] = 1; G['herd'].setdefault("families", []).extend(['life'])
G['echo']["tier"] = 1; G['echo'].setdefault("families", []).extend(['knowledge'])
G['prospect']["tier"] = 1; G['prospect'].setdefault("families", []).extend(['earth'])
G['remember']["tier"] = 1; G['remember'].setdefault("families", []).extend(['knowledge'])
G['echo_past']["tier"] = 3; G['echo_past'].setdefault("families", []).extend(['knowledge'])
G['arcane_fireworks']["tier"] = 1; G['arcane_fireworks'].setdefault("families", []).extend(['fire'])
G['flower_trail']["tier"] = 1; G['flower_trail'].setdefault("families", []).extend(['life'])
G['bubbles']["tier"] = 1; G['bubbles'].setdefault("families", []).extend(['life'])
G['tickle']["tier"] = 1; G['tickle'].setdefault("families", []).extend(['force'])
G['twirl']["tier"] = 1; G['twirl'].setdefault("families", []).extend(['force'])
G['playful_shadow']["tier"] = 1; G['playful_shadow'].setdefault("families", []).extend(['void'])
G['starry_sky']["tier"] = 1; G['starry_sky'].setdefault("families", []).extend(['knowledge'])
G['glow_item']["tier"] = 1; G['glow_item'].setdefault("families", []).extend(['knowledge'])
G['melody']["tier"] = 1; G['melody'].setdefault("families", []).extend(['life'])
G['on_sleep']["tier"] = 2; G['on_sleep'].setdefault("families", []).extend(['knowledge'])
G['on_fish']["tier"] = 2; G['on_fish'].setdefault("families", []).extend(['life'])
G['on_dawn']["tier"] = 2; G['on_dawn'].setdefault("families", []).extend(['knowledge'])
G['on_eat']["tier"] = 2; G['on_eat'].setdefault("families", []).extend(['life'])
G['on_see_cast']["tier"] = 4; G['on_see_cast'].setdefault("families", []).extend(['void'])
G['named']["tier"] = 2; G['named'].setdefault("families", []).extend(['knowledge'])
G['aerial']["tier"] = 2; G['aerial'].setdefault("families", []).extend(['force'])
G['random']["tier"] = 2; G['random'].setdefault("families", []).extend(['void'])
_g('illusion', 'effect', 7,
   ('Ilusão', 'Efeito: cria 3 clones seus (só visuais, até 15 s) que imitam a sua intenção: andam e correm com você, atacam com outras armas do seu inventário quando você ataca e fingem outras magias quando você conjura. Não ferem nem tocam em nada; um golpe os desfaz. Criaturas que miram você podem escolher um clone.'),
   ('Illusion', 'Effect: creates 3 clones of you (visual only, up to 15 s) that copy your intent: they walk and run with you, attack with other weapons from your inventory when you attack and fake other spells when you cast. They hurt and touch nothing; one hit dispels them. Creatures aiming at you may pick a clone.'),
   ['..#..#..', '.###.###', '..#..#..', '.#.#.#.#', '........', '...##...', '..####..', '..#..#..'],
   params={'duration': (300.0, 60.0, 1200.0, 'int'), 'count': (3.0, 1.0, 5.0, 'int')}, magnitude=['duration'])
_g('color', 'modifier', 0,
   ('Cor', 'Modificador: muda a cor do círculo e da espiral de conjuração desta magia (16 cores, no parâmetro). Só aparência.'),
   ("Color", "Modifier: changes the color of this spell's casting circle and spiral (16 colors, in the parameter). Looks only."),
   ['##..##..', '##..##..', '........', '..##..##', '..##..##', '........', '##..##..', '##..##..'],
   params={'hue': (0.0, 0.0, 15.0, 'int')}, scope={'target': 'flag', 'kind': 'effect', 'mutate': {}})
G['illusion']["tier"] = 4; G['illusion'].setdefault("families", []).extend(['void'])
G['color']["tier"] = 1; G['color'].setdefault("families", []).extend(['knowledge'])
for _gid, _g in G.items():
    _g.setdefault("families", ["original"] if _g["tier"] == 5 else ["arcane"])


ORDER = list(G.keys())
CATEGORY_ORDER = ["form", "filter", "effect", "modifier", "condition", "activator"]

if __name__ == "__main__":
    for k, v in G.items():
        assert len(v["icon"]) == 8 and all(len(r) == 8 for r in v["icon"]), k
    print(len(G), "glifos")
