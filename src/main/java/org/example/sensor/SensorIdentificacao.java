package org.example.sensor;

import org.example.model.EventoAcesso;

import java.time.LocalDateTime;

/**
 * Classe base para sensores que simulam a leitura de identificadores de usuario.
 */
public abstract class SensorIdentificacao {
    private final String tipoSensor;

    /**
     * Cria um sensor com o tipo usado no evento MQTT.
     *
     * @param tipoSensor nome do tipo de sensor
     */
    protected SensorIdentificacao(String tipoSensor) {
        this.tipoSensor = tipoSensor;
    }

    /**
     * Simula a leitura de um identificador e cria o evento de acesso.
     *
     * @param usuarioId identificador informado no menu
     * @param nomeUsuario nome associado ao identificador, quando conhecido
     * @param tipoEvento ENTRADA ou SAIDA
     * @return evento pronto para serializacao em JSON
     */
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
