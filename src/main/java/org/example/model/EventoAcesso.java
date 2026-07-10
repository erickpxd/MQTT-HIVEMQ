package org.example.model;

public class EventoAcesso {
    private String usuarioId;
    private String nomeUsuario;
    private String tipoSensor;
    private String tipoEvento;
    private String dataHora;

    public EventoAcesso() {
    }

    public EventoAcesso(String usuarioId, String nomeUsuario, String tipoSensor, String tipoEvento, String dataHora) {
        this.usuarioId = usuarioId;
        this.nomeUsuario = nomeUsuario;
        this.tipoSensor = tipoSensor;
        this.tipoEvento = tipoEvento;
        this.dataHora = dataHora;
    }

    public String getUsuarioId() {
        return usuarioId;
    }

    public String getNomeUsuario() {
        return nomeUsuario;
    }

    public void setNomeUsuario(String nomeUsuario) {
        this.nomeUsuario = nomeUsuario;
    }

    public String getTipoSensor() {
        return tipoSensor;
    }

    public String getTipoEvento() {
        return tipoEvento;
    }

    public String getDataHora() {
        return dataHora;
    }
}
