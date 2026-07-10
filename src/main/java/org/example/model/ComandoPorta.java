package org.example.model;

import java.time.LocalDateTime;

/**
 * Comando enviado por MQTT para controlar o atuador da porta.
 */
public class ComandoPorta {
    private String comando;
    private String origem;
    private String dataHora;

    /**
     * Construtor padrao usado pelo Gson.
     */
    public ComandoPorta() {
    }

    /**
     * Cria um comando para abrir, fechar, bloquear ou informar o estado da porta.
     *
     * @param comando acao solicitada ao atuador
     * @param origem componente que gerou o comando
     */
    public ComandoPorta(String comando, String origem) {
        this.comando = comando;
        this.origem = origem;
        this.dataHora = LocalDateTime.now().toString();
    }

    /**
     * Retorna a acao solicitada ao atuador.
     *
     * @return acao solicitada ao atuador
     */
    public String getComando() {
        return comando;
    }

    /**
     * Retorna o componente que gerou o comando.
     *
     * @return origem do comando
     */
    public String getOrigem() {
        return origem;
    }

    /**
     * Retorna o horario em que o comando foi criado.
     *
     * @return data e hora em que o comando foi criado
     */
    public String getDataHora() {
        return dataHora;
    }
}
