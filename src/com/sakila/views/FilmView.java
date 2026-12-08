package com.sakila.views;

import com.sakila.controllers.Controller;
import com.sakila.models.Film;
import com.sakila.models.Language;
import java.math.BigDecimal;
import java.util.Scanner;

public final class FilmView extends View<Film> {

    /**
     * Crea la vista.
     *
     * @param in  Scanner de la consola
     * @param ctl controlador de Film
     */
    public FilmView(Scanner in, Controller<Film> ctl) {
        super(in, ctl);
    }

    @Override
    public String getName() {
        return "Películas (Film)";
    }

    @Override
    public Film capture(Film cur) {
        Film e = cur == null ? new Film() : cur;
        e.setTitle(Prompt.text(in, "Título", e.getTitle(), true, 255));
        e.setDescription(Prompt.text(in, "Descripción (opcional)", e.getDescription(), false, 2000));
        e.setReleaseYear(Prompt.integer(in, "Año de estreno (opcional)", e.getReleaseYear(), false, 1901, 2155));
        e.setLanguage(Prompt.fk(in, "Idioma", Language.class, e.getLanguage(), true));
        e.setOriginalLanguage(Prompt.fk(in, "Idioma original (opcional)", Language.class, e.getOriginalLanguage(), false));
        e.setRentalDuration(Prompt.integer(in, "Días de renta", e.getRentalDuration() == null ? Integer.valueOf(3) : e.getRentalDuration(), true, 1, 255));
        e.setRentalRate(Prompt.decimal(in, "Tarifa de renta", e.getRentalRate() == null ? new BigDecimal("4.99") : e.getRentalRate(), true, new BigDecimal("0"), new BigDecimal("99.99")));
        e.setLength(Prompt.integer(in, "Duración en minutos (opcional)", e.getLength(), false, 1, 65535));
        e.setReplacementCost(Prompt.decimal(in, "Costo de reposición", e.getReplacementCost() == null ? new BigDecimal("19.99") : e.getReplacementCost(), true, new BigDecimal("0"), new BigDecimal("999.99")));
        e.setRating(Prompt.choice(in, "Clasificación", e.getRating() == null ? "G" : e.getRating(), "G", "PG", "PG-13", "R", "NC-17"));
        e.setSpecialFeatures(Prompt.multiChoice(in, "Características especiales (opcional)", e.getSpecialFeatures(), "Trailers", "Commentaries", "Deleted Scenes", "Behind the Scenes"));
        return e;
    }
}
