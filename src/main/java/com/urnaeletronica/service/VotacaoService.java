package com.urnaeletronica.service;

import com.urnaeletronica.model.Candidato;
import com.urnaeletronica.model.Cargo;
import com.urnaeletronica.model.Eleitor;
import com.urnaeletronica.model.SessaoEleitoral;
import com.urnaeletronica.model.Voto;
import com.urnaeletronica.repository.RepositorioVotos;

import java.util.Optional;

//Responsabilidade: conduzir a votação de um eleitor, do título até guardar os votos (sem Swing).

public class VotacaoService {

    private final SessaoEleitoral sessao;
    private final RepositorioVotos repositorio;//Firebase (online) ou memória (local)

    public VotacaoService(SessaoEleitoral sessao, RepositorioVotos repositorio) {
        this.sessao = sessao;
        this.repositorio = repositorio;
    }

    //Valida o título e libera o eleitor para votar
    public Eleitor identificarEleitor(String titulo) {
        if (!sessao.isAberta()) {
            throw new IllegalStateException("A votação está encerrada.");
        }

        Eleitor eleitor = new Eleitor(titulo);//valida o formato

        if (sessao.jaVotou(titulo) || repositorio.jaVotou(titulo)) {
            throw new IllegalStateException("Este título já votou.");
        }

        return eleitor;
    }

    //Número em branco (vazio) vira voto em branco; senão vira VALIDO ou NULO
    public Voto criarVoto(Cargo cargo, String numero) {
        if (numero.isBlank()) {
            return Voto.branco(cargo);
        }

        if (!numero.matches("\\d+")) {
            throw new IllegalArgumentException("Digite apenas números.");
        }

        //Precisa digitar todos os dígitos (ex.: 007, e não 7)
        if (numero.length() != cargo.getDigitos()) {
            throw new IllegalArgumentException(
                "O número de " + cargo + " deve ter " + cargo.getDigitos() + " dígitos."
            );
        }

        return Voto.criarPorNumero(cargo, Integer.parseInt(numero), sessao.getCandidatos());
    }

    //Usado pela tela para mostrar nome e partido
    public Optional<Candidato> consultarCandidato(Cargo cargo, int numero) {
        return sessao.buscarCandidato(cargo, numero);
    }

    /*Guarda no repositório primeiro: se falhar, nada fica registrado e o eleitor pode tentar de novo.
    Depois registra na sessão.*/
    public void finalizarVotacao(Eleitor eleitor, Voto vereador, Voto prefeito) {
        repositorio.salvarVotos(vereador, prefeito, eleitor.getTituloEleitoral());
        sessao.registrarVotos(eleitor, vereador, prefeito);
    }
}
