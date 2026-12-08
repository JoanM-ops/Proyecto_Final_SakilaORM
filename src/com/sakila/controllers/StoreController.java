package com.sakila.controllers;

import com.sakila.models.Store;
import com.sakila.data.Managers;

public class StoreController extends Controller<Store> {

    /** Crea el controlador enlazado al modelo de Store. */
    public StoreController() {
        super(Managers.of(Store.class));
    }
}
