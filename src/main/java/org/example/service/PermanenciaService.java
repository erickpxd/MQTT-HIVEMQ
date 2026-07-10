package org.example.service;

import org.example.model.EventoAcesso;
import org.example.model.RegistroPermanencia;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class PermanenciaService {
    private final Map<String, RegistroPermanencia> usuariosDentro = new LinkedHashMap<>();
    private final List<RegistroPermanencia> historico = new ArrayList<>();

    public synchronized void registrarEvento(EventoAcesso evento) {
        LocalDateTime dataHora = converterDataHora(evento.getDataHora());

        if ("ENTRADA".equalsIgnoreCase(evento.getTipoEvento())) {
            registrarEntrada(evento, dataHora);
            return;
        }

        if ("SAIDA".equalsIgnoreCase(evento.getTipoEvento())) {
            registrarSaida(evento, dataHora);
            return;
        }

        System.out.println("[PERMANENCIA] Tipo de evento invalido: " + evento.getTipoEvento());
    }

    public synchronized boolean estaDentro(String usuarioId) {
        return usuariosDentro.containsKey(usuarioId);
    }

    public synchronized List<RegistroPermanencia> listarUsuariosDentro() {
        return new ArrayList<>(usuariosDentro.values());
    }

    public synchronized Set<String> idsDentro() {
        return new LinkedHashSet<>(usuariosDentro.keySet());
    }

    public synchronized List<RegistroPermanencia> gerarRelatorio() {
        List<RegistroPermanencia> registros = new ArrayList<>(historico);
        registros.addAll(usuariosDentro.values());
        return registros;
    }

    private void registrarEntrada(EventoAcesso evento, LocalDateTime dataHora) {
        if (usuariosDentro.containsKey(evento.getUsuarioId())) {
            System.out.println("[PERMANENCIA] Entrada duplicada ignorada para " + evento.getNomeUsuario() + ".");
            return;
        }

        RegistroPermanencia registro = new RegistroPermanencia(
                evento.getUsuarioId(),
                evento.getNomeUsuario(),
                dataHora
        );
        usuariosDentro.put(evento.getUsuarioId(), registro);
        System.out.printf("[PERMANENCIA] Entrada registrada as %s.%n", dataHora.toLocalTime());
    }

    private void registrarSaida(EventoAcesso evento, LocalDateTime dataHora) {
        RegistroPermanencia registro = usuariosDentro.remove(evento.getUsuarioId());

        if (registro == null) {
            System.out.println("[PERMANENCIA] Saida sem entrada registrada para " + evento.getUsuarioId() + ".");
            return;
        }

        registro.registrarSaida(dataHora);
        historico.add(registro);

        System.out.println("[PERMANENCIA] Saida registrada para " + registro.getNomeUsuario() + ".");
        System.out.println("[PERMANENCIA] Tempo no ambiente: " + formatarDuracao(registro.calcularTempoPermanencia()) + ".");
    }

    private LocalDateTime converterDataHora(String dataHora) {
        try {
            return LocalDateTime.parse(dataHora);
        } catch (DateTimeParseException e) {
            System.out.println("[PERMANENCIA] Data invalida no evento. Usando horario atual.");
            return LocalDateTime.now();
        }
    }

    public static String formatarDuracao(Duration duracao) {
        long segundosTotais = Math.max(0, duracao.toSeconds());
        long horas = segundosTotais / 3600;
        long minutos = (segundosTotais % 3600) / 60;
        long segundos = segundosTotais % 60;
        return String.format("%02dh %02dmin %02ds", horas, minutos, segundos);
    }
}
