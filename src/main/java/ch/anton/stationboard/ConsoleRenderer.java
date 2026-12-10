package ch.anton.stationboard;

import ch.anton.stationboard.model.Departure;
import ch.anton.stationboard.util.TimeFormatter;
import java.util.List;

public class ConsoleRenderer {
    public void draw(List<Departure> departures) {
        for (Departure d : departures) {
            System.out.printf("%-5s %-32s %5s%n",
                    d.line(), d.destination(), TimeFormatter.countdown(d.time()));
        }
        System.out.println();
    }
}
