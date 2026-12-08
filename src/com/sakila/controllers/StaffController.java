package com.sakila.controllers;

import com.sakila.models.Staff;
import com.sakila.data.Managers;

public class StaffController extends Controller<Staff> {

    /** Crea el controlador enlazado al modelo de Staff. */
    public StaffController() {
        super(Managers.of(Staff.class));
    }
}
