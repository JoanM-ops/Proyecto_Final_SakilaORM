package com.sakila.controllers;

import com.sakila.models.Actor;
import com.sakila.data.Managers;

public class ActorController extends Controller<Actor> {

    /** Crea el controlador enlazado al modelo de Actor. */
    public ActorController() {
        super(Managers.of(Actor.class));
    }
}
