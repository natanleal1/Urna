package com.urnaeletronica.view;

import com.urnaeletronica.model.Candidato;
import com.urnaeletronica.model.Cargo;
import com.urnaeletronica.model.SessaoEleitoral;
import com.urnaeletronica.model.TipoVoto;
import com.urnaeletronica.service.ApuracaoService;
import com.urnaeletronica.view.components.BlocoResultado;
import com.urnaeletronica.view.components.LinhaResultado;
import com.urnaeletronica.view.components.Tema;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class TelaResultados extends JPanel {

    private final SessaoEleitoral sessao;
    private final ApuracaoService apuracao = new ApuracaoService();

    public TelaResultados(SessaoEleitoral sessao) {
        this.sessao = sessao;

        setLayout(new BorderLayout());
        setBackground(Tema.FUNDO);
        add(Tema.barraSuperior("RESULTADOS"), BorderLayout.NORTH);
        add(montarCentro(), BorderLayout.CENTER);
    }

    private JScrollPane montarCentro() {
        JPanel centro = new JPanel();
        centro.setOpaque(false);
        centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
        centro.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        centro.add(blocoResultado(Cargo.VEREADOR));
        centro.add(Box.createVerticalStrut(18));
        centro.add(blocoResultado(Cargo.PREFEITO));

        JScrollPane scroll = new JScrollPane(centro);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    private BlocoResultado blocoResultado(Cargo cargo) {
        List<Candidato> candidatos = sessao.getCandidatos(cargo);
        Map<Integer, Long> validos = apuracao.apurarPorCandidato(sessao.getVotos(), cargo);
        long brancos = apuracao.contar(sessao.getVotos(), cargo, TipoVoto.BRANCO);
        long nulos = apuracao.contar(sessao.getVotos(), cargo, TipoVoto.NULO);

        long totalValidos = validos.values().stream().mapToLong(Long::longValue).sum();
        long total = totalValidos + brancos + nulos;

        List<LinhaResultado> linhas = new ArrayList<>();
        long maior = validos.values().stream().mapToLong(Long::longValue).max().orElse(0L);
        List<Candidato> empatados = candidatos.stream()
            .filter(c -> validos.getOrDefault(c.getNumero(), 0L) == maior && maior > 0)
            .toList();

        for (Candidato candidato : candidatos) {
            long votos = validos.getOrDefault(candidato.getNumero(), 0L);
            double percentual = total == 0 ? 0 : (votos * 100.0) / total;
            String selo = null;
            if (maior > 0) {
                if (empatados.size() > 1 && empatados.contains(candidato)) {
                    selo = "EMPATE";
                } else if (votos == maior) {
                    selo = "MAIS VOTADO";
                }
            }

            linhas.add(new LinhaResultado(
                cargo.formatarNumero(candidato.getNumero()),
                candidato.getNome(),
                candidato.getPartido(),
                (int) votos,
                percentual,
                selo
            ));
        }

        String avisoEmpate = empatados.size() > 1 ? "Empate entre " + empatados.stream()
            .map(Candidato::getNome)
            .reduce((a, b) -> a + " e " + b)
            .orElse("") : null;

        return new BlocoResultado(
            cargo.name(),
            linhas,
            avisoEmpate,
            (int) brancos,
            (int) nulos,
            (int) total
        );
    }
/**
 * Classe TelaResultados
 *
 * Atributos tabelaVereador, tabelaPrefeito, apuracaoService
 *
 * Objetivo: Última tela do programa. Só aparece ao final de tudo, depois que a votação é
 * encerrada pelo acesso discreto da TelaBoasVindas. Mostra, para VEREADOR e para PREFEITO, os
 * votos de cada candidato, os brancos, os nulos e o total (dados do ApuracaoService).
 */
public class TelaResultados {
}
