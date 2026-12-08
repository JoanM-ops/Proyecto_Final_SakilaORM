package com.sakila.controllers;

import com.sakila.data.ConexionDB;
import com.sakila.data.DataContext;
import com.sakila.data.Managers;
import com.sakila.data.SchemaInfo;
import com.sakila.data.SchemaPatch;
import com.sakila.models.Actor;
import com.sakila.models.Category;
import com.sakila.models.Customer;
import com.sakila.models.Entity;
import com.sakila.models.Film;
import com.sakila.models.Inventory;
import com.sakila.models.Payment;
import com.sakila.models.Rental;
import com.sakila.models.Staff;
import com.sakila.models.Store;
import com.sakila.reports.Exporter;
import com.sakila.reports.ReportResult;
import com.sakila.reports.ReportService;
import com.sakila.reports.ReportService.Dimension;
import com.sakila.util.Validator;
import com.sakila.views.Catalog;
import com.sakila.views.FilmView;
import com.sakila.views.InventoryView;
import com.sakila.views.PaymentView;
import com.sakila.views.Prompt;
import com.sakila.views.RentalView;
import com.sakila.views.View;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.stream.Collectors;

public class MenuControl {

    /** Scanner de la consola. */
    private final Scanner in;

    /**
     * Conecta el menú con el Scanner del ambiente.
     *
     * @param in Scanner de la consola
     */
    public MenuControl(Scanner in) {
        this.in = in;
    }

    /** Muestra el menú principal y lo repite hasta que el usuario elige salir. */
    public void show() {
        while (true) {
            System.out.println("\n================ SAKILA ORM - RENTA DE PELÍCULAS ================");
            System.out.println(" 1) Catálogos CRUD (las 16 tablas)");
            System.out.println(" 2) Gestión de inventario");
            System.out.println(" 3) Gestión de rentas y pagos");
            System.out.println(" 4) Gestión de films (reparto y categorías)");
            System.out.println(" 5) Reportes y estadísticas");
            System.out.println(" 6) Exportar tablas completas (CSV / JSON)");
            System.out.println(" 7) Utilidades (validación regex, estado de la BD, borrado lógico)");
            System.out.println(" 0) Salir");
            switch (Prompt.read(in, "\nSeleccione un módulo: ")) {
                case "1" -> catalogMenu();
                case "2" -> inventoryMenu();
                case "3" -> rentalMenu();
                case "4" -> filmMenu();
                case "5" -> reportMenu();
                case "6" -> exportAll();
                case "7" -> utilMenu();
                case "0" -> {
                    return;
                }
                default -> System.out.println("Opción no válida.");
            }
        }
    }

    // ------------------------------------------------------------------ catálogos

    /** Lista las vistas CRUD de todas las tablas y abre la elegida. */
    private void catalogMenu() {
        List<View<?>> views = Catalog.views(in);
        while (true) {
            System.out.println("\n--- CATÁLOGOS CRUD ---");
            for (int i = 0; i < views.size(); i++) {
                System.out.printf("%2d) %s%n", i + 1, views.get(i).getName());
            }
            System.out.println(" 0) Volver");
            Integer n = Prompt.integer(in, "Tabla", null, true, 0, views.size());
            if (n == 0) {
                return;
            }
            views.get(n - 1).run();
        }
    }

    // ------------------------------------------------------------------ inventario

    /** Gestión de inventario. */
    private void inventoryMenu() {
        InventoryController ic = new InventoryController();
        while (true) {
            System.out.println("\n--- GESTIÓN DE INVENTARIO ---");
            System.out.println(" 1) Copias de una película por tienda");
            System.out.println(" 2) Agregar copias de una película a una tienda");
            System.out.println(" 3) ¿Está disponible una copia?");
            System.out.println(" 4) Disponibilidad por tienda (reporte)");
            System.out.println(" 5) Películas en inventario (reporte)");
            System.out.println(" 6) CRUD de inventario");
            System.out.println(" 0) Volver");
            switch (Prompt.read(in, "\nOpción: ")) {
                case "1" -> {
                    Film f = Prompt.fk(in, "Película", Film.class, null, true);
                    for (Store s : Managers.of(Store.class).getAll()) {
                        int total = ic.countCopies(f.getFilmId(), s.getStoreId());
                        int avail = ic.availableCopies(f.getFilmId(), s.getStoreId()).size();
                        System.out.println("  Tienda " + s.getStoreId() + ": " + total + " copia(s), " + avail
                                + " disponible(s)");
                    }
                }
                case "2" -> {
                    Film f = Prompt.fk(in, "Película", Film.class, null, true);
                    Store s = Prompt.fk(in, "Tienda", Store.class, null, true);
                    Integer n = Prompt.integer(in, "Cantidad de copias", 1, true, 1, 50);
                    int created = ic.addCopies(f, s, n);
                    System.out.println("Copias creadas: " + created + (created < n ? "  ERROR: " + ic.getMensaje() : ""));
                }
                case "3" -> {
                    Integer id = Prompt.integer(in, "ID de la copia", null, true, 1, Integer.MAX_VALUE);
                    System.out.println(ic.isAvailable(id) ? "Disponible." : "NO disponible (rentada o inexistente).");
                }
                case "4" -> showReport(ReportService.stockAvailability(), "disponibilidad");
                case "5" -> showReport(ReportService.filmsInInventory(), "inventario_films");
                case "6" -> new InventoryView(in, ic).run();
                case "0" -> {
                    return;
                }
                default -> System.out.println("Opción no válida.");
            }
        }
    }

    // ------------------------------------------------------------------ rentas

    /** Gestión de rentas y pagos. */
    private void rentalMenu() {
        RentalController rc = new RentalController();
        while (true) {
            System.out.println("\n--- GESTIÓN DE RENTAS Y PAGOS ---");
            System.out.println(" 1) Rentar una copia");
            System.out.println(" 2) Devolver una renta");
            System.out.println(" 3) Cobrar una renta");
            System.out.println(" 4) Rentas sin devolver");
            System.out.println(" 5) Historial de rentas de un cliente");
            System.out.println(" 6) CRUD de rentas");
            System.out.println(" 7) CRUD de pagos");
            System.out.println(" 0) Volver");
            switch (Prompt.read(in, "\nOpción: ")) {
                case "1" -> {
                    Customer c = Prompt.fk(in, "Cliente", Customer.class, null, true);
                    Inventory i = Prompt.fk(in, "Copia de inventario", Inventory.class, null, true);
                    Staff s = Prompt.fk(in, "Empleado que atiende", Staff.class, null, true);
                    Rental r = rc.rent(c.getCustomerId(), i.getInventoryId(), s.getStaffId());
                    System.out.println(r != null ? "OK. " + r.getLabel() : "ERROR: " + rc.getMensaje());
                }
                case "2" -> {
                    Integer id = Prompt.integer(in, "ID de la renta", null, true, 1, Integer.MAX_VALUE);
                    System.out.println(rc.returnRental(id) ? "OK. Devolución registrada." : "ERROR: " + rc.getMensaje());
                }
                case "3" -> {
                    Integer id = Prompt.integer(in, "ID de la renta", null, true, 1, Integer.MAX_VALUE);
                    Staff s = Prompt.fk(in, "Empleado que cobra", Staff.class, null, true);
                    Payment p = rc.charge(id, s.getStaffId());
                    System.out.println(p != null ? "OK. " + p.getLabel() : "ERROR: " + rc.getMensaje());
                }
                case "4" -> {
                    List<Rental> open = rc.openRentals(30);
                    open.forEach(r -> System.out.println("  " + r.getLabel()));
                    System.out.println("-- " + open.size() + " renta(s) sin devolver (las 30 más recientes)");
                }
                case "5" -> {
                    Customer c = Prompt.fk(in, "Cliente", Customer.class, null, true);
                    List<Rental> rs = rc.rentalsOf(c.getCustomerId());
                    rs.forEach(r -> System.out.println("  " + r.getLabel()));
                    System.out.println("-- " + rs.size() + " renta(s) de " + c.getLabel());
                }
                case "6" -> new RentalView(in, rc).run();
                case "7" -> new PaymentView(in, new PaymentController()).run();
                case "0" -> {
                    return;
                }
                default -> System.out.println("Opción no válida.");
            }
        }
    }

    // ------------------------------------------------------------------ films

    /** Gestión de films, reparto y categorías. */
    private void filmMenu() {
        FilmController fc = new FilmController();
        while (true) {
            System.out.println("\n--- GESTIÓN DE FILMS ---");
            System.out.println(" 1) Ficha de una película (reparto, categorías, copias)");
            System.out.println(" 2) Buscar películas por actor");
            System.out.println(" 3) Buscar películas por categoría");
            System.out.println(" 4) Agregar actor al reparto       5) Quitar actor del reparto");
            System.out.println(" 6) Asignar categoría              7) Quitar categoría");
            System.out.println(" 8) CRUD de películas");
            System.out.println(" 0) Volver");
            switch (Prompt.read(in, "\nOpción: ")) {
                case "1" -> {
                    Film f = Prompt.fk(in, "Película", Film.class, null, true);
                    for (Map.Entry<String, Object> e : fc.detail(f).entrySet()) {
                        System.out.println("  " + View.getDisplayFill(e.getKey(), 22) + ": " + e.getValue());
                    }
                }
                case "2" -> printFilms(fc.searchByActor(Prompt.read(in, "Nombre del actor: ")), fc);
                case "3" -> printFilms(fc.searchByCategory(Prompt.read(in, "Categoría: ")), fc);
                case "4" -> {
                    Film f = Prompt.fk(in, "Película", Film.class, null, true);
                    Actor a = Prompt.fk(in, "Actor", Actor.class, null, true);
                    System.out.println(fc.addActor(f, a) ? "OK. Actor agregado al reparto." : "ERROR: " + fc.getMensaje());
                }
                case "5" -> {
                    Film f = Prompt.fk(in, "Película", Film.class, null, true);
                    Actor a = Prompt.fk(in, "Actor", Actor.class, null, true);
                    System.out.println(fc.removeActor(f, a) ? "OK. Actor quitado del reparto." : "ERROR: " + fc.getMensaje());
                }
                case "6" -> {
                    Film f = Prompt.fk(in, "Película", Film.class, null, true);
                    Category c = Prompt.fk(in, "Categoría", Category.class, null, true);
                    System.out.println(fc.addCategory(f, c) ? "OK. Categoría asignada." : "ERROR: " + fc.getMensaje());
                }
                case "7" -> {
                    Film f = Prompt.fk(in, "Película", Film.class, null, true);
                    Category c = Prompt.fk(in, "Categoría", Category.class, null, true);
                    System.out.println(fc.removeCategory(f, c) ? "OK. Categoría quitada." : "ERROR: " + fc.getMensaje());
                }
                case "8" -> new FilmView(in, fc).run();
                case "0" -> {
                    return;
                }
                default -> System.out.println("Opción no válida.");
            }
        }
    }

    /**
     * Imprime una lista de películas.
     *
     * @param films películas
     * @param fc    controlador (para mostrar mensajes de error)
     */
    private void printFilms(List<Film> films, FilmController fc) {
        films.forEach(f -> System.out.println("  " + f.getFilmId() + " | " + f.getLabel()));
        System.out.println("-- " + films.size() + " película(s). " + fc.getMensaje());
    }

    // ------------------------------------------------------------------ reportes

    /** Menú de reportes y estadísticas. */
    private void reportMenu() {
        while (true) {
            System.out.println("\n--- REPORTES Y ESTADÍSTICAS ---");
            System.out.println(" 1) Películas en inventario            2) Disponibilidad por tienda");
            System.out.println(" 3) Actores y sus películas            4) Películas de un actor");
            System.out.println(" 5) Rentas por tienda                  6) Rentas por ciudad");
            System.out.println(" 7) Rentas por país                    8) Rentas por cliente (top 50)");
            System.out.println(" 9) Pagos por tienda                  10) Pagos por ciudad");
            System.out.println("11) Pagos por país                    12) Pagos por cliente (top 50)");
            System.out.println("13) Aging cuentas por cobrar (resumen) 14) Aging cuentas por cobrar (detalle)");
            System.out.println("15) Top 20 películas más rentadas     16) Ingresos por categoría");
            System.out.println("17) Cobranza mensual                  18) Top 20 clientes por pago");
            System.out.println(" 0) Volver");
            String op = Prompt.read(in, "\nOpción: ");
            ReportResult rep;
            String name;
            switch (op) {
                case "1" -> { rep = ReportService.filmsInInventory(); name = "inventario_films"; }
                case "2" -> { rep = ReportService.stockAvailability(); name = "disponibilidad"; }
                case "3" -> { rep = ReportService.actorsAndFilms(); name = "actores_peliculas"; }
                case "4" -> { rep = ReportService.filmsOfActor(Prompt.read(in, "Nombre del actor: ")); name = "peliculas_actor"; }
                case "5" -> { rep = ReportService.rentalsBy(Dimension.STORE, 0); name = "rentas_tienda"; }
                case "6" -> { rep = ReportService.rentalsBy(Dimension.CITY, 0); name = "rentas_ciudad"; }
                case "7" -> { rep = ReportService.rentalsBy(Dimension.COUNTRY, 0); name = "rentas_pais"; }
                case "8" -> { rep = ReportService.rentalsBy(Dimension.CUSTOMER, 50); name = "rentas_cliente"; }
                case "9" -> { rep = ReportService.paymentsBy(Dimension.STORE, 0); name = "pagos_tienda"; }
                case "10" -> { rep = ReportService.paymentsBy(Dimension.CITY, 0); name = "pagos_ciudad"; }
                case "11" -> { rep = ReportService.paymentsBy(Dimension.COUNTRY, 0); name = "pagos_pais"; }
                case "12" -> { rep = ReportService.paymentsBy(Dimension.CUSTOMER, 50); name = "pagos_cliente"; }
                case "13" -> { rep = ReportService.agingSummary(askAsOf()); name = "aging_resumen"; }
                case "14" -> { rep = ReportService.agingDetail(askAsOf()); name = "aging_detalle"; }
                case "15" -> { rep = ReportService.topFilms(20); name = "top_peliculas"; }
                case "16" -> { rep = ReportService.revenueByCategory(); name = "ingresos_categoria"; }
                case "17" -> { rep = ReportService.monthlyRevenue(); name = "cobranza_mensual"; }
                case "18" -> { rep = ReportService.topCustomers(20); name = "top_clientes"; }
                case "0" -> {
                    return;
                }
                default -> {
                    System.out.println("Opción no válida.");
                    continue;
                }
            }
            showReport(rep, name);
        }
    }

    /**
     * Pide la fecha de corte del aging (Enter = fecha de la última renta registrada).
     *
     * @return fecha de corte
     */
    private LocalDate askAsOf() {
        LocalDate def = ReportService.defaultAsOf();
        while (true) {
            String s = Prompt.read(in, "Fecha de corte yyyy-MM-dd [" + def + "]: ");
            if (s.isEmpty()) {
                return def;
            }
            if (Validator.isDate(s)) {
                return Validator.parseDate(s);
            }
            System.out.println("  ! Fecha inválida.");
        }
    }

    /**
     * Muestra un reporte y ofrece exportarlo.
     *
     * @param rep  reporte
     * @param name nombre base de los archivos exportados
     */
    private void showReport(ReportResult rep, String name) {
        rep.print(25);
        String o = Prompt.read(in, "Exportar: [1] CSV  [2] JSON  [3] ambos  [Enter] no: ");
        try {
            if (o.equals("1") || o.equals("3")) {
                System.out.println("CSV : " + rep.exportCsv(name).toAbsolutePath());
            }
            if (o.equals("2") || o.equals("3")) {
                System.out.println("JSON: " + rep.exportJson(name).toAbsolutePath());
            }
        } catch (Exception ex) {
            System.out.println("ERROR al exportar: " + ex.getMessage());
        }
    }

    // ------------------------------------------------------------------ exportar tablas

    /** Exporta todas las tablas completas a CSV, JSON o ambos. */
    private void exportAll() {
        String o = Prompt.read(in, "Exportar todas las tablas: [1] CSV  [2] JSON  [3] ambos  [Enter] cancelar: ");
        if (!o.matches("[123]")) {
            return;
        }
        for (DataContext<?> m : Managers.all()) {
            List<Map<String, Object>> rows = m.getAll().stream().map(Entity::toMap).collect(Collectors.toList());
            try {
                Path p = null;
                if (o.equals("1") || o.equals("3")) {
                    p = Exporter.writeCsv(m.getTable(), rows);
                }
                if (o.equals("2") || o.equals("3")) {
                    p = Exporter.writeJson(m.getTable(), rows);
                }
                System.out.printf("%-14s %6d registros -> %s%n", m.getTable(), rows.size(), p);
            } catch (Exception ex) {
                System.out.println(m.getTable() + ": ERROR " + ex.getMessage());
            }
        }
    }

    // ------------------------------------------------------------------ utilidades

    /** Utilidades: validación con regex, estado de la BD y borrado lógico. */
    private void utilMenu() {
        while (true) {
            System.out.println("\n--- UTILIDADES ---");
            System.out.println(" 1) Validar un dato con expresiones regulares");
            System.out.println(" 2) Estado de la BD (registros por tabla y borrado lógico)");
            System.out.println(" 3) Preparar borrado lógico (agregar columna active a las tablas que no la tienen)");
            System.out.println(" 0) Volver");
            switch (Prompt.read(in, "\nOpción: ")) {
                case "1" -> validateMenu();
                case "2" -> {
                    for (DataContext<?> m : Managers.all()) {
                        System.out.printf("%-14s %7d activos   borrado lógico: %s%s%n", m.getTable(), m.count(),
                                m.hasActive() ? "SI" : "NO", m.isReadOnly() ? "   (solo lectura)" : "");
                    }
                }
                case "3" -> {
                    List<String> missing = SchemaPatch.missing();
                    if (missing.isEmpty()) {
                        System.out.println("Todas las tablas ya tienen la columna active.");
                    } else if (Prompt.yesNo(in, "Se modificarán (ALTER TABLE) " + missing.size() + " tablas: " + missing
                            + ". ¿Continuar?")) {
                        SchemaPatch.apply().forEach(System.out::println);
                    }
                }
                case "0" -> {
                    return;
                }
                default -> System.out.println("Opción no válida.");
            }
        }
    }

    /** Valida un texto contra los patrones regex del proyecto. */
    private void validateMenu() {
        System.out.println("Tipo: 1) Fecha  2) Fecha-hora  3) Correo  4) Teléfono  5) Cédula RD  6) SSN  7) Código postal");
        String t = Prompt.read(in, "Tipo: ");
        String v = Prompt.read(in, "Valor: ");
        boolean ok = switch (t) {
            case "1" -> Validator.isDate(v);
            case "2" -> Validator.parseDateTime(v) != null;
            case "3" -> Validator.matches(Validator.EMAIL, v);
            case "4" -> Validator.matches(Validator.PHONE, v);
            case "5" -> Validator.isCedulaValida(v);
            case "6" -> Validator.matches(Validator.SSN, v);
            case "7" -> Validator.matches(Validator.POSTAL, v);
            default -> false;
        };
        System.out.println(ok ? "VÁLIDO" : "NO válido");
    }

    /**
     * Verifica que la conexión esté disponible (se usa al arrancar).
     *
     * @return null si conecta; si no, el mensaje de error
     */
    public static String checkConnection() {
        String err = ConexionDB.test();
        if (err == null) {
            SchemaInfo.refresh();
        }
        return err;
    }
}
