package com.sakila.reports;

import com.sakila.data.ConexionDB;
import com.sakila.data.SchemaInfo;
import com.sakila.util.Config;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public final class ReportService {

    /** Dimensiones de análisis de rentas y pagos. */
    public enum Dimension {
        /** Por tienda. */
        STORE("Tienda"),
        /** Por ciudad del cliente. */
        CITY("Ciudad"),
        /** Por país del cliente. */
        COUNTRY("País"),
        /** Por cliente. */
        CUSTOMER("Cliente");

        /** Nombre para el título del reporte. */
        private final String label;

        /**
         * Crea la dimensión.
         *
         * @param label nombre legible
         */
        Dimension(String label) {
            this.label = label;
        }

        /**
         * Nombre legible.
         *
         * @return nombre
         */
        public String getLabel() {
            return label;
        }
    }

    /** Tramos del aging (días de atraso). */
    private static final String[] BUCKETS = {"Corriente (0 días)", "1 - 30 días", "31 - 60 días", "61 - 90 días",
        "Más de 90 días"};

    /** Joins comunes a cliente, dirección, ciudad y país. */
    private static final String CUSTOMER_GEO = " JOIN customer c ON c.customer_id = %s.customer_id"
            + " JOIN address a ON a.address_id = c.address_id"
            + " JOIN city ci ON ci.city_id = a.city_id"
            + " JOIN country co ON co.country_id = ci.country_id";

    /** Constructor privado: clase utilitaria. */
    private ReportService() {
    }

    // ------------------------------------------------------------------ inventario

    /**
     * Películas en inventario: copias por tienda, tarifa y valor de reposición.
     *
     * @return reporte con totales y promedios
     */
    public static ReportResult filmsInInventory() {
        ReportResult rep = new ReportResult("Películas en inventario (copias por tienda)");
        List<Integer> stores = new ArrayList<>();
        for (Map<String, Object> s : query("SELECT store_id FROM store ORDER BY store_id")) {
            stores.add(((Number) s.get("store_id")).intValue());
        }
        StringBuilder cols = new StringBuilder();
        for (int s : stores) {
            cols.append(", SUM(i.store_id = ").append(s).append(") AS tienda_").append(s);
        }
        String sql = "SELECT f.film_id, f.title, f.rating, f.rental_rate, COUNT(i.inventory_id) AS copias" + cols
                + ", ROUND(COUNT(i.inventory_id) * f.replacement_cost, 2) AS valor_reposicion"
                + " FROM film f LEFT JOIN inventory i ON i.film_id = f.film_id" + SchemaInfo.activeCond("inventory", "i")
                + " WHERE 1 = 1" + SchemaInfo.activeCond("film", "f")
                + " GROUP BY f.film_id, f.title, f.rating, f.rental_rate, f.replacement_cost"
                + " ORDER BY copias DESC, f.title";
        rep.getRows().addAll(query(sql));
        long copies = sum(rep, "copias").longValue();
        long noStock = rep.getRows().stream().filter(r -> ((Number) r.get("copias")).intValue() == 0).count();
        rep.getSummary().put("Películas (títulos)", rep.getRows().size());
        rep.getSummary().put("Películas sin existencia", noStock);
        rep.getSummary().put("Total de copias", copies);
        rep.getSummary().put("Promedio de copias por título", avg(copies, rep.getRows().size()));
        rep.getSummary().put("Valor total de reposición", sum(rep, "valor_reposicion"));
        for (int s : stores) {
            rep.getSummary().put("Copias en tienda " + s, sum(rep, "tienda_" + s).longValue());
        }
        return rep;
    }

    /**
     * Disponibilidad actual por tienda: copias totales, rentadas y disponibles.
     *
     * @return reporte
     */
    public static ReportResult stockAvailability() {
        ReportResult rep = new ReportResult("Disponibilidad de inventario por tienda");
        rep.getRows().addAll(query("SELECT i.store_id AS tienda, COUNT(*) AS copias,"
                + " SUM(op.inventory_id IS NOT NULL) AS rentadas_ahora,"
                + " SUM(op.inventory_id IS NULL) AS disponibles"
                + " FROM inventory i LEFT JOIN (SELECT DISTINCT inventory_id FROM rental WHERE return_date IS NULL) op"
                + " ON op.inventory_id = i.inventory_id WHERE 1 = 1" + SchemaInfo.activeCond("inventory", "i")
                + " GROUP BY i.store_id ORDER BY i.store_id"));
        rep.getSummary().put("Total de copias", sum(rep, "copias"));
        rep.getSummary().put("Rentadas ahora", sum(rep, "rentadas_ahora"));
        rep.getSummary().put("Disponibles", sum(rep, "disponibles"));
        return rep;
    }

    // ------------------------------------------------------------------ actores y películas

    /**
     * Actores y el número de películas en las que participan (agrupado en memoria con HashMap).
     *
     * @return reporte
     */
    public static ReportResult actorsAndFilms() {
        ReportResult rep = new ReportResult("Actores y películas en las que participan");
        List<Map<String, Object>> pairs = query("SELECT a.actor_id, CONCAT(a.first_name, ' ', a.last_name) AS actor,"
                + " f.film_id, f.title FROM actor a"
                + " JOIN film_actor fa ON fa.actor_id = a.actor_id" + SchemaInfo.activeCond("film_actor", "fa")
                + " JOIN film f ON f.film_id = fa.film_id" + SchemaInfo.activeCond("film", "f")
                + " WHERE 1 = 1" + SchemaInfo.activeCond("actor", "a") + " ORDER BY a.actor_id, f.title");
        Map<Integer, List<Map<String, Object>>> byActor = pairs.stream().collect(Collectors.groupingBy(
                m -> ((Number) m.get("actor_id")).intValue(), LinkedHashMap::new, Collectors.toList()));
        List<Map<String, Object>> rows = new ArrayList<>();
        for (Map.Entry<Integer, List<Map<String, Object>>> e : byActor.entrySet()) {
            Map<String, Object> r = new LinkedHashMap<>();
            r.put("actor_id", e.getKey());
            r.put("actor", e.getValue().get(0).get("actor"));
            r.put("peliculas", e.getValue().size());
            r.put("titulos", e.getValue().stream().limit(4).map(m -> String.valueOf(m.get("title")))
                    .collect(Collectors.joining("; ")) + (e.getValue().size() > 4 ? "; ..." : ""));
            rows.add(r);
        }
        rows.sort((x, y) -> Integer.compare((Integer) y.get("peliculas"), (Integer) x.get("peliculas")));
        rep.getRows().addAll(rows);
        rep.getSummary().put("Actores con películas", rows.size());
        rep.getSummary().put("Total de participaciones", pairs.size());
        rep.getSummary().put("Promedio de películas por actor", avg(pairs.size(), rows.size()));
        if (!rows.isEmpty()) {
            rep.getSummary().put("Actor con más películas", rows.get(0).get("actor") + " (" + rows.get(0).get("peliculas") + ")");
        }
        return rep;
    }

    /**
     * Películas en las que participa un actor (búsqueda por nombre).
     *
     * @param actorText parte del nombre del actor
     * @return reporte con las películas
     */
    public static ReportResult filmsOfActor(String actorText) {
        ReportResult rep = new ReportResult("Películas del actor '" + actorText + "'");
        rep.getRows().addAll(query("SELECT CONCAT(a.first_name, ' ', a.last_name) AS actor, f.film_id, f.title,"
                + " f.rating, f.rental_rate FROM actor a"
                + " JOIN film_actor fa ON fa.actor_id = a.actor_id" + SchemaInfo.activeCond("film_actor", "fa")
                + " JOIN film f ON f.film_id = fa.film_id" + SchemaInfo.activeCond("film", "f")
                + " WHERE CONCAT(a.first_name, ' ', a.last_name) LIKE ?" + SchemaInfo.activeCond("actor", "a")
                + " ORDER BY actor, f.title", "%" + actorText.trim() + "%"));
        rep.getSummary().put("Películas", rep.getRows().size());
        rep.getSummary().put("Tarifa promedio", rep.getRows().isEmpty() ? BigDecimal.ZERO : avgOf(rep, "rental_rate"));
        return rep;
    }

    // ------------------------------------------------------------------ rentas y pagos

    /**
     * Rentas por tienda, ciudad, país o cliente.
     *
     * @param d    dimensión
     * @param topN máximo de filas (0 = todas)
     * @return reporte con total y promedio
     */
    public static ReportResult rentalsBy(Dimension d, int topN) {
        ReportResult rep = new ReportResult("Rentas por " + d.getLabel().toLowerCase()
                + (d == Dimension.STORE ? "" : " (según ubicación del cliente)"));
        String[] gl = groupAndLabel(d, "i.store_id");
        String sql = "SELECT " + gl[1] + " AS " + d.name().toLowerCase() + ", COUNT(*) AS rentas,"
                + " COUNT(DISTINCT r.customer_id) AS clientes, SUM(r.return_date IS NULL) AS sin_devolver,"
                + " ROUND(AVG(DATEDIFF(r.return_date, r.rental_date)), 2) AS dias_promedio"
                + " FROM rental r JOIN inventory i ON i.inventory_id = r.inventory_id"
                + String.format(CUSTOMER_GEO, "r")
                + " GROUP BY " + gl[0] + " ORDER BY rentas DESC, 1" + (topN > 0 ? " LIMIT " + topN : "");
        rep.getRows().addAll(query(sql));
        long total = sum(rep, "rentas").longValue();
        rep.getSummary().put("Grupos mostrados", rep.getRows().size());
        rep.getSummary().put("Total de rentas (en las filas)", total);
        rep.getSummary().put("Promedio de rentas por grupo", avg(total, rep.getRows().size()));
        rep.getSummary().put("Rentas sin devolver", sum(rep, "sin_devolver"));
        return rep;
    }

    /**
     * Pagos o cobranzas por tienda, ciudad, país o cliente.
     *
     * @param d    dimensión
     * @param topN máximo de filas (0 = todas)
     * @return reporte con total y promedio
     */
    public static ReportResult paymentsBy(Dimension d, int topN) {
        ReportResult rep = new ReportResult("Pagos / cobranzas por " + d.getLabel().toLowerCase()
                + (d == Dimension.STORE ? "" : " (según ubicación del cliente)"));
        String[] gl = groupAndLabel(d, "COALESCE(i.store_id, s.store_id)");
        String sql = "SELECT " + gl[1] + " AS " + d.name().toLowerCase() + ", COUNT(*) AS pagos,"
                + " SUM(p.amount) AS total_cobrado, ROUND(AVG(p.amount), 2) AS promedio,"
                + " MIN(p.amount) AS minimo, MAX(p.amount) AS maximo"
                + " FROM payment p JOIN staff s ON s.staff_id = p.staff_id"
                + " LEFT JOIN rental r ON r.rental_id = p.rental_id"
                + " LEFT JOIN inventory i ON i.inventory_id = r.inventory_id"
                + String.format(CUSTOMER_GEO, "p")
                + " GROUP BY " + gl[0] + " ORDER BY total_cobrado DESC, 1" + (topN > 0 ? " LIMIT " + topN : "");
        rep.getRows().addAll(query(sql));
        BigDecimal total = sum(rep, "total_cobrado");
        long n = sum(rep, "pagos").longValue();
        rep.getSummary().put("Grupos mostrados", rep.getRows().size());
        rep.getSummary().put("Total cobrado (en las filas)", total);
        rep.getSummary().put("Número de pagos", n);
        rep.getSummary().put("Promedio por pago", n == 0 ? BigDecimal.ZERO : total.divide(BigDecimal.valueOf(n), 2, RoundingMode.HALF_UP));
        rep.getSummary().put("Promedio por grupo", avg(total, rep.getRows().size()));
        return rep;
    }

    // ------------------------------------------------------------------ aging

    /**
     * Fecha de corte por defecto del aging: la fecha de la última renta registrada.
     *
     * @return fecha de la última renta (o hoy si no hay rentas)
     */
    public static LocalDate defaultAsOf() {
        List<Map<String, Object>> r = query("SELECT MAX(rental_date) AS d FROM rental");
        Object d = r.isEmpty() ? null : r.get(0).get("d");
        return d instanceof LocalDateTime t ? t.toLocalDate() : LocalDate.now();
    }

    /**
     * Detalle del aging de cuentas por cobrar: rentas con saldo pendiente
     * (tarifa sin pagar + mora de copias sin devolver vencidas), con sus días de atraso.
     * La mora diaria se configura con <code>late.fee.per.day</code>.
     *
     * @param asOf fecha de corte
     * @return reporte con una fila por renta con saldo
     */
    public static ReportResult agingDetail(LocalDate asOf) {
        ReportResult rep = new ReportResult("Aging de cuentas por cobrar - detalle (corte " + asOf + ")");
        rep.getRows().addAll(agingRows(asOf));
        rep.getSummary().put("Rentas con saldo", rep.getRows().size());
        rep.getSummary().put("Saldo total por cobrar", sum(rep, "saldo"));
        rep.getSummary().put("Mora diaria aplicada", Config.get("late.fee.per.day", "1.00"));
        return rep;
    }

    /**
     * Resumen del aging por tramos (corriente, 1-30, 31-60, 61-90 y más de 90 días).
     * Los tramos se acumulan en memoria con un LinkedHashMap.
     *
     * @param asOf fecha de corte
     * @return reporte con un tramo por fila
     */
    public static ReportResult agingSummary(LocalDate asOf) {
        ReportResult rep = new ReportResult("Aging de cuentas por cobrar - resumen por tramos (corte " + asOf + ")");
        Map<String, long[]> count = new LinkedHashMap<>();
        Map<String, BigDecimal> amount = new LinkedHashMap<>();
        for (String b : BUCKETS) {
            count.put(b, new long[1]);
            amount.put(b, BigDecimal.ZERO);
        }
        BigDecimal total = BigDecimal.ZERO;
        for (Map<String, Object> r : agingRows(asOf)) {
            int days = ((Number) r.get("dias_atraso")).intValue();
            String b = days == 0 ? BUCKETS[0] : days <= 30 ? BUCKETS[1] : days <= 60 ? BUCKETS[2]
                    : days <= 90 ? BUCKETS[3] : BUCKETS[4];
            BigDecimal s = (BigDecimal) r.get("saldo");
            count.get(b)[0]++;
            amount.merge(b, s, BigDecimal::add);
            total = total.add(s);
        }
        for (String b : BUCKETS) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("tramo", b);
            row.put("rentas", count.get(b)[0]);
            row.put("saldo", amount.get(b));
            row.put("porcentaje", total.signum() == 0 ? BigDecimal.ZERO
                    : amount.get(b).multiply(BigDecimal.valueOf(100)).divide(total, 2, RoundingMode.HALF_UP));
            rep.getRows().add(row);
        }
        long n = count.values().stream().mapToLong(a -> a[0]).sum();
        rep.getSummary().put("Rentas con saldo", n);
        rep.getSummary().put("Saldo total por cobrar", total);
        rep.getSummary().put("Saldo promedio por renta", n == 0 ? BigDecimal.ZERO : total.divide(BigDecimal.valueOf(n), 2, RoundingMode.HALF_UP));
        return rep;
    }

    /**
     * Consulta las rentas con saldo pendiente a una fecha de corte.
     *
     * @param asOf fecha de corte
     * @return filas del detalle
     */
    private static List<Map<String, Object>> agingRows(LocalDate asOf) {
        Timestamp cut = Timestamp.valueOf(asOf.plusDays(1).atStartOfDay());
        String due = "DATE_ADD(r.rental_date, INTERVAL f.rental_duration DAY)";
        String sql = "SELECT t.*, (t.tarifa_sin_pagar + t.mora) AS saldo FROM ("
                + "SELECT r.rental_id, r.customer_id, CONCAT(c.first_name, ' ', c.last_name) AS cliente, f.title AS pelicula,"
                + " DATE(r.rental_date) AS fecha_renta, DATE(" + due + ") AS vence,"
                + " GREATEST(DATEDIFF(?, " + due + "), 0) AS dias_atraso,"
                + " GREATEST(f.rental_rate - COALESCE(pd.pagado, 0), 0) AS tarifa_sin_pagar,"
                + " CASE WHEN r.return_date IS NULL THEN GREATEST(DATEDIFF(?, " + due + "), 0) * ? ELSE 0 END AS mora"
                + " FROM rental r JOIN inventory i ON i.inventory_id = r.inventory_id"
                + " JOIN film f ON f.film_id = i.film_id JOIN customer c ON c.customer_id = r.customer_id"
                + " LEFT JOIN (SELECT rental_id, SUM(amount) AS pagado FROM payment WHERE rental_id IS NOT NULL"
                + " GROUP BY rental_id) pd ON pd.rental_id = r.rental_id WHERE r.rental_date < ?) t"
                + " WHERE (t.tarifa_sin_pagar + t.mora) > 0 ORDER BY t.dias_atraso DESC, saldo DESC, t.rental_id";
        return query(sql, cut, cut, new BigDecimal(Config.get("late.fee.per.day", "1.00")), cut);
    }

    // ------------------------------------------------------------------ otras métricas

    /**
     * Películas más rentadas con sus ingresos.
     *
     * @param n cantidad de películas
     * @return reporte
     */
    public static ReportResult topFilms(int n) {
        ReportResult rep = new ReportResult("Top " + n + " películas más rentadas");
        rep.getRows().addAll(query("SELECT f.film_id, f.title, COUNT(DISTINCT r.rental_id) AS rentas,"
                + " COALESCE(SUM(p.amount), 0) AS ingresos FROM film f"
                + " JOIN inventory i ON i.film_id = f.film_id JOIN rental r ON r.inventory_id = i.inventory_id"
                + " LEFT JOIN payment p ON p.rental_id = r.rental_id GROUP BY f.film_id, f.title"
                + " ORDER BY rentas DESC, ingresos DESC, f.title LIMIT " + n));
        rep.getSummary().put("Total de rentas (top)", sum(rep, "rentas"));
        rep.getSummary().put("Ingresos (top)", sum(rep, "ingresos"));
        return rep;
    }

    /**
     * Ingresos por categoría de película.
     *
     * @return reporte
     */
    public static ReportResult revenueByCategory() {
        ReportResult rep = new ReportResult("Ingresos por categoría de película");
        rep.getRows().addAll(query("SELECT c.name AS categoria, COUNT(DISTINCT r.rental_id) AS rentas,"
                + " SUM(p.amount) AS ingresos, ROUND(AVG(p.amount), 2) AS promedio FROM category c"
                + " JOIN film_category fc ON fc.category_id = c.category_id"
                + " JOIN inventory i ON i.film_id = fc.film_id JOIN rental r ON r.inventory_id = i.inventory_id"
                + " JOIN payment p ON p.rental_id = r.rental_id GROUP BY c.category_id, c.name ORDER BY ingresos DESC"));
        rep.getSummary().put("Total de ingresos", sum(rep, "ingresos"));
        rep.getSummary().put("Promedio por categoría", avg(sum(rep, "ingresos"), rep.getRows().size()));
        return rep;
    }

    /**
     * Cobranza por mes.
     *
     * @return reporte
     */
    public static ReportResult monthlyRevenue() {
        ReportResult rep = new ReportResult("Cobranza mensual");
        rep.getRows().addAll(query("SELECT DATE_FORMAT(payment_date, '%Y-%m') AS mes, COUNT(*) AS pagos,"
                + " SUM(amount) AS total, ROUND(AVG(amount), 2) AS promedio FROM payment GROUP BY mes ORDER BY mes"));
        rep.getSummary().put("Total cobrado", sum(rep, "total"));
        rep.getSummary().put("Promedio mensual", avg(sum(rep, "total"), rep.getRows().size()));
        return rep;
    }

    /**
     * Mejores clientes por monto pagado.
     *
     * @param n cantidad de clientes
     * @return reporte
     */
    public static ReportResult topCustomers(int n) {
        ReportResult rep = new ReportResult("Top " + n + " clientes por monto pagado");
        rep.getRows().addAll(query("SELECT c.customer_id, CONCAT(c.first_name, ' ', c.last_name) AS cliente,"
                + " COUNT(*) AS pagos, SUM(p.amount) AS total FROM customer c"
                + " JOIN payment p ON p.customer_id = c.customer_id GROUP BY c.customer_id, c.first_name, c.last_name"
                + " ORDER BY total DESC LIMIT " + n));
        rep.getSummary().put("Total (top)", sum(rep, "total"));
        rep.getSummary().put("Promedio por cliente (top)", avg(sum(rep, "total"), rep.getRows().size()));
        return rep;
    }

    // ------------------------------------------------------------------ internos

    /**
     * Expresiones GROUP BY y etiqueta para una dimensión.
     *
     * @param d         dimensión
     * @param storeExpr expresión SQL que da la tienda
     * @return arreglo {group by, etiqueta}
     */
    private static String[] groupAndLabel(Dimension d, String storeExpr) {
        return switch (d) {
            case STORE -> new String[]{storeExpr, "CONCAT('Tienda ', " + storeExpr + ")"};
            case CITY -> new String[]{"ci.city_id, ci.city, co.country", "CONCAT(ci.city, ', ', co.country)"};
            case COUNTRY -> new String[]{"co.country_id, co.country", "co.country"};
            case CUSTOMER -> new String[]{"c.customer_id, c.first_name, c.last_name",
                "CONCAT(c.first_name, ' ', c.last_name)"};
        };
    }

    /**
     * Ejecuta una consulta y devuelve las filas como mapas ordenados.
     *
     * @param sql    consulta
     * @param params parámetros
     * @return filas (fechas como LocalDate/LocalDateTime)
     */
    private static List<Map<String, Object>> query(String sql, Object... params) {
        List<Map<String, Object>> out = new ArrayList<>();
        try (PreparedStatement ps = ConexionDB.get().prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                ResultSetMetaData md = rs.getMetaData();
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    for (int c = 1; c <= md.getColumnCount(); c++) {
                        Object v = rs.getObject(c);
                        if (v instanceof Timestamp t) {
                            v = t.toLocalDateTime();
                        } else if (v instanceof java.sql.Date d) {
                            v = d.toLocalDate();
                        }
                        row.put(md.getColumnLabel(c), v);
                    }
                    out.add(row);
                }
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Error en el reporte: " + ex.getMessage(), ex);
        }
        return out;
    }

    /**
     * Suma una columna numérica del reporte.
     *
     * @param rep reporte
     * @param col columna
     * @return suma como BigDecimal
     */
    private static BigDecimal sum(ReportResult rep, String col) {
        BigDecimal t = BigDecimal.ZERO;
        for (Map<String, Object> r : rep.getRows()) {
            Object v = r.get(col);
            if (v != null) {
                t = t.add(new BigDecimal(v.toString()));
            }
        }
        return t;
    }

    /**
     * Promedio de una columna numérica del reporte.
     *
     * @param rep reporte
     * @param col columna
     * @return promedio con 2 decimales
     */
    private static BigDecimal avgOf(ReportResult rep, String col) {
        return avg(sum(rep, col), rep.getRows().size());
    }

    /**
     * División segura con 2 decimales.
     *
     * @param total total
     * @param n     cantidad
     * @return total / n, o 0 si n es 0
     */
    private static BigDecimal avg(Number total, int n) {
        return n == 0 ? BigDecimal.ZERO
                : new BigDecimal(total.toString()).divide(BigDecimal.valueOf(n), 2, RoundingMode.HALF_UP);
    }

    /**
     * División segura con 2 decimales (sobrecarga para BigDecimal).
     *
     * @param total total
     * @param n     cantidad
     * @return total / n, o 0 si n es 0
     */
    private static BigDecimal avg(BigDecimal total, int n) {
        return n == 0 ? BigDecimal.ZERO : total.divide(BigDecimal.valueOf(n), 2, RoundingMode.HALF_UP);
    }
}
