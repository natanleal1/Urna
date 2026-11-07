package com.urnaeletronica;

import com.urnaeletronica.model.Candidato;
import com.urnaeletronica.model.Cargo;
import com.urnaeletronica.model.Eleitor;
import com.urnaeletronica.model.SessaoEleitoral;
import com.urnaeletronica.model.TipoVoto;
import com.urnaeletronica.model.Voto;
import com.urnaeletronica.repository.RepositorioLocal;
import com.urnaeletronica.repository.RepositorioVotos;
import com.urnaeletronica.service.ApuracaoService;
import com.urnaeletronica.service.FirebaseService;
import com.urnaeletronica.service.VotacaoService;

import java.text.Normalizer;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

//Responsabilidade: urna em linha de comando (CLI) para testar o fluxo e o Firebase antes das telas Swing.

//A saida do terminal e sempre ASCII puro (sem acentos nem enfeites) para nao quebrar no console.

public class Main {

    private static final String SEPARADOR = "======";

    public static void main(String[] args) {
        //Candidatos ficticios de teste
        List<Candidato> candidatos = List.of(
            new Candidato(Cargo.PREFEITO, 28, "Natan Legal", "Partido do Futebol"),
            new Candidato(Cargo.PREFEITO, 99, "Guilherme Pastos", "Partido do Futsal"),
            new Candidato(Cargo.VEREADOR, 7, "Edson Damião", "Partido Esportivo"),//número 007
            new Candidato(Cargo.VEREADOR, 700, "Mateus Fiu", "Partido do Futebol"),
            new Candidato(Cargo.VEREADOR, 999, "Davi Luzi", "Partido do Futsal")
        );

        SessaoEleitoral sessao = new SessaoEleitoral(candidatos);
        sessao.abrir();

        Scanner in = new Scanner(System.in);
        System.out.println(SEPARADOR);
        System.out.println("URNA ELETRONICA (CLI)");
        System.out.println(SEPARADOR);

        RepositorioVotos repositorio = escolherModo(in);
        VotacaoService votacao = new VotacaoService(sessao, repositorio);

        while (true) {
            System.out.println("\n" + SEPARADOR);
            System.out.print("Titulo (12 digitos) ou fim: ");
            if (!in.hasNextLine()) break;
            String titulo = in.nextLine().trim();
            if (titulo.equalsIgnoreCase("fim")) break;

            try {
                Eleitor eleitor = votacao.identificarEleitor(titulo);
                Voto vereador = votar(in, votacao, Cargo.VEREADOR);
                Voto prefeito = votar(in, votacao, Cargo.PREFEITO);
                votacao.finalizarVotacao(eleitor, vereador, prefeito);
                System.out.println("Votos gravados. Obrigado por votar.");
            } catch (RuntimeException e) {
                System.out.println("Erro: " + semAcento(e.getMessage()));
            }
        }

        sessao.encerrar();
        mostrarResultados(candidatos, sessao, repositorio);
    }

    //Pergunta onde gravar os votos: online (Firebase) ou local (lista na memoria)
    private static RepositorioVotos escolherModo(Scanner in) {
        while (true) {
            System.out.println("\n1 - Online (grava no Firebase)");
            System.out.println("2 - Local (grava na memoria, some ao fechar)");
            System.out.print("Modo: ");

            //Sem entrada (fim do teclado) cai no modo local, que nao depende de nada
            String opcao = in.hasNextLine() ? in.nextLine().trim() : "2";

            if (opcao.equals("2")) {
                System.out.println("Modo local.");
                return new RepositorioLocal();
            }

            if (opcao.equals("1")) {
                try {
                    FirebaseService firebase = new FirebaseService();
                    firebase.jaVotou("000000000000");//leitura de teste: falha aqui se o Firestore nao responder
                    System.out.println("Modo online. Conectado ao Firebase.");
                    return firebase;
                } catch (RuntimeException e) {
                    System.out.println("Erro: " + semAcento(e.getMessage()));
                }
            } else {
                System.out.println("Opcao invalida.");
            }
        }
    }

    //Pede o voto de um cargo ate o eleitor confirmar
    private static Voto votar(Scanner in, VotacaoService votacao, Cargo cargo) {
        while (true) {
            System.out.print(cargo + " (" + cargo.getDigitos() + " digitos, ENTER = branco): ");

            try {
                Voto voto = votacao.criarVoto(cargo, in.nextLine().trim());
                System.out.println(descrever(voto, votacao));
                System.out.print("Confirma (s/n): ");

                if (in.nextLine().trim().equalsIgnoreCase("s")) {
                    return voto;
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Erro: " + semAcento(e.getMessage()));
            }
        }
    }

    private static String descrever(Voto voto, VotacaoService votacao) {
        if (voto.getTipo() == TipoVoto.BRANCO) return "Voto em branco";
        if (voto.getTipo() == TipoVoto.NULO) return "Voto nulo";

        Candidato c = votacao.consultarCandidato(voto.getCargo(), voto.getNumeroCandidato()).orElseThrow();
        return semAcento(c.getNome()) + " (" + semAcento(c.getPartido()) + ")";
    }

    //Le os votos do repositorio escolhido e mostra o resultado de cada cargo
    private static void mostrarResultados(List<Candidato> candidatos, SessaoEleitoral sessao, RepositorioVotos repositorio) {
        ApuracaoService apuracao = new ApuracaoService();
        List<Voto> votos = repositorio.lerVotos(candidatos);

        System.out.println("\n" + SEPARADOR);
        System.out.println("RESULTADOS");
        System.out.println(SEPARADOR);

        for (Cargo cargo : Cargo.values()) {
            Map<Integer, Long> porCandidato = apuracao.apurarPorCandidato(votos, cargo);
            System.out.println("\n" + cargo);

            for (Candidato c : sessao.getCandidatos(cargo)) {
                System.out.println(cargo.formatarNumero(c.getNumero()) + " " + semAcento(c.getNome()) + ": " + porCandidato.getOrDefault(c.getNumero(), 0L));
            }

            System.out.println("Brancos: " + apuracao.contar(votos, cargo, TipoVoto.BRANCO));
            System.out.println("Nulos: " + apuracao.contar(votos, cargo, TipoVoto.NULO));
        }
    }

    //Tira os acentos das mensagens do model/service (elas sao reaproveitadas pelo Swing)
    private static String semAcento(String texto) {
        return Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
    }
}
