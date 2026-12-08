package com.sakila.views;

import com.sakila.controllers.Controller;
import com.sakila.models.Customer;
import com.sakila.models.Inventory;
import com.sakila.models.Rental;
import com.sakila.models.Staff;
import java.time.LocalDateTime;
import java.util.Scanner;

public final class RentalView extends View<Rental> {

    /**
     * Crea la vista.
     *
     * @param in  Scanner de la consola
     * @param ctl controlador de Rental
     */
    public RentalView(Scanner in, Controller<Rental> ctl) {
        super(in, ctl);
    }

    @Override
    public String getName() {
        return "Rentas";
    }

    @Override
    public Rental capture(Rental cur) {
        Rental e = cur == null ? new Rental() : cur;
        e.setRentalDate(Prompt.dateTime(in, "Fecha de renta", e.getRentalDate() == null ? LocalDateTime.now() : e.getRentalDate(), true));
        e.setInventory(Prompt.fk(in, "Inventario", Inventory.class, e.getInventory(), true));
        e.setCustomer(Prompt.fk(in, "Cliente", Customer.class, e.getCustomer(), true));
        e.setReturnDate(Prompt.dateTime(in, "Fecha de devolución (opcional)", e.getReturnDate(), false));
        e.setStaff(Prompt.fk(in, "Empleado", Staff.class, e.getStaff(), true));
        return e;
    }
}
