package com.urnaeletronica;

import com.urnaeletronica.model.Candidato;
import com.urnaeletronica.model.Cargo;

import java.util.List;

//Responsabilidade: candidatos fictícios de teste, usados pela janela (lista também em VOTE.md).

public final class DadosTeste {

    private DadosTeste() {
    }

    public static List<Candidato> candidatos() {
        return List.of(
            new Candidato(Cargo.PREFEITO, 28, "Natan Legal", "Partido do Futebol"),
            new Candidato(Cargo.PREFEITO, 99, "Guilherme Pastos", "Partido do Futsal"),
            new Candidato(Cargo.VEREADOR, 7, "Edson Damião", "Partido Esportivo"),//número 007 - deixamos assim pq o int do java torna 007 em 7 mas isso é corrigido na vizualização
            new Candidato(Cargo.VEREADOR, 700, "Mateus Fiu", "Partido do Futebol"),
            new Candidato(Cargo.VEREADOR, 999, "Davi Luzi", "Partido do Futsal")
        );
    }
}
