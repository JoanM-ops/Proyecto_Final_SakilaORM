package com.sakila.views;

import com.sakila.controllers.Controller;
import com.sakila.models.Address;
import com.sakila.models.City;
import com.sakila.util.Validator;
import java.util.Scanner;

public final class AddressView extends View<Address> {

    /**
     * Crea la vista.
     *
     * @param in  Scanner de la consola
     * @param ctl controlador de Address
     */
    public AddressView(Scanner in, Controller<Address> ctl) {
        super(in, ctl);
    }

    @Override
    public String getName() {
        return "Direcciones";
    }

    @Override
    public Address capture(Address cur) {
        Address e = cur == null ? new Address() : cur;
        e.setAddress(Prompt.text(in, "Dirección", e.getAddress(), true, 50));
        e.setAddress2(Prompt.text(in, "Dirección 2 (opcional)", e.getAddress2(), false, 50));
        e.setDistrict(Prompt.text(in, "Distrito/Provincia", e.getDistrict(), true, 20));
        e.setCity(Prompt.fk(in, "Ciudad", City.class, e.getCity(), true));
        e.setPostalCode(Prompt.pattern(in, "Código postal (opcional)", e.getPostalCode(), false, 10, Validator.POSTAL, "formato inválido"));
        e.setPhone(Prompt.pattern(in, "Teléfono", e.getPhone(), true, 20, Validator.PHONE, "formato inválido"));
        return e;
    }
}
