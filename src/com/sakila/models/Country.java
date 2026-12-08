package com.sakila.models;

import java.util.LinkedHashMap;
import java.util.Map;

public class Country extends Entity {

    /** Columna <code>country_id</code>. */
    private Integer countryId;
    /** Columna <code>country</code>. */
    private String name;

    /** Constructor vacío. */
    public Country() {
    }

    /**
     * Constructor completo.
     *
     * @param countryId ID
     * @param name País
     */
    public Country(Integer countryId, String name) {
        this.countryId = countryId;
        this.name = name;
    }

    /**
     * Obtiene ID.
     *
     * @return ID
     */
    public Integer getCountryId() {
        return countryId;
    }

    /**
     * Asigna ID.
     *
     * @param countryId nuevo valor
     */
    public void setCountryId(Integer countryId) {
        this.countryId = countryId;
    }

    /**
     * Obtiene País.
     *
     * @return País
     */
    public String getName() {
        return name;
    }

    /**
     * Asigna País.
     *
     * @param name nuevo valor
     */
    public void setName(String name) {
        this.name = name;
    }

    @Override
    public Object[] keyValues() {
        return new Object[]{countryId};
    }

    @Override
    public String getLabel() {
        return name;
    }

    @Override
    protected Map<String, Object> fields() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("country_id", countryId);
        m.put("country", name);
        return m;
    }
}
