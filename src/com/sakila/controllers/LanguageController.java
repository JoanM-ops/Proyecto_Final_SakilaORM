package com.sakila.controllers;

import com.sakila.models.Language;
import com.sakila.data.Managers;

public class LanguageController extends Controller<Language> {

    /** Crea el controlador enlazado al modelo de Language. */
    public LanguageController() {
        super(Managers.of(Language.class));
    }
}
