package com.urnaeletronica.model;

/*Responsabilidade: definir os cargos em disputa e a quantidade de dígitos do número de cada um.

A ordem das constantes é a ordem em que o eleitor vota: primeiro VEREADOR, depois PREFEITO
(igual à urna real em eleição municipal).*/

public enum Cargo {
    VEREADOR(3),
    PREFEITO(2);

    private final int digitos;//quantidade de dígitos do número dos candidatos do cargo

    Cargo(int digitos) {
        this.digitos = digitos;
    }

    public int getDigitos() {
        return digitos;
    }

    //O número é guardado como int, então 007 vira 7. Aceita de 1 até o maior número do cargo (999 ou 99)
    public boolean aceitaNumero(int numero) {
        return numero > 0 && numero < Math.pow(10, digitos);
    }

    //Mostra o número sempre com todos os dígitos (7 vira 007)
    public String formatarNumero(int numero) {
        return String.format("%0" + digitos + "d", numero);
    }
}
