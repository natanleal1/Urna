package com.urnaeletronica.model;

import java.util.List;
import java.util.UUID;

public class Voto  implements Persistivel, Validavel  {

//Atributos
private final String id;
private final TipoVoto tipo;
private final Integer numeroCandidato;

//Construtor
private Voto(TipoVoto tipo, Integer numeroCandidato) {

this.id = UUID.randomUUID().toString();
this.tipo = tipo;
this.numeroCandidato = numeroCandidato;

if (!validar()) {
    throw new IllegalArgumentException("Voto inválido.");

    }
  }

  //Cria um voto a partir do número informado
  public static Voto criarPorNumero(
    int numero,
    List<Candidato> candidatos) {

        if (numero <= 0) {
            throw new IllegalArgumentException(
                "O número do candidato deve ser positivo."
            );
        }

        if (candidatos == null) {
            throw new IllegalAccessException(
                "A lista de candidatos não pode ser nula."
            );
        }

        //Verifica se o número pertence a algum candidato
        boolean existe = candidatos.stream().anyMatch(candidato -> candidato != null && candidato.getNumber() == numero);

        if (existe) {
            return new Voto(TipoVoto.VALIDO, numero);

        }

        //Se o número não existe, o voto será nulo
        return new voto(TipoVoto.NULO, numero);
    }

    //Cria um voto em branco
    public static Voto branco() {
        return new Voto(TipoVoto.BRANCO, null);

    }

    //Getters
    public String getId() {
        return id;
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

        if (tipo == null) {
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
            throw new IllegalAccessException(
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
