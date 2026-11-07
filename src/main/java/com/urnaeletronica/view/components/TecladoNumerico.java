package com.urnaeletronica.view.components;

import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.BorderFactory;
import javax.swing.InputMap;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.event.ActionEvent;

//Responsabilidade: teclado da urna, com os números 0 a 9 e as teclas BRANCO, CORRIGE e CONFIRMA.
//Uso: new TecladoNumerico(ouvinte). O ouvinte recebe cada toque. CONFIRMA começa habilitada;
//use setConfirmaHabilitado(false) enquanto o número estiver incompleto.
//Também aceita o teclado do computador: números, Enter (confirma) e Backspace (corrige).

public class TecladoNumerico extends JPanel {

    public interface Ouvinte {
        void aoDigitar(char digito);

        void aoBranco();

        void aoCorrigir();

        void aoConfirmar();
    }

    private final JButton confirma = Tema.botao("CONFIRMA", Tema.CONFIRMA, Color.WHITE, 22, Tema.CONFIRMA_DESAB);

    public TecladoNumerico(Ouvinte ouvinte) {
        super(null);//painel de 447 x 558 px, com posições fixas da referência
        setBackground(Tema.PAINEL);
        setBorder(BorderFactory.createLineBorder(Tema.BORDA, 2));
        setPreferredSize(new Dimension(447, 558));

        //{dígito, coluna, linha}: o zero fica no meio da última linha
        int[][] teclas = {{1, 0, 0}, {2, 1, 0}, {3, 2, 0}, {4, 0, 1}, {5, 1, 1}, {6, 2, 1},
            {7, 0, 2}, {8, 1, 2}, {9, 2, 2}, {0, 1, 3}};

        for (int[] t : teclas) {
            char digito = (char) ('0' + t[0]);
            JButton tecla = Tema.botao(String.valueOf(digito), Tema.TECLA, Color.WHITE, 36);
            tecla.addActionListener(e -> ouvinte.aoDigitar(digito));
            Tema.colocar(this, tecla, 26 + t[1] * 136, 25 + t[2] * 96, 124, 84);
        }

        JButton branco = Tema.botao("BRANCO", Tema.PAINEL, Tema.TEXTO, 22);
        branco.setBorder(BorderFactory.createLineBorder(Tema.BORDA_FORTE, 3));
        JButton corrige = Tema.botao("CORRIGE", Tema.CORRIGE, Tema.TEXTO, 22);
        branco.addActionListener(e -> ouvinte.aoBranco());
        corrige.addActionListener(e -> ouvinte.aoCorrigir());
        confirma.addActionListener(e -> ouvinte.aoConfirmar());

        Tema.colocar(this, branco, 26, 437, 113, 96);
        Tema.colocar(this, corrige, 151, 437, 119, 96);
        Tema.colocar(this, confirma, 282, 437, 140, 96);

        //Teclado do computador (vale com o foco em qualquer lugar da janela)
        InputMap mapa = getInputMap(WHEN_IN_FOCUSED_WINDOW);
        for (char digito = '0'; digito <= '9'; digito++) {
            char d = digito;
            mapa.put(KeyStroke.getKeyStroke(d), "digito" + d);
            getActionMap().put("digito" + d, acao(() -> ouvinte.aoDigitar(d)));
        }
        mapa.put(KeyStroke.getKeyStroke("ENTER"), "confirma");
        getActionMap().put("confirma", acao(() -> {
            if (confirma.isEnabled()) {
                ouvinte.aoConfirmar();
            }
        }));
        mapa.put(KeyStroke.getKeyStroke("BACK_SPACE"), "corrige");
        getActionMap().put("corrige", acao(ouvinte::aoCorrigir));
    }

    public void setConfirmaHabilitado(boolean habilitado) {
        confirma.setEnabled(habilitado);
    }

    private static Action acao(Runnable codigo) {
        return new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                codigo.run();
            }
        };
    }
}
