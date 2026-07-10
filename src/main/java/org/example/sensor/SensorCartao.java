package org.example.sensor;

/**
 * Sensor que representa um leitor de cartao magnetico.
 */
public class SensorCartao extends SensorIdentificacao {
    /**
     * Cria o sensor de cartao com o tipo CARTAO.
     */
    public SensorCartao() {
        super("CARTAO");
    }
}
