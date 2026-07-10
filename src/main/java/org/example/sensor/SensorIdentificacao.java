package org.example.sensor;

import org.example.model.EventoAcesso;

import java.time.LocalDateTime;

public abstract class SensorIdentificacao {
    private final String tipoSensor;

    protected SensorIdentificacao(String tipoSensor) {
        this.tipoSensor = tipoSensor;
    }

    public EventoAcesso lerIdentificacao(String usuarioId, String nomeUsuario, String tipoEvento) {
        System.out.printf("[SENSOR %s] Identificador lido: %s%n", tipoSensor, usuarioId);
        return new EventoAcesso(
                usuarioId,
                nomeUsuario,
                tipoSensor,
                tipoEvento,
                LocalDateTime.now().toString()
        );
    }
}
