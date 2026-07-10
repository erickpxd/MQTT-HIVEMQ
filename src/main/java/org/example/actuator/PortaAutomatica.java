package org.example.actuator;

import org.example.model.EstadoPorta;

/**
 * Simulador do atuador fisico responsavel por controlar a porta automatica.
 */
public class PortaAutomatica {
    private EstadoPorta estado = EstadoPorta.FECHADA;

    /**
     * Cria a porta inicialmente fechada.
     */
    public PortaAutomatica() {
    }

    /**
     * Altera o estado da porta para aberta.
     */
    public synchronized void abrir() {
        estado = EstadoPorta.ABERTA;
        System.out.println("[ATUADOR] Porta aberta.");
    }

    /**
     * Altera o estado da porta para fechada.
     */
    public synchronized void fechar() {
        estado = EstadoPorta.FECHADA;
        System.out.println("[ATUADOR] Porta fechada.");
    }

    /**
     * Altera o estado da porta para bloqueada apos acesso negado.
     */
    public synchronized void bloquear() {
        estado = EstadoPorta.BLOQUEADA;
        System.out.println("[ATUADOR] Porta bloqueada.");
    }

    /**
     * Exibe o estado atual da porta no console.
     */
    public synchronized void mostrarEstado() {
        System.out.println("[ATUADOR] Estado atual da porta: " + estado + ".");
    }

    /**
     * Retorna o estado atual da porta.
     *
     * @return estado atual da porta
     */
    public synchronized EstadoPorta getEstado() {
        return estado;
    }
}
