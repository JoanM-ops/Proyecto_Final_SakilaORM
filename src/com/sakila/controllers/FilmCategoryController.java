package com.sakila.controllers;

import com.sakila.models.FilmCategory;
import com.sakila.data.Managers;

public class FilmCategoryController extends Controller<FilmCategory> {

    /** Crea el controlador enlazado al modelo de FilmCategory. */
    public FilmCategoryController() {
        super(Managers.of(FilmCategory.class));
    }
}
