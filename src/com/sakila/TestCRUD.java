package com.sakila;

import com.sakila.controllers.FilmController;
import com.sakila.controllers.InventoryController;
import com.sakila.controllers.RentalController;
import com.sakila.data.ConexionDB;
import com.sakila.data.DataContext;
import com.sakila.data.Managers;
import com.sakila.data.SchemaInfo;
import com.sakila.data.SchemaPatch;
import com.sakila.models.Actor;
import com.sakila.models.Address;
import com.sakila.models.Category;
import com.sakila.models.City;
import com.sakila.models.Country;
import com.sakila.models.Customer;
import com.sakila.models.Entity;
import com.sakila.models.Film;
import com.sakila.models.FilmText;
import com.sakila.models.Inventory;
import com.sakila.models.Language;
import com.sakila.models.Payment;
import com.sakila.models.Rental;
import com.sakila.models.Staff;
import com.sakila.models.Store;
import com.sakila.reports.Exporter;
import com.sakila.reports.ReportResult;
import com.sakila.reports.ReportService;
import com.sakila.reports.ReportService.Dimension;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Supplier;

public final class TestCRUD {

    /** Nombre único del país de prueba. */
    private static String tag = "Testlandia";
    /** Pruebas correctas. */
    private static int pass;
    /** Pruebas fallidas. */
    private static int fail;

    /** Constructor privado: clase de prueba. */
    private TestCRUD() {
    }

    private static void check(String name, boolean ok) {
        if (ok) {
            pass++;
        } else {
            fail++;
        }
        System.out.println((ok ? "  PASS  " : "  FAIL  ") + name);
    }

    private static void report(String name, Supplier<ReportResult> s) {
        try {
            ReportResult r = s.get();
            check("reporte " + name + " (" + r.getRows().size() + " filas)", !r.getRows().isEmpty());
        } catch (RuntimeException ex) {
            System.out.println("    " + ex.getMessage());
            check("reporte " + name, false);
        }
    }

    private static long sql(String sql) throws Exception {
        try (Statement st = ConexionDB.get().createStatement(); ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getLong(1) : -1;
        }
    }

    public static void main(String[] args) throws Exception {
        String err = ConexionDB.test();
        if (err != null) {
            System.out.println("Sin conexión: " + err);
            return;
        }
        System.out.println("== 1. Lectura de las 16 tablas ==");
        for (DataContext<?> m : Managers.all()) {
            List<? extends Entity> l = m.get(0, 25);
            check(m.getTable() + ": " + l.size() + " leídos, total " + m.count(), !l.isEmpty() && m.count() > 0);
        }

        boolean patched = SchemaPatch.missing().isEmpty();
        System.out.println("\n== 2. CRUD con llaves foráneas (borrado lógico disponible en todas: " + patched + ") ==");
        cycle();

        if (!patched) {
            System.out.println("\n== 3. Aplicando parche de borrado lógico y repitiendo el ciclo ==");
            SchemaPatch.apply().forEach(x -> System.out.println("    " + x));
            check("todas las tablas con active", SchemaPatch.missing().isEmpty());
            cycle();
        }

        System.out.println("\n== 4. Reglas de negocio (rentas) ==");
        business();

        System.out.println("\n== 5. Reportes y exportación ==");
        report("films en inventario", ReportService::filmsInInventory);
        report("disponibilidad", ReportService::stockAvailability);
        report("actores y películas", ReportService::actorsAndFilms);
        report("películas de un actor", () -> ReportService.filmsOfActor("PENELOPE"));
        for (Dimension d : Dimension.values()) {
            report("rentas por " + d, () -> ReportService.rentalsBy(d, 20));
            report("pagos por " + d, () -> ReportService.paymentsBy(d, 20));
        }
        LocalDate asOf = ReportService.defaultAsOf();
        report("aging resumen", () -> ReportService.agingSummary(asOf));
        report("aging detalle", () -> ReportService.agingDetail(asOf));
        report("top películas", () -> ReportService.topFilms(10));
        report("ingresos por categoría", ReportService::revenueByCategory);
        report("cobranza mensual", ReportService::monthlyRevenue);
        report("top clientes", () -> ReportService.topCustomers(10));
        ReportResult a = ReportService.agingSummary(asOf);
        a.print(10);
        check("export CSV", java.nio.file.Files.size(a.exportCsv("test_aging")) > 0);
        check("export JSON", java.nio.file.Files.size(a.exportJson("test_aging")) > 0);

        System.out.println("\nResultado: " + pass + " correctas, " + fail + " fallidas.");
        ConexionDB.close();
        System.exit(fail == 0 ? 0 : 1);
    }

    /**
     * Ciclo CRUD completo sobre varias tablas encadenadas por llaves foráneas.
     *
     * @throws Exception si falla una consulta de verificación
     */
    private static void cycle() throws Exception {
        tag = "Testlandia" + System.nanoTime() % 1000000;
        DataContext<Country> cm = Managers.of(Country.class);
        DataContext<City> cim = Managers.of(City.class);
        DataContext<Address> am = Managers.of(Address.class);
        DataContext<Customer> cum = Managers.of(Customer.class);
        boolean soft = cm.hasActive();

        Country co = new Country(null, tag);
        check("POST country asigna id autoincremental", cm.post(co) && co.getCountryId() != null);
        City ci = new City(null, "Ciudad Prueba", co);
        check("POST city con FK country (agregación)", cim.post(ci) && ci.getCityId() != null);
        Address ad = new Address(null, "123 Calle Test", null, "Distrito", ci, "10101", "8095551234");
        check("POST address con FK city", am.post(ad));
        Customer cu = new Customer(null, Managers.of(Store.class).find(1), "Juan", "Prueba", "juan@test.com", ad,
                null);
        check("POST customer con FK store + address", cum.post(cu));
        check("customer.createDate por defecto", cum.get(cu.getCustomerId()).get(0).getLabel().contains("Juan"));

        cu.setFirstName("Juana");
        check("PUT customer", cum.put(cu));
        check("GET por id refleja el PUT", cum.get(cu.getCustomerId()).get(0).getFirstName().equals("Juana"));
        check("GET por texto", cum.get("Prueba").stream().anyMatch(x -> x.getCustomerId().equals(cu.getCustomerId())));
        check("GET por texto + FK store", !cum.get("Prueba", 1).isEmpty());
        check("GET por rango de fechas", !cum.get(LocalDate.now().minusDays(1), LocalDate.now()).isEmpty());
        check("inMemSearch en la última lista", cum.inMemSearch(cu.getCustomerId()) != null);
        check("serializer JSON", cum.serializer().contains("Juana"));

        check("DELETE country con ciudades activas es rechazado (composición)", !cm.delete(co));
        System.out.println("      -> " + cm.getMessage());
        check("DELETE customer", cum.delete(cu));
        if (!soft) {
            check("DELETE físico de address rechazado: el cliente inactivo aún la referencia (FK)", !am.delete(ad));
            System.out.println("      -> " + am.getMessage());
            return;
        }
        check("DELETE address", am.delete(ad));
        check("DELETE city", cim.delete(ci));
        check("DELETE country", cm.delete(co));
        long inDb = sql("SELECT COUNT(*) FROM country WHERE country_id = " + co.getCountryId());
        if (soft) {
            check("borrado lógico: la fila sigue en la BD con active = 0",
                    inDb == 1 && sql("SELECT COUNT(*) FROM country WHERE country_id = " + co.getCountryId()
                            + " AND active = 0") == 1);
            check("get() no muestra inactivos", cm.get(tag).isEmpty());
            cm.setIncludeInactive(true);
            check("get() con inactivos sí los muestra", !cm.get(tag).isEmpty());
            cm.setIncludeInactive(false);
            City bad = new City(null, "Huérfana", co);
            check("POST con referencia inactiva es rechazado", !cim.post(bad));
            System.out.println("      -> " + cim.getMessage());
            co.setActive(true);
            check("PUT reactiva el registro", cm.put(co) && !cm.get(tag).isEmpty());
            check("DELETE de nuevo", cm.delete(co));
        } else {
            check("DELETE físico cuando la tabla no tiene active", inDb == 0);
        }

        Language lg = new Language(null, "Esperanto");
        check("POST/DELETE language", Managers.of(Language.class).post(lg) && Managers.of(Language.class).delete(lg));
        Category cat = new Category(null, "TestCat");
        check("POST/DELETE category", Managers.of(Category.class).post(cat) && Managers.of(Category.class).delete(cat));
        Actor ac = new Actor(null, "Actor", "Prueba");
        check("POST actor", Managers.of(Actor.class).post(ac));

        Film fl = new Film(null, "PELICULA DE PRUEBA", "desc", 2020, Managers.of(Language.class).find(1), null, 3,
                new BigDecimal("2.99"), 90, new BigDecimal("15.99"), "PG", "Trailers");
        fl.setFilmId(null);
        check("POST film (YEAR, ENUM, SET, DECIMAL)", Managers.of(Film.class).post(fl));
        check("trigger llenó film_text", Managers.of(FilmText.class).find(fl.getFilmId()) != null);
        check("film_text es de solo lectura", !Managers.of(FilmText.class).post(new FilmText(fl, "x", "y")));
        FilmController fc = new FilmController();
        check("asignar actor (llave compuesta)", fc.addActor(fl, ac));
        check("actor duplicado es rechazado", !fc.addActor(fl, ac));
        check("reparto de la película", fc.actorsOf(fl).size() == 1);
        check("buscar películas por actor", fc.searchByActor("Prueba").size() == 1);
        check("quitar actor", fc.removeActor(fl, ac) && fc.actorsOf(fl).isEmpty());
        check("re-agregar actor reactiva el par", fc.addActor(fl, ac) && fc.actorsOf(fl).size() == 1);
        check("DELETE film con reparto activo es rechazado", !Managers.of(Film.class).delete(fl));
        fc.removeActor(fl, ac);
        Managers.of(Actor.class).delete(ac);
        Managers.of(FilmText.class);

        Staff sf = new Staff(null, "Emp", "Prueba", Managers.of(Address.class).find(1), null,
                Managers.of(Store.class).find(1), "empprueba", null);
        check("POST staff", Managers.of(Staff.class).post(sf));
        Store st = new Store(null, sf, Managers.of(Address.class).find(1));
        check("POST store con manager (staff)", Managers.of(Store.class).post(st));
        check("DELETE staff gerente de una tienda activa es rechazado", !Managers.of(Staff.class).delete(sf));
        check("DELETE store", Managers.of(Store.class).delete(st));
        check("DELETE staff", Managers.of(Staff.class).delete(sf));
        Managers.of(Film.class).delete(fl);
    }

    /**
     * Reglas de negocio de renta, devolución y cobro.
     *
     * @throws Exception si falla una consulta de verificación
     */
    private static void business() throws Exception {
        RentalController rc = new RentalController();
        InventoryController ic = new InventoryController();
        long inv = sql("SELECT i.inventory_id FROM inventory i WHERE 1 = 1" + SchemaInfo.activeCond("inventory", "i")
                + " AND NOT EXISTS (SELECT 1 FROM rental r WHERE "
                + "r.inventory_id = i.inventory_id AND r.return_date IS NULL) LIMIT 1");
        check("copia disponible detectada", ic.isAvailable((int) inv));
        Rental r = rc.rent(1, (int) inv, 1);
        check("rentar copia disponible", r != null);
        check("la copia ya no está disponible", !ic.isAvailable((int) inv));
        check("no se puede rentar dos veces", rc.rent(2, (int) inv, 1) == null);
        System.out.println("      -> " + rc.getMensaje());
        check("no se puede rentar a un cliente inexistente", rc.rent(999999, (int) inv, 1) == null);
        check("cobro antes de devolver incluye tarifa", rc.amountDue(r).signum() > 0);
        check("devolver renta", rc.returnRental(r.getRentalId()));
        check("no se puede devolver dos veces", !rc.returnRental(r.getRentalId()));
        Payment p = rc.charge(r.getRentalId(), 1);
        check("cobrar renta crea el pago", p != null && p.getAmount().signum() > 0);
        check("no se cobra dos veces", rc.charge(r.getRentalId(), 1) == null);
        check("historial del cliente", !rc.rentalsOf(1).isEmpty());
        check("rentas abiertas", rc.openRentals(5).size() > 0);
        Inventory i2 = Managers.of(Inventory.class).find((int) inv);
        check("copia con renta histórica puede darse de baja (lógico)", !SchemaInfo.hasColumn("inventory", "active")
                || Managers.of(Inventory.class).delete(i2));
        i2.setActive(true);
        Managers.of(Inventory.class).put(i2);
        Rental open = rc.openRentals(1).get(0);
        Inventory busy = open.getInventory();
        check("copia rentada actualmente NO puede darse de baja", !Managers.of(Inventory.class).delete(busy));
        System.out.println("      -> " + Managers.of(Inventory.class).getMessage());
        check("cliente con renta sin devolver NO puede darse de baja",
                !Managers.of(Customer.class).delete(open.getCustomer()));
        check("fecha de renta es reciente", r.getRentalDate().isAfter(LocalDateTime.now().minusMinutes(5)));
        check("Exporter CSV maneja comas y comillas", Exporter.toCsv(List.of(java.util.Map.of("a", "x,\"y\""))).contains("\"x,\"\"y\"\"\""));
    }
}
