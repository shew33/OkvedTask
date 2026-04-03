package okved.client;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import okved.model.RawOkvedNode;
import okved.util.JsonMapperFactory;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

public class OkvedClient {

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public OkvedClient() {
        this.httpClient = HttpClient.newHttpClient();
        this.objectMapper = JsonMapperFactory.create();
    }

    public List<RawOkvedNode> loadOkvedTree(String url) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .build();

            HttpResponse<String> response =
                    httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                throw new IllegalStateException("Не удалось загрузить ОКВЭД JSON. HTTP статус: " + response.statusCode());
            }

            return objectMapper.readValue(response.body(), new TypeReference<>() {});
        } catch (IOException e) {
            throw new IllegalStateException("Ошибка чтения или парсинга ОКВЭДa");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Загрузка ОКВЭД JSON прервана", e);
        }
    }
}