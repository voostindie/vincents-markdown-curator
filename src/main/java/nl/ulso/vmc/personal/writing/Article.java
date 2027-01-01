package nl.ulso.vmc.personal.writing;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

public record Article(String title, Optional<LocalDate> date)
    implements Comparable<Article>
{
    public String link()
    {
        return "[[" + title + "]]";
    }

    public String dateLink()
    {
        return date.map(d -> "[[" + d + "]]").orElse("");
    }

    @Override
    public boolean equals(Object o)
    {
        if (o == null || getClass() != o.getClass())
        {
            return false;
        }
        Article article = (Article) o;
        return Objects.equals(title, article.title) &&
               Objects.equals(date, article.date);
    }

    @Override
    public int hashCode()
    {
        return Objects.hashCode(title);
    }

    /// Orders articles by date; articles without a date come before all others.
    @Override
    public int compareTo(Article o)
    {
        return date.orElse(LocalDate.MIN).compareTo(o.date.orElse(LocalDate.MIN));
    }

    @Override
    public String toString()
    {
        return title;
    }
}
