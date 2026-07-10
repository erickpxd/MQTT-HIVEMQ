package org.example.model;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Resposta publicada apos a validacao de autorizacao de um evento de acesso.
 */
public class RespostaAutorizacao {
    private String respostaId;
    private String usuarioId;
    private String nomeUsuario;
    private String tipoEvento;
    private boolean autorizado;
    private String mensagem;
    private String dataHora;

    /**
     * Construtor padrao usado pelo Gson.
     */
    public RespostaAutorizacao() {
    }

    /**
     * Cria uma resposta de acesso autorizado ou negado.
     *
     * @param usuarioId identificador do usuario avaliado
     * @param nomeUsuario nome resolvido do usuario
     * @param tipoEvento tipo do evento original
     * @param autorizado indica se o acesso foi permitido
     * @param mensagem mensagem explicativa para o console e para o topico MQTT
     */
    public RespostaAutorizacao(String usuarioId, String nomeUsuario, String tipoEvento, boolean autorizado, String mensagem) {
        this.respostaId = UUID.randomUUID().toString();
        this.usuarioId = usuarioId;
        this.nomeUsuario = nomeUsuario;
        this.tipoEvento = tipoEvento;
        this.autorizado = autorizado;
        this.mensagem = mensagem;
        this.dataHora = LocalDateTime.now().toString();
    }

    /**
     * Retorna a mensagem gerada pela autorizacao.
     *
     * @return mensagem de autorizacao
     */
    public String getMensagem() {
        return mensagem;
    }

    /**
     * Verifica se o acesso foi autorizado.
     *
     * @return {@code true} quando o acesso foi autorizado
     */
    public boolean isAutorizado() {
        return autorizado;
    }
}
