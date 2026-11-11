package com.urnaeletronica.view;

import com.urnaeletronica.DadosTeste;
import com.urnaeletronica.model.Eleitor;
import com.urnaeletronica.model.SessaoEleitoral;
import com.urnaeletronica.model.Voto;
import com.urnaeletronica.service.VotacaoService;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

//Responsabilidade: janela única do programa. Troca de tela conforme o fluxo (docs/FLUXO.md):
//TelaBoasVindas -> TelaVotacao (vereador e prefeito) -> TelaConscientizacao (5 s) -> volta à TelaBoasVindas.
//Ao encerrar a votação (link "Responsável") mostra a TelaResultados.

public class JanelaPrincipal extends JFrame implements TelaBoasVindas.Ouvinte {

    private final SessaoEleitoral sessao = new SessaoEleitoral(DadosTeste.candidatos());
    private final TelaBoasVindas telaBoasVindas;
    private boolean gravando = false;//evita gravar duas vezes se o CONFIRMA for clicado em sequência

    public JanelaPrincipal() {
        super("Urna Eletrônica de Conscientização");

        sessao.abrir();
        telaBoasVindas = new TelaBoasVindas(sessao, this);

        setContentPane(telaBoasVindas);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1280, 720);
        setLocationRelativeTo(null);
        setExtendedState(MAXIMIZED_BOTH);
    }

    @Override
    public void aoIniciarVotacao(Eleitor eleitor, VotacaoService votacao) {
        gravando = false;
        mostrar(new TelaVotacao(eleitor, votacao,
            (vereador, prefeito) -> finalizar(eleitor, votacao, vereador, prefeito)));
    }

    @Override
    public void aoEncerrarVotacao() {
        mostrar(new TelaResultados(sessao));
    }

    //Grava os dois votos fora da tela (no modo Online vai ao Firebase) e abre o agradecimento
    private void finalizar(Eleitor eleitor, VotacaoService votacao, Voto vereador, Voto prefeito) {
        if (gravando) {
            return;
        }

        gravando = true;

        new Thread(() -> {
            try {
                votacao.finalizarVotacao(eleitor, vereador, prefeito);
                SwingUtilities.invokeLater(() -> mostrar(new TelaConscientizacao(this::voltarAoInicio)));
            } catch (RuntimeException e) {
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(this, "Não foi possível registrar o voto: " + e.getMessage(),
                        "Erro", JOptionPane.ERROR_MESSAGE);
                    voltarAoInicio();
                });
            }
        }).start();
    }

    private void voltarAoInicio() {
        telaBoasVindas.atualizar();
        mostrar(telaBoasVindas);
    }

    private void mostrar(JPanel tela) {
        setContentPane(tela);
        revalidate();
        repaint();
    }
}
