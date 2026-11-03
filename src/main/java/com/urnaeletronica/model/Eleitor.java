package com.urnaeletronica.model;

/*Responsabilidade: Representar a pessoa que participa da votação.

O eleitor herda o atríbuto nome de Usuario.*/


public class Eleitor extends Usuario  {

    //Construtor
    public Eleitor(String nome) {
        super(nome); /*O super chama o construtor da classe pai (Usuario)*/ 
    }

    //Implementação do método abstrato 
    @Override /*Indica subscrever o método herdado.*/
    public boolean podeAcessarPainelApuracao() {
        return false; 
        /*O eleitor retorna false, pois não possui autorização para acessar o painel de apuração.*/
    }
}
