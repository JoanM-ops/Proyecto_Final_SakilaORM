package com.sakila.models;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public abstract class Entity {

    /** Indica si el registro está activo (false = borrado lógico). */
    private boolean active = true;
    /** Fecha de la última actualización (columna last_update). */
    private LocalDateTime lastUpdate;

    /**
     * Valores de la llave primaria en el orden de las columnas (uno solo o varios si es compuesta).
     *
     * @return arreglo con los valores de la llave
     */
    public abstract Object[] keyValues();

    /**
     * Texto corto y legible que describe el registro (se usa en listados y en llaves foráneas).
     *
     * @return etiqueta descriptiva
     */
    public abstract String getLabel();

    /**
     * Columnas propias de la tabla, sin active ni last_update. Las llaves foráneas se
     * exportan como id y como etiqueta del objeto agregado.
     *
     * @return mapa ordenado columna-valor
     */
    protected abstract Map<String, Object> fields();

    /**
     * Entidades referenciadas por llave foránea (agregación). Sirve para validar
     * que no se enlace con registros inactivos.
     *
     * @return lista de referencias no nulas
     */
    public List<Entity> references() {
        return List.of();
    }

    /**
     * Mapa completo del registro (columnas + active + last_update) para listados, CSV y JSON.
     *
     * @return mapa ordenado columna-valor
     */
    public final Map<String, Object> toMap() {
        Map<String, Object> m = new LinkedHashMap<>(fields());
        m.put("active", active);
        m.put("last_update", lastUpdate);
        return m;
    }

    /**
     * Identificador del registro: el valor de la llave, o una lista si la llave es compuesta.
     *
     * @return id simple o lista de valores
     */
    public final Object getId() {
        Object[] k = keyValues();
        return k.length == 1 ? k[0] : Arrays.asList(k);
    }

    /**
     * Indica si el registro está activo.
     *
     * @return true si está activo
     */
    public boolean isActive() {
        return active;
    }

    /**
     * Cambia el estado activo/inactivo.
     *
     * @param active nuevo estado
     */
    public void setActive(boolean active) {
        this.active = active;
    }

    /**
     * Fecha de última actualización.
     *
     * @return fecha-hora o null si aún no se guarda
     */
    public LocalDateTime getLastUpdate() {
        return lastUpdate;
    }

    /**
     * Asigna la fecha de última actualización.
     *
     * @param lastUpdate fecha-hora
     */
    public void setLastUpdate(LocalDateTime lastUpdate) {
        this.lastUpdate = lastUpdate;
    }

    /**
     * Fecha actual (utilitario estático).
     *
     * @return la fecha de hoy
     */
    public static LocalDate getCurrentDate() {
        return LocalDate.now();
    }

    /**
     * Etiqueta segura para entidades que pueden ser null.
     *
     * @param e entidad o null
     * @return su etiqueta, o "?" si es null
     */
    protected static String lbl(Entity e) {
        return e == null ? "?" : e.getLabel();
    }

    /**
     * Id seguro para entidades que pueden ser null.
     *
     * @param e entidad o null
     * @return su id o null
     */
    protected static Object idOf(Entity e) {
        return e == null ? null : e.getId();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        return Arrays.equals(keyValues(), ((Entity) o).keyValues());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), Arrays.hashCode(keyValues()));
    }

    @Override
    public String toString() {
        return getLabel();
    }
}
