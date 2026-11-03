package com.urnaeletronica.model;

/*Reponsabilidade: define o contrato de persistência

obs: essa parte depende diretamente da implementação de persistência do Firebase.
Em todo caso o método salvar() ficará preparado, mas não fingirá que gravou um voto no banco.*/

public interface Persistivel {
    void salvar();
}

/* Explicação:

Uma interface define um contrato que as classes implementadoras devem cumprir.

Neste caso, qualquer classe que implementar Persistivel deverá possuir o método salvar()

No nosso projeto, a classe Voto implementará essa interface.*/
