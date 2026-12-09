package ch.anton.stationboard.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record StationboardResponse(Station station, List<Entry> stationboard) {}
