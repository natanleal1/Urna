package com.urnaeletronica.view;

import com.urnaeletronica.DadosTeste;
import com.urnaeletronica.model.Eleitor;
import com.urnaeletronica.model.SessaoEleitoral;
import com.urnaeletronica.service.VotacaoService;

import javax.swing.JFrame;
import javax.swing.JOptionPane;

//Responsabilidade: janela única do programa. Hoje mostra a TelaBoasVindas; as demais telas entram aqui.

public class JanelaPrincipal extends JFrame implements TelaBoasVindas.Ouvinte {

    private final SessaoEleitoral sessao = new SessaoEleitoral(DadosTeste.candidatos());
    private final TelaBoasVindas telaBoasVindas;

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
        //A TelaVotacao ainda não existe: por enquanto só confirma que o título foi aceito
        JOptionPane.showMessageDialog(this, "Título aceito. A tela de votação ainda será criada.");
        telaBoasVindas.atualizar();
    }

    @Override
    public void aoEncerrarVotacao() {
        //A TelaResultados ainda não existe
        JOptionPane.showMessageDialog(this, "Votação encerrada. A tela de resultados ainda será criada.");
    }
}
