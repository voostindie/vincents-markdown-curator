package nl.ulso.vmc.tweevv.trainers;

import nl.ulso.curator.vault.Document;

import java.math.BigDecimal;
import java.util.List;

/// Data on trainers and their compensations as found in a single document.
///
/// This is raw data: references to seasons and to other documents are just names, which may or may
/// not exist. That makes the data independent of changes in other documents. The
/// [TrainerDataRepository] combines all of it into [Season]s.
sealed interface TrainerData
{
    Document document();

    default String name()
    {
        return document().name();
    }

    record SeasonData(Document document)
        implements TrainerData
    {
    }

    record TariffGroupData(Document document, List<Amount> tariffs)
        implements TrainerData
    {
    }

    record QualificationData(Document document, List<Amount> allowances)
        implements TrainerData
    {
    }

    record TrainingGroupData(Document document, List<Practice> practices)
        implements TrainerData
    {
    }

    /// Any contact; only contacts with an assignment or qualification in a season are trainers.
    record ContactData(
        Document document, PersonalData personalData, List<ContactAssignment> assignments,
        List<ContactQualification> qualifications)
        implements TrainerData
    {
    }

    /// An amount in Euros that applies in a season.
    record Amount(String season, BigDecimal amount)
    {
    }

    /// The tariff group and number of practices per week of a training group in a season.
    record Practice(String season, String tariffGroup, BigDecimal practicesPerWeek)
    {
    }

    /// Assignment of a contact to a training group in a season; see [Assignment] for the factor.
    record ContactAssignment(String season, String trainingGroup, BigDecimal factor)
    {
    }

    /// A qualification of a contact in a season.
    record ContactQualification(String season, String qualification)
    {
    }
}
