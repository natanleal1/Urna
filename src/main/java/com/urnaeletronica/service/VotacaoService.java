package com.urnaeletronica.service;

/**
 * Classe VotacaoService
 *
 * Atributos sessao (SessaoEleitoral), firebaseService
 *
 * Objetivo: Conduzir a votação de um eleitor, sem Swing. Métodos previstos:
 * identificarEleitor(String titulo), que valida o formato do título, confere se a sessão está
 * aberta e se o título ainda não votou, e devolve um Eleitor;
 * consultarCandidato(Cargo, int numero), que a tela usa para mostrar nome e partido;
 * criarVoto(Cargo, int numero) e criarVotoBranco(Cargo), que classificam em VALIDO, NULO ou
 * BRANCO; e finalizarVotacao(Eleitor, Voto vereador, Voto prefeito), que registra os dois votos
 * na SessaoEleitoral e depois os salva no FirebaseService. Fluxo completo em docs/FLUXO.md.
 */
public class VotacaoService {
}
