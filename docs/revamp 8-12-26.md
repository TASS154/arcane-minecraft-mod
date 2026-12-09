# Revamp visual (8 dez 2026)

Arquivo de acompanhamento. Tudo que o Everton mandar sobre este revamp entra aqui.

## Regras de trabalho (pedido do Everton, 8 dez, 14:15)

- **Só planejar por enquanto.** Nenhuma alteração de código ou de arquivo do projeto antes das **15:40 de 8 dez**.
- **A partir das 15:40, só o Opus faz as modificações.**
- Baixar o Blockbench, assistir aos vídeos e conectar o Blockbench ao projeto entram na fase de execução (depois das 15:40).
- Tudo que o Everton pedir sobre este revamp é registrado neste arquivo.

## Pedidos do Everton (registro)

1. Estudar **God Wand** e **Catastrophe: Ultimates**, principalmente gráficos e como são feitos (imagens, vídeos, pipelines).
2. Baixar o **Blockbench** (ele não consegue baixar) e conectar a ele "por quaisquer meios".
3. Baixar e assistir aos vídeos dos dois mods para entender por que são tão bons.
4. **Cutscene:** só os efeitos **originais do Arcane** têm cutscene, **opcional e só para o conjurador**. Pode ser desligada nas regras do mundo (`WorldRules`). Os outros efeitos não têm cutscene.
5. Gravar o plano aqui e planejar antes de executar.
6. **Lista exata da cutscene (F7, confirmada pelo registro de glifos em 8 dez):** a família `original` (campo `families` dos JSON gerados por `tools/glyph_table.py`, todos de tier 5) tem exatamente 7 glifos, e é a lista que o código lê (`execution/Cutscenes`): **Parar o Tempo** (`arcane:time_stop`), **Retroceder** (`arcane:rewind`), **Colapso Espacial** (`arcane:space_collapse`), **Aniquilação** (`arcane:annihilate`), **Eclipse** (`arcane:eclipse`), **Gênese** (`arcane:genesis`), **Inversão da Gravidade** (`arcane:gravity_inversion`). Fora: Black Flash (não existe no código), Domínio (`arcane:domain`), Corte (`arcane:cut`) e Hidra. Só o conjurador, desligável pela regra `cutscenes` (WorldRules) e pela opção `cutscenes` do cliente. Sem movimento de câmera (access transformer pendente). NÃO visto em jogo.

## Material já levantado (8 dez)

- Relatório: conversa desta sessão, seção "Relatório: técnica visual de God Wand e Catastrophe: Ultimates".
- God Wand: código público em `github.com/HyIsNoob/god-wand`. Técnica de render do cliente **ainda não lida** (a leitura parou nas pastas). Wiki: `god-wand-wiki.vercel.app`.
- Catastrophe: fechado (licença "All Rights Reserved"), sem GitHub. Só a galeria (1 imagem) e vídeos de terceiros.
- Vídeos encontrados, **não assistidos**:
  - Catastrophe: `youtube.com/watch?v=hzb56UgLO1E`, `youtube.com/watch?v=E8lOB5uN41E`, `youtube.com/watch?v=frF-asuH72w`, `youtube.com/watch?v=WKj_NIKSS9k`.
  - God Wand: `youtube.com/shorts/-67jK9TCIWI`, `youtube.com/watch?v=dcVoqSGYd20`, `youtube.com/watch?v=LjQOfH1MKqI`.

## Respostas do Everton (8 dez, 21:40)

- **Escopo:** efeitos de elemento + pulso de bordas + sombra brincalhona e dummy. Shader próprio é a base do revamp.
- **Pulso de bordas:** anel de luz que sai do jogador + contorno nas bordas de blocos e entidades que o pulso atravessa.
- **Cutscene opcional (só conjurador, desligável em `WorldRules`):** são os **efeitos originais do Arcane**, ou seja, os glifos (aniquilação, eclipse, etc.). Não é Black Flash, Domínio, Cortes nem Hidra. Lista exata: sair de `docs/GLIFOS.md` e do código, e registrar aqui antes de implementar.
- **Decisões na madrugada:** escolher o padrão conservador e registrar em `docs/DECISIONS.md`, com a alternativa descartada.
- **Ambiente:** o projeto fica em `C:\Users\Thiago\Downloads\arcane-minecraft-mod`. Esta sessão tem contexto do projeto Roblox, então o revamp roda numa sessão separada, só com este projeto.
- **Modelos:** análise com Opus; escrita com Sonnet em esforço alto.
- **Shader:** próprio, com suporte a Embeddium e Oculus como melhoria opcional.
- **Modo de trabalho:** sem perguntas nem pausas que dependam do Everton. Ele fica fora durante a madrugada.

## Plano

### Fase 0: aquisição (depois das 15:40)
- Baixar o Blockbench no site oficial (blockbench.net). Pelas regras, baixar arquivo precisa de confirmação com nome, origem e tamanho.
- Assistir aos vídeos listados e anotar, por efeito: forma, movimento, timing, cor, camadas, som, câmera.
- Ler as classes de cliente do God Wand no GitHub (partículas, shader, câmera, cutscene). Só para entender a abordagem; a licença é personalizada, então sem copiar código.

### Fase 1: diagnóstico do Arcane (depois das 15:40)
- Mapear o que já existe: `Fx` (fachada), `OriginalFxRenderer` (referência dourada), `CastStyle`, `Feel`, `DomainView`, `SlashFx`, `Aura`, o Black Flash.
- Listar os efeitos atuais por elemento e forma, e marcar os que são originais e os que são vanilla.
- Confirmar o que o Everton já reprovou em jogo (sombra brincalhona com fumaça preta, dummy com modelo de jogador, pulso de bordas, Chuva, Nuvem de Vapor, fragmento).

### Fase 2: sistema base (depois das 15:40)
- **Pipeline de efeitos:** camadas (núcleo, halo, partículas, pós-processamento) com config central.
- **Cutscene:** módulo separado, só para efeitos originais, com toggle em `WorldRules`, visível só para o conjurador.
- **Pós-processamento:** shader próprio via o sistema de pós-processamento do Forge, sem dependência nova. Pergunta de decisão: se o Everton quiser Embeddium/Oculus, precisa aprovar.
- **Pulso de bordas (eco das cavernas):** onda que sai do jogador e realça as bordas de blocos e entidades que atravessa. Precisa de decisão de técnica (shader ou geometria).
- **Limites configuráveis:** partículas e objetos por efeito, com mínimo e máximo, como os dois mods fazem.
- **Cache por conjuração no cliente:** evita queda de FPS com várias conjurações.

### Fase 3: modelos (depois das 15:40)
- Blockbench conectado ao projeto. Caminho provável: exportar `.bbmodel` e gerar JSON de entidade. "Conectar" pode significar um plugin de Blockbench que escreve direto no projeto; avaliar na fase 0.
- Modelos novos: sombra brincalhona (deixar de ser fumaça), dummy de treino (objeto, não jogador).

### Fase 4: conteúdo por efeito (depois das 15:40)
- Refazer, um por um, os efeitos listados como insatisfatórios, seguindo `arcane-presence` (3 fases, sem partícula vanilla como identidade, evidência por folha de contato).
- Cada efeito novo tem teste (GameTest ou JUnit) de que o efeito dispara e respeita as regras.

### Fase 5: verificação
- Suíte completa (`gradlew test runGameTestServer --offline`).
- Lista de itens para o Everton ver em jogo, em `docs/PENDENTE_HUMANO.md`.

## Decisões tomadas (Everton, 8 dez)

- **Blockbench:** um **plugin no Blockbench** para o Claude poder modelar diretamente. Entra na fase 0.
- **Pulso de bordas e efeitos:** **shader próprio**, com **suporte a Embeddium e Oculus** como melhoria opcional (o mod funciona sem eles).

## Decisões em aberto

- **Modelo para a execução:** recomendação na seção seguinte.

## Fase 0 revisada (Blockbench)

- Escrever um plugin para o Blockbench (JavaScript, API oficial de plugins) que permite ao Claude criar e editar modelos: cubos, ossos, texturas e animações, e exportar direto para `src/main/resources/assets/arcane/models/`.
- Testar o plugin dentro do próprio Blockbench, com um modelo de teste, antes de usar em projeto.
- Não depende de conexão com o Blockbench rodando: o plugin roda no app e lê comandos de um arquivo ou de uma porta local, a definir.

## Shader próprio com Embeddium/Oculus

- O shader próprio é a base e roda no Forge puro (pós-processamento do Minecraft).
- Embeddium e Oculus entram como melhoria: se estiverem instalados, o mod usa o caminho otimizado; se não, usa o padrão.
- O código não pode exigir Embeddium nem Oculus. Cada efeito tem um caminho sem eles, testado.

## Qual modelo usar (recomendação)

- **Opus** para a fase 1 (diagnóstico) e fase 2 (sistema base). O trabalho exige decisões de arquitetura e cruza muitos módulos.
- **Sonnet** para a fase 3 e a fase 4, depois que o sistema base existir. É mais repetitivo: um modelo por efeito, com o mesmo padrão.
- Como a regra do Everton é "só o Opus modifica depois das 15:40", a execução inteira fica no Opus. Se ele liberar o Sonnet para a fase 4, a troca faz sentido.

## Ordem agora

1. Até as 15:40: só este plano (feito).
2. 15:40 em diante: Opus, fase 0 e fase 1.
3. Depois da fase 1, o Everton revisa o diagnóstico antes da fase 2.
