package com.sakila.models;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class FilmActor extends Entity {

    /** Columna <code>actor_id</code> (llave foránea: objeto Actor). */
    private Actor actor;
    /** Columna <code>film_id</code> (llave foránea: objeto Film). */
    private Film film;

    /** Constructor vacío. */
    public FilmActor() {
    }

    /**
     * Constructor completo.
     *
     * @param actor Actor
     * @param film Película
     */
    public FilmActor(Actor actor, Film film) {
        this.actor = actor;
        this.film = film;
    }

    /**
     * Obtiene Actor.
     *
     * @return Actor
     */
    public Actor getActor() {
        return actor;
    }

    /**
     * Asigna Actor.
     *
     * @param actor nuevo valor
     */
    public void setActor(Actor actor) {
        this.actor = actor;
    }

    /**
     * Obtiene Película.
     *
     * @return Película
     */
    public Film getFilm() {
        return film;
    }

    /**
     * Asigna Película.
     *
     * @param film nuevo valor
     */
    public void setFilm(Film film) {
        this.film = film;
    }

    @Override
    public Object[] keyValues() {
        return new Object[]{idOf(actor), idOf(film)};
    }

    @Override
    public String getLabel() {
        return lbl(actor) + " -> " + lbl(film);
    }

    @Override
    protected Map<String, Object> fields() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("actor_id", idOf(actor));
        m.put("actor", actor == null ? null : actor.getLabel());
        m.put("film_id", idOf(film));
        m.put("film", film == null ? null : film.getLabel());
        return m;
    }

    @Override
    public List<Entity> references() {
        List<Entity> r = new ArrayList<>();
        if (actor != null) {
            r.add(actor);
        }
        if (film != null) {
            r.add(film);
        }
        return r;
    }
}
