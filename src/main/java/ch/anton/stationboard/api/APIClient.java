package ch.anton.stationboard.api;

import ch.anton.stationboard.model.StationboardResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class APIClient {
    private final HttpClient client;
    private static final String BASE = "https://transport.opendata.ch/v1/stationboard?station=";
    private final ObjectMapper mapper;
    private static final int LIMIT = 10;

    public APIClient() {
        this.client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
        this.mapper = new ObjectMapper();
    }

    public StationboardResponse fetch(String station) throws Exception {
        HttpRequest request = HttpRequest.newBuilder( URI.create(BASE + station + "&limit=" + LIMIT)).timeout(Duration.ofSeconds(15)).GET().build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IOException("API returned HTTP " + response.statusCode());
        }
        return this.mapper.readValue(response.body(), StationboardResponse.class);
    }
}

