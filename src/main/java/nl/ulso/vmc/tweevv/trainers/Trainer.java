package nl.ulso.vmc.tweevv.trainers;

import nl.ulso.curator.vault.Document;
import nl.ulso.vmc.tweevv.trainers.TrainerData.ContactData;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Stream;

import static java.util.Comparator.comparing;

/// Represents a trainer in a specific season.
///
/// A better name would maybe be "TrainerInSeason", but, ah well...
///
/// A trainer is considered to be read-only, except for the [TrainerDataRepository] that assembles
/// it.
final class Trainer
{
    private final Document document;
    private final PersonalData personalData;
    private final Set<Qualification> qualifications;
    private final Set<Assignment> assignments;

    Trainer(ContactData contact)
    {
        this.document = contact.document();
        this.personalData = contact.personalData();
        this.qualifications = new HashSet<>();
        this.assignments = new HashSet<>();
    }

    String name()
    {
        return document.name();
    }

    String link()
    {
        return document.link();
    }

    PersonalData personalData()
    {
        return personalData;
    }

    void addAssignment(TrainingGroup group, BigDecimal factor)
    {
        assignments.add(new Assignment(group, factor));
    }

    void addQualification(Qualification qualification)
    {
        qualifications.add(qualification);
    }

    BigDecimal computeCompensation()
    {
        return Stream.concat(
            assignments.stream().map(Assignment::computeCompensation),
            qualifications.stream().map(Qualification::allowance)
        ).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /// @return all assignments, ordered by the name of the training group.
    Stream<Assignment> assignments()
    {
        return assignments.stream()
            .sorted(comparing(assignment -> assignment.trainingGroup().name()));
    }

    /// @return all qualifications, ordered by name.
    Stream<Qualification> qualifications()
    {
        return qualifications.stream().sorted(comparing(Qualification::name));
    }

    boolean hasQualification(Qualification qualification)
    {
        return qualifications.contains(qualification);
    }

    boolean isAssignedTo(TrainingGroup trainingGroup)
    {
        return assignments.stream()
            .anyMatch(assignment -> assignment.trainingGroup().equals(trainingGroup));
    }

    BigDecimal factorFor(TrainingGroup trainingGroup)
    {
        return assignments.stream()
            .filter(assignment -> assignment.trainingGroup().equals(trainingGroup))
            .findFirst()
            .map(Assignment::factor)
            .orElse(BigDecimal.ZERO);
    }
}
