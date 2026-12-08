package com.sakila.views;

import com.sakila.controllers.Controller;
import com.sakila.models.Film;
import com.sakila.models.FilmText;
import java.util.Scanner;

public final class FilmTextView extends View<FilmText> {

    /**
     * Crea la vista.
     *
     * @param in  Scanner de la consola
     * @param ctl controlador de FilmText
     */
    public FilmTextView(Scanner in, Controller<FilmText> ctl) {
        super(in, ctl);
    }

    @Override
    public String getName() {
        return "Film-Texto (solo lectura)";
    }

    @Override
    public FilmText capture(FilmText cur) {
        FilmText e = cur == null ? new FilmText() : cur;
        if (cur == null) {
            e.setFilm(Prompt.fk(in, "Película", Film.class, e.getFilm(), true));
        }
        e.setTitle(Prompt.text(in, "Título", e.getTitle(), true, 255));
        e.setDescription(Prompt.text(in, "Descripción", e.getDescription(), false, 2000));
        return e;
    }
}
