package com.sakila.views;

import com.sakila.controllers.Controller;
import com.sakila.models.Address;
import com.sakila.models.Staff;
import com.sakila.models.Store;
import com.sakila.util.Validator;
import java.util.Scanner;

public final class StaffView extends View<Staff> {

    /**
     * Crea la vista.
     *
     * @param in  Scanner de la consola
     * @param ctl controlador de Staff
     */
    public StaffView(Scanner in, Controller<Staff> ctl) {
        super(in, ctl);
    }

    @Override
    public String getName() {
        return "Empleados";
    }

    @Override
    public Staff capture(Staff cur) {
        Staff e = cur == null ? new Staff() : cur;
        e.setFirstName(Prompt.text(in, "Nombre", e.getFirstName(), true, 45));
        e.setLastName(Prompt.text(in, "Apellido", e.getLastName(), true, 45));
        e.setAddress(Prompt.fk(in, "Dirección", Address.class, e.getAddress(), true));
        e.setEmail(Prompt.pattern(in, "Correo (opcional)", e.getEmail(), false, 50, Validator.EMAIL, "formato inválido"));
        e.setStore(Prompt.fk(in, "Tienda", Store.class, e.getStore(), true));
        e.setUsername(Prompt.pattern(in, "Usuario", e.getUsername(), true, 16, Validator.USERNAME, "formato inválido"));
        e.setPassword(Prompt.password(in, "Contraseña", e.getPassword(), cur == null));
        return e;
    }
}
