package com.santacarolina.areas.relatorio.excel;

import java.util.List;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;

import com.santacarolina.model.DocumentoFiscal;

/**
 * Classe utilitária para geração de planilha Excel contendo dados de documentos fiscais
 * 
 * Estrutura:
 * - Criação de sheet com cabeçalho estilizado
 * - Formatação condicional de dados (data, moeda)
 * - Tratamento de valores nulos
 * - Autoajuste de largura de colunas
 */
public class PlanilhaDocumentos {

    private static String[] nomeColunas = {
        "Data de Emissão",
        "Pasta Contábil",
        "Tipo de Documento",
        "Núm. do Documento",
        "Fluxo de Caixa",
        "Emitente",
        "Valor do Documento"
    };

    /**
     * Gera uma planilha Excel com dados de documentos fiscais
     * 
     * @param workbook Workbook onde a planilha será criada
     * @param listaDocumentos Lista de documentos fiscais a serem exportados
     */
    public static void criaPlanilha(Workbook workbook, List<DocumentoFiscal> listaDocumentos) {
        
        Sheet sheet = workbook.createSheet("Documentos Fiscais");
        Row header = sheet.createRow(0);

        // Estilo do cabeçalho: cinza escuro, centralizado, com bordas
        CellStyle headerStyle = workbook.createCellStyle();
        headerStyle.setFillForegroundColor(IndexedColors.GREY_40_PERCENT.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);
        headerStyle.setBorderTop(BorderStyle.THIN);
        headerStyle.setBorderLeft(BorderStyle.THIN);
        headerStyle.setBorderRight(BorderStyle.THIN);
        headerStyle.setBorderBottom(BorderStyle.THIN);

        sheet.createFreezePane(0, 1, 0, 1);

        // Preenchimento do cabeçalho com os nomes das colunas e aplicação do estilo
        for (int coluna = 0; coluna < nomeColunas.length; coluna++) {
            Cell cell = header.createCell(coluna);
            cell.setCellValue(nomeColunas[coluna]);
            cell.setCellStyle(headerStyle);
        }

        // Estilo base para células comuns
        CellStyle cellStyle = workbook.createCellStyle();
        cellStyle.setAlignment(HorizontalAlignment.CENTER);
        cellStyle.setBorderTop(BorderStyle.THIN);
        cellStyle.setBorderLeft(BorderStyle.THIN);
        cellStyle.setBorderRight(BorderStyle.THIN);
        cellStyle.setBorderBottom(BorderStyle.THIN);

        short dataFormat = workbook.getCreationHelper().createDataFormat().getFormat("dd/mm/yyyy");
        CellStyle dataStyle = workbook.createCellStyle();
        dataStyle.cloneStyleFrom(cellStyle);
        dataStyle.setDataFormat(dataFormat);

        CellStyle currencyStyle = workbook.createCellStyle();
        currencyStyle.cloneStyleFrom(cellStyle);
        currencyStyle.setAlignment(HorizontalAlignment.LEFT); 
        currencyStyle.setDataFormat((short) 7); // Formato interno 7 do Excel para moeda

        int linha = 1; // Começa após o cabeçalho

        for (DocumentoFiscal documentoFiscal : listaDocumentos) {
            preencheLinhas(linha, documentoFiscal, sheet, cellStyle, dataStyle, currencyStyle);
            linha++;
        }

        // Ajuste automático da largura das colunas após preenchimento
        for (int coluna = 0; coluna < nomeColunas.length; coluna++) {
            sheet.autoSizeColumn(coluna);
        }
    }

    /**
     * Preenche uma linha da planilha com dados de um documento fiscal
     * 
     * @param linha Número da linha a ser preenchida
     * @param doc Documento fiscal com os dados
     * @param sheet Planilha onde a linha será criada
     * @param style Estilos a serem aplicados (cellStyle, dataStyle, currencyStyle)
     */
    private static void preencheLinhas(int linha, DocumentoFiscal doc, Sheet sheet, CellStyle... style) {
        CellStyle cellStyle = style[0];
        CellStyle dataStyle = style[1];
        CellStyle currencyStyle = style[2];

        Row row = sheet.createRow(linha);

        // Criação de células com tratamento de valores nulos
        Cell data = row.createCell(0);
        Cell pasta = row.createCell(1);
        Cell tipoDoc = row.createCell(2);
        Cell numDoc = row.createCell(3);
        Cell fluxo = row.createCell(4);
        Cell emissor = row.createCell(5);
        Cell valor = row.createCell(6);

        // Preenchimento com dados do documento fiscal
        data.setCellValue(doc.getDataEmissao());
        pasta.setCellValue(doc.getPasta() != null ? doc.getPasta().getNome() : null);
        tipoDoc.setCellValue(doc.getTipoDoc() != null ? doc.getTipoDoc().toString() : null);
        numDoc.setCellValue(doc.getNumDoc() != null ? doc.getNumDoc().toString() : null);
        fluxo.setCellValue(doc.getFluxoCaixa() != null ? doc.getFluxoCaixa().toString() : null);
        emissor.setCellValue(doc.getEmissor() != null ? doc.getEmissor().getNome() : null);
        valor.setCellValue(doc.getValor());

        // Aplicação de estilos específicos por tipo de dado
        data.setCellStyle(dataStyle);
        pasta.setCellStyle(cellStyle);
        tipoDoc.setCellStyle(cellStyle);
        numDoc.setCellStyle(cellStyle);
        emissor.setCellStyle(cellStyle);
        fluxo.setCellStyle(currencyStyle);
        valor.setCellStyle(currencyStyle);
    }
}
