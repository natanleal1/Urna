# Componentes das telas

Peças prontas em `src/main/java/com/urnaeletronica/view/components`. Quem for montar as telas só precisa juntá-las: nenhuma tela de votação, final ou de resultados foi criada, e `TelaVotacao`, `TelaConscientizacao` e `TelaResultados` seguem como esqueleto.

As imagens de referência estão em `docs/reference` (as cores e fontes, em `DESIGN-UI.png`). O visual segue o design, com cantos retos (o design aceita raio de até 8 px).

## Resumo

| Componente | Para que serve | Tela |
|---|---|---|
| `Tema` | Cores, fontes e fábricas: `botao`, `campo`, `rotulo`, `cartao`, `barraSuperior`, `icone`, `colocar` | Todas |
| `CampoTitulo` | Campo do título (12 números, agrupados) | Inicial |
| `DialogoSenha` | Diálogo "Encerrar votação" | Inicial |
| `CaixasNumero` | Caixas dos dígitos do número (3 ou 2) | Votação |
| `PainelCandidato` | Ajuda, dados do candidato ou aviso de voto nulo/branco | Votação |
| `TecladoNumerico` | Teclas 0 a 9, BRANCO, CORRIGE e CONFIRMA | Votação |
| `LegendaRodape` | Faixa com o significado das cores das teclas | Votação |
| `Contagem` | Número grande e barra que esvazia, com 5 segundos | Final |
| `LinhaResultado` | Linha de um candidato, com barra, votos e porcentagem | Resultados |
| `BlocoResultado` | Cartão de um cargo, com as linhas, brancos, nulos e total | Resultados |

## Como usar

**Barra do topo.** `Tema.barraSuperior("Urna Eletrônica de Conscientização")` mostra o título à esquerda e o selo à direita. Sem argumento, mostra só o selo (tela inicial).

**Teclado.** Ele avisa cada toque por um `Ouvinte`. Também aceita o teclado do computador: números, Enter (confirma) e Backspace (corrige).
```java
TecladoNumerico teclado = new TecladoNumerico(ouvinte); // aoDigitar(char), aoBranco(), aoCorrigir(), aoConfirmar()
teclado.setConfirmaHabilitado(false);                   // enquanto o número estiver incompleto
```

**Caixas do número.** Use `Cargo.getDigitos()` para a quantidade.
```java
CaixasNumero caixas = new CaixasNumero(Cargo.VEREADOR.getDigitos());
caixas.setDigitos("12");   // a próxima caixa fica destacada
caixas.setErro(true);      // número sem candidato: bordas vermelhas
caixas.setQuantidade(2);   // ao passar para prefeito (limpa os dígitos)
```

**Painel do candidato.** Tem três estados.
```java
painel.mostrarAjuda();
painel.mostrarCandidato(candidato);   // nome, partido e número já formatado (007)
painel.mostrarAviso("VOTO NULO", "Este número não tem candidato. CONFIRMA anula o voto; CORRIGE tenta de novo.", Tema.ERRO);
```

**Contagem.** Chame `parar()` se a tela for fechada antes do fim.
```java
Contagem contagem = new Contagem(5);
contagem.iniciar(() -> /* voltar para a TelaBoasVindas */);
```

**Resultados.** O componente só desenha. As contas (porcentagem, mais votado, empate) são de quem monta a tela, com os dados do `ApuracaoService`.
```java
new LinhaResultado("007", "Edson Damião", "Partido Esportivo", 18, 45.0, "MAIS VOTADO"); // selo: "MAIS VOTADO", "EMPATE" ou null
new BlocoResultado("VEREADOR", linhas, null, brancos, nulos, total);                       // aviso de empate: texto ou null
```

## Para lembrar
- O número do candidato é `int`. Para mostrar `007`, use `cargo.formatarNumero(numero)`.
- As posições são fixas, copiadas das referências de 1280 x 720. Se a janela for menor que o conteúdo, ele é cortado, e não encolhido.
- Os componentes não conhecem o `VotacaoService` nem o Firebase: quem usa decide o que fazer com cada toque.
