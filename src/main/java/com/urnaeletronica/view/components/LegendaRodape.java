package com.urnaeletronica.view.components;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;

//Responsabilidade: faixa cinza no pé da tela de votação, explicando as cores das teclas.
//Uso: add(new LegendaRodape(), BorderLayout.SOUTH);

public class LegendaRodape extends JPanel {

    public LegendaRodape() {
        super(new FlowLayout(FlowLayout.CENTER, 40, 16));
        setBackground(Tema.TRILHO);
        setBorder(BorderFactory.createMatteBorder(2, 0, 0, 0, Tema.BORDA));
        setPreferredSize(new Dimension(0, 55));

        add(item(Tema.CONFIRMA, Tema.CONFIRMA, "Verde:", "CONFIRMA este voto."));
        add(item(Tema.CORRIGE, Tema.CORRIGE, "Laranja:", "CORRIGE e recomeça."));
        add(item(Tema.PAINEL, Tema.BORDA_FORTE, "Branco:", "vota em branco."));
    }

    private static JLabel item(Color fundo, Color borda, String cor, String texto) {
        JLabel item = Tema.rotulo("<html><b>" + cor + "</b> " + texto + "</html>", Tema.normal(18), Tema.TEXTO, JLabel.LEFT);
        item.setIconTextGap(10);
        item.setIcon(new Icon() {
            @Override
            public int getIconWidth() {
                return 22;
            }

            @Override
            public int getIconHeight() {
                return 22;
            }

            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                g.setColor(fundo);
                g.fillRect(x, y, 22, 22);
                g.setColor(borda);
                g.drawRect(x, y, 21, 21);
                g.drawRect(x + 1, y + 1, 19, 19);
            }
        });
        return item;
    }
}
