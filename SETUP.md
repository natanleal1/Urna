# Setup do ambiente

Guia para clonar, configurar e executar a Urna Eletrônica de Conscientização.
Para a visão geral e a arquitetura, veja o [README](README.md); para o fluxo da urna, veja o [FLUXO](docs/FLUXO.md); para o plano de entregas, veja o [PIPELINE](docs/PIPELINE.md).

## Pré-requisitos

| Ferramenta | Versão | Observação |
|---|---|---|
| JDK | **21 (LTS)** | Obrigatório. O Gradle não baixa o JDK sozinho. |
| Git | qualquer recente | |
| Gradle | — | **Não precisa instalar.** O projeto usa o wrapper (`gradlew`). |

Confira o Java instalado:

```bash
java -version
```

A saída deve começar com `java version "21...` (ou `openjdk version "21...`). Se aparecer outra versão, instale o JDK 21 e ajuste o `JAVA_HOME`.

## 1. Clonar o repositório

```bash
git clone <url-do-repositorio>
```

```bash
cd Urna
```

## 2. Executar o projeto

No **Windows**, use `gradlew.bat`. No **Linux/macOS**, use `./gradlew`.

```bash
./gradlew run
```

O primeiro comando baixa o Gradle 8.14 e as dependências, e pode levar alguns minutos. As execuções seguintes são rápidas.

O comando abre a **janela da urna** (Swing). Por enquanto só a tela inicial existe, conforme `docs/reference/1-inicial`:
- Digite o título eleitoral (12 números, use um título fictício) e clique em **INICIAR VOTAÇÃO**.
- No canto inferior esquerdo, escolha o modo: **Offline** (votos na memória, somem ao fechar) ou **Online** (grava no Firebase, exige a seção 3). O padrão é Offline, e o modo só pode ser trocado antes do primeiro voto.
- No canto inferior direito, o link **Responsável** pede a senha para encerrar a votação. A senha é a `SENHA_RESPONSAVEL` do `.env` (veja o `.env.example`). Sem ela definida, o diálogo avisa e não encerra.

As telas de votação e de resultados ainda serão criadas. Enquanto isso, o fluxo completo pode ser testado pelo terminal (**CLI**):

```bash
./gradlew run --args="--cli"
```

Na CLI, escolha o modo (`1` Online ou `2` Local), digite um título, vote em vereador e prefeito, e digite `fim` para ver os resultados.

O `gradle.properties` do projeto já deixa o console do Gradle simples, para a barra de progresso (`EXECUTING`) não aparecer por cima da digitação.

> **Linux/macOS:** se aparecer `Permission denied`, rode `chmod +x gradlew` uma vez.

## Comandos do dia a dia

| Objetivo | Windows | Linux/macOS |
|---|---|---|
| Executar o app | `gradlew.bat run` | `./gradlew run` |
| Compilar | `gradlew.bat compileJava` | `./gradlew compileJava` |
| Rodar os testes | `gradlew.bat test` | `./gradlew test` |
| Compilar e testar tudo | `gradlew.bat build` | `./gradlew build` |
| Gerar o `.jar` executável | `gradlew.bat shadowJar` | `./gradlew shadowJar` |
| Limpar arquivos gerados | `gradlew.bat clean` | `./gradlew clean` |

O jar gerado fica em `build/libs/urna-1.0.0-all.jar` e roda com:

```bash
java -jar build/libs/urna-1.0.0-all.jar
```

Use `java -jar build/libs/urna-1.0.0-all.jar --cli` para a versão de terminal. Rodando o jar fora do Gradle, execute-o na pasta onde estão o `.env` e a chave do Firebase.

## Gerar uma release no GitHub

O workflow [.github/workflows/release.yml](.github/workflows/release.yml) cria a release sozinho quando uma **tag de versão** é enviada. Ele compila com Java 21, gera o jar e publica na aba *Releases* o `urna-X.Y.Z-all.jar` e o `.env.example`, com as notas geradas automaticamente.

```bash
git tag v1.0.0
```

```bash
git push origin v1.0.0
```

A tag precisa começar com `v` (`v1.0.0`, `v1.1.0`...). O número depois do `v` vira a versão no nome do jar. Para refazer uma release, apague a release e a tag no GitHub e envie a tag de novo. Quem baixar o jar precisa do Java 21 e, para o modo Online, do `.env` e da chave do Firebase (repassada em canal privado) na mesma pasta do jar.

O relatório HTML dos testes fica em `build/reports/tests/test/index.html`.

## 3. Configurar o Firebase

A integração com o Firestore usa uma chave de conta de serviço. **Essa chave não vai para o Git** (já está no `.gitignore`).

1. Acesse o [Firebase Console](https://console.firebase.google.com/) e abra (ou crie) o projeto da urna.
2. Ative o **Firestore Database**.
3. Vá em *Configurações do projeto → Contas de serviço → Gerar nova chave privada*.
4. Salve o arquivo baixado como:

   ```
   src/main/resources/firebase-config.json
   ```

5. Copie o `.env.example` para `.env` na raiz do projeto:

   ```bash
   cp .env.example .env
   ```

   No Windows (PowerShell): `Copy-Item .env.example .env`

6. Abra o `.env` e preencha:

   ```
   FIREBASE_PROJECT_ID=id-do-seu-projeto
   FIREBASE_CREDENTIALS_PATH=src/main/resources/firebase-config.json
   ```

   O `FIREBASE_PROJECT_ID` está em *Configurações do projeto → Geral*.

7. Em *Firestore → Regras*, mantenha regras restritas. **Nunca** use `allow read, write: if true`.

A conexão é feita por `FirebaseConfig` (pacote `repository`), que lê o `.env`. O `.env` e a chave **não vão para o Git** e a chave não é empacotada no `.jar`. Ela deve ser repassada à equipe por um canal privado, nunca por commit, issue ou chat público.

> **Atenção:** o Java usa a chave de **conta de serviço** (arquivo JSON). A configuração "web" do Firebase (`apiKey`, `appId`, etc., usada em JavaScript) **não** serve para este projeto.

Ao rodar o `.jar` fora do Gradle, execute-o a partir da pasta onde está o `.env`.

## Estrutura do projeto

```
Urna/
├── .env.example            Modelo das variáveis de ambiente (copie para .env)
├── .github/workflows/      Workflow que gera as releases no GitHub
├── build.gradle            Configuração do build (Java 21, dependências, plugins)
├── settings.gradle         Nome do projeto
├── gradlew / gradlew.bat   Wrapper do Gradle
├── gradle/wrapper/         Arquivos do wrapper
└── src/
    ├── main/
    │   ├── java/com/urnaeletronica/
    │   │   ├── Main.java   Abre a janela (ou a CLI, com --cli)
    │   │   ├── Cli.java    Urna em linha de comando
    │   │   ├── DadosTeste.java  Candidatos fictícios
    │   │   ├── model/      Classes de domínio
    │   │   ├── repository/ Conexão com o Firebase e onde os votos ficam
    │   │   ├── view/       Telas Swing (Tema, TelaBoasVindas, JanelaPrincipal...)
    │   │   └── service/    Regras de negócio e integração Firebase
    │   └── resources/      firebase-config.json (local, não versionado)
    └── test/java/com/urnaeletronica/   Testes JUnit 5
```

## Problemas comuns

**`Unsupported class file major version` ou erro de toolchain**
O JDK em uso não é o 21. Confira com `java -version` e com `echo $JAVA_HOME` (Linux/macOS) ou `echo %JAVA_HOME%` (Windows).

**Acentos trocados no console do Windows** (ex.: `Eletr�nica`)
É apenas a codificação do terminal, não um erro do programa. A CLI já imprime sem acentos de propósito. Se aparecer em outra saída (como mensagens do Gradle), rode `chcp 65001` antes do comando.

**`Permission denied` ao executar `./gradlew`**
Rode `chmod +x gradlew`.

**Testes não são encontrados (`NO-SOURCE` ou 0 testes)**
Os testes devem ficar em `src/test/java/com/urnaeletronica/` e usar JUnit 5 (`org.junit.jupiter`).

**Erro de credenciais do Firebase**
Confirme que o `.env` existe na raiz, que o arquivo apontado em `FIREBASE_CREDENTIALS_PATH` existe, é a chave de conta de serviço (não a configuração web) e pertence ao projeto de `FIREBASE_PROJECT_ID`.

**Build muito lento na primeira vez**
Normal: o wrapper baixa o Gradle e as dependências para `~/.gradle`. Depois fica em cache.
