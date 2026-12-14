package com.santacarolina.areas.relatorio.excel;

import java.util.List;
import java.time.LocalDate;

import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;

import com.santacarolina.model.ProdutoDuplicata;

public class PlanilhaProdutos {

    private static String[] nomeColunas = {
        "Data de Pagamento",
        "Data de Emissão",
        "Pasta Contábil",
        "Fluxo de Caixa",
        "Classificação Contábil",
        "Tipo de Documento",
        "Núm. de Documento",
        "Núm. da Parcela",
        "Emitente",
        "Descrição",
        "Valor Total"
    };

    public static void criaPlanilha(Workbook workbook, List<ProdutoDuplicata> listaRelatorio) {
        Sheet sheet = workbook.createSheet("Produtos e Serviços");

        Row header = sheet.createRow(0);

        CellStyle headerStyle = workbook.createCellStyle();
        headerStyle.setFillForegroundColor(IndexedColors.GREY_40_PERCENT.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);
        headerStyle.setBorderTop(BorderStyle.THIN);
        headerStyle.setBorderLeft(BorderStyle.THIN);
        headerStyle.setBorderRight(BorderStyle.THIN);
        headerStyle.setBorderBottom(BorderStyle.THIN);

        sheet.createFreezePane(0, 1, 0, 1);

        for (int coluna = 0; coluna < nomeColunas.length; coluna++) {
            Cell cell = header.createCell(coluna);
            cell.setCellValue(nomeColunas[coluna]);
            cell.setCellStyle(headerStyle);
        }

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
        currencyStyle.setDataFormat((short) 7);

        for (int linha = 0; linha < listaRelatorio.size(); linha++) {
            preencheLinhas(linha, listaRelatorio.get(linha), sheet, cellStyle, dataStyle, currencyStyle);
        }

        for (int coluna = 0; coluna < nomeColunas.length; coluna++) sheet.autoSizeColumn(coluna);

    }

    private static void preencheLinhas(int linha, ProdutoDuplicata produtoDuplicata, Sheet sheet, CellStyle... style) {

        CellStyle cellStyle = style[0];
        CellStyle dataStyle = style[1];
        CellStyle currencyStyle = style[2];

        Row row = sheet.createRow(linha + 1);

        Object[] valueArray = {
            produtoDuplicata.getDataVencimento(),
            produtoDuplicata.getDataEmissao(),
            produtoDuplicata.getNomePasta(),
            produtoDuplicata.getFluxoCaixa() != null ? produtoDuplicata.getFluxoCaixa().toString() : null,
            produtoDuplicata.getNomeClassificacao(),
            produtoDuplicata.getTipoDocumento(),
            produtoDuplicata.getNumDoc(),
            produtoDuplicata.getNumDup(),
            produtoDuplicata.getNomeEmissor(),
            produtoDuplicata.getProduto().getDescricao(),
            produtoDuplicata.getProduto().getValorTotal(),
        };

        for (int i = 0; i < valueArray.length; i++) {
            Cell newCell = row.createCell(i);
            Object value = valueArray[i];

            if (value instanceof String) {
                newCell.setCellValue((String) value);
                newCell.setCellStyle(cellStyle);
            } else if (value instanceof Long) {
                newCell.setCellValue((Long) value);
                newCell.setCellStyle(cellStyle);
            } else if (value instanceof Integer) {
                newCell.setCellValue((Integer) value);
                newCell.setCellStyle(cellStyle);
            } else if (value instanceof LocalDate ) {
                newCell.setCellValue((LocalDate) value);
                newCell.setCellStyle(dataStyle);
            } else if (value instanceof Double ) {
                newCell.setCellValue((double) value);
                newCell.setCellStyle(currencyStyle);
            } else if (value == null) {
                newCell.setCellStyle(cellStyle);
            }
        };

    }
}
