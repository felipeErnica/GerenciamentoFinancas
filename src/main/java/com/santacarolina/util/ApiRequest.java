package com.santacarolina.util;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.fasterxml.jackson.databind.ObjectMapper;

public class ApiRequest<T> {

    public static final String URL_BACKEND = "http://192.168.0.234:5005";

    private static String authenticationToken;

    private static final Logger logger = LogManager.getLogger(ApiRequest.class);
    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();
    private static final ObjectMapper MAPPER = new ObjectMapper().findAndRegisterModules();

    private HttpResponse<String> response;
    private final Class<T> tClass;

    public ApiRequest(Class<T> tClass) {
        this.tClass = tClass;
    }

    private HttpRequest.Builder newRequestBuilder(String queryString) throws URISyntaxException {
        return HttpRequest.newBuilder()
                .uri(new URI(URL_BACKEND + queryString))
                .header("Authorization", "Bearer " + authenticationToken)
                .timeout(Duration.ofSeconds(30));
    }

    public Optional<T> getRequest(String queryString) throws URISyntaxException, IOException, InterruptedException {
        logger.info("Enviando query: " + URL_BACKEND + queryString + "\n");
        HttpRequest request = newRequestBuilder(queryString)
                .GET()
                .build();

        response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200 && response.statusCode() != 404)
            throw new InterruptedException("Server Error: " + response.statusCode());
        String json = response.body();
        logger.info("Response: " + response.statusCode() + "\n");
        if (json == null || json.isBlank())
            return Optional.empty();
        else
            return Optional.ofNullable(MAPPER.readValue(json, tClass));
    }

    public List<T> getListRequest(String queryString) throws URISyntaxException, IOException, InterruptedException {
        logger.info("Enviando query: " + URL_BACKEND + queryString + "\n");
        HttpRequest request = newRequestBuilder(queryString)
                .GET()
                .build();
        response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200 && response.statusCode() != 404) throw new InterruptedException("Server Error: " + response.statusCode());
        String json = response.body();
        logger.info("Response: " + response.statusCode() + "\n");
        if (json == null || json.isBlank()) return Collections.emptyList();
        return MAPPER.readValue(json, MAPPER.getTypeFactory().constructCollectionType(List.class, tClass));
    }

    public void postRequest(String queryString, T t) throws IOException, URISyntaxException, InterruptedException {
        String json = MAPPER.writeValueAsString(t);
        logger.info("Enviando query: " + URL_BACKEND + queryString + "\n");
        logger.info("Enviando Objeto: " + json + "\n");
        HttpRequest.BodyPublisher bodyPublisher = HttpRequest.BodyPublishers.ofString(json);
        HttpRequest request = newRequestBuilder(queryString)
                .header("Content-Type", "application/json")
                .POST(bodyPublisher)
                .build();
        response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
        logger.info("Response POST: " + response.statusCode() + "\n");
    }

    public T postRequestWithResponse(String queryString, T t)
            throws InterruptedException, IOException, URISyntaxException {
        String json = MAPPER.writeValueAsString(t);
        logger.info("Enviando query: " + URL_BACKEND + queryString + "\n");
        logger.info("Enviando Objeto: " + json + "\n");
        HttpRequest.BodyPublisher bodyPublisher = HttpRequest.BodyPublishers.ofString(json);
        HttpRequest request = newRequestBuilder(queryString)
                .header("Content-Type", "application/json")
                .POST(bodyPublisher)
                .build();
        response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
        logger.info("Response POST: " + response.statusCode() + "\n");
        if (response.statusCode() != 200)
            throw new InterruptedException("Server Error: " + response.statusCode());
        return MAPPER.readValue(response.body(), tClass);
    }

    public void postListRequest(String queryString, List<T> list)
            throws IOException, URISyntaxException, InterruptedException {
        String json = MAPPER.writeValueAsString(list);
        logger.info("Enviando query: " + URL_BACKEND + queryString + "\n");
        logger.info("Enviando Batch: " + json + "\n");
        HttpRequest.BodyPublisher bodyPublisher = HttpRequest.BodyPublishers.ofString(json);
        HttpRequest request = newRequestBuilder(queryString)
                .header("Content-Type", "application/json")
                .POST(bodyPublisher)
                .build();
        response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
        logger.info("Response POST: " + response.statusCode() + "\n");
        if (response.statusCode() != 200)
            throw new InterruptedException("Server Error: " + response.statusCode());
    }

    public void deleteRequest(String query) throws URISyntaxException, IOException, InterruptedException {
        logger.info("Enviando query: " + URL_BACKEND + query + "\n");
        HttpRequest request = newRequestBuilder(query)
                .DELETE()
                .build();
        response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
        logger.info("Response Delete: " + response.statusCode() + "\n");
        if (response.statusCode() != 200)
            throw new InterruptedException("Server Error: " + response.statusCode());
    }

    public static String getAuthenticationToken() { return authenticationToken; }
    public static void setAuthenticationToken(String authenticationToken) { ApiRequest.authenticationToken = authenticationToken; }
}
