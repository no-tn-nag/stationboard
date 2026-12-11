**stationboard**

A small public transport departure board for a Raspberry Pi 3 with a 3.5" SPI display (ILI9486), written in Java. It fetches live departures for a station from transport.opendata.ch every 30 seconds and draws the next 8 as minute countdowns directly to the framebuffer. The station is passed as a command-line argument, e.g. java -jar stationboard.jar "Zürich, Morgental".
