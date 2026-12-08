package com.sakila.models;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Rental extends Entity {

    /** Columna <code>rental_id</code>. */
    private Integer rentalId;
    /** Columna <code>rental_date</code>. */
    private LocalDateTime rentalDate;
    /** Columna <code>inventory_id</code> (llave foránea: objeto Inventory). */
    private Inventory inventory;
    /** Columna <code>customer_id</code> (llave foránea: objeto Customer). */
    private Customer customer;
    /** Columna <code>return_date</code>. */
    private LocalDateTime returnDate;
    /** Columna <code>staff_id</code> (llave foránea: objeto Staff). */
    private Staff staff;

    /** Constructor vacío. */
    public Rental() {
    }

    /**
     * Constructor completo.
     *
     * @param rentalId ID
     * @param rentalDate Fecha de renta
     * @param inventory Inventario
     * @param customer Cliente
     * @param returnDate Fecha de devolución (opcional)
     * @param staff Empleado
     */
    public Rental(Integer rentalId, LocalDateTime rentalDate, Inventory inventory, Customer customer, LocalDateTime returnDate, Staff staff) {
        this.rentalId = rentalId;
        this.rentalDate = rentalDate;
        this.inventory = inventory;
        this.customer = customer;
        this.returnDate = returnDate;
        this.staff = staff;
    }

    /**
     * Obtiene ID.
     *
     * @return ID
     */
    public Integer getRentalId() {
        return rentalId;
    }

    /**
     * Asigna ID.
     *
     * @param rentalId nuevo valor
     */
    public void setRentalId(Integer rentalId) {
        this.rentalId = rentalId;
    }

    /**
     * Obtiene Fecha de renta.
     *
     * @return Fecha de renta
     */
    public LocalDateTime getRentalDate() {
        return rentalDate;
    }

    /**
     * Asigna Fecha de renta.
     *
     * @param rentalDate nuevo valor
     */
    public void setRentalDate(LocalDateTime rentalDate) {
        this.rentalDate = rentalDate;
    }

    /**
     * Obtiene Inventario.
     *
     * @return Inventario
     */
    public Inventory getInventory() {
        return inventory;
    }

    /**
     * Asigna Inventario.
     *
     * @param inventory nuevo valor
     */
    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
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
     * Obtiene Fecha de devolución (opcional).
     *
     * @return Fecha de devolución (opcional)
     */
    public LocalDateTime getReturnDate() {
        return returnDate;
    }

    /**
     * Asigna Fecha de devolución (opcional).
     *
     * @param returnDate nuevo valor
     */
    public void setReturnDate(LocalDateTime returnDate) {
        this.returnDate = returnDate;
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

    @Override
    public Object[] keyValues() {
        return new Object[]{rentalId};
    }

    @Override
    public String getLabel() {
        return "Renta#" + rentalId + " " + (inventory == null || inventory.getFilm() == null ? "?" : inventory.getFilm().getTitle()) + " / " + lbl(customer) + " " + rentalDate + (returnDate == null ? " [sin devolver]" : "");
    }

    @Override
    protected Map<String, Object> fields() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("rental_id", rentalId);
        m.put("rental_date", rentalDate);
        m.put("inventory_id", idOf(inventory));
        m.put("inventory", inventory == null ? null : inventory.getLabel());
        m.put("customer_id", idOf(customer));
        m.put("customer", customer == null ? null : customer.getLabel());
        m.put("return_date", returnDate);
        m.put("staff_id", idOf(staff));
        m.put("staff", staff == null ? null : staff.getLabel());
        return m;
    }

    @Override
    public List<Entity> references() {
        List<Entity> r = new ArrayList<>();
        if (inventory != null) {
            r.add(inventory);
        }
        if (customer != null) {
            r.add(customer);
        }
        if (staff != null) {
            r.add(staff);
        }
        return r;
    }
}
