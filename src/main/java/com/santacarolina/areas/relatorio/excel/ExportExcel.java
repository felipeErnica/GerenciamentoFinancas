package com.santacarolina.areas.relatorio.excel;

import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.DirectoryNotEmptyException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.TextStyle;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import com.santacarolina.areas.relatorio.FormModel;
import com.santacarolina.exceptions.FetchFailException;
import com.santacarolina.model.DocumentoFiscal;
import com.santacarolina.model.ProdutoDuplicata;
import com.santacarolina.util.OptionDialog;
import com.santacarolina.util.PathResolver;

public class ExportExcel {

    public static void exportToExcel(FormModel model) throws IOException, FetchFailException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Locale localizacaoPt = Locale.of("pt", "BR");
            String mesInicial = model.getDataInicio().getMonth().getDisplayName(TextStyle.SHORT, localizacaoPt) + " " + model.getDataInicio().getYear();
            String mesFinal = model.getDataFim().getMonth().getDisplayName(TextStyle.SHORT, localizacaoPt) + " " + model.getDataFim().getYear();
            String dataRelatorio = mesInicial.toUpperCase(localizacaoPt) + " - " + mesFinal.toUpperCase(localizacaoPt);
            String nomeArquivo;

            if (model.getTipoRelatorio() == FormModel.TipoRelatorio.PAGAMENTO) {
                List<ProdutoDuplicata> listaRelatorio = model.getListaPagamentos();
                Collections.sort(listaRelatorio, Comparator.comparing(ProdutoDuplicata::getDataVencimento));
                PlanilhaRelatorio.main(workbook, listaRelatorio);
                PlanilhaProdutos.criaPlanilha(workbook, listaRelatorio);
                nomeArquivo = "RELATÓRIO DE PAGAMENTOS " + dataRelatorio + ".xlsx";
            } else {
                List<DocumentoFiscal> listaDocumentos = model.getListaDocumentos();
                Collections.sort(listaDocumentos, Comparator.comparing(DocumentoFiscal::getDataEmissao));
                PlanilhaDocumentos.criaPlanilha(workbook, listaDocumentos);
                nomeArquivo = "RELATÓRIO DE DOCUMENTOS " + dataRelatorio + ".xlsx";
            }

            Path caminho = Path.of(PathResolver.toLocalPath(model.getCaminho()), nomeArquivo);

            try {
                Files.deleteIfExists(caminho);
            } catch (SecurityException | DirectoryNotEmptyException e) {
                String message = String.format("""
                    Não foi possível criar o arquivo %s!
                    Verifique se um arquivo de mesmo nome não está aberto!""", nomeArquivo);
                OptionDialog.showErrorDialog(message, "ERRO: Criação do arquivo falhou!");
                throw new IOException(e);
            }

            try (FileOutputStream excelFile = new FileOutputStream(caminho.toFile())) {
                workbook.write(excelFile);
            }
        }
    }

}
