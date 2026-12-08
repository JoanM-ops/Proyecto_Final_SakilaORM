package com.sakila.views;

import com.sakila.controllers.Controller;
import com.sakila.models.City;
import com.sakila.models.Country;
import java.util.Scanner;

public final class CityView extends View<City> {

    /**
     * Crea la vista.
     *
     * @param in  Scanner de la consola
     * @param ctl controlador de City
     */
    public CityView(Scanner in, Controller<City> ctl) {
        super(in, ctl);
    }

    @Override
    public String getName() {
        return "Ciudades";
    }

    @Override
    public City capture(City cur) {
        City e = cur == null ? new City() : cur;
        e.setName(Prompt.text(in, "Ciudad", e.getName(), true, 50));
        e.setCountry(Prompt.fk(in, "País", Country.class, e.getCountry(), true));
        return e;
    }
}
