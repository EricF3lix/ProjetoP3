package business.relatorios.exportacao;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

public abstract class ExportadorRelatorioTemplate {

    private static final ZoneId FUSO_HORARIO = ZoneId.of("America/Recife");
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public final void exportar(File arquivoDestino, String titulo, String[] cabecalhos, List<List<String>> linhas)
            throws IOException {
        validarDados(arquivoDestino, cabecalhos, linhas);
        String dataEmissao = LocalDate.now(FUSO_HORARIO).format(FORMATO_DATA);

        abrirDocumento(arquivoDestino);
        try {
            escreverCabecalho(titulo, dataEmissao, linhas.size());
            escreverCorpo(cabecalhos, linhas);
            escreverRodape(linhas.size());
        } finally {
            fecharDocumento();
        }
    }

    private void validarDados(File arquivo, String[] cabecalhos, List<List<String>> linhas) {
        if (arquivo == null) {
            throw new IllegalArgumentException("Arquivo de destino inválido.");
        }
        if (cabecalhos == null || cabecalhos.length == 0 || linhas == null) {
            throw new IllegalArgumentException("Não há dados válidos para exportar.");
        }
    }

    protected abstract void abrirDocumento(File arquivoDestino) throws IOException;

    protected abstract void escreverCabecalho(String titulo, String dataEmissao, int totalRegistros) throws IOException;

    protected abstract void escreverCorpo(String[] cabecalhos, List<List<String>> linhas) throws IOException;

    protected abstract void fecharDocumento() throws IOException;

    protected void escreverRodape(int totalRegistros) throws IOException {
    }
}