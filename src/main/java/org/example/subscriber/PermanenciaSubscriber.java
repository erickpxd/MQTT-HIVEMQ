package org.example.subscriber;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.hivemq.client.mqtt.mqtt5.Mqtt5AsyncClient;
import org.example.config.MqttConfig;
import org.example.config.MqttConnectionFactory;
import org.example.model.EventoAcesso;
import org.example.service.PermanenciaService;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

public class PermanenciaSubscriber {
    private final Gson gson = new Gson();
    private Mqtt5AsyncClient cliente;
    private final PermanenciaService permanenciaService;
    private volatile boolean conectado;

    public PermanenciaSubscriber(PermanenciaService permanenciaService) {
        this.permanenciaService = permanenciaService;
    }

    public void iniciar() {
        if (MqttConfig.possuiPlaceholders()) {
            System.out.println("[MQTT] Subscriber de permanencia nao iniciado porque MqttConfig.java esta com placeholders.");
            conectado = false;
            return;
        }

        try {
            cliente = MqttConnectionFactory.criarCliente("permanencia-subscriber");
            MqttConnectionFactory.conectar(cliente).get(10, TimeUnit.SECONDS);
            cliente.subscribeWith()
                    .topicFilter(MqttConfig.TOPICO_PERMANENCIA_EVENTOS)
                    .callback(publicacao -> processarMensagem(new String(publicacao.getPayloadAsBytes(), StandardCharsets.UTF_8)))
                    .send()
                    .get(10, TimeUnit.SECONDS);
            conectado = true;
            System.out.println("[MQTT] Subscriber de permanencia inscrito em " + MqttConfig.TOPICO_PERMANENCIA_EVENTOS + ".");
        } catch (Exception e) {
            conectado = false;
            System.out.println("[MQTT] Falha ao iniciar subscriber de permanencia: " + mensagemErro(e));
        }
    }

    private void processarMensagem(String payload) {
        try {
            EventoAcesso evento = gson.fromJson(payload, EventoAcesso.class);
            if (evento == null || evento.getUsuarioId() == null) {
                System.out.println("[PERMANENCIA] Mensagem JSON invalida recebida.");
                return;
            }
            permanenciaService.registrarEvento(evento);
        } catch (JsonSyntaxException e) {
            System.out.println("[PERMANENCIA] Nao foi possivel ler o JSON recebido.");
        } catch (Exception e) {
            System.out.println("[PERMANENCIA] Erro ao registrar permanencia: " + mensagemErro(e));
        }
    }

    public CompletableFuture<Void> encerrar() {
        if (!conectado) {
            return CompletableFuture.completedFuture(null);
        }

        conectado = false;
        return cliente.disconnect()
                .thenRun(() -> System.out.println("[MQTT] Subscriber de permanencia desconectado."))
                .exceptionally(erro -> {
                    System.out.println("[MQTT] Erro ao desconectar subscriber de permanencia: " + mensagemErro(erro));
                    return null;
                });
    }

    private String mensagemErro(Throwable erro) {
        Throwable causa = erro.getCause() == null ? erro : erro.getCause();
        return causa.getMessage() == null ? causa.getClass().getSimpleName() : causa.getMessage();
    }
}
