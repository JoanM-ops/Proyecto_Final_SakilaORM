package com.sakila.controllers;

import com.sakila.models.FilmActor;
import com.sakila.data.Managers;

public class FilmActorController extends Controller<FilmActor> {

    /** Crea el controlador enlazado al modelo de FilmActor. */
    public FilmActorController() {
        super(Managers.of(FilmActor.class));
    }
}
