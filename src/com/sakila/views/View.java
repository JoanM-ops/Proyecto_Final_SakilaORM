package com.sakila.views;

import com.sakila.controllers.Controller;
import com.sakila.models.Entity;
import com.sakila.reports.Exporter;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.stream.Collectors;

public abstract class View<T extends Entity> {

    /** Tamaño de página en los listados. */
    private static final int PAGE = 15;

    /** Scanner de la consola. */
    protected final Scanner in;
    /** Controlador de la entidad. */
    protected final Controller<T> ctl;

    protected View(Scanner in, Controller<T> ctl) {
        this.in = in;
        this.ctl = ctl;
    }

    public abstract String getName();

    public abstract T capture(T current);

    protected Object askKey() {
        return Prompt.integer(in, "ID", null, true, 1, Integer.MAX_VALUE);
    }

    public final void run() {
        while (true) {
            System.out.println("\n=== " + getName().toUpperCase() + " (CRUD) ===");
            System.out.println(" 1) Listar (paginado)      2) Buscar por texto    3) Buscar por ID");
            if (ctl.isReadOnly()) {
                System.out.println("    (entidad de solo lectura: mantenida por triggers)");
            } else {
                System.out.println(" 4) Nuevo (POST)           5) Actualizar (PUT)    6) Eliminar (DELETE lógico)");
            }
            System.out.println(" 7) Rango de fechas        8) Exportar CSV        9) Exportar JSON");
            System.out.println("10) Ver inactivos: " + (ctl.isIncludeInactive() ? "SI" : "NO") + "          0) Volver");
            EnumActionView a = EnumActionView.from(Prompt.read(in, "Opción: "));
            switch (a) {
                case LIST -> list();
                case SEARCH -> showList(ctl.get(Prompt.read(in, "Texto a buscar: ")));
                case BY_ID -> showList(ctl.get(askKey()));
                case POST_NEW -> {
                    if (!guardReadOnly()) {
                        post();
                    }
                }
                case PUT_UPDATE -> {
                    if (!guardReadOnly()) {
                        put();
                    }
                }
                case DELETE_REC -> {
                    if (!guardReadOnly()) {
                        delete();
                    }
                }
                case BY_DATES -> {
                    LocalDate from = Prompt.date(in, "Desde");
                    LocalDate to = Prompt.date(in, "Hasta");
                    showList(ctl.get(from, to));
                }
                case EXPORT_CSV -> export(true);
                case EXPORT_JSON -> export(false);
                case TOGGLE_INACTIVE -> ctl.setIncludeInactive(!ctl.isIncludeInactive());
                case BACK -> {
                    return;
                }
                default -> System.out.println("Opción no válida.");
            }
        }
    }

    /**
     * Informa si la entidad es de solo lectura.
     *
     * @return true si es de solo lectura
     */
    private boolean guardReadOnly() {
        if (ctl.isReadOnly()) {
            System.out.println("Esta entidad es de solo lectura.");
        }
        return ctl.isReadOnly();
    }

    /** Lista paginada: n = siguiente, p = anterior, Enter = salir. */
    private void list() {
        int offset = 0;
        while (true) {
            List<T> page = ctl.get(offset, PAGE);
            showList(page);
            System.out.println("Registros " + (page.isEmpty() ? 0 : offset + 1) + "-" + (offset + page.size())
                    + "   [n] siguiente  [p] anterior  [Enter] salir");
            String s = Prompt.read(in, "> ");
            if (s.equalsIgnoreCase("n") && page.size() == PAGE) {
                offset += PAGE;
            } else if (s.equalsIgnoreCase("p")) {
                offset = Math.max(0, offset - PAGE);
            } else if (!s.equalsIgnoreCase("n")) {
                return;
            }
        }
    }

    /** POST: captura una entidad nueva y la guarda. */
    private void post() {
        T e = capture(null);
        if (ctl.post(e)) {
            System.out.println("OK. Creado: " + e.getId() + " | " + e.getLabel());
        } else {
            System.out.println("ERROR: " + ctl.getMensaje());
        }
    }

    /** PUT: busca una entidad, la edita y la guarda. */
    private void put() {
        T e = findOne();
        if (e == null) {
            return;
        }
        show(e);
        e = capture(e);
        if (!e.isActive() && Prompt.yesNo(in, "El registro está inactivo. ¿Reactivarlo?")) {
            e.setActive(true);
        }
        System.out.println(ctl.put(e) ? "OK. Actualizado: " + e.getLabel() : "ERROR: " + ctl.getMensaje());
    }

    /** DELETE: busca una entidad y la elimina (lógicamente) tras confirmar. */
    private void delete() {
        T e = findOne();
        if (e == null) {
            return;
        }
        show(e);
        if (Prompt.yesNo(in, "¿Eliminar este registro?")) {
            System.out.println(ctl.delete(e) ? "OK. Eliminado (inactivo): " + e.getLabel()
                    : "ERROR: " + ctl.getMensaje());
        }
    }

    /**
     * Pide una llave y devuelve el registro (fresco desde la BD).
     *
     * @return entidad o null si no existe
     */
    private T findOne() {
        List<T> r = ctl.get(askKey());
        if (r.isEmpty()) {
            System.out.println("No se encontró el registro. " + ctl.getMensaje());
            return null;
        }
        return r.get(0);
    }

    /**
     * Exporta todos los registros de la entidad.
     *
     * @param csv true para CSV, false para JSON
     */
    private void export(boolean csv) {
        List<Map<String, Object>> rows = ctl.getAll().stream().map(Entity::toMap).collect(Collectors.toList());
        try {
            String name = getName().toLowerCase().replaceAll("[^a-z0-9]+", "_");
            Path p = csv ? Exporter.writeCsv(name, rows) : Exporter.writeJson(name, rows);
            System.out.println("OK. " + rows.size() + " registros exportados a: " + p.toAbsolutePath());
        } catch (Exception ex) {
            System.out.println("ERROR al exportar: " + ex.getMessage());
        }
    }

    /**
     * Muestra un registro con todos sus campos (columnas y objetos agregados).
     *
     * @param e entidad
     */
    public void show(T e) {
        System.out.println("--- " + getName() + " ---");
        for (Map.Entry<String, Object> x : e.toMap().entrySet()) {
            System.out.println("  " + getDisplayFill(x.getKey(), 22) + ": " + x.getValue());
        }
    }

    /**
     * Muestra una lista de registros (id, etiqueta y marca de inactivo).
     *
     * @param list lista a mostrar
     */
    public void showList(List<? extends Entity> list) {
        if (list.isEmpty()) {
            System.out.println("(sin resultados) " + ctl.getMensaje());
            return;
        }
        for (Entity e : list) {
            System.out.println(getDisplayFill(e.getId(), 10) + " " + e.getLabel() + (e.isActive() ? "" : "  [INACTIVO]"));
        }
        System.out.println("-- " + list.size() + " registro(s)");
    }

    public static String getDisplayFill(Object val, int pad) {
        String s = String.valueOf(val);
        if (s.length() > pad) {
            return s.substring(0, Math.max(0, pad - 1)) + "~";
        }
        return s + " ".repeat(pad - s.length());
    }
}
