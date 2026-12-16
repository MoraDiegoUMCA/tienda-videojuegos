package tienda.util;

import java.math.BigDecimal;
import java.util.Collection;

/**
 * Convierte datos de Java a texto JSON, sin usar bibliotecas externas.
 */
public final class Json {

    private Json() {
    }

    /** Escapa un texto y le pone comillas, o devuelve null si no hay texto. */
    public static String texto(String s) {
        if (s == null) {
            return "null";
        }
        StringBuilder sb = new StringBuilder("\"");
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '"') {
                sb.append("\\\"");
            } else if (c == '\\') {
                sb.append("\\\\");
            } else if (c == '\n') {
                sb.append("\\n");
            } else if (c == '\r') {
                sb.append("\\r");
            } else if (c == '\t') {
                sb.append("\\t");
            } else if (c < 0x20) {
                sb.append(String.format("\\u%04x", (int) c));
            } else {
                sb.append(c);
            }
        }
        return sb.append('"').toString();
    }

    public static String valor(Object v) {
        if (v == null) {
            return "null";
        }
        if (v instanceof String) {
            return texto((String) v);
        }
        if (v instanceof BigDecimal) {
            return ((BigDecimal) v).toPlainString();
        }
        if (v instanceof Number || v instanceof Boolean) {
            return v.toString();
        }
        if (v instanceof ConJson) {
            return ((ConJson) v).aJson();
        }
        if (v instanceof Collection) {
            return lista((Collection<?>) v);
        }
        return texto(v.toString());
    }

    /** Crea un objeto JSON a partir de pares clave, valor, clave, valor... */
    public static String objeto(Object... pares) {
        StringBuilder sb = new StringBuilder("{");
        for (int i = 0; i < pares.length; i += 2) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(texto((String) pares[i])).append(':').append(valor(pares[i + 1]));
        }
        return sb.append('}').toString();
    }

    public static String lista(Collection<?> elementos) {
        StringBuilder sb = new StringBuilder("[");
        boolean primero = true;
        for (Object elemento : elementos) {
            if (!primero) {
                sb.append(',');
            }
            sb.append(valor(elemento));
            primero = false;
        }
        return sb.append(']').toString();
    }
}
