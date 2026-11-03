package com.urnaeletronica.model;

/*Reponsabilidade: estabelecer um contrato para objetos que precisam verificar sua própria validade.*/
public interface Validavel {

    boolean validar();
    /*Uma interface define um contrato. Qualquer classe que implementar Validavel deverá fornecer uma implementação para
    boolean validar(); no projeto, quem implementará essa interface será classe Voto.
    */
}
