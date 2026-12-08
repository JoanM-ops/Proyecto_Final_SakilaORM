package com.sakila.views;

import com.sakila.controllers.Controller;
import com.sakila.models.Address;
import com.sakila.models.Staff;
import com.sakila.models.Store;
import java.util.Scanner;

public final class StoreView extends View<Store> {

    /**
     * Crea la vista.
     *
     * @param in  Scanner de la consola
     * @param ctl controlador de Store
     */
    public StoreView(Scanner in, Controller<Store> ctl) {
        super(in, ctl);
    }

    @Override
    public String getName() {
        return "Tiendas";
    }

    @Override
    public Store capture(Store cur) {
        Store e = cur == null ? new Store() : cur;
        e.setManager(Prompt.fk(in, "Gerente (Staff)", Staff.class, e.getManager(), true));
        e.setAddress(Prompt.fk(in, "Dirección", Address.class, e.getAddress(), true));
        return e;
    }
}
