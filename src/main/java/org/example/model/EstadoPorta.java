package org.example.model;

/**
 * Estados possiveis da porta automatica da academia.
 */
public enum EstadoPorta {
    /** Porta liberada para passagem. */
    ABERTA,

    /** Porta fechada apos passagem ou comando manual. */
    FECHADA,

    /** Porta bloqueada apos acesso negado. */
    BLOQUEADA
}
