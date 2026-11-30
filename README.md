# Urna Eletrônica de Conscientização

Projeto de extensão da matéria de POO — simulação educativa de urna eletrônica (modelo TSE), em **Java Swing + Firebase**.

## Stack
Java 21 (LTS) · Swing · Firebase (Firestore) · Gradle

## Equipe

| Papel | Responsabilidade |
|---|---|
| Davi - Desenvolvedor Integrador de Componentes | Integração dos componentes nas telas: Votacao, Conscientizacao, Resultados |
| Edson - Desenvolvedor (Model/Regras) | Classes de `model`, `VotacaoService`, `ApuracaoService`, padrões de projeto. Contato com as escolas e slides de apresentação |
| Guilherme Bastos - Desenvolvedor Web | Documentação do sistema em HTML5 |
| Natan - Tech Lead & Desenvolvedor | Direção técnica, desenvolvimento do sistema (estrutura do projeto, services, integração com o Firebase, tela inicial, navegação e componentes visuais), suporte à equipe, cronograma, aplicação real do projeto de extensão, relatório de impacto social |
| Mateus - Análise de Requisitos | Levantamento e análise de requisitos |

## Documentação

| Arquivo | Conteúdo |
|---|---|
| [SETUP.md](SETUP.md) | Como configurar o ambiente e executar o projeto |
| [docs/FLUXO.md](docs/FLUXO.md) | Fluxo da urna: título → vota → finaliza → próximo eleitor → resultados |
| [docs/PIPELINE.md](docs/PIPELINE.md) | Linha de entregas do projeto |
| [docs/COMPONENTES.md](docs/COMPONENTES.md) | Componentes prontos para montar as telas |

## Fluxo resumido

1. O eleitor digita o **título eleitoral**.
2. Vota para **Vereador** (3 dígitos) e depois para **Prefeito** (2 dígitos).
3. Finaliza: agradece por votar.
4. Após **5 segundos**, a urna volta ao início para o próximo eleitor.
5. Ao final de tudo, a votação é encerrada e a urna **mostra os resultados**.

Detalhes, regras e telas em [docs/FLUXO.md](docs/FLUXO.md).

## Arquitetura (MVC)

```mermaid
flowchart TB
    subgraph View["view"]
        TBV[TelaBoasVindas]
        TV[TelaVotacao]
        TCS[TelaConscientizacao]
        TR[TelaResultados]
    end

    subgraph Service["service"]
        VS[VotacaoService]
        AS[ApuracaoService]
        FS[FirebaseService]
    end

    subgraph Model["model"]
        M[Cargo / Candidato / Voto / SessaoEleitoral / Usuario]
    end

    subgraph Ext["Firebase"]
        FB[(Firestore)]
    end

    View --> Service
    Service --> Model
    FS --> FB
    VS --> FS
    AS --> FS
```

## Diagrama de classes

```mermaid
classDiagram
    class Usuario {
        <<abstract>>
        -String nome
        +podeAcessarPainelApuracao() boolean
    }
    class Eleitor {
        -String tituloEleitoral
        +isTituloValido(String) boolean
    }
    class Mesario
    Usuario <|-- Eleitor
    Usuario <|-- Mesario

    class Cargo {
        <<enumeration>>
        VEREADOR
        PREFEITO
        +getDigitos() int
    }

    class Candidato {
        -Cargo cargo
        -int numero
        -String nome
        -String partido
    }
    Candidato --> Cargo

    class TipoVoto {
        <<enumeration>>
        VALIDO
        BRANCO
        NULO
    }

    class Voto {
        -String id
        -Cargo cargo
        -TipoVoto tipo
        -Integer numeroCandidato
        +validar() boolean
        +salvar()
    }
    Voto ..|> Persistivel
    Voto ..|> Validavel
    Voto --> TipoVoto
    Voto --> Cargo

    class Persistivel {
        <<interface>>
        +salvar()
    }
    class Validavel {
        <<interface>>
        +validar() boolean
    }

    class SessaoEleitoral {
        -boolean aberta
        -Set titulosQueVotaram
        +abrir()
        +encerrar()
        +jaVotou(String) boolean
        +registrarVotos(Eleitor, Voto, Voto)
        +buscarCandidato(Cargo, int) Optional
    }
    SessaoEleitoral "1" o-- "many" Candidato
    SessaoEleitoral "1" o-- "many" Voto

    class VotacaoService {
        +identificarEleitor(String) Eleitor
        +criarVoto(Cargo, String) Voto
        +consultarCandidato(Cargo, int) Optional
        +finalizarVotacao(Eleitor, Voto, Voto)
    }
    VotacaoService --> SessaoEleitoral
    VotacaoService --> RepositorioVotos

    class ApuracaoService {
        +apurarPorCandidato(List, Cargo) Map
        +contar(List, Cargo, TipoVoto) long
    }
    ApuracaoService --> Voto

    class RepositorioVotos {
        <<interface>>
        +jaVotou(String) boolean
        +salvarVotos(Voto, Voto, String)
        +lerVotos(List) List
    }
    class FirebaseService {
        Modo online
    }
    class RepositorioLocal {
        Modo local, em memoria
    }
    RepositorioVotos <|.. FirebaseService
    RepositorioVotos <|.. RepositorioLocal
    FirebaseService --> FirebaseConfig

    class FirebaseConfig {
        <<singleton>>
        +getInstance() FirebaseConfig
        +getFirestore() Firestore
    }
```

## Fluxo de votação (sequência)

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
    TB->>TV: abre votação de VEREADOR
    E->>TV: digita número e CONFIRMA
    TV->>TV: reabre para PREFEITO
    E->>TV: digita número e CONFIRMA
    TV->>VS: finalizarVotacao(eleitor, votoVereador, votoPrefeito)
    VS->>SE: registrarVotos(...)
    VS->>FB: salvarVotos(...)
    FB-->>TV: confirmação
    TV->>TC: agradece por votar
    Note over TC,TB: após 5 segundos volta para a TelaBoasVindas
```

O fluxo completo, com regras e estados, está em [docs/FLUXO.md](docs/FLUXO.md).

## Estrutura de pacotes

```
com.urnaeletronica
├── Main.java     Abre a janela Swing (traz comentado o roteiro de como era no terminal)
├── DadosTeste.java  Candidatos fictícios
├── model/        Cargo, Candidato, Voto, SessaoEleitoral, Usuario/Eleitor/Mesario, TipoVoto
├── view/         Telas Swing (TelaBoasVindas, JanelaPrincipal...)
│   └── components/  Peças reaproveitáveis das telas (veja docs/COMPONENTES.md)
├── service/      Regras de negócio + integração Firebase
├── repository/   Conexão com o Firebase (FirebaseConfig) e onde os votos ficam (RepositorioVotos, RepositorioLocal)
```


## Configurar Firebase

1. Criar projeto no [Firebase Console](https://console.firebase.google.com/)
2. Ativar Firestore
3. Salvar a chave de conta de serviço em `src/main/resources/firebase-config.json`
4. Copiar `.env.example` para `.env` e preencher `FIREBASE_PROJECT_ID` e `FIREBASE_CREDENTIALS_PATH`
5. Restringir as regras do Firestore (nunca `allow read, write: if true`)

A conexão é inicializada por `FirebaseConfig` (pacote `repository`). Passo a passo completo no [SETUP.md](SETUP.md).

## Considerações

- Voto nunca vinculado à identidade do eleitor (sigilo): o título só libera a votação e fica em coleção separada
- O título eleitoral é dado pessoal: na aplicação real, usar títulos fictícios
- Os resultados só aparecem no final, depois que a votação é encerrada
- Priorizar: votação + apuração funcionais antes de inovações extras

