package com.santacarolina.areas.relatorio;

import java.beans.PropertyChangeListener;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.santacarolina.dao.DocumentoDAO;
import com.santacarolina.dao.ProdutoDuplicataDAO;
import com.santacarolina.exceptions.FetchFailException;
import com.santacarolina.interfaces.ViewUpdater;
import com.santacarolina.model.DocumentoFiscal;
import com.santacarolina.model.PastaContabil;
import com.santacarolina.model.ProdutoDuplicata;
import com.santacarolina.util.PropertyFirer;
import com.santacarolina.util.StringConversor;

public class FormModel implements ViewUpdater {

    public enum TipoRelatorio {
        PAGAMENTO(0),
        DOCUMENTO(1);

        private int value;

        private TipoRelatorio(int value) {
            this.value = value;
        }
        
        public int getValue() { return value; }
    }

    public final static String DATA_FIM = "dataFim";
    public final static String DATA_FIM_INVALIDA = "dataFimInvalida";
    public final static String DATA_INICIO = "dataInicio";
    public final static String DATA_INICIO_INVALIDO = "dataInicioInvalido";
    public static final String CAMINHO = "caminho";

    private LocalDate dataFim;
    private LocalDate dataInicio;
    private Map<Long, PastaContabil> mapaPasta;
    private String caminho;
    private TipoRelatorio tipoRelatorio;

    private PropertyFirer pf;

    public FormModel() {
        LocalDate dataHoje = LocalDate.now();
        dataInicio = LocalDate.of(dataHoje.getYear(), dataHoje.getMonth(), 1);
        dataFim = LocalDate.of(dataHoje.getYear(), dataHoje.getMonth().plus(1), 1).minusDays(1);

        pf = new PropertyFirer(this);
    }

    public LocalDate getDataFim() { return dataFim; }
    public LocalDate getDataInicio() { return dataInicio; }
    public String getCaminho() { return caminho; }
    public Map<Long, PastaContabil> getMapaPasta() { return mapaPasta; }
    public TipoRelatorio getTipoRelatorio() { return tipoRelatorio; }

    public void setDataFim(String dataFim) {
        try {
            this.dataFim = StringConversor.transformDate(dataFim);
            pf.firePropertyChange(DATA_FIM, this.dataFim);
            pf.firePropertyChange(DATA_FIM_INVALIDA, false);
        } catch (DateTimeException e) {
            this.dataFim = null;
            pf.firePropertyChange(DATA_FIM, null);
            pf.firePropertyChange(DATA_FIM_INVALIDA, true);
        }
    }
    
    public void setTipoRelatorio(TipoRelatorio tipoRelatorio) {
        this.tipoRelatorio = tipoRelatorio;
    }

    public void setDataInicio(String dataInicio) {
        try {
            this.dataInicio = StringConversor.transformDate(dataInicio);
            pf.firePropertyChange(DATA_INICIO, this.dataInicio);
            pf.firePropertyChange(DATA_INICIO_INVALIDO, false);
        } catch (DateTimeException e) {
            this.dataInicio = null;
            pf.firePropertyChange(DATA_INICIO, null);
            pf.firePropertyChange(DATA_INICIO_INVALIDO, true);
        }
    }

    public void setMapaPasta(List<PastaContabil> listaPasta) {
        mapaPasta = listaPasta.stream()
            .collect(Collectors.toMap(pasta -> pasta.getId(), pasta -> pasta));
    }

    public void setCaminho(String caminho) { this.caminho = caminho; }

    public void selecionaCaminho(String caminho) {
        setCaminho(caminho); 
        pf.firePropertyChange(CAMINHO, caminho);
    }

    public List<ProdutoDuplicata> getListaPagamentos() throws FetchFailException {
        List<ProdutoDuplicata> listaSemFiltro = new ProdutoDuplicataDAO().findAll();
        List<ProdutoDuplicata> listaDataFiltrada = new ArrayList<>();
        
        listaDataFiltrada = listaSemFiltro.stream()
            .filter(prodDup -> prodDup.getProduto().getDocumento() != null)
            .filter(prodDup -> prodDup.getProduto().getDocumento().getPasta() != null)
            .filter(prodDup -> prodDup.getDataVencimento().isAfter(dataInicio.minusDays(1)))
            .filter(prodDup -> prodDup.getDataVencimento().isBefore(dataFim.plusDays(1)))
            .collect(Collectors.toList());

        Map<Long,List<ProdutoDuplicata>> mapaListaPorPasta = listaDataFiltrada.stream()
            .collect(Collectors.groupingBy(prodDup -> prodDup.getProduto().getDocumento().getPasta().getId()));

        List<ProdutoDuplicata> listaFiltradaFinal = new ArrayList<>();

        for (Long pastaId : mapaPasta.keySet()) {
            List<ProdutoDuplicata> listaPorPasta = mapaListaPorPasta.getOrDefault(pastaId, Collections.emptyList());
            listaFiltradaFinal.addAll(listaPorPasta);
        }

        return listaFiltradaFinal;
    }

    public List<DocumentoFiscal> getListaDocumentos() throws FetchFailException {
        List<DocumentoFiscal> listaSemFiltro = new DocumentoDAO().findAll();
        List<DocumentoFiscal> listaDataFiltrada = new ArrayList<>();
        
        listaDataFiltrada = listaSemFiltro.stream()
            .filter(doc -> doc.getPasta() != null)
            .filter(doc -> doc.getDataEmissao().isAfter(dataInicio.minusDays(1)))
            .filter(doc -> doc.getDataEmissao().isBefore(dataFim.plusDays(1)))
            .collect(Collectors.toList());

        Map<Long,List<DocumentoFiscal>> mapaListaPorPasta = listaDataFiltrada.stream()
            .collect(Collectors.groupingBy(doc -> doc.getPasta().getId()));

        List<DocumentoFiscal> listaFiltradaFinal = new ArrayList<>();

        for (Long pastaId : mapaPasta.keySet()) {
            List<DocumentoFiscal> listaPorPasta = mapaListaPorPasta.getOrDefault(pastaId, Collections.emptyList());
            listaFiltradaFinal.addAll(listaPorPasta);
        }

        return listaFiltradaFinal;
    }

    @Override
    public void addPropertyChangeListener(PropertyChangeListener listener) { pf.addPropertyChangeListener(listener); }

    @Override
    public void fireInitialChanges() {}

}
