# Ability Craft

Mod de Minecraft (Forge 1.20.1, Java 17) inspirado no jogo de Roblox **[CLANS🛡] Criação de Habilidades / Ability Craft**.

Misture **fundamentos** para criar suas próprias habilidades, ganhe **pontos** acertando golpes em combate, desbloqueie novos fundamentos e teste suas criações na batalha.

## Como jogar (MVP)

1. **Ganhe XP**: a moeda do mod é o **XP vanilla** (níveis de experiência) — minere, mate mobs e encante como sempre.
2. **Abra o menu**: pressione `K` para abrir o menu de Criação de Habilidades.
3. **Desbloqueie fundamentos**: clique em um fundamental bloqueado para gastar níveis de XP e desbloqueá-lo.
4. **Crie a habilidade**: selecione de 1 a 3 fundamentos e clique em **CRIAR**. A ordem importa: o primeiro fundamental define a *forma* da habilidade (projétil, explosão, dash ou aura) e os demais adicionam dano, efeitos e área.
5. **Equipe nos slots**: ao lado da barra de inventário aparecem **3 slots** com os ícones dos poderes equipados. No menu, cada habilidade tem os botões `1` `2` `3` para escolher o slot.
6. **Use as habilidades**: as teclas padrão são **Numpad 1, 2 e 3** (configuráveis em Opções > Controles), uma por slot, com recarga visual no próprio slot.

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

Cada fundamental tem custo (níveis de XP) e recarga próprios, somados na habilidade final (configurável).

## Interface

O menu segue um visual moderno inspirado em UIs de Roblox: painel escuro arredondado, cards com ícone colorido por fundamental, botões verdes de desbloqueio/craft e uma pílula dourada com seu nível de XP. Fonte arredondada (Nunito) embutida.

### Comandos (op)

- `/abilitycraft xp <player> <levels>` — dá níveis de XP a um jogador
- `/abilitycraft unlockall <player>` — desbloqueia todos os fundamentos
- `/abilitycraft info <player>` — mostra progresso e habilidades
- `/abilitycraft reset <player>` — reseta o progresso

## Roadmap

- [ ] Sistema de Clãs: criar/entrar/sair, convites, kick, tag no nametag (inspirado no sistema de clãs do jogo original)
- [ ] Arena & Ranking: criação de arena, contagem de hits e leaderboard
- [ ] Mais fundamentos e formas de habilidade (grappling, chains, ultimates)

## Desenvolvimento

```bash
./gradlew runClient   # abre o Minecraft com o mod
./gradlew build       # gera o jar em build/libs
```

Requisitos: Java 17.
