package com.santacarolina.areas.homePage;

import java.beans.PropertyChangeListener;
import java.time.LocalDate;
import java.time.Month;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.santacarolina.areas.homePage.graphData.ExpenseCategory;
import com.santacarolina.areas.homePage.graphData.ExpenseIncomeSerie;
import com.santacarolina.dao.PastaDAO;
import com.santacarolina.dao.ProdutoDuplicataDAO;
import com.santacarolina.enums.FluxoCaixa;
import com.santacarolina.exceptions.FetchFailException;
import com.santacarolina.interfaces.ViewUpdater;
import com.santacarolina.model.PastaContabil;
import com.santacarolina.model.Produto;
import com.santacarolina.model.ProdutoDuplicata;
import com.santacarolina.util.PropertyFirer;

public class HomePageModel implements ViewUpdater {

    public static final String PASTA_CONTABIL = "pasta";
    public static final String DATA_FIM = "dataFim";
    public static final String DATA_INICIO = "dataInicio";
    public static final String DESPESAS_GRAPH = "despesas";
    public static final String RESULTADOS_GRAPH = "resultados";
    public static final String RECEITA_DESPESA_GRAPH = "receitas";
    public static final String RECEITA_DESPESA_MAX = "valorMax";
    public static final String RESULTADOS_REF = "resultadosValorRef";

    private static PastaContabil pastaContabil;

    private static LocalDate dataInicio;
    private static LocalDate dataFim;

    private static List<ProdutoDuplicata> unfilteredList;
    private static List<ProdutoDuplicata> filteredList;

    private static List<ExpenseCategory> pieSeriesList;
    private static List<ExpenseIncomeSerie> expenseIncomeSeries;
    private static ExpenseIncomeSerie resultadosSerie;
    private static double yMaxLimit;
    private static double resultadosValorRef;

    private static boolean isUpdating;
    private static PropertyFirer pf;

    public HomePageModel() throws FetchFailException {
        pf = new PropertyFirer(this);
        unfilteredList = new ProdutoDuplicataDAO().findAll().stream()
            .filter(p -> p.getDataVencimento() != null)
            .filter(p -> p.getProduto().getDocumento() != null)
            .filter(p -> p.getProduto().getDocumento().getPasta() != null)
            .collect(Collectors.toList());
        updateAllData();
    }

    public static PastaContabil getPastaContabil() { return pastaContabil; }

    private void updateAllData() throws FetchFailException {
        LocalDate dateNow = LocalDate.now();
        if (pastaContabil == null) mostValuablePasta(); 
        if (dataInicio == null) dataInicio = LocalDate.of(dateNow.getYear() - 1, dateNow.getMonthValue(), 1);
        if (dataFim == null) {
            if (dateNow.getMonthValue() == 12) {
                dataFim = LocalDate.of(dateNow.getYear(), 12, 31);
            } else {
                dataFim = LocalDate.of(dateNow.getYear(), dateNow.getMonthValue() + 1, 1).minusDays(1);
            }
        }
        filteredList = unfilteredList;
    }

    private void mostValuablePasta() throws FetchFailException {

        PastaDAO pastaDAO = new PastaDAO();

        Map<Long, List<Produto>> map = unfilteredList.stream()
            .map(pd -> pd.getProduto())
            .collect(Collectors.groupingBy(p -> p.getDocumento().getPasta().getId()));

        double biggestValue = 0;
        long selectedId = 0;
        for (long pastaId : map.keySet()) {
            List<Produto> listProdutos = map.getOrDefault(pastaId, Collections.emptyList());
            double sum = listProdutos.stream()
                .mapToDouble(p -> Math.abs(p.getValorTotal()))
                .sum();
            if (sum > biggestValue) {
                biggestValue = sum;
                selectedId = pastaId;
            }
        }
        if (selectedId != 0) HomePageModel.pastaContabil = pastaDAO.findById(selectedId).orElse(null);
    }

    //Métodos setters: definem as variáveis de filtro, engatilham as funções de transformação das listas para vetores nos gráficos.
    public static void setPastaContabil(PastaContabil pastaContabil) { 
        if (isUpdating) return;

        isUpdating = true;
        HomePageModel.pastaContabil = pastaContabil; 

        if (pastaContabil != null) {
            filteredList = unfilteredList;
            buildGraphs();
        }

        isUpdating = false;
    }

    public void setDataInicio(LocalDate dataInicio) {
        HomePageModel.dataInicio = dataInicio;
        filteredList = unfilteredList;
        buildGraphs();
        pf.firePropertyChange(DATA_INICIO, dataInicio);
    }

    public void setDataFim(LocalDate dataFim) {
        HomePageModel.dataFim = dataFim;
        filteredList = unfilteredList;
        buildGraphs();
        pf.firePropertyChange(DATA_FIM, dataFim);
    }

    //Método privado para construir os vetores de dados nos gráficos. Filtra a lista de acordo com as váriaveis definidas e retorna a lista
    //de vetores apropriada
    private static void buildGraphs() {
        
        filteredList = filteredList.stream()
            .filter(p -> p.getFluxoCaixa() == FluxoCaixa.DESPESA || p.getFluxoCaixa() == FluxoCaixa.RECEITA)
            .toList();

        if (pastaContabil != null) filterPasta();
        if (dataInicio != null) filterInicio();
        if (dataFim != null) filterFim();
        buildPieSeriesList();
        buildResultingLine();
        buildExpenseIncomeGraph();
        pf.firePropertyChange(DESPESAS_GRAPH, pieSeriesList);
        pf.firePropertyChange(RECEITA_DESPESA_GRAPH, expenseIncomeSeries);
        pf.firePropertyChange(RESULTADOS_GRAPH, resultadosSerie);
        pf.firePropertyChange(RECEITA_DESPESA_MAX, yMaxLimit);
        pf.firePropertyChange(RESULTADOS_REF, resultadosValorRef);
    }

    private static void filterPasta() {
        filteredList = filteredList.stream()
            .filter(p -> p.getPastaId() == pastaContabil.getId())
            .collect(Collectors.toList());
    }

    private static void filterFim() {
        filteredList = filteredList.stream()
            .filter(p -> p.getDataVencimento() != null)
            .filter(p -> p.getDataVencimento().isBefore(dataFim.plusDays(1)))
            .collect(Collectors.toList());
    }

    private static void filterInicio() {
        filteredList = filteredList.stream()
            .filter(p -> p.getDataVencimento() != null)
            .filter(p -> p.getDataVencimento().isAfter(dataInicio.minusDays(1)))
            .collect(Collectors.toList());
    }

    private static void buildResultingLine() {
        filteredList.forEach(p -> {
            if (p.getProduto().getFluxoCaixa() == FluxoCaixa.RECEITA) {
                p.getProduto().setValorUnit(Math.abs(p.getProduto().getValorUnit()));
            } else {
                p.getProduto().setValorUnit(Math.abs(p.getProduto().getValorUnit())*-1); 
            }
        });
        resultadosSerie = buildExpenseIncomeSerie(filteredList, "RESULTADOS"); 

        resultadosValorRef = 1000;
        if (resultadosSerie != null) {
            resultadosValorRef = resultadosSerie.getValueList().stream()
                .mapToDouble(d -> Math.abs(d))
                .max().orElse(0);
        }
    }

    private static void  buildPieSeriesList() {
        List<ExpenseCategory> expenseCategoryList = new ArrayList<>();

        Map<String, List<Produto>> map = filteredList.stream()
            .map(pd -> pd.getProduto())
            .filter(p -> p.getFluxoCaixa() == FluxoCaixa.DESPESA)
            .collect(Collectors.groupingBy(p -> p.getClassificacao().getNomeClassificacao()));

        //Soma toda as entradas de uma mesma classificacao e adiciona a uma lista que mapeia a classificacao a um valor.
        for (String classificacao : map.keySet()) {
            List<Produto> listProdutos = map.getOrDefault(classificacao, Collections.emptyList());
            double valorClassificacao = listProdutos.stream()
                .mapToDouble(p -> p.getValorTotal())
                .sum();
            ExpenseCategory ec = new ExpenseCategory(classificacao, Math.abs(valorClassificacao)*-1);
            expenseCategoryList.add(ec);
        }

        //Seleciona as 5 maiores despesas e suas classificaçoes. 
        List<ExpenseCategory> biggestExpenses = expenseCategoryList.stream()
            .sorted(Comparator.comparingDouble(ExpenseCategory::getValor))
            .filter(e -> e.getValor() != 0)
            .limit(5)
            .toList();

        pieSeriesList = new ArrayList<>();
        pieSeriesList.addAll(biggestExpenses);

        //Soma as categorias restantes em uma nova categoria 'Outros'
        if (biggestExpenses.size() == 5) {
            expenseCategoryList.removeAll(biggestExpenses);
            double otherValues = expenseCategoryList.stream()
                .mapToDouble(ExpenseCategory::getValor)
                .sum();
            ExpenseCategory others = new ExpenseCategory("OUTROS", otherValues);
            pieSeriesList.add(others);
        }

    }

    private static void buildExpenseIncomeGraph() {
        expenseIncomeSeries = new ArrayList<>();

        //Cria a séria RECEITAS, mapeia os valores a uma data.
        List<ProdutoDuplicata> incomeList = filteredList.stream()
            .filter(p -> p.getFluxoCaixa() == FluxoCaixa.RECEITA)
            .toList();
        
        ExpenseIncomeSerie incomeSerie = buildExpenseIncomeSerie(incomeList, "RECEITA");

        double incomeMax = 1000;
        if (incomeSerie != null) {
            incomeMax = incomeSerie.getValueList().stream()
                .mapToDouble(d -> d)
                .max().orElse(0);
            expenseIncomeSeries.add(incomeSerie);
        }

        //Cria a séria DESPESAS, mapeia os valores a uma data.
        List<ProdutoDuplicata> expenseList = filteredList.stream()
            .filter(p -> p.getProduto().getFluxoCaixa() == FluxoCaixa.DESPESA)
            .collect(Collectors.toList());
        
        expenseList.forEach(d -> d.getProduto().setValorUnit(Math.abs(d.getProduto().getValorUnit())));
        ExpenseIncomeSerie expenseSerie = buildExpenseIncomeSerie(expenseList, "DESPESA");

        double expenseMax = 1000;
        if (expenseSerie != null) {
            expenseMax = expenseSerie.getValueList().stream()
                .mapToDouble(d -> d)
                .max().orElse(0);
            expenseIncomeSeries.add(expenseSerie);
        }

        yMaxLimit = incomeMax >= expenseMax ? incomeMax : expenseMax;

    }

    //Método para somar entradas em uma mesmo Mês e retorna os valores mapeados
    private static ExpenseIncomeSerie buildExpenseIncomeSerie(List<ProdutoDuplicata> rawList, String name) {
        List<Integer> yearList = filteredList.stream()
                .map(d -> d.getDataVencimento().getYear())
                .sorted()
                .distinct()
                .toList();
        List<Date> listDate = new ArrayList<>();
        List<Double> listValues = new ArrayList<>();

        for (Integer year : yearList) {
            List<Month> monthRange = filteredList.stream()
                    .filter(d -> d.getDataVencimento().getYear() == year)
                    .map(d -> d.getDataVencimento().getMonth())
                    .sorted()
                    .distinct()
                    .toList();
            for (Month month : monthRange) {
                Date date = Date.from(LocalDate.of(year,month,1).atStartOfDay(ZoneId.systemDefault()).toInstant());
                listDate.add(date);
                double monthValues = rawList.stream()
                        .filter(d -> d.getDataVencimento().getYear() == year)
                        .filter(d -> d.getDataVencimento().getMonth().equals(month))
                        .mapToDouble(p -> p.getProduto().getValorTotal())
                        .sum();
                listValues.add(monthValues);
            }
        }

        if (!listValues.isEmpty() && !listDate.isEmpty()) return new ExpenseIncomeSerie(name, listDate, listValues);
        else return null;
    }

    @Override
    public void addPropertyChangeListener(PropertyChangeListener listener) { pf.addPropertyChangeListener(listener); }

    @Override
    public void fireInitialChanges() { 
        isUpdating = true;
        pf.firePropertyChange(PASTA_CONTABIL, pastaContabil);
        pf.firePropertyChange(DATA_FIM, dataFim);
        pf.firePropertyChange(DATA_INICIO, dataInicio);
        buildGraphs(); 
        isUpdating = false;
    }

}
