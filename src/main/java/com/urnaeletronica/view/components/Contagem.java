package com.urnaeletronica.view.components;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.Dimension;
import java.awt.Graphics;

//Responsabilidade: contagem regressiva da tela final: um número grande e uma barra que vai esvaziando.
//Uso: Contagem contagem = new Contagem(5);  contagem.iniciar(() -> voltarParaOInicio());
//Chame parar() se a tela for fechada antes do fim.

public class Contagem extends JPanel {

    private final int segundos;
    private final JLabel numero = Tema.rotulo("", Tema.negrito(112), Tema.TITULO, JLabel.CENTER);
    private final Barra barra = new Barra();
    private Timer relogio;

    public Contagem(int segundos) {
        super(null);//painel de 640 x 219 px
        this.segundos = segundos;
        setOpaque(false);
        setPreferredSize(new Dimension(640, 219));

        numero.setOpaque(true);
        numero.setBackground(Tema.PAINEL);
        numero.setBorder(BorderFactory.createLineBorder(Tema.TITULO, 3));
        add(numero);
        add(barra);

        mostrar(segundos, 1.0);
    }

    //O número e a barra ficam centralizados, qualquer que seja a largura dada ao componente
    @Override
    public void doLayout() {
        numero.setBounds((getWidth() - 160) / 2, 0, 160, 160);
        barra.setBounds((getWidth() - 640) / 2, 191, 640, 28);
    }

    //Começa a contar e chama aoTerminar quando chegar a zero
    public void iniciar(Runnable aoTerminar) {
        parar();
        long inicio = System.nanoTime();

        relogio = new Timer(50, e -> {
            double restante = segundos - (System.nanoTime() - inicio) / 1e9;

            if (restante <= 0) {
                parar();
                aoTerminar.run();
                return;
            }

            mostrar((int) Math.ceil(restante), restante / segundos);
        });
        relogio.start();
    }

    public void parar() {
        if (relogio != null) {
            relogio.stop();
        }
    }

    private void mostrar(int valor, double fracao) {
        numero.setText(String.valueOf(valor));
        barra.fracao = fracao;
        barra.repaint();
    }

    //Barra que esvazia da direita para a esquerda
    private static class Barra extends JComponent {

        double fracao = 1.0;

        @Override
        protected void paintComponent(Graphics g) {
            g.setColor(Tema.TRILHO);
            g.fillRect(0, 0, getWidth(), getHeight());
            g.setColor(Tema.TITULO);
            g.fillRect(0, 0, (int) (getWidth() * fracao), getHeight());
            g.setColor(Tema.BORDA_FORTE);
            g.drawRect(0, 0, getWidth() - 1, getHeight() - 1);
        }
    }
}
