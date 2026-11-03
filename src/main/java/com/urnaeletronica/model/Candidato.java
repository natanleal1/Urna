package com.urnaeletronica.model;

//Responsabilidade: Representar um candidato que poderá aparecer na urna.

public class Candidato {
    private int numero;//número utilizado pelo eleitor para votar
    private String nome;//nome do candidato
    private String partido;//partido ao qual pertence


    //Construtor
    public Candidato(int numero, String nome, String partido) {
        setNumero(numero);
        setNome(nome);
        setPartido(partido);
    }

    //Getters - guardar os dados
    public int getNumero(){
        return numero;
    }

    public String getNome(){
        return nome;
    }

    public String getPartido(){
        return partido;
    }

    //Setters - alterações dos dados e verificar se os valores são validos
    public void setNumero(int numero) {
        if (numero <= 0){
            throw new IllegalArgumentException(
                "O número do candidato deve ser positivo."
            );
        }
        this.numero = numero;
    }

    public void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException(
                "O nome do candidato não pode ser vazio."
            );
        }

        this.nome = nome;

    }

    public void setPartido(String partido) {
        if (partido == null || partido.isBlank()) {
            throw new IllegalArgumentException(
                "O partido não pode ser vazio."
            );
        }

        this.partido = partido;
    }
}
