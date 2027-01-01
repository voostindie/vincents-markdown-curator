package nl.ulso.vmc.tweevv.trainers;

import jakarta.inject.Inject;
import nl.ulso.curator.query.*;

import java.util.List;
import java.util.Map;

import static java.util.Comparator.comparing;
import static java.util.stream.Collectors.joining;
import static nl.ulso.curator.query.QueryResult.Alignment.LEFT;
import static nl.ulso.curator.query.QueryResult.Alignment.RIGHT;
import static nl.ulso.curator.query.QueryResult.table;

/// Generates a table of all training groups in a season, including their trainers.
final class TrainingGroupQuery
    extends SeasonQueryTemplate
{
    private static final String TRAINING_GROUP_COLUMN = "Trainingsgroep";
    private static final String TARIFF_GROEP_COLUMN = "Tariefgroep";
    private static final String PRACTICES_COLUMN = "Trainingen";
    private static final String TRAINER_COLUMN = "Trainer(s)";

    @Inject
    TrainingGroupQuery(TrainerDataRepository repository)
    {
        super(repository);
    }

    @Override
    public String name()
    {
        return "traininggroups";
    }

    @Override
    public String description()
    {
        return "List all training groups in a season";
    }

    @Override
    protected QueryResult runFor(Season season, QueryDefinition definition)
    {
        return table(
            List.of(TRAINING_GROUP_COLUMN, TARIFF_GROEP_COLUMN, PRACTICES_COLUMN, TRAINER_COLUMN),
            List.of(LEFT, LEFT, RIGHT, LEFT),
            season.trainingGroups()
                .sorted(comparing(TrainingGroup::name))
                .map(trainingGroup ->
                    Map.of(
                        TRAINING_GROUP_COLUMN, trainingGroup.link(),
                        TARIFF_GROEP_COLUMN, trainingGroup.tariffGroup().link(),
                        PRACTICES_COLUMN, toNumberString(trainingGroup.practicesPerWeek()),
                        TRAINER_COLUMN, season.trainersFor(trainingGroup)
                            .sorted(comparing(Trainer::name))
                            .map(trainer ->
                            {
                                var factor = trainer.factorFor(trainingGroup);
                                if (factor.doubleValue() == 1.0)
                                {
                                    return trainer.link();
                                }
                                return trainer.link() + " (" + toPercentageString(factor) + ")";
                            })
                            .collect(joining(", "))
                    )
                )
                .toList()
        );
    }
}
