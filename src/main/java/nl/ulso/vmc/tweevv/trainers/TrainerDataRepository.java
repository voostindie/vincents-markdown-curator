package nl.ulso.vmc.tweevv.trainers;

import nl.ulso.vmc.tweevv.trainers.TrainerData.ContactData;

import java.util.List;
import java.util.Optional;

/// Combines all [TrainerData] into [Season]s.
interface TrainerDataRepository
{
    /// @return a snapshot of the season with the given name, if it exists.
    Optional<Season> season(String name);

    /// @return snapshots of all seasons.
    List<Season> seasons();

    /// @return all contacts, trainers or not.
    List<ContactData> contacts();
}
