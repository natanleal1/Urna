package com.urnaeletronica.model;

/*Responsabilidade: definir os cargos em disputa e a quantidade de dígitos do número de cada um.

A ordem das constantes é a ordem em que o eleitor vota: primeiro VEREADOR, depois PREFEITO
(igual à urna real em eleição municipal).*/

public enum Cargo {
    VEREADOR(5),
    PREFEITO(2);

    private final int digitos;//quantidade de dígitos do número dos candidatos do cargo

    Cargo(int digitos) {
        this.digitos = digitos;
    }

    public int getDigitos() {
        return digitos;
    }
}
