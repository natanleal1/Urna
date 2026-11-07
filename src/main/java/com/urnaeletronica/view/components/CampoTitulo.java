package com.urnaeletronica.view.components;

import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

//Responsabilidade: campo do título eleitoral. Aceita só números (até 12) e mostra em grupos: 0000 0000 0000.

public class CampoTitulo extends JTextField {

    private static final String EXEMPLO = "0000 0000 0000";

    public CampoTitulo() {
        Tema.campo(this, Tema.semi(48));
        setHorizontalAlignment(CENTER);

        ((AbstractDocument) getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override
            public void insertString(FilterBypass fb, int pos, String texto, AttributeSet a) throws BadLocationException {
                replace(fb, pos, 0, texto, a);
            }

            @Override
            public void remove(FilterBypass fb, int pos, int tamanho) throws BadLocationException {
                replace(fb, pos, tamanho, "", null);
            }

            //Mantém só os dígitos (máximo 12) e reagrupa de 4 em 4
            @Override
            public void replace(FilterBypass fb, int pos, int tamanho, String texto, AttributeSet a)
                throws BadLocationException {
                String atual = fb.getDocument().getText(0, fb.getDocument().getLength());
                String digitos = (atual.substring(0, pos) + (texto == null ? "" : texto) + atual.substring(pos + tamanho))
                    .replaceAll("\\D", "");

                if (digitos.length() > 12) {
                    digitos = digitos.substring(0, 12);
                }

                super.replace(fb, 0, atual.length(), digitos.replaceAll("(\\d{4})(?=\\d)", "$1 "), a);
            }
        });

        //O texto é reescrito inteiro a cada tecla, então o cursor volta para o fim
        Tema.observar(this, () -> SwingUtilities.invokeLater(() -> setCaretPosition(getDocument().getLength())));
    }

    //Só os números digitados, sem os espaços
    public String getTitulo() {
        return getText().replaceAll("\\D", "");
    }

    public void limpar() {
        setText("");
    }

    //Mostra o exemplo em cinza enquanto o campo está vazio
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (getText().isEmpty()) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setFont(getFont());
            g2.setColor(Tema.PLACEHOLDER);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(EXEMPLO, (getWidth() - fm.stringWidth(EXEMPLO)) / 2, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }
}
