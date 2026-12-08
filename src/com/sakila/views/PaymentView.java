package com.sakila.views;

import com.sakila.controllers.Controller;
import com.sakila.models.Customer;
import com.sakila.models.Payment;
import com.sakila.models.Rental;
import com.sakila.models.Staff;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Scanner;

public final class PaymentView extends View<Payment> {

    /**
     * Crea la vista.
     *
     * @param in  Scanner de la consola
     * @param ctl controlador de Payment
     */
    public PaymentView(Scanner in, Controller<Payment> ctl) {
        super(in, ctl);
    }

    @Override
    public String getName() {
        return "Pagos";
    }

    @Override
    public Payment capture(Payment cur) {
        Payment e = cur == null ? new Payment() : cur;
        e.setCustomer(Prompt.fk(in, "Cliente", Customer.class, e.getCustomer(), true));
        e.setStaff(Prompt.fk(in, "Empleado", Staff.class, e.getStaff(), true));
        e.setRental(Prompt.fk(in, "Renta (opcional)", Rental.class, e.getRental(), false));
        e.setAmount(Prompt.decimal(in, "Monto", e.getAmount(), true, new BigDecimal("0"), new BigDecimal("999.99")));
        e.setPaymentDate(Prompt.dateTime(in, "Fecha de pago", e.getPaymentDate() == null ? LocalDateTime.now() : e.getPaymentDate(), true));
        return e;
    }
}
