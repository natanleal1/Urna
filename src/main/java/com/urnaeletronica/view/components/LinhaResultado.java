package com.urnaeletronica.view.components;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.util.Locale;

//Responsabilidade: uma linha de candidato na tela de resultados (número, nome, partido, barra e votos).
//Uso: new LinhaResultado("007", "Edson Damião", "Partido Esportivo", 18, 45.0, "MAIS VOTADO")
//O selo é opcional: "MAIS VOTADO" ou "EMPATE" deixa a linha em destaque. Sem selo, passe null.
//O percentual vai de 0 a 100 e é calculado por quem usa o componente (sobre o total de votos do cargo).

public class LinhaResultado extends JPanel {

    public LinhaResultado(String numero, String nome, String partido, int votos, double percentual, String selo) {
        super(null);//painel de 552 x 98 px
        boolean destaque = selo != null;

        setBackground(destaque ? Tema.CAMPO_FOCO : Tema.PAINEL);
        setBorder(BorderFactory.createLineBorder(destaque ? Tema.TITULO : Tema.BORDA, 2));
        setPreferredSize(new Dimension(552, 98));
        setMaximumSize(getPreferredSize());

        Tema.colocar(this, Tema.rotulo(numero, Tema.negrito(24), Tema.TITULO, JLabel.LEFT), 14, 8, 66, 34);
        Tema.colocar(this, Tema.rotulo(nome, Tema.negrito(20), Tema.TEXTO, JLabel.LEFT), 82, 10, 330, 28);
        Tema.colocar(this, Tema.rotulo(partido, Tema.normal(17), Tema.TEXTO_2, JLabel.LEFT), 82, 36, 330, 24);
        Tema.colocar(this, new Barra(percentual, destaque), 14, 66, 362, 20);

        String texto = votos + (votos == 1 ? " voto" : " votos")
            + " · " + String.format(Locale.forLanguageTag("pt-BR"), "%.1f", percentual) + "%";
        Tema.colocar(this, Tema.rotulo(texto, Tema.negrito(16), Tema.TEXTO, JLabel.RIGHT), 380, 62, 158, 28);

        if (destaque) {
            JLabel etiqueta = Tema.rotulo(selo, Tema.negrito(14), Color.WHITE, JLabel.CENTER);
            etiqueta.setOpaque(true);
            etiqueta.setBackground(Tema.TITULO);
            etiqueta.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
            //Folga extra: o texto desenhado na tela pode ser um pouco mais largo que o medido (senão vira "...")
            int largura = etiqueta.getPreferredSize().width + 8;
            Tema.colocar(this, etiqueta, 538 - largura, 14, largura, 24);
        }
    }

    //Faixa cinza com a parte preenchida proporcional ao percentual
    private static class Barra extends JComponent {

        private final double percentual;
        private final boolean destaque;

        Barra(double percentual, boolean destaque) {
            this.percentual = percentual;
            this.destaque = destaque;
        }

        @Override
        protected void paintComponent(Graphics g) {
            g.setColor(Tema.TRILHO);
            g.fillRect(0, 0, getWidth(), getHeight());
            g.setColor(destaque ? Tema.TITULO : Tema.BARRA_DEMAIS);
            g.fillRect(0, 0, (int) (getWidth() * percentual / 100), getHeight());
        }
    }
}
