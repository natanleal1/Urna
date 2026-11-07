package com.urnaeletronica.service;

/**
 * Classe FirebaseService (Singleton)
 *
 * Atributos instancia (estática), firestore
 *
 * Objetivo: Ser o único ponto de acesso ao Firestore. Lê a chave em firebase-config.json.
 * Métodos previstos: carregarCandidatos(); jaVotou(String titulo); salvarVotos(Voto vereador,
 * Voto prefeito, String titulo), que grava os dois votos na coleção "votos" e marca o título
 * na coleção separada "titulosQueVotaram" em um único lote (tudo ou nada); e lerVotos(), usado
 * na apuração final. Sigilo: o voto é salvo sem título e sem horário, e o título é guardado
 * como hash. Não há atualização em tempo real, pois os resultados só aparecem no fim.
 */
public class FirebaseService {
}
