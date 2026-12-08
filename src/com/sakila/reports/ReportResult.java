package com.sakila.reports;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ReportResult {

    /** Título del reporte. */
    private final String title;
    /** Filas del reporte. */
    private final List<Map<String, Object>> rows = new ArrayList<>();
    /** Totales, promedios y otras métricas. */
    private final Map<String, Object> summary = new LinkedHashMap<>();

    /**
     * Crea un reporte vacío.
     *
     * @param title título
     */
    public ReportResult(String title) {
        this.title = title;
    }

    /**
     * Título.
     *
     * @return título del reporte
     */
    public String getTitle() {
        return title;
    }

    /**
     * Filas.
     *
     * @return lista de filas
     */
    public List<Map<String, Object>> getRows() {
        return rows;
    }

    /**
     * Totales y promedios.
     *
     * @return mapa métrica-valor
     */
    public Map<String, Object> getSummary() {
        return summary;
    }

    /**
     * Imprime el reporte en la consola como tabla de columnas alineadas.
     *
     * @param maxRows máximo de filas a mostrar (todas se exportan igualmente)
     */
    public void print(int maxRows) {
        System.out.println("\n=== " + title + " ===");
        if (rows.isEmpty()) {
            System.out.println("(sin datos)");
        } else {
            List<String> heads = new ArrayList<>(rows.get(0).keySet());
            int[] wd = new int[heads.size()];
            int shown = Math.min(maxRows, rows.size());
            for (int c = 0; c < heads.size(); c++) {
                wd[c] = heads.get(c).length();
                for (int r = 0; r < shown; r++) {
                    wd[c] = Math.min(34, Math.max(wd[c], String.valueOf(rows.get(r).get(heads.get(c))).length()));
                }
            }
            StringBuilder line = new StringBuilder();
            for (int c = 0; c < heads.size(); c++) {
                line.append(String.format("%-" + wd[c] + "s  ", heads.get(c)));
            }
            System.out.println(line);
            System.out.println("-".repeat(Math.min(line.length(), 150)));
            for (int r = 0; r < shown; r++) {
                line = new StringBuilder();
                for (int c = 0; c < heads.size(); c++) {
                    String v = String.valueOf(rows.get(r).get(heads.get(c)));
                    if (v.length() > wd[c]) {
                        v = v.substring(0, wd[c] - 1) + "~";
                    }
                    line.append(String.format("%-" + wd[c] + "s  ", v));
                }
                System.out.println(line);
            }
            if (rows.size() > shown) {
                System.out.println("... " + (rows.size() - shown) + " fila(s) más (se incluyen al exportar)");
            }
        }
        if (!summary.isEmpty()) {
            System.out.println("--- Totales / estadísticas ---");
            for (Map.Entry<String, Object> e : summary.entrySet()) {
                System.out.println("  " + e.getKey() + ": " + e.getValue());
            }
        }
    }

    /**
     * Exporta las filas a CSV.
     *
     * @param baseName nombre base
     * @return ruta del archivo
     * @throws IOException si falla la escritura
     */
    public Path exportCsv(String baseName) throws IOException {
        return Exporter.writeCsv(baseName, rows);
    }

    /**
     * Exporta filas y estadísticas a JSON.
     *
     * @param baseName nombre base
     * @return ruta del archivo
     * @throws IOException si falla la escritura
     */
    public Path exportJson(String baseName) throws IOException {
        Map<String, Object> doc = new LinkedHashMap<>();
        doc.put("report", title);
        doc.put("summary", summary);
        doc.put("rows", rows);
        return Exporter.writeJson(baseName, List.of(doc));
    }
}
