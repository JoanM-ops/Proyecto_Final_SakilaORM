package com.sakila.controllers;

import com.sakila.models.Country;
import com.sakila.data.Managers;

public class CountryController extends Controller<Country> {

    /** Crea el controlador enlazado al modelo de Country. */
    public CountryController() {
        super(Managers.of(Country.class));
    }
}
