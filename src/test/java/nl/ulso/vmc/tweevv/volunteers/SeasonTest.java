package nl.ulso.vmc.tweevv.volunteers;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class SeasonTest
{
    @Test
    void seasonStartsInAugust()
    {
        assertThat(Season.forDate(LocalDate.of(2026, 7, 31))).hasToString("2025-2026");
        assertThat(Season.forDate(LocalDate.of(2026, 8, 1))).hasToString("2026-2027");
    }

    @Test
    void parsingIsLenient()
    {
        var season = new Season(2026);
        assertThat(Season.fromString("2026-2027")).contains(season);
        assertThat(Season.fromString("[[Seizoen 2026-2027]]")).contains(season);
        assertThat(Season.fromString("2026")).contains(season);
        assertThat(Season.fromString("26-27")).isEmpty();
        assertThat(Season.fromString("onbekend")).isEmpty();
    }
}
