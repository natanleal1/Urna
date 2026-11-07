# Fluxo da Urna

Este documento descreve, passo a passo, o que acontece na urna. É a referência para quem for desenvolver as telas, os services e os testes.

Resumo em uma linha: **capta o título → vota (vereador, prefeito) → finaliza → após 5 segundos, próximo eleitor → ao final de tudo, mostra os resultados da urna.**

> **Teste por linha de comando:** antes das telas Swing, o mesmo fluxo roda em CLI pela classe `Cli` (`./gradlew run --args="--cli"`). Sem o argumento, o `Main` abre a janela Swing, que por enquanto tem só a tela inicial. Antes de começar, ela pergunta o modo: **online** (grava no Firestore) ou **local** (grava em uma lista na memória, que some ao fechar). Depois pede título, voto de vereador e de prefeito, grava no modo escolhido e, ao digitar `fim`, mostra os resultados lidos de onde os votos foram guardados. A espera de 5 segundos e a tela de agradecimento ficam para a versão Swing.

## Visão geral

```mermaid
flowchart TD
    A([Tela inicial<br/>digita o título eleitoral]) --> B{Título válido<br/>e ainda não votou?}
    B -- não --> A
    B -- sim --> C[Voto para VEREADOR<br/>3 dígitos]
    C --> D[Voto para PREFEITO<br/>2 dígitos]
    D --> E[Finaliza:<br/>grava os dois votos]
    E --> F[Agradece por votar<br/>e finaliza]
    F --> G[Aguarda 5 segundos]
    G --> A
    A -. acesso discreto<br/>do mesário .-> H[Encerra a votação]
    H --> I([Mostra os resultados<br/>da urna])
```

## Passo a passo

### 1. Tela inicial — capta o título
- O eleitor digita o **título eleitoral** (12 dígitos, só números).
- O sistema confere duas coisas: o formato do título e se esse título **ainda não votou**.
- Título inválido ou que já votou: mostra uma mensagem clara e continua na tela inicial. Nenhuma votação é iniciada.
- Título válido: segue para o voto de vereador.

### 2. Vota para Vereador
- O eleitor digita o número do candidato (**3 dígitos**, sempre completos: `007`, e não `7`).
- Ao completar o número, a tela mostra o **nome e o partido** do candidato. Se o número não existir, mostra que o voto será **nulo**.
- Teclas:
  - **CORRIGE** apaga o que foi digitado e permite começar de novo.
  - **BRANCO** prepara um voto em branco (não precisa digitar número).
  - **CONFIRMA** guarda a escolha e passa para o próximo cargo.

### 3. Vota para Prefeito
- Igual ao passo anterior, mas com número de **2 dígitos**.
- É a mesma tela, reaproveitada, só muda o cargo.
- Ao confirmar o voto de prefeito, a votação do eleitor chega ao fim.

### 4. Finaliza
- O sistema grava **os dois votos de uma vez só**: ou entram os dois, ou nenhum.
- Só nesse momento o título é marcado como "já votou". Se o eleitor desistir antes de finalizar, nada é gravado e o título continua livre.
- Se a gravação falhar (por exemplo, sem internet), mostra um erro e nenhum voto fica registrado.

### 5. Agradece por votar e finaliza
- A tela agradece ao eleitor ("Obrigado por votar") e mostra uma mensagem curta de **conscientização** sobre voto e cidadania, que é o objetivo de extensão do projeto.

### 6. Após 5 segundos, próximo eleitor
- Depois de **5 segundos**, a tela volta sozinha para a tela inicial, pronta para o próximo eleitor.
- Nenhuma informação do eleitor anterior permanece na tela.

### 7. Ao final de tudo, mostra os resultados da urna
- A votação termina quando o responsável encerra a sessão. Isso é feito por um **acesso discreto na tela inicial, protegido por senha**, que o eleitor comum não vê. É o único papel do mesário neste fluxo.
- Ao encerrar, a urna **não aceita mais votos** e abre a tela de resultados.
- Os resultados aparecem apenas aqui, no final, e nunca durante a votação.
- Para **Vereador** e para **Prefeito** são mostrados: votos de cada candidato, votos em branco, votos nulos e o total.

## Sequência

```mermaid
sequenceDiagram
    participant E as Eleitor
    participant TB as TelaBoasVindas
    participant TV as TelaVotacao
    participant TC as TelaConscientizacao
    participant VS as VotacaoService
    participant SE as SessaoEleitoral
    participant FB as FirebaseService

    E->>TB: digita o título
    TB->>VS: identificarEleitor(titulo)
    VS->>SE: jaVotou(titulo)?
    VS-->>TB: Eleitor liberado
    TB->>TV: abre votação de VEREADOR
    E->>TV: digita número e CONFIRMA
    TV->>VS: criarVoto(VEREADOR, numero)
    TV->>TV: reabre para PREFEITO
    E->>TV: digita número e CONFIRMA
    TV->>VS: criarVoto(PREFEITO, numero)
    TV->>VS: finalizarVotacao(eleitor, votoVereador, votoPrefeito)
    VS->>SE: registrarVotos(...)
    VS->>FB: salvarVotos(...) em lote
    FB-->>VS: confirmação
    VS-->>TV: ok
    TV->>TC: abre agradecimento
    TC-->>E: "Obrigado por votar"
    Note over TC,TB: após 5 segundos volta para a TelaBoasVindas
```

## Estados da urna

| Estado | O que acontece | Como chega |
|---|---|---|
| Aguardando título | Tela inicial esperando um título | Início do programa e fim dos 5 segundos |
| Votando vereador | Eleitor liberado digita o voto de vereador | Título válido e ainda não votou |
| Votando prefeito | Mesma tela, agora para prefeito | CONFIRMA no vereador |
| Finalizando | Gravando os dois votos | CONFIRMA no prefeito |
| Agradecimento | Mensagem final por 5 segundos | Gravação concluída |
| Encerrada | Não aceita votos e mostra os resultados | Mesário encerra a sessão |

## Regras

| Situação | Comportamento |
|---|---|
| Título com menos ou mais de 12 dígitos, ou com letras | Recusa e pede um título válido |
| Título que já votou | Recusa e informa que esse título já votou |
| Número digitado de candidato que existe | Voto **válido** |
| Número digitado de candidato que não existe | Voto **nulo** |
| BRANCO | Voto **em branco** (sem número) |
| Número incompleto | CONFIRMA fica bloqueado até completar os dígitos |
| Votação encerrada | Nenhum título é aceito |

## Sigilo e dados pessoais

- **O voto nunca pode ser ligado ao eleitor.** O voto guarda apenas o cargo, o tipo (válido, branco ou nulo) e o número escolhido. Não guarda título, nome nem horário.
- O título é usado só para liberar a votação e impedir voto duplicado. Ele fica em uma **coleção separada** do Firestore, sem nenhuma referência aos votos, de preferência guardado como hash e não em texto puro.
- Os votos e a marcação do título são gravados no mesmo lote (tudo ou nada), sem nenhum campo que ligue um ao outro.
- **Limitação conhecida:** o Firestore registra sozinho a hora de criação de cada documento, e todos os documentos de um lote têm a mesma hora. Quem tiver acesso ao banco poderia ligar o título (em hash) aos votos daquele eleitor pela hora. Para a simulação educativa isso foi aceito; para eliminar, o título precisaria ser gravado em outra operação, perdendo o "tudo ou nada".
- O título eleitoral é **dado pessoal**. Na aplicação real da extensão, usem **títulos fictícios** ou deixem claro ao público que a urna é uma simulação e que nada identificável é guardado.

## O que isso muda nas classes

| Classe | Papel no fluxo |
|---|---|
| `Cargo` | Define VEREADOR (3 dígitos) e PREFEITO (2 dígitos), na ordem em que se vota |
| `Eleitor` | Guarda o título eleitoral e valida o formato |
| `Candidato` | Tem cargo, número, nome e partido |
| `Voto` | Tem cargo, tipo e número escolhido (sem dados do eleitor) |
| `SessaoEleitoral` | Registra os dois votos juntos e controla quais títulos já votaram |
| `VotacaoService` | Conduz a votação do eleitor, do título até a finalização |
| `ApuracaoService` | Conta os votos por cargo no final |
| `FirebaseService` | Grava votos e títulos em coleções separadas |
| `TelaBoasVindas` | Capta o título e tem o acesso discreto para encerrar |
| `TelaVotacao` | Tela única reutilizada para vereador e prefeito |
| `TelaConscientizacao` | Agradecimento e mensagem de conscientização, por 5 segundos |
| `TelaResultados` | Resultados finais da urna |

A `TelaConfirmacao` deixou de existir: a confirmação acontece na própria tela de votação, com a tecla CONFIRMA, como na urna real.
