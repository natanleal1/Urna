package com.urnaeletronica.service;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.WriteBatch;
import com.urnaeletronica.model.Candidato;
import com.urnaeletronica.model.Cargo;
import com.urnaeletronica.model.Voto;
import com.urnaeletronica.repository.FirebaseConfig;
import com.urnaeletronica.repository.RepositorioVotos;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

//Responsabilidade: gravar e ler votos no Firestore (modo online). Implementa RepositorioVotos.

/*Sigilo: votos e títulos ficam em coleções separadas e nenhum campo liga um ao outro.
O voto é salvo sem título e sem campo de horário. O título é salvo como hash (SHA-256).

Limitação: o Firestore guarda sozinho a hora de criação de cada documento (createTime).
Como tudo é gravado no mesmo lote, os documentos de um mesmo eleitor têm a mesma hora, o que
permitiria ligar o título aos seus votos. Para esta simulação educativa é aceitável; para
eliminar isso, o título teria de ser gravado em outra operação (perdendo o "tudo ou nada").*/

public class FirebaseService implements RepositorioVotos {

    private static final String VOTOS = "votos";
    private static final String TITULOS = "titulosQueVotaram";

    private final Firestore firestore = FirebaseConfig.getInstance().getFirestore();

    //Verifica se o título já votou (consulta o banco, então vale entre execuções)
    @Override
    public boolean jaVotou(String titulo) {
        return aguardar(firestore.collection(TITULOS).document(hash(titulo)).get()).exists();
    }

    //Grava os dois votos e a marcação do título em um único lote (tudo ou nada)
    @Override
    public void salvarVotos(Voto vereador, Voto prefeito, String titulo) {
        WriteBatch lote = firestore.batch();

        for (Voto voto : List.of(vereador, prefeito)) {
            Map<String, Object> dados = new HashMap<>();
            dados.put("cargo", voto.getCargo().name());
            dados.put("tipo", voto.getTipo().name());
            dados.put("numeroCandidato", voto.getNumeroCandidato());//null no voto em branco
            lote.set(firestore.collection(VOTOS).document(voto.getId()), dados);
        }

        lote.set(firestore.collection(TITULOS).document(hash(titulo)), Map.of("votou", true));
        aguardar(lote.commit());
    }

    //Lê todos os votos gravados (usado na apuração)
    @Override
    public List<Voto> lerVotos(List<Candidato> candidatos) {
        List<Voto> votos = new ArrayList<>();

        for (QueryDocumentSnapshot doc : aguardar(firestore.collection(VOTOS).get()).getDocuments()) {
            Cargo cargo = Cargo.valueOf(doc.getString("cargo"));
            Long numero = doc.getLong("numeroCandidato");

            votos.add(numero == null
                ? Voto.branco(cargo)
                : Voto.criarPorNumero(cargo, numero.intValue(), candidatos));
        }

        return votos;
    }

    //Espera o Firestore responder, com limite de tempo (sem internet a espera seria enorme)
    private static <T> T aguardar(ApiFuture<T> futuro) {
        try {
            return futuro.get(20, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Operação com o Firebase interrompida.", e);
        } catch (TimeoutException e) {
            throw new IllegalStateException("O Firebase não respondeu a tempo.", e);
        } catch (ExecutionException e) {
            throw new IllegalStateException("Falha ao acessar o Firebase: " + e.getCause().getMessage(), e);
        }
    }

    private static String hash(String titulo) {
        try {
            byte[] bytes = MessageDigest.getInstance("SHA-256").digest(titulo.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(bytes);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
