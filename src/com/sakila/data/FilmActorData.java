package com.sakila.data;

import com.sakila.models.Actor;
import com.sakila.models.Film;
import com.sakila.models.FilmActor;
import java.sql.ResultSet;
import java.sql.SQLException;

public final class FilmActorData extends DataContext<FilmActor> {

    /**
     * Constructor: describe la tabla <code>film_actor</code>.
     */
    public FilmActorData() {
        super(FilmActor.class, "film_actor", new String[]{"actor_id", "film_id"}, false,
                new String[]{},
                new String[]{"CAST(actor_id AS CHAR)", "CAST(film_id AS CHAR)"},
                "actor_id", "last_update", "actor_id, film_id");
    }

    @Override
    protected FilmActor map(ResultSet rs) throws SQLException {
        FilmActor e = new FilmActor();
        e.setActor(ref(Actor.class, nint(rs, "actor_id")));
        e.setFilm(ref(Film.class, nint(rs, "film_id")));
        remember(e);
        return e;
    }

    @Override
    protected Object[] values(FilmActor e) {
        return new Object[]{};
    }

    @Override
    protected void assignKey(FilmActor e, long key) {
        // llave no autoincremental: no hay nada que asignar
    }
}
