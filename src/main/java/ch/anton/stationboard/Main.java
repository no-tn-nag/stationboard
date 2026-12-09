package ch.anton.stationboard;

import ch.anton.stationboard.api.APIClient;
import ch.anton.stationboard.model.Entry;
import ch.anton.stationboard.model.StationboardResponse;
import ch.anton.stationboard.util.TimeFormatter;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class Main {

    public static void main(String[] args) throws Exception{
        APIClient client = new APIClient();
        String station = URLEncoder.encode("Zürich, Renggerstrasse", StandardCharsets.UTF_8);
        StationboardResponse response = client.fetch(station);

        System.out.println(response.station().name());
        for (Entry entry : response.stationboard()) {
            System.out.printf("%-5s %-32s %5s%n", entry.category() + entry.number(), entry.to(), TimeFormatter.countdown(entry.stop().effectiveDeparture()));
        }
    }
}

