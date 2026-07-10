package org.example.model;

/**
 * Evento produzido por um sensor de identificacao e trafegado em JSON via MQTT.
 */
public class EventoAcesso {
    private String usuarioId;
    private String nomeUsuario;
    private String tipoSensor;
    private String tipoEvento;
    private String dataHora;

    /**
     * Construtor padrao usado pelo Gson na desserializacao do JSON.
     */
    public EventoAcesso() {
    }

    /**
     * Cria um evento de entrada ou saida capturado por um sensor.
     *
     * @param usuarioId identificador informado pelo usuario
     * @param nomeUsuario nome conhecido do usuario, quando disponivel
     * @param tipoSensor tipo do sensor, como CARTAO ou QR_CODE
     * @param tipoEvento tipo do evento, como ENTRADA ou SAIDA
     * @param dataHora data e hora em formato ISO-8601
     */
    public EventoAcesso(String usuarioId, String nomeUsuario, String tipoSensor, String tipoEvento, String dataHora) {
        this.usuarioId = usuarioId;
        this.nomeUsuario = nomeUsuario;
        this.tipoSensor = tipoSensor;
        this.tipoEvento = tipoEvento;
        this.dataHora = dataHora;
    }

    /**
     * Retorna o identificador lido pelo sensor.
     *
     * @return identificador do usuario lido pelo sensor
     */
    public String getUsuarioId() {
        return usuarioId;
    }

    /**
     * Retorna o nome associado ao evento.
     *
     * @return nome do usuario associado ao evento
     */
    public String getNomeUsuario() {
        return nomeUsuario;
    }

    /**
     * Atualiza o nome do usuario apos consulta ao cadastro em memoria.
     *
     * @param nomeUsuario nome resolvido pelo servico de autorizacao
     */
    public void setNomeUsuario(String nomeUsuario) {
        this.nomeUsuario = nomeUsuario;
    }

    /**
     * Retorna o tipo do sensor que gerou o evento.
     *
     * @return tipo do sensor que gerou o evento
     */
    public String getTipoSensor() {
        return tipoSensor;
    }

    /**
     * Retorna o tipo do evento de acesso.
     *
     * @return tipo do evento de acesso
     */
    public String getTipoEvento() {
        return tipoEvento;
    }

    /**
     * Retorna a data e hora em que o evento foi criado.
     *
     * @return data e hora do evento em formato ISO-8601
     */
    public String getDataHora() {
        return dataHora;
    }
}
