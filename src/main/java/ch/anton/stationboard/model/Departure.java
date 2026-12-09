package ch.anton.stationboard.model;

import java.time.OffsetDateTime;

public record Departure(String line, String destination, OffsetDateTime time, String platform) {}
