package com.urnaeletronica.view.components;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.event.ActionListener;
import java.util.function.Function;

//Responsabilidade: diálogo "Encerrar votação", que pede a senha do responsável.

public final class DialogoSenha {

    private DialogoSenha() {
    }

    /*Abre o diálogo e espera. O validador recebe a senha digitada e devolve null se estiver certa,
    ou a mensagem de erro. Devolve true se a senha foi aceita.*/
    public static boolean pedir(Component pai, Function<String, String> validador) {
        JDialog dialogo = new JDialog(SwingUtilities.getWindowAncestor(pai), Dialog.ModalityType.APPLICATION_MODAL);
        boolean[] aceita = {false};

        JPasswordField senha = new JPasswordField();
        Tema.campo(senha, Tema.negrito(28));
        senha.setEchoChar('●');

        JLabel erro = Tema.rotulo("", Tema.negrito(18), Tema.ERRO, JLabel.LEFT);
        JButton cancelar = Tema.botao("CANCELAR", Tema.PAINEL, Tema.TEXTO, 22);
        cancelar.setBorder(BorderFactory.createLineBorder(Tema.BORDA_FORTE, 3));
        JButton encerrar = Tema.botao("ENCERRAR VOTAÇÃO", Tema.ERRO, Color.WHITE, 22);

        JPanel painel = new JPanel(null);
        painel.setBackground(Tema.PAINEL);
        painel.setBorder(BorderFactory.createLineBorder(Tema.BORDA_FORTE, 2));
        painel.setPreferredSize(new Dimension(558, 390));

        Tema.colocar(painel, Tema.rotulo("Encerrar votação", Tema.negrito(32), Tema.TITULO, JLabel.LEFT), 33, 38, 492, 42);
        Tema.colocar(painel, Tema.rotulo("<html>Somente o responsável. Digite a senha para encerrar e ver os resultados.</html>",
            Tema.normal(22), Tema.TEXTO_2, JLabel.LEFT), 33, 82, 492, 66);
        Tema.colocar(painel, Tema.rotulo("Senha", Tema.negrito(22), Tema.TEXTO, JLabel.LEFT), 33, 162, 492, 28);
        Tema.colocar(painel, senha, 33, 198, 492, 62);
        Tema.colocar(painel, erro, 33, 262, 492, 24);
        Tema.colocar(painel, cancelar, 33, 285, 180, 72);
        Tema.colocar(painel, encerrar, 229, 285, 296, 72);

        ActionListener confirmar = e -> {
            String mensagem = validador.apply(new String(senha.getPassword()));

            if (mensagem == null) {
                aceita[0] = true;
                dialogo.dispose();
            } else {
                erro.setText(mensagem);
                Tema.erro(senha, true);
                senha.setText("");
            }
        };
        encerrar.addActionListener(confirmar);
        senha.addActionListener(confirmar);
        cancelar.addActionListener(e -> dialogo.dispose());
        dialogo.getRootPane().registerKeyboardAction(e -> dialogo.dispose(),
            KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);

        dialogo.setUndecorated(true);
        dialogo.setContentPane(painel);
        dialogo.pack();
        dialogo.setLocationRelativeTo(pai);
        dialogo.setVisible(true);//espera o diálogo fechar

        return aceita[0];
    }
}
