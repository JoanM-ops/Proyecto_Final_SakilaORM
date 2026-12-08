package com.sakila.models;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Inventory extends Entity {

    /** Columna <code>inventory_id</code>. */
    private Integer inventoryId;
    /** Columna <code>film_id</code> (llave foránea: objeto Film). */
    private Film film;
    /** Columna <code>store_id</code> (llave foránea: objeto Store). */
    private Store store;

    /** Constructor vacío. */
    public Inventory() {
    }

    /**
     * Constructor completo.
     *
     * @param inventoryId ID
     * @param film Película
     * @param store Tienda
     */
    public Inventory(Integer inventoryId, Film film, Store store) {
        this.inventoryId = inventoryId;
        this.film = film;
        this.store = store;
    }

    /**
     * Obtiene ID.
     *
     * @return ID
     */
    public Integer getInventoryId() {
        return inventoryId;
    }

    /**
     * Asigna ID.
     *
     * @param inventoryId nuevo valor
     */
    public void setInventoryId(Integer inventoryId) {
        this.inventoryId = inventoryId;
    }

    /**
     * Obtiene Película.
     *
     * @return Película
     */
    public Film getFilm() {
        return film;
    }

    /**
     * Asigna Película.
     *
     * @param film nuevo valor
     */
    public void setFilm(Film film) {
        this.film = film;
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

    @Override
    public Object[] keyValues() {
        return new Object[]{inventoryId};
    }

    @Override
    public String getLabel() {
        return "Inv#" + inventoryId + " " + (film == null ? "?" : film.getTitle()) + " @tienda " + idOf(store);
    }

    @Override
    protected Map<String, Object> fields() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("inventory_id", inventoryId);
        m.put("film_id", idOf(film));
        m.put("film", film == null ? null : film.getLabel());
        m.put("store_id", idOf(store));
        m.put("store", store == null ? null : store.getLabel());
        return m;
    }

    @Override
    public List<Entity> references() {
        List<Entity> r = new ArrayList<>();
        if (film != null) {
            r.add(film);
        }
        if (store != null) {
            r.add(store);
        }
        return r;
    }
}
