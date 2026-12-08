package com.sakila.models;

import java.util.LinkedHashMap;
import java.util.Map;

public class Language extends Entity {

    /** Columna <code>language_id</code>. */
    private Integer languageId;
    /** Columna <code>name</code>. */
    private String name;

    /** Constructor vacío. */
    public Language() {
    }

    /**
     * Constructor completo.
     *
     * @param languageId ID
     * @param name Nombre
     */
    public Language(Integer languageId, String name) {
        this.languageId = languageId;
        this.name = name;
    }

    /**
     * Obtiene ID.
     *
     * @return ID
     */
    public Integer getLanguageId() {
        return languageId;
    }

    /**
     * Asigna ID.
     *
     * @param languageId nuevo valor
     */
    public void setLanguageId(Integer languageId) {
        this.languageId = languageId;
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
        return new Object[]{languageId};
    }

    @Override
    public String getLabel() {
        return name;
    }

    @Override
    protected Map<String, Object> fields() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("language_id", languageId);
        m.put("name", name);
        return m;
    }
}
