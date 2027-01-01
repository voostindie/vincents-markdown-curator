package nl.ulso.vmc.tweevv.trainers;

import jakarta.inject.Inject;
import nl.ulso.curator.change.MapBasedEntityRepository;
import nl.ulso.curator.extension.ExtensionScope;
import nl.ulso.vmc.tweevv.trainers.TrainerData.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/// Stores [TrainerData] per document, and assembles [Season]s from it on request.
///
/// A change in a single document, like a tariff group, can affect many trainers in many seasons.
/// By storing only the raw data and not the seasons, there's no need to track these dependencies.
/// Assembling a season is cheap, given the limited amount of data, all in memory.
@ExtensionScope
final class DefaultTrainerDataRepository
    extends MapBasedEntityRepository<DefaultTrainerDataRepository.Key, TrainerData>
    implements TrainerDataRepository
{
    /// Names are unique per kind of data only: a training group and a qualification might have the
    /// same name.
    record Key(Class<? extends TrainerData> type, String name)
    {
    }

    @Inject
    DefaultTrainerDataRepository()
    {
    }

    @Override
    protected Class<TrainerData> entityClass()
    {
        return TrainerData.class;
    }

    @Override
    protected Class<?> repositoryClass()
    {
        return TrainerDataRepository.class;
    }

    @Override
    protected Key entityKeyFrom(TrainerData data)
    {
        return new Key(data.getClass(), data.name());
    }

    @Override
    public Optional<Season> season(String name)
    {
        return findByKey(new Key(SeasonData.class, name)).map(this::assembleSeason);
    }

    @Override
    public List<Season> seasons()
    {
        return all(SeasonData.class).map(this::assembleSeason).toList();
    }

    @Override
    public List<ContactData> contacts()
    {
        return all(ContactData.class).toList();
    }

    private <T extends TrainerData> Stream<T> all(Class<T> type)
    {
        return entities().stream().filter(type::isInstance).map(type::cast);
    }

    /// The order matters: references to data that is not in the season yet are ignored.
    private Season assembleSeason(TrainerData seasonData)
    {
        var name = seasonData.name();
        var season = new Season();
        all(TariffGroupData.class).forEach(group -> group.tariffs().stream()
            .filter(tariff -> tariff.season().equals(name))
            .forEach(tariff -> season.addTariffGroup(group.document(), tariff.amount())));
        all(QualificationData.class).forEach(qualification -> qualification.allowances().stream()
            .filter(allowance -> allowance.season().equals(name))
            .forEach(allowance ->
                season.addQualification(qualification.document(), allowance.amount())));
        all(TrainingGroupData.class).forEach(group -> group.practices().stream()
            .filter(practice -> practice.season().equals(name))
            .forEach(practice -> season.addTrainingGroup(
                group.document(), practice.tariffGroup(), practice.practicesPerWeek())));
        all(ContactData.class).forEach(contact -> {
            contact.assignments().stream()
                .filter(assignment -> assignment.season().equals(name))
                .forEach(assignment -> season.addAssignment(
                    contact, assignment.trainingGroup(), assignment.factor()));
            contact.qualifications().stream()
                .filter(qualification -> qualification.season().equals(name))
                .forEach(qualification ->
                    season.addQualification(contact, qualification.qualification()));
        });
        return season;
    }
}
