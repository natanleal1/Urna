package com.urnaeletronica;

import com.urnaeletronica.view.JanelaPrincipal;

import javax.swing.SwingUtilities;

//Responsabilidade: ponto de entrada. Abre a janela (Swing).

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new JanelaPrincipal().setVisible(true));
    }

    /*
     * ROTEIRO: como a urna funcionava no terminal, antes do Swing.
     * Cada passo diz qual tela e qual service cuidam dele agora. As linhas com System.out
     * eram o que aparecia no terminal. Serve de guia para quem for criar as próximas telas.
     *
     * 0) PREPARAÇÃO  ->  JanelaPrincipal
     *    SessaoEleitoral sessao = new SessaoEleitoral(DadosTeste.candidatos());
     *    sessao.abrir();
     *
     * 1) MODO  ->  TelaBoasVindas (botões Offline e Online)
     *    System.out.println("1 - Online (grava no Firebase)");
     *    System.out.println("2 - Local (grava na memoria, some ao fechar)");
     *    System.out.print("Modo: ");
     *    RepositorioVotos repositorio = opcao.equals("1") ? new FirebaseService() : new RepositorioLocal();
     *    VotacaoService votacao = new VotacaoService(sessao, repositorio);
     *
     * 2) TÍTULO  ->  TelaBoasVindas (usa VotacaoService.identificarEleitor)
     *    System.out.print("Titulo (12 digitos) ou fim: ");
     *    Eleitor eleitor = votacao.identificarEleitor(titulo);
     *    System.out.println("Erro: Este titulo ja votou.");      //ou "A votacao esta encerrada."
     *
     * 3) VOTO PARA VEREADOR  ->  TelaVotacao (cargo VEREADOR, 3 dígitos)
     *    System.out.print("VEREADOR (3 digitos, ENTER = branco): ");
     *    Voto vereador = votacao.criarVoto(Cargo.VEREADOR, numero);   //número vazio = branco
     *    System.out.println("Edson Damiao (Partido Esportivo)");      //ou "Voto nulo", "Voto em branco"
     *    System.out.print("Confirma (s/n): ");                        //"n" pede o número de novo
     *
     * 4) VOTO PARA PREFEITO  ->  a mesma TelaVotacao, agora com o cargo PREFEITO (2 dígitos)
     *    System.out.print("PREFEITO (2 digitos, ENTER = branco): ");
     *    Voto prefeito = votacao.criarVoto(Cargo.PREFEITO, numero);
     *
     * 5) FINALIZAR  ->  TelaConscientizacao (depois de 5 segundos volta à TelaBoasVindas)
     *    votacao.finalizarVotacao(eleitor, vereador, prefeito);
     *    System.out.println("Votos gravados. Obrigado por votar.");
     *
     * 6) ENCERRAR  ->  link "Responsável" da TelaBoasVindas, depois a TelaResultados
     *    System.out.print("Titulo (12 digitos) ou fim: ");         //digitar "fim" encerrava
     *    sessao.encerrar();
     *    List<Voto> votos = repositorio.lerVotos(candidatos);
     *    apuracao.apurarPorCandidato(votos, cargo);                  //votos de cada candidato
     *    apuracao.contar(votos, cargo, TipoVoto.BRANCO);             //e também TipoVoto.NULO
     *    System.out.println("RESULTADOS");                           //um bloco por cargo:
     *    System.out.println("007 Edson Damiao: 1");                  //"numero nome: votos"
     *    System.out.println("Brancos: 0");
     *    System.out.println("Nulos: 0");
     */
}
