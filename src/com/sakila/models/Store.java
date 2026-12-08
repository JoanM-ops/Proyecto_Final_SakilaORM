package com.sakila.models;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Store extends Entity {

    /** Columna <code>store_id</code>. */
    private Integer storeId;
    /** Columna <code>manager_staff_id</code> (llave foránea: objeto Staff). */
    private Staff manager;
    /** Columna <code>address_id</code> (llave foránea: objeto Address). */
    private Address address;

    /** Constructor vacío. */
    public Store() {
    }

    /**
     * Constructor completo.
     *
     * @param storeId ID
     * @param manager Gerente (Staff)
     * @param address Dirección
     */
    public Store(Integer storeId, Staff manager, Address address) {
        this.storeId = storeId;
        this.manager = manager;
        this.address = address;
    }

    /**
     * Obtiene ID.
     *
     * @return ID
     */
    public Integer getStoreId() {
        return storeId;
    }

    /**
     * Asigna ID.
     *
     * @param storeId nuevo valor
     */
    public void setStoreId(Integer storeId) {
        this.storeId = storeId;
    }

    /**
     * Obtiene Gerente (Staff).
     *
     * @return Gerente (Staff)
     */
    public Staff getManager() {
        return manager;
    }

    /**
     * Asigna Gerente (Staff).
     *
     * @param manager nuevo valor
     */
    public void setManager(Staff manager) {
        this.manager = manager;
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

    @Override
    public Object[] keyValues() {
        return new Object[]{storeId};
    }

    @Override
    public String getLabel() {
        return "Tienda#" + storeId + " " + lbl(address);
    }

    @Override
    protected Map<String, Object> fields() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("store_id", storeId);
        m.put("manager_staff_id", idOf(manager));
        m.put("manager_staff", manager == null ? null : manager.getLabel());
        m.put("address_id", idOf(address));
        m.put("address", address == null ? null : address.getLabel());
        return m;
    }

    @Override
    public List<Entity> references() {
        List<Entity> r = new ArrayList<>();
        if (manager != null) {
            r.add(manager);
        }
        if (address != null) {
            r.add(address);
        }
        return r;
    }
}
