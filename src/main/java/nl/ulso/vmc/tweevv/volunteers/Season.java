package nl.ulso.vmc.tweevv.volunteers;

import java.time.LocalDate;
import java.util.Optional;
import java.util.regex.Pattern;

import static java.lang.Integer.parseInt;
import static java.time.Month.JULY;

/// A season runs from August up to and including July of the next year.
record Season(int startYear)
{
    private static final Pattern START_YEAR_PATTERN = Pattern.compile("^\\D*(\\d{4})");

    static Season forDate(LocalDate date)
    {
        var year = date.getYear();
        return new Season(date.getMonth().compareTo(JULY) <= 0 ? year - 1 : year);
    }

    /// Seasons should be strings of the format `<year>-<year + 1>`, but we're lenient about it: the
    /// first number in the string must start with 4 digits, and these are the first year.
    ///
    /// As of December 2025, seasons have their own documents, to support the trainer compensations.
    /// This method is compatible with links to those. The two systems co-exist, for backwards
    /// compatibility reasons. How the two will be merged into one, if ever, is not yet clear.
    static Optional<Season> fromString(String string)
    {
        var matcher = START_YEAR_PATTERN.matcher(string);
        return matcher.find()
            ? Optional.of(new Season(parseInt(matcher.group(1))))
            : Optional.empty();
    }

    Season previous()
    {
        return new Season(startYear - 1);
    }

    @Override
    public String toString()
    {
        return startYear + "-" + (startYear + 1);
    }
}
