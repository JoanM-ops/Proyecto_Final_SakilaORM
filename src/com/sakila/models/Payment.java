package com.sakila.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Payment extends Entity {

    /** Columna <code>payment_id</code>. */
    private Integer paymentId;
    /** Columna <code>customer_id</code> (llave foránea: objeto Customer). */
    private Customer customer;
    /** Columna <code>staff_id</code> (llave foránea: objeto Staff). */
    private Staff staff;
    /** Columna <code>rental_id</code> (llave foránea: objeto Rental). */
    private Rental rental;
    /** Columna <code>amount</code>. */
    private BigDecimal amount;
    /** Columna <code>payment_date</code>. */
    private LocalDateTime paymentDate;

    /** Constructor vacío. */
    public Payment() {
    }

    /**
     * Constructor completo.
     *
     * @param paymentId ID
     * @param customer Cliente
     * @param staff Empleado
     * @param rental Renta (opcional)
     * @param amount Monto
     * @param paymentDate Fecha de pago
     */
    public Payment(Integer paymentId, Customer customer, Staff staff, Rental rental, BigDecimal amount, LocalDateTime paymentDate) {
        this.paymentId = paymentId;
        this.customer = customer;
        this.staff = staff;
        this.rental = rental;
        this.amount = amount;
        this.paymentDate = paymentDate;
    }

    /**
     * Obtiene ID.
     *
     * @return ID
     */
    public Integer getPaymentId() {
        return paymentId;
    }

    /**
     * Asigna ID.
     *
     * @param paymentId nuevo valor
     */
    public void setPaymentId(Integer paymentId) {
        this.paymentId = paymentId;
    }

    /**
     * Obtiene Cliente.
     *
     * @return Cliente
     */
    public Customer getCustomer() {
        return customer;
    }

    /**
     * Asigna Cliente.
     *
     * @param customer nuevo valor
     */
    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    /**
     * Obtiene Empleado.
     *
     * @return Empleado
     */
    public Staff getStaff() {
        return staff;
    }

    /**
     * Asigna Empleado.
     *
     * @param staff nuevo valor
     */
    public void setStaff(Staff staff) {
        this.staff = staff;
    }

    /**
     * Obtiene Renta (opcional).
     *
     * @return Renta (opcional)
     */
    public Rental getRental() {
        return rental;
    }

    /**
     * Asigna Renta (opcional).
     *
     * @param rental nuevo valor
     */
    public void setRental(Rental rental) {
        this.rental = rental;
    }

    /**
     * Obtiene Monto.
     *
     * @return Monto
     */
    public BigDecimal getAmount() {
        return amount;
    }

    /**
     * Asigna Monto.
     *
     * @param amount nuevo valor
     */
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    /**
     * Obtiene Fecha de pago.
     *
     * @return Fecha de pago
     */
    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }

    /**
     * Asigna Fecha de pago.
     *
     * @param paymentDate nuevo valor
     */
    public void setPaymentDate(LocalDateTime paymentDate) {
        this.paymentDate = paymentDate;
    }

    @Override
    public Object[] keyValues() {
        return new Object[]{paymentId};
    }

    @Override
    public String getLabel() {
        return "Pago#" + paymentId + " $" + amount + " " + lbl(customer) + " " + paymentDate;
    }

    @Override
    protected Map<String, Object> fields() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("payment_id", paymentId);
        m.put("customer_id", idOf(customer));
        m.put("customer", customer == null ? null : customer.getLabel());
        m.put("staff_id", idOf(staff));
        m.put("staff", staff == null ? null : staff.getLabel());
        m.put("rental_id", idOf(rental));
        m.put("rental", rental == null ? null : rental.getLabel());
        m.put("amount", amount);
        m.put("payment_date", paymentDate);
        return m;
    }

    @Override
    public List<Entity> references() {
        List<Entity> r = new ArrayList<>();
        if (customer != null) {
            r.add(customer);
        }
        if (staff != null) {
            r.add(staff);
        }
        if (rental != null) {
            r.add(rental);
        }
        return r;
    }
}
