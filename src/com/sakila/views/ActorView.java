package com.sakila.views;

import com.sakila.controllers.Controller;
import com.sakila.models.Actor;
import java.util.Scanner;

public final class ActorView extends View<Actor> {

    /**
     * Crea la vista.
     *
     * @param in  Scanner de la consola
     * @param ctl controlador de Actor
     */
    public ActorView(Scanner in, Controller<Actor> ctl) {
        super(in, ctl);
    }

    @Override
    public String getName() {
        return "Actores";
    }

    @Override
    public Actor capture(Actor cur) {
        Actor e = cur == null ? new Actor() : cur;
        e.setFirstName(Prompt.text(in, "Nombre", e.getFirstName(), true, 45));
        e.setLastName(Prompt.text(in, "Apellido", e.getLastName(), true, 45));
        return e;
    }
}
