package com.sakila.models;

import java.util.LinkedHashMap;
import java.util.Map;

public class Category extends Entity {

    /** Columna <code>category_id</code>. */
    private Integer categoryId;
    /** Columna <code>name</code>. */
    private String name;

    /** Constructor vacío. */
    public Category() {
    }

    /**
     * Constructor completo.
     *
     * @param categoryId ID
     * @param name Nombre
     */
    public Category(Integer categoryId, String name) {
        this.categoryId = categoryId;
        this.name = name;
    }

    /**
     * Obtiene ID.
     *
     * @return ID
     */
    public Integer getCategoryId() {
        return categoryId;
    }

    /**
     * Asigna ID.
     *
     * @param categoryId nuevo valor
     */
    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }

    /**
     * Obtiene Nombre.
     *
     * @return Nombre
     */
    public String getName() {
        return name;
    }

    /**
     * Asigna Nombre.
     *
     * @param name nuevo valor
     */
    public void setName(String name) {
        this.name = name;
    }

    @Override
    public Object[] keyValues() {
        return new Object[]{categoryId};
    }

    @Override
    public String getLabel() {
        return name;
    }

    @Override
    protected Map<String, Object> fields() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("category_id", categoryId);
        m.put("name", name);
        return m;
    }
}
