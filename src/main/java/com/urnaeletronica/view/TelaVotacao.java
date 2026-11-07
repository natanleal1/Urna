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
}
