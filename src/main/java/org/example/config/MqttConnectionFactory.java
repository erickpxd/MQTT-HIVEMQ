package org.example.config;

import com.hivemq.client.mqtt.MqttClient;
import com.hivemq.client.mqtt.mqtt5.Mqtt5AsyncClient;

import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public final class MqttConnectionFactory {
    private MqttConnectionFactory() {
    }

    public static Mqtt5AsyncClient criarCliente(String nomeCliente) {
        String identificador = "controle-acesso-" + nomeCliente + "-" + UUID.randomUUID();

        return MqttClient.builder()
                .useMqttVersion5()
                .identifier(identificador)
                .serverHost(MqttConfig.HOST)
                .serverPort(MqttConfig.PORT)
                .sslWithDefaultConfig()
                .automaticReconnectWithDefaultConfig()
                .buildAsync();
    }

    public static CompletableFuture<Void> conectar(Mqtt5AsyncClient cliente) {
        return cliente.connectWith()
                .simpleAuth()
                .username(MqttConfig.USERNAME)
                .password(MqttConfig.PASSWORD.getBytes(StandardCharsets.UTF_8))
                .applySimpleAuth()
                .send()
                .thenAccept(connAck -> {
                });
    }
}
