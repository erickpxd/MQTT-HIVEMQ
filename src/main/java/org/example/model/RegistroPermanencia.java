package org.example.model;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Registro em memoria usado para calcular a permanencia de um usuario.
 */
public class RegistroPermanencia {
    private String usuarioId;
    private String nomeUsuario;
    private LocalDateTime horarioEntrada;
    private LocalDateTime horarioSaida;

    /**
     * Cria um registro iniciado no momento da entrada.
     *
     * @param usuarioId identificador do usuario
     * @param nomeUsuario nome do usuario
     * @param horarioEntrada horario em que a entrada foi autorizada
     */
    public RegistroPermanencia(String usuarioId, String nomeUsuario, LocalDateTime horarioEntrada) {
        this.usuarioId = usuarioId;
        this.nomeUsuario = nomeUsuario;
        this.horarioEntrada = horarioEntrada;
    }

    /**
     * Retorna o identificador do usuario.
     *
     * @return identificador do usuario
     */
    public String getUsuarioId() {
        return usuarioId;
    }

    /**
     * Retorna o nome do usuario.
     *
     * @return nome do usuario
     */
    public String getNomeUsuario() {
        return nomeUsuario;
    }

    /**
     * Retorna o horario de entrada.
     *
     * @return horario de entrada no ambiente
     */
    public LocalDateTime getHorarioEntrada() {
        return horarioEntrada;
    }

    /**
     * Retorna o horario de saida quando ele ja foi registrado.
     *
     * @return horario de saida ou {@code null} quando o usuario ainda esta dentro
     */
    public LocalDateTime getHorarioSaida() {
        return horarioSaida;
    }

    /**
     * Registra a saida do usuario.
     *
     * @param horarioSaida horario em que a saida foi autorizada
     */
    public void registrarSaida(LocalDateTime horarioSaida) {
        this.horarioSaida = horarioSaida;
    }

    /**
     * Calcula a duracao entre entrada e saida.
     *
     * <p>Se o usuario ainda estiver dentro, calcula ate o horario atual.</p>
     *
     * @return duracao total de permanencia
     */
    public Duration calcularTempoPermanencia() {
        LocalDateTime fim = horarioSaida == null ? LocalDateTime.now() : horarioSaida;
        return Duration.between(horarioEntrada, fim);
    }

    /**
     * Retorna a situacao atual do usuario.
     *
     * @return DENTRO quando nao ha saida registrada; caso contrario, FORA
     */
    public String getSituacaoAtual() {
        return horarioSaida == null ? "DENTRO" : "FORA";
    }
}
