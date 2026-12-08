package com.sakila.models;

import java.util.LinkedHashMap;
import java.util.Map;

public class Actor extends Entity {

    /** Columna <code>actor_id</code>. */
    private Integer actorId;
    /** Columna <code>first_name</code>. */
    private String firstName;
    /** Columna <code>last_name</code>. */
    private String lastName;

    /** Constructor vacío. */
    public Actor() {
    }

    /**
     * Constructor completo.
     *
     * @param actorId ID
     * @param firstName Nombre
     * @param lastName Apellido
     */
    public Actor(Integer actorId, String firstName, String lastName) {
        this.actorId = actorId;
        this.firstName = firstName;
        this.lastName = lastName;
    }

    /**
     * Obtiene ID.
     *
     * @return ID
     */
    public Integer getActorId() {
        return actorId;
    }

    /**
     * Asigna ID.
     *
     * @param actorId nuevo valor
     */
    public void setActorId(Integer actorId) {
        this.actorId = actorId;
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

    @Override
    public Object[] keyValues() {
        return new Object[]{actorId};
    }

    @Override
    public String getLabel() {
        return firstName + " " + lastName;
    }

    @Override
    protected Map<String, Object> fields() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("actor_id", actorId);
        m.put("first_name", firstName);
        m.put("last_name", lastName);
        return m;
    }
}
