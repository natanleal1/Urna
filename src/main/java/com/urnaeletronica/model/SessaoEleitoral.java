package com.urnaeletronica.model;

import java.util.ArrayList;
import java.util.List;

public class SessaoEleitoral {

    // Atributos
    private boolean aberta;
    private final List<Candidato> candidatos;
    private final List<Voto> votos;

    // Construtor
    public SessaoEleitoral(List<Candidato> candidatos) {

        if (candidatos == null || candidatos.isEmpty()) {
            throw new IllegalArgumentException(
                "A sessão precisa possuir candidatos."
            );
        }

        // Verifica se existem candidatos nulos
        if (candidatos.stream().anyMatch(c -> c == null)) {
            throw new IllegalArgumentException(
                "A lista não pode possuir candidatos nulos."
            );
        }

        // Verifica se existem números de candidatos repetidos
        long quantidadeNumeros = candidatos.stream()
            .map(Candidato::getNumero)
            .distinct()
            .count();

        if (quantidadeNumeros != candidatos.size()) {
            throw new IllegalArgumentException(
                "Não podem existir candidatos com números repetidos."
            );
        }

        this.aberta = false;
        this.candidatos = new ArrayList<>(candidatos);
        this.votos = new ArrayList<>();
    }

    // Abre a sessão eleitoral
    public void abrir() {

        if (aberta) {
            throw new IllegalStateException(
                "A sessão eleitoral já está aberta."
            );
        }

        aberta = true;
    }

    // Encerra a sessão eleitoral
    public void encerrar() {

        if (!aberta) {
            throw new IllegalStateException(
                "A sessão eleitoral já está encerrada."
            );
        }

        aberta = false;
    }

    // Registra um voto na sessão eleitoral
    public void registrarVoto(Voto voto) {

        // Verifica se a sessão está aberta
        if (!aberta) {
            throw new IllegalStateException(
                "A sessão eleitoral está encerrada."
            );
        }

        // Verifica se o voto não é nulo
        if (voto == null) {
            throw new IllegalArgumentException(
                "O voto não pode ser nulo."
            );
        }

        // Verifica se o voto está estruturalmente válido
        if (!voto.validar()) {
            throw new IllegalArgumentException(
                "O voto informado é inválido."
            );
        }

        // Verifica se o candidato pertence à eleição
        boolean candidatoExiste = candidatos.stream()
            .anyMatch(c ->
                c.getNumero() == voto.getNumeroCandidato()
            );

        // Um voto válido precisa apontar para um candidato existente
        if (voto.getTipo() == TipoVoto.VALIDO && !candidatoExiste) {
            throw new IllegalArgumentException(
                "O candidato informado não existe nesta eleição."
            );
        }

        // Um voto nulo não pode apontar para um candidato existente
        if (voto.getTipo() == TipoVoto.NULO && candidatoExiste) {
            throw new IllegalArgumentException(
                "O voto foi classificado como nulo incorretamente."
            );
        }

        // Registra o voto
        votos.add(voto);
    }

    // Getters
    public boolean isAberta() {
        return aberta;
    }

    public List<Candidato> getCandidatos() {
        return List.copyOf(candidatos);
    }

    public List<Voto> getVotos() {
        return List.copyOf(votos);
    }
}
