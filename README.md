# Ability Craft

Mod de Minecraft (Forge 1.20.1, Java 17) inspirado no jogo de Roblox **[CLANS🛡] Criação de Habilidades / Ability Craft**.

Misture **fundamentos** para criar suas próprias habilidades, ganhe **pontos** acertando golpes em combate, desbloqueie novos fundamentos e teste suas criações na batalha.

## Como jogar (MVP)

1. **Ganhe pontos**: cada golpe que você acerta em outra entidade gera pontos (`pointsPerHit` no config).
2. **Abra o menu**: pressione `K` para abrir o menu de Criação de Habilidades.
3. **Desbloqueie fundamentos**: clique em um fundamental bloqueado (riscado) para gastar pontos e desbloqueá-lo.
4. **Crie a habilidade**: selecione de 1 a 3 fundamentos e clique em **Criar**. A ordem importa: o primeiro fundamental define a *forma* da habilidade (projétil, explosão, dash ou aura) e os demais adicionam dano, efeitos e área.
5. **Use a habilidade**: a habilidade criada já sai equipada. Pressione `R` para usá-la (respeitando a recarga).

### Fundamentos (13)

| Fundamental | Forma base | Efeito extra |
|---|---|---|
| Calor | Projétil | — |
| Raio | Projétil | mais velocidade |
| Gelo | Projétil | Lentidão no alvo |
| Som | Projétil | empurrão forte |
| Vento | Dash | empurrão |
| Tempo | Aura | Velocidade + Pressa |
| Sombra | Explosão | Wither no alvo |
| Vazio | Explosão | Levitação no alvo |
| Sangue | Explosão | dano alto |
| Pedra | Explosão | Resistência própria + Fraqueza no alvo |
| Luz | Aura | Regeneração + Brilho |
| Natureza | Aura | Regeneração + Salto, Veneno no alvo |
| Gravidade | Explosão | lançamento forte, Queda Lenta própria |

Cada fundamental tem custo de criação e recarga próprios, somados na habilidade final (configurável).

### Comandos (op)

- `/abilitycraft points <player> <amount>` — define os pontos de um jogador
- `/abilitycraft givepoints <player> <amount>` — adiciona pontos
- `/abilitycraft unlockall <player>` — desbloqueia todos os fundamentos
- `/abilitycraft info <player>` — mostra progresso e habilidades
- `/abilitycraft reset <player>` — reseta o progresso

## Roadmap

- [ ] Sistema de Clãs: criar/entrar/sair, convites, kick, tag no nametag (inspirado no sistema de clãs do jogo original)
- [ ] Arena & Ranking: criação de arena, contagem de hits e leaderboard
- [ ] Energia & Cooldowns: barra de energia no HUD
- [ ] Mais fundamentos e formas de habilidade (grappling, chains, ultimates)

## Desenvolvimento

```bash
./gradlew runClient   # abre o Minecraft com o mod
./gradlew build       # gera o jar em build/libs
```

Requisitos: Java 17.
