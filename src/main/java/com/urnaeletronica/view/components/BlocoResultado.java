package com.urnaeletronica.view.components;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.List;

//Responsabilidade: cartão de resultados de um cargo: título, linhas dos candidatos, aviso de empate
//(opcional) e as caixas de Brancos, Nulos e Total de votos.
//Uso: new BlocoResultado("VEREADOR", linhas, null, 2, 2, 40)
//     avisoEmpate: texto como "Empate entre A e B", ou null quando não há empate.

public class BlocoResultado extends JPanel {

    public BlocoResultado(String cargo, List<LinhaResultado> linhas, String avisoEmpate,
                          int brancos, int nulos, int total) {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Tema.PAINEL);
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Tema.BORDA, 2),
            BorderFactory.createEmptyBorder(22, 24, 23, 24)
        ));

        add(esquerda(Tema.rotulo(cargo, Tema.negrito(28), Tema.TITULO, JLabel.LEFT)));
        add(Box.createVerticalStrut(10));

        for (LinhaResultado linha : linhas) {
            add(esquerda(linha));
            add(Box.createVerticalStrut(8));
        }

        if (avisoEmpate != null) {
            JLabel aviso = Tema.rotulo(avisoEmpate, Tema.negrito(18), Tema.TITULO, JLabel.CENTER);
            aviso.setOpaque(true);
            aviso.setBackground(Tema.FUNDO_AVISO);
            aviso.setBorder(BorderFactory.createLineBorder(Tema.TITULO, 2));
            aviso.setPreferredSize(new Dimension(552, 48));
            aviso.setMaximumSize(aviso.getPreferredSize());
            add(esquerda(aviso));
            add(Box.createVerticalStrut(8));
        }

        JPanel divisor = new JPanel();
        divisor.setBackground(Tema.BORDA);
        divisor.setPreferredSize(new Dimension(552, 2));
        divisor.setMaximumSize(divisor.getPreferredSize());
        add(Box.createVerticalStrut(9));
        add(esquerda(divisor));
        add(Box.createVerticalStrut(15));

        JPanel totais = new JPanel(new GridLayout(1, 3, 12, 0));
        totais.setOpaque(false);
        totais.setPreferredSize(new Dimension(552, 74));
        totais.setMaximumSize(totais.getPreferredSize());
        totais.add(caixa("Brancos", brancos));
        totais.add(caixa("Nulos", nulos));
        totais.add(caixa("Total de votos", total));
        add(esquerda(totais));
    }

    private static JPanel caixa(String rotulo, int valor) {
        JPanel caixa = new JPanel();
        caixa.setLayout(new BoxLayout(caixa, BoxLayout.Y_AXIS));
        caixa.setBackground(Tema.CAIXA_NUMERO);
        caixa.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        caixa.add(esquerda(Tema.rotulo(rotulo, Tema.normal(17), Tema.TEXTO_2, JLabel.LEFT)));
        caixa.add(esquerda(Tema.rotulo(String.valueOf(valor), Tema.negrito(28), Tema.TEXTO, JLabel.LEFT)));
        return caixa;
    }

    //O BoxLayout só alinha os itens à esquerda se todos tiverem o mesmo alinhamento
    private static <T extends JComponent> T esquerda(T componente) {
        componente.setAlignmentX(LEFT_ALIGNMENT);
        return componente;
    }
}
