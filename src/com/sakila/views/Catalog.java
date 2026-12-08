package com.sakila.views;

import com.sakila.controllers.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public final class Catalog {

    /** Constructor privado: clase utilitaria. */
    private Catalog() {
    }

    /**
     * Crea todas las vistas CRUD, cada una con su controlador.
     *
     * @param in Scanner de la consola
     * @return lista de vistas
     */
    public static List<View<?>> views(Scanner in) {
        List<View<?>> v = new ArrayList<>();
        v.add(new ActorView(in, new ActorController()));
        v.add(new AddressView(in, new AddressController()));
        v.add(new CategoryView(in, new CategoryController()));
        v.add(new CityView(in, new CityController()));
        v.add(new CountryView(in, new CountryController()));
        v.add(new CustomerView(in, new CustomerController()));
        v.add(new FilmView(in, new FilmController()));
        v.add(new FilmActorView(in, new FilmActorController()));
        v.add(new FilmCategoryView(in, new FilmCategoryController()));
        v.add(new FilmTextView(in, new FilmTextController()));
        v.add(new InventoryView(in, new InventoryController()));
        v.add(new LanguageView(in, new LanguageController()));
        v.add(new PaymentView(in, new PaymentController()));
        v.add(new RentalView(in, new RentalController()));
        v.add(new StaffView(in, new StaffController()));
        v.add(new StoreView(in, new StoreController()));
        return v;
    }
}
