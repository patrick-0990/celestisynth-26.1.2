# Port do Celestisynth: NeoForge 1.21.1 -> NeoForge 26.1.2

O usuário fala português (pt-BR). Objetivo: um jar que funcione no Minecraft 26.1.2, mantendo NeoForge.

## Origem do código
- `src/main/java`: jar 1.3.9 descompilado com Vineflower (280 classes, ~22 mil linhas, sem falhas de descompilação).
  Ainda é código da 1.21.1: NÃO foi portado e NÃO compila na 26.1.2.
- `src/main/resources`: recursos extraídos do mesmo jar. `original/`: o jar original, para comparar comportamento.
- Não usar o branch `neoforge-1.21.1` de github.com/AquPalooza/Celestisynth como base: apesar do nome, contém
  a versão 1.3.4 para Forge 1.20.1. Serve só para consultar comentários e nomes.
- Licença MIT: manter LICENSE e créditos.

## Estado do build
`build.gradle`, `settings.gradle` e `gradle.properties` são um esqueleto NUNCA executado: o ambiente onde foi
escrito não tinha acesso aos servidores do NeoForge. Verificar primeiro. As versões NeoForge 26.1.2.129,
ModDevGradle 2.0.148, Java 25 e Gradle 9.9.2 vieram do branch 26.1 do GeckoLib.

## Dependências
- GeckoLib (obrigatória): branch `26.1` de github.com/bernie-g/geckolib, versão 5.5.3 para 26.1.2.
  O grupo agora é `com.geckolib`; o mod usa o antigo `software.bernie.geckolib` (4.9) em 60 arquivos.
- Player Animator (dev.kosmx): nenhum branch para 26.1 encontrado. Trocar por Player Animation Library
  (github.com/ZigyTheBird/PlayerAnimationLibrary, modid `player_animation_library`, grupo
  `com.zigythebird.playeranim`, tags v1.2.9+26.1 e v1.3.1+mc.26.x). Só 4 arquivos usam.
  Docs: https://docs.zigythebird.com/ ; Maven: https://repo.redlance.org/#/public/com/zigythebird/playeranim
- Opcionais com branch 26.1: JEI (mezz/JustEnoughItems), Better Combat (ZsoltMolnarrr/BetterCombat),
  Apotheosis (Shadows-of-Fire/Apotheosis). Existir branch não garante versão publicada: conferir.
- Iron's Spells: nenhum branch 26.1 encontrado. Deixar de fora.

## Onde está o trabalho (arquivos que usam cada API)
- Renderização vanilla: 37. GeckoLib: 60. Juntos, com o resto do cliente, ~9 mil linhas. Parte mais arriscada.
- ResourceLocation: 52. CompoundTag: 30.
- 20 mixins/accessors em `celestisynth.mixins.json` (9 de cliente); cada alvo precisa ser conferido na 26.1.2.
- Também: accesstransformer.cfg (6 entradas), enumextensions.json (Rarity e ArmPose), receitas, loot, worldgen,
  modelos de itens, datagen.

## Plano
1. Validar o esqueleto com um projeto quase vazio (`./gradlew build`) antes de portar.
2. Ler os guias de migração do NeoForge/Minecraft da 1.21.1 até a 26.1; não confiar na memória para nomes de API.
3. Portar em partes: registros e base; itens e as 8 armas; entidades e projéteis; dados; renderização; mixins.
   As integrações podem ficar fora da compilação no começo.
4. Atualizar neoforge.mods.toml: faixas de versão e dependências (geckolib, player_animation_library).
5. Rodar `./gradlew runClient` e testar: mundo abre, cada arma e habilidade, mobs, Starlit Factory,
   geração no mundo. Compilar não basta: erros de mixin e de visual só aparecem em jogo.
6. Integrações opcionais.

Armas: Aquaflora, Breezebreaker, Crescentia, Frostbound, Keres, Poltergeist, Rainfall Serenity, Solaris.
Testar só em mundo novo ou com backup. Não apagar funções sem avisar o usuário.
