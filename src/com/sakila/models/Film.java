package com.sakila.models;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Film extends Entity {

    /** Columna <code>film_id</code>. */
    private Integer filmId;
    /** Columna <code>title</code>. */
    private String title;
    /** Columna <code>description</code>. */
    private String description;
    /** Columna <code>release_year</code>. */
    private Integer releaseYear;
    /** Columna <code>language_id</code> (llave foránea: objeto Language). */
    private Language language;
    /** Columna <code>original_language_id</code> (llave foránea: objeto Language). */
    private Language originalLanguage;
    /** Columna <code>rental_duration</code>. */
    private Integer rentalDuration;
    /** Columna <code>rental_rate</code>. */
    private BigDecimal rentalRate;
    /** Columna <code>length</code>. */
    private Integer length;
    /** Columna <code>replacement_cost</code>. */
    private BigDecimal replacementCost;
    /** Columna <code>rating</code>. */
    private String rating;
    /** Columna <code>special_features</code>. */
    private String specialFeatures;

    /** Constructor vacío. */
    public Film() {
    }

    /**
     * Constructor completo.
     *
     * @param filmId ID
     * @param title Título
     * @param description Descripción (opcional)
     * @param releaseYear Año de estreno (opcional)
     * @param language Idioma
     * @param originalLanguage Idioma original (opcional)
     * @param rentalDuration Días de renta
     * @param rentalRate Tarifa de renta
     * @param length Duración en minutos (opcional)
     * @param replacementCost Costo de reposición
     * @param rating Clasificación
     * @param specialFeatures Características especiales (opcional)
     */
    public Film(Integer filmId, String title, String description, Integer releaseYear, Language language, Language originalLanguage, Integer rentalDuration, BigDecimal rentalRate, Integer length, BigDecimal replacementCost, String rating, String specialFeatures) {
        this.filmId = filmId;
        this.title = title;
        this.description = description;
        this.releaseYear = releaseYear;
        this.language = language;
        this.originalLanguage = originalLanguage;
        this.rentalDuration = rentalDuration;
        this.rentalRate = rentalRate;
        this.length = length;
        this.replacementCost = replacementCost;
        this.rating = rating;
        this.specialFeatures = specialFeatures;
    }

    /**
     * Obtiene ID.
     *
     * @return ID
     */
    public Integer getFilmId() {
        return filmId;
    }

    /**
     * Asigna ID.
     *
     * @param filmId nuevo valor
     */
    public void setFilmId(Integer filmId) {
        this.filmId = filmId;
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
     * Obtiene Descripción (opcional).
     *
     * @return Descripción (opcional)
     */
    public String getDescription() {
        return description;
    }

    /**
     * Asigna Descripción (opcional).
     *
     * @param description nuevo valor
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Obtiene Año de estreno (opcional).
     *
     * @return Año de estreno (opcional)
     */
    public Integer getReleaseYear() {
        return releaseYear;
    }

    /**
     * Asigna Año de estreno (opcional).
     *
     * @param releaseYear nuevo valor
     */
    public void setReleaseYear(Integer releaseYear) {
        this.releaseYear = releaseYear;
    }

    /**
     * Obtiene Idioma.
     *
     * @return Idioma
     */
    public Language getLanguage() {
        return language;
    }

    /**
     * Asigna Idioma.
     *
     * @param language nuevo valor
     */
    public void setLanguage(Language language) {
        this.language = language;
    }

    /**
     * Obtiene Idioma original (opcional).
     *
     * @return Idioma original (opcional)
     */
    public Language getOriginalLanguage() {
        return originalLanguage;
    }

    /**
     * Asigna Idioma original (opcional).
     *
     * @param originalLanguage nuevo valor
     */
    public void setOriginalLanguage(Language originalLanguage) {
        this.originalLanguage = originalLanguage;
    }

    /**
     * Obtiene Días de renta.
     *
     * @return Días de renta
     */
    public Integer getRentalDuration() {
        return rentalDuration;
    }

    /**
     * Asigna Días de renta.
     *
     * @param rentalDuration nuevo valor
     */
    public void setRentalDuration(Integer rentalDuration) {
        this.rentalDuration = rentalDuration;
    }

    /**
     * Obtiene Tarifa de renta.
     *
     * @return Tarifa de renta
     */
    public BigDecimal getRentalRate() {
        return rentalRate;
    }

    /**
     * Asigna Tarifa de renta.
     *
     * @param rentalRate nuevo valor
     */
    public void setRentalRate(BigDecimal rentalRate) {
        this.rentalRate = rentalRate;
    }

    /**
     * Obtiene Duración en minutos (opcional).
     *
     * @return Duración en minutos (opcional)
     */
    public Integer getLength() {
        return length;
    }

    /**
     * Asigna Duración en minutos (opcional).
     *
     * @param length nuevo valor
     */
    public void setLength(Integer length) {
        this.length = length;
    }

    /**
     * Obtiene Costo de reposición.
     *
     * @return Costo de reposición
     */
    public BigDecimal getReplacementCost() {
        return replacementCost;
    }

    /**
     * Asigna Costo de reposición.
     *
     * @param replacementCost nuevo valor
     */
    public void setReplacementCost(BigDecimal replacementCost) {
        this.replacementCost = replacementCost;
    }

    /**
     * Obtiene Clasificación.
     *
     * @return Clasificación
     */
    public String getRating() {
        return rating;
    }

    /**
     * Asigna Clasificación.
     *
     * @param rating nuevo valor
     */
    public void setRating(String rating) {
        this.rating = rating;
    }

    /**
     * Obtiene Características especiales (opcional).
     *
     * @return Características especiales (opcional)
     */
    public String getSpecialFeatures() {
        return specialFeatures;
    }

    /**
     * Asigna Características especiales (opcional).
     *
     * @param specialFeatures nuevo valor
     */
    public void setSpecialFeatures(String specialFeatures) {
        this.specialFeatures = specialFeatures;
    }

    @Override
    public Object[] keyValues() {
        return new Object[]{filmId};
    }

    @Override
    public String getLabel() {
        return title + " (" + releaseYear + ") [" + rating + "] $" + rentalRate;
    }

    @Override
    protected Map<String, Object> fields() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("film_id", filmId);
        m.put("title", title);
        m.put("description", description);
        m.put("release_year", releaseYear);
        m.put("language_id", idOf(language));
        m.put("language", language == null ? null : language.getLabel());
        m.put("original_language_id", idOf(originalLanguage));
        m.put("original_language", originalLanguage == null ? null : originalLanguage.getLabel());
        m.put("rental_duration", rentalDuration);
        m.put("rental_rate", rentalRate);
        m.put("length", length);
        m.put("replacement_cost", replacementCost);
        m.put("rating", rating);
        m.put("special_features", specialFeatures);
        return m;
    }

    @Override
    public List<Entity> references() {
        List<Entity> r = new ArrayList<>();
        if (language != null) {
            r.add(language);
        }
        if (originalLanguage != null) {
            r.add(originalLanguage);
        }
        return r;
    }
}
