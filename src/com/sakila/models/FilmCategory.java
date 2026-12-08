package com.sakila.models;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class FilmCategory extends Entity {

    /** Columna <code>film_id</code> (llave foránea: objeto Film). */
    private Film film;
    /** Columna <code>category_id</code> (llave foránea: objeto Category). */
    private Category category;

    /** Constructor vacío. */
    public FilmCategory() {
    }

    /**
     * Constructor completo.
     *
     * @param film Película
     * @param category Categoría
     */
    public FilmCategory(Film film, Category category) {
        this.film = film;
        this.category = category;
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
     * Obtiene Categoría.
     *
     * @return Categoría
     */
    public Category getCategory() {
        return category;
    }

    /**
     * Asigna Categoría.
     *
     * @param category nuevo valor
     */
    public void setCategory(Category category) {
        this.category = category;
    }

    @Override
    public Object[] keyValues() {
        return new Object[]{idOf(film), idOf(category)};
    }

    @Override
    public String getLabel() {
        return lbl(film) + " -> " + lbl(category);
    }

    @Override
    protected Map<String, Object> fields() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("film_id", idOf(film));
        m.put("film", film == null ? null : film.getLabel());
        m.put("category_id", idOf(category));
        m.put("category", category == null ? null : category.getLabel());
        return m;
    }

    @Override
    public List<Entity> references() {
        List<Entity> r = new ArrayList<>();
        if (film != null) {
            r.add(film);
        }
        if (category != null) {
            r.add(category);
        }
        return r;
    }
}
