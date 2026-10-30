package com.urnaeletronica.service;

/**
 * Classe FirebaseService (Singleton)
 *
 * Atributos instancia (estática), firestore
 *
 * Objetivo: Ser o único ponto de acesso ao Firestore. Lê a chave em firebase-config.json,
 * grava votos em salvarVoto(Object) e avisa mudanças em tempo real em
 * escutarResultados(Runnable). Nunca grava dados do eleitor.
 */
public class FirebaseService {
}
