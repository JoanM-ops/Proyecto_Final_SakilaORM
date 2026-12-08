package com.sakila.controllers;

import com.sakila.models.City;
import com.sakila.data.Managers;

public class CityController extends Controller<City> {

    /** Crea el controlador enlazado al modelo de City. */
    public CityController() {
        super(Managers.of(City.class));
    }
}
