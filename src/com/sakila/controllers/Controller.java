package com.sakila.controllers;

import com.sakila.models.Entity;
import com.sakila.data.DataContext;

import java.time.LocalDate;
import java.util.List;

public abstract class Controller<T extends Entity> implements iDataRouter<T> {

    /** Modelo ORM de la entidad. */
    protected final DataContext<T> model;
    /** Mensaje propio del controlador (reglas de negocio). */
    private String mensaje = "";

    /**
     * Crea el controlador sobre un modelo.
     *
     * @param model modelo ORM
     */
    protected Controller(DataContext<T> model) {
        this.model = model;
    }

    /**
     * Modelo ORM asociado.
     *
     * @return modelo
     */
    public DataContext<T> getModel() {
        return model;
    }

    /**
     * Fija el mensaje de la operación en curso (vacío = sin error).
     *
     * @param m mensaje
     */
    protected void setMensaje(String m) {
        this.mensaje = m == null ? "" : m;
    }

    @Override
    public List<T> get() {
        mensaje = "";
        return model.get();
    }

    @Override
    public List<T> get(int offset, int limit) {
        mensaje = "";
        return model.get(offset, limit);
    }

    @Override
    public List<T> getAll() {
        mensaje = "";
        return model.getAll();
    }

    @Override
    public List<T> get(Object id) {
        mensaje = "";
        return model.get(id);
    }

    @Override
    public List<T> get(String search) {
        mensaje = "";
        return model.get(search);
    }

    @Override
    public List<T> get(String search, Object fkId) {
        mensaje = "";
        return model.get(search, fkId);
    }

    @Override
    public List<T> get(LocalDate from, LocalDate to) {
        mensaje = "";
        return model.get(from, to);
    }

    @Override
    public boolean post(T e) {
        mensaje = "";
        return model.post(e);
    }

    @Override
    public boolean put(T e) {
        mensaje = "";
        return model.put(e);
    }

    @Override
    public boolean delete(T e) {
        mensaje = "";
        return model.delete(e);
    }

    @Override
    public List<T> getData() {
        return model.getData();
    }

    @Override
    public String getMensaje() {
        return mensaje.isEmpty() ? model.getMessage() : mensaje;
    }

    @Override
    public String serializer() {
        return model.serializer();
    }

    @Override
    public boolean isReadOnly() {
        return model.isReadOnly();
    }

    @Override
    public boolean isIncludeInactive() {
        return model.isIncludeInactive();
    }

    @Override
    public void setIncludeInactive(boolean include) {
        model.setIncludeInactive(include);
    }
}
