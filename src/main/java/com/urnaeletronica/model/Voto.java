package com.urnaeletronica.model;

import java.util.List;
import java.util.UUID;

/*Sigilo: o voto guarda apenas o cargo, o tipo e o número escolhido. Não guarda título, nome
nem horário, para que ninguém consiga descobrir quem votou em quem.*/

public class Voto implements Persistivel, Validavel {

    //Atributos
    private final String id;
    private final Cargo cargo;
    private final TipoVoto tipo;
    private final Integer numeroCandidato;

    //Construtor
    private Voto(Cargo cargo, TipoVoto tipo, Integer numeroCandidato) {

        this.id = UUID.randomUUID().toString();
        this.cargo = cargo;
        this.tipo = tipo;
        this.numeroCandidato = numeroCandidato;

        if (!validar()) {
            throw new IllegalArgumentException("Voto inválido.");
        }
    }

    //Cria um voto a partir do número informado
    public static Voto criarPorNumero(
        Cargo cargo,
        int numero,
        List<Candidato> candidatos) {

        if (cargo == null) {
            throw new IllegalArgumentException(
                "O cargo do voto não pode ser nulo."
            );
        }

        if (numero <= 0) {
            throw new IllegalArgumentException(
                "O número do candidato deve ser positivo."
            );
        }

        //O número precisa caber no cargo (3 dígitos para vereador e 2 para prefeito).
        //O texto digitado com todos os dígitos é conferido no VotacaoService.
        if (!cargo.aceitaNumero(numero)) {
            throw new IllegalArgumentException(
                "O número de " + cargo + " deve ter " + cargo.getDigitos() + " dígitos."
            );
        }

        if (candidatos == null) {
            throw new IllegalArgumentException(
                "A lista de candidatos não pode ser nula."
            );
        }

        //Verifica se o número pertence a algum candidato do mesmo cargo
        boolean existe = candidatos.stream().anyMatch(candidato ->
            candidato != null
            && candidato.getCargo() == cargo
            && candidato.getNumero() == numero
        );

        if (existe) {
            return new Voto(cargo, TipoVoto.VALIDO, numero);
        }

        //Se o número não existe, o voto será nulo
        return new Voto(cargo, TipoVoto.NULO, numero);
    }

    //Cria um voto em branco
    public static Voto branco(Cargo cargo) {
        return new Voto(cargo, TipoVoto.BRANCO, null);
    }

    //Getters
    public String getId() {
        return id;
    }

    public Cargo getCargo() {
        return cargo;
    }

    public TipoVoto getTipo() {
        return tipo;
    }

    public Integer getNumeroCandidato() {
        return numeroCandidato;
    }

    //Valida o estado do voto
    @Override
    public boolean validar() {

        if (cargo == null || tipo == null) {
            return false;
        }

        switch (tipo) {

            case VALIDO:
                return numeroCandidato != null && numeroCandidato > 0;

            case BRANCO:
                return numeroCandidato == null;

            case NULO:
                return numeroCandidato != null && numeroCandidato > 0;

            default:
                return false;
        }
    }

    //Salva o voto
    @Override
    public void salvar() {

        if (!validar()) {
            throw new IllegalStateException(
                "Não é possivel salvar um voto inválido."
            );
        }

        /*
         * A integração com o Firestore será implementada
         * quando um  membro definir o serviço responsável
         * pela persistência dos votos.
         */

        throw new UnsupportedOperationException(
            "A persistência no Firestore ainda não foi integrada."
        );
    }
}

/*ainda não existe uma implementação concreta da gravação no Firestore conectada a essa classe.
Isso evita que o programa informe que salvou um voto quando, na verdade, nada foi gravado.
Quando a integração estiver definida, esse método precisará ser ajustado em conjunto com o responsável pelo Firebase.*/
