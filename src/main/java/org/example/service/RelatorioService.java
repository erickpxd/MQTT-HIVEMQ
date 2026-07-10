package org.example.service;

import org.example.model.RegistroPermanencia;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Servico responsavel por montar o relatorio textual de permanencia.
 */
public class RelatorioService {
    private static final DateTimeFormatter FORMATADOR = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private final PermanenciaService permanenciaService;

    /**
     * Cria o servico com acesso aos registros de permanencia.
     *
     * @param permanenciaService servico que mantem registros em memoria
     */
    public RelatorioService(PermanenciaService permanenciaService) {
        this.permanenciaService = permanenciaService;
    }

    /**
     * Gera um relatorio contendo usuario, entrada, saida, duracao e situacao.
     *
     * @return relatorio formatado para exibicao no terminal
     */
    public String gerarRelatorioTexto() {
        List<RegistroPermanencia> registros = permanenciaService.gerarRelatorio();
        StringBuilder relatorio = new StringBuilder();

        relatorio.append("========================================\n");
        relatorio.append("      RELATORIO DE PERMANENCIA\n");
        relatorio.append("========================================\n");

        if (registros.isEmpty()) {
            relatorio.append("Nenhum registro de permanencia encontrado.\n");
            return relatorio.toString();
        }

        for (RegistroPermanencia registro : registros) {
            relatorio.append("Usuario ID: ").append(registro.getUsuarioId()).append('\n');
            relatorio.append("Nome: ").append(registro.getNomeUsuario()).append('\n');
            relatorio.append("Entrada: ").append(FORMATADOR.format(registro.getHorarioEntrada())).append('\n');
            relatorio.append("Saida: ").append(registro.getHorarioSaida() == null ? "-" : FORMATADOR.format(registro.getHorarioSaida())).append('\n');
            relatorio.append("Tempo total: ").append(PermanenciaService.formatarDuracao(registro.calcularTempoPermanencia())).append('\n');
            relatorio.append("Situacao atual: ").append(registro.getSituacaoAtual()).append('\n');
            relatorio.append("----------------------------------------\n");
        }

        return relatorio.toString();
    }
}
