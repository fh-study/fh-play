package at.ac.hcw.fhplay.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

import javafx.util.Duration;
import org.junit.jupiter.api.Test;

class PlayerServiceTest {

    @Test
    void zeitWirdAlsMinutenUndSekundenFormatiert() {
        assertEquals("0:00", PlayerService.formatZeit(Duration.ZERO));
        assertEquals("0:07", PlayerService.formatZeit(Duration.seconds(7)));
        assertEquals("1:23", PlayerService.formatZeit(Duration.seconds(83)));
        assertEquals("10:00", PlayerService.formatZeit(Duration.minutes(10)));
    }

    @Test
    void unbekannteZeitWirdAlsNullAngezeigt() {
        assertEquals("0:00", PlayerService.formatZeit(null));
        assertEquals("0:00", PlayerService.formatZeit(Duration.UNKNOWN));
        assertEquals("0:00", PlayerService.formatZeit(Duration.INDEFINITE));
    }

    @Test
    void ohneSongStehtDerFortschrittAufNull() {
        PlayerService player = new PlayerService();

        assertEquals(Duration.ZERO, player.currentTimeProperty().get());
        assertEquals(Duration.ZERO, player.totalDurationProperty().get());
    }

    @Test
    void spulenOhneSongFuehrtNichtZumAbsturz() {
        PlayerService player = new PlayerService();

        assertDoesNotThrow(() -> player.seek(Duration.seconds(30)));
        assertDoesNotThrow(() -> player.seek(null));
    }
}