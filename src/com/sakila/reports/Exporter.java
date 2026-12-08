package com.sakila.reports;

import com.sakila.util.Config;
import com.sakila.util.Json;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class Exporter {

    /** Constructor privado: clase utilitaria. */
    private Exporter() {
    }

    /**
     * Convierte filas a texto CSV (separador coma, comillas RFC 4180).
     *
     * @param rows filas
     * @return texto CSV con encabezado
     */
    public static String toCsv(List<? extends Map<String, ?>> rows) {
        Set<String> headers = new LinkedHashSet<>();
        for (Map<String, ?> r : rows) {
            headers.addAll(r.keySet());
        }
        StringBuilder sb = new StringBuilder(String.join(",", headers)).append("\r\n");
        for (Map<String, ?> r : rows) {
            boolean first = true;
            for (String h : headers) {
                if (!first) {
                    sb.append(',');
                }
                first = false;
                Object v = r.get(h);
                sb.append(v == null ? "" : csvEscape(String.valueOf(v)));
            }
            sb.append("\r\n");
        }
        return sb.toString();
    }

    /**
     * Convierte filas a texto JSON.
     *
     * @param rows filas
     * @return texto JSON (arreglo de objetos)
     */
    public static String toJson(List<? extends Map<String, ?>> rows) {
        return Json.toJson(rows);
    }

    /**
     * Escribe un archivo CSV en la carpeta de exportación.
     *
     * @param baseName nombre base del archivo
     * @param rows     filas
     * @return ruta del archivo creado
     * @throws IOException si no se puede escribir
     */
    public static Path writeCsv(String baseName, List<? extends Map<String, ?>> rows) throws IOException {
        return write(baseName, "csv", "﻿" + toCsv(rows));
    }

    /**
     * Escribe un archivo JSON en la carpeta de exportación.
     *
     * @param baseName nombre base del archivo
     * @param rows     filas
     * @return ruta del archivo creado
     * @throws IOException si no se puede escribir
     */
    public static Path writeJson(String baseName, List<? extends Map<String, ?>> rows) throws IOException {
        return write(baseName, "json", toJson(rows));
    }

    /**
     * Escribe el archivo con marca de tiempo en el nombre.
     *
     * @param baseName nombre base
     * @param ext      extensión
     * @param content  contenido
     * @return ruta creada
     * @throws IOException si falla la escritura
     */
    private static Path write(String baseName, String ext, String content) throws IOException {
        Path dir = Paths.get(Config.get("export.dir", "exports"));
        Files.createDirectories(dir);
        String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        Path p = dir.resolve(baseName + "_" + stamp + "." + ext);
        Files.writeString(p, content, StandardCharsets.UTF_8);
        return p;
    }

    /**
     * Escapa un valor para CSV.
     *
     * @param s valor
     * @return valor entre comillas si es necesario
     */
    private static String csvEscape(String s) {
        if (s.contains(",") || s.contains("\"") || s.contains("\n") || s.contains("\r")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }
}
