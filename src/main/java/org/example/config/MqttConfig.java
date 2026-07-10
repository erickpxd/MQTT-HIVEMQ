package org.example.config;

import io.github.cdimascio.dotenv.Dotenv;

public final class MqttConfig {
    private static final Dotenv DOTENV = Dotenv.configure()
            .ignoreIfMissing()
            .load();

    public static final String HOST = lerVariavel("HIVEMQ_HOST", "SEU_HOST_HIVEMQ");
    public static final int PORT = lerPorta();
    public static final String USERNAME = lerVariavel("HIVEMQ_USERNAME", "SEU_USUARIO_HIVEMQ");
    public static final String PASSWORD = lerVariavel("HIVEMQ_PASSWORD", "SUA_SENHA_HIVEMQ");

    public static final String TOPICO_EVENTOS_SENSOR = "controle-acesso/sensores/eventos";
    public static final String TOPICO_RESPOSTA_AUTORIZACAO = "controle-acesso/autorizacao/resposta";
    public static final String TOPICO_PORTA_COMANDO = "controle-acesso/porta/comando";
    public static final String TOPICO_PORTA_STATUS = "controle-acesso/porta/status";
    public static final String TOPICO_PERMANENCIA_EVENTOS = "controle-acesso/permanencia/eventos";
    public static final String TOPICO_RELATORIO = "controle-acesso/relatorio";

    private MqttConfig() {
    }

    public static boolean possuiPlaceholders() {
        return HOST.startsWith("SEU_")
                || USERNAME.startsWith("SEU_")
                || PASSWORD.startsWith("SUA_");
    }

    private static String lerVariavel(String nome, String valorPadrao) {
        String valor = DOTENV.get(nome);
        return valor == null || valor.isBlank() ? valorPadrao : valor.trim();
    }

    private static int lerPorta() {
        String valor = lerVariavel("HIVEMQ_PORT", "8883");

        try {
            return Integer.parseInt(valor);
        } catch (NumberFormatException e) {
            System.out.println("[MQTT] Porta invalida no .env. Usando porta 8883.");
            return 8883;
        }
    }
}
