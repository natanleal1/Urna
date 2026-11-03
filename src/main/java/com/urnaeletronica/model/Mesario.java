package com.urnaeletronica.model;

//Reponsabilidade: representar o operador responsável pela urna.

public class Mesario extends Usuario  {

    //Construtor
    public Mesario(String nome) {
        super(nome); /*O super chama o construtor da classe pai (Usuario)*/ 
    }

    //Implementação do método abstrato 
    @Override /*Indica subscrever o método herdado.*/
    public boolean podeAcessarPainelApuracao() {
        return true; 
        /*O Mesario retorna true, pois possui autorização para acessar o painel de apuração.*/
    }
     }

