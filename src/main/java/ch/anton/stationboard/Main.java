package ch.anton.stationboard;

import ch.anton.stationboard.api.APIClient;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class Main {

    public static void main(String[] args) throws Exception{
        APIClient client = new APIClient();
        BoardService service = new BoardService(client, "Zürich, Renggerstrasse");
        ConsoleRenderer renderer = new ConsoleRenderer();

        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(2);
        scheduler.scheduleAtFixedRate(service::refresh, 0,30, TimeUnit.SECONDS);
        scheduler.scheduleAtFixedRate(() -> renderer.draw(service.current(), service.isStale()), 1, 5, TimeUnit.SECONDS);
    }
}

