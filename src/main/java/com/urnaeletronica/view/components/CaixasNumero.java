package com.urnaeletronica.view.components;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

//Responsabilidade: caixas onde aparecem os dígitos do número do candidato (3 para vereador, 2 para prefeito).
//Uso: caixas.setDigitos("28");  caixas.setErro(true) quando o número não tem candidato.
//A próxima caixa a preencher fica destacada em azul.

public class CaixasNumero extends JPanel {

    private final List<JLabel> caixas = new ArrayList<>();
    private String digitos = "";
    private boolean erro;

    public CaixasNumero(int quantidade) {
        setOpaque(false);
        setQuantidade(quantidade);
    }

    //Troca a quantidade de caixas (ex.: ao passar de vereador para prefeito) e limpa os dígitos
    public void setQuantidade(int quantidade) {
        removeAll();
        caixas.clear();
        setLayout(new GridLayout(1, quantidade, 12, 0));
        setPreferredSize(new Dimension(quantidade * 80 + (quantidade - 1) * 12, 96));

        for (int i = 0; i < quantidade; i++) {
            JLabel caixa = Tema.rotulo("", Tema.negrito(56), Tema.TEXTO, JLabel.CENTER);
            caixa.setOpaque(true);
            caixas.add(caixa);
            add(caixa);
        }

        digitos = "";
        erro = false;
        atualizar();
    }

    public void setDigitos(String digitos) {
        this.digitos = digitos;
        atualizar();
    }

    public void setErro(boolean erro) {
        this.erro = erro;
        atualizar();
    }

    private void atualizar() {
        for (int i = 0; i < caixas.size(); i++) {
            JLabel caixa = caixas.get(i);
            boolean preenchida = i < digitos.length();
            boolean atual = i == digitos.length();//próxima a ser preenchida

            Color borda = erro ? Tema.ERRO
                : preenchida ? Tema.BORDA_FORTE
                : atual ? Tema.TITULO
                : Tema.BORDA_BLOQUEADA;

            caixa.setText(preenchida ? String.valueOf(digitos.charAt(i)) : "");
            caixa.setBackground(atual && !erro ? Tema.CAMPO_FOCO : Tema.PAINEL);
            caixa.setBorder(BorderFactory.createLineBorder(borda, 3));
        }

        revalidate();
        repaint();
    }
}
