package com.urnaeletronica.repository;

import com.urnaeletronica.model.Candidato;
import com.urnaeletronica.model.Voto;

import java.util.List;

//Responsabilidade: contrato de onde os votos ficam guardados (Firebase ou memória).
//O VotacaoService só conhece este contrato, então funciona igual nos dois modos.

public interface RepositorioVotos {

    //Verifica se o título já votou
    boolean jaVotou(String titulo);

    //Guarda os dois votos e marca o título como já utilizado
    void salvarVotos(Voto vereador, Voto prefeito, String titulo);

    //Devolve todos os votos guardados (usado na apuração)
    List<Voto> lerVotos(List<Candidato> candidatos);
}
