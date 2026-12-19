# Katana

Jogo de ação 2D em pixel art com visão de cima, feito em Java puro (AWT/Swing), sem engine nem bibliotecas externas.

Pegue a katana, derrote todos os inimigos da fase e siga para a próxima área.

> Projeto em desenvolvimento.

## Funcionalidades

- Combate com katana e combo de 3 golpes
- Parry, liberado ao conversar com o velho do level 2
- Poder especial à distância, com cargas coletáveis
- Inimigos que perseguem o jogador usando pathfinding A*
- Mini-boss no level 2
- NPC com diálogos e tutorial
- Minimapa
- Sistema de save
- Fases geradas a partir de imagens: cada cor de pixel vira um tile, item ou inimigo

## Controles

| Tecla | Ação |
|---|---|
| `WASD` ou setas | Andar |
| `Shift` | Correr |
| `Espaço` | Pular |
| `Z` | Atacar (precisa da katana) |
| `X` | Usar o poder (precisa da katana e de cargas) |
| `C` | Parry (depois de liberado) |
| `E` | Conversar |
| `Enter` | Confirmar e avançar diálogo |
| `P` | Salvar |
| `Esc` | Menu |

## Como executar

**Requisitos:** JDK 21 e Eclipse. Testado no Windows.

1. Clone o repositório:
   ```bash
   git clone https://github.com/JoaoVicentini10/ProjetoJogo2D-Java.git
   ```
2. No Eclipse, vá em **File → Import → General → Existing Projects into Workspace** e escolha a pasta clonada.
3. Abra `src/com/jogo/main/Game.java` e rode com **Run As → Java Application**.

## Estrutura do projeto

```
src/com/jogo/
├── main/       # Janela, game loop, teclado, menu e save
├── entidades/  # Jogador, inimigos, NPC, itens e partículas
├── graficos/   # Spritesheets e interface
└── world/      # Mapa, tiles, câmera, colisão e A*
res/            # Sprites, mapas e fonte
```

## Próximos passos

- [ ] Corrigir o mini-boss, que ainda não recebe dano
- [ ] Trocar o pulo por um dash
- [ ] Melhorar a recompensa do parry
- [ ] Novos tipos de inimigos
- [ ] Tela de vitória
- [ ] Sons e música
