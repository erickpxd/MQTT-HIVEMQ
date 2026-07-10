package org.example.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class RespostaAutorizacao {
    private String respostaId;
    private String usuarioId;
    private String nomeUsuario;
    private String tipoEvento;
    private boolean autorizado;
    private String mensagem;
    private String dataHora;

    public RespostaAutorizacao() {
    }

    public RespostaAutorizacao(String usuarioId, String nomeUsuario, String tipoEvento, boolean autorizado, String mensagem) {
        this.respostaId = UUID.randomUUID().toString();
        this.usuarioId = usuarioId;
        this.nomeUsuario = nomeUsuario;
        this.tipoEvento = tipoEvento;
        this.autorizado = autorizado;
        this.mensagem = mensagem;
        this.dataHora = LocalDateTime.now().toString();
    }

    public String getMensagem() {
        return mensagem;
    }

    public boolean isAutorizado() {
        return autorizado;
    }
}
