package org.example.controller;

import com.google.gson.Gson;
import org.example.config.MqttConfig;
import org.example.model.EventoAcesso;
import org.example.publisher.EventoPublisher;
import org.example.sensor.SensorCartao;
import org.example.sensor.SensorIdentificacao;
import org.example.sensor.SensorQrCode;
import org.example.service.AutorizacaoService;

/**
 * Controlador responsavel por acionar sensores simulados e publicar eventos de acesso.
 */
public class ControladorAcesso {
    private final Gson gson = new Gson();
    private final SensorCartao sensorCartao = new SensorCartao();
    private final SensorQrCode sensorQrCode = new SensorQrCode();
    private final AutorizacaoService autorizacaoService;
    private final EventoPublisher publisher;

    /**
     * Cria o controlador com acesso ao cadastro de usuarios e ao publisher MQTT.
     *
     * @param autorizacaoService servico usado para resolver o nome do usuario
     * @param publisher publisher usado para enviar o JSON ao broker MQTT
     */
    public ControladorAcesso(AutorizacaoService autorizacaoService, EventoPublisher publisher) {
        this.autorizacaoService = autorizacaoService;
        this.publisher = publisher;
    }

    /**
     * Simula uma entrada usando leitor de cartao.
     *
     * @param usuarioId identificador informado no menu
     */
    public void simularEntradaCartao(String usuarioId) {
        simularEvento(sensorCartao, usuarioId, "ENTRADA");
    }

    /**
     * Simula uma saida usando leitor de cartao.
     *
     * @param usuarioId identificador informado no menu
     */
    public void simularSaidaCartao(String usuarioId) {
        simularEvento(sensorCartao, usuarioId, "SAIDA");
    }

    /**
     * Simula uma entrada usando leitor de QR Code.
     *
     * @param usuarioId identificador informado no menu
     */
    public void simularEntradaQrCode(String usuarioId) {
        simularEvento(sensorQrCode, usuarioId, "ENTRADA");
    }

    /**
     * Simula uma saida usando leitor de QR Code.
     *
     * @param usuarioId identificador informado no menu
     */
    public void simularSaidaQrCode(String usuarioId) {
        simularEvento(sensorQrCode, usuarioId, "SAIDA");
    }

    private void simularEvento(SensorIdentificacao sensor, String usuarioId, String tipoEvento) {
        String nomeUsuario = autorizacaoService.nomeParaEvento(usuarioId);
        EventoAcesso evento = sensor.lerIdentificacao(usuarioId, nomeUsuario, tipoEvento);
        String json = gson.toJson(evento);

        System.out.println("[CONTROLADOR] Evento convertido para JSON:");
        System.out.println(json);

        publisher.publicarJson(MqttConfig.TOPICO_EVENTOS_SENSOR, json);
    }
}
