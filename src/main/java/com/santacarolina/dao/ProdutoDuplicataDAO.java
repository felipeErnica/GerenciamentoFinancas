package com.santacarolina.dao;

import java.io.IOException;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.santacarolina.exceptions.FetchFailException;
import com.santacarolina.model.Duplicata;
import com.santacarolina.model.Produto;
import com.santacarolina.model.ProdutoDuplicata;
import com.santacarolina.util.ApiRequest;

/**
 * ProdutoDuplicataDAO
 */
public class ProdutoDuplicataDAO {

    private final Logger logger = LogManager.getLogger();

    private ApiRequest<Produto> apiProdutos;
    private ApiRequest<Duplicata> apiDuplicata;

    public ProdutoDuplicataDAO() {
        apiProdutos = new ApiRequest<>(Produto.class);
        apiDuplicata = new ApiRequest<>(Duplicata.class);
    }

    private void addProdutosDuplicatas(List<Produto> produtos, List<Duplicata> duplicatas, List<ProdutoDuplicata> produtoDuplicatas) {
        double valorTotalDuplicatas = duplicatas.stream()
            .mapToDouble(dup -> dup.getValor())
            .sum();
        for (Duplicata duplicata : duplicatas) {
            double ratio = duplicata.getValor()/valorTotalDuplicatas;
            produtos.forEach(prod -> {
                Produto produto = new Produto(prod);
                produto.setQuantidade(produto.getQuantidade()*ratio);
                ProdutoDuplicata produtoDuplicata = new ProdutoDuplicata(produto, duplicata.getDataVencimento(), duplicata.getNumDup());
                produtoDuplicatas.add(produtoDuplicata);
            });
        }
    }

    public List<ProdutoDuplicata> findAll() throws FetchFailException {
        ApiFetcher<Produto> runProduto = new ApiFetcher<>(apiProdutos, "/produtos");
        ApiFetcher<Duplicata> runDuplicata = new ApiFetcher<>(apiDuplicata, "/duplicatas");

        Thread threadProduto = new Thread(runProduto);
        Thread threadDuplicata = new Thread(runDuplicata);
        threadProduto.start();
        threadDuplicata.start();

        try {
            threadProduto.join();
            threadDuplicata.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new FetchFailException(e, logger);
        }

        if (runDuplicata.exception != null) throw runDuplicata.exception;
        if (runProduto.exception != null) throw runProduto.exception;

        Map<Long, List<Produto>> mapProdutos = runProduto.list.stream()
            .filter(produto -> produto.getDocumento() != null)
            .collect(Collectors.groupingBy(produto -> produto.getDocumento().getId()));

        Map<Long, List<Duplicata>> mapDuplicata = runDuplicata.list.stream()
            .filter(dup -> dup.getDocumento() != null)
            .collect(Collectors.groupingBy(dup -> dup.getDocumento().getId()));

        Set<Long> documentosKeySet = mapProdutos.keySet();
        List<ProdutoDuplicata> produtoDuplicatas = new ArrayList<>();

        for (Long docId : documentosKeySet) {
            List<Produto> produtoList = mapProdutos.getOrDefault(docId, Collections.emptyList());
            List<Duplicata> duplicataList = mapDuplicata.getOrDefault(docId, Collections.emptyList());
            addProdutosDuplicatas(produtoList, duplicataList, produtoDuplicatas);
        }

        return produtoDuplicatas;
    }


    private class ApiFetcher<T> implements Runnable {

        private ApiRequest<T> apiRequest;
        private List<T> list;
        private String query;
        private FetchFailException exception;


        public ApiFetcher(ApiRequest<T> apiRequest, String query) {
            this.apiRequest = apiRequest;
            this.query = query;
            this.list = new ArrayList<>();
        }

        @Override
        public void run() {
            try {
                list = apiRequest.getListRequest(query);
            } catch (URISyntaxException | IOException | InterruptedException e) {
                exception = new FetchFailException(e, logger);
            }
        }

    }

}
