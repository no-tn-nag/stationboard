package ch.anton.stationboard.api;

import ch.anton.stationboard.model.Departure;
import ch.anton.stationboard.model.Entry;
import ch.anton.stationboard.model.StationboardResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;

public class APIClient {
    private final HttpClient client;
    private static final String BASE = "https://transport.opendata.ch/v1/stationboard?station=";
    private final ObjectMapper mapper;
    private static final int LIMIT = 10;

    public APIClient() {
        this.client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
        this.mapper = new ObjectMapper();
    }

    public List<Departure> fetch(String station) throws Exception {
        String encoded = URLEncoder.encode(station, StandardCharsets.UTF_8);
        HttpRequest request = HttpRequest.newBuilder( URI.create(BASE + encoded + "&limit=" + LIMIT)).timeout(Duration.ofSeconds(15)).GET().build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IOException("API returned HTTP " + response.statusCode());
        }
        StationboardResponse parsed = mapper.readValue(response.body(), StationboardResponse.class);
        return parsed.stationboard().stream().map(APIClient::toDeparture).toList();
    }

    private static Departure toDeparture(Entry e) {
        return new Departure(e.category() + e.number(), e.to(), e.stop().effectiveDeparture(), e.stop().platform());
    }
}

