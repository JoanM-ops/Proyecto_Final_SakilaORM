package com.sakila.views;

import com.sakila.models.Entity;
import com.sakila.data.DataContext;
import com.sakila.data.Managers;
import com.sakila.util.Validator;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.regex.Pattern;

public final class Prompt {

    /** Se lanza cuando se acaba la entrada de la consola (Ctrl+D o archivo de entrada). */
    public static final class EndOfInput extends RuntimeException {
        private static final long serialVersionUID = 1L;

        /** Crea la excepción. */
        public EndOfInput() {
            super("Fin de la entrada");
        }
    }

    /** Constructor privado: clase utilitaria. */
    private Prompt() {
    }

    /**
     * Lee una línea de la consola.
     *
     * @param in    Scanner
     * @param label texto que se muestra antes de leer
     * @return línea leída (sin espacios en los extremos)
     */
    public static String read(Scanner in, String label) {
        System.out.print(label);
        try {
            return in.nextLine().trim();
        } catch (NoSuchElementException ex) {
            throw new EndOfInput();
        }
    }

    /**
     * Arma el texto de la pregunta con el valor actual y la marca de obligatorio.
     *
     * @param label    etiqueta
     * @param cur      valor actual
     * @param required si es obligatorio
     * @return texto de la pregunta
     */
    private static String ask(String label, Object cur, boolean required) {
        return label + (required ? " *" : "") + (cur != null && !cur.toString().isEmpty() ? " [" + cur + "]" : "") + ": ";
    }

    /**
     * Captura un texto.
     *
     * @param in       Scanner
     * @param label    etiqueta
     * @param cur      valor actual
     * @param required si es obligatorio
     * @param max      longitud máxima
     * @return texto, o null si es opcional y se dejó vacío
     */
    public static String text(Scanner in, String label, String cur, boolean required, int max) {
        return pattern(in, label, cur, required, max, null, null);
    }

    /**
     * Captura un texto validado con una expresión regular.
     *
     * @param in       Scanner
     * @param label    etiqueta
     * @param cur      valor actual
     * @param required si es obligatorio
     * @param max      longitud máxima
     * @param p        patrón (null = sin patrón)
     * @param errMsg   motivo a mostrar si no cumple
     * @return texto, o null si es opcional y se dejó vacío
     */
    public static String pattern(Scanner in, String label, String cur, boolean required, int max, Pattern p,
                                 String errMsg) {
        while (true) {
            String s = read(in, ask(label, cur, required));
            if (s.isEmpty()) {
                if (cur != null && !cur.isEmpty()) {
                    return cur;
                }
                if (required) {
                    System.out.println("  ! Campo obligatorio.");
                    continue;
                }
                return null;
            }
            if (s.equals("-") && !required) {
                return null;
            }
            if (s.length() > max) {
                System.out.println("  ! Máximo " + max + " caracteres.");
                continue;
            }
            if (p != null && !Validator.matches(p, s)) {
                System.out.println("  ! " + label + ": " + errMsg + ".");
                continue;
            }
            return s;
        }
    }

    /**
     * Captura un número entero en un rango.
     *
     * @param in       Scanner
     * @param label    etiqueta
     * @param cur      valor actual
     * @param required si es obligatorio
     * @param min      mínimo permitido
     * @param max      máximo permitido
     * @return entero, o null si es opcional y se dejó vacío
     */
    public static Integer integer(Scanner in, String label, Integer cur, boolean required, int min, int max) {
        while (true) {
            String s = read(in, ask(label, cur, required));
            if (s.isEmpty()) {
                if (cur != null) {
                    return cur;
                }
                if (required) {
                    System.out.println("  ! Campo obligatorio.");
                    continue;
                }
                return null;
            }
            if (s.equals("-") && !required) {
                return null;
            }
            if (!Validator.matches(Validator.UINT, s)) {
                System.out.println("  ! Escriba un número entero positivo.");
                continue;
            }
            long v = Long.parseLong(s);
            if (v < min || v > max) {
                System.out.println("  ! Debe estar entre " + min + " y " + max + ".");
                continue;
            }
            return (int) v;
        }
    }

    /**
     * Captura un número decimal en un rango.
     *
     * @param in       Scanner
     * @param label    etiqueta
     * @param cur      valor actual
     * @param required si es obligatorio
     * @param min      mínimo
     * @param max      máximo
     * @return decimal, o null si es opcional y se dejó vacío
     */
    public static BigDecimal decimal(Scanner in, String label, BigDecimal cur, boolean required, BigDecimal min,
                                     BigDecimal max) {
        while (true) {
            String s = read(in, ask(label, cur, required));
            if (s.isEmpty()) {
                if (cur != null) {
                    return cur;
                }
                if (required) {
                    System.out.println("  ! Campo obligatorio.");
                    continue;
                }
                return null;
            }
            if (!s.matches("^\\d{1,6}(\\.\\d{1,2})?$")) {
                System.out.println("  ! Escriba un monto válido (ej. 4.99).");
                continue;
            }
            BigDecimal v = new BigDecimal(s);
            if (v.compareTo(min) < 0 || v.compareTo(max) > 0) {
                System.out.println("  ! Debe estar entre " + min + " y " + max + ".");
                continue;
            }
            return v;
        }
    }

    /**
     * Captura una fecha y hora (yyyy-MM-dd HH:mm[:ss], solo fecha, o "ahora").
     *
     * @param in       Scanner
     * @param label    etiqueta
     * @param cur      valor actual
     * @param required si es obligatorio
     * @return fecha-hora, o null si es opcional y se dejó vacío
     */
    public static LocalDateTime dateTime(Scanner in, String label, LocalDateTime cur, boolean required) {
        while (true) {
            String s = read(in, ask(label + " (yyyy-MM-dd HH:mm)", cur == null ? null : cur.withNano(0), required));
            if (s.isEmpty()) {
                if (cur != null) {
                    return cur;
                }
                if (required) {
                    System.out.println("  ! Campo obligatorio.");
                    continue;
                }
                return null;
            }
            if (s.equals("-") && !required) {
                return null;
            }
            if (s.equalsIgnoreCase("ahora") || s.equalsIgnoreCase("now")) {
                return LocalDateTime.now().withNano(0);
            }
            if (Validator.isDate(s)) {
                return Validator.parseDate(s).atStartOfDay();
            }
            LocalDateTime t = Validator.parseDateTime(s);
            if (t != null) {
                return t;
            }
            System.out.println("  ! Fecha inválida. Use yyyy-MM-dd HH:mm, yyyy-MM-dd o 'ahora'.");
        }
    }

    /**
     * Captura una fecha (yyyy-MM-dd).
     *
     * @param in    Scanner
     * @param label etiqueta
     * @return la fecha capturada (obligatoria)
     */
    public static LocalDate date(Scanner in, String label) {
        while (true) {
            String s = read(in, label + " (yyyy-MM-dd): ");
            if (Validator.isDate(s)) {
                return Validator.parseDate(s);
            }
            System.out.println("  ! Fecha inválida.");
        }
    }

    /**
     * Captura una opción de una lista cerrada (ej. clasificación ENUM).
     *
     * @param in    Scanner
     * @param label etiqueta
     * @param cur   valor actual
     * @param opts  opciones permitidas
     * @return opción elegida
     */
    public static String choice(Scanner in, String label, String cur, String... opts) {
        while (true) {
            String s = read(in, ask(label + " " + Arrays.toString(opts), cur, true));
            if (s.isEmpty() && cur != null) {
                return cur;
            }
            for (String o : opts) {
                if (o.equalsIgnoreCase(s)) {
                    return o;
                }
            }
            System.out.println("  ! Elija una de: " + String.join(", ", opts));
        }
    }

    /**
     * Captura varias opciones separadas por coma (columna SET de MySQL).
     *
     * @param in    Scanner
     * @param label etiqueta
     * @param cur   valor actual
     * @param opts  opciones permitidas
     * @return opciones elegidas separadas por coma, o null si se dejó vacío
     */
    public static String multiChoice(Scanner in, String label, String cur, String... opts) {
        while (true) {
            String s = read(in, ask(label + " " + Arrays.toString(opts) + " separadas por coma", cur, false));
            if (s.isEmpty()) {
                return cur;
            }
            if (s.equals("-")) {
                return null;
            }
            List<String> chosen = new ArrayList<>();
            boolean ok = true;
            for (String part : s.split(",")) {
                String match = null;
                for (String o : opts) {
                    if (o.equalsIgnoreCase(part.trim())) {
                        match = o;
                    }
                }
                if (match == null) {
                    ok = false;
                } else if (!chosen.contains(match)) {
                    chosen.add(match);
                }
            }
            if (ok) {
                return String.join(",", chosen);
            }
            System.out.println("  ! Valores permitidos: " + String.join(", ", opts));
        }
    }

    /**
     * Captura una llave foránea: se escribe el id, o texto para buscar (se listan coincidencias).
     * Rechaza registros inexistentes o inactivos.
     *
     * @param <E>      tipo de entidad referenciada
     * @param in       Scanner
     * @param label    etiqueta
     * @param c        clase de la entidad referenciada
     * @param cur      objeto actual
     * @param required si es obligatorio
     * @return la entidad elegida, o null si es opcional y se dejó vacío
     */
    public static <E extends Entity> E fk(Scanner in, String label, Class<E> c, E cur, boolean required) {
        DataContext<E> m = Managers.of(c);
        while (true) {
            String s = read(in, ask(label + " (ID, o texto para buscar)", cur == null ? null : cur.getLabel(), required));
            if (s.isEmpty()) {
                if (cur != null) {
                    return cur;
                }
                if (required) {
                    System.out.println("  ! Campo obligatorio.");
                    continue;
                }
                return null;
            }
            if (s.equals("-") && !required) {
                return null;
            }
            if (Validator.matches(Validator.UINT, s)) {
                E e = m.get(Integer.valueOf(s)).stream().findFirst().orElse(null);
                if (e == null) {
                    System.out.println("  ! No existe " + c.getSimpleName() + " con id " + s + ".");
                } else if (!e.isActive()) {
                    System.out.println("  ! El registro está inactivo: " + e.getLabel());
                } else {
                    System.out.println("    -> " + e.getLabel());
                    return e;
                }
            } else {
                List<E> found = m.get(s);
                if (found.isEmpty()) {
                    System.out.println("  ! Sin coincidencias para '" + s + "'.");
                }
                for (int i = 0; i < Math.min(10, found.size()); i++) {
                    System.out.println("    " + found.get(i).getId() + " | " + found.get(i).getLabel());
                }
                if (found.size() > 10) {
                    System.out.println("    ... (" + found.size() + " coincidencias, afine la búsqueda)");
                }
            }
        }
    }

    /**
     * Captura una contraseña y la guarda como hash SHA-1 hexadecimal (convención de sakila, 40 caracteres).
     * Al editar, Enter conserva la contraseña actual.
     *
     * @param in       Scanner
     * @param label    etiqueta
     * @param curHash  hash actual
     * @param required si es obligatoria (registro nuevo)
     * @return hash de la contraseña
     */
    public static String password(Scanner in, String label, String curHash, boolean required) {
        while (true) {
            String s = read(in, label + (required ? " *" : " [Enter = conservar]") + ": ");
            if (s.isEmpty()) {
                if (curHash != null) {
                    return curHash;
                }
                if (required) {
                    System.out.println("  ! Campo obligatorio.");
                    continue;
                }
                return null;
            }
            if (s.length() < 4) {
                System.out.println("  ! Mínimo 4 caracteres.");
                continue;
            }
            return sha1(s);
        }
    }

    /**
     * Pregunta sí/no.
     *
     * @param in    Scanner
     * @param label pregunta
     * @return true si responde s/si
     */
    public static boolean yesNo(Scanner in, String label) {
        String s = read(in, label + " (s/n): ");
        return s.equalsIgnoreCase("s") || s.equalsIgnoreCase("si") || s.equalsIgnoreCase("sí");
    }

    /**
     * Hash SHA-1 en hexadecimal.
     *
     * @param s texto
     * @return 40 caracteres hexadecimales
     */
    private static String sha1(String s) {
        try {
            byte[] d = MessageDigest.getInstance("SHA-1").digest(s.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : d) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }
}
