package org.example.config;

import com.hivemq.client.mqtt.MqttClient;
import com.hivemq.client.mqtt.mqtt5.Mqtt5AsyncClient;

import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Fabrica responsavel por criar e conectar clientes MQTT 5 assincronos.
 *
 * <p>A classe evita duplicacao da configuracao de host, porta, TLS,
 * autenticacao e identificador unico dos clientes.</p>
 */
public final class MqttConnectionFactory {
    private MqttConnectionFactory() {
    }

    /**
     * Cria um cliente MQTT 5 assincrono com TLS e reconexao automatica.
     *
     * @param nomeCliente nome logico usado como parte do identificador MQTT
     * @return cliente MQTT pronto para conexao
     */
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

    /**
     * Conecta um cliente MQTT usando usuario e senha configurados em {@link MqttConfig}.
     *
     * @param cliente cliente MQTT a ser conectado
     * @return futuro concluido quando a conexao for aceita pelo broker
     */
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
