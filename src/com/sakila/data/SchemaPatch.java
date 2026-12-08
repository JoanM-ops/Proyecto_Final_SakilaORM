package com.sakila.data;

import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public final class SchemaPatch {

    /** Tablas que reciben la columna active (film_text se excluye: la mantienen triggers). */
    public static final String[] TABLES = {
        "actor", "address", "category", "city", "country", "film", "film_actor",
        "film_category", "inventory", "language", "payment", "rental", "store"
    };

    /** Constructor privado: clase utilitaria. */
    private SchemaPatch() {
    }

    /**
     * Tablas a las que todavía les falta la columna active.
     *
     * @return lista de nombres de tabla
     */
    public static List<String> missing() {
        List<String> out = new ArrayList<>();
        for (String t : TABLES) {
            if (!SchemaInfo.hasColumn(t, "active")) {
                out.add(t);
            }
        }
        return out;
    }

    /**
     * Aplica el parche (ALTER TABLE ... ADD COLUMN active) a las tablas pendientes.
     *
     * @return mensajes de resultado, uno por tabla
     */
    public static List<String> apply() {
        List<String> log = new ArrayList<>();
        for (String t : missing()) {
            try (Statement st = ConexionDB.get().createStatement()) {
                st.executeUpdate("ALTER TABLE `" + t + "` ADD COLUMN active TINYINT(1) NOT NULL DEFAULT 1");
                log.add("OK    " + t);
            } catch (SQLException ex) {
                log.add("ERROR " + t + ": " + ex.getMessage());
            }
        }
        SchemaInfo.refresh();
        return log;
    }
}
