package com.sakila.controllers;

import com.sakila.models.Customer;
import com.sakila.data.Managers;

public class CustomerController extends Controller<Customer> {

    /** Crea el controlador enlazado al modelo de Customer. */
    public CustomerController() {
        super(Managers.of(Customer.class));
    }
}
