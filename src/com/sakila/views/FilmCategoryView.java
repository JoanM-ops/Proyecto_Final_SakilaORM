package com.sakila.views;

import com.sakila.controllers.Controller;
import com.sakila.models.Category;
import com.sakila.models.Film;
import com.sakila.models.FilmCategory;
import java.util.Scanner;

public final class FilmCategoryView extends View<FilmCategory> {

    /**
     * Crea la vista.
     *
     * @param in  Scanner de la consola
     * @param ctl controlador de FilmCategory
     */
    public FilmCategoryView(Scanner in, Controller<FilmCategory> ctl) {
        super(in, ctl);
    }

    @Override
    public String getName() {
        return "Film-Categoría";
    }

    @Override
    protected Object askKey() {
        return new Object[]{Prompt.integer(in, "ID de Película", null, true, 1, Integer.MAX_VALUE), Prompt.integer(in, "ID de Categoría", null, true, 1, Integer.MAX_VALUE)};
    }

    @Override
    public FilmCategory capture(FilmCategory cur) {
        FilmCategory e = cur == null ? new FilmCategory() : cur;
        if (cur == null) {
            e.setFilm(Prompt.fk(in, "Película", Film.class, e.getFilm(), true));
        }
        if (cur == null) {
            e.setCategory(Prompt.fk(in, "Categoría", Category.class, e.getCategory(), true));
        }
        return e;
    }
}
