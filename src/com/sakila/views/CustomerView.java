package com.sakila.views;

import com.sakila.controllers.Controller;
import com.sakila.models.Address;
import com.sakila.models.Customer;
import com.sakila.models.Store;
import com.sakila.util.Validator;
import java.time.LocalDateTime;
import java.util.Scanner;

public final class CustomerView extends View<Customer> {

    /**
     * Crea la vista.
     *
     * @param in  Scanner de la consola
     * @param ctl controlador de Customer
     */
    public CustomerView(Scanner in, Controller<Customer> ctl) {
        super(in, ctl);
    }

    @Override
    public String getName() {
        return "Clientes";
    }

    @Override
    public Customer capture(Customer cur) {
        Customer e = cur == null ? new Customer() : cur;
        e.setStore(Prompt.fk(in, "Tienda", Store.class, e.getStore(), true));
        e.setFirstName(Prompt.text(in, "Nombre", e.getFirstName(), true, 45));
        e.setLastName(Prompt.text(in, "Apellido", e.getLastName(), true, 45));
        e.setEmail(Prompt.pattern(in, "Correo (opcional)", e.getEmail(), false, 50, Validator.EMAIL, "formato inválido"));
        e.setAddress(Prompt.fk(in, "Dirección", Address.class, e.getAddress(), true));
        e.setCreateDate(Prompt.dateTime(in, "Fecha de creación", e.getCreateDate() == null ? LocalDateTime.now() : e.getCreateDate(), true));
        return e;
    }
}
