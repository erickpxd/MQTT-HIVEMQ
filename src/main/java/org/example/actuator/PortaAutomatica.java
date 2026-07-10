package org.example.actuator;

import org.example.model.EstadoPorta;

public class PortaAutomatica {
    private EstadoPorta estado = EstadoPorta.FECHADA;

    public synchronized void abrir() {
        estado = EstadoPorta.ABERTA;
        System.out.println("[ATUADOR] Porta aberta.");
    }

    public synchronized void fechar() {
        estado = EstadoPorta.FECHADA;
        System.out.println("[ATUADOR] Porta fechada.");
    }

    public synchronized void bloquear() {
        estado = EstadoPorta.BLOQUEADA;
        System.out.println("[ATUADOR] Porta bloqueada.");
    }

    public synchronized void mostrarEstado() {
        System.out.println("[ATUADOR] Estado atual da porta: " + estado + ".");
    }

    public synchronized EstadoPorta getEstado() {
        return estado;
    }
}
