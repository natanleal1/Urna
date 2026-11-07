package com.urnaeletronica.repository;

import com.urnaeletronica.model.Candidato;
import com.urnaeletronica.model.Voto;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

//Responsabilidade: guardar os votos em listas na memória (modo local, sem Firebase).
//Tudo se perde quando o programa fecha.

public class RepositorioLocal implements RepositorioVotos {

    private final List<Voto> votos = new ArrayList<>();
    private final Set<String> titulos = new HashSet<>();

    @Override
    public boolean jaVotou(String titulo) {
        return titulos.contains(titulo);
    }

    @Override
    public void salvarVotos(Voto vereador, Voto prefeito, String titulo) {
        votos.add(vereador);
        votos.add(prefeito);
        titulos.add(titulo);
    }

    @Override
    public List<Voto> lerVotos(List<Candidato> candidatos) {
        return List.copyOf(votos);
    }
}
