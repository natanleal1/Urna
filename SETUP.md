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

5. Em *Firestore → Regras*, mantenha regras restritas. **Nunca** use `allow read, write: if true`.

A chave deve ser repassada à equipe por um canal privado, nunca por commit, issue ou chat público.

## Estrutura do projeto

```
Urna/
├── build.gradle            Configuração do build (Java 21, dependências, plugins)
├── settings.gradle         Nome do projeto
├── gradlew / gradlew.bat   Wrapper do Gradle
├── gradle/wrapper/         Arquivos do wrapper
└── src/
    ├── main/
    │   ├── java/com/urnaeletronica/
    │   │   ├── Main.java
    │   │   ├── model/      Classes de domínio
    │   │   ├── view/       Telas Swing
    │   │   └── service/    Regras de negócio e integração Firebase
    │   └── resources/      firebase-config.json (local, não versionado)
    └── test/java/com/urnaeletronica/   Testes JUnit 5
```

## Problemas comuns

**`Unsupported class file major version` ou erro de toolchain**
O JDK em uso não é o 21. Confira com `java -version` e com `echo $JAVA_HOME` (Linux/macOS) ou `echo %JAVA_HOME%` (Windows).

**Acentos trocados no console do Windows** (ex.: `Eletr�nica`)
É apenas a codificação do terminal, não um erro do programa. Para corrigir na sessão atual, rode `chcp 65001` antes do comando.

**`Permission denied` ao executar `./gradlew`**
Rode `chmod +x gradlew`.

**Testes não são encontrados (`NO-SOURCE` ou 0 testes)**
Os testes devem ficar em `src/test/java/com/urnaeletronica/` e usar JUnit 5 (`org.junit.jupiter`).

**Erro de credenciais do Firebase**
Confirme que o arquivo `src/main/resources/firebase-config.json` existe, é a chave de conta de serviço (não a configuração web) e pertence ao projeto correto.

**Build muito lento na primeira vez**
Normal: o wrapper baixa o Gradle e as dependências para `~/.gradle`. Depois fica em cache.
