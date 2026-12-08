package com.sakila.views;

/**
 * Acciones CRUD que ofrece el menú de cada vista.
 *
 * @author Joan Manuel Pérez Tejeda - 100228758
 * @version 1.0
 */
public enum EnumActionView {
    /** Listar paginado. */
    LIST("1"),
    /** Buscar por texto. */
    SEARCH("2"),
    /** Buscar por llave primaria. */
    BY_ID("3"),
    /** POST: nuevo registro. */
    POST_NEW("4"),
    /** PUT: actualizar. */
    PUT_UPDATE("5"),
    /** DELETE: borrado lógico. */
    DELETE_REC("6"),
    /** Buscar por rango de fechas. */
    BY_DATES("7"),
    /** Exportar a CSV. */
    EXPORT_CSV("8"),
    /** Exportar a JSON. */
    EXPORT_JSON("9"),
    /** Alternar la visualización de inactivos. */
    TOGGLE_INACTIVE("10"),
    /** Volver al menú anterior. */
    BACK("0"),
    /** Opción desconocida. */
    UNKNOWN("");

    /** Texto que el usuario escribe para elegir la acción. */
    private final String code;

    /**
     * Crea la acción.
     *
     * @param code código de menú
     */
    EnumActionView(String code) {
        this.code = code;
    }

    /**
     * Código de menú.
     *
     * @return texto que se escribe en la consola
     */
    public String getCode() {
        return code;
    }

    /**
     * Convierte lo escrito por el usuario en acción.
     *
     * @param s texto escrito
     * @return la acción o {@link #UNKNOWN}
     */
    public static EnumActionView from(String s) {
        for (EnumActionView a : values()) {
            if (a.code.equals(s.trim())) {
                return a;
            }
        }
        return UNKNOWN;
    }
}
