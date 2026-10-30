# Urna Eletrônica de Conscientização

Projeto de extensão da matéria de POO — simulação educativa de urna eletrônica (modelo TSE), em **Java Swing + Firebase**.

## Stack
Java 21 (LTS) · Swing · Firebase (Firestore) · Gradle · JUnit 5

## Equipe

| Papel | Responsabilidade |
|---|---|
| Davi - Desenvolvedor (Frontend/Swing) | Telas: BoasVindas, Votacao, Confirmacao, Conscientizacao, Resultados |
| Edson - Desenvolvedor (Model/Regras) | Classes de `model`, `VotacaoService`, `ApuracaoService`, padrões de projeto |
| Bastos - Desenvolvedor (Firebase) | `FirebaseService`, modelagem Firestore, regras de segurança, listeners em tempo real |
| Fiuza - QA | Testes JUnit, validação do fluxo completo ---- |
| Natan - Tech Lead & Suporte técnico | Direção técnica, suporte à equipe, cronograma, aplicação real do projeto de extensão, relatório de impacto social |
| Mateus - QA & Análise de Requisitos | Levantamento e análise de requisitos, testes JUnit, validação do fluxo completo |

## Arquitetura (MVC)

```mermaid
flowchart TB
    subgraph View["view"]
        TBV[TelaBoasVindas]
        TV[TelaVotacao]
        TC[TelaConfirmacao]
        TCS[TelaConscientizacao]
        TR[TelaResultados]
    end

    subgraph Service["service"]
        VS[VotacaoService]
        AS[ApuracaoService]
        FS[FirebaseService]
    end

    subgraph Model["model"]
        M[Candidato / Voto / SessaoEleitoral / Usuario]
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
    class Eleitor
    class Mesario
    Usuario <|-- Eleitor
    Usuario <|-- Mesario

    class Candidato {
        -String numero
        -String nome
        -String partido
    }

    class TipoVoto {
        <<enumeration>>
        VALIDO
        BRANCO
        NULO
    }

    class Voto {
        -String id
        -TipoVoto tipo
        +validar() boolean
        +salvar()
    }
    Voto ..|> Persistivel
    Voto ..|> Validavel
    Voto --> TipoVoto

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
        +abrir()
        +encerrar()
        +registrarVoto(Voto)
    }
    SessaoEleitoral "1" o-- "many" Voto

    class VotacaoService {
        +registrarVoto(String)
    }
    VotacaoService --> SessaoEleitoral
    VotacaoService --> FirebaseService

    class ApuracaoService {
        +apurarPorCandidato(SessaoEleitoral) Map
    }
    ApuracaoService --> SessaoEleitoral

    class FirebaseService {
        <<singleton>>
        +salvarVoto(Object)
        +escutarResultados(Runnable)
    }
```

## Fluxo de votação (sequência)

```mermaid
sequenceDiagram
    participant E as Eleitor
    participant TV as TelaVotacao
    participant VS as VotacaoService
    participant SE as SessaoEleitoral
    participant FB as FirebaseService

    E->>TV: digita número
    TV->>VS: registrarVoto(numero)
    VS->>VS: valida / classifica (VALIDO, BRANCO, NULO)
    VS->>SE: registrarVoto(voto)
    VS->>FB: salvarVoto(voto)
    FB-->>TV: confirmação
    TV-->>E: exibe TelaConscientizacao
```

## Estrutura de pacotes

```
com.urnaeletronica
├── Main.java
├── model/        Candidato, Voto, SessaoEleitoral, Usuario/Eleitor/Mesario, TipoVoto
├── view/         Telas Swing
├── controller/      Regras de negócio + integração Firebase
```


## Configurar Firebase

1. Criar projeto no [Firebase Console](https://console.firebase.google.com/)
2. Ativar Firestore
3. Substituir `src/main/resources/firebase-config.json` pela chave de conta de serviço
4. Restringir as regras do Firestore (nunca `allow read, write: if true`)

## Considerações

- Voto nunca vinculado à identidade do eleitor (sigilo)
- Priorizar: votação + apuração funcionais antes de inovações extras

