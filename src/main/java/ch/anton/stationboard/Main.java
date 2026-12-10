package ch.anton.stationboard;

import ch.anton.stationboard.api.APIClient;
import ch.anton.stationboard.model.Departure;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

public class Main {

    public static void main(String[] args) throws Exception {
        String station = args.length > 0 ? args[0] : "Zürich, Morgental";
        BoardService service = new BoardService(new APIClient(), station);
        String lcd = findLcd();
        Consumer<List<Departure>> renderer = lcd != null
                ? new ScreenRenderer(lcd)::draw
                : new ConsoleRenderer()::draw;

        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(2);
        scheduler.scheduleAtFixedRate(service::refresh, 0, 30, TimeUnit.SECONDS);
        scheduler.scheduleAtFixedRate(() -> renderer.accept(service.current()), 1, 5, TimeUnit.SECONDS);
    }

    private static String findLcd() throws IOException {
        for (int i = 0; i < 4; i++) {
            Path name = Path.of("/sys/class/graphics/fb" + i + "/name");
            if (Files.exists(name) && Files.readString(name).trim().equals("fb_ili9486")) {
                return "/dev/fb" + i;
            }
        }
        return null;
    }
}