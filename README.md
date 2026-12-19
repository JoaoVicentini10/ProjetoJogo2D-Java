# Katana

Jogo de ação 2D em pixel art com visão de cima, feito em **Java puro** (AWT/Swing), sem engine nem bibliotecas externas.

Pegue a katana, derrote todos os inimigos da fase e siga para a próxima área.

![Combate com combo, parry e poder](docs/combate.gif)

> Projeto em desenvolvimento, mas já dá para jogar do começo ao fim.

## Funcionalidades

- Combate com katana e combo de 3 golpes
- Parry, liberado ao conversar com o velho do level 2: o inimigo fica atordoado e recebe o dobro de dano
- Dash que atravessa os golpes sem levar dano
- Poder especial à distância, com cargas coletáveis
- Inimigos que patrulham e perseguem o jogador
- Mini-boss com barra de vida, investida e segunda fase
- NPC com diálogos e tutorial
- Final com cena na fogueira
- Minimapa e sistema de save

| Mini-boss | Fogueira |
|---|---|
| ![Mini-boss se preparando para a investida](docs/boss.png) | ![Jogador descansando perto da fogueira à noite](docs/fogueira.png) |

## Controles

| Tecla | Ação |
|---|---|
| `WASD` ou setas | Andar |
| `Shift` | Correr (gasta fôlego) |
| `Espaço` | Dash |
| `Z` | Atacar (precisa da katana) |
| `X` | Usar o poder (precisa da katana e de cargas) |
| `C` | Parry (depois de liberado) |
| `E` | Conversar e interagir |
| `Enter` | Confirmar e avançar diálogo |
| `P` | Salvar |
| `Esc` | Menu |

## Como executar

**Requisito:** JDK 21. Testado no Windows.

Primeiro, clone o repositório:

```bash
git clone https://github.com/JoaoVicentini10/ProjetoJogo2D-Java.git
cd ProjetoJogo2D-Java
```

### Pelo terminal (PowerShell)

```powershell
javac -encoding UTF-8 -d bin (Get-ChildItem src -Recurse -Filter *.java).FullName
java -cp "bin;res" com.jogo.main.Game
```

### Pelo Eclipse

1. Vá em **File → Import → General → Existing Projects into Workspace** e escolha a pasta clonada.
2. Abra `src/com/jogo/main/Game.java` e rode com **Run As → Java Application**.

## Como funciona

Sem uma engine, tudo o que ela faria sozinha foi programado no projeto: o loop do jogo, as animações, as colisões, a câmera e a inteligência dos inimigos.

### As fases são imagens

Cada fase é um PNG pequeno em que **cada pixel vira um tile** (um quadrado de 16×16 do cenário). Ao carregar, o jogo lê a cor de cada pixel e decide o que colocar ali. Para criar ou mudar uma fase, basta um editor de imagens.

![À esquerda, o mapa em pixels; à direita, a mesma área no jogo](docs/mapa.png)

*À esquerda, parte do `level2.png` ampliada. À direita, a mesma área dentro do jogo.*

| Cor | O que vira |
|---|---|
| `#000000` | Grama, com variação aleatória |
| `#9BADB7` | Pedra (obstáculo) |
| `#847E87` | Posição inicial do jogador |
| `#FF0000` | Inimigo |
| `#B90000` | Mini-boss |
| `#C79D5B` | Velho (NPC) |
| `#222034` | Katana |
| `#D95763` | Cargas de poder |
| `#384401` | Cura |

A leitura fica em [`World.java`](src/com/jogo/world/World.java).

### Spritesheets e animação

Os desenhos ficam reunidos em poucas imagens, as **spritesheets**. O jogo recorta cada quadro informando posição e tamanho, e a animação é a troca desses recortes ao longo do tempo. Abaixo, os três golpes do combo, um por linha:

![Quadros dos três golpes do combo](docs/sprites.png)

### Game loop

O jogo roda a 60 atualizações por segundo. Cada uma tem duas etapas:

- **`tick()`** atualiza a lógica: movimento, colisões, ataques e inimigos.
- **`render()`** desenha o resultado na tela.

Tudo é desenhado em uma imagem de 300×180 e depois ampliado 3 vezes, o que mantém os pixels nítidos. O loop fica em [`Game.java`](src/com/jogo/main/Game.java).

### Inimigos

Para perseguir o jogador, os inimigos usam o **A\*** (lê-se "A estrela"), um algoritmo que procura o menor caminho entre dois pontos desviando das paredes. O caminho é recalculado a cada meio segundo, já que o jogador está sempre se movendo. O código fica em [`AStar.java`](src/com/jogo/world/AStar.java).

Longe do jogador, eles patrulham a região onde estão.

### Combate

- **Área de acerto:** cada golpe cria um retângulo invisível na frente de quem ataca. Se ele encosta no alvo, o golpe acerta.
- **Janela do parry:** a defesa dura 15 frames (um quarto de segundo), por isso precisa ser feita na hora do golpe.
- **Postura:** depois de ser interrompido, o inimigo aguenta os próximos golpes sem parar. Isso impede o jogador de travar o boss atacando sem parar.
- **Impacto:** golpes fortes pausam o jogo por alguns frames e tremem a câmera.

### Save

O progresso fica em um arquivo `save.txt`, com a fase, a vida, as cargas de poder, a katana e o parry. Os valores são embaralhados de forma simples, só para não ficarem legíveis à primeira vista.

## Estrutura do projeto

```
src/com/jogo/
├── main/       # Janela, game loop, teclado, menu, save e cena final
├── entidades/  # Jogador, inimigos, NPC, itens e partículas
├── graficos/   # Spritesheets e interface
└── world/      # Mapa, tiles, câmera, colisão e A*
res/            # Sprites, mapas e fonte
docs/           # Imagens deste README
```

## Próximos passos

- [x] Trocar o pulo por um dash
- [x] Melhorar a recompensa do parry
- [x] Tela de vitória
- [ ] Novos tipos de inimigos
- [ ] Sons e música
- [ ] Versão para baixar e jogar sem instalar o Java
