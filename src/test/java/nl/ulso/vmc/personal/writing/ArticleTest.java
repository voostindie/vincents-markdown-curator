package nl.ulso.vmc.personal.writing;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class ArticleTest
{
    private static final Article OLD = article("Old", LocalDate.of(2026, 12, 20));
    private static final Article NEW = article("New", LocalDate.of(2027, 1, 1));
    private static final Article DRAFT = article("Draft", null);
    private static final Article IDEA = article("Idea", null);

    @Test
    void articlesAreOrderedByDate()
    {
        assertThat(OLD).isLessThan(NEW);
        assertThat(NEW).isGreaterThan(OLD);
    }

    @Test
    void articlesWithoutDateComeFirst()
    {
        assertThat(DRAFT).isLessThan(OLD);
        assertThat(OLD).isGreaterThan(DRAFT);
    }

    @Test
    void articlesWithoutDateAreOrderedEqually()
    {
        assertThat(DRAFT).isEqualByComparingTo(IDEA);
        assertThat(IDEA).isEqualByComparingTo(DRAFT);
    }

    private static Article article(String title, LocalDate date)
    {
        return new Article(title, Optional.ofNullable(date));
    }
}
