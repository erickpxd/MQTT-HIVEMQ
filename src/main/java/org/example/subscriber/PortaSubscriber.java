package org.example.subscriber;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.hivemq.client.mqtt.mqtt5.Mqtt5AsyncClient;
import org.example.actuator.PortaAutomatica;
import org.example.config.MqttConfig;
import org.example.config.MqttConnectionFactory;
import org.example.model.ComandoPorta;
import org.example.publisher.EventoPublisher;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * Subscriber que recebe comandos MQTT e aciona a porta automatica.
 */
public class PortaSubscriber {
    private final Gson gson = new Gson();
    private Mqtt5AsyncClient cliente;
    private final PortaAutomatica porta;
    private final EventoPublisher publisher;
    private volatile boolean conectado;

    /**
     * Cria o subscriber responsavel pelo atuador da porta.
     *
     * @param porta atuador simulado
     * @param publisher publisher usado para enviar status da porta
     */
    public PortaSubscriber(PortaAutomatica porta, EventoPublisher publisher) {
        this.porta = porta;
        this.publisher = publisher;
    }

    /**
     * Conecta ao broker e se inscreve no topico de comandos da porta.
     */
    public void iniciar() {
        if (MqttConfig.possuiPlaceholders()) {
            System.out.println("[MQTT] Subscriber da porta nao iniciado porque MqttConfig.java esta com placeholders.");
            conectado = false;
            return;
        }

        try {
            cliente = MqttConnectionFactory.criarCliente("porta-subscriber");
            MqttConnectionFactory.conectar(cliente).get(10, TimeUnit.SECONDS);
            cliente.subscribeWith()
                    .topicFilter(MqttConfig.TOPICO_PORTA_COMANDO)
                    .callback(publicacao -> processarMensagem(new String(publicacao.getPayloadAsBytes(), StandardCharsets.UTF_8)))
                    .send()
                    .get(10, TimeUnit.SECONDS);
            conectado = true;
            System.out.println("[MQTT] Subscriber da porta inscrito em " + MqttConfig.TOPICO_PORTA_COMANDO + ".");
        } catch (Exception e) {
            conectado = false;
            System.out.println("[MQTT] Falha ao iniciar subscriber da porta: " + mensagemErro(e));
        }
    }

    private void processarMensagem(String payload) {
        try {
            ComandoPorta comando = gson.fromJson(payload, ComandoPorta.class);
            if (comando == null || comando.getComando() == null) {
                System.out.println("[ATUADOR] Comando JSON invalido recebido.");
                return;
            }

            executarComando(comando);
        } catch (JsonSyntaxException e) {
            System.out.println("[ATUADOR] Nao foi possivel ler o JSON do comando.");
        } catch (Exception e) {
            System.out.println("[ATUADOR] Erro ao executar comando: " + mensagemErro(e));
        }
    }

    private void executarComando(ComandoPorta comando) {
        String acao = comando.getComando().trim().toUpperCase();

        switch (acao) {
            case "ABRIR" -> {
                porta.abrir();
                publicarStatus();
                CompletableFuture.delayedExecutor(2, TimeUnit.SECONDS).execute(() -> {
                    porta.fechar();
                    publicarStatus();
                });
            }
            case "FECHAR" -> {
                porta.fechar();
                publicarStatus();
            }
            case "BLOQUEAR" -> {
                porta.bloquear();
                publicarStatus();
            }
            case "INFORMAR_ESTADO" -> {
                porta.mostrarEstado();
                publicarStatus();
            }
            default -> System.out.println("[ATUADOR] Comando desconhecido: " + comando.getComando());
        }
    }

    private void publicarStatus() {
        Map<String, String> status = new LinkedHashMap<>();
        status.put("estado", porta.getEstado().name());
        status.put("dataHora", LocalDateTime.now().toString());
        publisher.publicarObjeto(MqttConfig.TOPICO_PORTA_STATUS, status);
    }

    /**
     * Encerra a conexao MQTT deste subscriber.
     *
     * @return futuro concluido apos a desconexao
     */
    public CompletableFuture<Void> encerrar() {
        if (!conectado) {
            return CompletableFuture.completedFuture(null);
        }

        conectado = false;
        return cliente.disconnect()
                .thenRun(() -> System.out.println("[MQTT] Subscriber da porta desconectado."))
                .exceptionally(erro -> {
                    System.out.println("[MQTT] Erro ao desconectar subscriber da porta: " + mensagemErro(erro));
                    return null;
                });
    }

    private String mensagemErro(Throwable erro) {
        Throwable causa = erro.getCause() == null ? erro : erro.getCause();
        return causa.getMessage() == null ? causa.getClass().getSimpleName() : causa.getMessage();
    }
}
