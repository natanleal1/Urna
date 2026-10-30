# Pipeline de Entregas — Urna Eletrônica de Conscientização

Linha de entregas do projeto, derivada da arquitetura e da equipe definidas no [README](README.md).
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
| 1 | Model e regras | `model` | _a definir_ | 0 | _a definir_ | ⬜ |
| 2 | Integração Firebase | `service` | _a definir_ | 0 | _a definir_ | ⬜ |
| 3 | Services de negócio | `service` | _a definir_ | 1, 2 | _a definir_ | ⬜ |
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
- [ ] `Usuario` (abstrata), `Eleitor`, `Mesario` — com `podeAcessarPainelApuracao()`
- [ ] `Candidato` (número, nome, partido)
- [ ] `TipoVoto` (enum: `VALIDO`, `BRANCO`, `NULO`)
- [ ] Interfaces `Persistivel` e `Validavel`
- [ ] `Voto` implementando as duas interfaces
- [ ] `SessaoEleitoral` (`abrir`, `encerrar`, `registrarVoto`)
- [ ] Padrões de projeto aplicados e documentados

**Pronto quando:** as classes compilam, batem com o diagrama de classes do README e o `Voto` não guarda nenhum dado do eleitor (sigilo).

---

## Etapa 2 — Integração Firebase

**Responsável:** _a definir_ · **Prazo:** _a definir_

**Entregáveis**
- [ ] `FirebaseService` como singleton (`salvarVoto`, `escutarResultados`)
- [ ] Modelagem das coleções do Firestore (candidatos, votos, sessão)
- [ ] Regras de segurança restritas — nunca `allow read, write: if true`
- [ ] Listeners em tempo real para os resultados
- [ ] Documentação de como configurar o `firebase-config.json`

**Pronto quando:** um voto de teste é gravado no Firestore e o listener recebe a atualização.

---

## Etapa 3 — Services de negócio

**Responsável:** _a definir_ · **Prazo:** _a definir_

**Entregáveis**
- [ ] `VotacaoService.registrarVoto(numero)` — valida, classifica (`VALIDO`/`BRANCO`/`NULO`), registra na sessão e salva via `FirebaseService`
- [ ] `ApuracaoService.apurarPorCandidato(SessaoEleitoral)` — contagem por candidato, brancos e nulos
- [ ] Tratamento de erro (sessão fechada, falha de rede, número inválido)

**Pronto quando:** o fluxo `digita número → classifica → salva` funciona sem interface gráfica.

---

## Etapa 4 — Telas Swing

**Responsável:** _a definir_ · **Prazo:** _a definir_

**Entregáveis**
- [ ] `TelaBoasVindas`
- [ ] `TelaVotacao` (teclado numérico, corrige, branco, confirma)
- [ ] `TelaConfirmacao`
- [ ] `TelaConscientizacao` (conteúdo educativo exibido após o voto)
- [ ] `TelaResultados` (painel de apuração, restrito ao `Mesario`)
- [ ] Navegação entre telas

**Pronto quando:** é possível navegar por todas as telas com dados fictícios.

---

## Etapa 5 — Integração do fluxo

**Responsável:** _a definir_ · **Prazo:** _a definir_

**Entregáveis**
- [ ] Views ligadas aos services (substituir dados fictícios)
- [ ] `Main` iniciando a sessão e a primeira tela
- [ ] Fluxo completo: boas-vindas → votação → confirmação → conscientização
- [ ] Resultados atualizando em tempo real

**Pronto quando:** um voto feito na urna aparece na tela de resultados sem reiniciar o programa.

---

## Etapa 6 — QA e testes

**Responsável:** _a definir_ · **Prazo:** _a definir_

**Entregáveis**
- [ ] Testes JUnit do `model` (validação de voto, abrir/encerrar sessão)
- [ ] Testes JUnit dos services (classificação e apuração)
- [ ] Validação manual do fluxo completo, com roteiro de teste
- [ ] Verificação do sigilo: nenhum voto referencia a identidade do eleitor
- [ ] Lista de bugs encontrados e corrigidos

**Pronto quando:** todos os testes passam e o fluxo completo roda do início ao fim sem erro.

---

## Etapa 7 — Extensão e relatório de impacto

**Responsável:** _a definir_ · **Prazo:** _a definir_

**Entregáveis**
- [ ] Aplicação real do projeto com o público-alvo da extensão
- [ ] Registro da aplicação (fotos, lista de participantes, feedback)
- [ ] Relatório de impacto social

**Pronto quando:** o relatório está redigido com dados reais da aplicação.

---

## Etapa 8 — Inovações extras (opcional)

**Responsável:** _a definir_ · **Prazo:** _a definir_

Só começa depois da etapa 6 concluída. Ideias a avaliar:
- [ ] _a definir_

---

## Etapa 9 — Entrega final

**Responsável:** _a definir_ · **Prazo:** _a definir_

**Entregáveis**
- [ ] README atualizado (diagramas, instruções de execução, Firebase)
- [ ] Código final na `main`, sem credenciais
- [ ] Relatório de impacto anexado
- [ ] Apresentação / demonstração ao professor

**Pronto quando:** outra pessoa consegue clonar, configurar o Firebase e executar seguindo só o README.

---

## Pontos de atenção

- O diagrama de arquitetura do README chama a camada de `service`, mas a árvore de pacotes lista `controller`. Definam um nome só antes da etapa 0.
- O sigilo do voto vale para o modelo, o Firestore e os testes (etapas 1, 2 e 6).
- A chave do Firebase nunca entra no Git.
