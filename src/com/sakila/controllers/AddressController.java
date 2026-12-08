package com.sakila.controllers;

import com.sakila.models.Address;
import com.sakila.data.Managers;

public class AddressController extends Controller<Address> {

    /** Crea el controlador enlazado al modelo de Address. */
    public AddressController() {
        super(Managers.of(Address.class));
    }
}
