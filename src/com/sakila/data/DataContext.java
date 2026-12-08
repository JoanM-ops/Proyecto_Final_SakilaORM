package com.sakila.data;

import com.sakila.data.ConexionDB;
import com.sakila.models.Entity;
import com.sakila.data.SchemaInfo;
import com.sakila.util.Config;
import com.sakila.util.Json;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Padre abstracto <b>híbrido</b> del ORM: contiene métodos concretos <code>final</code>
 * (post, put, get y sus sobrecargas, delete) que los hijos no pueden sobreescribir, y métodos
 * abstractos de mapeo que cada tabla concreta implementa.
 * <ul>
 *   <li>Respeta la llave primaria (autoincremental o compuesta) y las llaves foráneas.</li>
 *   <li>Las llaves foráneas se cargan como <b>agregación</b> de objetos (ej. City tiene un Country).</li>
 *   <li>DELETE es borrado lógico (<code>active = 0</code>) cuando la tabla tiene esa columna.</li>
 *   <li>Mantiene una lista en memoria de la última búsqueda y una caché por llave.</li>
 * </ul>
 *
 */
public abstract class DataContext<T extends Entity> implements iDatapost<T> {

    /** Tablas históricas: no bloquean el borrado lógico de sus padres (ej. cliente con rentas). */
    private static final Set<String> HISTORY_TABLES = Set.of("rental", "payment");

    /** Clase de la entidad. */
    private final Class<T> type;
    /** Nombre de la tabla. */
    private final String table;
    /** Columnas de la llave primaria. */
    private final String[] pk;
    /** true si la llave primaria es autoincremental. */
    private final boolean autoKey;
    /** Columnas editables (sin llave autoincremental, sin active, sin last_update). */
    private final String[] columns;
    /** Expresiones SQL para búsquedas LIKE. */
    private final String[] searchExprs;
    /** Columna de llave foránea para get(texto, fk). */
    private final String fkColumn;
    /** Columna de fecha para get(desde, hasta). */
    private final String dateColumn;
    /** Cláusula ORDER BY. */
    private final String orderBy;

    /** Resultado de la última búsqueda. */
    private List<T> data = new ArrayList<>();
    /** Caché de entidades por llave. */
    private final Map<List<Object>, T> index = new HashMap<>();
    /** Mensaje de la última operación. */
    private String message = "";
    /** Si es true, los get() incluyen los registros inactivos. */
    private boolean includeInactive;
    /** Máximo de filas en un get() de lista. */
    private int maxRows = Config.getInt("max.rows", 500);

    /**
     * Constructor de los hijos: describe la tabla que gestionan.
     *
     * @param type        clase de la entidad
     * @param table       nombre de la tabla
     * @param pk          columnas de la llave primaria
     * @param autoKey     true si la llave es AUTO_INCREMENT
     * @param columns     columnas editables
     * @param searchExprs expresiones de búsqueda LIKE
     * @param fkColumn    columna FK principal (puede ser null)
     * @param dateColumn  columna de fecha para rangos
     * @param orderBy     ORDER BY por defecto
     */
    protected DataContext(Class<T> type, String table, String[] pk, boolean autoKey, String[] columns,
                          String[] searchExprs, String fkColumn, String dateColumn, String orderBy) {
        this.type = type;
        this.table = table;
        this.pk = pk;
        this.autoKey = autoKey;
        this.columns = columns;
        this.searchExprs = searchExprs;
        this.fkColumn = fkColumn;
        this.dateColumn = dateColumn;
        this.orderBy = orderBy;
    }

    // ------------------------------------------------------------------ hooks de los hijos

    /**
     * Convierte la fila actual del ResultSet en entidad. Debe asignar primero la llave,
     * llamar a {@link #remember(Entity)} y luego resolver las llaves foráneas con {@link #ref}.
     *
     * @param rs fila actual
     * @return entidad construida
     * @throws SQLException si falla la lectura
     */
    protected abstract T map(ResultSet rs) throws SQLException;

    /**
     * Valores de {@link #columns} (en el mismo orden) para INSERT/UPDATE. Las llaves
     * foráneas se entregan como id.
     *
     * @param e entidad
     * @return arreglo de valores
     */
    protected abstract Object[] values(T e);

    /**
     * Recibe la llave autoincremental generada por la BD y la asigna a la entidad.
     *
     * @param e   entidad recién insertada
     * @param key llave generada
     */
    protected abstract void assignKey(T e, long key);

    /**
     * Columnas con expresión SQL fija que se agregan al INSERT solo si existen en la tabla
     * (ej. <code>location</code> de address en MySQL 5.7+).
     *
     * @return mapa columna-expresión
     */
    protected Map<String, String> extraInsertExpressions() {
        return Map.of();
    }

    /**
     * Indica si el modelo es de solo lectura (tablas mantenidas por triggers).
     *
     * @return true si no permite post/put/delete
     */
    protected boolean readOnly() {
        return false;
    }

    /**
     * Regla de negocio adicional antes de eliminar.
     *
     * @param e entidad a eliminar
     * @return mensaje de rechazo, o null si se permite
     * @throws SQLException si falla una consulta
     */
    protected String deleteRule(T e) throws SQLException {
        return null;
    }

    // ------------------------------------------------------------------ utilitarios para los hijos

    /**
     * Guarda la entidad en la caché (se llama en map() antes de resolver las FK para
     * soportar referencias circulares como store-staff).
     *
     * @param e entidad con la llave ya asignada
     * @return la misma entidad
     */
    protected final T remember(T e) {
        index.put(Arrays.asList(e.keyValues()), e);
        return e;
    }

    /**
     * Resuelve una llave foránea a su objeto (agregación) usando la caché del modelo destino.
     *
     * @param <E> tipo de entidad referenciada
     * @param c   clase de la entidad referenciada
     * @param id  valor de la llave (null devuelve null)
     * @return la entidad o null
     */
    protected final <E extends Entity> E ref(Class<E> c, Object id) {
        return id == null ? null : Managers.of(c).find(id);
    }

    /**
     * Lee un entero que puede ser NULL.
     *
     * @param rs  fila
     * @param col columna
     * @return entero o null
     * @throws SQLException si falla la lectura
     */
    protected static Integer nint(ResultSet rs, String col) throws SQLException {
        int v = rs.getInt(col);
        return rs.wasNull() ? null : v;
    }

    /**
     * Lee una columna YEAR (el driver puede devolverla como fecha) como entero.
     *
     * @param rs  fila
     * @param col columna
     * @return año o null
     * @throws SQLException si falla la lectura
     */
    protected static Integer nyear(ResultSet rs, String col) throws SQLException {
        String s = rs.getString(col);
        if (s == null || s.length() < 4) {
            return null;
        }
        try {
            return Integer.valueOf(s.substring(0, 4));
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    /**
     * Lee una fecha-hora que puede ser NULL.
     *
     * @param rs  fila
     * @param col columna
     * @return fecha-hora o null
     * @throws SQLException si falla la lectura
     */
    protected static LocalDateTime ldt(ResultSet rs, String col) throws SQLException {
        Timestamp t = rs.getTimestamp(col);
        return t == null ? null : t.toLocalDateTime();
    }

    /**
     * Lee un decimal que puede ser NULL.
     *
     * @param rs  fila
     * @param col columna
     * @return BigDecimal o null
     * @throws SQLException si falla la lectura
     */
    protected static BigDecimal dec(ResultSet rs, String col) throws SQLException {
        return rs.getBigDecimal(col);
    }

    /**
     * Id de una entidad referenciada (null seguro) para usar en {@link #values}.
     *
     * @param e entidad o null
     * @return su id o null
     */
    protected static Object fkId(Entity e) {
        return e == null ? null : e.getId();
    }

    // ------------------------------------------------------------------ CRUD: POST

    @Override
    public final boolean post(T e) {
        message = "";
        if (readOnly()) {
            message = "La tabla '" + table + "' es de solo lectura (la mantienen triggers de la BD).";
            return false;
        }
        String err = checkReferences(e);
        if (err != null) {
            message = err;
            return false;
        }
        List<String> cols = new ArrayList<>();
        List<String> marks = new ArrayList<>();
        List<Object> params = new ArrayList<>();
        if (!autoKey) {
            for (int i = 0; i < pk.length; i++) {
                cols.add("`" + pk[i] + "`");
                marks.add("?");
                params.add(e.keyValues()[i]);
            }
        }
        Object[] vals = values(e);
        for (int i = 0; i < columns.length; i++) {
            cols.add("`" + columns[i] + "`");
            marks.add("?");
            params.add(vals[i]);
        }
        if (hasActive()) {
            cols.add("`active`");
            marks.add("?");
            params.add(e.isActive());
        }
        for (Map.Entry<String, String> x : extraInsertExpressions().entrySet()) {
            if (SchemaInfo.hasColumn(table, x.getKey())) {
                cols.add("`" + x.getKey() + "`");
                marks.add(x.getValue());
            }
        }
        String sql = "INSERT INTO `" + table + "` (" + String.join(", ", cols) + ") VALUES ("
                + String.join(", ", marks) + ")";
        try (PreparedStatement ps = ConexionDB.get().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, params);
            ps.executeUpdate();
            if (autoKey) {
                try (ResultSet k = ps.getGeneratedKeys()) {
                    if (k.next()) {
                        assignKey(e, k.getLong(1));
                    }
                }
            }
            e.setLastUpdate(LocalDateTime.now());
            remember(e);
            data.add(e);
            return true;
        } catch (SQLException ex) {
            message = friendly(ex);
            return false;
        }
    }

    // ------------------------------------------------------------------ CRUD: PUT

    @Override
    public final boolean put(T e) {
        message = "";
        if (readOnly()) {
            message = "La tabla '" + table + "' es de solo lectura (la mantienen triggers de la BD).";
            return false;
        }
        String err = checkReferences(e);
        if (err != null) {
            message = err;
            return false;
        }
        List<String> sets = new ArrayList<>();
        List<Object> params = new ArrayList<>();
        Object[] vals = values(e);
        for (int i = 0; i < columns.length; i++) {
            sets.add("`" + columns[i] + "` = ?");
            params.add(vals[i]);
        }
        if (hasActive()) {
            sets.add("`active` = ?");
            params.add(e.isActive());
        }
        sets.add("`last_update` = CURRENT_TIMESTAMP");
        params.addAll(Arrays.asList(e.keyValues()));
        String sql = "UPDATE `" + table + "` SET " + String.join(", ", sets) + " WHERE " + pkWhere();
        try (PreparedStatement ps = ConexionDB.get().prepareStatement(sql)) {
            bind(ps, params);
            int n = ps.executeUpdate();
            if (n == 0 && !exists(e)) {
                message = "El registro no existe en '" + table + "'.";
                return false;
            }
            e.setLastUpdate(LocalDateTime.now());
            remember(e);
            return true;
        } catch (SQLException ex) {
            message = friendly(ex);
            return false;
        }
    }

    // ------------------------------------------------------------------ CRUD: DELETE

    @Override
    public final boolean delete(T e) {
        message = "";
        if (readOnly()) {
            message = "La tabla '" + table + "' es de solo lectura (la mantienen triggers de la BD).";
            return false;
        }
        try {
            String dep = dependents(e);
            if (dep == null) {
                dep = deleteRule(e);
            }
            if (dep != null) {
                message = dep;
                return false;
            }
            if (hasActive()) {
                String sql = "UPDATE `" + table + "` SET `active` = 0, `last_update` = CURRENT_TIMESTAMP WHERE "
                        + pkWhere();
                try (PreparedStatement ps = ConexionDB.get().prepareStatement(sql)) {
                    bind(ps, Arrays.asList(e.keyValues()));
                    ps.executeUpdate();
                }
                e.setActive(false);
            } else {
                String sql = "DELETE FROM `" + table + "` WHERE " + pkWhere();
                try (PreparedStatement ps = ConexionDB.get().prepareStatement(sql)) {
                    bind(ps, Arrays.asList(e.keyValues()));
                    ps.executeUpdate();
                }
                index.remove(Arrays.asList(e.keyValues()));
            }
            data.remove(e);
            return true;
        } catch (SQLException ex) {
            message = friendly(ex);
            return false;
        }
    }

    // ------------------------------------------------------------------ CRUD: GET (sobrecargas)

    @Override
    public final List<T> get() {
        return get(0, maxRows);
    }

    @Override
    public final List<T> get(int offset, int limit) {
        return run(null, List.of(), false, limit, offset);
    }

    /**
     * Lista todos los registros activos sin límite (para exportar y reportes).
     *
     * @return lista completa
     */
    public final List<T> getAll() {
        return run(null, List.of(), false, 0, 0);
    }

    @Override
    public final List<T> get(Object id) {
        message = "";
        List<Object> key = normalizeKey(id);
        if (key.size() != pk.length) {
            message = "Llave inválida para '" + table + "': se esperaban " + pk.length + " valor(es).";
            data = new ArrayList<>();
            return data;
        }
        return run(pkWhere(), key, true, 0, 0);
    }

    @Override
    public final List<T> get(String search) {
        return get(search, null);
    }

    @Override
    public final List<T> get(String search, Object fkId) {
        List<String> conds = new ArrayList<>();
        List<Object> params = new ArrayList<>();
        if (search != null && !search.isBlank() && searchExprs.length > 0) {
            conds.add("(" + Arrays.stream(searchExprs).map(c -> c + " LIKE ?").collect(Collectors.joining(" OR ")) + ")");
            for (int i = 0; i < searchExprs.length; i++) {
                params.add("%" + search.trim() + "%");
            }
        }
        if (fkId != null && fkColumn != null) {
            conds.add("`" + fkColumn + "` = ?");
            params.add(norm(fkId));
        }
        return run(conds.isEmpty() ? null : String.join(" AND ", conds), params, false, maxRows, 0);
    }

    @Override
    public final List<T> get(LocalDate from, LocalDate to) {
        if (dateColumn == null || from == null || to == null) {
            message = "Rango de fechas no disponible para '" + table + "'.";
            data = new ArrayList<>();
            return data;
        }
        List<Object> params = List.of(Timestamp.valueOf(from.atStartOfDay()),
                Timestamp.valueOf(to.plusDays(1).atStartOfDay()));
        return run("`" + dateColumn + "` >= ? AND `" + dateColumn + "` < ?", params, false, maxRows, 0);
    }

    @Override
    public final List<T> getBy(String column, Object value) {
        Set<String> allowed = new HashSet<>(Arrays.asList(columns));
        allowed.addAll(Arrays.asList(pk));
        if (!allowed.contains(column)) {
            message = "Columna no permitida: " + column;
            data = new ArrayList<>();
            return data;
        }
        return run("`" + column + "` = ?", List.of(norm(value)), false, 0, 0);
    }

    @Override
    public final T find(Object id) {
        List<Object> key = normalizeKey(id);
        if (key.size() != pk.length) {
            return null;
        }
        T cached = index.get(key);
        if (cached != null) {
            return cached;
        }
        try {
            List<T> r = fetch(pkWhere(), key, true, 0, 0);
            return r.isEmpty() ? null : r.get(0);
        } catch (SQLException ex) {
            message = friendly(ex);
            return null;
        }
    }

    // ------------------------------------------------------------------ memoria, conteo, JSON

    @Override
    public final List<T> getData() {
        return data;
    }

    @Override
    public final T inMemSearch(Object id) {
        List<Object> key = normalizeKey(id);
        return data.stream().filter(x -> Arrays.asList(x.keyValues()).equals(key)).findFirst().orElse(null);
    }

    @Override
    public final List<T> filter(Predicate<? super T> filter) {
        return data.stream().filter(filter).collect(Collectors.toList());
    }

    @Override
    public final long count() {
        String sql = "SELECT COUNT(*) FROM `" + table + "`" + (activeClause(false) == null ? "" : " WHERE active = 1");
        try (PreparedStatement ps = ConexionDB.get().prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getLong(1) : 0;
        } catch (SQLException ex) {
            message = friendly(ex);
            return -1;
        }
    }

    @Override
    public final String serializer() {
        return Json.toJson(data.stream().map(Entity::toMap).collect(Collectors.toList()));
    }

    @Override
    public final String getMessage() {
        return message;
    }

    // ------------------------------------------------------------------ configuración y metadatos

    /**
     * Nombre de la tabla.
     *
     * @return nombre de la tabla
     */
    public final String getTable() {
        return table;
    }

    /**
     * Clase de la entidad.
     *
     * @return clase
     */
    public final Class<T> getType() {
        return type;
    }

    /**
     * Columnas de la llave primaria.
     *
     * @return nombres de columna
     */
    public final String[] getPk() {
        return pk.clone();
    }

    /**
     * Incluir o no registros inactivos en los get().
     *
     * @param include true para incluirlos
     */
    public final void setIncludeInactive(boolean include) {
        this.includeInactive = include;
    }

    /**
     * Indica si los get() incluyen inactivos.
     *
     * @return true si los incluyen
     */
    public final boolean isIncludeInactive() {
        return includeInactive;
    }

    /**
     * Cambia el máximo de filas de un get() de lista.
     *
     * @param maxRows máximo (mayor que cero)
     */
    public final void setMaxRows(int maxRows) {
        if (maxRows > 0) {
            this.maxRows = maxRows;
        }
    }

    /**
     * Indica si el modelo es de solo lectura.
     *
     * @return true si no admite post/put/delete
     */
    public final boolean isReadOnly() {
        return readOnly();
    }

    /**
     * Indica si la tabla tiene la columna active (borrado lógico).
     *
     * @return true si existe
     */
    public final boolean hasActive() {
        return SchemaInfo.hasColumn(table, "active");
    }

    // ------------------------------------------------------------------ internos

    /**
     * Ejecuta una consulta y deja el resultado como "última búsqueda".
     *
     * @param where        condición (puede ser null)
     * @param params       parámetros
     * @param ignoreActive true para no filtrar por active
     * @param limit        límite (0 = sin límite)
     * @param offset       desplazamiento
     * @return lista resultante
     */
    private List<T> run(String where, List<Object> params, boolean ignoreActive, int limit, int offset) {
        message = "";
        try {
            data = fetch(where, params, ignoreActive, limit, offset);
        } catch (SQLException ex) {
            message = friendly(ex);
            data = new ArrayList<>();
        }
        return data;
    }

    /**
     * SELECT genérico de la tabla con mapeo a entidades.
     *
     * @param where        condición SQL con ?
     * @param params       valores de los ?
     * @param ignoreActive true para no filtrar por active
     * @param limit        límite de filas (0 = todas)
     * @param offset       desplazamiento
     * @return entidades leídas
     * @throws SQLException si falla la consulta
     */
    private List<T> fetch(String where, List<Object> params, boolean ignoreActive, int limit, int offset)
            throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT * FROM `").append(table).append('`');
        List<String> conds = new ArrayList<>();
        if (where != null) {
            conds.add(where);
        }
        String af = activeClause(ignoreActive);
        if (af != null) {
            conds.add(af);
        }
        if (!conds.isEmpty()) {
            sql.append(" WHERE ").append(String.join(" AND ", conds));
        }
        sql.append(" ORDER BY ").append(orderBy);
        if (limit > 0) {
            sql.append(" LIMIT ").append(limit).append(" OFFSET ").append(Math.max(offset, 0));
        }
        List<T> out = new ArrayList<>();
        try (PreparedStatement ps = ConexionDB.get().prepareStatement(sql.toString())) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                ResultSetMetaData md = rs.getMetaData();
                Set<String> labels = new HashSet<>();
                for (int i = 1; i <= md.getColumnCount(); i++) {
                    labels.add(md.getColumnLabel(i).toLowerCase());
                }
                while (rs.next()) {
                    T e = map(rs);
                    if (labels.contains("active")) {
                        e.setActive(rs.getBoolean("active"));
                    }
                    if (labels.contains("last_update")) {
                        e.setLastUpdate(ldt(rs, "last_update"));
                    }
                    out.add(e);
                }
            }
        }
        return out;
    }

    /**
     * Condición de registros activos.
     *
     * @param ignore true para omitirla
     * @return "active = 1" o null
     */
    private String activeClause(boolean ignore) {
        return (!ignore && !includeInactive && hasActive()) ? "active = 1" : null;
    }

    /**
     * Cláusula WHERE de la llave primaria.
     *
     * @return texto SQL con ? por cada columna de la llave
     */
    private String pkWhere() {
        return Arrays.stream(pk).map(c -> "`" + c + "` = ?").collect(Collectors.joining(" AND "));
    }

    /**
     * Verifica que el registro exista.
     *
     * @param e entidad
     * @return true si existe
     * @throws SQLException si falla la consulta
     */
    private boolean exists(T e) throws SQLException {
        try (PreparedStatement ps = ConexionDB.get().prepareStatement(
                "SELECT 1 FROM `" + table + "` WHERE " + pkWhere())) {
            bind(ps, Arrays.asList(e.keyValues()));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * Valida que las llaves foráneas apunten a registros existentes y activos.
     *
     * @param e entidad
     * @return mensaje de error o null si todo está bien
     */
    private String checkReferences(T e) {
        for (Entity r : e.references()) {
            if (!r.isActive()) {
                return "La referencia '" + r.getLabel() + "' está inactiva y no puede enlazarse.";
            }
        }
        return null;
    }

    /**
     * Regla de composición: no se elimina un registro con dependientes activos
     * (las tablas históricas rental/payment no bloquean el borrado lógico). En el DELETE físico
     * (tabla sin columna active) cuentan todos los dependientes, porque la BD los exigiría.
     *
     * @param e entidad a eliminar
     * @return mensaje de rechazo o null
     * @throws SQLException si falla una consulta
     */
    private String dependents(T e) throws SQLException {
        boolean soft = hasActive();
        for (SchemaInfo.ExportedKey k : SchemaInfo.exportedKeys(table)) {
            int idx = Arrays.asList(pk).indexOf(k.parentColumn());
            if (idx < 0 || (soft && HISTORY_TABLES.contains(k.childTable()))) {
                continue;
            }
            String sql = "SELECT COUNT(*) FROM `" + k.childTable() + "` WHERE `" + k.childColumn() + "` = ?"
                    + (soft && SchemaInfo.hasColumn(k.childTable(), "active") ? " AND active = 1" : "");
            try (PreparedStatement ps = ConexionDB.get().prepareStatement(sql)) {
                bind(ps, List.of(e.keyValues()[idx]));
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getLong(1) > 0) {
                        return "No se puede eliminar: " + rs.getLong(1) + " registro(s) de '"
                                + k.childTable() + "' dependen de este registro (FK " + k.childColumn() + ").";
                    }
                }
            }
        }
        return null;
    }

    /**
     * Asigna los parámetros a un PreparedStatement.
     *
     * @param ps     sentencia
     * @param params valores
     * @throws SQLException si falla la asignación
     */
    private static void bind(PreparedStatement ps, List<?> params) throws SQLException {
        int i = 1;
        for (Object p : params) {
            if (p == null) {
                ps.setNull(i, Types.NULL);
            } else if (p instanceof LocalDateTime t) {
                ps.setTimestamp(i, Timestamp.valueOf(t));
            } else if (p instanceof LocalDate d) {
                ps.setDate(i, java.sql.Date.valueOf(d));
            } else {
                ps.setObject(i, p);
            }
            i++;
        }
    }

    /**
     * Normaliza un valor de llave: números a Integer y textos numéricos a Integer.
     *
     * @param o valor
     * @return valor normalizado
     */
    private static Object norm(Object o) {
        if (o instanceof Entity en) {
            return norm(en.getId());
        }
        if (o instanceof Number n) {
            return n.intValue();
        }
        if (o instanceof String s && s.trim().matches("\\d+")) {
            return Integer.valueOf(s.trim());
        }
        return o;
    }

    /**
     * Convierte un id (simple, arreglo o lista) en lista de valores normalizados.
     *
     * @param id id recibido
     * @return lista de valores de llave
     */
    private static List<Object> normalizeKey(Object id) {
        List<Object> out = new ArrayList<>();
        if (id instanceof Object[] arr) {
            for (Object o : arr) {
                out.add(norm(o));
            }
        } else if (id instanceof Collection<?> c) {
            for (Object o : c) {
                out.add(norm(o));
            }
        } else if (id instanceof Entity en && en.keyValues().length > 1) {
            for (Object o : en.keyValues()) {
                out.add(norm(o));
            }
        } else if (id != null) {
            out.add(norm(id));
        }
        return out;
    }

    /**
     * Traduce errores SQL a mensajes comprensibles.
     *
     * @param ex excepción
     * @return mensaje para el usuario
     */
    private static String friendly(SQLException ex) {
        return switch (ex.getErrorCode()) {
            case 1062 -> "Registro duplicado: ya existe un valor igual en una llave única. (" + ex.getMessage() + ")";
            case 1451 -> "No se puede eliminar/modificar: otros registros dependen de este (llave foránea).";
            case 1452 -> "La llave foránea indicada no existe en la tabla referenciada.";
            case 1048 -> "Un campo obligatorio no puede quedar vacío. (" + ex.getMessage() + ")";
            case 1406 -> "Un valor excede la longitud permitida por la columna. (" + ex.getMessage() + ")";
            case 1265, 1366 -> "Valor con formato inválido para la columna. (" + ex.getMessage() + ")";
            default -> ex.getMessage();
        };
    }
}
