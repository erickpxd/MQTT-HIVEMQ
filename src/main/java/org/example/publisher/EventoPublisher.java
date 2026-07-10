package org.example.publisher;

import com.hivemq.client.mqtt.mqtt5.Mqtt5AsyncClient;
import com.google.gson.Gson;
import org.example.config.MqttConfig;
import org.example.config.MqttConnectionFactory;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

public class EventoPublisher {
    private final Gson gson = new Gson();
    private Mqtt5AsyncClient cliente;
    private volatile boolean conectado;

    public void iniciar() {
        if (MqttConfig.possuiPlaceholders()) {
            System.out.println("[MQTT] Configure host, usuario e senha em MqttConfig.java antes de conectar ao HiveMQ.");
            conectado = false;
            return;
        }

        try {
            cliente = MqttConnectionFactory.criarCliente("publisher");
            MqttConnectionFactory.conectar(cliente).get(10, TimeUnit.SECONDS);
            conectado = true;
            System.out.println("[MQTT] Publisher conectado ao broker HiveMQ.");
        } catch (Exception e) {
            conectado = false;
            System.out.println("[MQTT] Falha ao conectar publisher: " + mensagemErro(e));
        }
    }

    public void publicarJson(String topico, String json) {
        if (!conectado) {
            System.out.println("[MQTT] Publicacao nao enviada. Cliente MQTT esta desconectado.");
            return;
        }

        try {
            cliente.publishWith()
                    .topic(topico)
                    .payload(json.getBytes(StandardCharsets.UTF_8))
                    .send()
                    .thenRun(() -> System.out.println("[MQTT] Mensagem publicada em " + topico + "."))
                    .exceptionally(erro -> {
                        System.out.println("[MQTT] Erro ao publicar mensagem: " + mensagemErro(erro));
                        return null;
                    });
        } catch (Exception e) {
            System.out.println("[MQTT] Erro ao preparar publicacao: " + mensagemErro(e));
        }
    }

    public void publicarObjeto(String topico, Object objeto) {
        publicarJson(topico, gson.toJson(objeto));
    }

    public CompletableFuture<Void> encerrar() {
        if (!conectado) {
            return CompletableFuture.completedFuture(null);
        }

        conectado = false;
        return cliente.disconnect()
                .thenRun(() -> System.out.println("[MQTT] Publisher desconectado."))
                .exceptionally(erro -> {
                    System.out.println("[MQTT] Erro ao desconectar publisher: " + mensagemErro(erro));
                    return null;
                });
    }

    public boolean isConectado() {
        return conectado;
    }

    private String mensagemErro(Throwable erro) {
        Throwable causa = erro.getCause() == null ? erro : erro.getCause();
        return causa.getMessage() == null ? causa.getClass().getSimpleName() : causa.getMessage();
    }
}
