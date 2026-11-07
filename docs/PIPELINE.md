# Pipeline de Entregas — Urna Eletrônica de Conscientização

Linha de entregas do projeto, derivada da arquitetura e da equipe definidas no [README](../README.md). O comportamento esperado da urna está descrito em [FLUXO.md](FLUXO.md).
Cada etapa tem entregáveis, dependência e critério de pronto. Preencha **Responsável** e **Prazo** conforme a equipe for definida.

> **Regra de prioridade:** votação + apuração funcionais (etapas 0 a 6) antes de qualquer inovação extra (etapa 8).

## Visão geral

```mermaid
flowchart LR
    E0[0 Setup] --> E1[1 Model]
    E0 --> E2[2 Firebase]
    E0 --> E4[4 Views]
    E1 --> E3[3 Services]
    E2 --> E3
    E3 --> E5[5 Integração]
    E4 --> E5
    E5 --> E6[6 QA]
    E6 --> E7[7 Extensão e relatório]
    E6 --> E8[8 Extras]
    E7 --> E9[9 Entrega final]
    E8 --> E9
```

As etapas 1, 2 e 4 podem andar **em paralelo** depois do setup (a view pode usar dados fictícios até os services ficarem prontos).

## Resumo

| # | Etapa | Camada | Responsável | Depende de | Prazo | Status |
|---|---|---|---|---|---|---|
| 0 | Setup do projeto | Infra | _a definir_ | — | _a definir_ | 🟦 |
| 1 | Model e regras | `model` | _a definir_ | 0 | _a definir_ | 🟦 |
| 2 | Integração Firebase | `repository` e `service` | _a definir_ | 0 | _a definir_ | 🟦 |
| 3 | Services de negócio | `service` | _a definir_ | 1, 2 | _a definir_ | 🟦 |
| 4 | Telas Swing | `view` | _a definir_ | 0 | _a definir_ | ⬜ |
| 5 | Integração do fluxo | Todas | _a definir_ | 3, 4 | _a definir_ | ⬜ |
| 6 | QA e testes | Todas | _a definir_ | 5 | _a definir_ | ⬜ |
| 7 | Extensão e relatório de impacto | Gestão | _a definir_ | 6 | _a definir_ | ⬜ |
| 8 | Inovações extras (opcional) | — | _a definir_ | 6 | _a definir_ | ⬜ |
| 9 | Entrega final | — | _a definir_ | 7, 8 | _a definir_ | ⬜ |

Legenda de status: ⬜ não iniciado · 🟦 em andamento · ✅ concluído · ⛔ bloqueado

---

## Etapa 0 — Setup do projeto

**Responsável:** _a definir_ · **Prazo:** _a definir_

**Entregáveis**
- [x] Projeto Gradle (`build.gradle`, `settings.gradle` e wrapper `gradlew`) com Java 21 (LTS) e JUnit 5 configurados
- [x] Estrutura de pacotes `com.urnaeletronica` (`model`, `view`, `service`) e `Main.java`
- [ ] Projeto criado no Firebase Console com Firestore ativado
- [ ] Convenção de branches e commits combinada com a equipe
- [x] `.gitignore` cobrindo `firebase-config.json` (chave da conta de serviço **não** vai para o repositório)

**Pronto quando:** todos clonam o repositório e rodam `./gradlew run` (`gradlew.bat run` no Windows) com o `Main` vazio sem erro.

---

## Etapa 1 — Model e regras

**Responsável:** _a definir_ · **Prazo:** _a definir_

**Entregáveis**
- [x] `Usuario` (abstrata), `Eleitor` (com título eleitoral), `Mesario` — com `podeAcessarPainelApuracao()`
- [x] `Cargo` (enum: `VEREADOR` com 3 dígitos, `PREFEITO` com 2 dígitos)
- [x] `Candidato` (cargo, número, nome, partido)
- [x] `TipoVoto` (enum: `VALIDO`, `BRANCO`, `NULO`)
- [x] Interfaces `Persistivel` e `Validavel`
- [x] `Voto` (cargo, tipo, número) implementando as duas interfaces
- [x] `SessaoEleitoral` (`abrir`, `encerrar`, `jaVotou`, `registrarVotos` com vereador e prefeito juntos)
- [ ] Padrões de projeto aplicados e documentados
- [ ] Testes JUnit do model (ver etapa 6)

**Pronto quando:** as classes compilam, batem com o diagrama de classes do README e o `Voto` não guarda nenhum dado do eleitor (sigilo).

---

## Etapa 2 — Integração Firebase

**Responsável:** _a definir_ · **Prazo:** _a definir_

**Entregáveis**
- [x] `FirebaseConfig` (pacote `repository`): conexão singleton com o Firestore, lendo `FIREBASE_PROJECT_ID` e `FIREBASE_CREDENTIALS_PATH` do `.env`
- [ ] Projeto criado no Firebase Console com o Firestore ativado e a chave de conta de serviço salva localmente
- [x] `FirebaseService` (`jaVotou`, `salvarVotos`, `lerVotos`)
- [x] Coleções do Firestore: `votos` (cargo, tipo e número, sem título) e `titulosQueVotaram` (coleção separada, título em hash). Candidatos ficam no código por enquanto
- [x] Gravação dos dois votos e da marcação do título em um único lote (tudo ou nada). Limitação de sigilo (hora de criação) descrita em [FLUXO.md](FLUXO.md)
- [ ] Regras de segurança restritas — nunca `allow read, write: if true`
- [ ] Documentação de como configurar o `firebase-config.json`

**Pronto quando:** os dois votos de um eleitor e a marcação do título são gravados juntos, e um título que já votou é reconhecido.

---

## Etapa 3 — Services de negócio

**Responsável:** _a definir_ · **Prazo:** _a definir_

**Entregáveis**
- [x] `VotacaoService.identificarEleitor(titulo)` — valida o formato, confere se a sessão está aberta e se o título ainda não votou
- [x] `VotacaoService.criarVoto` — classifica em `VALIDO`, `BRANCO` (número vazio) ou `NULO`
- [x] `VotacaoService.finalizarVotacao(eleitor, votoVereador, votoPrefeito)` — salva via `FirebaseService` e registra na sessão
- [x] `ApuracaoService` — votos de cada candidato, brancos e nulos por cargo
- [x] Tratamento de erro (sessão encerrada, título inválido ou repetido, falha de rede)
- [x] Escolha entre modo online (Firebase) e offline (lista na memória) por meio de `RepositorioVotos`
- [x] Roteiro de como a urna funcionava no terminal, comentado no `Main`, indicando qual tela e qual service cuida de cada passo
- [ ] Testes JUnit dos services (etapa 6)

**Pronto quando:** o fluxo `título → vereador → prefeito → finaliza` funciona sem interface gráfica.

---

## Etapa 4 — Telas Swing

**Responsável:** _a definir_ · **Prazo:** _a definir_

**Entregáveis**
- [x] `TelaBoasVindas` (capta o título, escolha Offline/Online no canto e acesso "Responsável", com senha, para encerrar a votação), seguindo `docs/reference/1-inicial`. Já existem também, em `view/components`, `Tema` (cores, fontes, botão, campo e barra superior), `CampoTitulo` e `DialogoSenha`, que as outras telas reaproveitam
- [x] Componentes prontos em `view/components` para as telas abaixo (teclado, caixas do número, painel do candidato, legenda, contagem, linha e bloco de resultado). Uso em [COMPONENTES.md](COMPONENTES.md)
- [ ] `TelaVotacao` (teclado numérico, corrige, branco, confirma), reutilizada para vereador e prefeito
- [ ] `TelaConscientizacao` (agradece por votar, mostra conteúdo educativo e volta ao início após 5 segundos)
- [ ] `TelaResultados` (resultados finais por cargo, exibidos só depois de encerrar a votação)
- [ ] Navegação entre telas

**Pronto quando:** é possível navegar por todas as telas com dados fictícios.

---

## Etapa 5 — Integração do fluxo

**Responsável:** _a definir_ · **Prazo:** _a definir_

**Entregáveis**
- [ ] Views ligadas aos services (substituir dados fictícios)
- [ ] `Main` iniciando a sessão e a primeira tela
- [ ] Fluxo completo de [FLUXO.md](FLUXO.md): título → vereador → prefeito → finaliza → 5 segundos → próximo eleitor
- [ ] Encerramento da votação pelo acesso discreto e exibição dos resultados

**Pronto quando:** dois eleitores votam em sequência e, ao encerrar a votação, a tela de resultados mostra os votos de ambos, por cargo, sem reiniciar o programa.

---

## Etapa 6 — QA e testes

**Responsável:** _a definir_ · **Prazo:** _a definir_

**Entregáveis**
- [ ] Testes JUnit do `model` (validação de voto, abrir/encerrar sessão, número com dígitos errados, voto em branco, título repetido, votação atômica de vereador e prefeito)
- [ ] Testes JUnit dos services (classificação e apuração por cargo)
- [ ] Validação manual do fluxo completo, com roteiro de teste
- [ ] Verificação do sigilo: nenhum voto referencia a identidade do eleitor
- [ ] Lista de bugs encontrados e corrigidos

**Pronto quando:** todos os testes passam e o fluxo completo roda do início ao fim sem erro.

---

## Etapa 7 — Extensão e relatório de impacto

**Responsável:** _a definir_ · **Prazo:** _a definir_

**Entregáveis**
- [ ] Contato com as escolas para combinar a aplicação (Edson)
- [ ] Slides de apresentação do projeto para as escolas (Edson)
- [ ] Aplicação real do projeto com o público-alvo da extensão
- [ ] Registro da aplicação (fotos, lista de participantes, feedback)
- [ ] Relatório de impacto social

**Pronto quando:** o relatório está redigido com dados reais da aplicação.

---

## Etapa 8 — Inovações extras (opcional)

**Responsável:** _a definir_ · **Prazo:** _a definir_

Só começa depois da etapa 6 concluída. Ideias a avaliar:
- [ ] Resultados atualizando em tempo real (listener do Firestore)
- [ ] Foto do candidato na tela de votação
- [ ] _a definir_

---

## Etapa 9 — Entrega final

**Responsável:** _a definir_ · **Prazo:** _a definir_

**Entregáveis**
- [ ] README atualizado (diagramas, instruções de execução, Firebase)
- [ ] Código final na `main`, sem credenciais
- [ ] Relatório de impacto anexado
- [x] Workflow `.github/workflows/release.yml` que gera a release no GitHub ao enviar uma tag `vX.Y.Z` (ver SETUP.md)
- [ ] Primeira release publicada (tag `v1.0.0`)
- [ ] Apresentação / demonstração ao professor

**Pronto quando:** outra pessoa consegue clonar, configurar o Firebase e executar seguindo só o README.

---

## Pontos de atenção

- O sigilo do voto vale para o modelo, o Firestore e os testes (etapas 1, 2 e 6): o título fica em coleção separada e o voto não tem título nem horário.
- O título eleitoral é dado pessoal: na aplicação real (etapa 7), usar títulos fictícios.
- A senha do acesso de encerramento fica no `.env` (`SENHA_RESPONSAVEL`), nunca no código. Quem rodar a urna precisa defini-la.
- A chave do Firebase nunca entra no Git.
