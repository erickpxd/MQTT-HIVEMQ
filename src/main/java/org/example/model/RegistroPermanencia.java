package org.example.model;

import java.time.Duration;
import java.time.LocalDateTime;

public class RegistroPermanencia {
    private String usuarioId;
    private String nomeUsuario;
    private LocalDateTime horarioEntrada;
    private LocalDateTime horarioSaida;

    public RegistroPermanencia(String usuarioId, String nomeUsuario, LocalDateTime horarioEntrada) {
        this.usuarioId = usuarioId;
        this.nomeUsuario = nomeUsuario;
        this.horarioEntrada = horarioEntrada;
    }

    public String getUsuarioId() {
        return usuarioId;
    }

    public String getNomeUsuario() {
        return nomeUsuario;
    }

    public LocalDateTime getHorarioEntrada() {
        return horarioEntrada;
    }

    public LocalDateTime getHorarioSaida() {
        return horarioSaida;
    }

    public void registrarSaida(LocalDateTime horarioSaida) {
        this.horarioSaida = horarioSaida;
    }

    public Duration calcularTempoPermanencia() {
        LocalDateTime fim = horarioSaida == null ? LocalDateTime.now() : horarioSaida;
        return Duration.between(horarioEntrada, fim);
    }

    public String getSituacaoAtual() {
        return horarioSaida == null ? "DENTRO" : "FORA";
    }
}
