package com.urnaeletronica.view.components;

import com.urnaeletronica.model.Candidato;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

//Responsabilidade: área do candidato na tela de votação. Tem três estados:
//  mostrarAjuda()                         -> "Digite o número do candidato com o teclado."
//  mostrarCandidato(candidato)            -> foto, nome, partido e número
//  mostrarAviso("VOTO NULO", detalhe, cor) -> caixa grande de aviso (voto nulo ou em branco)
//Ainda não há foto de candidato: aparece a silhueta.

public class PainelCandidato extends JPanel {

    private static final String AJUDA = "ajuda";
    private static final String CANDIDATO = "candidato";
    private static final String AVISO = "aviso";

    private final CardLayout cartas = new CardLayout();
    private final JLabel nome = Tema.rotulo("", Tema.negrito(40), Tema.TEXTO, JLabel.LEFT);
    private final JLabel partido = Tema.rotulo("", Tema.semi(28), Tema.TEXTO, JLabel.LEFT);
    private final JLabel numero = Tema.rotulo("", Tema.negrito(36), Tema.TITULO, JLabel.LEFT);
    private final JLabel avisoTitulo = Tema.rotulo("", Tema.negrito(72), Tema.ERRO, JLabel.CENTER);
    private final JLabel avisoDetalhe = Tema.rotulo("", Tema.normal(22), Tema.TEXTO, JLabel.CENTER);
    private final JPanel aviso = new JPanel(null);

    public PainelCandidato() {
        setLayout(cartas);
        setOpaque(false);
        setPreferredSize(new Dimension(708, 264));

        add(montarAjuda(), AJUDA);
        add(montarCandidato(), CANDIDATO);
        add(montarAviso(), AVISO);
        mostrarAjuda();
    }

    public void mostrarAjuda() {
        cartas.show(this, AJUDA);
    }

    public void mostrarCandidato(Candidato candidato) {
        nome.setText(candidato.getNome());
        partido.setText(candidato.getPartido());
        numero.setText(candidato.getCargo().formatarNumero(candidato.getNumero()));
        cartas.show(this, CANDIDATO);
    }

    //A cor vale para o título e para a borda (ex.: Tema.ERRO para voto nulo)
    public void mostrarAviso(String titulo, String detalhe, Color cor) {
        avisoTitulo.setText(titulo);
        avisoTitulo.setForeground(cor);
        avisoDetalhe.setText("<html><center>" + detalhe + "</center></html>");
        aviso.setBorder(BorderFactory.createLineBorder(cor, 3));
        cartas.show(this, AVISO);
    }

    // ---------- montagem ----------

    private JPanel montarAjuda() {
        JPanel painel = transparente();
        Tema.colocar(painel, new Foto(false), 0, 21, 168, 222);
        Tema.colocar(painel, Tema.rotulo("<html>Digite o número do candidato com o teclado.</html>",
            Tema.normal(28), Tema.TEXTO_2, JLabel.LEFT), 200, 0, 470, 264);
        return painel;
    }

    private JPanel montarCandidato() {
        JPanel painel = transparente();
        Tema.colocar(painel, new Foto(true), 0, 21, 168, 222);
        Tema.colocar(painel, Tema.rotulo("Nome", Tema.normal(18), Tema.TEXTO_2, JLabel.LEFT), 200, 22, 500, 22);
        Tema.colocar(painel, nome, 200, 46, 500, 48);
        Tema.colocar(painel, Tema.rotulo("Partido", Tema.normal(18), Tema.TEXTO_2, JLabel.LEFT), 200, 104, 500, 22);
        Tema.colocar(painel, partido, 200, 126, 500, 38);
        Tema.colocar(painel, Tema.rotulo("Número", Tema.normal(18), Tema.TEXTO_2, JLabel.LEFT), 200, 174, 500, 22);
        Tema.colocar(painel, numero, 200, 198, 500, 46);
        return painel;
    }

    private JPanel montarAviso() {
        aviso.setBackground(Tema.PAINEL);
        avisoDetalhe.setVerticalAlignment(JLabel.TOP);
        Tema.colocar(aviso, avisoTitulo, 0, 53, 708, 100);
        Tema.colocar(aviso, avisoDetalhe, 40, 150, 628, 70);
        return aviso;
    }

    private static JPanel transparente() {
        JPanel painel = new JPanel(null);
        painel.setOpaque(false);
        return painel;
    }

    //Retângulo com a silhueta de uma pessoa. Sem candidato fica claro e tracejado
    private static class Foto extends JComponent {

        private final boolean candidato;

        Foto(boolean candidato) {
            this.candidato = candidato;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(candidato ? Tema.TRILHO : Tema.CAIXA_NUMERO);
            g2.fillRect(0, 0, getWidth(), getHeight());

            g2.setColor(candidato ? new Color(0x9CA3AB) : new Color(0xD5D8DD));
            g2.fillOval(47, 49, 72, 72);//cabeça
            g2.fillArc(21, 135, 124, 170, 0, 180);//ombros
            g2.setClip(null);

            g2.setColor(Tema.BORDA);
            g2.setStroke(candidato
                ? new BasicStroke(2)
                : new BasicStroke(2, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10, new float[]{5, 4}, 0));
            g2.drawRect(1, 1, getWidth() - 2, getHeight() - 2);
            g2.dispose();
        }
    }
}
