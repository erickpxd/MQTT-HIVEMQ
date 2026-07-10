package org.example.service;

import org.example.model.RegistroPermanencia;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class RelatorioService {
    private static final DateTimeFormatter FORMATADOR = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private final PermanenciaService permanenciaService;

    public RelatorioService(PermanenciaService permanenciaService) {
        this.permanenciaService = permanenciaService;
    }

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
