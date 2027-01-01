package nl.ulso.vmc.tweevv.volunteers;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ActivityTest
{
    private static final Season SEASON = new Season(2026);

    @Test
    void firstLinkIsTheNameAndTheRestIsTheRole()
    {
        var activity = Activity.fromLine("- [[2026-2027]]: [[Trainer]] van [[MA1]]").orElseThrow();
        assertThat(activity)
            .isEqualTo(new Activity(SEASON, "Trainer", "[[Trainer]] van [[MA1]]"));
        assertThat(activity.role()).isEqualTo("van [[MA1]]");
    }

    @Test
    void descriptionWithoutLinkIsTheNameAndHasNoRole()
    {
        var activity = Activity.fromLine("- 2026-2027: Bar").orElseThrow();
        assertThat(activity).isEqualTo(new Activity(SEASON, "Bar", "Bar"));
        assertThat(activity.role()).isEmpty();
    }

    @Test
    void otherLinesAreNotActivities()
    {
        assertThat(Activity.fromLine("")).isEmpty();
        assertThat(Activity.fromLine("2026-2027: Bar")).isEmpty();
        assertThat(Activity.fromLine("- 2026-2027 Bar")).isEmpty();
        assertThat(Activity.fromLine("- Ooit: Bar")).isEmpty();
    }
}
