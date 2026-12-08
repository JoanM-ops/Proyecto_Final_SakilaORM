package com.sakila.data;

import com.sakila.models.Film;
import com.sakila.models.FilmText;
import java.sql.ResultSet;
import java.sql.SQLException;

public final class FilmTextData extends DataContext<FilmText> {

    /**
     * Constructor: describe la tabla <code>film_text</code>.
     */
    public FilmTextData() {
        super(FilmText.class, "film_text", new String[]{"film_id"}, false,
                new String[]{"title", "description"},
                new String[]{"title", "description"},
                "film_id", null, "film_id");
    }

    @Override
    protected FilmText map(ResultSet rs) throws SQLException {
        FilmText e = new FilmText();
        e.setFilm(ref(Film.class, nint(rs, "film_id")));
        remember(e);
        e.setTitle(rs.getString("title"));
        e.setDescription(rs.getString("description"));
        return e;
    }

    @Override
    protected Object[] values(FilmText e) {
        return new Object[]{e.getTitle(), e.getDescription()};
    }

    @Override
    protected void assignKey(FilmText e, long key) {
        // llave no autoincremental: no hay nada que asignar
    }

    @Override
    protected boolean readOnly() {
        return true;
    }
}
