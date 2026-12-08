package com.sakila.controllers;

import com.sakila.models.Payment;
import com.sakila.data.Managers;

public class PaymentController extends Controller<Payment> {

    /** Crea el controlador enlazado al modelo de Payment. */
    public PaymentController() {
        super(Managers.of(Payment.class));
    }
}
