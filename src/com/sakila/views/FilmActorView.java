package com.sakila.views;

import com.sakila.controllers.Controller;
import com.sakila.models.Actor;
import com.sakila.models.Film;
import com.sakila.models.FilmActor;
import java.util.Scanner;

public final class FilmActorView extends View<FilmActor> {

    /**
     * Crea la vista.
     *
     * @param in  Scanner de la consola
     * @param ctl controlador de FilmActor
     */
    public FilmActorView(Scanner in, Controller<FilmActor> ctl) {
        super(in, ctl);
    }

    @Override
    public String getName() {
        return "Reparto (Film-Actor)";
    }

    @Override
    protected Object askKey() {
        return new Object[]{Prompt.integer(in, "ID de Actor", null, true, 1, Integer.MAX_VALUE), Prompt.integer(in, "ID de Película", null, true, 1, Integer.MAX_VALUE)};
    }

    @Override
    public FilmActor capture(FilmActor cur) {
        FilmActor e = cur == null ? new FilmActor() : cur;
        if (cur == null) {
            e.setActor(Prompt.fk(in, "Actor", Actor.class, e.getActor(), true));
        }
        if (cur == null) {
            e.setFilm(Prompt.fk(in, "Película", Film.class, e.getFilm(), true));
        }
        return e;
    }
}
