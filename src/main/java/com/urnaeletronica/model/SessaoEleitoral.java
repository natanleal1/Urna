package com.urnaeletronica.model;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public class SessaoEleitoral {

    // Atributos
    private boolean aberta;
    private final List<Candidato> candidatos;
    private final List<Voto> votos;

    /*Títulos que já votaram. Fica separado da lista de votos de propósito: não existe nenhuma
    ligação entre quem votou e em quem votou (sigilo).*/
    private final Set<String> titulosQueVotaram;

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

        // Verifica se existem números repetidos dentro do mesmo cargo
        long quantidadeNumeros = candidatos.stream()
            .map(c -> c.getCargo() + "-" + c.getNumero())
            .distinct()
            .count();

        if (quantidadeNumeros != candidatos.size()) {
            throw new IllegalArgumentException(
                "Não podem existir candidatos com números repetidos no mesmo cargo."
            );
        }

        // Todo cargo da votação precisa ter pelo menos um candidato
        for (Cargo cargo : Cargo.values()) {
            boolean temCandidato = candidatos.stream()
                .anyMatch(c -> c.getCargo() == cargo);

            if (!temCandidato) {
                throw new IllegalArgumentException(
                    "A sessão precisa possuir candidatos para o cargo " + cargo + "."
                );
            }
        }

        this.aberta = false;
        this.candidatos = new ArrayList<>(candidatos);
        this.votos = new ArrayList<>();
        this.titulosQueVotaram = new HashSet<>();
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

    // Verifica se o título já votou nesta sessão
    public boolean jaVotou(String tituloEleitoral) {
        return titulosQueVotaram.contains(tituloEleitoral);
    }

    /*Finaliza a votação de um eleitor: registra o voto de vereador e o de prefeito de uma vez só.
    Ou entram os dois votos ou nenhum (se algo for inválido, nada é registrado).*/
    public void registrarVotos(Eleitor eleitor, Voto votoVereador, Voto votoPrefeito) {

        // Verifica se a sessão está aberta
        if (!aberta) {
            throw new IllegalStateException(
                "A sessão eleitoral está encerrada."
            );
        }

        // Verifica se o eleitor não é nulo
        if (eleitor == null) {
            throw new IllegalArgumentException(
                "O eleitor não pode ser nulo."
            );
        }

        // Cada título só pode votar uma vez
        if (jaVotou(eleitor.getTituloEleitoral())) {
            throw new IllegalStateException(
                "Este título eleitoral já votou."
            );
        }

        // Valida os dois votos antes de registrar qualquer um
        validarVoto(votoVereador, Cargo.VEREADOR);
        validarVoto(votoPrefeito, Cargo.PREFEITO);

        // Registra os votos e marca o título como já utilizado
        votos.add(votoVereador);
        votos.add(votoPrefeito);
        titulosQueVotaram.add(eleitor.getTituloEleitoral());
    }

    // Confere se o voto é do cargo esperado e se está coerente com os candidatos da eleição
    private void validarVoto(Voto voto, Cargo cargoEsperado) {

        // Verifica se o voto não é nulo
        if (voto == null) {
            throw new IllegalArgumentException(
                "O voto não pode ser nulo."
            );
        }

        // Verifica se o voto é do cargo certo
        if (voto.getCargo() != cargoEsperado) {
            throw new IllegalArgumentException(
                "O voto deveria ser para " + cargoEsperado + "."
            );
        }

        // Verifica se o voto está estruturalmente válido
        if (!voto.validar()) {
            throw new IllegalArgumentException(
                "O voto informado é inválido."
            );
        }

        // Verifica se o candidato pertence à eleição (voto em branco não tem candidato)
        boolean candidatoExiste = voto.getNumeroCandidato() != null
            && buscarCandidato(voto.getCargo(), voto.getNumeroCandidato()).isPresent();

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
    }

    // Procura um candidato pelo cargo e número (usado pela tela para mostrar nome e partido)
    public Optional<Candidato> buscarCandidato(Cargo cargo, int numero) {
        return candidatos.stream()
            .filter(c -> c.getCargo() == cargo && c.getNumero() == numero)
            .findFirst();
    }

    // Getters
    public boolean isAberta() {
        return aberta;
    }

    public List<Candidato> getCandidatos() {
        return List.copyOf(candidatos);
    }

    public List<Candidato> getCandidatos(Cargo cargo) {
        return candidatos.stream()
            .filter(c -> c.getCargo() == cargo)
            .toList();
    }

    public List<Voto> getVotos() {
        return List.copyOf(votos);
    }

    public List<Voto> getVotos(Cargo cargo) {
        return votos.stream()
            .filter(v -> v.getCargo() == cargo)
            .toList();
    }
}
