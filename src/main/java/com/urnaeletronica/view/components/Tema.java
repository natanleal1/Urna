package com.urnaeletronica.view.components;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.JTextComponent;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

//Responsabilidade: cores, fontes e componentes no padrão visual de docs/reference/DESIGN-UI.png.
//Visual chapado, sem gradiente nem sombra. Os cantos são retos (o design permite raio de até 8 px).

public final class Tema {

    private Tema() {
    }

    //Cores principais
    public static final Color FUNDO = new Color(0xEEF0F2);
    public static final Color PAINEL = new Color(0xFFFFFF);
    public static final Color TEXTO = new Color(0x1A1A1A);
    public static final Color TEXTO_2 = new Color(0x4A4F55);
    public static final Color BORDA = new Color(0xC9CED4);
    public static final Color BORDA_FORTE = new Color(0x3A3F45);
    public static final Color TITULO = new Color(0x1F3A5F);
    public static final Color CONFIRMA = new Color(0x2E8B3D);
    public static final Color CORRIGE = new Color(0xF28C28);
    public static final Color ERRO = new Color(0xC0392B);
    public static final Color TECLA = new Color(0x2B2F36);
    public static final Color PLACEHOLDER = new Color(0x6B7280);

    //Cores de apoio
    public static final Color FUNDO_ERRO = new Color(0xFBECEA);
    public static final Color FUNDO_AVISO = new Color(0xE8EEF6);
    public static final Color CAMPO_FOCO = new Color(0xF4F8FC);
    public static final Color TRILHO = new Color(0xE4E7EA);
    public static final Color BARRA_DEMAIS = new Color(0x6F86A6);
    public static final Color BORDA_BLOQUEADA = new Color(0xB5BAC0);
    public static final Color BOTAO_DESAB_FUNDO = new Color(0xCDD3DB);
    public static final Color BOTAO_DESAB_TEXTO = new Color(0x5A6068);
    public static final Color LINK = new Color(0x5A6068);
    public static final Color SELO_TEXTO = new Color(0xDCE5F0);
    public static final Color SELO_BORDA = new Color(0x8FA3BF);
    public static final Color CONFIRMA_DESAB = new Color(0xC8D3CA);
    public static final Color CAIXA_NUMERO = new Color(0xF2F3F5);

    static {
        UIManager.put("Button.disabledText", BOTAO_DESAB_TEXTO);
    }

    //Fontes: Segoe UI, ou Arial quando não houver
    private static final Set<String> FAMILIAS = new HashSet<>(
        Arrays.asList(GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames())
    );
    private static final String FAMILIA = FAMILIAS.contains("Segoe UI") ? "Segoe UI" : "Arial";

    public static Font normal(int tamanho) {
        return new Font(FAMILIA, Font.PLAIN, tamanho);
    }

    public static Font negrito(int tamanho) {
        return new Font(FAMILIA, Font.BOLD, tamanho);
    }

    //Seminegrito. Sem a família Semibold, usa negrito
    public static Font semi(int tamanho) {
        return FAMILIAS.contains("Segoe UI Semibold")
            ? new Font("Segoe UI Semibold", Font.PLAIN, tamanho)
            : negrito(tamanho);
    }

    // ---------- componentes ----------

    public static JLabel rotulo(String texto, Font fonte, Color cor, int alinhamento) {
        JLabel rotulo = new JLabel(texto, alinhamento);
        rotulo.setFont(fonte);
        rotulo.setForeground(cor);
        return rotulo;
    }

    //Botão de cor chapada. Desabilitado, fica cinza
    public static JButton botao(String texto, Color fundo, Color letra, int tamanho) {
        return botao(texto, fundo, letra, tamanho, BOTAO_DESAB_FUNDO);
    }

    public static JButton botao(String texto, Color fundo, Color letra, int tamanho, Color fundoDesabilitado) {
        JButton botao = new JButton(texto) {
            @Override
            public Color getBackground() {
                return isEnabled() ? fundo : fundoDesabilitado;
            }
        };
        botao.setFont(negrito(tamanho));
        botao.setForeground(letra);
        botao.setBorder(null);
        botao.setContentAreaFilled(false);
        botao.setOpaque(true);//depois do passo anterior: ele desliga o opaque, e sem opaque o fundo não é pintado
        botao.setFocusPainted(false);
        botao.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return botao;
    }

    //Borda de 3 px que muda com o foco, o erro e o bloqueio do campo
    public static void campo(JTextField campo, Font fonte) {
        campo.setFont(fonte);
        campo.setForeground(TEXTO);
        campo.setCaretColor(TEXTO);
        campo.setDisabledTextColor(PLACEHOLDER);
        campo.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                pintarCampo(campo);
            }

            @Override
            public void focusLost(FocusEvent e) {
                pintarCampo(campo);
            }
        });
        campo.addPropertyChangeListener("enabled", e -> pintarCampo(campo));
        pintarCampo(campo);
    }

    public static void erro(JTextField campo, boolean erro) {
        campo.putClientProperty("erro", erro);
        pintarCampo(campo);
    }

    private static void pintarCampo(JTextField campo) {
        boolean erro = Boolean.TRUE.equals(campo.getClientProperty("erro"));
        boolean foco = campo.hasFocus() && !erro;

        Color borda = !campo.isEnabled() ? BORDA_BLOQUEADA : erro ? ERRO : foco ? TITULO : BORDA_FORTE;
        campo.setBackground(!campo.isEnabled() ? TRILHO : foco ? CAMPO_FOCO : PAINEL);
        campo.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(borda, 3),
            BorderFactory.createEmptyBorder(0, 16, 0, 16)
        ));
    }

    //Barra azul do topo só com o selo "Simulação educativa" (tela inicial)
    public static JPanel barraSuperior() {
        return barraSuperior(null);
    }

    //Barra azul do topo com o título à esquerda (telas de votação e de resultados) e o selo à direita
    public static JPanel barraSuperior(String titulo) {
        JLabel selo = rotulo("Simulação educativa", semi(14), SELO_TEXTO, JLabel.CENTER);
        selo.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(SELO_BORDA, 1),
            BorderFactory.createEmptyBorder(4, 12, 4, 12)
        ));

        JPanel direita = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 13));
        direita.setOpaque(false);
        direita.add(selo);

        JPanel barra = new JPanel(new BorderLayout());
        barra.setBackground(TITULO);
        barra.setPreferredSize(new Dimension(0, 56));
        barra.setBorder(BorderFactory.createEmptyBorder(0, 24, 0, 24));
        barra.add(direita, BorderLayout.EAST);

        if (titulo != null) {
            barra.add(rotulo(titulo, negrito(20), Color.WHITE, JLabel.LEFT), BorderLayout.WEST);
        }

        return barra;
    }

    //Painel branco com borda de 2 px, usado como cartão nas telas
    public static JPanel cartao(LayoutManager layout) {
        JPanel cartao = new JPanel(layout);
        cartao.setBackground(PAINEL);
        cartao.setBorder(BorderFactory.createLineBorder(BORDA, 2));
        return cartao;
    }

    //Círculo com uma letra: "!" para erro e "i" para informação
    public static Icon icone(String letra, Color cor) {
        return new Icon() {
            @Override
            public int getIconWidth() {
                return 28;
            }

            @Override
            public int getIconHeight() {
                return 28;
            }

            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setColor(cor);
                g2.fillOval(x, y, 28, 28);
                g2.setColor(Color.WHITE);
                g2.setFont(negrito(20));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(letra, x + (28 - fm.stringWidth(letra)) / 2, y + (28 - fm.getHeight()) / 2 + fm.getAscent());
                g2.dispose();
            }
        };
    }

    // ---------- apoio ----------

    //Posiciona um componente em um painel de layout nulo (posições fixas da referência)
    public static <T extends Component> T colocar(Container painel, T componente, int x, int y, int largura, int altura) {
        componente.setBounds(x, y, largura, altura);
        painel.add(componente);
        return componente;
    }

    //Executa a ação sempre que o texto do campo mudar
    public static void observar(JTextComponent campo, Runnable acao) {
        campo.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                acao.run();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                acao.run();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                acao.run();
            }
        });
    }
}
