package com.sakila.data;

import com.sakila.models.Film;
import com.sakila.models.Language;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;

public final class FilmData extends DataContext<Film> {

    /**
     * Constructor: describe la tabla <code>film</code>.
     */
    public FilmData() {
        super(Film.class, "film", new String[]{"film_id"}, true,
                new String[]{"title", "description", "release_year", "language_id", "original_language_id", "rental_duration", "rental_rate", "length", "replacement_cost", "rating", "special_features"},
                new String[]{"title", "CAST(film_id AS CHAR)"},
                "language_id", "last_update", "title");
    }

    @Override
    protected Film map(ResultSet rs) throws SQLException {
        Film e = new Film();
        e.setFilmId(rs.getInt("film_id"));
        remember(e);
        e.setTitle(rs.getString("title"));
        e.setDescription(rs.getString("description"));
        e.setReleaseYear(nyear(rs, "release_year"));
        e.setLanguage(ref(Language.class, nint(rs, "language_id")));
        e.setOriginalLanguage(ref(Language.class, nint(rs, "original_language_id")));
        e.setRentalDuration(nint(rs, "rental_duration"));
        e.setRentalRate(dec(rs, "rental_rate"));
        e.setLength(nint(rs, "length"));
        e.setReplacementCost(dec(rs, "replacement_cost"));
        e.setRating(rs.getString("rating"));
        e.setSpecialFeatures(rs.getString("special_features"));
        return e;
    }

    @Override
    protected Object[] values(Film e) {
        return new Object[]{e.getTitle(), e.getDescription(), e.getReleaseYear(), fkId(e.getLanguage()), fkId(e.getOriginalLanguage()), e.getRentalDuration() == null ? Integer.valueOf(3) : e.getRentalDuration(), e.getRentalRate() == null ? new BigDecimal("4.99") : e.getRentalRate(), e.getLength(), e.getReplacementCost() == null ? new BigDecimal("19.99") : e.getReplacementCost(), e.getRating() == null ? "G" : e.getRating(), e.getSpecialFeatures()};
    }

    @Override
    protected void assignKey(Film e, long key) {
        e.setFilmId((int) key);
    }
}
