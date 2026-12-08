package business.relatorios.exportacao;

import java.awt.Color;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

public class ExportadorPdfRelatorio extends ExportadorRelatorioTemplate {

    private FileOutputStream fos;
    private Document document;

    @Override
    protected void abrirDocumento(File arquivoDestino) throws IOException {
        try {
            this.fos = new FileOutputStream(arquivoDestino);
            this.document = new Document();
            PdfWriter.getInstance(document, fos);
            document.open();
        } catch (DocumentException e) {
            throw new IOException("Erro ao inicializar o documento PDF.", e);
        }
    }

    @Override
    protected void escreverCabecalho(String titulo, String dataEmissao, int totalRegistros) throws IOException {
        try {
            Font fontTitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, Color.BLACK);
            document.add(new Paragraph(titulo, fontTitulo));

            Font fontSub = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.DARK_GRAY);
            document.add(new Paragraph("Gerado em: " + dataEmissao + " | Total de registros: " + totalRegistros + "\n\n", fontSub));
        } catch (DocumentException e) {
            throw new IOException("Erro ao escrever cabeçalho no PDF.", e);
        }
    }

    @Override
    protected void escreverCorpo(String[] cabecalhos, List<List<String>> linhas) throws IOException {
        try {
            PdfPTable tabelaPdf = new PdfPTable(cabecalhos.length);
            tabelaPdf.setWidthPercentage(100);

            Font fontCabecalho = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE);
            for (String col : cabecalhos) {
                PdfPCell cell = new PdfPCell(new Phrase(col, fontCabecalho));
                cell.setBackgroundColor(new Color(0, 122, 255));
                cell.setPadding(6);
                tabelaPdf.addCell(cell);
            }

            Font fontCorpo = FontFactory.getFont(FontFactory.HELVETICA, 9, Color.BLACK);
            for (List<String> linha : linhas) {
                for (String valor : linha) {
                    PdfPCell cell = new PdfPCell(new Phrase(valor != null ? valor : "", fontCorpo));
                    cell.setPadding(5);
                    tabelaPdf.addCell(cell);
                }
            }

            document.add(tabelaPdf);
        } catch (DocumentException e) {
            throw new IOException("Erro ao preencher tabela no PDF.", e);
        }
    }

    @Override
    protected void escreverRodape(int totalRegistros) throws IOException {
        try {
            Font fontRodape = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 8, Color.GRAY);
            document.add(new Paragraph("\nRelatório emitido pelo sistema Loja Aluga de um Tudo.", fontRodape));
        } catch (DocumentException e) {
            throw new IOException("Erro ao escrever rodapé no PDF.", e);
        }
    }

    @Override
    protected void fecharDocumento() throws IOException {
        if (document != null && document.isOpen()) {
            document.close();
        }
        if (fos != null) {
            fos.close();
        }
    }
}