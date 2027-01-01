package nl.ulso.vmc.tweevv.trainers;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class PersonalDataTest
{
    @Test
    void allFieldsAndMarkers()
    {
        assertThat(personalData("- [[E-mail]]: jane@example.com", "- [[IBAN]]: NL01",
            "- [[VOG]]: 2025-09-01", "- [[Woonplaats]]: Utrecht",
            "- [[Onder 16]]", "- [[Coach]]", "- [[Assistent]]"))
            .isEqualTo(new PersonalData(
                Optional.of("jane@example.com"), Optional.of("NL01"),
                Optional.of(LocalDate.of(2025, 9, 1)), Optional.of("Utrecht"),
                true, true, true));
    }

    @Test
    void everythingIsOptional()
    {
        assertThat(personalData()).isEqualTo(new PersonalData(
            Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
            false, false, false));
    }

    @Test
    void fieldsWithoutValueMarkersWithValueAndInvalidDatesAreIgnored()
    {
        assertThat(personalData("- [[IBAN]]", "- [[Coach]]: ja", "- [[VOG]]: aangevraagd"))
            .isEqualTo(personalData());
    }

    private static PersonalData personalData(String... lines)
    {
        return PersonalData.from(
            Stream.of(lines).map(ListItem::fromLine).flatMap(Optional::stream).toList());
    }
}
