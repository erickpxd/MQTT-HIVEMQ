package org.example.menu;

import org.example.actuator.PortaAutomatica;
import org.example.config.MqttConfig;
import org.example.controller.ControladorAcesso;
import org.example.model.ComandoPorta;
import org.example.model.RegistroPermanencia;
import org.example.model.Usuario;
import org.example.publisher.EventoPublisher;
import org.example.service.AutorizacaoService;
import org.example.service.PermanenciaService;
import org.example.service.RelatorioService;

import java.util.List;
import java.util.Scanner;

/**
 * Interface de terminal usada para controlar a simulacao.
 */
public class MenuConsole {
    private static final long DELAY_PROCESSAMENTO_MQTT_MS = 2500;

    private final Scanner scanner = new Scanner(System.in);
    private final ControladorAcesso controladorAcesso;
    private final AutorizacaoService autorizacaoService;
    private final PermanenciaService permanenciaService;
    private final RelatorioService relatorioService;
    private final EventoPublisher publisher;
    private final PortaAutomatica porta;

    /**
     * Cria o menu com as dependencias necessarias para acionar sensores,
     * porta, relatorio e publicacoes MQTT.
     *
     * @param controladorAcesso controlador dos eventos de entrada e saida
     * @param autorizacaoService servico de usuarios autorizados
     * @param permanenciaService servico de usuarios dentro do ambiente
     * @param relatorioService servico de relatorio
     * @param publisher publisher MQTT para comandos manuais
     * @param porta atuador usado como fallback local
     */
    public MenuConsole(
            ControladorAcesso controladorAcesso,
            AutorizacaoService autorizacaoService,
            PermanenciaService permanenciaService,
            RelatorioService relatorioService,
            EventoPublisher publisher,
            PortaAutomatica porta
    ) {
        this.controladorAcesso = controladorAcesso;
        this.autorizacaoService = autorizacaoService;
        this.permanenciaService = permanenciaService;
        this.relatorioService = relatorioService;
        this.publisher = publisher;
        this.porta = porta;
    }

    /**
     * Exibe o menu ate que o usuario escolha a opcao de encerramento.
     */
    public void iniciar() {
        int opcao;

        do {
            exibirMenu();
            opcao = lerOpcao();
            executarOpcao(opcao);
            aguardarProcessamentoAssincrono(opcao);
        } while (opcao != 0);
    }

    private void exibirMenu() {
        System.out.println();
        System.out.println("========================================");
        System.out.println("     CONTROLE DE ACESSO MQTT");
        System.out.println("========================================");
        System.out.println("1 - Simular entrada por cartao");
        System.out.println("2 - Simular saida por cartao");
        System.out.println("3 - Simular entrada por QR Code");
        System.out.println("4 - Simular saida por QR Code");
        System.out.println("5 - Abrir porta manualmente");
        System.out.println("6 - Fechar porta manualmente");
        System.out.println("7 - Mostrar estado da porta");
        System.out.println("8 - Mostrar usuarios autorizados");
        System.out.println("9 - Mostrar usuarios dentro do ambiente");
        System.out.println("10 - Gerar relatorio de permanencia");
        System.out.println("0 - Encerrar sistema");
        System.out.println("========================================");
        System.out.print("Escolha uma opcao: ");
    }

    private int lerOpcao() {
        String texto = scanner.nextLine().trim();

        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private void executarOpcao(int opcao) {
        switch (opcao) {
            case 1 -> controladorAcesso.simularEntradaCartao(lerUsuarioId());
            case 2 -> controladorAcesso.simularSaidaCartao(lerUsuarioId());
            case 3 -> controladorAcesso.simularEntradaQrCode(lerUsuarioId());
            case 4 -> controladorAcesso.simularSaidaQrCode(lerUsuarioId());
            case 5 -> abrirPortaManualmente();
            case 6 -> fecharPortaManualmente();
            case 7 -> mostrarEstadoPorta();
            case 8 -> mostrarUsuariosAutorizados();
            case 9 -> mostrarUsuariosDentro();
            case 10 -> gerarRelatorio();
            case 0 -> System.out.println("[SISTEMA] Encerrando sistema...");
            default -> System.out.println("[MENU] Opcao invalida. Tente novamente.");
        }
    }

    private void aguardarProcessamentoAssincrono(int opcao) {
        if (!deveAguardarProcessamento(opcao)) {
            return;
        }

        try {
            Thread.sleep(DELAY_PROCESSAMENTO_MQTT_MS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("[MENU] Pausa interrompida.");
        }
    }

    private boolean deveAguardarProcessamento(int opcao) {
        return switch (opcao) {
            case 1, 2, 3, 4, 5, 6, 7, 10 -> true;
            default -> false;
        };
    }

    private String lerUsuarioId() {
        System.out.print("Informe o identificador do usuario (ex.: USR001 ou USR999): ");
        String usuarioId = scanner.nextLine().trim().toUpperCase();

        if (usuarioId.isBlank()) {
            System.out.println("[MENU] Identificador vazio. Usando USR999 para simular acesso desconhecido.");
            return "USR999";
        }

        return usuarioId;
    }

    private void abrirPortaManualmente() {
        if (publisher.isConectado()) {
            publisher.publicarObjeto(MqttConfig.TOPICO_PORTA_COMANDO, new ComandoPorta("ABRIR", "MenuConsole"));
        } else {
            System.out.println("[MQTT] Broker indisponivel. Executando abertura local para demonstracao.");
            porta.abrir();
        }
    }

    private void fecharPortaManualmente() {
        if (publisher.isConectado()) {
            publisher.publicarObjeto(MqttConfig.TOPICO_PORTA_COMANDO, new ComandoPorta("FECHAR", "MenuConsole"));
        } else {
            System.out.println("[MQTT] Broker indisponivel. Executando fechamento local para demonstracao.");
            porta.fechar();
        }
    }

    private void mostrarEstadoPorta() {
        if (publisher.isConectado()) {
            publisher.publicarObjeto(MqttConfig.TOPICO_PORTA_COMANDO, new ComandoPorta("INFORMAR_ESTADO", "MenuConsole"));
        }
        porta.mostrarEstado();
    }

    private void mostrarUsuariosAutorizados() {
        System.out.println("========================================");
        System.out.println("        USUARIOS CADASTRADOS");
        System.out.println("========================================");

        for (Usuario usuario : autorizacaoService.listarUsuarios()) {
            String situacao = usuario.isAutorizado() ? "autorizado" : "nao autorizado";
            System.out.printf("%s - %s - %s%n", usuario.getId(), usuario.getNome(), situacao);
        }
    }

    private void mostrarUsuariosDentro() {
        List<RegistroPermanencia> registros = permanenciaService.listarUsuariosDentro();

        System.out.println("========================================");
        System.out.println("   USUARIOS DENTRO DO AMBIENTE");
        System.out.println("========================================");

        if (registros.isEmpty()) {
            System.out.println("Nenhum usuario dentro do ambiente.");
            return;
        }

        for (RegistroPermanencia registro : registros) {
            System.out.printf("%s - %s - entrada em %s%n",
                    registro.getUsuarioId(),
                    registro.getNomeUsuario(),
                    registro.getHorarioEntrada());
        }
    }

    private void gerarRelatorio() {
        String relatorio = relatorioService.gerarRelatorioTexto();
        System.out.print(relatorio);

        if (publisher.isConectado()) {
            publisher.publicarJson(MqttConfig.TOPICO_RELATORIO, relatorio);
        }
    }
}
