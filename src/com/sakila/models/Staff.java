package com.sakila.models;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Staff extends Entity {

    /** Columna <code>staff_id</code>. */
    private Integer staffId;
    /** Columna <code>first_name</code>. */
    private String firstName;
    /** Columna <code>last_name</code>. */
    private String lastName;
    /** Columna <code>address_id</code> (llave foránea: objeto Address). */
    private Address address;
    /** Columna <code>email</code>. */
    private String email;
    /** Columna <code>store_id</code> (llave foránea: objeto Store). */
    private Store store;
    /** Columna <code>username</code>. */
    private String username;
    /** Columna <code>password</code>. */
    private String password;

    /** Constructor vacío. */
    public Staff() {
    }

    /**
     * Constructor completo.
     *
     * @param staffId ID
     * @param firstName Nombre
     * @param lastName Apellido
     * @param address Dirección
     * @param email Correo (opcional)
     * @param store Tienda
     * @param username Usuario
     * @param password Contraseña
     */
    public Staff(Integer staffId, String firstName, String lastName, Address address, String email, Store store, String username, String password) {
        this.staffId = staffId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.address = address;
        this.email = email;
        this.store = store;
        this.username = username;
        this.password = password;
    }

    /**
     * Obtiene ID.
     *
     * @return ID
     */
    public Integer getStaffId() {
        return staffId;
    }

    /**
     * Asigna ID.
     *
     * @param staffId nuevo valor
     */
    public void setStaffId(Integer staffId) {
        this.staffId = staffId;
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
     * Obtiene Usuario.
     *
     * @return Usuario
     */
    public String getUsername() {
        return username;
    }

    /**
     * Asigna Usuario.
     *
     * @param username nuevo valor
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Obtiene Contraseña.
     *
     * @return Contraseña
     */
    public String getPassword() {
        return password;
    }

    /**
     * Asigna Contraseña.
     *
     * @param password nuevo valor
     */
    public void setPassword(String password) {
        this.password = password;
    }

    @Override
    public Object[] keyValues() {
        return new Object[]{staffId};
    }

    @Override
    public String getLabel() {
        return firstName + " " + lastName + " (" + username + ")";
    }

    @Override
    protected Map<String, Object> fields() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("staff_id", staffId);
        m.put("first_name", firstName);
        m.put("last_name", lastName);
        m.put("address_id", idOf(address));
        m.put("address", address == null ? null : address.getLabel());
        m.put("email", email);
        m.put("store_id", idOf(store));
        m.put("store", store == null ? null : store.getLabel());
        m.put("username", username);
        m.put("password", password == null ? null : "********");
        return m;
    }

    @Override
    public List<Entity> references() {
        List<Entity> r = new ArrayList<>();
        if (address != null) {
            r.add(address);
        }
        if (store != null) {
            r.add(store);
        }
        return r;
    }
}
