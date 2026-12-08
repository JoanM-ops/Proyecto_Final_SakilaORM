package com.sakila.views;

import com.sakila.controllers.Controller;
import com.sakila.models.Country;
import java.util.Scanner;

public final class CountryView extends View<Country> {

    /**
     * Crea la vista.
     *
     * @param in  Scanner de la consola
     * @param ctl controlador de Country
     */
    public CountryView(Scanner in, Controller<Country> ctl) {
        super(in, ctl);
    }

    @Override
    public String getName() {
        return "Países";
    }

    @Override
    public Country capture(Country cur) {
        Country e = cur == null ? new Country() : cur;
        e.setName(Prompt.text(in, "País", e.getName(), true, 50));
        return e;
    }
}
