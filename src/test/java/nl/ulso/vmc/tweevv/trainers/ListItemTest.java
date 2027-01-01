package nl.ulso.vmc.tweevv.trainers;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class ListItemTest
{
    @Test
    void itemWithValue()
    {
        assertThat(ListItem.fromLine("- [[2026-2027]]: [[Jeugd]]: €1,-"))
            .contains(new ListItem("2026-2027", Optional.of("[[Jeugd]]: €1,-")));
    }

    @Test
    void itemWithoutValue()
    {
        assertThat(ListItem.fromLine("- [[Coach]]"))
            .contains(new ListItem("Coach", Optional.empty()));
    }

    @Test
    void otherLinesAreNotItems()
    {
        assertThat(ListItem.fromLine("")).isEmpty();
        assertThat(ListItem.fromLine("[[Coach]]")).isEmpty();
        assertThat(ListItem.fromLine("- Coach")).isEmpty();
        assertThat(ListItem.fromLine("- Coach: [[Jane]]")).isEmpty();
        assertThat(ListItem.fromLine("- [[Coach]] [[Trainer]]")).isEmpty();
    }
}
