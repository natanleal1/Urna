package com.urnaeletronica.view;

import com.urnaeletronica.view.components.Contagem;
import com.urnaeletronica.view.components.Tema;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.GridBagLayout;

public class TelaConscientizacao extends JPanel {

    private final Runnable aoTerminar;
    private final Contagem contagem = new Contagem(5);

    public TelaConscientizacao(Runnable aoTerminar) {
        this.aoTerminar = aoTerminar;

        setLayout(new BorderLayout());
        setBackground(Tema.FUNDO);
        add(Tema.barraSuperior("VOTO REGISTRADO"), BorderLayout.NORTH);
        add(montarCentro(), BorderLayout.CENTER);

        contagem.iniciar(() -> {
            if (aoTerminar != null) {
                aoTerminar.run();
            }
        });
    }

    private JPanel montarCentro() {
        JPanel painel = new JPanel(new BorderLayout());
        painel.setOpaque(false);
        painel.setBorder(BorderFactory.createEmptyBorder(30, 50, 20, 50));

        JLabel titulo = Tema.rotulo("Obrigado por votar!", Tema.negrito(52), Tema.TITULO, JLabel.CENTER);
        JLabel texto = Tema.rotulo(
            "<html><center>Seu voto é uma forma de participação cidadã.<br>Escolha com atenção e ajude a construir a cidade.</center></html>",
            Tema.normal(28),
            Tema.TEXTO_2,
            JLabel.CENTER
        );

        JPanel mensagem = new JPanel(new GridBagLayout());
        mensagem.setOpaque(false);
        mensagem.add(titulo);

        JPanel centro = new JPanel(new BorderLayout());
        centro.setOpaque(false);
        centro.add(mensagem, BorderLayout.NORTH);
        centro.add(texto, BorderLayout.CENTER);
        centro.add(contagem, BorderLayout.SOUTH);

        painel.add(centro, BorderLayout.CENTER);
        return painel;
    }
/**
 * Ultima parte -> Classe TelaConscientizacao
 *
 * Atributos textoAgradecimento, textoConscientizacao, temporizador (5 segundos)
 *
 * Objetivo: Tela final de cada eleitor. Agradece por votar e exibe uma mensagem curta de
 * conscientização sobre voto e cidadania (objetivo de extensão do projeto). Depois de 5
 * segundos volta sozinha para a TelaBoasVindas, deixando a urna pronta para o próximo eleitor.
 */
public class TelaConscientizacao {
}
