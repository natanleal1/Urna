package com.urnaeletronica.view;

import com.urnaeletronica.model.Eleitor;
import com.urnaeletronica.model.SessaoEleitoral;
import com.urnaeletronica.repository.RepositorioLocal;
import com.urnaeletronica.repository.RepositorioVotos;
import com.urnaeletronica.service.FirebaseService;
import com.urnaeletronica.service.VotacaoService;
import com.urnaeletronica.view.components.CampoTitulo;
import com.urnaeletronica.view.components.DialogoSenha;
import com.urnaeletronica.view.components.Tema;
import io.github.cdimascio.dotenv.Dotenv;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.awt.event.HierarchyEvent;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

/**
 * Classe TelaBoasVindas
 *
 * Atributos campoTitulo, botaoIniciar, mensagem, offline, online, repositorio, sessao
 *
 * Objetivo: Tela inicial de cada eleitor (docs/reference/1-inicial). Capta o título eleitoral,
 * valida o formato e se o título ainda pode votar (VotacaoService.identificarEleitor) e avisa o
 * Ouvinte para abrir a votação. No canto inferior esquerdo escolhe-se o modo Offline (memória) ou
 * Online (Firebase). No canto inferior direito, o link "Responsável" pede a senha para encerrar.
 */
public class TelaBoasVindas extends JPanel {

    //Quem usa a tela decide o que fazer depois (abrir a votação, mostrar os resultados)
    public interface Ouvinte {
        void aoIniciarVotacao(Eleitor eleitor, VotacaoService votacao);

        void aoEncerrarVotacao();
    }

    private final SessaoEleitoral sessao;
    private final Ouvinte ouvinte;
    private final String senhaResponsavel = Dotenv.configure().ignoreIfMissing().load().get("SENHA_RESPONSAVEL");

    private RepositorioVotos repositorio = new RepositorioLocal();//o modo padrão é Offline
    private boolean modoOnline = false;

    private final CampoTitulo campoTitulo = new CampoTitulo();
    private final JButton botaoIniciar = Tema.botao("INICIAR VOTAÇÃO", Tema.TITULO, Color.WHITE, 28);
    private final JLabel mensagem = new JLabel("", JLabel.CENTER);
    private final JRadioButton offline = new JRadioButton("Offline", true);
    private final JRadioButton online = new JRadioButton("Online");
    private final JLabel status = Tema.rotulo("Votos só na memória", Tema.normal(14), Tema.TEXTO_2, JLabel.LEFT);

    public TelaBoasVindas(SessaoEleitoral sessao, Ouvinte ouvinte) {
        this.sessao = sessao;
        this.ouvinte = ouvinte;

        setLayout(new BorderLayout());
        setBackground(Tema.FUNDO);
        add(Tema.barraSuperior(), BorderLayout.NORTH);
        add(montarCentro(), BorderLayout.CENTER);
        add(montarRodape(), BorderLayout.SOUTH);

        campoTitulo.addActionListener(e -> iniciar());//Enter
        botaoIniciar.addActionListener(e -> iniciar());
        Tema.observar(campoTitulo, this::limparErro);

        //Ao aparecer na janela, o cursor já fica no campo (antes disso o foco não pode ser pedido)
        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && isShowing()) {
                campoTitulo.requestFocusInWindow();
            }
        });

        atualizar();
    }

    //Volta a tela ao estado inicial (usar ao retornar de outra tela)
    public void atualizar() {
        campoTitulo.limpar();
        limparErro();
        ocupado(false);
        modoHabilitado(sessao.getVotos().isEmpty() && sessao.isAberta());//com votos o modo não pode mudar

        if (!sessao.isAberta()) {
            exibir("A votação foi encerrada.", Tema.TITULO, Tema.FUNDO_AVISO, "i");
            campoTitulo.setEnabled(false);
            botaoIniciar.setEnabled(false);
        }
    }

    // ---------- montagem da tela ----------

    private JPanel montarCentro() {
        JPanel cartao = new JPanel(null);//cartão de 720 x 560 px, com posições fixas da referência
        cartao.setBackground(Tema.PAINEL);
        cartao.setBorder(BorderFactory.createLineBorder(Tema.BORDA, 2));
        cartao.setPreferredSize(new Dimension(720, 560));
        cartao.setMinimumSize(cartao.getPreferredSize());//sem isso o layout encolhe o cartão a zero em janela baixa

        Tema.colocar(cartao, Tema.rotulo("Urna Eletrônica", Tema.negrito(44), Tema.TITULO, JLabel.CENTER), 50, 44, 620, 53);
        Tema.colocar(cartao, Tema.rotulo("de Conscientização", Tema.negrito(44), Tema.TITULO, JLabel.CENTER), 50, 97, 620, 53);
        Tema.colocar(cartao, Tema.rotulo("Simulação educativa de votação", Tema.normal(24), Tema.TEXTO_2, JLabel.CENTER), 50, 156, 620, 32);
        Tema.colocar(cartao, Tema.rotulo("Título eleitoral", Tema.negrito(22), Tema.TEXTO, JLabel.LEFT), 50, 219, 620, 28);
        Tema.colocar(cartao, campoTitulo, 50, 255, 620, 96);
        Tema.colocar(cartao, mensagem, 50, 350, 620, 88);
        Tema.colocar(cartao, botaoIniciar, 50, 438, 620, 80);

        JPanel centro = new JPanel(new GridBagLayout());//centraliza o cartão entre a barra e o rodapé
        centro.setOpaque(false);
        centro.add(cartao);
        return centro;
    }

    //Canto inferior esquerdo: modo. Canto inferior direito: link do responsável
    private JPanel montarRodape() {
        JPanel modo = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 9));
        modo.setOpaque(false);
        modo.add(Tema.rotulo("Modo", Tema.negrito(14), Tema.LINK, JLabel.LEFT));

        ButtonGroup grupo = new ButtonGroup();
        for (JRadioButton botao : new JRadioButton[]{offline, online}) {
            botao.setOpaque(false);
            botao.setFont(Tema.semi(14));
            botao.setForeground(Tema.TEXTO_2);
            grupo.add(botao);
            modo.add(botao);
        }
        modo.add(status);
        offline.addActionListener(e -> trocarModo(false));
        online.addActionListener(e -> trocarModo(true));

        JButton responsavel = new JButton("Responsável");
        responsavel.setFont(Tema.semi(14));
        responsavel.setForeground(Tema.LINK);
        responsavel.setBorder(null);
        responsavel.setContentAreaFilled(false);
        responsavel.setFocusPainted(false);
        responsavel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        responsavel.addActionListener(e -> abrirDialogoSenha());

        JPanel rodape = new JPanel(new BorderLayout());
        rodape.setOpaque(false);
        rodape.setPreferredSize(new Dimension(0, 48));
        rodape.setBorder(BorderFactory.createEmptyBorder(0, 24, 0, 24));
        rodape.add(modo, BorderLayout.WEST);
        rodape.add(responsavel, BorderLayout.EAST);
        return rodape;
    }

    // ---------- ações ----------

    private void iniciar() {
        String titulo = campoTitulo.getTitulo();

        if (!Eleitor.isTituloValido(titulo)) {
            erro("Título inválido: digite 12 números");
            return;
        }

        VotacaoService votacao = new VotacaoService(sessao, repositorio);
        ocupado(true);

        //No modo Online a consulta vai ao Firebase, então roda fora da tela para não travar
        emSegundoPlano(
            () -> votacao.identificarEleitor(titulo),
            eleitor -> {
                ocupado(false);
                ouvinte.aoIniciarVotacao(eleitor, votacao);
            },
            falha -> {
                ocupado(false);
                String texto = falha.getMessage();
                erro(texto == null || texto.length() > 46 ? "Não foi possível verificar o título." : texto);
            }
        );
    }

    private void trocarModo(boolean querOnline) {
        if (querOnline == modoOnline) {
            return;//clicar no modo que já está ativo não faz nada
        }

        if (!querOnline) {
            repositorio = new RepositorioLocal();
            modoOnline = false;
            status("Votos só na memória", Tema.TEXTO_2, null);
            return;
        }

        modoHabilitado(false);
        status("Conectando ao Firebase...", Tema.TEXTO_2, null);

        emSegundoPlano(
            () -> {
                FirebaseService firebase = new FirebaseService();
                firebase.jaVotou("000000000000");//leitura de teste: falha aqui se o Firestore não responder
                return firebase;
            },
            firebase -> {
                repositorio = firebase;
                modoOnline = true;
                modoHabilitado(true);
                status("Conectado ao Firebase", Tema.TEXTO_2, null);
            },
            falha -> {
                offline.setSelected(true);
                modoHabilitado(true);
                status("Sem conexão: voltou para Offline", Tema.ERRO, falha.getMessage());
            }
        );
    }

    private void abrirDialogoSenha() {
        boolean aceita = DialogoSenha.pedir(this, senha -> {
            if (senhaResponsavel == null || senhaResponsavel.isBlank()) {
                return "Defina SENHA_RESPONSAVEL no .env.";
            }

            return senhaResponsavel.equals(senha) ? null : "Senha incorreta.";
        });

        if (aceita) {
            if (sessao.isAberta()) {
                sessao.encerrar();
            }

            atualizar();
            ouvinte.aoEncerrarVotacao();
        }
    }

    // ---------- estados da tela ----------

    private void erro(String texto) {
        exibir(texto, Tema.ERRO, Tema.FUNDO_ERRO, "!");
        Tema.erro(campoTitulo, true);
    }

    private void limparErro() {
        if (sessao.isAberta()) {
            exibir("Digite os 12 números do seu título eleitoral.", Tema.TEXTO_2, null, null);
        }

        Tema.erro(campoTitulo, false);
    }

    //Sem fundo, mostra só o texto de ajuda. Com fundo, mostra a caixa de aviso (erro ou informação)
    private void exibir(String texto, Color cor, Color fundo, String icone) {
        boolean caixa = fundo != null;
        mensagem.setText(texto);
        mensagem.setForeground(cor);
        mensagem.setFont(caixa ? Tema.negrito(22) : Tema.normal(20));
        mensagem.setOpaque(caixa);
        mensagem.setBackground(fundo);
        mensagem.setBorder(caixa ? BorderFactory.createLineBorder(cor, 2) : null);
        mensagem.setIcon(caixa ? Tema.icone(icone, cor) : null);
        mensagem.setIconTextGap(12);
        mensagem.setBounds(50, caixa ? 363 : 350, 620, caixa ? 62 : 88);
    }

    private void ocupado(boolean ocupado) {
        boolean liberado = !ocupado && sessao.isAberta();
        campoTitulo.setEnabled(liberado);
        botaoIniciar.setEnabled(liberado);
        botaoIniciar.setText(ocupado ? "VERIFICANDO..." : "INICIAR VOTAÇÃO");

        if (liberado) {
            campoTitulo.requestFocusInWindow();
        }
    }

    private void modoHabilitado(boolean habilitado) {
        offline.setEnabled(habilitado);
        online.setEnabled(habilitado);
    }

    private void status(String texto, Color cor, String detalhe) {
        status.setText(texto);
        status.setForeground(cor);
        status.setToolTipText(detalhe);
    }

    //Roda a tarefa fora da tela e devolve o resultado (ou a falha) na tela
    private static <T> void emSegundoPlano(Callable<T> tarefa, Consumer<T> aoConcluir, Consumer<Throwable> aoFalhar) {
        new Thread(() -> {
            try {
                T resultado = tarefa.call();
                SwingUtilities.invokeLater(() -> aoConcluir.accept(resultado));
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> aoFalhar.accept(e));
            }
        }).start();
    }
}
