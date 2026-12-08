package com.sakila.models;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Customer extends Entity {

    /** Columna <code>customer_id</code>. */
    private Integer customerId;
    /** Columna <code>store_id</code> (llave foránea: objeto Store). */
    private Store store;
    /** Columna <code>first_name</code>. */
    private String firstName;
    /** Columna <code>last_name</code>. */
    private String lastName;
    /** Columna <code>email</code>. */
    private String email;
    /** Columna <code>address_id</code> (llave foránea: objeto Address). */
    private Address address;
    /** Columna <code>create_date</code>. */
    private LocalDateTime createDate;

    /** Constructor vacío. */
    public Customer() {
    }

    /**
     * Constructor completo.
     *
     * @param customerId ID
     * @param store Tienda
     * @param firstName Nombre
     * @param lastName Apellido
     * @param email Correo (opcional)
     * @param address Dirección
     * @param createDate Fecha de creación
     */
    public Customer(Integer customerId, Store store, String firstName, String lastName, String email, Address address, LocalDateTime createDate) {
        this.customerId = customerId;
        this.store = store;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.address = address;
        this.createDate = createDate;
    }

    /**
     * Obtiene ID.
     *
     * @return ID
     */
    public Integer getCustomerId() {
        return customerId;
    }

    /**
     * Asigna ID.
     *
     * @param customerId nuevo valor
     */
    public void setCustomerId(Integer customerId) {
        this.customerId = customerId;
    }

    /**
     * Obtiene Tienda.
     *
     * @return Tienda
     */
    public Store getStore() {
        return store;
    }

    /**
     * Asigna Tienda.
     *
     * @param store nuevo valor
     */
    public void setStore(Store store) {
        this.store = store;
    }

    /**
     * Obtiene Nombre.
     *
     * @return Nombre
     */
    public String getFirstName() {
        return firstName;
    }

    /**
     * Asigna Nombre.
     *
     * @param firstName nuevo valor
     */
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    /**
     * Obtiene Apellido.
     *
     * @return Apellido
     */
    public String getLastName() {
        return lastName;
    }

    /**
     * Asigna Apellido.
     *
     * @param lastName nuevo valor
     */
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    /**
     * Obtiene Correo (opcional).
     *
     * @return Correo (opcional)
     */
    public String getEmail() {
        return email;
    }

    /**
     * Asigna Correo (opcional).
     *
     * @param email nuevo valor
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Obtiene Dirección.
     *
     * @return Dirección
     */
    public Address getAddress() {
        return address;
    }

    /**
     * Asigna Dirección.
     *
     * @param address nuevo valor
     */
    public void setAddress(Address address) {
        this.address = address;
    }

    /**
     * Obtiene Fecha de creación.
     *
     * @return Fecha de creación
     */
    public LocalDateTime getCreateDate() {
        return createDate;
    }

    /**
     * Asigna Fecha de creación.
     *
     * @param createDate nuevo valor
     */
    public void setCreateDate(LocalDateTime createDate) {
        this.createDate = createDate;
    }

    @Override
    public Object[] keyValues() {
        return new Object[]{customerId};
    }

    @Override
    public String getLabel() {
        return firstName + " " + lastName + (email == null ? "" : " <" + email + ">");
    }

    @Override
    protected Map<String, Object> fields() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("customer_id", customerId);
        m.put("store_id", idOf(store));
        m.put("store", store == null ? null : store.getLabel());
        m.put("first_name", firstName);
        m.put("last_name", lastName);
        m.put("email", email);
        m.put("address_id", idOf(address));
        m.put("address", address == null ? null : address.getLabel());
        m.put("create_date", createDate);
        return m;
    }

    @Override
    public List<Entity> references() {
        List<Entity> r = new ArrayList<>();
        if (store != null) {
            r.add(store);
        }
        if (address != null) {
            r.add(address);
        }
        return r;
    }
}
