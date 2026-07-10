package org.example;

import org.example.actuator.PortaAutomatica;
import org.example.controller.ControladorAcesso;
import org.example.menu.MenuConsole;
import org.example.publisher.EventoPublisher;
import org.example.service.AutorizacaoService;
import org.example.service.PermanenciaService;
import org.example.service.RelatorioService;
import org.example.subscriber.AutorizacaoSubscriber;
import org.example.subscriber.PermanenciaSubscriber;
import org.example.subscriber.PortaSubscriber;

import java.util.concurrent.CompletableFuture;

/**
 * Ponto de entrada da aplicacao de controle de acesso da academia.
 *
 * <p>Esta classe instancia os servicos em memoria, configura os publishers e
 * subscribers MQTT, inicializa o menu de terminal e encerra as conexoes ao
 * finalizar a simulacao.</p>
 */
public class Main {
    private Main() {
    }

    /**
     * Inicializa o sistema e mantem o menu ativo ate o usuario escolher sair.
     *
     * @param args argumentos de linha de comando nao utilizados
     */
    public static void main(String[] args) {
        PermanenciaService permanenciaService = new PermanenciaService();
        AutorizacaoService autorizacaoService = new AutorizacaoService(permanenciaService);
        RelatorioService relatorioService = new RelatorioService(permanenciaService);
        PortaAutomatica porta = new PortaAutomatica();
        EventoPublisher publisher = new EventoPublisher();

        AutorizacaoSubscriber autorizacaoSubscriber = new AutorizacaoSubscriber(autorizacaoService, publisher);
        PermanenciaSubscriber permanenciaSubscriber = new PermanenciaSubscriber(permanenciaService);
        PortaSubscriber portaSubscriber = new PortaSubscriber(porta, publisher);

        ControladorAcesso controladorAcesso = new ControladorAcesso(autorizacaoService, publisher);
        MenuConsole menu = new MenuConsole(
                controladorAcesso,
                autorizacaoService,
                permanenciaService,
                relatorioService,
                publisher,
                porta
        );

        try {
            publisher.iniciar();
            autorizacaoSubscriber.iniciar();
            permanenciaSubscriber.iniciar();
            portaSubscriber.iniciar();

            menu.iniciar();
        } finally {
            CompletableFuture.allOf(
                    autorizacaoSubscriber.encerrar(),
                    permanenciaSubscriber.encerrar(),
                    portaSubscriber.encerrar(),
                    publisher.encerrar()
            ).join();
        }
    }
}
