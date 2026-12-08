package com.sakila.data;

import com.sakila.models.Entity;

import java.time.LocalDate;
import java.util.List;
import java.util.function.Predicate;

public interface iDatapost<T extends Entity> {

    /**
     * POST: inserta un registro nuevo. Si la llave es autoincremental, la asigna a la entidad.
     *
     * @param e entidad a insertar
     * @return true si se insertó; si falla, el motivo queda en {@link #getMessage()}
     */
    boolean post(T e);

    /**
     * PUT: actualiza un registro existente identificado por su llave primaria.
     *
     * @param e entidad con los nuevos valores
     * @return true si se actualizó
     */
    boolean put(T e);

    /**
     * DELETE: marca el registro como inactivo (borrado lógico). Si la tabla no tiene
     * columna <code>active</code> hace un DELETE físico, siempre respetando las llaves foráneas.
     *
     * @param e entidad a eliminar
     * @return true si se eliminó
     */
    boolean delete(T e);

    /**
     * GET: lista los registros activos (hasta el máximo configurado en <code>max.rows</code>).
     *
     * @return lista de entidades
     */
    List<T> get();

    /**
     * GET por página.
     *
     * @param offset registros a saltar
     * @param limit  máximo de registros a devolver
     * @return lista de entidades
     */
    List<T> get(int offset, int limit);

    /**
     * GET por llave primaria.
     *
     * @param id valor de la llave (o arreglo/lista si es compuesta)
     * @return lista con 0 o 1 elemento
     */
    List<T> get(Object id);

    /**
     * GET por texto: búsqueda LIKE abierta sobre las columnas de búsqueda del modelo.
     *
     * @param search texto a buscar
     * @return lista de coincidencias
     */
    List<T> get(String search);

    /**
     * GET por texto y por llave foránea predefinida del modelo.
     *
     * @param search texto a buscar (puede estar vacío)
     * @param fkId   valor de la llave foránea
     * @return lista de coincidencias
     */
    List<T> get(String search, Object fkId);

    /**
     * GET por rango de fechas (columna de fecha predefinida del modelo), ambos extremos incluidos.
     *
     * @param from fecha inicial
     * @param to   fecha final
     * @return lista de coincidencias
     */
    List<T> get(LocalDate from, LocalDate to);

    /**
     * GET por una columna cualquiera de la tabla.
     *
     * @param column nombre de columna (debe pertenecer al modelo)
     * @param value  valor buscado
     * @return lista de coincidencias
     */
    List<T> getBy(String column, Object value);

    /**
     * Busca un registro por llave usando primero la memoria (caché) y luego la BD.
     *
     * @param id valor de la llave
     * @return la entidad o null si no existe
     */
    T find(Object id);

    /**
     * Resultado de la última búsqueda (lista en memoria).
     *
     * @return lista de entidades
     */
    List<T> getData();

    /**
     * Búsqueda en memoria sobre la última lista, sin ir a la BD.
     *
     * @param id llave a buscar
     * @return la entidad o null
     */
    T inMemSearch(Object id);

    /**
     * Filtra en memoria la última lista.
     *
     * @param filter condición
     * @return entidades que cumplen la condición
     */
    List<T> filter(Predicate<? super T> filter);

    /**
     * Cuenta los registros (activos).
     *
     * @return cantidad de registros
     */
    long count();

    /**
     * Serializa la última lista a JSON.
     *
     * @return texto JSON
     */
    String serializer();

    /**
     * Mensaje de error o de estado de la última operación.
     *
     * @return mensaje (vacío si todo fue bien)
     */
    String getMessage();
}
