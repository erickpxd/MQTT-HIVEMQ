package org.example.model;

import java.time.LocalDateTime;

public class ComandoPorta {
    private String comando;
    private String origem;
    private String dataHora;

    public ComandoPorta() {
    }

    public ComandoPorta(String comando, String origem) {
        this.comando = comando;
        this.origem = origem;
        this.dataHora = LocalDateTime.now().toString();
    }

    public String getComando() {
        return comando;
    }

    public String getOrigem() {
        return origem;
    }

    public String getDataHora() {
        return dataHora;
    }
}
