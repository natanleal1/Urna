package com.urnaeletronica.view;

/**
 * Classe TelaVotacao
 *
 * Atributos cargo (Cargo), digitos, campoNumero, botoes (0-9, BRANCO, CORRIGE, CONFIRMA)
 *
 * Objetivo: Tela onde o eleitor digita o voto, como na urna do TSE. É uma única tela
 * reutilizada duas vezes: primeiro para VEREADOR (3 dígitos) e depois para PREFEITO (2 dígitos).
 * Ao completar o número mostra nome e partido do candidato (ou "voto nulo"). CORRIGE limpa os
 * dígitos, BRANCO prepara voto em branco e CONFIRMA guarda a escolha do cargo. Após confirmar o
 * prefeito, chama VotacaoService.finalizarVotacao e abre a TelaConscientizacao.
 */
public class TelaVotacao {
import com.urnaeletronica.model.Candidato;
import com.urnaeletronica.model.Cargo;
import com.urnaeletronica.model.Eleitor;
import com.urnaeletronica.model.Voto;
import com.urnaeletronica.service.VotacaoService;
import com.urnaeletronica.view.components.CaixasNumero;
import com.urnaeletronica.view.components.LegendaRodape;
import com.urnaeletronica.view.components.PainelCandidato;
import com.urnaeletronica.view.components.TecladoNumerico;
import com.urnaeletronica.view.components.Tema;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.GridBagLayout;
import java.util.List;

public class TelaVotacao extends JPanel {

    public interface Ouvinte {
        void aoFinalizar(Voto vereador, Voto prefeito);
    }

    private final Eleitor eleitor;
    private final VotacaoService votacao;
    private final Ouvinte ouvinte;
    private final List<Cargo> cargos = List.of(Cargo.VEREADOR, Cargo.PREFEITO);
    private final CaixasNumero caixasNumero = new CaixasNumero(Cargo.VEREADOR.getDigitos());
    private final PainelCandidato painelCandidato = new PainelCandidato();
    private final JLabel tituloCargo = Tema.rotulo("", Tema.negrito(30), Tema.TITULO, JLabel.LEFT);
    private final TecladoNumerico teclado;

    private int cargoAtualIndex = 0;
    private String numeroDigitado = "";
    private boolean votoEmBranco = false;
    private Voto votoVereador;
    private Voto votoPrefeito;

    public TelaVotacao(Eleitor eleitor, VotacaoService votacao, Ouvinte ouvinte) {
        this.eleitor = eleitor;
        this.votacao = votacao;
        this.ouvinte = ouvinte;
        this.teclado = new TecladoNumerico(new TecladoNumerico.Ouvinte() {
            @Override
            public void aoDigitar(char digito) {
                if (votoEmBranco) {
                    votoEmBranco = false;
                }

                if (numeroDigitado.length() >= cargoAtual().getDigitos()) {
                    return;
                }

                numeroDigitado += digito;
                atualizarCampoNumero();
            }

            @Override
            public void aoBranco() {
                numeroDigitado = "";
                votoEmBranco = true;
                caixasNumero.setDigitos("");
                painelCandidato.mostrarAviso(
                    "BRANCO",
                    "Seu voto será em branco. CONFIRMA para registrar.",
                    Tema.BORDA_FORTE
                );
                teclado.setConfirmaHabilitado(true);
            }

            @Override
            public void aoCorrigir() {
                numeroDigitado = "";
                votoEmBranco = false;
                caixasNumero.setDigitos("");
                painelCandidato.mostrarAjuda();
                teclado.setConfirmaHabilitado(false);
            }

            @Override
            public void aoConfirmar() {
                confirmarVoto();
            }
        });

        setLayout(new BorderLayout());
        setBackground(Tema.FUNDO);
        add(Tema.barraSuperior("VOTAÇÃO"), BorderLayout.NORTH);
        add(montarCentro(), BorderLayout.CENTER);
        add(new LegendaRodape(), BorderLayout.SOUTH);

        ajustarParaCargoAtual();
    }

    private void confirmarVoto() {
        if (votoEmBranco) {
            registrarVoto(Voto.branco(cargoAtual()));
            return;
        }

        if (numeroDigitado.length() != cargoAtual().getDigitos()) {
            painelCandidato.mostrarAviso(
                "NÚMERO INCOMPLETO",
                "Digite os " + cargoAtual().getDigitos() + " dígitos do cargo.",
                Tema.ERRO
            );
            teclado.setConfirmaHabilitado(false);
            return;
        }

        try {
            registrarVoto(votacao.criarVoto(cargoAtual(), numeroDigitado));
        } catch (IllegalArgumentException erro) {
            painelCandidato.mostrarAviso("VOTO INVÁLIDO", erro.getMessage(), Tema.ERRO);
        }
    }

    private void registrarVoto(Voto voto) {
        if (cargoAtualIndex == 0) {
            votoVereador = voto;
            cargoAtualIndex = 1;
            ajustarParaCargoAtual();
            return;
        }

        votoPrefeito = voto;
        if (ouvinte != null) {
            ouvinte.aoFinalizar(votoVereador, votoPrefeito);
        }
    }

    private void ajustarParaCargoAtual() {
        Cargo cargo = cargoAtual();
        tituloCargo.setText(cargo.name());
        caixasNumero.setQuantidade(cargo.getDigitos());
        numeroDigitado = "";
        votoEmBranco = false;
        painelCandidato.mostrarAjuda();
        teclado.setConfirmaHabilitado(false);
    }

    private void atualizarCampoNumero() {
        Cargo cargo = cargoAtual();
        caixasNumero.setDigitos(numeroDigitado);

        if (numeroDigitado.length() < cargo.getDigitos()) {
            teclado.setConfirmaHabilitado(false);
            painelCandidato.mostrarAjuda();
            return;
        }

        try {
            int numero = Integer.parseInt(numeroDigitado);
            Candidato candidato = votacao.consultarCandidato(cargo, numero).orElse(null);
            if (candidato != null) {
                painelCandidato.mostrarCandidato(candidato);
            } else {
                painelCandidato.mostrarAviso(
                    "VOTO NULO",
                    "O número informado não pertence a nenhum candidato deste cargo.",
                    Tema.ERRO
                );
            }
            teclado.setConfirmaHabilitado(true);
        } catch (NumberFormatException ignored) {
            painelCandidato.mostrarAjuda();
            teclado.setConfirmaHabilitado(false);
        }
    }

    private Cargo cargoAtual() {
        return cargos.get(cargoAtualIndex);
    }

    private JPanel montarCentro() {
        JPanel cartao = new JPanel(null);
        cartao.setBackground(Tema.PAINEL);
        cartao.setBorder(BorderFactory.createLineBorder(Tema.BORDA, 2));
        cartao.setPreferredSize(new java.awt.Dimension(1200, 620));
        cartao.setMinimumSize(cartao.getPreferredSize());

        Tema.colocar(cartao, tituloCargo, 40, 30, 250, 44);
        Tema.colocar(cartao, caixasNumero, 40, 90, 390, 96);
        Tema.colocar(cartao, painelCandidato, 40, 200, 708, 264);
        Tema.colocar(cartao, teclado, 790, 30, 447, 558);

        JPanel centro = new JPanel(new GridBagLayout());
        centro.setOpaque(false);
        centro.add(cartao);
        return centro;
    }
}
