package com.urnaeletronica.model;

//Responsabilidade: Representar qualquer pessoa que interage com a urna.

/*Essa Classe será abstrata porque não vai ser criado um usuário genérico. Ao invés disso
será feito usuários especializados como eleitor e mesário.*/

public abstract class Usuario {
    private String nome;

    //Construtor 
    public Usuario(String nome){
        setNome(nome);
    }

    //Getters - guardar os dados
    public String getNome(){
        return nome;
    }

    //Setter - alterações dos dados e verificar se os valores são validos
    public void setNome(String nome){
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException( 
                "O nome do usuário não pode ser vazio."
        );

        }

        this.nome = nome;
    }

    //Método abstrato
    public abstract boolean podeAcessarPainelApuracao();
}

/*
public abstract class Usuario -> A palavra abstract significa que essa classe não poderá ser instanciada diretamente.

public abstract boolean podeAcessarPainelApuracao(); -> Esse método não possui implementação na classe pai.
Cada classe filha será responsável por definir seu comportamento.
*/
