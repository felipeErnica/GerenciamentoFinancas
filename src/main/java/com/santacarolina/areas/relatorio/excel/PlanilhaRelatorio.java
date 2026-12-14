package com.santacarolina.areas.relatorio.excel;

import java.time.Month;
import java.time.format.TextStyle;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.BorderExtent;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.ss.util.PropertyTemplate;

import com.santacarolina.enums.FluxoCaixa;
import com.santacarolina.model.ProdutoDuplicata;
import com.santacarolina.util.StringConversor;

public class PlanilhaRelatorio {

    private static List<ProdutoDuplicata> listaRelatorio;
    private static Sheet sheet;
    private static Map<String, Integer> mapaColuna = new HashMap<>();
    private static Workbook workbook;
    private static int linha;
    private static CellStyle totalStyle;

    public static void main(Workbook workbook, List<ProdutoDuplicata> listaRelatorio) {
        PlanilhaRelatorio.workbook = workbook;
        PlanilhaRelatorio.listaRelatorio = listaRelatorio;
        
        totalStyle = workbook.createCellStyle();
        totalStyle.setFillForegroundColor(IndexedColors.WHITE.getIndex());
        totalStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        criaPlanilha();
    }

    private static void criaPlanilha() {
        sheet = workbook.createSheet("Relatório de Caixa");
        sheet.createFreezePane(0, 1, 0, 1);
        criaColunas();
        criaLinhasPasta();
    }

    private static void criaColunas() {
        int coluna = 1;

        Row linhaMes = sheet.createRow(0);
        linhaMes.setHeight((short) 600);

        Map<Integer, List<ProdutoDuplicata>> mapaPorAno = listaRelatorio.stream()
            .filter(prodDup -> prodDup.getDataVencimento() != null)
            .collect(Collectors.groupingBy(prodDup -> prodDup.getDataVencimento().getYear()));

        Font font = workbook.createFont();
        font.setBold(true);

        CellStyle style = workbook.createCellStyle();
        style.setFillForegroundColor(IndexedColors.LIGHT_TURQUOISE1.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setFont(font);

        for (int ano : mapaPorAno.keySet()) {
            List<ProdutoDuplicata> listaAno = mapaPorAno.getOrDefault(ano, Collections.emptyList());

            Map<Month, List<ProdutoDuplicata>> mapaPorMes = listaAno.stream()
                .filter(prodDup -> prodDup.getDataVencimento() != null)
                .collect(Collectors.groupingBy(prodDup -> prodDup.getDataVencimento().getMonth()));

            for (Month month : mapaPorMes.keySet().stream().sorted().toList()) {
                Cell cellMes = linhaMes.createCell(coluna);
                String nomeColuna = month.getDisplayName(TextStyle.SHORT_STANDALONE, Locale.of("pt", "BR")) + "  " + ano;
                cellMes.setCellValue(nomeColuna);
                cellMes.setCellStyle(style);
                mapaColuna.put(nomeColuna, coluna);
                coluna++;
            }
        }

        Cell colunaTotal = linhaMes.createCell(coluna);
        colunaTotal.setCellValue("Total Geral");
        colunaTotal.setCellStyle(style);

        PropertyTemplate bordasCabecalho = new PropertyTemplate();
        bordasCabecalho.drawBorders(new CellRangeAddress(0, 0, 0, mapaColuna.size() + 1), 
            BorderStyle.MEDIUM, 
            BorderExtent.OUTSIDE);
        bordasCabecalho.applyBorders(sheet);

    }

    private static void criaLinhasPasta() {

        Map<String, List<ProdutoDuplicata>> mapaPorPasta = listaRelatorio.stream()
            .filter(prod -> prod.getProduto().getDocumento() != null)
            .filter(prod -> prod.getProduto().getDocumento().getPasta() != null)
            .collect(Collectors.groupingBy(prod -> prod.getNomePasta()));

        linha = 1;

        Font font = workbook.createFont();
        font.setBold(true);

        CellStyle style = workbook.createCellStyle();
        style.setFillForegroundColor(IndexedColors.LIGHT_TURQUOISE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setFont(font);

        for (String pasta : mapaPorPasta.keySet()) {
            List<ProdutoDuplicata> listaPasta = mapaPorPasta.getOrDefault(pasta, Collections.emptyList());
            Row linhaPasta = sheet.createRow(linha);
            Cell cellPasta = linhaPasta.createCell(0);
            cellPasta.setCellValue(pasta);
            cellPasta.setCellStyle(style);

            for (int coluna = 1; coluna <= mapaColuna.size() + 1; coluna++) {
                Cell celulaPintada = linhaPasta.createCell(coluna);
                celulaPintada.setCellStyle(style);
            }

            linha++;
            criaLinhasFluxo(listaPasta);
            criaLinhaTotalPasta(listaPasta, pasta);
        }

        Font fontTotal = workbook.createFont();
        fontTotal.setBold(true);

        CellStyle styleTotalGeral = workbook.createCellStyle();
        styleTotalGeral.cloneStyleFrom(totalStyle);
        styleTotalGeral.setFont(fontTotal);

        Row linhaTotal = sheet.createRow(linha);
        Cell celulaTotal = linhaTotal.createCell(0);
        celulaTotal.setCellValue("Total Geral");
        celulaTotal.setCellStyle(styleTotalGeral);
        preencheValores(listaRelatorio, linhaTotal, totalStyle);

        for (int coluna = 0; coluna <= mapaColuna.size() + 1; coluna++) sheet.autoSizeColumn(coluna);

        PropertyTemplate bordasLinhas = new PropertyTemplate();
        bordasLinhas.drawBorders(new CellRangeAddress(1, linha, 0, mapaColuna.size() + 1),
            BorderStyle.THIN, 
            BorderExtent.INSIDE_HORIZONTAL);

        PropertyTemplate bordaContorno = new PropertyTemplate();
        bordaContorno.drawBorders(new CellRangeAddress(1, linha, 0, mapaColuna.size() + 1 ),
            BorderStyle.MEDIUM, 
            BorderExtent.OUTSIDE);

        bordasLinhas.applyBorders(sheet);
        bordaContorno.applyBorders(sheet);
    }

    private static void criaLinhasFluxo(List<ProdutoDuplicata> listaPasta) {

        Map<FluxoCaixa, List<ProdutoDuplicata>> mapaPorFluxo = listaPasta.stream()
            .filter(prod -> prod.getProduto().getClassificacao() != null)
            .filter(prod -> prod.getProduto().getClassificacao().getCategoria() != null)
            .collect(Collectors.groupingBy(prod -> prod.getProduto().getClassificacao().getCategoria().getFluxoCaixa()));

        List<FluxoCaixa> setFluxo = mapaPorFluxo.keySet().stream()
            .sorted(Comparator.comparing(fluxo -> fluxo.getValue()))
            .toList();

        Font fontCell = workbook.createFont();
        fontCell.setBold(true);
        
        CellStyle style = workbook.createCellStyle();
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setFont(fontCell);

        CellStyle commonStyle = workbook.createCellStyle();
        commonStyle.setAlignment(HorizontalAlignment.LEFT);
        commonStyle.setFillForegroundColor(IndexedColors.WHITE1.getIndex());
        commonStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        for (FluxoCaixa fluxo : setFluxo) {
            List<ProdutoDuplicata> listaFluxo = mapaPorFluxo.getOrDefault(fluxo, Collections.emptyList());
            String nomeFluxo = fluxo.getNome();
            
            Font font = workbook.createFont();
            CellStyle valorStyle = workbook.createCellStyle();

            if (fluxo == FluxoCaixa.RECEITA || fluxo == FluxoCaixa.VENDA_PATRIMONIO) {
                font.setColor(IndexedColors.LIGHT_BLUE.getIndex());
                valorStyle.cloneStyleFrom(commonStyle);
                valorStyle.setFont(font);
            } else {
                font.setColor(IndexedColors.RED.getIndex());
                valorStyle.cloneStyleFrom(commonStyle);
                valorStyle.setFont(font);
            }

            Row linhaFluxo = sheet.createRow(linha);
            Cell cellFluxo = linhaFluxo.createCell(0);
            cellFluxo.setCellValue(StringUtils.leftPad(nomeFluxo, nomeFluxo.length() + 8));
            cellFluxo.setCellStyle(style);

            for (int coluna = 1; coluna <= mapaColuna.size() + 1; coluna++) {
                Cell celulaColorida = linhaFluxo.createCell(coluna);
                celulaColorida.setCellStyle(style);
            } 

            linha++;
            criarLinhasClassificacao(listaFluxo, valorStyle);
            criaLinhaTotalFluxo(listaFluxo, nomeFluxo);

       }

     }

    private static void criarLinhasClassificacao(List<ProdutoDuplicata> listaFluxo, CellStyle valorStyle) {
        Map<String, List<ProdutoDuplicata>> mapaPorClassificacao = listaFluxo.stream()
            .filter(prod -> !StringUtils.isBlank(prod.getNomeClassificacao()))
            .collect(Collectors.groupingBy(prod -> prod.getNomeClassificacao()));


        List<String> classificacaoSet = mapaPorClassificacao.keySet().stream()
            .sorted()
            .peek(classificacao -> System.out.println(classificacao))
            .toList();

        classificacaoSet.forEach(classificacao -> System.out.println(classificacao));

        for (String classificacao : classificacaoSet) {
            Row linhaClassificacao = sheet.createRow(linha);
            Cell cellClassificacao = linhaClassificacao.createCell(0);
            cellClassificacao.setCellValue(StringUtils.leftPad(classificacao, classificacao.length() + 16));
            List<ProdutoDuplicata> listaValores = mapaPorClassificacao.getOrDefault(classificacao, Collections.emptyList());
            preencheValores(listaValores, linhaClassificacao, valorStyle);
            linha++;
        }
     }

    private static void preencheValores(List<ProdutoDuplicata> listaValores, Row linhaValores, CellStyle style) {
        Map<Integer,List<ProdutoDuplicata>> mapaAno = listaValores.stream()
            .filter(prodDup -> prodDup.getDataVencimento() != null)
            .collect(Collectors.groupingBy(prodDup -> prodDup.getDataVencimento().getYear()));

        for (int ano : mapaAno.keySet()) {
            List<ProdutoDuplicata> listaAno = mapaAno.getOrDefault(ano, Collections.emptyList());
            Map<Month, List<ProdutoDuplicata>> mapaPorMes = listaAno.stream()
                .collect(Collectors.groupingBy(prodDup -> prodDup.getDataVencimento().getMonth()));

            for (Month mes : mapaPorMes.keySet()) {
                List<ProdutoDuplicata> listaMes = mapaPorMes.getOrDefault(mes, Collections.emptyList());
                double somaMes = listaMes.stream()
                    .mapToDouble(prodDup -> prodDup.getProduto().getValorTotal())
                    .sum();

                String nomeColuna = mes.getDisplayName(TextStyle.SHORT_STANDALONE, Locale.of("pt", "BR")) + "  " + ano;
                int colunaClassificacao = mapaColuna.get(nomeColuna);
                Cell cellValor = linhaValores.createCell(colunaClassificacao);
                cellValor.setCellValue(StringConversor.getCurrency(somaMes));
                cellValor.setCellStyle(style);
            }
        }
        
        for (int i = 1; i <= mapaColuna.size(); i++) {
            Cell cell = linhaValores.getCell(i);
            if (cell == null) cell = linhaValores.createCell(i);
            cell.setCellStyle(style);
        }

        double somaClassificacao = listaValores.stream()
            .mapToDouble(prodDup -> prodDup.getProduto().getValorTotal())
            .sum();

        Cell colunaTotal = linhaValores.createCell(mapaColuna.size() + 1);
        colunaTotal.setCellValue(StringConversor.getCurrency(somaClassificacao));
        colunaTotal.setCellStyle(style);

    }

    private static void criaLinhaTotalFluxo(List<ProdutoDuplicata> listaValores, String nome) {
        Font font = workbook.createFont();
        font.setBold(true);

        CellStyle style = workbook.createCellStyle();
        style.cloneStyleFrom(totalStyle);
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setFont(font);

        String totalName = "Total - " + nome;

        Row linhaTotal = sheet.createRow(linha);
        Cell celulaTotal = linhaTotal.createCell(0);
        celulaTotal.setCellValue(StringUtils.leftPad(totalName, totalName.length() + 8));
        celulaTotal.setCellStyle(style);

        preencheValores(listaValores, linhaTotal, style);
        linha++;

        criaLinhaBranco();

    }

    private static void criaLinhaTotalPasta(List<ProdutoDuplicata> listaValores, String nome) {
        Font font = workbook.createFont();
        font.setBold(true);

        CellStyle style = workbook.createCellStyle();
        style.cloneStyleFrom(totalStyle);
        style.setFillForegroundColor(IndexedColors.LIGHT_YELLOW.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setFont(font);

        Row linhaTotal = sheet.createRow(linha);
        Cell celulaTotal = linhaTotal.createCell(0);
        celulaTotal.setCellValue("Total - " + nome);
        celulaTotal.setCellStyle(style);

        preencheValores(listaValores, linhaTotal, style);
        linha++;

        criaLinhaBranco();

    }

    private static void criaLinhaBranco() {
        
        //Pinta linha em branco
        Row linhaBranco = sheet.createRow(linha);
        for (int i = 0; i < mapaColuna.size(); i++) {
            Cell cellBranco = linhaBranco.createCell(i);
            cellBranco.setCellStyle(totalStyle);
        }

        linha++;
    }
}
