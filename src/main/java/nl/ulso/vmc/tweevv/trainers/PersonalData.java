package nl.ulso.vmc.tweevv.trainers;

import nl.ulso.date.LocalDates;

import java.time.LocalDate;
import java.util.*;

/// Personal data of a trainer, independent of any season.
///
/// In the wiki, every personal data field is actually a reference to a document representing that
/// field. This ensures that typos can't be made, and that for each field there's room for a bit of
/// explanation as to why we're administering it.
record PersonalData(
    Optional<String> email,
    Optional<String> iban,
    Optional<LocalDate> certificateOfConductDate,
    Optional<String> residency,
    boolean isUnder16,
    boolean isCoach,
    boolean isAssistant)
{
    private static final String IBAN_DOCUMENT = "IBAN";
    private static final String EMAIL_DOCUMENT = "E-mail";
    private static final String COC_DOCUMENT = "VOG";
    private static final String RESIDENCY_DOCUMENT = "Woonplaats";
    private static final String UNDER_16_DOCUMENT = "Onder 16";
    private static final String COACH_DOCUMENT = "Coach";
    private static final String ASSISTANT_DOCUMENT = "Assistent";

    /// Items with a value are fields with data attached to them; items without a value are markers.
    static PersonalData from(List<ListItem> items)
    {
        var fields = new HashMap<String, String>();
        var markers = new HashSet<String>();
        items.forEach(item -> item.value().ifPresentOrElse(
            value -> fields.put(item.name(), value),
            () -> markers.add(item.name())
        ));
        return new PersonalData(
            Optional.ofNullable(fields.get(EMAIL_DOCUMENT)),
            Optional.ofNullable(fields.get(IBAN_DOCUMENT)),
            Optional.ofNullable(fields.get(COC_DOCUMENT)).map(LocalDates::parseDateOrNull),
            Optional.ofNullable(fields.get(RESIDENCY_DOCUMENT)),
            markers.contains(UNDER_16_DOCUMENT),
            markers.contains(COACH_DOCUMENT),
            markers.contains(ASSISTANT_DOCUMENT)
        );
    }
}
