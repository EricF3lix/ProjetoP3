package business.relatorios.exportacao;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class ExportadorCsvRelatorio extends ExportadorRelatorioTemplate {

    private BufferedWriter writer;

    @Override
    protected void abrirDocumento(File arquivoDestino) throws IOException {
        this.writer = new BufferedWriter(new FileWriter(arquivoDestino, StandardCharsets.UTF_8));
    }

    @Override
    protected void escreverCabecalho(String titulo, String dataEmissao, int totalRegistros) throws IOException {
        writer.write("# " + titulo + " | Gerado em: " + dataEmissao);
        writer.newLine();
    }

    @Override
    protected void escreverCorpo(String[] cabecalhos, List<List<String>> linhas) throws IOException {
        writer.write(String.join(";", cabecalhos));
        writer.newLine();

        for (List<String> linha : linhas) {
            List<String> linhaSanitizada = linha.stream()
                    .map(valor -> valor != null ? valor.replace(";", ",") : "")
                    .toList();
            writer.write(String.join(";", linhaSanitizada));
            writer.newLine();
        }
    }

    @Override
    protected void escreverRodape(int totalRegistros) throws IOException {
        writer.write("# Total de registros: " + totalRegistros);
        writer.newLine();
    }

    @Override
    protected void fecharDocumento() throws IOException {
        if (writer != null) {
            writer.close();
        }
    }
}