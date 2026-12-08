package com.sakila.models;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class FilmText extends Entity {

    /** Columna <code>film_id</code> (llave foránea: objeto Film). */
    private Film film;
    /** Columna <code>title</code>. */
    private String title;
    /** Columna <code>description</code>. */
    private String description;

    /** Constructor vacío. */
    public FilmText() {
    }

    /**
     * Constructor completo.
     *
     * @param film Película
     * @param title Título
     * @param description Descripción
     */
    public FilmText(Film film, String title, String description) {
        this.film = film;
        this.title = title;
        this.description = description;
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

    /**
     * Obtiene Título.
     *
     * @return Título
     */
    public String getTitle() {
        return title;
    }

    /**
     * Asigna Título.
     *
     * @param title nuevo valor
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * Obtiene Descripción.
     *
     * @return Descripción
     */
    public String getDescription() {
        return description;
    }

    /**
     * Asigna Descripción.
     *
     * @param description nuevo valor
     */
    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public Object[] keyValues() {
        return new Object[]{idOf(film)};
    }

    @Override
    public String getLabel() {
        return title;
    }

    @Override
    protected Map<String, Object> fields() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("film_id", idOf(film));
        m.put("film", film == null ? null : film.getLabel());
        m.put("title", title);
        m.put("description", description);
        return m;
    }

    @Override
    public List<Entity> references() {
        List<Entity> r = new ArrayList<>();
        if (film != null) {
            r.add(film);
        }
        return r;
    }
}
