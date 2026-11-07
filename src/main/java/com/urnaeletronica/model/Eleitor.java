package com.urnaeletronica.model;

/*Responsabilidade: Representar a pessoa que participa da votação.

O eleitor herda o atríbuto nome de Usuario.

Na urna o eleitor é identificado apenas pelo título eleitoral (12 dígitos). O nome não é
coletado, então o eleitor usa o nome padrão "Eleitor".

Sigilo: o título serve só para liberar a votação e impedir voto duplicado. Ele nunca pode ser
guardado junto com o Voto.*/


public class Eleitor extends Usuario  {

    private final String tituloEleitoral;//12 dígitos, só números

    //Construtor
    public Eleitor(String tituloEleitoral) {
        super("Eleitor"); /*O super chama o construtor da classe pai (Usuario)*/

        if (!isTituloValido(tituloEleitoral)) {
            throw new IllegalArgumentException(
                "O título eleitoral deve ter 12 dígitos numéricos."
            );
        }

        this.tituloEleitoral = tituloEleitoral;
    }

    //Verifica o formato do título (usado pela tela antes de criar o eleitor)
    public static boolean isTituloValido(String titulo) {
        return titulo != null && titulo.matches("\\d{12}");
    }

    public String getTituloEleitoral() {
        return tituloEleitoral;
    }

    //Implementação do método abstrato
    @Override /*Indica subscrever o método herdado.*/
    public boolean podeAcessarPainelApuracao() {
        return false;
        /*O eleitor retorna false, pois não possui autorização para acessar o painel de apuração.*/
    }
}
