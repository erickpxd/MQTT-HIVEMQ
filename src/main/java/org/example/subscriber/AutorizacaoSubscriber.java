package org.example.subscriber;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.hivemq.client.mqtt.mqtt5.Mqtt5AsyncClient;
import org.example.config.MqttConfig;
import org.example.config.MqttConnectionFactory;
import org.example.model.ComandoPorta;
import org.example.model.EventoAcesso;
import org.example.model.RespostaAutorizacao;
import org.example.publisher.EventoPublisher;
import org.example.service.AutorizacaoService;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * Subscriber que consome eventos dos sensores e decide se o acesso sera permitido.
 */
public class AutorizacaoSubscriber {
    private final Gson gson = new Gson();
    private Mqtt5AsyncClient cliente;
    private final AutorizacaoService autorizacaoService;
    private final EventoPublisher publisher;
    private volatile boolean conectado;

    /**
     * Cria o subscriber de autorizacao.
     *
     * @param autorizacaoService servico que valida usuarios e regras de acesso
     * @param publisher publisher usado para responder e comandar a porta
     */
    public AutorizacaoSubscriber(AutorizacaoService autorizacaoService, EventoPublisher publisher) {
        this.autorizacaoService = autorizacaoService;
        this.publisher = publisher;
    }

    /**
     * Conecta ao broker e se inscreve no topico de eventos dos sensores.
     */
    public void iniciar() {
        if (MqttConfig.possuiPlaceholders()) {
            System.out.println("[MQTT] Subscriber de autorizacao nao iniciado porque MqttConfig.java esta com placeholders.");
            conectado = false;
            return;
        }

        try {
            cliente = MqttConnectionFactory.criarCliente("autorizacao-subscriber");
            MqttConnectionFactory.conectar(cliente).get(10, TimeUnit.SECONDS);
            cliente.subscribeWith()
                    .topicFilter(MqttConfig.TOPICO_EVENTOS_SENSOR)
                    .callback(publicacao -> processarMensagem(new String(publicacao.getPayloadAsBytes(), StandardCharsets.UTF_8)))
                    .send()
                    .get(10, TimeUnit.SECONDS);
            conectado = true;
            System.out.println("[MQTT] Subscriber de autorizacao inscrito em " + MqttConfig.TOPICO_EVENTOS_SENSOR + ".");
        } catch (Exception e) {
            conectado = false;
            System.out.println("[MQTT] Falha ao iniciar subscriber de autorizacao: " + mensagemErro(e));
        }
    }

    private void processarMensagem(String payload) {
        try {
            EventoAcesso evento = gson.fromJson(payload, EventoAcesso.class);

            if (evento == null || evento.getUsuarioId() == null || evento.getTipoEvento() == null) {
                System.out.println("[AUTORIZACAO] Mensagem JSON invalida recebida.");
                return;
            }

            AutorizacaoService.ResultadoAutorizacao resultado = autorizacaoService.avaliar(evento);
            RespostaAutorizacao resposta = new RespostaAutorizacao(
                    evento.getUsuarioId(),
                    resultado.getNomeUsuario(),
                    evento.getTipoEvento(),
                    resultado.isAutorizado(),
                    resultado.getMensagem()
            );

            if (resultado.isAutorizado()) {
                System.out.println("[AUTORIZACAO] " + resultado.getMensagem());
                publisher.publicarObjeto(MqttConfig.TOPICO_RESPOSTA_AUTORIZACAO, resposta);
                publisher.publicarObjeto(MqttConfig.TOPICO_PORTA_COMANDO, new ComandoPorta("ABRIR", "AutorizacaoSubscriber"));
                publisher.publicarObjeto(MqttConfig.TOPICO_PERMANENCIA_EVENTOS, evento);
            } else {
                System.out.println("[AUTORIZACAO] " + resultado.getMensagem());
                System.out.println("[ACESSO] Acesso negado.");
                publisher.publicarObjeto(MqttConfig.TOPICO_RESPOSTA_AUTORIZACAO, resposta);
                publisher.publicarObjeto(MqttConfig.TOPICO_PORTA_COMANDO, new ComandoPorta("BLOQUEAR", "AutorizacaoSubscriber"));
            }
        } catch (JsonSyntaxException e) {
            System.out.println("[AUTORIZACAO] Nao foi possivel ler o JSON recebido.");
        } catch (Exception e) {
            System.out.println("[AUTORIZACAO] Erro ao processar evento: " + mensagemErro(e));
        }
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
                .thenRun(() -> System.out.println("[MQTT] Subscriber de autorizacao desconectado."))
                .exceptionally(erro -> {
                    System.out.println("[MQTT] Erro ao desconectar subscriber de autorizacao: " + mensagemErro(erro));
                    return null;
                });
    }

    private String mensagemErro(Throwable erro) {
        Throwable causa = erro.getCause() == null ? erro : erro.getCause();
        return causa.getMessage() == null ? causa.getClass().getSimpleName() : causa.getMessage();
    }
}
