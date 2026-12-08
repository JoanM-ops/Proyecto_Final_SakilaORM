package com.sakila.controllers;

import com.sakila.models.FilmText;
import com.sakila.data.Managers;

public class FilmTextController extends Controller<FilmText> {

    /** Crea el controlador enlazado al modelo de FilmText. */
    public FilmTextController() {
        super(Managers.of(FilmText.class));
    }
}
