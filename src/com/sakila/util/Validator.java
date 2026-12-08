package com.sakila.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

public final class Validator {

    /** Fecha ISO yyyy-MM-dd. */
    public static final Pattern DATE = Pattern.compile("^\\d{4}-(0[1-9]|1[0-2])-(0[1-9]|[12]\\d|3[01])$");
    /** Fecha y hora yyyy-MM-dd HH:mm[:ss]. */
    public static final Pattern DATETIME =
            Pattern.compile("^\\d{4}-(0[1-9]|1[0-2])-(0[1-9]|[12]\\d|3[01])[ T]([01]\\d|2[0-3]):[0-5]\\d(:[0-5]\\d)?$");
    /** Correo electrónico. */
    public static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    /** Teléfono (dígitos, espacios, guiones, paréntesis y + inicial). */
    public static final Pattern PHONE = Pattern.compile("^\\+?[0-9][0-9\\s().-]{6,19}$");
    /** Código postal (3 a 10 caracteres alfanuméricos). */
    public static final Pattern POSTAL = Pattern.compile("^[A-Za-z0-9][A-Za-z0-9 -]{2,9}$");
    /** Cédula dominicana 000-0000000-0 (guiones opcionales). */
    public static final Pattern CEDULA = Pattern.compile("^\\d{3}-?\\d{7}-?\\d$");
    /** Social Security Number 000-00-0000 (guiones opcionales). */
    public static final Pattern SSN = Pattern.compile("^\\d{3}-?\\d{2}-?\\d{4}$");
    /** Nombre de usuario (3 a 16 caracteres). */
    public static final Pattern USERNAME = Pattern.compile("^[A-Za-z0-9_.]{3,16}$");
    /** Número entero positivo. */
    public static final Pattern UINT = Pattern.compile("^\\d{1,10}$");
    /** Número decimal positivo con hasta 2 decimales. */
    public static final Pattern MONEY = Pattern.compile("^\\d{1,3}(\\.\\d{1,2})?$");

    /** Constructor privado: clase utilitaria. */
    private Validator() {
    }

    /**
     * Verifica un texto contra una expresión regular.
     *
     * @param p patrón
     * @param s texto a validar (puede ser null)
     * @return true si el texto cumple el patrón
     */
    public static boolean matches(Pattern p, String s) {
        return s != null && p.matcher(s.trim()).matches();
    }

    /**
     * Valida que el texto sea una fecha ISO real (rechaza 2023-02-31).
     *
     * @param s texto
     * @return true si es una fecha válida
     */
    public static boolean isDate(String s) {
        if (!matches(DATE, s)) {
            return false;
        }
        try {
            LocalDate.parse(s.trim());
            return true;
        } catch (DateTimeParseException ex) {
            return false;
        }
    }

    /**
     * Convierte un texto a fecha.
     *
     * @param s texto yyyy-MM-dd
     * @return la fecha o null si no es válida
     */
    public static LocalDate parseDate(String s) {
        return isDate(s) ? LocalDate.parse(s.trim()) : null;
    }

    /**
     * Convierte un texto a fecha y hora.
     *
     * @param s texto yyyy-MM-dd HH:mm[:ss]
     * @return la fecha-hora o null si no es válida
     */
    public static LocalDateTime parseDateTime(String s) {
        if (!matches(DATETIME, s)) {
            return null;
        }
        String t = s.trim().replace(' ', 'T');
        if (t.length() == 16) {
            t = t + ":00";
        }
        try {
            return LocalDateTime.parse(t);
        } catch (DateTimeParseException ex) {
            return null;
        }
    }

    /**
     * Valida el dígito verificador de una cédula dominicana (algoritmo módulo 10).
     *
     * @param s cédula con o sin guiones
     * @return true si el formato y el dígito verificador son correctos
     */
    public static boolean isCedulaValida(String s) {
        if (!matches(CEDULA, s)) {
            return false;
        }
        String d = s.replace("-", "").trim();
        int sum = 0;
        for (int i = 0; i < 10; i++) {
            int n = (d.charAt(i) - '0') * (i % 2 == 0 ? 1 : 2);
            sum += n > 9 ? n / 10 + n % 10 : n;
        }
        return (10 - sum % 10) % 10 == d.charAt(10) - '0';
    }
}
