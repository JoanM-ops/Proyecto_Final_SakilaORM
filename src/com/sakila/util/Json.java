package com.sakila.util;

import java.math.BigDecimal;
import java.time.temporal.TemporalAccessor;
import java.util.Collection;
import java.util.Map;

public final class Json {

    /** Constructor privado: clase utilitaria. */
    private Json() {
    }

    /**
     * Convierte un objeto a JSON con sangría.
     *
     * @param o mapa, colección, número, booleano, texto, fecha o null
     * @return texto JSON
     */
    public static String toJson(Object o) {
        StringBuilder sb = new StringBuilder();
        write(sb, o, 0);
        return sb.toString();
    }

    /**
     * Escribe recursivamente un valor en el buffer.
     *
     * @param sb     buffer de salida
     * @param o      valor
     * @param indent nivel de sangría
     */
    private static void write(StringBuilder sb, Object o, int indent) {
        if (o == null) {
            sb.append("null");
        } else if (o instanceof Map<?, ?> m) {
            if (m.isEmpty()) {
                sb.append("{}");
                return;
            }
            sb.append("{\n");
            int i = 0;
            for (Map.Entry<?, ?> e : m.entrySet()) {
                pad(sb, indent + 1);
                quote(sb, String.valueOf(e.getKey()));
                sb.append(": ");
                write(sb, e.getValue(), indent + 1);
                sb.append(++i < m.size() ? ",\n" : "\n");
            }
            pad(sb, indent);
            sb.append('}');
        } else if (o instanceof Collection<?> c) {
            if (c.isEmpty()) {
                sb.append("[]");
                return;
            }
            sb.append("[\n");
            int i = 0;
            for (Object x : c) {
                pad(sb, indent + 1);
                write(sb, x, indent + 1);
                sb.append(++i < c.size() ? ",\n" : "\n");
            }
            pad(sb, indent);
            sb.append(']');
        } else if (o instanceof Boolean || o instanceof Integer || o instanceof Long || o instanceof Short) {
            sb.append(o);
        } else if (o instanceof BigDecimal bd) {
            sb.append(bd.toPlainString());
        } else if (o instanceof Number n) {
            double d = n.doubleValue();
            sb.append(Double.isNaN(d) || Double.isInfinite(d) ? "null" : n.toString());
        } else if (o instanceof TemporalAccessor) {
            quote(sb, o.toString().replace('T', ' '));
        } else {
            quote(sb, o.toString());
        }
    }

    /**
     * Agrega sangría.
     *
     * @param sb buffer
     * @param n  niveles
     */
    private static void pad(StringBuilder sb, int n) {
        sb.append("  ".repeat(n));
    }

    /**
     * Escribe un texto entre comillas escapando caracteres especiales.
     *
     * @param sb buffer
     * @param s  texto
     */
    private static void quote(StringBuilder sb, String s) {
        sb.append('"');
        for (char ch : s.toCharArray()) {
            switch (ch) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (ch < 0x20) {
                        sb.append(String.format("\\u%04x", (int) ch));
                    } else {
                        sb.append(ch);
                    }
                }
            }
        }
        sb.append('"');
    }
}
