package com.sakila.data;

import com.sakila.models.Category;
import com.sakila.models.Film;
import com.sakila.models.FilmCategory;
import java.sql.ResultSet;
import java.sql.SQLException;

public final class FilmCategoryData extends DataContext<FilmCategory> {

    /**
     * Constructor: describe la tabla <code>film_category</code>.
     */
    public FilmCategoryData() {
        super(FilmCategory.class, "film_category", new String[]{"film_id", "category_id"}, false,
                new String[]{},
                new String[]{"CAST(film_id AS CHAR)", "CAST(category_id AS CHAR)"},
                "category_id", "last_update", "film_id, category_id");
    }

    @Override
    protected FilmCategory map(ResultSet rs) throws SQLException {
        FilmCategory e = new FilmCategory();
        e.setFilm(ref(Film.class, nint(rs, "film_id")));
        e.setCategory(ref(Category.class, nint(rs, "category_id")));
        remember(e);
        return e;
    }

    @Override
    protected Object[] values(FilmCategory e) {
        return new Object[]{};
    }

    @Override
    protected void assignKey(FilmCategory e, long key) {
        // llave no autoincremental: no hay nada que asignar
    }
}
