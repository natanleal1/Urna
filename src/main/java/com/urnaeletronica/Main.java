package com.urnaeletronica;

import com.urnaeletronica.view.JanelaPrincipal;

import javax.swing.SwingUtilities;

//Responsabilidade: ponto de entrada. Abre a janela (Swing); com o argumento --cli roda a urna no terminal.

public class Main {

    public static void main(String[] args) {
        if (args.length > 0 && args[0].equals("--cli")) {
            Cli.executar();
            return;
        }

        SwingUtilities.invokeLater(() -> new JanelaPrincipal().setVisible(true));
    }
}
