package com.sakila.data;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class SchemaInfo {

    /** Una llave foránea entrante: tabla hija, columna hija y columna referenciada. */
    public record ExportedKey(String childTable, String childColumn, String parentColumn) {
    }

    /** Columnas por tabla (en minúsculas). */
    private static final Map<String, Set<String>> COLUMNS = new HashMap<>();
    /** Llaves foráneas que referencian a cada tabla. */
    private static final Map<String, List<ExportedKey>> EXPORTED = new HashMap<>();

    /** Constructor privado: clase utilitaria. */
    private SchemaInfo() {
    }

    /** Descarta la caché (se usa tras modificar el esquema). */
    public static synchronized void refresh() {
        COLUMNS.clear();
        EXPORTED.clear();
    }

    /**
     * Indica si una tabla tiene una columna.
     *
     * @param table  nombre de tabla
     * @param column nombre de columna
     * @return true si existe
     */
    public static synchronized boolean hasColumn(String table, String column) {
        Set<String> cols = COLUMNS.get(table);
        if (cols == null) {
            cols = new HashSet<>();
            String sql = "SELECT COLUMN_NAME FROM information_schema.COLUMNS "
                    + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ?";
            try (PreparedStatement ps = ConexionDB.get().prepareStatement(sql)) {
                ps.setString(1, table);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        cols.add(rs.getString(1).toLowerCase());
                    }
                }
            } catch (SQLException ex) {
                return false;
            }
            COLUMNS.put(table, cols);
        }
        return cols.contains(column.toLowerCase());
    }

    /**
     * Condición SQL " AND alias.active = 1" si la tabla tiene la columna active; si no, cadena vacía.
     * Sirve para construir consultas de reportes que ignoren registros eliminados lógicamente.
     *
     * @param table nombre de tabla
     * @param alias alias de la tabla en la consulta
     * @return fragmento SQL (puede ser vacío)
     */
    public static String activeCond(String table, String alias) {
        return hasColumn(table, "active") ? " AND " + alias + ".active = 1" : "";
    }

    /**
     * Lista las llaves foráneas de otras tablas que apuntan a esta tabla.
     *
     * @param table tabla padre
     * @return lista de llaves (vacía si ninguna)
     */
    public static synchronized List<ExportedKey> exportedKeys(String table) {
        List<ExportedKey> keys = EXPORTED.get(table);
        if (keys == null) {
            keys = new ArrayList<>();
            String sql = "SELECT TABLE_NAME, COLUMN_NAME, REFERENCED_COLUMN_NAME "
                    + "FROM information_schema.KEY_COLUMN_USAGE "
                    + "WHERE TABLE_SCHEMA = DATABASE() AND REFERENCED_TABLE_SCHEMA = DATABASE() "
                    + "AND REFERENCED_TABLE_NAME = ?";
            try (PreparedStatement ps = ConexionDB.get().prepareStatement(sql)) {
                ps.setString(1, table);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        keys.add(new ExportedKey(rs.getString(1), rs.getString(2), rs.getString(3)));
                    }
                }
            } catch (SQLException ex) {
                return keys;
            }
            EXPORTED.put(table, keys);
        }
        return keys;
    }
}
