package com.sakila.models;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class City extends Entity {

    /** Columna <code>city_id</code>. */
    private Integer cityId;
    /** Columna <code>city</code>. */
    private String name;
    /** Columna <code>country_id</code> (llave foránea: objeto Country). */
    private Country country;

    /** Constructor vacío. */
    public City() {
    }

    /**
     * Constructor completo.
     *
     * @param cityId ID
     * @param name Ciudad
     * @param country País
     */
    public City(Integer cityId, String name, Country country) {
        this.cityId = cityId;
        this.name = name;
        this.country = country;
    }

    /**
     * Obtiene ID.
     *
     * @return ID
     */
    public Integer getCityId() {
        return cityId;
    }

    /**
     * Asigna ID.
     *
     * @param cityId nuevo valor
     */
    public void setCityId(Integer cityId) {
        this.cityId = cityId;
    }

    /**
     * Obtiene Ciudad.
     *
     * @return Ciudad
     */
    public String getName() {
        return name;
    }

    /**
     * Asigna Ciudad.
     *
     * @param name nuevo valor
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Obtiene País.
     *
     * @return País
     */
    public Country getCountry() {
        return country;
    }

    /**
     * Asigna País.
     *
     * @param country nuevo valor
     */
    public void setCountry(Country country) {
        this.country = country;
    }

    @Override
    public Object[] keyValues() {
        return new Object[]{cityId};
    }

    @Override
    public String getLabel() {
        return name + " (" + lbl(country) + ")";
    }

    @Override
    protected Map<String, Object> fields() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("city_id", cityId);
        m.put("city", name);
        m.put("country_id", idOf(country));
        m.put("country", country == null ? null : country.getLabel());
        return m;
    }

    @Override
    public List<Entity> references() {
        List<Entity> r = new ArrayList<>();
        if (country != null) {
            r.add(country);
        }
        return r;
    }
}
