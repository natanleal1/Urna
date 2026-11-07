# Candidatos

Lista de candidatos da urna e como votar. Os candidatos estão definidos em [DadosTeste.java](src/main/java/com/urnaeletronica/DadosTeste.java).

## Prefeito (2 dígitos)

| Número | Candidato | Partido |
|---|---|---|
| 28 | Natan Legal | Partido do Futebol |
| 99 | Guilherme Pastos | Partido do Futsal |

## Vereador (3 dígitos)

| Número | Candidato | Partido |
|---|---|---|
| 007 | Edson Damião | Partido Esportivo |
| 700 | Mateus Fiu | Partido do Futebol |
| 999 | Davi Luzi | Partido do Futsal |

## Como votar

1. No canto inferior esquerdo, escolha o modo: **Online** (grava no Firebase) ou **Offline** (grava só na memória e some ao fechar).
2. Digite o título eleitoral (12 números, use um título fictício).
3. Vote para **Vereador** e confirme.
4. Vote para **Prefeito** e confirme.

| Situação | Resultado |
|---|---|
| Número de um candidato da lista | Voto válido |
| Número que não está na lista (ex.: `123` para vereador) | Voto nulo |
| Tecla BRANCO, sem número | Voto em branco |

- Digite o número completo: `007`, e não `7`.
- Cada título só pode votar uma vez.
