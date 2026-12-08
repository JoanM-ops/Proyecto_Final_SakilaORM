package com.sakila.controllers;

import com.sakila.models.Entity;

import java.time.LocalDate;
import java.util.List;

public interface iDataRouter<T extends Entity> {

    /**
     * Lista de registros activos (con límite de filas).
     *
     * @return lista
     */
    List<T> get();

    /**
     * Lista paginada.
     *
     * @param offset registros a saltar
     * @param limit  tamaño de página
     * @return lista
     */
    List<T> get(int offset, int limit);

    /**
     * Lista completa sin límite (reportes y exportación).
     *
     * @return lista
     */
    List<T> getAll();

    /**
     * Busca por llave primaria.
     *
     * @param id llave (simple o arreglo si es compuesta)
     * @return lista con 0 o 1 elemento
     */
    List<T> get(Object id);

    /**
     * Busca por texto.
     *
     * @param search texto
     * @return coincidencias
     */
    List<T> get(String search);

    /**
     * Busca por texto y por llave foránea.
     *
     * @param search texto (puede estar vacío)
     * @param fkId   llave foránea
     * @return coincidencias
     */
    List<T> get(String search, Object fkId);

    /**
     * Busca por rango de fechas.
     *
     * @param from desde
     * @param to   hasta
     * @return coincidencias
     */
    List<T> get(LocalDate from, LocalDate to);

    /**
     * Crea un registro nuevo.
     *
     * @param e entidad
     * @return true si se creó
     */
    boolean post(T e);

    /**
     * Actualiza un registro.
     *
     * @param e entidad
     * @return true si se actualizó
     */
    boolean put(T e);

    /**
     * Elimina (borrado lógico) un registro.
     *
     * @param e entidad
     * @return true si se eliminó
     */
    boolean delete(T e);

    /**
     * Última lista consultada.
     *
     * @return lista en memoria
     */
    List<T> getData();

    /**
     * Mensaje de error o estado de la última operación.
     *
     * @return mensaje (vacío si no hay)
     */
    String getMensaje();

    /**
     * Última lista en formato JSON.
     *
     * @return texto JSON
     */
    String serializer();

    /**
     * Indica si la entidad es de solo lectura.
     *
     * @return true si no admite cambios
     */
    boolean isReadOnly();

    /**
     * Indica si los listados incluyen registros inactivos.
     *
     * @return true si los incluyen
     */
    boolean isIncludeInactive();

    /**
     * Activa o desactiva la inclusión de registros inactivos en los listados.
     *
     * @param include true para incluirlos
     */
    void setIncludeInactive(boolean include);
}
