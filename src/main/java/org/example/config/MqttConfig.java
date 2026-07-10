package org.example.config;

import io.github.cdimascio.dotenv.Dotenv;

/**
 * Centraliza as configuracoes de conexao MQTT e os topicos usados pela simulacao.
 *
 * <p>As credenciais sao carregadas do arquivo {@code .env}. Quando alguma
 * variavel nao existe, a classe mantem placeholders para evitar credenciais
 * reais no codigo-fonte.</p>
 */
public final class MqttConfig {
    private static final Dotenv DOTENV = Dotenv.configure()
            .ignoreIfMissing()
            .load();

    /** Host do broker MQTT carregado do arquivo .env. */
    public static final String HOST = lerVariavel("HIVEMQ_HOST", "SEU_HOST_HIVEMQ");

    /** Porta segura do broker MQTT. */
    public static final int PORT = lerPorta();

    /** Usuario usado na autenticacao MQTT. */
    public static final String USERNAME = lerVariavel("HIVEMQ_USERNAME", "SEU_USUARIO_HIVEMQ");

    /** Senha usada na autenticacao MQTT. */
    public static final String PASSWORD = lerVariavel("HIVEMQ_PASSWORD", "SUA_SENHA_HIVEMQ");

    /** Topico onde o controlador publica eventos gerados pelos sensores. */
    public static final String TOPICO_EVENTOS_SENSOR = "controle-acesso/sensores/eventos";

    /** Topico onde o subscriber publica respostas de autorizacao. */
    public static final String TOPICO_RESPOSTA_AUTORIZACAO = "controle-acesso/autorizacao/resposta";

    /** Topico usado para enviar comandos ao atuador da porta. */
    public static final String TOPICO_PORTA_COMANDO = "controle-acesso/porta/comando";

    /** Topico usado para publicar o estado atual da porta. */
    public static final String TOPICO_PORTA_STATUS = "controle-acesso/porta/status";

    /** Topico onde eventos autorizados sao enviados para calculo de permanencia. */
    public static final String TOPICO_PERMANENCIA_EVENTOS = "controle-acesso/permanencia/eventos";

    /** Topico usado para publicar o relatorio textual da simulacao. */
    public static final String TOPICO_RELATORIO = "controle-acesso/relatorio";

    private MqttConfig() {
    }

    /**
     * Indica se ainda existem placeholders no lugar das credenciais reais.
     *
     * @return {@code true} quando host, usuario ou senha ainda nao foram configurados
     */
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
