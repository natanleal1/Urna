package com.urnaeletronica.repository;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.firestore.Firestore;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.cloud.FirestoreClient;
import io.github.cdimascio.dotenv.Dotenv;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;

//Responsabilidade: inicializar a conexão com o Firebase e entregar o Firestore para o resto do sistema.

/*Singleton: existe uma única conexão em toda a aplicação. Quem precisar do banco chama
FirebaseConfig.getInstance().getFirestore().

As configurações vêm do arquivo .env (ou de variáveis de ambiente do sistema):
FIREBASE_PROJECT_ID -> id do projeto no Firebase
FIREBASE_CREDENTIALS_PATH -> caminho do JSON da conta de serviço

Nada de chave ou senha fica escrito no código.*/

public class FirebaseConfig {

    //Nomes das variáveis do .env
    private static final String VAR_PROJECT_ID = "FIREBASE_PROJECT_ID";
    private static final String VAR_CREDENCIAIS = "FIREBASE_CREDENTIALS_PATH";

    //Atributos
    private static FirebaseConfig instancia;
    private final Firestore firestore;

    //Construtor privado: só o getInstance() cria a conexão
    private FirebaseConfig() {

        //ignoreIfMissing: se não houver .env, ainda tenta as variáveis de ambiente do sistema
        Dotenv env = Dotenv.configure().ignoreIfMissing().load();

        String projectId = lerVariavel(env, VAR_PROJECT_ID);
        String caminhoCredenciais = lerVariavel(env, VAR_CREDENCIAIS);

        try (FileInputStream chave = new FileInputStream(caminhoCredenciais)) {

            FirebaseOptions opcoes = FirebaseOptions.builder()
                .setCredentials(GoogleCredentials.fromStream(chave))
                .setProjectId(projectId)
                .build();

            //Evita erro se o app já tiver sido inicializado
            if (FirebaseApp.getApps().isEmpty()) {
                FirebaseApp.initializeApp(opcoes);
            }

        } catch (FileNotFoundException e) {
            throw new IllegalStateException(
                "Arquivo de credenciais do Firebase não encontrado em '"
                + caminhoCredenciais + "'. Veja a seção Firebase do SETUP.md.", e
            );
        } catch (IOException e) {
            throw new IllegalStateException(
                "Não foi possível ler as credenciais do Firebase. "
                + "Confira se o arquivo é a chave de conta de serviço (JSON).", e
            );
        }

        this.firestore = FirestoreClient.getFirestore();
    }

    //Devolve a única instância (cria na primeira chamada)
    public static synchronized FirebaseConfig getInstance() {
        if (instancia == null) {
            instancia = new FirebaseConfig();
        }

        return instancia;
    }

    public Firestore getFirestore() {
        return firestore;
    }

    //Lê uma variável obrigatória do .env
    private static String lerVariavel(Dotenv env, String nome) {
        String valor = env.get(nome);

        if (valor == null || valor.isBlank()) {
            throw new IllegalStateException(
                "A variável " + nome + " não foi definida. "
                + "Copie o .env.example para .env e preencha os valores."
            );
        }

        return valor.trim();
    }
}
