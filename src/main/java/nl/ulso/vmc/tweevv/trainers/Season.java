package nl.ulso.vmc.tweevv.trainers;

import nl.ulso.curator.vault.Document;
import nl.ulso.vmc.tweevv.trainers.TrainerData.ContactData;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Stream;

/// Represents a single season and holds all trainer and related data for that season.
///
/// Almost all logic applies to a single season. By having all data on trainers and reference data
/// already grouped per season, this logic is straightforward to implement.
///
/// Changes to a season are meant to be applied by the [TrainerDataRepository] that assembles it
/// only. For all others seasons are meant to be read-only.
final class Season
{
    private final Map<String, TariffGroup> tariffGroups;
    private final Map<String, Qualification> qualifications;
    private final Map<String, TrainingGroup> trainingGroups;
    private final Map<String, Trainer> trainers;

    Season()
    {
        this.tariffGroups = new HashMap<>();
        this.trainingGroups = new HashMap<>();
        this.qualifications = new HashMap<>();
        this.trainers = new HashMap<>();
    }

    void addTariffGroup(Document tariffGroupDocument, BigDecimal amount)
    {
        var tariffGroup = new TariffGroup(tariffGroupDocument, amount);
        tariffGroups.put(tariffGroup.name(), tariffGroup);
    }

    void addQualification(Document qualificationDocument, BigDecimal amount)
    {
        var qualificationAllowance = new Qualification(qualificationDocument, amount);
        qualifications.put(qualificationAllowance.name(), qualificationAllowance);
    }

    void addTrainingGroup(
        Document trainingGroupDocument, String tariffGroupName, BigDecimal practicesPerWeek)
    {
        var tariffGroup = tariffGroups.get(tariffGroupName);
        if (tariffGroup == null)
        {
            return;
        }
        var trainingGroup = new TrainingGroup(trainingGroupDocument, tariffGroup, practicesPerWeek);
        trainingGroups.put(trainingGroup.name(), trainingGroup);
    }

    void addAssignment(ContactData contact, String trainingGroupName, BigDecimal factor)
    {
        var trainingGroup = trainingGroups.get(trainingGroupName);
        if (trainingGroup == null)
        {
            return;
        }
        var trainer = resolveTrainer(contact);
        trainer.addAssignment(trainingGroup, factor);
    }

    void addQualification(ContactData contact, String qualificationName)
    {
        var qualification = qualifications.get(qualificationName);
        if (qualification == null)
        {
            return;
        }
        var trainer = resolveTrainer(contact);
        trainer.addQualification(qualification);
    }

    Stream<Qualification> qualifications()
    {
        return qualifications.values().stream();
    }

    Stream<TariffGroup> tariffGroups()
    {
        return tariffGroups.values().stream();
    }

    Stream<TrainingGroup> trainingGroups()
    {
        return trainingGroups.values().stream();
    }

    Stream<Trainer> trainers()
    {
        return trainers.values().stream();
    }

    private Trainer resolveTrainer(ContactData contact)
    {
        return trainers.computeIfAbsent(contact.name(), _ -> new Trainer(contact));
    }

    Optional<Trainer> trainerFor(Document document)
    {
        return Optional.ofNullable(trainers.get(document.name()));
    }

    Stream<Trainer> trainersWith(Qualification qualification)
    {
        return trainers.values().stream()
            .filter(trainer -> trainer.hasQualification(qualification));
    }

    Stream<Trainer> trainersFor(TrainingGroup trainingGroup)
    {
        return trainers.values().stream()
            .filter(trainer -> trainer.isAssignedTo(trainingGroup));
    }

    Stream<TrainingGroup> trainingGroupsFor(TariffGroup tariffGroup)
    {
        return trainingGroups.values().stream()
            .filter(trainingGroup -> trainingGroup.tariffGroup().equals(tariffGroup));
    }
}
