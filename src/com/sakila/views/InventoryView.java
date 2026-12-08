package com.sakila.views;

import com.sakila.controllers.Controller;
import com.sakila.models.Film;
import com.sakila.models.Inventory;
import com.sakila.models.Store;
import java.util.Scanner;

public final class InventoryView extends View<Inventory> {

    /**
     * Crea la vista.
     *
     * @param in  Scanner de la consola
     * @param ctl controlador de Inventory
     */
    public InventoryView(Scanner in, Controller<Inventory> ctl) {
        super(in, ctl);
    }

    @Override
    public String getName() {
        return "Inventario";
    }

    @Override
    public Inventory capture(Inventory cur) {
        Inventory e = cur == null ? new Inventory() : cur;
        e.setFilm(Prompt.fk(in, "Película", Film.class, e.getFilm(), true));
        e.setStore(Prompt.fk(in, "Tienda", Store.class, e.getStore(), true));
        return e;
    }
}
